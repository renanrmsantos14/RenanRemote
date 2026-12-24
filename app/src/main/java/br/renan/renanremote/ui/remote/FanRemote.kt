package br.renan.renanremote.ui.remote

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.ui.SectionLabel
import br.renan.renanremote.ui.kit.RemoteIcons

@Composable
internal fun FanRemote(pad: Pad, open: (Panel) -> Unit, modifier: Modifier = Modifier) {
    val power = pad.power()
    val levels = listOf(Key.SPEED_1, Key.SPEED_2, Key.SPEED_3)
    val faster = pad.first(Key.SPEED_UP, Key.FAN_UP)
    val slower = pad.first(Key.SPEED_DOWN, Key.FAN_DOWN)
    val cycle = pad.first(Key.SPEED, Key.FAN_SPEED)
    val speed = when {
        levels.any(pad::has) -> levels
        faster != null || slower != null -> listOf(faster, slower)
        else -> listOf(cycle)
    }
    val oscillate = pad.first(Key.OSCILLATE, Key.SWING)
    val more = pad.except(power.keys + speed + listOf(oscillate, Key.TIMER, Key.MODE, Key.LIGHT))

    RemoteBody(modifier, minHeight = 440.dp) {
        ArtCard(DeviceType.FAN, Modifier.weight(1f)) {
            ArtPower(pad, power)
        }
        if (power.off != null) PowerControl(pad, power)
        // O balancim já leva o nome: o rótulo do grupo o repetiria.
        val rocker = speed != levels && (faster != null || slower != null)
        if (!rocker) SectionLabel("Velocidade", Modifier.fillMaxWidth())
        KeyRow {
            when {
                speed == levels -> levels.forEachIndexed { index, key ->
                    PadLabel(pad, key, "${index + 1}", Modifier.weight(1f), mono = true)
                }
                rocker -> PadRocker(pad, "Velocidade", slower, faster, Modifier.weight(1f))
                else -> PadLabel(pad, cycle, "Trocar velocidade", Modifier.weight(1f))
            }
        }
        KeyRow {
            PadCaption(pad, oscillate, RemoteIcons.Swing, "Oscilar", Modifier.weight(1f))
            PadCaption(pad, Key.TIMER, RemoteIcons.Timer, "Timer", Modifier.weight(1f))
            PadCaption(pad, Key.MODE, RemoteIcons.Fan, "Modo", Modifier.weight(1f))
            PadCaption(pad, Key.LIGHT, RemoteIcons.Bulb, "Luz", Modifier.weight(1f))
            MoreCaption(more, open, Modifier.weight(1f))
        }
    }
}
