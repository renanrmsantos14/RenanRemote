package br.renan.renanremote.ui.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import br.renan.renanremote.ui.kit.ChoiceChip
import br.renan.renanremote.ui.kit.DeviceArt
import br.renan.renanremote.ui.kit.KeyTone
import br.renan.renanremote.ui.kit.LabelKey
import br.renan.renanremote.ui.theme.RemoteShapes

private val suggestedRooms = listOf("Sala", "Quarto", "Cozinha", "Escritório")

@Composable
internal fun NameStep(
    step: Step.Name,
    rooms: List<String>,
    onName: (String) -> Unit,
    onRoom: (String) -> Unit,
    onSave: () -> Unit,
) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DeviceArt(step.type, Modifier.fillMaxWidth().height(150.dp).clip(RemoteShapes.Card), animate = false)
            SectionLabel("NOME")
            Field(step.name, onName, "Nome")
            Spacer(Modifier.height(2.dp))
            SectionLabel("CÔMODO")
            Field(step.room, onRoom, "Cômodo", placeholder = "Outro cômodo")
            val choices = (rooms + suggestedRooms).filter { it.isNotBlank() }.distinctBy(::fold)
            for (pair in choices.chunked(2)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (room in pair) {
                        ChoiceChip(room, fold(room) == fold(step.room), { onRoom(room) }, Modifier.weight(1f))
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        LabelKey("Salvar", onSave, Modifier.fillMaxWidth().height(60.dp), tone = KeyTone.Accent)
    }
}
