package br.renan.renanremote.ir

/**
 * Transforma uma tecla do catálogo no sinal que o controle original emite. Tempos, ordem dos bits e
 * repetição seguem os protocolos como o Flipper os define, que é o significado de endereço e comando.
 */
object IrEncoder {
    /** Pausa que fecha um sinal bruto gravado sem ela. */
    private const val RAW_GAP = 40_000

    /** Menor pausa entre quadros de um protocolo de período fixo, caso o quadro quase encha o período. */
    private const val MIN_GAP = 10_000

    /** Período entre quadros da família NEC, de início a início. */
    private const val NEC_PERIOD = 110_000

    /** A transmissão completa de um toque, já com os quadros mínimos que o aparelho exige, terminando em pausa. */
    fun encode(code: IrCode, toggle: Boolean = false): IrSignal = when (code) {
        is IrCode.Raw -> raw(code)
        is IrCode.Parsed -> {
            val frame = withGap(code.protocol, frame(code, toggle))
            // Sony só obedece a partir de 3 quadros iguais; Pioneer, de 2.
            val times = when (code.protocol) {
                IrProtocol.SIRC, IrProtocol.SIRC15, IrProtocol.SIRC20 -> 3
                IrProtocol.PIONEER -> 2
                else -> 1
            }
            IrSignal(carrier(code.protocol), IntArray(frame.size * times) { frame[it % frame.size] })
        }
    }

    /** O que se envia a cada repetição enquanto a tecla está segurada. */
    fun repeat(code: IrCode, toggle: Boolean = false): IrSignal = when (code) {
        is IrCode.Raw -> raw(code)
        is IrCode.Parsed -> when (code.protocol) {
            // Só a família NEC tem quadro curto de repetição. A Samsung manda o quadro inteiro de novo,
            // que é o que a TV já aceita hoje.
            IrProtocol.NEC, IrProtocol.NEC_EXT, IrProtocol.NEC42, IrProtocol.NEC42_EXT ->
                IrSignal(carrier(code.protocol), intArrayOf(9000, 2250, 560, NEC_PERIOD - 9000 - 2250 - 560))
            else -> IrSignal(carrier(code.protocol), withGap(code.protocol, frame(code, toggle)))
        }
    }

    private fun raw(code: IrCode.Raw): IrSignal =
        IrSignal(code.carrierHz, if (code.pattern.size % 2 == 0) code.pattern else code.pattern + RAW_GAP)

    private fun carrier(protocol: IrProtocol): Int = when (protocol) {
        IrProtocol.RC5, IrProtocol.RC5X, IrProtocol.RC6 -> 36_000
        IrProtocol.SIRC, IrProtocol.SIRC15, IrProtocol.SIRC20, IrProtocol.PIONEER -> 40_000
        else -> 38_000
    }

    /** Acrescenta a pausa que o protocolo deixa depois de um quadro. */
    private fun withGap(protocol: IrProtocol, frame: IntArray): IntArray {
        fun rest(period: Int) = (period - frame.sum()).coerceAtLeast(MIN_GAP)
        return frame + when (protocol) {
            IrProtocol.NEC, IrProtocol.NEC_EXT, IrProtocol.NEC42, IrProtocol.NEC42_EXT -> rest(NEC_PERIOD)
            IrProtocol.SAMSUNG32 -> 46_000
            IrProtocol.RC5, IrProtocol.RC5X, IrProtocol.RC6 -> 27_000
            IrProtocol.SIRC, IrProtocol.SIRC15, IrProtocol.SIRC20 -> rest(45_000)
            IrProtocol.KASEIKYO -> rest(130_000)
            IrProtocol.RCA -> 8_000
            IrProtocol.PIONEER -> 26_000
        }
    }

    /** Um quadro, começando e terminando ligado. Bits fora do alcance do protocolo são ignorados. */
    private fun frame(code: IrCode.Parsed, toggle: Boolean): IntArray {
        val a = code.address
        val c = code.command
        return when (code.protocol) {
            // endereço, ~endereço, comando, ~comando
            IrProtocol.NEC -> nec(a.low(8) or (a.inv().low(8) shl 8) or (c.low(8) shl 16) or (c.inv().low(8) shl 24), 32)
            IrProtocol.NEC_EXT -> nec(a.low(16) or (c.low(16) shl 16), 32)
            // 13 de endereço, 13 invertidos, 8 de comando, 8 invertidos
            IrProtocol.NEC42 ->
                nec(a.low(13) or (a.inv().low(13) shl 13) or (c.low(8) shl 26) or (c.inv().low(8) shl 34), 42)
            IrProtocol.NEC42_EXT -> nec(a.low(26) or (c.low(16) shl 26), 42)
            // endereço duas vezes (sem inverter), comando, ~comando
            IrProtocol.SAMSUNG32 -> pulseDistance(
                4500, 4500, a.low(8) or (a.low(8) shl 8) or (c.low(8) shl 16) or (c.inv().low(8) shl 24), 32,
                550, 550, 1650,
            )
            // 4 de endereço, 8 de comando e os dois invertidos
            IrProtocol.RCA -> pulseDistance(
                4000, 4000, a.low(4) or (c.low(8) shl 4) or (a.inv().low(4) shl 12) or (c.inv().low(8) shl 16), 24,
                500, 1000, 2000,
            )
            // como o NEC, com outros tempos. O Flipper conta 33 bits: o último é só a marca final
            IrProtocol.PIONEER -> pulseDistance(
                8500, 4225, a.low(8) or (a.inv().low(8) shl 8) or (c.low(8) shl 16) or (c.inv().low(8) shl 24), 32,
                500, 500, 1500,
            )
            IrProtocol.KASEIKYO -> pulseDistance(3456, 1728, kaseikyo(a, c), 48, 432, 432, 1296)
            IrProtocol.SIRC -> sirc(c.low(7) or (a.low(5) shl 7), 12)
            IrProtocol.SIRC15 -> sirc(c.low(7) or (a.low(8) shl 7), 15)
            IrProtocol.SIRC20 -> sirc(c.low(7) or (a.low(13) shl 7), 20)
            // No RC5X o segundo bit de partida vai em 0.
            IrProtocol.RC5 -> Manchester.rc5(true, toggle, a.toInt(), c.toInt())
            IrProtocol.RC5X -> Manchester.rc5(false, toggle, a.toInt(), c.toInt())
            IrProtocol.RC6 -> Manchester.rc6(toggle, a.toInt(), c.toInt())
        }
    }

    /**
     * 48 bits: fabricante (16), paridade do fabricante (4), gênero 1 (4), gênero 2 (4), comando (10),
     * id (2) e paridade (8). No endereço do Flipper: id nos bits 24-25, fabricante em 8-23, gêneros em 0-7.
     */
    private fun kaseikyo(address: Long, command: Long): Long {
        val vendor = (address shr 8).low(16)
        val folded = vendor.low(8) xor (vendor shr 8)
        val b2 = (folded.low(4) xor (folded shr 4)) or ((address shr 4).low(4) shl 4)
        val b3 = address.low(4) or (command.low(4) shl 4)
        val b4 = ((address shr 24).low(2) shl 6) or (command shr 4).low(6)
        return vendor or (b2 shl 16) or (b3 shl 24) or (b4 shl 32) or ((b2 xor b3 xor b4) shl 40)
    }

    private fun nec(data: Long, bits: Int) = pulseDistance(9000, 4500, data, bits, 560, 560, 1690)

    /** Cabeçalho, bits do menos significativo ao mais (o valor está na pausa) e marca final. */
    private fun pulseDistance(
        headerMark: Int, headerSpace: Int, data: Long, bits: Int, mark: Int, zero: Int, one: Int,
    ): IntArray {
        val out = IntArray(bits * 2 + 3)
        out[0] = headerMark
        out[1] = headerSpace
        for (i in 0 until bits) {
            out[2 + i * 2] = mark
            out[3 + i * 2] = if ((data shr i) and 1L == 1L) one else zero
        }
        out[out.lastIndex] = mark
        return out
    }

    /** Sony: o valor do bit está na duração da marca; não há marca final. */
    private fun sirc(data: Long, bits: Int): IntArray {
        val out = IntArray(bits * 2 + 1)
        out[0] = 2400
        out[1] = 600
        for (i in 0 until bits) {
            out[2 + i * 2] = if ((data shr i) and 1L == 1L) 1200 else 600
            if (i < bits - 1) out[3 + i * 2] = 600
        }
        return out
    }

    private fun Long.low(bits: Int): Long = this and ((1L shl bits) - 1)
}
