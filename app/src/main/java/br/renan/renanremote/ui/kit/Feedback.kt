package br.renan.renanremote.ui.kit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.ui.theme.RemoteMotion
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteType
import br.renan.renanremote.ui.theme.rememberAnimationsEnabled
import kotlinx.coroutines.delay

private const val LED_REST = 0.35f

/** Luz de envio. [level] vai de 0,35 (repouso) a 1 (acabou de enviar). */
@Composable
fun SendLed(level: Float, modifier: Modifier = Modifier, color: Color = RemotePalette.Accent) {
    // A tela tem o dobro do ponto para o halo caber.
    Canvas(modifier.size(18.dp)) {
        val center = Offset(size.width / 2, size.height / 2)
        drawCircle(
            Brush.radialGradient(
                listOf(color.copy(alpha = 0.55f * level), color.copy(alpha = 0f)),
                center = center,
                radius = 9.dp.toPx(),
            ),
        )
        drawCircle(color, radius = 4.dp.toPx(), alpha = level)
    }
}

/**
 * Faixa do topo das telas de controle: voltar, miniatura, nome, último comando e a luz de envio.
 * A luz pisca a cada mudança de [sendStamp] (0 = nada enviado ainda). Sem emissor, a luz fica
 * vermelha e aparece o aviso.
 */
@Composable
fun DeviceHeader(
    type: DeviceType,
    name: String,
    subtitle: String,
    command: String?,
    sendStamp: Long,
    modifier: Modifier = Modifier,
    hasEmitter: Boolean = true,
    on: Boolean = true,
    onBack: (() -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
) {
    var level by remember { mutableStateOf(LED_REST) }
    val animations = rememberAnimationsEnabled()
    // O carimbo que já existia ao abrir a tela não é um envio novo.
    var seenStamp by remember { mutableStateOf(sendStamp) }
    LaunchedEffect(sendStamp) {
        if (sendStamp == 0L || sendStamp == seenStamp) return@LaunchedEffect
        seenStamp = sendStamp
        level = 1f
        if (animations) {
            Animatable(1f).animateTo(LED_REST, tween(RemoteMotion.LED_FADE_MS, easing = RemoteMotion.EaseOut)) {
                level = value
            }
        } else {
            delay(RemoteMotion.LED_FADE_MS.toLong())
            level = LED_REST
        }
    }
    DeviceHeaderFace(type, name, subtitle, command, level, modifier, hasEmitter, on, onBack, onEdit)
}

/** Desenho da faixa, sem estado. */
@Composable
fun DeviceHeaderFace(
    type: DeviceType,
    name: String,
    subtitle: String,
    command: String?,
    ledLevel: Float,
    modifier: Modifier = Modifier,
    hasEmitter: Boolean = true,
    on: Boolean = true,
    onBack: (() -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        // Sem largura para nome e comando lado a lado, o comando entra na segunda linha.
        val compact = maxWidth / LocalDensity.current.fontScale < 340.dp
        val sent = command?.takeIf { hasEmitter }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val gap = if (compact) 8.dp else 12.dp
                if (onBack != null) {
                    CircleKey(RemoteIcons.Left, "Voltar aos aparelhos", onBack, diameter = 48.dp)
                }
                DeviceArt(
                    type,
                    Modifier
                        .padding(start = if (onBack != null) gap else 0.dp, end = gap)
                        .size(48.dp)
                        .clip(RemoteShapes.Thumb)
                        .border(1.dp, RemotePalette.Border, RemoteShapes.Thumb),
                    size = ArtSize.Thumb,
                    on = on,
                    animate = false,
                )
                HeaderTitle(name, onEdit, Modifier.weight(1f)) {
                    if (compact && sent != null) {
                        CommandText(sent, TextAlign.Start)
                    } else {
                        Text(
                            subtitle,
                            style = RemoteType.Secondary,
                            color = RemotePalette.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Row(
                    modifier = Modifier.padding(start = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    SendLed(
                        level = if (hasEmitter) ledLevel else 1f,
                        color = if (hasEmitter) RemotePalette.Accent else RemotePalette.Danger,
                    )
                    if (!compact && sent != null) CommandText(sent, TextAlign.End, Modifier.widthIn(max = 96.dp))
                }
            }
            if (!hasEmitter) NoEmitterNotice()
        }
    }
}

/** Nome e segunda linha. Com [onEdit] o bloco inteiro abre a edição, marcado por um lápis. */
@Composable
private fun HeaderTitle(name: String, onEdit: (() -> Unit)?, modifier: Modifier, second: @Composable () -> Unit) {
    val content: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(name, style = RemoteType.Title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            // O lápis vai na segunda linha, que é curta: o nome fica com a largura toda.
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.weight(1f, fill = false)) { second() }
                if (onEdit != null) KeyIcon(RemoteIcons.Edit, 13.dp, RemotePalette.TextSecondary)
            }
        }
    }
    if (onEdit == null) {
        Box(modifier) { content() }
    } else {
        RemoteKey("Editar $name", onEdit, modifier, KeyTone.Ghost) { content() }
    }
}

@Composable
private fun CommandText(command: String, align: TextAlign, modifier: Modifier = Modifier) {
    AnimatedContent(
        targetState = command,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(90)) },
        label = "comando",
    ) { text ->
        Text(
            text,
            style = RemoteType.Mono,
            color = RemotePalette.TextSecondary,
            textAlign = align,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Aviso em vermelho: este celular não consegue enviar nada. */
@Composable
fun NoEmitterNotice(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(RemotePalette.DangerSurface, RemoteShapes.Key)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        contentAlignment = Alignment.Center,
    ) {
        Text("Sem emissor IR", style = RemoteType.Key, color = RemotePalette.Danger, textAlign = TextAlign.Center)
    }
}
