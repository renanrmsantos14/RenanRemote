package br.renan.renanremote.ui.remote

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.catalog.ProfileKey
import br.renan.renanremote.ir.IrEmitter

/** O que o topo mostra: o último comando e um carimbo que muda a cada envio (pisca a luz). */
@Stable
internal class SendStatus {
    var command by mutableStateOf<String?>(null)
        private set
    var stamp by mutableLongStateOf(0L)
        private set

    fun report(sent: Boolean, label: String) {
        if (sent) {
            command = label
            stamp++
        } else {
            command = "Não enviou"
        }
    }
}

/** As teclas do controle salvo: o que existe e o envio de cada uma. */
internal class Pad(
    private val keys: List<ProfileKey>,
    private val emitter: IrEmitter,
    private val status: SendStatus,
) {
    // Ao contrário: com id repetido vale a primeira tecla, como em `Driver.Keys.code`.
    private val byKey = keys.asReversed().filter { it.key != null }.associateBy { it.key }

    fun has(key: Key?): Boolean = key in byKey

    /** A primeira de [candidates] que o controle tem. */
    fun first(vararg candidates: Key): Key? = candidates.firstOrNull { has(it) }

    fun press(key: Key?) {
        byKey[key]?.let(::press)
    }

    fun press(key: ProfileKey) = status.report(emitter.press(key.code), key.label)

    fun hold(key: Key?) {
        byKey[key]?.let { status.report(emitter.hold(it.code), it.label) }
    }

    /** Tudo o que não está em [shown], na ordem do controle. */
    fun except(shown: Collection<Key?>): List<ProfileKey> {
        val placed = shown.mapNotNull { byKey[it] }.toSet()
        return keys.filterNot { it in placed }
    }
}
