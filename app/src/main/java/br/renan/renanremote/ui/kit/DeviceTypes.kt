package br.renan.renanremote.ui.kit

import androidx.compose.ui.graphics.vector.ImageVector
import br.renan.renanremote.catalog.DeviceType

val DeviceType.label: String
    get() = when (this) {
        DeviceType.TV -> "TV"
        DeviceType.AUDIO -> "Som"
        DeviceType.SET_TOP_BOX -> "Decodificador ou streaming"
        DeviceType.PROJECTOR -> "Projetor"
        DeviceType.FAN -> "Ventilador"
        DeviceType.LIGHT -> "Luz"
        DeviceType.AC -> "Ar-condicionado"
    }

/** Nome curto, para as etapas do assistente, a sugestão de nome e a barra de troca. */
val DeviceType.shortLabel: String
    get() = when (this) {
        DeviceType.SET_TOP_BOX -> "Decodificador"
        DeviceType.AC -> "Ar"
        else -> label
    }

val DeviceType.icon: ImageVector
    get() = when (this) {
        DeviceType.TV -> RemoteIcons.Tv
        DeviceType.AUDIO -> RemoteIcons.Soundbar
        DeviceType.SET_TOP_BOX -> RemoteIcons.StreamingBox
        DeviceType.PROJECTOR -> RemoteIcons.Projector
        DeviceType.FAN -> RemoteIcons.Fan
        DeviceType.LIGHT -> RemoteIcons.Bulb
        DeviceType.AC -> RemoteIcons.Ac
    }
