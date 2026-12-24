package br.renan.renanremote.ir

/** Sinal pronto para o emissor: portadora em Hz e durações em µs, alternando ligado e desligado, começando ligado. */
class IrSignal(val carrierHz: Int, val pattern: IntArray)

/** Protocolos do catálogo; [label] é o nome usado nos arquivos do Flipper-IRDB. */
enum class IrProtocol(val label: String) {
    NEC("NEC"),
    NEC_EXT("NECext"),
    NEC42("NEC42"),
    NEC42_EXT("NEC42ext"),
    SAMSUNG32("Samsung32"),
    RC5("RC5"),
    RC5X("RC5X"),
    RC6("RC6"),
    SIRC("SIRC"),
    SIRC15("SIRC15"),
    SIRC20("SIRC20"),
    KASEIKYO("Kaseikyo"),
    RCA("RCA"),
    PIONEER("Pioneer"),
    ;

    companion object {
        fun fromLabel(label: String): IrProtocol? = entries.firstOrNull { it.label == label }
    }
}

/**
 * Uma tecla como o catálogo e os aparelhos salvos guardam: por protocolo (endereço e comando, com
 * o mesmo significado do Flipper) ou bruta (durações gravadas de um controle de verdade).
 */
sealed interface IrCode {
    data class Parsed(val protocol: IrProtocol, val address: Long, val command: Long) : IrCode

    class Raw(val carrierHz: Int, val pattern: IntArray) : IrCode {
        override fun equals(other: Any?): Boolean =
            other is Raw && carrierHz == other.carrierHz && pattern.contentEquals(other.pattern)

        override fun hashCode(): Int = 31 * carrierHz + pattern.contentHashCode()
    }

    /** Uma linha de texto: `P <protocolo> <endereço hex> <comando hex>` ou `R <portadora> <d1,d2,...>`. */
    fun toText(): String = when (this) {
        is Parsed -> "P ${protocol.label} ${address.toString(16).uppercase()} ${command.toString(16).uppercase()}"
        is Raw -> "R $carrierHz ${pattern.joinToString(",")}"
    }

    companion object {
        /** Inverso de [toText]; nulo se a linha não for um código válido. */
        fun parse(text: String): IrCode? {
            val parts = text.trim().split(' ')
            return when {
                parts.size == 4 && parts[0] == "P" -> {
                    val protocol = IrProtocol.fromLabel(parts[1]) ?: return null
                    val address = parts[2].toLongOrNull(16) ?: return null
                    val command = parts[3].toLongOrNull(16) ?: return null
                    Parsed(protocol, address, command)
                }
                parts.size == 3 && parts[0] == "R" -> {
                    val carrier = parts[1].toIntOrNull() ?: return null
                    val pattern = parts[2].split(',').map { it.toIntOrNull()?.takeIf { d -> d > 0 } ?: return null }
                    if (carrier <= 0 || pattern.isEmpty()) null else Raw(carrier, pattern.toIntArray())
                }
                else -> null
            }
        }
    }
}
