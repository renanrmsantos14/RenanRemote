package br.renan.renanremote.ir

import kotlin.math.abs
import kotlin.math.max

/** Comparação tolerante de sinais: diz se duas gravações são a mesma tecla. */
object IrMatch {
    /** Pausa que separa quadros. Fica abaixo dos 8 ms da RCA e acima de qualquer cabeçalho (até 4,5 ms). */
    private const val FRAME_GAP = 7_000

    /** Quadros de repetição (NEC: 3 durações; Samsung: 5) não carregam a tecla. */
    private const val REPEAT_FRAME_MAX = 5

    private const val CARRIER_TOLERANCE_HZ = 2_500

    /** O sinal sem a pausa final, sem quadros repetidos e sem quadros de repetição. */
    fun normalize(signal: IrSignal): IntArray {
        val pattern = signal.pattern
        val out = ArrayList<Int>(pattern.size)
        var previous: IntArray? = null
        var start = 0
        var gapBefore = 0
        // Só as posições ímpares são pausas.
        for (end in 1..pattern.size step 2) {
            val last = end >= pattern.size - 1
            if (!last && pattern[end] < FRAME_GAP) continue
            val segment = pattern.copyOfRange(start, minOf(end, pattern.size))
            val kept = previous
            if (kept == null || (segment.size > REPEAT_FRAME_MAX && !close(kept, segment))) {
                if (kept != null) out += gapBefore
                segment.forEach { out += it }
                previous = segment
            }
            if (last) break
            gapBefore = pattern[end]
            start = end + 1
        }
        return out.toIntArray()
    }

    /** Mesma quantidade de durações, cada par a menos de max(25%, 150 µs), e portadoras próximas. */
    fun same(a: IrSignal, b: IrSignal): Boolean =
        abs(a.carrierHz - b.carrierHz) <= CARRIER_TOLERANCE_HZ && close(normalize(a), normalize(b))

    private fun close(a: IntArray, b: IntArray): Boolean =
        a.size == b.size && a.indices.all { abs(a[it] - b[it]) < max(max(a[it], b[it]) / 4, 150) }
}
