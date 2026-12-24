package br.renan.renanremote.catalog

import br.renan.renanremote.ir.IrCode
import br.renan.renanremote.ir.IrEncoder
import br.renan.renanremote.ir.IrMatch
import br.renan.renanremote.ir.IrSignal

/** Um passo do teste do assistente: a tecla [key] com o código [code], comum aos [profiles]. */
class Candidate(val key: Key, val code: IrCode, val profiles: List<Profile>)

/** O que o assistente de adicionar aparelho testa, e em que ordem. */
object Candidates {
    /** Teclas de teste por tipo, em ordem de preferência: vale a primeira que o perfil tiver. */
    fun testKeys(type: DeviceType): List<Key> = when (type) {
        DeviceType.TV, DeviceType.AUDIO -> listOf(Key.POWER, Key.POWER_ON, Key.POWER_OFF, Key.MUTE, Key.VOL_UP)
        DeviceType.SET_TOP_BOX -> listOf(Key.POWER, Key.POWER_ON, Key.POWER_OFF, Key.MUTE, Key.OK)
        DeviceType.PROJECTOR -> listOf(Key.POWER, Key.POWER_ON, Key.POWER_OFF, Key.MENU)
        DeviceType.FAN -> listOf(Key.POWER, Key.POWER_ON, Key.POWER_OFF, Key.SPEED, Key.SPEED_UP, Key.OSCILLATE)
        DeviceType.LIGHT -> listOf(Key.ON, Key.POWER, Key.POWER_ON, Key.OFF)
        DeviceType.AC -> listOf(Key.POWER, Key.ON, Key.OFF, Key.COOL, Key.MODE)
    }

    /** Teclas do dia a dia que valem uma segunda pergunta quando os perfis discordam nelas. */
    private fun refineKeys(type: DeviceType): List<Key> = when (type) {
        DeviceType.TV, DeviceType.SET_TOP_BOX ->
            listOf(Key.VOL_UP, Key.MUTE, Key.CH_UP, Key.MENU, Key.OK, Key.HOME, Key.INPUT, Key.BACK, Key.UP)
        DeviceType.AUDIO -> listOf(Key.VOL_UP, Key.MUTE, Key.INPUT, Key.BLUETOOTH, Key.PLAY_PAUSE)
        DeviceType.PROJECTOR -> listOf(Key.MENU, Key.INPUT, Key.OK, Key.VOL_UP, Key.UP)
        DeviceType.FAN -> listOf(Key.SPEED, Key.SPEED_UP, Key.OSCILLATE, Key.TIMER, Key.MODE)
        DeviceType.LIGHT -> listOf(Key.OFF, Key.BRIGHT_UP, Key.COLOR_RED, Key.COLOR_WHITE)
        DeviceType.AC -> listOf(Key.OFF, Key.COOL, Key.TEMP_UP, Key.MODE)
    }

    /**
     * Códigos distintos da tecla de teste entre [profiles], do que mais controles usam ao mais raro.
     * Serve para uma marca e para a busca automática (todos os perfis do tipo). Perfil sem nenhuma
     * tecla de teste fica de fora.
     */
    fun of(profiles: List<Profile>): List<Candidate> {
        val groups = Groups()
        for (profile in profiles) {
            val (key, code) = testKeys(profile.type)
                .firstNotNullOfOrNull { key -> profile.code(key)?.let { key to it } } ?: continue
            groups.add(key, code, profile)
        }
        return groups.candidates()
    }

    /**
     * Depois do "funcionou": se os [profiles] que sobraram discordam numa tecla do dia a dia ainda
     * não perguntada ([asked]), devolve essa tecla com um candidato por código. Perfil que não tem a
     * tecla entra em todos, porque não contradiz nenhum. Nulo quando não há mais o que perguntar.
     */
    fun refine(profiles: List<Profile>, asked: Set<Key>): List<Candidate>? {
        val type = profiles.firstOrNull()?.type ?: return null
        for (key in refineKeys(type)) {
            if (key in asked) continue
            val groups = Groups()
            val without = mutableListOf<Profile>()
            for (profile in profiles) {
                val code = profile.code(key)
                if (code == null) without += profile else groups.add(key, code, profile)
            }
            val options = groups.candidates()
            if (options.size > 1) return options.map { Candidate(it.key, it.code, it.profiles + without) }
        }
        return null
    }

    /**
     * Um controle só com a união das teclas de [profiles]; onde eles discordam, vale o código da
     * maioria. Marca, modelo e origem são os do primeiro.
     */
    fun merge(profiles: List<Profile>): Profile {
        val first = profiles.first()
        if (profiles.size == 1) return first
        // Tecla sem id se junta pelo nome original.
        val slots = LinkedHashMap<String, Pair<ProfileKey, Groups>>()
        for (profile in profiles) {
            for (entry in profile.keys) {
                val slot = entry.key?.name ?: " ${entry.name.lowercase()}"
                val (_, groups) = slots.getOrPut(slot) { entry to Groups() }
                groups.add(entry.key ?: Key.OK, entry.code, profile)
            }
        }
        // Com id a tela tem um lugar só e vale a maioria; sem id, cada código diferente é uma tecla.
        val keys = slots.values.flatMap { (entry, groups) ->
            val codes = groups.candidates().map { it.code }
            (if (entry.key != null) codes.take(1) else codes).map { entry.copy(code = it) }
        }
        return first.copy(keys = keys)
    }

    /** Junta perfis pelo mesmo código, comparando o sinal com tolerância: gravação bruta também conta. */
    private class Groups {
        private class Group(val key: Key, var code: IrCode, var signals: List<IrSignal>, val profiles: MutableList<Profile>)

        private val groups = ArrayList<Group>()

        fun add(key: Key, code: IrCode, profile: Profile) {
            val signals = signals(code)
            val same = groups.filter { group ->
                group.code == code || group.signals.any { a -> signals.any { b -> IrMatch.same(a, b) } }
            }
            val group = same.firstOrNull() ?: Group(key, code, signals, mutableListOf()).also { groups += it }
            // Duas gravações de RC5 ou RC6 que só o código por protocolo mostra serem a mesma tecla.
            for (other in same.drop(1)) {
                group.profiles += other.profiles
                groups -= other
            }
            group.profiles += profile
            // O código por protocolo tem tempos exatos; fica no lugar de uma gravação.
            if (group.code is IrCode.Raw && code is IrCode.Parsed) {
                group.code = code
                group.signals = signals
            }
        }

        /** RC5 e RC6 alternam um bit a cada toque: a gravação pode ter pego qualquer um dos dois. */
        private fun signals(code: IrCode): List<IrSignal> {
            val plain = IrEncoder.encode(code)
            val toggled = IrEncoder.encode(code, toggle = true)
            return if (toggled.pattern.contentEquals(plain.pattern)) listOf(plain) else listOf(plain, toggled)
        }

        /** Do grupo com mais perfis ao menor; no empate, a ordem em que apareceram. */
        fun candidates(): List<Candidate> =
            groups.sortedByDescending { it.profiles.size }.map { Candidate(it.key, it.code, it.profiles) }
    }
}
