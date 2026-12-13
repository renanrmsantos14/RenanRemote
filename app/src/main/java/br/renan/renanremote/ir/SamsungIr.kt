package br.renan.renanremote.ir

/** Teclas da TV Samsung. O número é o byte de comando do protocolo Samsung32 (endereço 0x07). */
enum class SamsungKey(val command: Int) {
    POWER(0x02), SOURCE(0x01), HOME(0x79), MENU(0x1A), INFO(0x1F), BACK(0x58), EXIT(0x2D),
    UP(0x60), DOWN(0x61), LEFT(0x65), RIGHT(0x62), ENTER(0x68),
    VOL_UP(0x07), VOL_DOWN(0x0B), MUTE(0x0F), CH_UP(0x12), CH_DOWN(0x10),
    D0(0x11), D1(0x04), D2(0x05), D3(0x06), D4(0x08), D5(0x09), D6(0x0A), D7(0x0C), D8(0x0D), D9(0x0E),
}

/**
 * Protocolo Samsung32 a 38 kHz. Quadro de 32 bits enviado do bit mais significativo:
 * endereço, endereço invertido, comando, comando invertido. Cada byte vai com os bits espelhados
 * (por isso 0x07 vira 0xE0 e 0x02 vira 0x40, como nos códigos 0xE0E040BF etc.).
 */
object SamsungIr {
    const val CARRIER_HZ = 38_000
    private const val ADDRESS = 0x07

    /** Quadro de 32 bits para um comando. */
    fun frame(command: Int): Int =
        (reverse8(ADDRESS) shl 24) or
            (reverse8(ADDRESS.inv() and 0xFF) shl 16) or
            (reverse8(command) shl 8) or
            reverse8(command.inv() and 0xFF)

    /** Padrão liga/desliga em microssegundos, no formato do ConsumerIrManager.transmit. */
    fun pattern(frame: Int): IntArray {
        val out = ArrayList<Int>(2 + 32 * 2 + 1)
        out += 4500 // cabeçalho: marca
        out += 4500 // cabeçalho: espaço
        for (bit in 31 downTo 0) {
            out += 560 // marca de cada bit
            out += if (((frame shr bit) and 1) == 1) 1690 else 560
        }
        out += 560 // marca final
        return out.toIntArray()
    }

    private fun reverse8(value: Int): Int {
        var v = value and 0xFF
        var r = 0
        repeat(8) {
            r = (r shl 1) or (v and 1)
            v = v shr 1
        }
        return r
    }
}
