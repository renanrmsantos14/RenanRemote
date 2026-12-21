package br.renan.renanremote.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.renan.renanremote.ir.SamsungKey

/**
 * Controle da TV Samsung: cada toque manda uma tecla pelo emissor IR do celular.
 * [onFeedback] recebe o nome da tecla e se o envio saiu, para a luz do topo.
 */
@Composable
internal fun RemoteScreen(
    onKey: (SamsungKey) -> Boolean,
    onFeedback: (String, Boolean) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var numbers by rememberSaveable { mutableStateOf(false) }

    val press: (SamsungKey) -> Unit = { key ->
        val ok = onKey(key)
        haptics.performHapticFeedback(
            if (key == SamsungKey.POWER) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
        )
        onFeedback(key.label(), ok)
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundKey("Fonte", 60.dp, KeyGlyph.SOURCE) { press(SamsungKey.SOURCE) }
            PowerKey(76.dp) { press(SamsungKey.POWER) }
            RoundKey("Mudo", 60.dp, KeyGlyph.MUTE) { press(SamsungKey.MUTE) }
        }

        DPad(press)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlyphKey(KeyGlyph.BACK, "Voltar", Modifier.weight(1f)) { press(SamsungKey.BACK) }
            GlyphKey(KeyGlyph.HOME, "Início", Modifier.weight(1f)) { press(SamsungKey.HOME) }
            GlyphKey(KeyGlyph.MENU, "Menu", Modifier.weight(1f)) { press(SamsungKey.MENU) }
            Key(
                description = "Teclado numérico",
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    numbers = !numbers
                },
                modifier = Modifier.weight(1f).height(KeyHeight),
                selected = numbers,
            ) {
                Text("123", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Rocker(
                title = "Volume",
                modifier = Modifier.weight(1f),
                minus = KeyGlyph.MINUS,
                plus = KeyGlyph.PLUS,
                onMinus = { press(SamsungKey.VOL_DOWN) },
                onPlus = { press(SamsungKey.VOL_UP) },
            )
            Rocker(
                title = "Canal",
                modifier = Modifier.weight(1f),
                minus = KeyGlyph.CH_DOWN,
                plus = KeyGlyph.CH_UP,
                onMinus = { press(SamsungKey.CH_DOWN) },
                onPlus = { press(SamsungKey.CH_UP) },
            )
        }

        AnimatedVisibility(
            visible = numbers,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Keypad(press)
        }

        VersionText(Modifier.align(Alignment.End))
    }
}

private fun SamsungKey.label(): String = when (this) {
    SamsungKey.POWER -> "Liga/desliga"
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

/** Par menos/mais numa tecla só; segurar repete o comando. */
@Composable
private fun Rocker(
    title: String,
    modifier: Modifier,
    minus: KeyGlyph,
    plus: KeyGlyph,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    Surface(
        modifier = modifier.height(56.dp),
        shape = KeyShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Key("$title menos", onMinus, Modifier.weight(1f).fillMaxHeight(), repeat = true) {
                KeyGlyphIcon(minus, LocalContentColor.current, Modifier.size(22.dp))
            }
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Key("$title mais", onPlus, Modifier.weight(1f).fillMaxHeight(), repeat = true) {
                KeyGlyphIcon(plus, LocalContentColor.current, Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun DPad(press: (SamsungKey) -> Unit) {
    Surface(
        modifier = Modifier.size(220.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Arrow(Icons.Filled.KeyboardArrowUp, "Cima", Modifier.align(Alignment.TopCenter).padding(top = 4.dp)) { press(SamsungKey.UP) }
            Arrow(Icons.Filled.KeyboardArrowDown, "Baixo", Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp)) { press(SamsungKey.DOWN) }
            Arrow(Icons.Filled.KeyboardArrowLeft, "Esquerda", Modifier.align(Alignment.CenterStart).padding(start = 4.dp)) { press(SamsungKey.LEFT) }
            Arrow(Icons.Filled.KeyboardArrowRight, "Direita", Modifier.align(Alignment.CenterEnd).padding(end = 4.dp)) { press(SamsungKey.RIGHT) }
            Key(
                description = "OK",
                onClick = { press(SamsungKey.ENTER) },
                modifier = Modifier.align(Alignment.Center).size(92.dp),
                shape = CircleShape,
                accent = true,
            ) {
                Text("OK", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun Arrow(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    Key(label, onClick, modifier.size(58.dp), shape = CircleShape, repeat = true) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(36.dp))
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
            GlyphKey(KeyGlyph.EXIT, "Sair", Modifier.weight(1f)) { press(SamsungKey.EXIT) }
        }
    }
}
