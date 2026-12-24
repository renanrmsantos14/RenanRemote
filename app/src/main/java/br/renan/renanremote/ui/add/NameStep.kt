package br.renan.renanremote.ui.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import br.renan.renanremote.ui.RoomChips
import br.renan.renanremote.ui.SectionLabel
import br.renan.renanremote.ui.fold
import br.renan.renanremote.ui.kit.DeviceArt
import br.renan.renanremote.ui.kit.KeyTone
import br.renan.renanremote.ui.kit.LabelKey
import br.renan.renanremote.ui.theme.RemoteShapes
import kotlinx.coroutines.delay

internal const val SAVE_GUARD_MS = 500L

@Composable
internal fun NameStep(
    step: Step.Name,
    rooms: List<String>,
    onName: (String) -> Unit,
    onRoom: (String) -> Unit,
    onSave: () -> Unit,
) {
    // O "Salvar" nasce onde estava o "Sim, funcionou": o segundo toque de um toque duplo não pode salvar.
    var armed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(SAVE_GUARD_MS)
        armed = true
    }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DeviceArt(step.type, Modifier.fillMaxWidth().height(150.dp).clip(RemoteShapes.Card), animate = false)
            SectionLabel("NOME", stepSection)
            StepField(step.name, onName, "Nome")
            Spacer(Modifier.height(2.dp))
            SectionLabel("CÔMODO", stepSection)
            StepField(step.room, onRoom, "Cômodo", placeholder = "Outro cômodo")
            RoomChips(rooms, step.room, columns = 2, sameAs = ::fold) { room, _ -> onRoom(room) }
        }
        LabelKey("Salvar", { if (armed) onSave() }, Modifier.fillMaxWidth().height(60.dp), tone = KeyTone.Accent)
    }
}
