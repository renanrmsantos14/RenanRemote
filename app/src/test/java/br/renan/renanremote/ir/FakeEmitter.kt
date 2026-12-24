package br.renan.renanremote.ir

/** Emissor de mentira para testes e prints: guarda o que foi enviado. */
class FakeEmitter(override val available: Boolean = true) : IrEmitter {
    val pressed = mutableListOf<IrCode>()
    val held = mutableListOf<IrCode>()
    val states = mutableListOf<Pair<AcState, AcAction>>()

    override fun press(code: IrCode): Boolean = available.also { if (it) pressed += code }

    override fun hold(code: IrCode): Boolean = available.also { if (it) held += code }

    override fun send(state: AcState, action: AcAction): Boolean = available.also { if (it) states += state to action }
}
