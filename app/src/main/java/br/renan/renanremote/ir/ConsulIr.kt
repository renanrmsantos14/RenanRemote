package br.renan.renanremote.ir

enum class AcMode { COOL, HEAT, FAN, DRY, AUTO }

enum class AcFan { AUTO, LOW, MID, HIGH }

/** Tecla que originou o envio. No modelo A ela vai dentro do quadro, como no controle original. */
enum class AcAction { POWER, TEMP, MODE, FAN }

/**
 * Os dois protocolos que a Consul usa nos splits. O app não tem como saber qual é o do aparelho:
 * quem usa escolhe o que responde.
 */
enum class AcModel(val modes: List<AcMode>, val fans: List<AcFan>, val temps: IntRange) {
    /** Bem Estar CBV/CBY (protocolo Whirlpool, 21 bytes). Liga/desliga é a mesma tecla: o quadro só inverte o estado. */
    A(
        modes = listOf(AcMode.COOL, AcMode.HEAT, AcMode.FAN, AcMode.DRY),
        fans = listOf(AcFan.AUTO, AcFan.LOW, AcFan.MID, AcFan.HIGH),
        temps = 18..32,
    ),

    /** Consul mais antigo (7 bytes repetidos 3 vezes). O quadro diz se o ar fica ligado ou desligado. */
    B(
        modes = listOf(AcMode.COOL, AcMode.HEAT, AcMode.AUTO),
        fans = listOf(AcFan.LOW, AcFan.MID, AcFan.HIGH),
        temps = 18..30,
    );

    /** Verdadeiro se a temperatura vale neste modo (no modelo A, ventilar e seco ignoram). */
    fun usesTemp(mode: AcMode): Boolean = this == B || (mode != AcMode.FAN && mode != AcMode.DRY)

    /** Verdadeiro se a ventilação pode ser escolhida neste modo. */
    fun usesFan(mode: AcMode): Boolean = if (this == A) mode != AcMode.DRY else mode != AcMode.AUTO

    /** Velocidades que o modo aceita: no modelo A, ventilar não tem automático. */
    fun fansFor(mode: AcMode): List<AcFan> = if (this == A && mode == AcMode.FAN) fans - AcFan.AUTO else fans
}

/** O que o controle mostra. Como o ar não responde, é só o que o app enviou por último. */
data class AcState(
    val model: AcModel = AcModel.A,
    val power: Boolean = false,
    val temp: Int = 24,
    val mode: AcMode = AcMode.COOL,
    val fan: AcFan = AcFan.AUTO,
) {
    /** Mesmo estado, ajustado ao que o [model] aceita. */
    fun normalized(): AcState {
        val okMode = if (mode in model.modes) mode else model.modes.first()
        val okFans = model.fansFor(okMode)
        return copy(
            temp = temp.coerceIn(model.temps),
            mode = okMode,
            fan = if (fan in okFans) fan else okFans.first(),
        )
    }
}

/** Monta os quadros do ar Consul. Layout dos bytes conferido contra capturas reais (ver ConsulIrTest). */
object ConsulIr {
    /** Bytes do quadro, na ordem de envio. */
    fun bytes(state: AcState, action: AcAction): IntArray {
        val s = state.normalized()
        return when (s.model) {
            AcModel.A -> bytesA(s, action)
            AcModel.B -> bytesB(s)
        }
    }

    /** Padrão liga/desliga em microssegundos, no formato do ConsumerIrManager.transmit. */
    fun pattern(state: AcState, action: AcAction): IntArray {
        val data = bytes(state, action)
        val out = ArrayList<Int>(360)
        when (state.model) {
            AcModel.A -> {
                // Cabeçalho só no início; três blocos (6, 8 e 7 bytes) separados por uma pausa.
                out += 8950
                out += 4484
                var from = 0
                for (size in intArrayOf(6, 8, 7)) {
                    addBits(out, data, from, size, mark = 597, one = 1649, zero = 533)
                    out += 597
                    out += 7920
                    from += size
                }
            }
            AcModel.B -> repeat(3) {
                // O quadro inteiro vai três vezes, cada uma com o seu cabeçalho.
                out += 9000
                out += 4500
                addBits(out, data, 0, data.size, mark = 560, one = 1690, zero = 560)
                out += 560
                out += 13500
            }
        }
        out.removeAt(out.size - 1) // termina em marca: a última pausa não vai
        return out.toIntArray()
    }

    private fun bytesA(s: AcState, action: AcAction): IntArray {
        val b = IntArray(21)
        b[0] = 0x83
        b[1] = 0x06
        val fan = when {
            s.mode == AcMode.DRY -> 0
            s.fan == AcFan.HIGH -> 1
            s.fan == AcFan.MID -> 2
            s.fan == AcFan.LOW -> 3
            else -> 0
        }
        b[2] = fan or (if (action == AcAction.POWER) 0x04 else 0)
        val mode = when (s.mode) {
            AcMode.HEAT -> 0
            AcMode.DRY -> 3
            AcMode.FAN -> 4
            else -> 2
        }
        // Ventilar e seco mandam a temperatura fixa que o controle original manda.
        val temp = if (s.mode == AcMode.FAN || s.mode == AcMode.DRY) 7 else s.temp - 18
        b[3] = mode or (temp shl 4)
        b[6] = 0x80
        b[13] = xorOf(b, 2, 12)
        b[15] = when (action) {
            AcAction.POWER -> 0x01
            AcAction.TEMP -> 0x02
            AcAction.MODE -> 0x06
            AcAction.FAN -> 0x11
        }
        b[20] = xorOf(b, 14, 19)
        return b
    }

    /** Temperatura do modelo B: graus Fahrenheit menos 64, na tabela do controle original (18 a 30 °C). */
    private val TEMP_B = intArrayOf(0, 2, 4, 6, 8, 10, 12, 13, 14, 16, 18, 20, 22)

    private fun bytesB(s: AcState): IntArray {
        val b = IntArray(7)
        b[0] = 0x18
        b[1] = if (s.power) 0x80 or TEMP_B[s.temp - 18] else 0
        val mode = when (s.mode) {
            AcMode.COOL -> 1
            AcMode.HEAT -> 2
            else -> 0
        }
        val fan = when {
            !s.model.usesFan(s.mode) -> 0
            s.fan == AcFan.MID -> 1
            s.fan == AcFan.HIGH -> 2
            else -> 0
        }
        b[4] = mode or (fan shl 4)
        b[6] = (0..5).sumOf { b[it] } and 0xFF
        return b
    }

    private fun xorOf(b: IntArray, from: Int, to: Int): Int {
        var r = 0
        for (i in from..to) r = r xor b[i]
        return r
    }

    /** Cada byte vai do bit menos significativo para o mais significativo. */
    private fun addBits(out: MutableList<Int>, data: IntArray, from: Int, count: Int, mark: Int, one: Int, zero: Int) {
        for (i in from until from + count) {
            for (bit in 0 until 8) {
                out += mark
                out += if (((data[i] shr bit) and 1) == 1) one else zero
            }
        }
    }
}
