package br.renan.renanremote.ui

// Provisório: trocado na integração. As telas de controle e de adicionar vêm de `ui/remote` e `ui/add`.

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.CatalogAssets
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

// Provisório: trocado na integração
@Composable
internal fun AddDevice(
    catalog: CatalogAssets,
    emitter: IrEmitter,
    rooms: List<String>,
    onDone: (Device) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().padding(20.dp)) {
        TopBar("Adicionar aparelho", onCancel)
    }
}
