package br.renan.renanremote.ir

import android.content.Context
import android.hardware.ConsumerIrManager

/** Envia teclas pelo emissor infravermelho do celular. */
class IrSender(context: Context) {
    private val manager =
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    /** Verdadeiro se o aparelho tem LED IR (o POCO X5 Pro tem). */
    val available: Boolean get() = manager?.hasIrEmitter() == true

    /** Transmite a tecla. Falso se o aparelho não tem emissor ou a frequência não é suportada. */
    fun send(key: SamsungKey): Boolean {
        val m = manager ?: return false
        if (!m.hasIrEmitter()) return false
        return try {
            m.transmit(carrierFor(m), SamsungIr.pattern(SamsungIr.frame(key.command)))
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
