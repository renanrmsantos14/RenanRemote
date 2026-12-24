package br.renan.renanremote.ui.remote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.ui.kit.RemoteIcons
import br.renan.renanremote.ui.theme.RemoteSizes

@Composable
internal fun ProjectorRemote(pad: Pad, open: (Panel) -> Unit, modifier: Modifier = Modifier) {
    val power = pad.power(preferPair = true)
    val back = pad.first(Key.BACK, Key.EXIT)
    val zoomIn = pad.first(Key.ZOOM_IN, Key.ZOOM)
    val hasKeystoneSteps = pad.has(Key.KEYSTONE_DOWN) || pad.has(Key.KEYSTONE_UP)
    val fixed = listOf(
        Key.INPUT, Key.MUTE, back, Key.MENU, Key.FREEZE, Key.BLANK, Key.VOL_UP, Key.VOL_DOWN, Key.ZOOM_OUT, zoomIn,
    )
    val keystone = if (hasKeystoneSteps) listOf(Key.KEYSTONE_DOWN, Key.KEYSTONE_UP) else listOf(Key.KEYSTONE)
    val more = pad.except(power.keys + fixed + keystone + dpadKeys)

    RemoteBody(modifier, arrangement = Arrangement.SpaceEvenly) {
        TopKeys(pad, power)
        PadDPad(pad)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KeyRow {
                PadIcon(pad, back, RemoteIcons.Back, "Voltar", Modifier.weight(1f))
                PadIcon(pad, Key.MENU, RemoteIcons.Menu, "Menu", Modifier.weight(1f))
                PadLabel(pad, Key.FREEZE, "Congelar", Modifier.weight(1f))
                PadLabel(pad, Key.BLANK, "Tela preta", Modifier.weight(1f))
            }
            KeyRow {
                PadRocker(pad, "Volume", Key.VOL_DOWN, Key.VOL_UP, Modifier.weight(1f), repeat = true)
                PadRocker(pad, "Zoom", Key.ZOOM_OUT, zoomIn, Modifier.weight(1f))
            }
            KeyRow {
                if (!hasKeystoneSteps && pad.has(Key.KEYSTONE)) {
                    PadLabel(pad, Key.KEYSTONE, "Trapézio", Modifier.weight(1f))
                } else {
                    PadRocker(pad, "Trapézio", Key.KEYSTONE_DOWN, Key.KEYSTONE_UP, Modifier.weight(1f), repeat = true)
                }
                // Fica ao lado do balancim: mesma altura.
                MoreKey(more, open, Modifier.weight(1f).height(RemoteSizes.TallKeyHeight))
            }
        }
    }
}
