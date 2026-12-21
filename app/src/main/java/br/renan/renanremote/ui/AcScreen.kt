package br.renan.renanremote.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.renan.renanremote.ir.AcAction
import br.renan.renanremote.ir.AcFan
import br.renan.renanremote.ir.AcMode
import br.renan.renanremote.ir.AcModel
import br.renan.renanremote.ir.AcState

private val DialTrack = Color(0xFF2A2A2C)

/**
 * Controle do ar Consul. Cada toque manda o estado inteiro (temperatura, modo e ventilação),
 * como o controle original; [state] é só o que foi enviado por último, porque o ar não responde.
 */
@Composable
internal fun AcScreen(
    state: AcState,
    onState: (AcState) -> Unit,
    onSend: (AcState, AcAction) -> Boolean,
    onFeedback: (String, Boolean) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var pickModel by remember { mutableStateOf(false) }

    val send: (AcState, AcAction) -> Unit = { next, action ->
        // No modelo B o quadro carrega ligado/desligado: mexer em qualquer ajuste liga o ar.
        val sent = if (action != AcAction.POWER && next.model == AcModel.B) next.copy(power = true) else next
        val ok = onSend(sent, action)
        onState(sent)
        haptics.performHapticFeedback(
            if (action == AcAction.POWER) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
        )
        onFeedback(sent.describe(action), ok)
    }

    val usesTemp = state.model.usesTemp(state.mode)
    val usesFan = state.model.usesFan(state.mode)
    // No limite da faixa, ou em modo sem temperatura, o toque não envia nada.
    val stepTemp: (Int) -> Unit = { delta ->
        val temp = (state.temp + delta).coerceIn(state.model.temps)
        if (usesTemp && temp != state.temp) send(state.copy(temp = temp), AcAction.TEMP)
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TempDial(state, usesTemp, usesFan)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundKey("Temperatura menos", 60.dp, KeyGlyph.MINUS, usesTemp && state.temp > state.model.temps.first) { stepTemp(-1) }
            PowerKey(76.dp) { send(state.copy(power = !state.power), AcAction.POWER) }
            RoundKey("Temperatura mais", 60.dp, KeyGlyph.PLUS, usesTemp && state.temp < state.model.temps.last) { stepTemp(1) }
        }

        Section("Modo") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                state.model.modes.forEach { mode ->
                    TextKey(mode.label(), Modifier.weight(1f), selected = mode == state.mode) {
                        send(state.copy(mode = mode).normalized(), AcAction.MODE)
                    }
                }
            }
        }

        Section("Ventilação") {
            FanRow(state.model.fansFor(state.mode), state.fan, usesFan) {
                send(state.copy(fan = it), AcAction.FAN)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = { pickModel = true }) {
                Text(
                    "Modelo ${state.model.name}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            VersionText()
        }
    }

    if (pickModel) {
        // Trocar de modelo não envia nada: só muda o protocolo dos próximos toques.
        AlertDialog(
            onDismissRequest = { pickModel = false },
            title = { Text("Modelo do ar") },
            text = { Text("Troque só se o ar parar de responder. Em uso: Modelo ${state.model.name}.") },
            confirmButton = {
                Row {
                    AcModel.entries.forEach { model ->
                        TextButton(
                            onClick = {
                                onState(state.copy(model = model).normalized())
                                pickModel = false
                            },
                        ) {
                            Text("Modelo ${model.name}")
                        }
                    }
                }
            },
        )
    }
}

/** Temperatura enviada por último dentro de um arco que enche conforme ela sobe; apagada nos modos que a ignoram. */
@Composable
private fun TempDial(state: AcState, usesTemp: Boolean, usesFan: Boolean) {
    val range = state.model.temps
    val span = (range.endInclusive - range.start).coerceAtLeast(1)
    val progress by animateFloatAsState(
        targetValue = if (usesTemp) (state.temp - range.start).toFloat() / span else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "arco",
    )
    val accent = MaterialTheme.colorScheme.primary
    val summary = if (usesFan) "${state.mode.label()} · ventilação ${state.fan.label().lowercase()}" else state.mode.label()

    Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val width = 10.dp.toPx()
            val topLeft = Offset(width / 2, width / 2)
            val arcSize = Size(size.width - width, size.height - width)
            val stroke = Stroke(width, cap = StrokeCap.Round)
            drawArc(DialTrack, 135f, 270f, false, topLeft, arcSize, style = stroke)
            if (progress > 0.001f) drawArc(accent, 135f, 270f * progress, false, topLeft, arcSize, style = stroke)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.alpha(if (usesTemp) 1f else 0.35f),
                verticalAlignment = Alignment.Top,
            ) {
                AnimatedContent(
                    targetState = state.temp,
                    transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(90)) },
                    label = "temperatura",
                ) { value ->
                    Text(
                        text = value.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Text(
                    text = "°C",
                    modifier = Modifier.padding(start = 2.dp, top = 10.dp),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(summary, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}

/** Ventilação: "Auto" à parte e as velocidades como barras que crescem, acesas até a escolhida. */
@Composable
private fun FanRow(fans: List<AcFan>, selected: AcFan, enabled: Boolean, onPick: (AcFan) -> Unit) {
    val speeds = listOf(AcFan.LOW, AcFan.MID, AcFan.HIGH).filter { it in fans }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (AcFan.AUTO in fans) {
            TextKey("Auto", Modifier.width(84.dp), selected = selected == AcFan.AUTO, enabled = enabled) {
                onPick(AcFan.AUTO)
            }
        }
        Surface(
            modifier = Modifier.weight(1f).height(KeyHeight).alpha(if (enabled) 1f else 0.35f),
            shape = KeyShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                speeds.forEachIndexed { index, fan ->
                    val lit = selected != AcFan.AUTO && selected.ordinal >= fan.ordinal
                    val color by animateColorAsState(
                        if (lit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                        label = "barra",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(enabled = enabled, role = Role.RadioButton) { onPick(fan) }
                            .semantics {
                                contentDescription = "Ventilação ${fan.label().lowercase()}"
                                this.selected = selected == fan
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.4f + 0.3f * index)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color),
                        )
                    }
                }
            }
        }
    }
}

private fun AcMode.label(): String = when (this) {
    AcMode.COOL -> "Frio"
    AcMode.HEAT -> "Calor"
    AcMode.FAN -> "Ventilar"
    AcMode.DRY -> "Seco"
    AcMode.AUTO -> "Auto"
}

private fun AcFan.label(): String = when (this) {
    AcFan.AUTO -> "Auto"
    AcFan.LOW -> "Baixa"
    AcFan.MID -> "Média"
    AcFan.HIGH -> "Alta"
}

/** Texto ao lado da luz do topo para o que acabou de ser enviado. */
private fun AcState.describe(action: AcAction): String = when (action) {
    // No modelo A a tecla só inverte o estado do ar, então o app não sabe se ligou ou desligou.
    AcAction.POWER -> if (model == AcModel.A) "Liga/desliga" else if (power) "Ligar" else "Desligar"
    AcAction.TEMP -> "$temp °C"
    AcAction.MODE -> mode.label()
    AcAction.FAN -> "Ventilação ${fan.label().lowercase()}"
}
