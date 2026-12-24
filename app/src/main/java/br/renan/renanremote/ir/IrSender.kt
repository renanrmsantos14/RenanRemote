package br.renan.renanremote.ir

import android.content.Context
import android.hardware.ConsumerIrManager
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs

/** Envia teclas pelo emissor infravermelho do celular. */
class IrSender(context: Context) : IrEmitter {
    private val manager =
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    override val available: Boolean get() = manager?.hasIrEmitter() == true

    /** Alterna a cada toque novo; o RC5 e o RC6 usam para distinguir toque de tecla segurada. */
    private var toggle = false

    // O emissor só volta quando o sinal acaba (até 2 s numa gravação longa): a tela não espera por
    // ele. Uma fila só, para os sinais saírem na ordem dos toques.
    private val worker = Executors.newSingleThreadExecutor()
    private val waiting = AtomicInteger()

    override fun press(code: IrCode): Boolean {
        toggle = !toggle
        return send(IrEncoder.encode(code, toggle))
    }

    /** Repetição que chega com um sinal ainda saindo é pulada: segurar a tecla não enche a fila. */
    override fun hold(code: IrCode): Boolean = waiting.get() > 0 || send(IrEncoder.repeat(code, toggle))

    /** A portadora do ar é a mesma da TV. */
    override fun send(state: AcState, action: AcAction): Boolean =
        send(IrSignal(SamsungIr.CARRIER_HZ, ConsulIr.pattern(state, action)))

    /** Põe um sinal pronto na fila. Falso se o aparelho não tem emissor. */
    fun send(signal: IrSignal): Boolean {
        val m = manager ?: return false
        if (!m.hasIrEmitter()) return false
        waiting.incrementAndGet()
        worker.execute {
            try {
                m.transmit(carrierFor(m, signal.carrierHz), signal.pattern)
            } catch (e: IllegalArgumentException) {
                // Sinal que o emissor recusa (o catálogo não tem nenhum: o teste do asset confere).
            } finally {
                waiting.decrementAndGet()
            }
        }
        return true
    }

    /** A portadora pedida, se o emissor aceitar; senão a da faixa suportada mais próxima. */
    private fun carrierFor(m: ConsumerIrManager, wanted: Int): Int =
        m.carrierFrequencies
            .map { wanted.coerceIn(it.minFrequency, it.maxFrequency) }
            .minByOrNull { abs(it - wanted) } ?: wanted
}
