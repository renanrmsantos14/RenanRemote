package br.renan.renanremote.ui.remote

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.devices.Device
import br.renan.renanremote.devices.Driver
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ir.IrEmitter
import br.renan.renanremote.ui.kit.DeviceHeader
import br.renan.renanremote.ui.theme.RemotePalette

/**
 * Controle de um aparelho salvo: topo, teclas do tipo e barra de troca. [onConsulState] grava o
 * estado novo do ar Consul, que volta em [device].
 */
@Composable
fun DeviceRemote(
    device: Device,
    devices: List<Device>,
    emitter: IrEmitter,
    onConsulState: (AcState) -> Unit,
    onSwitch: (Device) -> Unit,
    onHome: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize().background(RemotePalette.Background).systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Trocar de aparelho zera o último comando, a rolagem e o painel aberto; a barra fica.
        key(device.id) {
            DeviceControl(device, emitter, onConsulState, onHome, onEdit, Modifier.weight(1f))
        }
        DeviceSwitcher(devices, device, onSwitch, onHome)
    }
}

@Composable
private fun DeviceControl(
    device: Device,
    emitter: IrEmitter,
    onConsulState: (AcState) -> Unit,
    onHome: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier,
) {
    val status = remember { SendStatus() }
    var panel by remember { mutableStateOf<Panel?>(null) }
    val driver = device.driver

    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        DeviceHeader(
            type = device.type,
            name = device.name,
            subtitle = listOf(device.room, device.brand).filter { it.isNotBlank() }.joinToString(" · "),
            command = status.command,
            sendStamp = status.stamp,
            hasEmitter = emitter.available,
            on = driver !is Driver.Consul || driver.state.power,
            onBack = onHome,
            onEdit = onEdit,
        )
        val body = Modifier.weight(1f)
        when (driver) {
            is Driver.Consul -> AcConsulRemote(driver.state, emitter, status, onConsulState, body)
            is Driver.Keys -> {
                val pad = remember(driver.keys, emitter) { Pad(driver.keys, emitter, status) }
                val open: (Panel) -> Unit = { panel = it }
                when (device.type) {
                    DeviceType.TV, DeviceType.SET_TOP_BOX -> TvRemote(pad, open, body)
                    DeviceType.AUDIO -> SoundRemote(pad, open, body)
                    DeviceType.PROJECTOR -> ProjectorRemote(pad, open, body)
                    DeviceType.FAN -> FanRemote(pad, open, body)
                    DeviceType.LIGHT -> LightRemote(pad, open, body)
                    DeviceType.AC -> AcBasicRemote(pad, open, body)
                }
                panel?.let { PanelSheet(it, pad, status.command) { panel = null } }
            }
        }
    }
}
