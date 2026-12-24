package br.renan.renanremote.ir

/** O que as telas pedem ao emissor infravermelho. Todo envio devolve falso se nada saiu. */
interface IrEmitter {
    /** Verdadeiro se o aparelho tem LED infravermelho. */
    val available: Boolean

    /** Um toque numa tecla do catálogo. */
    fun press(code: IrCode): Boolean

    /** Uma repetição enquanto a tecla do último [press] está segurada. */
    fun hold(code: IrCode): Boolean

    /** O estado do ar Consul; [action] é a tecla que o originou. */
    fun send(state: AcState, action: AcAction): Boolean
}
