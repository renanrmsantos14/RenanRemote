package br.renan.renanremote.ui.add

import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.ui.kit.shortLabel
import br.renan.renanremote.ui.remote.label

private val DeviceType.feminine get() = this == DeviceType.TV || this == DeviceType.LIGHT

/** "a TV", "o ar". */
private val DeviceType.noun: String
    get() = (if (feminine) "a " else "o ") + if (this == DeviceType.TV) "TV" else shortLabel.lowercase()

private val DeviceType.subject get() = noun.replaceFirstChar { it.uppercase() }
private val DeviceType.ofNoun get() = "d$noun"

private val DeviceType.stateOn: String
    get() = if (this == DeviceType.LIGHT) "acesa" else if (feminine) "ligada" else "ligado"

private val DeviceType.stateOff: String
    get() = if (this == DeviceType.LIGHT) "apagada" else if (feminine) "desligada" else "desligado"

internal fun instruction(type: DeviceType, key: Key): String = when (key) {
    // Só liga: com o aparelho ligado nada mudaria e o controle certo levaria um "não".
    Key.POWER_ON, Key.ON -> "Deixe ${type.noun} ${type.stateOff}, aponte e toque"
    Key.POWER_OFF, Key.OFF -> "Deixe ${type.noun} ${type.stateOn}, aponte e toque"
    else -> "Aponte para ${type.noun} e toque"
}

/** O teste de ligar pode ter deixado o aparelho desligado, e desligado ele não responde a mais nada. */
internal fun tiebreakInstruction(type: DeviceType, key: Key): String =
    "Com ${type.noun} ${type.stateOn}, teste ${keyName(key)}"

internal fun question(type: DeviceType, key: Key): String {
    val light = type == DeviceType.LIGHT
    return when (key) {
        Key.POWER -> "${type.subject} ${if (light) "acendeu ou apagou" else "ligou ou desligou"}?"
        Key.POWER_ON, Key.ON -> "${type.subject} ${if (light) "acendeu" else "ligou"}?"
        Key.POWER_OFF, Key.OFF -> "${type.subject} ${if (light) "apagou" else "desligou"}?"
        Key.MUTE -> "${type.subject} ficou sem som?"
        Key.VOL_UP -> "O volume ${type.ofNoun} aumentou?"
        Key.CH_UP -> "O canal ${type.ofNoun} mudou?"
        Key.MENU -> "O menu ${type.ofNoun} abriu?"
        else -> "${type.subject} respondeu?"
    }
}

/** O nome da tecla numa frase de teste; onde o rótulo do controle não serve, outro. */
internal fun keyName(key: Key): String = when (key) {
    Key.POWER -> "Ligar ou desligar"
    Key.HOME -> "Início"
    Key.UP -> "Seta para cima"
    Key.PLAY_PAUSE -> "Tocar ou pausar"
    else -> key.label ?: key.name
}
