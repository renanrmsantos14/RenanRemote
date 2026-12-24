package br.renan.renanremote.ui.kit

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.renan.renanremote.ui.theme.RemoteMotion
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteSizes
import br.renan.renanremote.ui.theme.RemoteType
import br.renan.renanremote.ui.theme.rememberAnimationsEnabled

/** Pele da tecla. [Ghost] não tem fundo até ser tocada (setas do direcional, pontas do balancim). */
enum class KeyTone(internal val idle: Color, internal val pressed: Color, internal val content: Color) {
    Normal(RemotePalette.Key, RemotePalette.Flash, RemotePalette.Text),
    Raised(RemotePalette.KeyRaised, RemotePalette.Flash, RemotePalette.Text),
    Accent(RemotePalette.Accent, RemotePalette.AccentPressed, RemotePalette.OnAccent),
    Danger(RemotePalette.Key, RemotePalette.Flash, RemotePalette.Danger),
    Ghost(RemotePalette.Flash.copy(alpha = 0f), RemotePalette.Flash, RemotePalette.Text),
}

/** Desenho da tecla, sem toque: encolhe e acende na hora, apaga devagar. */
@Composable
fun KeyFace(
    pressed: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tone: KeyTone = KeyTone.Normal,
    shape: Shape = RemoteShapes.Key,
    background: Color = tone.idle,
    contentColor: Color = tone.content,
    content: @Composable BoxScope.() -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (pressed) RemoteMotion.PRESSED_SCALE else 1f,
        animationSpec = tween(
            if (pressed) RemoteMotion.PRESS_IN_MS else RemoteMotion.PRESS_OUT_MS,
            easing = RemoteMotion.EaseOut,
        ),
        label = "escala",
    )
    // Trocar de tom (chip marcado) é na hora, para o texto não ficar escuro no escuro; só o brilho apaga devagar.
    val color by key(tone) {
        animateColorAsState(
            targetValue = if (pressed) tone.pressed else background,
            animationSpec = if (pressed) snap() else tween(RemoteMotion.GLOW_FADE_MS, easing = LinearOutSlowInEasing),
            label = "brilho",
        )
    }
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (enabled) 1f else RemoteMotion.DISABLED_ALPHA)
            .background(color, shape),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) { content() }
    }
}

/**
 * Tecla base: toque com brilho e vibração, alvo de pelo menos 48 dp.
 * [description] é o nome para o leitor de tela (nulo quando o texto visível já diz).
 * [enabled] falso = o controle não tem essa tecla. [repeat] repete enquanto o dedo fica: o toque
 * chama [onClick] e cada repetição chama [onRepeat] (o emissor manda outro quadro na tecla segurada).
 */
@Composable
fun RemoteKey(
    description: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: KeyTone = KeyTone.Normal,
    shape: Shape = RemoteShapes.Key,
    enabled: Boolean = true,
    repeat: Boolean = false,
    background: Color = tone.idle,
    contentColor: Color = tone.content,
    onRepeat: () -> Unit = onClick,
    content: @Composable BoxScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current
    val vibrate = {
        // O toque leve só existe a partir do Android 8.1; no 8.0 ele não vibra.
        val strong = contentColor == RemotePalette.Danger || Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1
        haptics.performHapticFeedback(
            if (strong) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
        )
    }
    val touch = when {
        !repeat -> Modifier.clickable(source, indication = null, enabled = enabled, role = Role.Button) {
            vibrate()
            onClick()
        }
        enabled -> Modifier
            .holdRepeat(source, onFire = onClick, onRepeat = onRepeat, onDown = vibrate)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            }
        else -> Modifier.semantics(mergeDescendants = true) {
            role = Role.Button
            disabled()
        }
    }
    Box(
        modifier = modifier
            .defaultMinSize(RemoteSizes.MinTouch, RemoteSizes.MinTouch)
            .then(touch)
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier),
        propagateMinConstraints = true,
    ) {
        KeyFace(rememberLit(source), Modifier, enabled, tone, shape, background, contentColor, content)
    }
}

@Composable
internal fun KeyIcon(icon: ImageVector, size: Dp = RemoteSizes.KeyIcon, tint: Color = LocalContentColor.current) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(size), tint = tint)
}

/** Texto de uma linha que encolhe até 80% para caber (fonte grande, tela estreita) e só então corta. */
@Composable
internal fun KeyText(
    text: String,
    style: TextStyle = RemoteType.Key,
    modifier: Modifier = Modifier.padding(horizontal = 4.dp),
    color: Color = Color.Unspecified,
    textAlign: TextAlign = TextAlign.Center,
) {
    var fit by remember(text, style) { mutableFloatStateOf(1f) }
    Text(
        text,
        modifier = modifier,
        color = color,
        style = style.copy(fontSize = style.fontSize * fit),
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign,
        onTextLayout = { if ((it.hasVisualOverflow || it.isLineEllipsized(0)) && fit > 0.8f) fit -= 0.05f },
    )
}

/** Tecla retangular com ícone. Largura vem do [modifier] (em geral `Modifier.weight(1f)`). */
@Composable
fun IconKey(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: KeyTone = KeyTone.Normal,
    enabled: Boolean = true,
    repeat: Boolean = false,
    onRepeat: () -> Unit = onClick,
) {
    RemoteKey(
        description,
        onClick,
        modifier.height(RemoteSizes.KeyHeight),
        tone,
        enabled = enabled,
        repeat = repeat,
        onRepeat = onRepeat,
    ) {
        KeyIcon(icon)
    }
}

/** Tecla retangular com texto; [mono] para números ("123", "0"). */
@Composable
fun LabelKey(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: KeyTone = KeyTone.Normal,
    enabled: Boolean = true,
    mono: Boolean = false,
    description: String? = null,
) {
    RemoteKey(description, onClick, modifier.height(RemoteSizes.KeyHeight), tone, enabled = enabled) {
        KeyText(text, if (mono) RemoteType.MonoKey else RemoteType.Key)
    }
}

/** Tecla alta com ícone em cima e legenda curta (Oscilar, Turbo, Sono, Timer). */
@Composable
fun CaptionKey(
    icon: ImageVector,
    caption: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: KeyTone = KeyTone.Normal,
    enabled: Boolean = true,
) {
    RemoteKey(
        null,
        onClick,
        modifier.defaultMinSize(minHeight = RemoteSizes.TallKeyHeight),
        tone,
        enabled = enabled,
        contentColor = if (tone == KeyTone.Normal) RemotePalette.TextKey else tone.content,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            KeyIcon(icon, 20.dp)
            KeyText(caption, RemoteType.KeyCaption)
        }
    }
}

/** Tecla redonda. Sobre uma ilustração, passe [background] = `RemotePalette.KeyOnArt`. */
@Composable
fun CircleKey(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    diameter: Dp = RemoteSizes.RoundKey,
    tone: KeyTone = KeyTone.Normal,
    enabled: Boolean = true,
    repeat: Boolean = false,
    iconSize: Dp = if (diameter >= RemoteSizes.PowerKey) 30.dp else RemoteSizes.KeyIcon,
    background: Color = tone.idle,
    iconTint: Color = tone.content,
    onRepeat: () -> Unit = onClick,
) {
    RemoteKey(
        description,
        onClick,
        modifier.size(diameter),
        tone,
        CircleShape,
        enabled,
        repeat,
        background,
        iconTint,
        onRepeat,
    ) {
        KeyIcon(icon, iconSize)
    }
}

/** Liga/desliga: círculo com o símbolo em vermelho. */
@Composable
fun PowerKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    diameter: Dp = RemoteSizes.PowerKey,
    enabled: Boolean = true,
    background: Color = RemotePalette.Key,
    description: String = "Ligar ou desligar",
) {
    CircleKey(
        RemoteIcons.Power,
        description,
        onClick,
        modifier,
        diameter,
        KeyTone.Danger,
        enabled,
        background = background,
    )
}

/**
 * Tecla grande do assistente, com dois anéis pulsando enquanto [pulsing].
 * Com as animações do sistema desligadas fica um anel parado.
 */
@Composable
fun HeroKey(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = RemoteIcons.PowerThin,
    tint: Color = RemotePalette.Danger,
    pulsing: Boolean = true,
) {
    Box(modifier.size(RemoteSizes.HeroKey), contentAlignment = Alignment.Center) {
        PulseRings(pulsing && rememberAnimationsEnabled(), tint)
        RemoteKey(
            description,
            onClick,
            Modifier.fillMaxSize(),
            shape = CircleShape,
            background = RemotePalette.HeroKey,
            contentColor = tint,
        ) {
            KeyIcon(icon, 56.dp)
        }
    }
}

@Composable
private fun PulseRings(animate: Boolean, color: Color) {
    if (!animate) {
        Canvas(Modifier.fillMaxSize()) { ring(color, progress = 0.6f) }
        return
    }
    val transition = rememberInfiniteTransition(label = "aneis")
    val spec = { offset: Int ->
        infiniteRepeatable<Float>(
            tween(2200, easing = RemoteMotion.EaseOut),
            RepeatMode.Restart,
            StartOffset(offset),
        )
    }
    val first by transition.animateFloat(0f, 1f, spec(0), label = "anel1")
    val second by transition.animateFloat(0f, 1f, spec(700), label = "anel2")
    Canvas(Modifier.fillMaxSize()) {
        ring(color, first)
        ring(color, second)
    }
}

private fun DrawScope.ring(color: Color, progress: Float) {
    drawCircle(
        color = color,
        radius = size.minDimension / 2 * (0.8f + 0.55f * progress),
        alpha = 0.7f * (1f - progress),
        style = Stroke(1.5.dp.toPx()),
    )
}
