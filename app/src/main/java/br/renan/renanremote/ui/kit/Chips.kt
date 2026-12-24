package br.renan.renanremote.ui.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteSizes
import br.renan.renanremote.ui.theme.RemoteType

/**
 * Chip de escolha; o marcado fica âmbar. Com [multiple], vários podem ficar marcados
 * e cada marcado ganha o visto.
 */
@Composable
fun ChoiceChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    multiple: Boolean = false,
    enabled: Boolean = true,
) {
    RemoteKey(
        description = null,
        onClick = onClick,
        modifier = modifier.height(RemoteSizes.KeyHeight).semantics {
            if (multiple) {
                role = Role.Checkbox
                toggleableState = ToggleableState(selected)
            } else {
                this.selected = selected
            }
        },
        tone = if (selected) KeyTone.Accent else KeyTone.Normal,
        enabled = enabled,
    ) {
        ChoiceChipContent(text, check = multiple && selected)
    }
}

/** Desenho do chip de escolha, sem toque. */
@Composable
fun ChoiceChipFace(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    multiple: Boolean = false,
    pressed: Boolean = false,
    enabled: Boolean = true,
) {
    KeyFace(pressed, modifier.height(RemoteSizes.KeyHeight), enabled, if (selected) KeyTone.Accent else KeyTone.Normal) {
        ChoiceChipContent(text, check = multiple && selected)
    }
}

@Composable
private fun ChoiceChipContent(text: String, check: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        if (check) KeyIcon(RemoteIcons.CheckBold, 15.dp)
        // O visto muda a largura que sobra: o texto volta a medir do tamanho cheio.
        key(check) { KeyText(text) }
    }
}

enum class StepState { Done, Current, Upcoming }

/** Etapa do assistente ("TV ✓ / Samsung ✓ / Teste"). Só informa, não é tecla. */
@Composable
fun StepChip(text: String, state: StepState, modifier: Modifier = Modifier) {
    val current = state == StepState.Current
    val spoken = when (state) {
        StepState.Done -> "$text, concluído"
        StepState.Current -> "$text, etapa atual"
        StepState.Upcoming -> text
    }
    Row(
        modifier = modifier
            .semantics(mergeDescendants = true) { contentDescription = spoken }
            .defaultMinSize(minHeight = 34.dp)
            .background(if (current) RemotePalette.Accent else RemotePalette.Key, RemoteShapes.Chip)
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (state == StepState.Done) KeyIcon(RemoteIcons.CheckBold, 15.dp, RemotePalette.Accent)
        Text(
            text,
            style = RemoteType.Step,
            color = when (state) {
                StepState.Current -> RemotePalette.OnAccent
                StepState.Done -> RemotePalette.TextKey
                StepState.Upcoming -> RemotePalette.TextSecondary
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
