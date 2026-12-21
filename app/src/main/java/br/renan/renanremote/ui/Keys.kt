package br.renan.renanremote.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

internal val PowerRed = Color(0xFFFF4D5A)
internal val KeyShape = RoundedCornerShape(18.dp)
internal val KeyHeight = 52.dp
private val KeyPressed = Color(0xFF34343A)

/** Encolhe a tecla enquanto o dedo está sobre ela e volta com uma mola; [description] é o nome lido pelo leitor de tela. */
@Composable
internal fun Modifier.pressScale(src: InteractionSource, description: String? = null): Modifier {
    val pressed by src.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pressScale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }.then(
        if (description != null) Modifier.semantics {
            contentDescription = description
            role = Role.Button
        } else Modifier,
    )
}

/** Cor de fundo da tecla: acende na hora do toque e apaga devagar ao soltar. */
@Composable
private fun keyColor(src: InteractionSource): Color {
    val pressed by src.collectIsPressedAsState()
    val color by animateColorAsState(
        targetValue = if (pressed) KeyPressed else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(if (pressed) 0 else 280),
        label = "keyColor",
    )
    return color
}

/**
 * Segurar a tecla repete o comando, como no controle de verdade.
 * Devolve o clique a usar: o toque de soltar depois de uma repetição não conta de novo.
 */
@Composable
private fun rememberRepeat(src: InteractionSource, onClick: () -> Unit): () -> Unit {
    val pressed by src.collectIsPressedAsState()
    val current by rememberUpdatedState(onClick)
    var repeated by remember { mutableStateOf(false) }
    LaunchedEffect(pressed) {
        if (pressed) {
            // Toque novo começa limpo, mesmo se o anterior terminou com o dedo saindo da tecla.
            repeated = false
            delay(420)
            while (true) {
                repeated = true
                current()
                delay(170)
            }
        } else {
            // Soltou: o clique de soltar já passou; sem isto, um toque cancelado engoliria o próximo.
            delay(100)
            repeated = false
        }
    }
    return {
        if (repeated) repeated = false else current()
    }
}

/**
 * Tecla base do controle. [selected] marca uma opção escolhida (e avisa o leitor de tela),
 * [accent] só pinta de destaque, [repeat] repete o comando enquanto o dedo fica na tecla.
 */
@Composable
internal fun Key(
    description: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = KeyShape,
    selected: Boolean? = null,
    accent: Boolean = false,
    enabled: Boolean = true,
    repeat: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val src = remember { MutableInteractionSource() }
    val click = if (repeat) rememberRepeat(src, onClick) else onClick
    val highlighted = accent || selected == true
    val idle = keyColor(src)
    Surface(
        onClick = click,
        enabled = enabled,
        modifier = modifier
            .alpha(if (enabled) 1f else 0.35f)
            .pressScale(src, description)
            .then(if (selected != null) Modifier.semantics { this.selected = selected } else Modifier),
        interactionSource = src,
        shape = shape,
        color = if (highlighted) MaterialTheme.colorScheme.primary else idle,
        contentColor = if (highlighted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center, content = content)
    }
}

/** Tecla retangular com símbolo; o nome fica só para leitura de tela. */
@Composable
internal fun GlyphKey(
    glyph: KeyGlyph,
    label: String,
    modifier: Modifier = Modifier,
    repeat: Boolean = false,
    onClick: () -> Unit,
) {
    Key(label, onClick, modifier.height(KeyHeight), repeat = repeat) {
        KeyGlyphIcon(glyph, LocalContentColor.current, Modifier.size(24.dp))
    }
}

@Composable
internal fun TextKey(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Key(null, onClick, modifier.height(KeyHeight), selected = selected, enabled = enabled) {
        Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
internal fun RoundKey(label: String, size: Dp, glyph: KeyGlyph, enabled: Boolean = true, onClick: () -> Unit) {
    Key(label, onClick, Modifier.size(size), shape = CircleShape, enabled = enabled) {
        KeyGlyphIcon(glyph, LocalContentColor.current, Modifier.size(size * 0.38f))
    }
}

/** Botão de energia: círculo com o símbolo de liga/desliga em vermelho. */
@Composable
internal fun PowerKey(size: Dp, onClick: () -> Unit) {
    Key("Liga/desliga", onClick, Modifier.size(size), shape = CircleShape) {
        KeyGlyphIcon(KeyGlyph.POWER, PowerRed, Modifier.size(size * 0.42f))
    }
}
