package br.renan.renanremote.ui.remote

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.ui.SectionLabel
import br.renan.renanremote.ui.kit.KeyTone
import br.renan.renanremote.ui.kit.RemoteIcons
import br.renan.renanremote.ui.kit.RemoteKey
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteSizes

private val inputs = listOf(
    Key.BLUETOOTH, Key.AUX, Key.OPTICAL, Key.HDMI, Key.HDMI_ARC, Key.USB, Key.TV, Key.COAXIAL,
    Key.HDMI_2, Key.AUX_2, Key.OPTICAL_2, Key.TUNER, Key.FM, Key.AM, Key.CD, Key.DVD, Key.PHONO, Key.LINE,
)
private const val PER_ROW = 4

/** Duas linhas de entradas, com "mais teclas" na última casa. */
private const val INPUTS_SHOWN = PER_ROW * 2 - 1

@Composable
internal fun SoundRemote(pad: Pad, open: (Panel) -> Unit, modifier: Modifier = Modifier) {
    val power = pad.power()
    val previous = pad.first(Key.PREVIOUS, Key.REWIND)
    val next = pad.first(Key.NEXT, Key.FAST_FORWARD)
    val play = pad.first(Key.PLAY_PAUSE, Key.PLAY)
    val tone = listOf(Key.BASS_DOWN, Key.BASS_UP, Key.TREBLE_DOWN, Key.TREBLE_UP)
    val sources = inputs.filter(pad::has).take(INPUTS_SHOWN)
    val fixed = listOf(Key.INPUT, Key.MUTE, Key.VOL_UP, Key.VOL_DOWN, previous, next, play)
    val more = pad.except(power.keys + fixed + tone + sources)

    RemoteBody(modifier, arrangement = Arrangement.SpaceEvenly) {
        TopKeys(pad, power)
        VolumeWheel(pad, previous, next, play)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (tone.any(pad::has)) {
                KeyRow {
                    PadRocker(pad, "Grave", Key.BASS_DOWN, Key.BASS_UP, Modifier.weight(1f))
                    PadRocker(pad, "Agudo", Key.TREBLE_DOWN, Key.TREBLE_UP, Modifier.weight(1f))
                }
            }
            if (sources.isEmpty()) {
                KeyRow { MoreKey(more, open, Modifier.weight(1f)) }
            } else {
                SectionLabel("Entradas", Modifier.fillMaxWidth())
                // Nulo é a casa de "mais teclas".
                (sources + null).chunked(PER_ROW).forEach { row ->
                    KeyRow {
                        row.forEach { key ->
                            if (key == null) {
                                MoreKey(more, open, Modifier.weight(1f))
                            } else {
                                PadLabel(pad, key, key.label.orEmpty(), Modifier.weight(1f))
                            }
                        }
                        repeat(PER_ROW - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

/** A roda do som, no desenho do direcional: volume em cima e embaixo, faixas dos lados, tocar no meio. */
@Composable
private fun VolumeWheel(pad: Pad, previous: Key?, next: Key?, play: Key?) {
    Box(Modifier.size(RemoteSizes.DPad).background(RemotePalette.Key, CircleShape)) {
        @Composable
        fun WheelKey(
            key: Key?,
            icon: ImageVector,
            description: String,
            alignment: Alignment,
            size: Dp = RemoteSizes.RoundKey,
            tone: KeyTone = KeyTone.Ghost,
            repeat: Boolean = false,
        ) {
            RemoteKey(
                description,
                { pad.press(key) },
                Modifier.align(alignment).padding(8.dp).size(size),
                tone,
                CircleShape,
                enabled = pad.has(key),
                repeat = repeat,
                onRepeat = { pad.hold(key) },
            ) {
                Icon(icon, contentDescription = null, Modifier.size(if (repeat) 30.dp else RemoteSizes.KeyIcon))
            }
        }
        WheelKey(Key.VOL_UP, RemoteIcons.Plus, "Volume mais", Alignment.TopCenter, repeat = true)
        WheelKey(Key.VOL_DOWN, RemoteIcons.Minus, "Volume menos", Alignment.BottomCenter, repeat = true)
        WheelKey(previous, RemoteIcons.Rewind, "Anterior", Alignment.CenterStart)
        WheelKey(next, RemoteIcons.Forward, "Próxima", Alignment.CenterEnd)
        // O preenchimento de 8 dp entra no tamanho: o miolo tem os mesmos 100 dp do OK.
        WheelKey(play, RemoteIcons.PlayPause, "Tocar ou pausar", Alignment.Center, RemoteSizes.DPadOk, KeyTone.Accent)
    }
}
