package br.renan.renanremote.ui.remote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.ui.kit.LabelKey
import br.renan.renanremote.ui.kit.RemoteIcons

/** TV, decodificador e streaming. */
@Composable
internal fun TvRemote(pad: Pad, open: (Panel) -> Unit, modifier: Modifier = Modifier) {
    val power = pad.power()
    val back = pad.first(Key.BACK, Key.EXIT)
    val play = pad.first(Key.PLAY_PAUSE, Key.PLAY)
    val fixed = listOf(
        Key.INPUT, Key.MUTE, back, Key.HOME, Key.MENU, Key.VOL_UP, Key.VOL_DOWN, Key.CH_UP, Key.CH_DOWN,
        Key.REWIND, play, Key.FAST_FORWARD,
    )
    val more = pad.except(power.keys + fixed + dpadKeys + numberKeys)

    RemoteBody(modifier, arrangement = Arrangement.SpaceEvenly) {
        TopKeys(pad, power)
        PadDPad(pad)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KeyRow {
                PadIcon(pad, back, RemoteIcons.Back, "Voltar", Modifier.weight(1f))
                PadIcon(pad, Key.HOME, RemoteIcons.Home, "Menu inicial", Modifier.weight(1f))
                PadIcon(pad, Key.MENU, RemoteIcons.Menu, "Menu", Modifier.weight(1f))
                LabelKey(
                    "123",
                    { open(Panel.Numbers) },
                    Modifier.weight(1f),
                    enabled = numberKeys.any(pad::has),
                    mono = true,
                    description = "Teclado numérico",
                )
            }
            KeyRow {
                PadRocker(pad, "Volume", Key.VOL_DOWN, Key.VOL_UP, Modifier.weight(1f), repeat = true)
                PadRocker(
                    pad, "Canal", Key.CH_DOWN, Key.CH_UP, Modifier.weight(1f),
                    repeat = true, downIcon = RemoteIcons.Down, upIcon = RemoteIcons.Up,
                )
            }
            KeyRow {
                PadIcon(pad, Key.REWIND, RemoteIcons.Rewind, "Retroceder", Modifier.weight(1f))
                PadIcon(pad, play, RemoteIcons.PlayPause, "Tocar ou pausar", Modifier.weight(1f))
                PadIcon(pad, Key.FAST_FORWARD, RemoteIcons.Forward, "Avançar", Modifier.weight(1f))
                MoreKey(more, open, Modifier.weight(1f))
            }
        }
    }
}
