package br.renan.renanremote.ir

import android.content.Context
import android.hardware.ConsumerIrManager
import kotlin.math.abs

/** Envia teclas pelo emissor infravermelho do celular. */
class IrSender(context: Context) {
    private val manager =
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    /** Verdadeiro se o aparelho tem LED IR (o POCO X5 Pro tem). */
    val available: Boolean get() = manager?.hasIrEmitter() == true

    /** Alterna a cada toque novo; o RC5 e o RC6 usam para distinguir toque de tecla segurada. */
    private var toggle = false

    /** Um toque numa tecla do catálogo. */
    fun press(code: IrCode): Boolean {
        toggle = !toggle
        return send(IrEncoder.encode(code, toggle))
    }

    /** Uma repetição enquanto a tecla do último [press] está segurada. */
    fun hold(code: IrCode): Boolean = send(IrEncoder.repeat(code, toggle))

    /** Transmite a tecla da TV. Falso se o aparelho não tem emissor ou a frequência não é suportada. */
    fun send(key: SamsungKey): Boolean =
        send(IrSignal(SamsungIr.CARRIER_HZ, SamsungIr.pattern(SamsungIr.frame(key.command))))

    /** Transmite o estado do ar; [action] é a tecla que o originou. A portadora é a mesma da TV. */
    fun send(state: AcState, action: AcAction): Boolean =
        send(IrSignal(SamsungIr.CARRIER_HZ, ConsulIr.pattern(state, action)))

    /** Transmite um sinal pronto. Falso se o aparelho não tem emissor ou recusar o sinal. */
    fun send(signal: IrSignal): Boolean {
        val m = manager ?: return false
        if (!m.hasIrEmitter()) return false
        return try {
            m.transmit(carrierFor(m, signal.carrierHz), signal.pattern)
            true
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    /** A portadora pedida, se o emissor aceitar; senão a da faixa suportada mais próxima. */
    private fun carrierFor(m: ConsumerIrManager, wanted: Int): Int {
        val ranges = m.carrierFrequencies
        if (ranges.isEmpty() || ranges.any { wanted in it.minFrequency..it.maxFrequency }) return wanted
        return ranges
            .map { wanted.coerceIn(it.minFrequency, it.maxFrequency) }
            .minBy { abs(it - wanted) }
    }
}
