package br.renan.renanremote.ui.kit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.ui.theme.RemoteMotion
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteType

/** Cartão inteiro clicável, que afunda de leve sob o dedo. */
@Composable
private fun Modifier.cardPress(onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val scale by animateFloatAsState(
        targetValue = if (rememberLit(source)) RemoteMotion.CARD_PRESSED_SCALE else 1f,
        animationSpec = tween(200, easing = RemoteMotion.EaseOut),
        label = "cartao",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }.clip(RemoteShapes.Card).clickable(source, indication = null, role = Role.Button, onClick = onClick)
}

/**
 * Cartão de aparelho do Início. [featured] é o grande, de largura cheia.
 * [artHeight] `Dp.Unspecified` faz a ilustração ocupar a altura que sobrar (o [modifier] precisa fixá-la).
 * Com [onPower] há liga/desliga no canto. [reading] é uma leitura curta ("23°"); no cartão pequeno
 * com liga/desliga ela vai para a linha do nome.
 */
@Composable
fun DeviceCard(
    type: DeviceType,
    name: String,
    room: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    featured: Boolean = false,
    artHeight: Dp = if (featured) 230.dp else 104.dp,
    on: Boolean = true,
    animate: Boolean = false,
    reading: String? = null,
    onPower: (() -> Unit)? = null,
) {
    Column(
        modifier
            .cardPress(onClick)
            .background(RemotePalette.Card)
            .border(1.dp, RemotePalette.Border, RemoteShapes.Card),
    ) {
        DeviceArt(
            type,
            Modifier.fillMaxWidth().then(if (artHeight == Dp.Unspecified) Modifier.weight(1f) else Modifier.height(artHeight)),
            on = on,
            animate = animate,
        )
        val power: @Composable () -> Unit = {
            if (onPower != null) {
                PowerKey(
                    onPower,
                    diameter = if (featured) 56.dp else 48.dp,
                    background = RemotePalette.KeyOnArt,
                    description = "Ligar ou desligar $name",
                )
            }
        }
        val title: @Composable () -> Unit = {
            Text(
                name,
                style = if (featured) RemoteType.FeaturedTitle else RemoteType.CardTitle,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!featured && onPower != null) {
            Column(Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 12.dp, bottom = 4.dp)) {
                // A leitura fica na linha do nome; o cômodo divide a de baixo com o botão.
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.weight(1f)) { title() }
                    if (reading != null) {
                        Text(
                            reading,
                            modifier = Modifier.padding(end = 6.dp),
                            style = RemoteType.MonoKey,
                            color = if (on) RemotePalette.Accent else RemotePalette.TextSecondary,
                            maxLines = 1,
                        )
                    }
                }
                Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        KeyText(room, RemoteType.Secondary, Modifier, RemotePalette.TextSecondary, TextAlign.Start)
                    }
                    power()
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(
                    start = if (featured) 18.dp else 14.dp,
                    end = if (featured) 16.dp else 14.dp,
                    top = if (onPower != null) 8.dp else 12.dp,
                    bottom = if (onPower != null) 8.dp else 14.dp,
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    title()
                    Text(
                        room,
                        style = RemoteType.Secondary,
                        color = RemotePalette.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (reading != null) {
                    val color = if (on) RemotePalette.Accent else RemotePalette.TextSecondary
                    Text(reading, style = RemoteType.CardReading, color = color, maxLines = 1)
                }
                power()
            }
        }
    }
}

/** Cartão tracejado que leva ao assistente. */
@Composable
fun AddDeviceCard(onClick: () -> Unit, modifier: Modifier = Modifier, text: String = "Adicionar") {
    Column(
        modifier = modifier
            .cardPress(onClick)
            .defaultMinSize(minHeight = 150.dp)
            .drawBehind {
                val width = 2.dp.toPx()
                drawRoundRect(
                    RemotePalette.Dashed,
                    topLeft = Offset(width / 2, width / 2),
                    size = Size(size.width - width, size.height - width),
                    cornerRadius = CornerRadius(27.dp.toPx()),
                    style = Stroke(width, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))),
                )
            }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
    ) {
        Box(Modifier.size(48.dp).background(RemotePalette.Key, CircleShape), contentAlignment = Alignment.Center) {
            KeyIcon(RemoteIcons.Plus, tint = RemotePalette.Accent)
        }
        Text(text, style = RemoteType.Key, color = RemotePalette.TextKey, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
