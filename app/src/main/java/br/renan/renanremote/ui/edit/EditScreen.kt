package br.renan.renanremote.ui.edit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import br.renan.renanremote.devices.Device
import br.renan.renanremote.devices.Driver
import br.renan.renanremote.devices.title
import br.renan.renanremote.ui.Field
import br.renan.renanremote.ui.RoomChips
import br.renan.renanremote.ui.SectionLabel
import br.renan.renanremote.ui.TopBar
import br.renan.renanremote.ui.joinDots
import br.renan.renanremote.ui.kit.ArtSize
import br.renan.renanremote.ui.kit.DeviceArt
import br.renan.renanremote.ui.kit.KeyTone
import br.renan.renanremote.ui.kit.LabelKey
import br.renan.renanremote.ui.kit.label
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteType

/**
 * Nome, cômodo, posição e exclusão de um aparelho. Nome e cômodo são gravados ao sair;
 * [onMove] recebe a posição nova.
 */
@Composable
fun EditScreen(
    device: Device,
    rooms: List<String>,
    position: Int,
    count: Int,
    onSave: (name: String, room: String) -> Unit,
    onMove: (Int) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(device.name) }
    var room by rememberSaveable { mutableStateOf(device.room) }
    var confirming by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val leave = {
        // Nome apagado não vale: fica o que estava.
        onSave(name.trim().ifEmpty { device.name }, room.trim())
        onBack()
    }
    BackHandler(onBack = leave)

    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        TopBar("Editar", leave)
        Identity(device)
        Section("Nome") { TitleField(name, "Nome") { name = it } }
        Section("Cômodo") {
            TitleField(room, "Cômodo") { room = it }
            RoomChips(rooms, room, columns = 3, sameAs = { it.lowercase() }) { option, selected ->
                focus.clearFocus()
                room = if (selected) "" else option
            }
        }
        if (count > 1) {
            Section("Posição ${position + 1} de $count") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LabelKey("Mover antes", { onMove(position - 1) }, Modifier.weight(1f), enabled = position > 0)
                    LabelKey("Mover depois", { onMove(position + 1) }, Modifier.weight(1f), enabled = position < count - 1)
                }
            }
        }
        LabelKey("Excluir aparelho", { confirming = true }, Modifier.fillMaxWidth(), tone = KeyTone.Danger)
    }

    if (confirming) {
        ConfirmDelete(
            device.name,
            onCancel = { confirming = false },
            onConfirm = {
                confirming = false
                onDelete()
            },
        )
    }
}

@Composable
private fun Identity(device: Device) {
    // No ar Consul o modelo que vale é o do estado, que o controle pode trocar.
    val model = when (val driver = device.driver) {
        is Driver.Consul -> driver.state.model.title
        is Driver.Keys -> device.model
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        DeviceArt(device.type, Modifier.size(64.dp).clip(RemoteShapes.Thumb), size = ArtSize.Thumb, animate = false)
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(joinDots(device.type.label, device.brand), style = RemoteType.CardTitle)
            if (model.isNotBlank()) Text(model, style = RemoteType.Secondary, color = RemotePalette.TextSecondary)
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(title)
        content()
    }
}

@Composable
private fun TitleField(value: String, name: String, onValue: (String) -> Unit) {
    Field(value, onValue, name, RemoteType.Title, inset = 16.dp, KeyboardCapitalization.Sentences, centered = false)
}

@Composable
private fun ConfirmDelete(name: String, onCancel: () -> Unit, onConfirm: () -> Unit) {
    Dialog(onDismissRequest = onCancel) {
        Column(
            Modifier
                .fillMaxWidth()
                // A janela do diálogo vai até as bordas; o fundo preto deixa as teclas aparecerem.
                .padding(horizontal = 20.dp)
                .background(RemotePalette.Background, RemoteShapes.Card)
                .border(1.dp, RemotePalette.Border, RemoteShapes.Card)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text("Excluir $name?", style = RemoteType.FeaturedTitle, color = RemotePalette.Text)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LabelKey("Cancelar", onCancel, Modifier.weight(1f))
                LabelKey("Excluir", onConfirm, Modifier.weight(1f), tone = KeyTone.Danger)
            }
        }
    }
}
