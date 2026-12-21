package br.renan.renanremote.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.renan.renanremote.BuildConfig
import br.renan.renanremote.update.UpdateUi

/** Resultado do último toque, mostrado ao lado da luz do topo. [stamp] faz a luz piscar mesmo se o texto repetir. */
internal data class Feedback(val text: String, val ok: Boolean, val stamp: Long)

/** Aparelho que o controle comanda. */
enum class Device(val title: String, val tab: String) {
    TV("Samsung 75″", "TV"),
    AC("Ar Consul", "Ar"),
}

/**
 * Moldura comum às duas telas: nome do aparelho e luz de envio no topo,
 * o controle no meio e a troca de aparelho embaixo, ao alcance do polegar.
 */
@Composable
internal fun RemoteShell(
    device: Device,
    irAvailable: Boolean,
    update: UpdateUi?,
    feedback: Feedback?,
    onDevice: (Device) -> Unit,
    onInstallUpdate: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        StatusBar(device.title, irAvailable, feedback)

        AnimatedVisibility(
            visible = update != null,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            update?.let { UpdateCard(it, onInstallUpdate) }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) { content() }

        DeviceTabs(device, onDevice)
    }
}

/** Nome do aparelho e, à direita, a luz que pisca a cada envio com o nome do último comando. */
@Composable
private fun StatusBar(title: String, irAvailable: Boolean, feedback: Feedback?) {
    val ok = irAvailable && feedback?.ok != false
    val color = if (ok) MaterialTheme.colorScheme.primary else PowerRed
    val pulse = remember { Animatable(0f) }
    LaunchedEffect(feedback?.stamp) {
        if (feedback != null) {
            pulse.snapTo(1f)
            pulse.animateTo(0f, tween(650))
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 32.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedContent(
            targetState = title,
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
            label = "aparelho",
        ) {
            Text(it, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.weight(1f).widthIn(min = 12.dp))
        Canvas(Modifier.size(22.dp)) {
            val core = 4.dp.toPx()
            drawCircle(color.copy(alpha = 0.45f * pulse.value), radius = core + 7.dp.toPx() * (1f - pulse.value))
            drawCircle(color, radius = core + 1.5.dp.toPx() * pulse.value)
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = if (irAvailable) feedback?.text ?: "Pronto" else "Sem emissor IR",
            modifier = Modifier.weight(1f, fill = false).semantics { liveRegion = LiveRegionMode.Polite },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelLarge,
            color = if (ok) MaterialTheme.colorScheme.onSurfaceVariant else PowerRed,
        )
    }
}

@Composable
private fun DeviceTabs(selected: Device, onSelect: (Device) -> Unit) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
        Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
            Device.entries.forEach { device ->
                val on = device == selected
                val color by animateColorAsState(
                    if (on) MaterialTheme.colorScheme.background else Color.Transparent,
                    label = "aba",
                )
                Surface(
                    onClick = { onSelect(device) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .semantics {
                            role = Role.Tab
                            this.selected = on
                        },
                    shape = CircleShape,
                    color = color,
                    contentColor = if (on) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(device.tab, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                }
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
                    Key(null, onInstall, Modifier.fillMaxWidth().height(KeyHeight), accent = true) {
                        Text("Baixar e instalar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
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
                    Key(null, onInstall, Modifier.fillMaxWidth().height(KeyHeight), accent = true) {
                        Text("Tentar de novo", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun VersionText(modifier: Modifier = Modifier) {
    Text(
        text = "v${BuildConfig.VERSION_NAME} · ${BuildConfig.BUILD_TIME}",
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
