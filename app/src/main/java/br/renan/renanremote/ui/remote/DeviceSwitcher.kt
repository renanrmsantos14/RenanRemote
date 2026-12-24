package br.renan.renanremote.ui.remote

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.devices.Device
import br.renan.renanremote.ui.kit.RemoteIcons
import br.renan.renanremote.ui.kit.RemoteKey
import br.renan.renanremote.ui.kit.icon
import br.renan.renanremote.ui.kit.label
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteSizes
import br.renan.renanremote.ui.theme.RemoteType

private const val SHORT_NAME = 12
private val ItemWidth = RemoteSizes.MinTouch

/** Barra de baixo: um ícone por aparelho salvo, o atual com o nome, e o Início fixo no fim. */
@Composable
internal fun DeviceSwitcher(devices: List<Device>, current: Device, onSwitch: (Device) -> Unit, onHome: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(RemotePalette.Card, RemoteShapes.Card).padding(4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (devices.size > 1) {
            BoxWithConstraints(Modifier.weight(1f).clip(RemoteShapes.Key)) {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()).widthIn(min = maxWidth),
                    // Com poucos aparelhos eles se espalham pela barra, como no protótipo.
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    devices.forEach { device ->
                        key(device.id) { SwitcherItem(device, device.id == current.id) { onSwitch(device) } }
                    }
                }
            }
        }
        RemoteKey(
            "Todos os aparelhos",
            onHome,
            Modifier.width(ItemWidth).height(RemoteSizes.MinTouch),
            background = RemotePalette.Card,
            contentColor = RemotePalette.TextSecondary,
        ) {
            Icon(RemoteIcons.Home, contentDescription = null)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SwitcherItem(device: Device, selected: Boolean, onClick: () -> Unit) {
    val bring = remember { BringIntoViewRequester() }
    // Ao trocar de aparelho, o atual rola para dentro da barra.
    LaunchedEffect(selected) {
        if (selected) {
            // Antes do primeiro quadro a barra ainda não foi medida, e não há para onde rolar.
            withFrameNanos {}
            bring.bringIntoView()
        }
    }
    RemoteKey(
        device.name,
        onClick,
        Modifier.bringIntoViewRequester(bring).widthIn(min = ItemWidth).height(RemoteSizes.MinTouch)
            .semantics { this.selected = selected },
        shape = RemoteShapes.Key,
        background = if (selected) RemotePalette.Background else RemotePalette.Card,
        contentColor = if (selected) RemotePalette.Accent else RemotePalette.TextSecondary,
    ) {
        Row(
            Modifier.padding(horizontal = if (selected) 10.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        ) {
            Icon(device.type.icon, contentDescription = null)
            if (selected) {
                Text(
                    device.shortName,
                    modifier = Modifier.widthIn(max = 110.dp),
                    style = RemoteType.Step,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** O nome, quando é curto; senão o tipo. */
private val Device.shortName: String
    get() = when {
        name.length <= SHORT_NAME -> name
        type == DeviceType.AC -> "Ar"
        type == DeviceType.SET_TOP_BOX -> "Streaming"
        else -> type.label
    }
