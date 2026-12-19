package br.renan.renanremote.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.renan.renanremote.BuildConfig
import br.renan.renanremote.ir.AcAction
import br.renan.renanremote.ir.AcFan
import br.renan.renanremote.ir.AcMode
import br.renan.renanremote.ir.AcModel
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.update.UpdateUi

/**
 * Controle do ar Consul. Cada toque manda o estado inteiro (temperatura, modo e ventilação),
 * como o controle original; [state] é só o que foi enviado por último, porque o ar não responde.
 */
@Composable
fun AcScreen(
    irAvailable: Boolean,
    update: UpdateUi?,
    state: AcState,
    onDevice: (Device) -> Unit,
    onState: (AcState) -> Unit,
    onSend: (AcState, AcAction) -> Boolean,
    onInstallUpdate: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var feedback by remember {
        mutableStateOf(
            if (irAvailable) Feedback("Pronto para enviar", true, 0L)
            else Feedback("Sem emissor IR", false, 0L),
        )
    }

    val send: (AcState, AcAction) -> Unit = { next, action ->
        // No modelo B o quadro carrega ligado/desligado: mexer em qualquer ajuste liga o ar.
        val sent = if (action != AcAction.POWER && next.model == AcModel.B) next.copy(power = true) else next
        val ok = onSend(sent, action)
        onState(sent)
        haptics.performHapticFeedback(
            if (action == AcAction.POWER) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
        )
        val now = System.nanoTime()
        feedback = if (ok) Feedback("Enviado · ${sent.describe(action)}", true, now)
        else Feedback("Sem emissor IR", false, now)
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
        Reveal(0) { DeviceSwitch(Device.AC, irAvailable, onDevice) }

        Reveal(1) { FeedbackPill(feedback) }

        AnimatedVisibility(
            visible = update != null,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            update?.let { UpdateCard(it, onInstallUpdate) }
        }

        val usesTemp = state.model.usesTemp(state.mode)
        // No limite da faixa, ou em modo sem temperatura, o toque não envia nada.
        val stepTemp: (Int) -> Unit = { delta ->
            val temp = (state.temp + delta).coerceIn(state.model.temps)
            if (usesTemp && temp != state.temp) send(state.copy(temp = temp), AcAction.TEMP)
        }
        Reveal(2) { TempDisplay(state.temp, usesTemp) }

        Reveal(3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundKey("Temperatura menos", 64.dp, KeyGlyph.MINUS) { stepTemp(-1) }
                PowerKey(92.dp) { send(state.copy(power = !state.power), AcAction.POWER) }
                RoundKey("Temperatura mais", 64.dp, KeyGlyph.PLUS) { stepTemp(1) }
            }
        }

        Reveal(4) {
            Choices("Modo", state.model.modes, state.mode, { it.label() }) {
                send(state.copy(mode = it).normalized(), AcAction.MODE)
            }
        }

        Reveal(5) {
            Choices(
                title = "Ventilação",
                options = state.model.fansFor(state.mode),
                selected = state.fan,
                label = { it.label() },
                enabled = state.model.usesFan(state.mode),
            ) {
                send(state.copy(fan = it), AcAction.FAN)
            }
        }

        // Trocar de modelo não envia nada: só muda o protocolo dos próximos toques.
        Reveal(6) {
            Choices(
                title = "Se o ar não responder, troque o modelo",
                options = AcModel.entries,
                selected = state.model,
                label = { "Modelo ${it.name}" },
            ) {
                onState(state.copy(model = it).normalized())
            }
        }

        Text(
            text = "v${BuildConfig.VERSION_NAME} · ${BuildConfig.BUILD_TIME}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Temperatura enviada por último; apagada nos modos que a ignoram. */
@Composable
private fun TempDisplay(temp: Int, enabled: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.35f),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Top,
        ) {
            AnimatedContent(
                targetState = temp,
                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(90)) },
                label = "temperatura",
            ) { value ->
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = "°C",
                modifier = Modifier.padding(start = 4.dp, top = 10.dp),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Linha de opções em que uma fica marcada. */
@Composable
private fun <T> Choices(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    enabled: Boolean = true,
    onPick: (T) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.35f),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { option ->
                TextKey(label(option), Modifier.weight(1f), selected = option == selected, enabled = enabled) {
                    onPick(option)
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

/** Texto da pílula de retorno para o que acabou de ser enviado. */
private fun AcState.describe(action: AcAction): String = when (action) {
    // No modelo A a tecla só inverte o estado do ar, então o app não sabe se ligou ou desligou.
    AcAction.POWER -> if (model == AcModel.A) "Liga/desliga" else if (power) "Ligar" else "Desligar"
    AcAction.TEMP -> "$temp °C"
    AcAction.MODE -> mode.label()
    AcAction.FAN -> "Ventilação ${fan.label().lowercase()}"
}
