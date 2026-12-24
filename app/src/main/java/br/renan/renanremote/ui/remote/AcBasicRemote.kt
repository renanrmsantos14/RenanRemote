package br.renan.renanremote.ui.remote

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.ui.SectionLabel
import br.renan.renanremote.ui.kit.ChoiceChip
import br.renan.renanremote.ui.kit.RemoteIcons
import kotlin.math.abs

/** Temperaturas gravadas na base: o número do id é o grau. */
private fun degrees(prefix: String): Map<Int, Key> =
    Key.entries.mapNotNull { key -> key.name.removePrefix(prefix).toIntOrNull()?.let { it to key } }.toMap()

private val coolStates = degrees("COOL_")
private val heatStates = degrees("HEAT_")
private const val START_TEMP = 23

private enum class BasicMode(val text: String, val key: Key) {
    Cool("Frio", Key.COOL),
    Heat("Calor", Key.HEAT),
    Dry("Seco", Key.DRY),
    Fan("Ventilar", Key.FAN),
    Auto("Auto", Key.AUTO),
}

/**
 * Ar de outra marca: só o que a base gravou. Os estados ("frio 23") vivem na tela; o app não sabe
 * como o ar está, então o número fica apagado até o primeiro envio.
 */
@Composable
internal fun AcBasicRemote(pad: Pad, open: (Panel) -> Unit, modifier: Modifier = Modifier) {
    var mode by remember { mutableStateOf<BasicMode?>(null) }
    var temp by remember { mutableIntStateOf(START_TEMP) }
    var sentTemp by remember { mutableStateOf(false) }

    val cool = coolStates.filterValues(pad::has)
    val heat = heatStates.filterValues(pad::has)
    // + e − só existem gravados para frio e calor: fora deles, mandam frio e a tela passa a dizer isso.
    val stepMode = if (mode == BasicMode.Heat || cool.isEmpty()) BasicMode.Heat else BasicMode.Cool
    val states = if (stepMode == BasicMode.Heat) heat else cool
    val shownTemp = states.nearest(temp)

    fun sendState(from: Map<Int, Key>, degree: Int) {
        temp = degree
        sentTemp = true
        pad.press(from.getValue(degree))
    }
    fun step(degree: Int?): (() -> Unit)? = degree?.let {
        {
            mode = stepMode
            sendState(states, it)
        }
    }
    fun keyStep(key: Key): (() -> Unit)? = if (pad.has(key)) ({ pad.press(key) }) else null

    /** A tecla de cada modo: com temperaturas gravadas, frio e calor mandam a da tela. */
    fun pick(choice: BasicMode) {
        mode = choice
        val recorded = when (choice) {
            BasicMode.Cool -> cool
            BasicMode.Heat -> heat
            else -> emptyMap()
        }
        val degree = recorded.nearest(temp)
        if (degree != null) sendState(recorded, degree) else pad.press(choice.key)
    }
    val modes = BasicMode.entries.filter {
        pad.has(it.key) || (it == BasicMode.Cool && cool.isNotEmpty()) || (it == BasicMode.Heat && heat.isNotEmpty())
    }

    val power = pad.power()
    val fan = pad.first(Key.FAN_SPEED, Key.SPEED)
    val swing = pad.first(Key.SWING, Key.OSCILLATE)
    val steps = if (states.isEmpty()) listOf(Key.TEMP_UP, Key.TEMP_DOWN) else emptyList()
    val shown = power.keys + steps + cool.values + heat.values + modes.map { it.key } + listOf(fan, swing, Key.TIMER)
    val more = pad.except(shown + if (modes.isEmpty()) listOf(Key.MODE) else emptyList())

    RemoteBody(modifier, minHeight = 480.dp) {
        ArtCard(DeviceType.AC, Modifier.weight(1f)) {
            ArtPower(pad, power)
            when {
                shownTemp != null -> Temperature(
                    shownTemp,
                    "Controle básico",
                    dimmed = !sentTemp,
                    up = step(states.keys.filter { it > shownTemp }.minOrNull()),
                    down = step(states.keys.filter { it < shownTemp }.maxOrNull()),
                )
                pad.has(Key.TEMP_UP) || pad.has(Key.TEMP_DOWN) -> Temperature(
                    null, "Controle básico · temperatura", false, keyStep(Key.TEMP_UP), keyStep(Key.TEMP_DOWN),
                )
                else -> Temperature(null, "Controle básico", false, null, null, keys = false)
            }
        }
        if (power.off != null) PowerControl(pad, power)
        if (modes.isNotEmpty()) {
            SectionLabel("Modo", Modifier.fillMaxWidth())
            KeyRow {
                modes.forEach {
                    ChoiceChip(it.text, selected = it == mode, onClick = { pick(it) }, modifier = Modifier.weight(1f))
                }
            }
        } else if (pad.has(Key.MODE)) {
            KeyRow { PadLabel(pad, Key.MODE, "Modo", Modifier.weight(1f)) }
        }
        KeyRow {
            PadCaption(pad, fan, RemoteIcons.Fan, "Ventilação", Modifier.weight(1f))
            PadCaption(pad, swing, RemoteIcons.Swing, "Oscilar", Modifier.weight(1f))
            PadCaption(pad, Key.TIMER, RemoteIcons.Timer, "Timer", Modifier.weight(1f))
            MoreCaption(more, open, Modifier.weight(1f))
        }
    }
}

/** A temperatura gravada mais perto de [temp]. */
private fun Map<Int, Key>.nearest(temp: Int): Int? = keys.minByOrNull { abs(it - temp) }
