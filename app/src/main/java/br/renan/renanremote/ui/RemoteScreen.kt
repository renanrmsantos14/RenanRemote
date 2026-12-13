package br.renan.renanremote.ui

import androidx.compose.foundation.background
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.renan.renanremote.BuildConfig
import br.renan.renanremote.ir.SamsungKey
import br.renan.renanremote.update.UpdateUi

private val PowerRed = Color(0xFFE63946)
private val Green = Color(0xFF2EC4B6)

/** Controle da TV Samsung: cada toque manda uma tecla pelo emissor IR do celular. */
@Composable
fun RemoteScreen(
    irAvailable: Boolean,
    update: UpdateUi?,
    onKey: (SamsungKey) -> Unit,
    onInstallUpdate: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val press: (SamsungKey) -> Unit = { key ->
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onKey(key)
    }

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

        update?.let { UpdateCard(it, onInstallUpdate) }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundKey("Fonte", 64.dp) { press(SamsungKey.SOURCE) }
            RoundKey("Ligar", 92.dp, danger = true) { press(SamsungKey.POWER) }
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

@Composable
private fun Header(irAvailable: Boolean) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "RenanRemote",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (irAvailable) Green else PowerRed),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (irAvailable) "Samsung 75″ · emissor IR pronto" else "Este celular não tem emissor IR",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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
                    Text("Baixando ${(update.progress * 100).toInt()}%", style = MaterialTheme.typography.titleSmall)
                    LinearProgressIndicator(progress = { update.progress }, modifier = Modifier.fillMaxWidth())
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
private fun RoundKey(label: String, size: androidx.compose.ui.unit.Dp, danger: Boolean = false, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(size),
        shape = CircleShape,
        color = if (danger) PowerRed else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (danger) Color.White else MaterialTheme.colorScheme.onSurface,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TextKey(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 14.dp)) {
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
            Surface(
                onClick = { press(SamsungKey.ENTER) },
                modifier = Modifier.align(Alignment.Center).size(96.dp),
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
private fun Arrow(icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(64.dp),
        shape = CircleShape,
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            androidx.compose.material3.Icon(icon, contentDescription = null, modifier = Modifier.size(40.dp))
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
                    TextKey(key.name.removePrefix("D"), Modifier.weight(1f)) { press(key) }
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
