package br.renan.renanremote.ui.remote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.catalog.ProfileKey
import br.renan.renanremote.ui.kit.CaptionKey
import br.renan.renanremote.ui.kit.CircleKey
import br.renan.renanremote.ui.kit.DPad
import br.renan.renanremote.ui.kit.DPadKey
import br.renan.renanremote.ui.kit.IconKey
import br.renan.renanremote.ui.kit.KeyTone
import br.renan.renanremote.ui.kit.LabelKey
import br.renan.renanremote.ui.kit.PowerKey
import br.renan.renanremote.ui.kit.RemoteIcons
import br.renan.renanremote.ui.kit.Rocker
import br.renan.renanremote.ui.kit.RockerOrientation
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteSizes

// Peças do kit ligadas a uma tecla do controle: sem a tecla, ficam apagadas.

@Composable
internal fun PadIcon(pad: Pad, key: Key?, icon: ImageVector, description: String, modifier: Modifier = Modifier) {
    IconKey(icon, description, { pad.press(key) }, modifier, enabled = pad.has(key))
}

@Composable
internal fun PadLabel(
    pad: Pad,
    key: Key?,
    text: String,
    modifier: Modifier = Modifier,
    mono: Boolean = false,
    tone: KeyTone = KeyTone.Normal,
) {
    LabelKey(text, { pad.press(key) }, modifier, tone, pad.has(key), mono)
}

@Composable
internal fun PadCircle(pad: Pad, key: Key?, icon: ImageVector, description: String) {
    CircleKey(icon, description, { pad.press(key) }, enabled = pad.has(key))
}

@Composable
internal fun PadCaption(pad: Pad, key: Key?, icon: ImageVector, caption: String, modifier: Modifier = Modifier) {
    CaptionKey(icon, caption, { pad.press(key) }, modifier, enabled = pad.has(key))
}

/** Balancim deitado. Só volume, canal, brilho e trapézio repetem ao segurar. */
@Composable
internal fun PadRocker(
    pad: Pad,
    label: String,
    down: Key?,
    up: Key?,
    modifier: Modifier = Modifier,
    repeat: Boolean = false,
    downIcon: ImageVector = RemoteIcons.Minus,
    upIcon: ImageVector = RemoteIcons.Plus,
) {
    Rocker(
        label,
        onIncrease = { pad.press(up) },
        onDecrease = { pad.press(down) },
        modifier = modifier,
        orientation = RockerOrientation.Horizontal,
        increaseIcon = upIcon,
        decreaseIcon = downIcon,
        increaseEnabled = pad.has(up),
        decreaseEnabled = pad.has(down),
        repeat = repeat,
        onIncreaseRepeat = { pad.hold(up) },
        onDecreaseRepeat = { pad.hold(down) },
    )
}

private val directions = mapOf(
    DPadKey.Up to Key.UP,
    DPadKey.Down to Key.DOWN,
    DPadKey.Left to Key.LEFT,
    DPadKey.Right to Key.RIGHT,
    DPadKey.Ok to Key.OK,
)

internal val dpadKeys: Collection<Key> = directions.values

@Composable
internal fun PadDPad(pad: Pad) {
    DPad(
        onKey = { pad.press(directions.getValue(it)) },
        enabled = directions.filterValues(pad::has).keys,
        onRepeat = { pad.hold(directions.getValue(it)) },
    )
}

/** Liga/desliga do controle: uma tecla só, ou ligar e desligar separados ([off] preenchido). */
internal data class Power(val on: Key?, val off: Key?) {
    val keys get() = listOf(on, off)
}

/** Com [preferPair], ligar e desligar separados valem mais que o liga/desliga (projetor e luz). */
internal fun Pad.power(preferPair: Boolean = false): Power {
    val pair = listOf(Power(Key.POWER_ON, Key.POWER_OFF), Power(Key.ON, Key.OFF))
        .firstOrNull { has(it.on) && has(it.off) }
    if (pair != null && (preferPair || !has(Key.POWER))) return pair
    return Power(first(Key.POWER, Key.POWER_ON, Key.ON, Key.POWER_OFF, Key.OFF), null)
}

@Composable
internal fun PowerControl(
    pad: Pad,
    power: Power,
    modifier: Modifier = Modifier,
    diameter: Dp = RemoteSizes.PowerKey,
    background: Color = RemotePalette.Key,
    onLabel: String = "Ligar",
    offLabel: String = "Desligar",
) {
    if (power.off == null) {
        val description = when (power.on) {
            Key.POWER_ON, Key.ON -> onLabel
            Key.POWER_OFF, Key.OFF -> offLabel
            else -> "Ligar ou desligar"
        }
        PowerKey(
            { pad.press(power.on) },
            modifier,
            diameter,
            enabled = pad.has(power.on),
            background = background,
            description = description,
        )
    } else {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LabelKey(onLabel, { pad.press(power.on) }, Modifier.width(PairKeyWidth))
            LabelKey(offLabel, { pad.press(power.off) }, Modifier.width(PairKeyWidth), tone = KeyTone.Danger)
        }
    }
}

private val PairKeyWidth = 88.dp

/** Primeira linha de TV, som e projetor: entrada, liga/desliga no meio e mudo. */
@Composable
internal fun TopKeys(pad: Pad, power: Power) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PadCircle(pad, Key.INPUT, RemoteIcons.Source, "Entrada")
        PowerControl(pad, power)
        PadCircle(pad, Key.MUTE, RemoteIcons.Mute, "Mudo")
    }
}

/** Liga/desliga de uma tecla só, sobre a ilustração. O par de ligar e desligar vai fora do cartão. */
@Composable
internal fun BoxScope.ArtPower(
    pad: Pad,
    power: Power,
    alignment: Alignment = Alignment.TopEnd,
    onLabel: String = "Ligar",
    offLabel: String = "Desligar",
) {
    if (power.off != null) return
    PowerControl(
        pad, power, Modifier.align(alignment).padding(16.dp),
        diameter = RemoteSizes.RoundKey, background = RemotePalette.KeyOnArt, onLabel = onLabel, offLabel = offLabel,
    )
}

@Composable
internal fun MoreKey(keys: List<ProfileKey>, open: (Panel) -> Unit, modifier: Modifier = Modifier) {
    IconKey(RemoteIcons.More, "Mais teclas", { open(Panel.More(keys)) }, modifier, enabled = keys.isNotEmpty())
}

@Composable
internal fun MoreCaption(keys: List<ProfileKey>, open: (Panel) -> Unit, modifier: Modifier = Modifier) {
    CaptionKey(RemoteIcons.More, "Mais", { open(Panel.More(keys)) }, modifier, enabled = keys.isNotEmpty())
}
