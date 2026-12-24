package br.renan.renanremote.ui.kit

import androidx.compose.ui.graphics.drawscope.DrawScope
import br.renan.renanremote.catalog.DeviceType

// `t` é a fase da animação (0 a 1) ou nulo quando a ilustração está parada.

internal fun DrawScope.sceneArt(type: DeviceType, on: Boolean, t: Float?) = when (type) {
    DeviceType.TV -> tvScene(on)
    DeviceType.AC -> acScene(on, t)
    DeviceType.AUDIO -> soundScene(on, t)
    DeviceType.SET_TOP_BOX -> boxScene(on)
    DeviceType.PROJECTOR -> projectorScene(on)
    DeviceType.FAN -> fanScene(on, t)
    DeviceType.LIGHT -> lightScene(on)
}

internal fun DrawScope.tileArt(type: DeviceType, on: Boolean, t: Float?) = when (type) {
    DeviceType.TV -> tvTile(on)
    DeviceType.AC -> acTile(on, t)
    DeviceType.AUDIO -> soundTile(on, t)
    DeviceType.SET_TOP_BOX -> boxTile(on)
    DeviceType.PROJECTOR -> projectorTile(on)
    DeviceType.FAN -> fanTile(on, t)
    DeviceType.LIGHT -> lightTile(on)
}

internal fun DrawScope.thumbArt(type: DeviceType, on: Boolean, t: Float?) = when (type) {
    DeviceType.TV -> tvThumb(on)
    DeviceType.AC -> acThumb(on, t)
    DeviceType.AUDIO -> soundThumb(on, t)
    DeviceType.SET_TOP_BOX -> boxThumb(on)
    DeviceType.PROJECTOR -> projectorThumb(on)
    DeviceType.FAN -> fanThumb(on, t)
    DeviceType.LIGHT -> lightThumb(on)
}
