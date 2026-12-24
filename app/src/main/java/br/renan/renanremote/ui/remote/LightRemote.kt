package br.renan.renanremote.ui.remote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.ui.SectionLabel
import br.renan.renanremote.ui.kit.RemoteIcons
import br.renan.renanremote.ui.kit.RemoteKey
import br.renan.renanremote.ui.theme.RemoteSizes

/** A cor de verdade de cada tecla de cor; as cheias primeiro, depois os tons. */
private val swatches: Map<Key, Color> = linkedMapOf(
    Key.COLOR_RED to Color(0xFFFF2D2D),
    Key.COLOR_GREEN to Color(0xFF22C55E),
    Key.COLOR_BLUE to Color(0xFF2563EB),
    Key.COLOR_WHITE to Color(0xFFFFFFFF),
    Key.COLOR_WARM_WHITE to Color(0xFFFFD9A0),
    Key.COLOR_NATURAL_WHITE to Color(0xFFFFF1DC),
    Key.COLOR_COOL_WHITE to Color(0xFFDCEBFF),
    Key.COLOR_ORANGE to Color(0xFFFF7A1A),
    Key.COLOR_AMBER to Color(0xFFFFBF00),
    Key.COLOR_YELLOW to Color(0xFFFFE51A),
    Key.COLOR_LIME to Color(0xFFA3E635),
    Key.COLOR_TURQUOISE to Color(0xFF2DD4BF),
    Key.COLOR_CYAN to Color(0xFF22D3EE),
    Key.COLOR_LIGHT_BLUE to Color(0xFF60A5FA),
    Key.COLOR_PURPLE to Color(0xFF9333EA),
    Key.COLOR_VIOLET to Color(0xFF7C3AED),
    Key.COLOR_MAGENTA to Color(0xFFE11DCE),
    Key.COLOR_PINK to Color(0xFFFF6FB5),
    Key.COLOR_LIGHT_RED to Color(0xFFFF6B6B),
    Key.COLOR_LIGHT_GREEN to Color(0xFF86EFAC),
    Key.COLOR_LIGHT_ORANGE to Color(0xFFFFA65C),
    Key.COLOR_LIGHT_PURPLE to Color(0xFFC084FC),
    Key.COLOR_DARK_ORANGE to Color(0xFFD95D00),
    Key.COLOR_DARK_GREEN to Color(0xFF15803D),
    Key.COLOR_DARK_BLUE to Color(0xFF1E3A8A),
    Key.COLOR_DARK_PURPLE to Color(0xFF581C87),
    Key.COLOR_RED_2 to Color(0xFFFF5722),
    Key.COLOR_RED_3 to Color(0xFFFF8A3D),
    Key.COLOR_RED_4 to Color(0xFFFFB02E),
    Key.COLOR_GREEN_2 to Color(0xFF4ADE80),
    Key.COLOR_GREEN_3 to Color(0xFF14B8A6),
    Key.COLOR_GREEN_4 to Color(0xFF0E8C8C),
    Key.COLOR_BLUE_2 to Color(0xFF4F6BF0),
    Key.COLOR_BLUE_3 to Color(0xFF7C5CE0),
    Key.COLOR_BLUE_4 to Color(0xFFA855C8),
)

private const val PER_ROW = 6
private const val COLORS_SHOWN = PER_ROW * 3

@Composable
internal fun LightRemote(pad: Pad, open: (Panel) -> Unit, modifier: Modifier = Modifier) {
    val power = pad.power(preferPair = true)
    val colors = swatches.keys.filter(pad::has).take(COLORS_SHOWN)
    val brightness = listOf(Key.BRIGHT_DOWN, Key.BRIGHT_UP)
    val effects = listOf(Key.FLASH, Key.STROBE, Key.FADE, Key.SMOOTH)
    val more = pad.except(power.keys + brightness + colors + effects)

    RemoteBody(modifier, minHeight = if (colors.size > PER_ROW) 560.dp else 440.dp) {
        ArtCard(DeviceType.LIGHT, Modifier.weight(1f)) {
            // O abajur fica à direita da ilustração: o liga/desliga vai para o outro canto.
            ArtPower(pad, power, Alignment.TopStart, "Acender", "Apagar")
        }
        if (power.off != null) PowerControl(pad, power, onLabel = "Acender", offLabel = "Apagar")
        KeyRow {
            PadRocker(pad, "Brilho", Key.BRIGHT_DOWN, Key.BRIGHT_UP, Modifier.weight(1f), repeat = true)
        }
        if (colors.isNotEmpty()) {
            SectionLabel("Cores", Modifier.fillMaxWidth())
            colors.chunked(PER_ROW).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    row.forEach { Swatch(pad, it) }
                    repeat(PER_ROW - row.size) { Spacer(Modifier.size(RemoteSizes.MinTouch)) }
                }
            }
        }
        KeyRow {
            PadCaption(pad, Key.FLASH, RemoteIcons.Bolt, "Piscar", Modifier.weight(1f))
            PadCaption(pad, Key.STROBE, RemoteIcons.Brightness, "Estrobo", Modifier.weight(1f))
            PadCaption(pad, Key.FADE, RemoteIcons.Swing, "Transição", Modifier.weight(1f))
            PadCaption(pad, Key.SMOOTH, RemoteIcons.Drop, "Suave", Modifier.weight(1f))
            MoreCaption(more, open, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Swatch(pad: Pad, key: Key) {
    RemoteKey(
        key.label,
        { pad.press(key) },
        Modifier.size(RemoteSizes.MinTouch),
        shape = CircleShape,
        background = swatches.getValue(key),
    ) {}
}
