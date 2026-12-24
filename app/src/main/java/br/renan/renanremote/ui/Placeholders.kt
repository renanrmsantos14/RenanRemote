package br.renan.renanremote.ui

// Provisório: trocado na integração. A tela de controle vem de `ui/remote`.

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.renan.renanremote.devices.Device
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ir.IrEmitter
import br.renan.renanremote.ui.kit.LabelKey

// Provisório: trocado na integração
@Composable
internal fun DeviceRemote(
    device: Device,
    devices: List<Device>,
    emitter: IrEmitter,
    onConsulState: (AcState) -> Unit,
    onSwitch: (Device) -> Unit,
    onHome: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TopBar(device.name, onHome)
        LabelKey("Editar", onEdit)
    }
}
