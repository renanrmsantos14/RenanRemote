package br.renan.renanremote.ui.add

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import br.renan.renanremote.catalog.Candidate
import br.renan.renanremote.catalog.Candidates
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.catalog.Profile
import br.renan.renanremote.devices.Device
import br.renan.renanremote.devices.Driver
import br.renan.renanremote.devices.title
import br.renan.renanremote.ir.AcAction
import br.renan.renanremote.ir.AcModel
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ir.IrEmitter
import br.renan.renanremote.ui.kit.shortLabel
import java.util.UUID

/** Marca embutida do ar: não vem do catálogo, manda o estado inteiro. */
internal const val CONSUL = "Consul"
private const val MAX_TIEBREAKERS = 3

/** Nomes que a base usa quando não sabe a marca: não são escolha para ninguém. */
private val unknownBrands = setOf("Unknown", "BrandUnknown", "Generic Unknown Brand")

internal fun knownBrand(brand: String): String = if (brand in unknownBrands) "" else brand

/** Uma coisa a testar: um código do catálogo ou um modelo do Consul. */
internal sealed interface Trial {
    val key: Key

    class Catalog(val candidate: Candidate) : Trial {
        override val key get() = candidate.key
    }

    class Consul(val model: AcModel) : Trial {
        // O B só liga e o A inverte o ligado a cada envio: com o ar desligado antes do teste, o "sim"
        // deixa o estado salvo igual ao do ar nos dois.
        override val key = Key.POWER_ON
        val state = AcState(model = model, power = true).normalized()
    }
}

internal sealed interface Step {
    data object PickType : Step

    data class PickBrand(val type: DeviceType, val query: String = "") : Step

    /**
     * [brand] nulo é a busca automática. [confirmed] nulo é o teste da tecla de ligar; depois do
     * primeiro "sim" são os controles que sobraram e [trials] passa a ser o desempate.
     */
    data class Test(
        val type: DeviceType,
        val brand: String?,
        val trials: List<Trial>,
        val index: Int = 0,
        val sent: Boolean = false,
        val failed: Boolean = false,
        val confirmed: List<Profile>? = null,
        val asked: Set<Key> = emptySet(),
        val tiebreakers: Int = 0,
    ) : Step {
        val trial get() = trials[index]
    }

    data class NoneFound(val type: DeviceType, val brand: String?, val trials: List<Trial>) : Step

    data class Name(
        val type: DeviceType,
        val brand: String,
        val model: String,
        val driver: Driver,
        val name: String,
        val room: String = "",
    ) : Step
}

/**
 * O passo a passo do assistente, sem nada de tela. Trocar de passo guarda o anterior para o voltar;
 * trocar de candidato dentro do passo, não.
 */
internal class AddDeviceState(
    private val emitter: IrEmitter,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    private val history = ArrayList<Step>()
    private var saved = false

    var step by mutableStateOf<Step>(Step.PickType)
        private set

    private fun advance(next: Step) {
        history += step
        step = next
    }

    /** Falso quando já está no primeiro passo. */
    fun back(): Boolean {
        step = history.removeLastOrNull() ?: return false
        return true
    }

    fun pickType(type: DeviceType) {
        if (step == Step.PickType) advance(Step.PickBrand(type))
    }

    fun search(query: String) {
        val current = step as? Step.PickBrand ?: return
        step = current.copy(query = query)
    }

    /** [profiles] são todos os do tipo escolhido. */
    fun pickBrand(brand: String, profiles: List<Profile>) {
        val type = (step as? Step.PickBrand)?.type ?: return
        val trials = if (type == DeviceType.AC && brand == CONSUL) {
            AcModel.entries.map { Trial.Consul(it) }
        } else {
            trials(profiles.filter { it.brand == brand })
        }
        advance(test(type, brand, trials))
    }

    /** Busca automática: do passo da marca ou de "Nenhum funcionou". */
    fun searchAll(profiles: List<Profile>) {
        // O catálogo repete um controle na marca que o vende com outro nome: na ordem do mais comum ele conta uma vez.
        val trials = trials(profiles.distinctBy { it.source })
        when (val current = step) {
            is Step.PickBrand -> advance(test(current.type, null, trials))
            is Step.NoneFound -> step = test(current.type, null, trials)
            else -> Unit
        }
    }

    private fun trials(profiles: List<Profile>): List<Trial> = Candidates.of(profiles).map { Trial.Catalog(it) }

    private fun test(type: DeviceType, brand: String?, trials: List<Trial>): Step =
        if (trials.isEmpty()) Step.NoneFound(type, brand, trials) else Step.Test(type, brand, trials)

    fun press() {
        val current = step as? Step.Test ?: return
        val ok = when (val trial = current.trial) {
            is Trial.Catalog -> emitter.press(trial.candidate.code)
            is Trial.Consul -> emitter.send(trial.state, AcAction.POWER)
        }
        step = current.copy(sent = current.sent || ok, failed = !ok)
    }

    /** Sem envio não há o que responder; isso também segura o toque duplo na resposta. */
    fun no() {
        val current = step as? Step.Test ?: return
        if (!current.sent) return
        if (current.index < current.trials.lastIndex) {
            step = current.at(current.index + 1)
            return
        }
        val confirmed = current.confirmed
        if (confirmed == null) {
            step = Step.NoneFound(current.type, current.brand, current.trials)
        } else {
            // Nenhuma opção respondeu: seguimos com os controles que já havia.
            afterAnswer(current, confirmed)
        }
    }

    fun yes() {
        val current = step as? Step.Test ?: return
        if (!current.sent) return
        when (val trial = current.trial) {
            is Trial.Consul -> advance(
                name(current.type, CONSUL, trial.model.title, Driver.Consul(trial.state)),
            )
            is Trial.Catalog -> afterAnswer(current, trial.candidate.profiles)
        }
    }

    private fun afterAnswer(current: Step.Test, confirmed: List<Profile>) {
        // A tecla do ligar também conta como perguntada; só o desempate conta no limite.
        val asked = current.asked + current.trial.key
        val done = current.tiebreakers + if (current.confirmed == null) 0 else 1
        val options = if (done < MAX_TIEBREAKERS) Candidates.refine(confirmed, asked) else null
        if (options == null) {
            val remote = Candidates.merge(confirmed)
            val brand = current.brand ?: knownBrand(confirmed.first().brand)
            advance(name(current.type, brand, confirmed.first().model, Driver.Keys(remote.keys)))
        } else {
            advance(
                Step.Test(
                    current.type,
                    current.brand,
                    options.map { Trial.Catalog(it) },
                    confirmed = confirmed,
                    asked = asked,
                    tiebreakers = done,
                ),
            )
        }
    }

    private fun name(type: DeviceType, brand: String, model: String, driver: Driver) =
        Step.Name(type, brand, model, driver, suggestedName(type, brand))

    private fun suggestedName(type: DeviceType, brand: String) = "${type.shortLabel} $brand".trim()

    fun previous() {
        val current = step as? Step.Test ?: return
        if (current.index > 0) step = current.at(current.index - 1)
    }

    private fun Step.Test.at(index: Int) = copy(index = index, sent = false, failed = false)

    fun retry() {
        val current = step as? Step.NoneFound ?: return
        step = test(current.type, current.brand, current.trials)
    }

    fun rename(name: String) {
        val current = step as? Step.Name ?: return
        step = current.copy(name = name)
    }

    fun room(room: String) {
        val current = step as? Step.Name ?: return
        step = current.copy(room = room)
    }

    /** O aparelho pronto, uma vez só: um segundo toque em "Salvar" não duplica. */
    fun save(): Device? {
        val current = step as? Step.Name ?: return null
        if (saved) return null
        saved = true
        return Device(
            id = newId(),
            name = current.name.trim().ifEmpty { suggestedName(current.type, current.brand) },
            room = current.room.trim(),
            type = current.type,
            brand = current.brand,
            model = current.model,
            driver = current.driver,
        )
    }
}
