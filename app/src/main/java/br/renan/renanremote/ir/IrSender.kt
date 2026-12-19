package br.renan.renanremote.ir

import android.content.Context
import android.hardware.ConsumerIrManager

/** Envia teclas pelo emissor infravermelho do celular. */
class IrSender(context: Context) {
    private val manager =
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    /** Verdadeiro se o aparelho tem LED IR (o POCO X5 Pro tem). */
    val available: Boolean get() = manager?.hasIrEmitter() == true

    /** Transmite a tecla da TV. Falso se o aparelho não tem emissor ou a frequência não é suportada. */
    fun send(key: SamsungKey): Boolean = send(SamsungIr.pattern(SamsungIr.frame(key.command)))

    /** Transmite o estado do ar; [action] é a tecla que o originou. */
    fun send(state: AcState, action: AcAction): Boolean = send(ConsulIr.pattern(state, action))

    /** TV e ar usam a mesma portadora de 38 kHz. */
    private fun send(pattern: IntArray): Boolean {
        val m = manager ?: return false
        if (!m.hasIrEmitter()) return false
        return try {
            m.transmit(carrierFor(m), pattern)
            true
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    /** 38 kHz se o emissor aceitar; senão a faixa suportada mais próxima. */
    private fun carrierFor(m: ConsumerIrManager): Int {
        val ranges = m.carrierFrequencies
        if (ranges.isEmpty()) return SamsungIr.CARRIER_HZ
        if (ranges.any { SamsungIr.CARRIER_HZ in it.minFrequency..it.maxFrequency }) {
            return SamsungIr.CARRIER_HZ
        }
        return ranges.minBy { r ->
            when {
                SamsungIr.CARRIER_HZ < r.minFrequency -> r.minFrequency - SamsungIr.CARRIER_HZ
                SamsungIr.CARRIER_HZ > r.maxFrequency -> SamsungIr.CARRIER_HZ - r.maxFrequency
                else -> 0
            }
        }.minFrequency
    }
}
