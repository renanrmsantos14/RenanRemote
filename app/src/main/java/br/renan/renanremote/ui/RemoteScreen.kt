package br.renan.renanremote.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.renan.renanremote.BuildConfig
import br.renan.renanremote.ir.SamsungKey
import br.renan.renanremote.update.UpdateUi

private val PowerRed = Color(0xFFE63946)
private val Green = Color(0xFF2EC4B6)

/** Resultado do último toque, mostrado na pílula do topo. [stamp] força a animação mesmo se o texto repetir. */
private data class Feedback(val text: String, val ok: Boolean, val stamp: Long)

/** Controle da TV Samsung: cada toque manda uma tecla pelo emissor IR do celular. */
@Composable
fun RemoteScreen(
    irAvailable: Boolean,
    update: UpdateUi?,
    onKey: (SamsungKey) -> Boolean,
    onInstallUpdate: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var feedback by remember {
        mutableStateOf(
            if (irAvailable) Feedback("Pronto para enviar", true, 0L)
            else Feedback("Sem emissor IR", false, 0L),
        )
    }
    val entered = remember { MutableTransitionState(false).apply { targetState = true } }

    val press: (SamsungKey) -> Unit = { key ->
        val ok = onKey(key)
        haptics.performHapticFeedback(
            if (key == SamsungKey.POWER) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
        )
        val now = System.nanoTime()
        feedback = if (ok) Feedback("Enviado · ${key.label()}", true, now)
        else Feedback("Sem emissor IR", false, now)
    }

    AnimatedVisibility(
        visibleState = entered,
        modifier = Modifier.fillMaxSize(),
        enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 6 },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Header(irAvailable)

            FeedbackPill(feedback)

            AnimatedVisibility(
                visible = update != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                update?.let { UpdateCard(it, onInstallUpdate) }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundKey("Fonte", 64.dp) { press(SamsungKey.SOURCE) }
                PowerKey(92.dp) { press(SamsungKey.POWER) }
                RoundKey("Mudo", 64.dp) { press(SamsungKey.MUTE) }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                RockerPill("Volume", Modifier.weight(1f), onPlus = { press(SamsungKey.VOL_UP) }, onMinus = { press(SamsungKey.VOL_DOWN) })
                RockerPill("Canal", Modifier.weight(1f), onPlus = { press(SamsungKey.CH_UP) }, onMinus = { press(SamsungKey.CH_DOWN) })
            }

            DPad(press)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TextKey("Voltar", Modifier.weight(1f)) { press(SamsungKey.BACK) }
                TextKey("Início", Modifier.weight(1f)) { press(SamsungKey.HOME) }
                TextKey("Menu", Modifier.weight(1f)) { press(SamsungKey.MENU) }
                TextKey("Sair", Modifier.weight(1f)) { press(SamsungKey.EXIT) }
            }

            Keypad(press)

            Text(
                text = "v${BuildConfig.VERSION_NAME} · ${BuildConfig.BUILD_TIME}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun SamsungKey.label(): String = when (this) {
    SamsungKey.POWER -> "Ligar"
    SamsungKey.SOURCE -> "Fonte"
    SamsungKey.HOME -> "Início"
    SamsungKey.MENU -> "Menu"
    SamsungKey.INFO -> "Info"
    SamsungKey.BACK -> "Voltar"
    SamsungKey.EXIT -> "Sair"
    SamsungKey.UP -> "Cima"
    SamsungKey.DOWN -> "Baixo"
    SamsungKey.LEFT -> "Esquerda"
    SamsungKey.RIGHT -> "Direita"
    SamsungKey.ENTER -> "OK"
    SamsungKey.VOL_UP -> "Volume +"
    SamsungKey.VOL_DOWN -> "Volume −"
    SamsungKey.MUTE -> "Mudo"
    SamsungKey.CH_UP -> "Canal +"
    SamsungKey.CH_DOWN -> "Canal −"
    else -> name.removePrefix("D")
}

/** Encolhe a tecla enquanto o dedo está sobre ela e volta com uma mola. */
@Composable
private fun Modifier.pressScale(src: MutableInteractionSource): Modifier {
    val pressed by src.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pressScale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Cabeçalho enxuto: só a TV conectada, com ponto de status. */
@Composable
private fun Header(irAvailable: Boolean) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (irAvailable) Green else PowerRed),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (irAvailable) "Samsung 75″" else "Sem emissor IR",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** Botão de energia: círculo cinza com o símbolo de liga/desliga em vermelho. */
@Composable
private fun PowerKey(size: Dp, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = Modifier.size(size).pressScale(src),
        interactionSource = src,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Canvas(Modifier.fillMaxSize().padding(size * 0.3f)) {
            val stroke = Stroke(width = this.size.minDimension * 0.09f, cap = StrokeCap.Round)
            val r = this.size.minDimension / 2f
            drawArc(
                color = PowerRed,
                startAngle = -60f,
                sweepAngle = 300f,
                useCenter = false,
                topLeft = Offset(this.size.width / 2f - r * 0.8f, this.size.height / 2f - r * 0.8f + r * 0.1f),
                size = Size(r * 1.6f, r * 1.6f),
                style = stroke,
            )
            drawLine(
                color = PowerRed,
                start = Offset(this.size.width / 2f, this.size.height * 0.05f),
                end = Offset(this.size.width / 2f, this.size.height * 0.5f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
        }
    }
}

/** Logo: tile em gradiente, controle com ondas de infravermelho. Desenhado em grade de 108 unidades. */
@Composable
fun RemoteLogo(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = size.minDimension / 108f
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF2EC4B6), Color(0xFF13707A))),
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = CornerRadius(28f * s),
        )
        fun wave(r: Float) = drawArc(
            color = Color.White,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset((54f - r) * s, (41f - r) * s),
            size = Size(2 * r * s, 2 * r * s),
            style = Stroke(width = 4f * s, cap = StrokeCap.Round),
        )
        wave(16f)
        wave(9f)
        drawCircle(PowerRed, radius = 4f * s, center = Offset(54f * s, 41f * s))
        drawRoundRect(
            color = Color(0xFF0B0F14),
            topLeft = Offset(42f * s, 50f * s),
            size = Size(24f * s, 36f * s),
            cornerRadius = CornerRadius(12f * s),
        )
    }
}

@Composable
private fun FeedbackPill(feedback: Feedback) {
    Box(
        modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = feedback,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 2 }) togetherWith fadeOut(tween(120))
            },
            label = "feedback",
        ) { fb ->
            Surface(
                shape = CircleShape,
                color = if (fb.ok) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Text(
                    text = fb.text,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (fb.ok) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

@Composable
private fun UpdateCard(update: UpdateUi, onInstall: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when (update) {
                is UpdateUi.Available -> {
                    Text("Versão ${update.version} disponível", style = MaterialTheme.typography.titleSmall)
                    TextKey("Baixar e instalar") { onInstall() }
                }
                is UpdateUi.Downloading -> {
                    val progress by animateFloatAsState(update.progress, label = "download")
                    Text("Baixando ${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleSmall)
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                }
                is UpdateUi.Failed -> {
                    Text(
                        "Não foi possível baixar a ${update.version}. Tente de novo.",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    TextKey("Tentar de novo") { onInstall() }
                }
            }
        }
    }
}

@Composable
private fun RoundKey(label: String, size: Dp, danger: Boolean = false, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = Modifier.size(size).pressScale(src),
        interactionSource = src,
        shape = CircleShape,
        color = if (danger) PowerRed else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (danger) Color.White else MaterialTheme.colorScheme.onSurface,
        shadowElevation = if (danger) 8.dp else 0.dp,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TextKey(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp).pressScale(src),
        interactionSource = src,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 14.dp),
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun RockerPill(title: String, modifier: Modifier, onPlus: () -> Unit, onMinus: () -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TextKey("+", Modifier.fillMaxWidth(), onClick = onPlus)
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextKey("−", Modifier.fillMaxWidth(), onClick = onMinus)
        }
    }
}

@Composable
private fun DPad(press: (SamsungKey) -> Unit) {
    Surface(
        modifier = Modifier.size(260.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Arrow(Icons.Filled.KeyboardArrowUp, Modifier.align(Alignment.TopCenter).padding(top = 10.dp)) { press(SamsungKey.UP) }
            Arrow(Icons.Filled.KeyboardArrowDown, Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)) { press(SamsungKey.DOWN) }
            Arrow(Icons.Filled.KeyboardArrowLeft, Modifier.align(Alignment.CenterStart).padding(start = 10.dp)) { press(SamsungKey.LEFT) }
            Arrow(Icons.Filled.KeyboardArrowRight, Modifier.align(Alignment.CenterEnd).padding(end = 10.dp)) { press(SamsungKey.RIGHT) }
            val src = remember { MutableInteractionSource() }
            Surface(
                onClick = { press(SamsungKey.ENTER) },
                modifier = Modifier.align(Alignment.Center).size(96.dp).pressScale(src),
                interactionSource = src,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text("OK", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun Arrow(icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = modifier.size(64.dp).pressScale(src),
        interactionSource = src,
        shape = CircleShape,
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(40.dp))
        }
    }
}

@Composable
private fun Keypad(press: (SamsungKey) -> Unit) {
    val rows = listOf(
        listOf(SamsungKey.D1, SamsungKey.D2, SamsungKey.D3),
        listOf(SamsungKey.D4, SamsungKey.D5, SamsungKey.D6),
        listOf(SamsungKey.D7, SamsungKey.D8, SamsungKey.D9),
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { key ->
                    TextKey(key.label(), Modifier.weight(1f)) { press(key) }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TextKey("Info", Modifier.weight(1f)) { press(SamsungKey.INFO) }
            TextKey("0", Modifier.weight(1f)) { press(SamsungKey.D0) }
            Spacer(Modifier.weight(1f))
        }
    }
}
