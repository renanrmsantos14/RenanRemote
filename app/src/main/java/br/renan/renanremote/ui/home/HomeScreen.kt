package br.renan.renanremote.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.renan.renanremote.BuildConfig
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.devices.Device
import br.renan.renanremote.devices.Driver
import br.renan.renanremote.ir.AcAction
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ir.IrEmitter
import br.renan.renanremote.ui.joinDots
import br.renan.renanremote.ui.kit.AddDeviceCard
import br.renan.renanremote.ui.kit.CircleKey
import br.renan.renanremote.ui.kit.DeviceArt
import br.renan.renanremote.ui.kit.DeviceCard
import br.renan.renanremote.ui.kit.KeyTone
import br.renan.renanremote.ui.kit.LabelKey
import br.renan.renanremote.ui.kit.NoEmitterNotice
import br.renan.renanremote.ui.kit.RemoteIcons
import br.renan.renanremote.ui.remote.label
import br.renan.renanremote.ui.rooms
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteType
import br.renan.renanremote.update.UpdateUi
import kotlinx.coroutines.launch

/** Os aparelhos salvos em cartões, filtrados por [room] (nulo = todos). */
@Composable
fun HomeScreen(
    devices: List<Device>,
    room: String?,
    onRoom: (String?) -> Unit,
    scroll: LazyListState,
    emitter: IrEmitter,
    update: UpdateUi?,
    onInstallUpdate: () -> Unit,
    onOpen: (Device) -> Unit,
    onEdit: (Device) -> Unit,
    onAdd: () -> Unit,
    onAbout: () -> Unit,
    onConsulState: (Device, AcState) -> Unit,
) {
    val rooms = rooms(devices)
    // Cômodo que deixou de existir volta a mostrar todos.
    val active = rooms.firstOrNull { it.equals(room, ignoreCase = true) }
    val shown = if (active == null) devices else devices.filter { it.room.equals(active, ignoreCase = true) }
    val scope = rememberCoroutineScope()
    val lastOn = remember { mutableMapOf<String, Boolean>() }

    val card: @Composable (Device, Modifier, Boolean) -> Unit = { device, cardModifier, featured ->
        HomeCard(
            device,
            featured,
            onOpen = { onOpen(device) },
            onEdit = { onEdit(device) },
            onPower = powerAction(device, emitter, lastOn) { onConsulState(device, it) },
            cardModifier,
        )
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val select = { value: String? ->
                onRoom(value)
                scope.launch { scroll.scrollToItem(0) }
                Unit
            }
            val filters = rememberScrollState()
            Row(Modifier.weight(1f).fadeEnd { filters.canScrollForward }.horizontalScroll(filters)) {
                if (devices.isEmpty()) {
                    Text("Aparelhos", style = RemoteType.Display, maxLines = 1)
                } else {
                    Filter("Todos", active == null) { select(null) }
                    rooms.forEach { Filter(it, it == active) { select(it) } }
                }
            }
            CircleKey(
                Icons.Outlined.Info,
                "Sobre",
                onAbout,
                diameter = 48.dp,
                tone = KeyTone.Ghost,
                iconTint = RemotePalette.TextSecondary,
            )
            if (devices.isNotEmpty()) {
                CircleKey(RemoteIcons.Plus, "Adicionar aparelho", onAdd, diameter = 48.dp, iconTint = RemotePalette.Accent)
            }
        }

        LazyColumn(
            Modifier.weight(1f),
            state = scroll,
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (!emitter.available) item("emissor") { NoEmitterNotice() }
            if (update != null) item("atualizacao") { UpdateBanner(update, onInstallUpdate) }
            if (devices.isEmpty()) {
                item("vazio") { Empty(onAdd) }
            } else {
                item(shown.first().id) { card(shown.first(), Modifier.fillMaxWidth(), true) }
                // O nulo é o lugar do cartão "Adicionar".
                items((shown.drop(1) + null).chunked(2), key = { it.first()?.id ?: "adicionar" }) { pair ->
                    Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        pair.forEach { device ->
                            val half = Modifier.weight(1f).fillMaxHeight()
                            if (device == null) AddDeviceCard(onAdd, half) else card(device, half, false)
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            item("versao") {
                Text(
                    "v${BuildConfig.VERSION_NAME} · ${BuildConfig.BUILD_TIME}",
                    modifier = Modifier.fillMaxWidth(),
                    style = RemoteType.Mono,
                    color = RemotePalette.TextSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Esmaece a ponta direita enquanto há mais para rolar, para o nome não parecer cortado. */
private fun Modifier.fadeEnd(visible: () -> Boolean): Modifier = drawWithContent {
    drawContent()
    if (visible()) {
        val start = size.width - 32.dp.toPx()
        val fade = Brush.horizontalGradient(listOf(Color.Transparent, RemotePalette.Background), start, size.width)
        drawRect(fade, Offset(start, 0f))
    }
}

@Composable
private fun RowScope.Filter(text: String, active: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .alignByBaseline()
            .clip(RemoteShapes.Key)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { selected = active }
            .heightIn(min = 48.dp)
            .padding(end = 14.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text,
            modifier = Modifier.widthIn(max = 200.dp),
            style = if (active) RemoteType.Display else RemoteType.Ok,
            color = if (active) RemotePalette.Text else RemotePalette.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun HomeCard(
    device: Device,
    featured: Boolean,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onPower: (() -> Unit)?,
    modifier: Modifier,
) {
    // Infravermelho é mão única: só o ar Consul tem estado conhecido; o resto é desenhado ligado.
    val ac = (device.driver as? Driver.Consul)?.state
    val on = ac?.power ?: true
    val detail = when {
        ac == null -> device.brand
        ac.power -> ac.mode.label
        else -> "Desligado"
    }
    DeviceCard(
        type = device.type,
        name = device.name,
        room = joinDots(device.room, detail),
        onClick = onOpen,
        modifier = modifier.onLongPress("Editar", onEdit),
        featured = featured,
        artHeight = if (featured) 240.dp else 104.dp,
        on = on,
        reading = ac?.takeIf { it.power }?.let { "${it.temp}°" },
        onPower = onPower,
    )
}

/**
 * O liga/desliga do cartão, ou nulo se o aparelho não tem a tecla. Controle com ligar e desligar
 * separados alterna a cada toque, começando por ligar: [lastOn] guarda o que cada um mandou por último.
 */
private fun powerAction(
    device: Device,
    emitter: IrEmitter,
    lastOn: MutableMap<String, Boolean>,
    onConsulState: (AcState) -> Unit,
): (() -> Unit)? =
    when (val driver = device.driver) {
        is Driver.Keys -> {
            val toggle = driver.code(Key.POWER)
            val on = driver.code(Key.POWER_ON) ?: driver.code(Key.ON)
            val off = driver.code(Key.POWER_OFF) ?: driver.code(Key.OFF)
            when {
                toggle != null -> fun() { emitter.press(toggle) }
                on != null && off != null -> fun() {
                    val turnOn = lastOn[device.id] != true
                    if (emitter.press(if (turnOn) on else off)) lastOn[device.id] = turnOn
                }
                else -> (on ?: off)?.let { only -> { emitter.press(only) } }
            }
        }
        is Driver.Consul -> fun() {
            val next = driver.state.copy(power = !driver.state.power)
            // Sem envio, o ar não mudou: o estado fica como estava.
            if (emitter.send(next, AcAction.POWER)) onConsulState(next)
        }
    }

@Composable
private fun Empty(onAdd: () -> Unit) {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        DeviceArt(DeviceType.TV, Modifier.fillMaxWidth().height(268.dp).clip(RemoteShapes.Card), animate = false)
        Text("Nenhum aparelho", style = RemoteType.Title)
        LabelKey("Adicionar aparelho", onAdd, Modifier.fillMaxWidth(), tone = KeyTone.Accent)
    }
}
