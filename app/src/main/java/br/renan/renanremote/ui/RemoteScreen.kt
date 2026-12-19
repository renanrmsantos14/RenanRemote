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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.renan.renanremote.BuildConfig
import br.renan.renanremote.ir.SamsungKey
import br.renan.renanremote.update.UpdateUi

internal val PowerRed = Color(0xFFE63946)
internal val Green = Color(0xFF2EC4B6)

/** Resultado do último toque, mostrado na pílula do topo. [stamp] força a animação mesmo se o texto repetir. */
internal data class Feedback(val text: String, val ok: Boolean, val stamp: Long)

/** Aparelho que o controle comanda. */
enum class Device { TV, AC }

/** Controle da TV Samsung: cada toque manda uma tecla pelo emissor IR do celular. */
@Composable
fun RemoteScreen(
    irAvailable: Boolean,
    update: UpdateUi?,
    onDevice: (Device) -> Unit,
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
        enter = fadeIn(tween(400)),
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
            Reveal(0) { DeviceSwitch(Device.TV, irAvailable, onDevice) }

            Reveal(1) { FeedbackPill(feedback) }

            AnimatedVisibility(
                visible = update != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                update?.let { UpdateCard(it, onInstallUpdate) }
            }

            Reveal(2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RoundKey("Fonte", 64.dp, KeyGlyph.SOURCE) { press(SamsungKey.SOURCE) }
                    PowerKey(92.dp) { press(SamsungKey.POWER) }
                    RoundKey("Mudo", 64.dp, KeyGlyph.MUTE) { press(SamsungKey.MUTE) }
                }
            }

            Reveal(3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    RockerPill(
                        title = "Volume",
                        modifier = Modifier.weight(1f),
                        plus = KeyGlyph.PLUS,
                        minus = KeyGlyph.MINUS,
                        onPlus = { press(SamsungKey.VOL_UP) },
                        onMinus = { press(SamsungKey.VOL_DOWN) },
                    )
                    RockerPill(
                        title = "Canal",
                        modifier = Modifier.weight(1f),
                        plus = KeyGlyph.CH_UP,
                        minus = KeyGlyph.CH_DOWN,
                        onPlus = { press(SamsungKey.CH_UP) },
                        onMinus = { press(SamsungKey.CH_DOWN) },
                    )
                }
            }

            Reveal(4) { DPad(press) }

            Reveal(5) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GlyphKey(KeyGlyph.BACK, "Voltar", Modifier.weight(1f)) { press(SamsungKey.BACK) }
                    GlyphKey(KeyGlyph.HOME, "Início", Modifier.weight(1f)) { press(SamsungKey.HOME) }
                    GlyphKey(KeyGlyph.MENU, "Menu", Modifier.weight(1f)) { press(SamsungKey.MENU) }
                    GlyphKey(KeyGlyph.EXIT, "Sair", Modifier.weight(1f)) { press(SamsungKey.EXIT) }
                }
            }

            Reveal(6) { Keypad(press) }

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

/** Entrada escalonada: cada seção aparece com um pequeno atraso em relação à anterior. */
@Composable
internal fun Reveal(index: Int, content: @Composable () -> Unit) {
    val state = remember { MutableTransitionState(false).apply { targetState = true } }
    val delay = 60 * index
    AnimatedVisibility(
        visibleState = state,
        enter = fadeIn(tween(420, delayMillis = delay)) +
            slideInVertically(tween(420, delayMillis = delay)) { it / 10 },
    ) {
        content()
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

/** Encolhe a tecla enquanto o dedo está sobre ela e volta com uma mola; [description] é o nome lido pelo leitor de tela. */
@Composable
internal fun Modifier.pressScale(src: MutableInteractionSource, description: String? = null): Modifier {
    val pressed by src.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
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

/** Cabeçalho: ponto de status do emissor e a troca entre TV e ar. */
@Composable
internal fun DeviceSwitch(selected: Device, irAvailable: Boolean, onSelect: (Device) -> Unit) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (irAvailable) Green else PowerRed),
            )
            Spacer(Modifier.width(10.dp))
            DeviceTab("Samsung 75″", selected == Device.TV) { onSelect(Device.TV) }
            DeviceTab("Ar Consul", selected == Device.AC) { onSelect(Device.AC) }
        }
    }
}

@Composable
private fun DeviceTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .semantics {
                role = Role.Tab
                this.selected = selected
            },
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.background else Color.Transparent,
        contentColor = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Botão de energia: círculo cinza com o símbolo de liga/desliga em vermelho. */
@Composable
internal fun PowerKey(size: Dp, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = Modifier.size(size).pressScale(src, "Liga/desliga"),
        interactionSource = src,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            KeyGlyphIcon(KeyGlyph.POWER, PowerRed, Modifier.size(size * 0.42f))
        }
    }
}

@Composable
internal fun FeedbackPill(feedback: Feedback) {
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
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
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
internal fun UpdateCard(update: UpdateUi, onInstall: () -> Unit) {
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
internal fun RoundKey(label: String, size: Dp, glyph: KeyGlyph, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = Modifier.size(size).pressScale(src, label),
        interactionSource = src,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            KeyGlyphIcon(glyph, MaterialTheme.colorScheme.onSurface, Modifier.size(size * 0.36f))
        }
    }
}

/** Tecla retangular com símbolo; o nome fica só para leitura de tela. */
@Composable
private fun GlyphKey(glyph: KeyGlyph, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp).pressScale(src, label),
        interactionSource = src,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(vertical = 14.dp)) {
            KeyGlyphIcon(glyph, MaterialTheme.colorScheme.onSurface, Modifier.size(24.dp))
        }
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
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 56.dp)
            .pressScale(src)
            .then(if (selected != null) Modifier.semantics { this.selected = selected } else Modifier),
        interactionSource = src,
        shape = RoundedCornerShape(18.dp),
        color = if (selected == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (selected == true) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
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
private fun RockerPill(
    title: String,
    modifier: Modifier,
    plus: KeyGlyph,
    minus: KeyGlyph,
    onPlus: () -> Unit,
    onMinus: () -> Unit,
) {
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
            GlyphKey(plus, "$title mais", Modifier.fillMaxWidth(), onPlus)
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            GlyphKey(minus, "$title menos", Modifier.fillMaxWidth(), onMinus)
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
            Arrow(Icons.Filled.KeyboardArrowUp, "Cima", Modifier.align(Alignment.TopCenter).padding(top = 10.dp)) { press(SamsungKey.UP) }
            Arrow(Icons.Filled.KeyboardArrowDown, "Baixo", Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)) { press(SamsungKey.DOWN) }
            Arrow(Icons.Filled.KeyboardArrowLeft, "Esquerda", Modifier.align(Alignment.CenterStart).padding(start = 10.dp)) { press(SamsungKey.LEFT) }
            Arrow(Icons.Filled.KeyboardArrowRight, "Direita", Modifier.align(Alignment.CenterEnd).padding(end = 10.dp)) { press(SamsungKey.RIGHT) }
            val src = remember { MutableInteractionSource() }
            Surface(
                onClick = { press(SamsungKey.ENTER) },
                modifier = Modifier.align(Alignment.Center).size(96.dp).pressScale(src, "OK"),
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
private fun Arrow(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = modifier.size(64.dp).pressScale(src, label),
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
            GlyphKey(KeyGlyph.INFO, "Info", Modifier.weight(1f)) { press(SamsungKey.INFO) }
            TextKey("0", Modifier.weight(1f)) { press(SamsungKey.D0) }
            Spacer(Modifier.weight(1f))
        }
    }
}
