package br.renan.renanremote.ui.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import br.renan.renanremote.ui.theme.RemoteMotion
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteSizes
import br.renan.renanremote.ui.theme.RemoteType

enum class RockerOrientation { Vertical, Horizontal }

private val EndSize = 52.dp

/**
 * Balancim: um rótulo entre duas pontas, que repetem ao segurar se [repeat].
 * Vertical: aumentar em cima. Horizontal: aumentar à direita (como Volume e Canal no controle da TV).
 */
@Composable
fun Rocker(
    label: String,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    modifier: Modifier = Modifier,
    orientation: RockerOrientation = RockerOrientation.Vertical,
    increaseIcon: ImageVector = RemoteIcons.Plus,
    decreaseIcon: ImageVector = RemoteIcons.Minus,
    increaseEnabled: Boolean = true,
    decreaseEnabled: Boolean = true,
    increaseDescription: String = "$label mais",
    decreaseDescription: String = "$label menos",
    repeat: Boolean = true,
    onIncreaseRepeat: () -> Unit = onIncrease,
    onDecreaseRepeat: () -> Unit = onDecrease,
) {
    RockerFrame(
        label = label,
        orientation = orientation,
        enabled = increaseEnabled || decreaseEnabled,
        modifier = modifier,
        increase = {
            CircleKey(
                increaseIcon, increaseDescription, onIncrease, diameter = EndSize,
                tone = KeyTone.Ghost, enabled = increaseEnabled, repeat = repeat, onRepeat = onIncreaseRepeat,
            )
        },
        decrease = {
            CircleKey(
                decreaseIcon, decreaseDescription, onDecrease, diameter = EndSize,
                tone = KeyTone.Ghost, enabled = decreaseEnabled, repeat = repeat, onRepeat = onDecreaseRepeat,
            )
        },
    )
}

/** Desenho do balancim, sem toque. */
@Composable
fun RockerFace(
    label: String,
    modifier: Modifier = Modifier,
    orientation: RockerOrientation = RockerOrientation.Vertical,
    increaseIcon: ImageVector = RemoteIcons.Plus,
    decreaseIcon: ImageVector = RemoteIcons.Minus,
    increasePressed: Boolean = false,
    decreasePressed: Boolean = false,
    enabled: Boolean = true,
) {
    val end: @Composable (ImageVector, Boolean) -> Unit = { icon, pressed ->
        KeyFace(pressed, Modifier.size(EndSize), enabled, KeyTone.Ghost, CircleShape) { KeyIcon(icon) }
    }
    RockerFrame(
        label,
        orientation,
        enabled,
        modifier,
        increase = { end(increaseIcon, increasePressed) },
        decrease = { end(decreaseIcon, decreasePressed) },
    )
}

@Composable
private fun RockerFrame(
    label: String,
    orientation: RockerOrientation,
    enabled: Boolean,
    modifier: Modifier,
    increase: @Composable () -> Unit,
    decrease: @Composable () -> Unit,
) {
    val text: @Composable (Modifier) -> Unit = { textModifier ->
        KeyText(
            label,
            RemoteType.Secondary,
            textModifier.alpha(if (enabled) 1f else RemoteMotion.DISABLED_ALPHA),
            RemotePalette.TextSecondary,
        )
    }
    val frame = modifier.background(RemotePalette.Key, RemoteShapes.Key)
    if (orientation == RockerOrientation.Horizontal) {
        Box(
            modifier = frame.defaultMinSize(minWidth = 144.dp, minHeight = RemoteSizes.TallKeyHeight)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.align(Alignment.CenterStart)) { decrease() }
            // O símbolo das pontas é menor que o alvo de toque: o rótulo pode usar essa folga.
            text(Modifier.padding(horizontal = 40.dp))
            Box(Modifier.align(Alignment.CenterEnd)) { increase() }
        }
    } else {
        Column(
            modifier = frame.width(72.dp).padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            increase()
            text(Modifier.padding(horizontal = 4.dp))
            decrease()
        }
    }
}
