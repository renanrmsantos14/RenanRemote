package br.renan.renanremote.ui.remote

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.ir.AcAction
import br.renan.renanremote.ir.AcFan
import br.renan.renanremote.ir.AcMode
import br.renan.renanremote.ir.AcModel
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ir.IrEmitter
import br.renan.renanremote.ui.SectionLabel
import br.renan.renanremote.ui.kit.ChoiceChip
import br.renan.renanremote.ui.kit.KeyTone
import br.renan.renanremote.ui.kit.PowerKey
import br.renan.renanremote.ui.kit.RemoteKey
import br.renan.renanremote.ui.theme.RemoteMotion
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteSizes

/**
 * Ar Consul: cada toque manda o estado inteiro, como o controle original. O ar não responde, então
 * [state] é só o que foi enviado por último. Desligado, só o liga/desliga age.
 *
 * No modelo A o liga/desliga só inverte o ar: se alguém usar o controle original, o app fica ao
 * contrário e travaria as teclas com o ar ligado. Por isso ele pergunta como o ar está e acerta o
 * estado sem enviar nada.
 */
@Composable
internal fun AcConsulRemote(
    state: AcState,
    emitter: IrEmitter,
    status: SendStatus,
    onState: (AcState) -> Unit,
    modifier: Modifier = Modifier,
) {
    val current = state.normalized()
    val send: (AcState, AcAction) -> Unit = { change, action ->
        val next = change.normalized()
        val sent = emitter.send(next, action)
        status.report(sent, next.describe(action))
        // O que não saiu do celular não vira estado.
        if (sent) onState(next)
    }
    val on = current.power
    val model = current.model
    val usesTemp = model.usesTemp(current.mode)
    val usesFan = model.usesFan(current.mode)
    fun step(delta: Int): (() -> Unit)? {
        val temp = current.temp + delta
        if (!on || !usesTemp || temp !in model.temps) return null
        return { send(current.copy(temp = temp), AcAction.TEMP) }
    }
    val line = when {
        !on -> "Desligado"
        !usesFan -> current.mode.label
        else -> "${current.mode.label} · ventilação ${current.fan.label.lowercase()}"
    }

    RemoteBody(modifier, minHeight = 500.dp) {
        ArtCard(DeviceType.AC, Modifier.weight(1f), on = on, animate = on) {
            PowerKey(
                { send(current.copy(power = !on), AcAction.POWER) },
                Modifier.align(Alignment.TopEnd).padding(16.dp),
                diameter = RemoteSizes.RoundKey,
                background = RemotePalette.KeyOnArt,
            )
            Temperature(
                current.temp,
                line,
                dimmed = !on || !usesTemp,
                up = step(1),
                down = step(-1),
                fix = if (model != AcModel.A) {
                    null
                } else {
                    (if (on) "O ar está desligado?" else "O ar está ligado?") to { onState(current.copy(power = !on)) }
                },
            )
        }
        SectionLabel("Modo", Modifier.fillMaxWidth())
        KeyRow {
            model.modes.forEach { mode ->
                ChoiceChip(
                    mode.label,
                    selected = mode == current.mode,
                    onClick = { send(current.copy(mode = mode), AcAction.MODE) },
                    modifier = Modifier.weight(1f),
                    enabled = on,
                )
            }
        }
        SectionLabel("Ventilação", Modifier.fillMaxWidth())
        FanRow(model, current, enabled = on && usesFan) { send(current.copy(fan = it), AcAction.FAN) }
    }
}

/** "Auto" (quando o modelo tem) e as velocidades em barras, acesas até a escolhida. */
@Composable
private fun FanRow(model: AcModel, state: AcState, enabled: Boolean, onPick: (AcFan) -> Unit) {
    val offered = model.fansFor(state.mode)
    val levels = model.fans - AcFan.AUTO
    KeyRow {
        if (AcFan.AUTO in model.fans) {
            ChoiceChip(
                AcFan.AUTO.label,
                selected = state.fan == AcFan.AUTO,
                onClick = { onPick(AcFan.AUTO) },
                modifier = Modifier.width(86.dp),
                enabled = enabled && AcFan.AUTO in offered,
            )
        }
        Row(
            Modifier.weight(1f).background(RemotePalette.Key, RemoteShapes.Key).padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            levels.forEachIndexed { index, fan ->
                val lit = state.fan != AcFan.AUTO && index <= levels.indexOf(state.fan)
                RemoteKey(
                    "Ventilação ${fan.label.lowercase()}",
                    { onPick(fan) },
                    Modifier.weight(1f).height(RemoteSizes.KeyHeight).semantics { selected = state.fan == fan },
                    KeyTone.Ghost,
                    enabled = enabled,
                ) {
                    Box(
                        Modifier.fillMaxWidth().height(RemoteSizes.KeyHeight).padding(horizontal = 4.dp, vertical = 12.dp),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            Modifier.fillMaxWidth().height((10 + 8 * index).dp)
                                .alpha(if (enabled) 1f else RemoteMotion.DISABLED_ALPHA)
                                .background(
                                    if (lit) RemotePalette.Accent else RemotePalette.Dashed,
                                    RoundedCornerShape(4.dp),
                                ),
                        )
                    }
                }
            }
        }
    }
}

/** O nome do que acabou de ser enviado, para o topo. */
private fun AcState.describe(action: AcAction): String = when (action) {
    // No modelo A a tecla só inverte o estado do ar, então o app não sabe se ligou ou desligou.
    AcAction.POWER -> if (model == AcModel.A) "Liga/desliga" else if (power) "Ligar" else "Desligar"
    AcAction.TEMP -> "$temp °C"
    AcAction.MODE -> mode.label
    AcAction.FAN -> "Ventilação ${fan.label.lowercase()}"
}

internal val AcMode.label: String
    get() = when (this) {
        AcMode.COOL -> "Frio"
        AcMode.HEAT -> "Calor"
        AcMode.FAN -> "Ventilar"
        AcMode.DRY -> "Seco"
        AcMode.AUTO -> "Auto"
    }

private val AcFan.label: String
    get() = when (this) {
        AcFan.AUTO -> "Auto"
        AcFan.LOW -> "Baixa"
        AcFan.MID -> "Média"
        AcFan.HIGH -> "Alta"
    }
