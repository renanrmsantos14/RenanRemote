package br.renan.renanremote.ui.remote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.catalog.ProfileKey
import br.renan.renanremote.ui.kit.CircleKey
import br.renan.renanremote.ui.kit.KeyTone
import br.renan.renanremote.ui.kit.RemoteIcons
import br.renan.renanremote.ui.kit.RemoteKey
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteSizes
import br.renan.renanremote.ui.theme.RemoteType

/** Folha que sobe sobre o controle. */
internal sealed interface Panel {
    data object Numbers : Panel

    data class More(val keys: List<ProfileKey>) : Panel
}

private val digits = listOf(
    Key.DIGIT_1, Key.DIGIT_2, Key.DIGIT_3, Key.DIGIT_4, Key.DIGIT_5,
    Key.DIGIT_6, Key.DIGIT_7, Key.DIGIT_8, Key.DIGIT_9,
)

internal val numberKeys: List<Key> = digits + listOf(Key.DIGIT_0, Key.DASH, Key.DIGIT_10)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PanelSheet(panel: Panel, pad: Pad, command: String?, onClose: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = RemotePalette.Card,
        dragHandle = null,
    ) {
        Column(
            Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (panel is Panel.Numbers) "Números" else "Mais teclas",
                    modifier = Modifier.weight(1f),
                    style = RemoteType.Title,
                )
                // O topo fica atrás da folha: o último comando aparece aqui também.
                Text(
                    command.orEmpty(),
                    modifier = Modifier.padding(horizontal = 8.dp),
                    style = RemoteType.Mono,
                    color = RemotePalette.TextSecondary,
                    maxLines = 1,
                )
                CircleKey(RemoteIcons.Close, "Fechar", onClose, diameter = 48.dp, tone = KeyTone.Raised)
            }
            when (panel) {
                Panel.Numbers -> Numbers(pad)
                is Panel.More -> MoreKeys(pad, panel.keys)
            }
        }
    }
}

@Composable
private fun Numbers(pad: Pad) {
    digits.chunked(3).forEach { row ->
        KeyRow { row.forEach { PadLabel(pad, it, it.label.orEmpty(), Modifier.weight(1f), true, KeyTone.Raised) } }
    }
    KeyRow {
        Extra(pad, Key.DASH, Modifier.weight(1f))
        PadLabel(pad, Key.DIGIT_0, "0", Modifier.weight(1f), true, KeyTone.Raised)
        Extra(pad, Key.DIGIT_10, Modifier.weight(1f))
    }
}

/** Tecla do lado do zero: só existe em alguns controles. */
@Composable
private fun Extra(pad: Pad, key: Key, modifier: Modifier) {
    if (pad.has(key)) {
        PadLabel(pad, key, key.label.orEmpty(), modifier, true, KeyTone.Raised)
    } else {
        Spacer(modifier)
    }
}

/** Grade com o resto do controle. Nenhuma repete: a lista rola. */
@Composable
private fun MoreKeys(pad: Pad, keys: List<ProfileKey>) {
    LazyVerticalGrid(
        GridCells.Fixed(3),
        Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(keys) { key ->
            RemoteKey(null, { pad.press(key) }, Modifier.height(RemoteSizes.KeyHeight), KeyTone.Raised) {
                Text(
                    key.label,
                    modifier = Modifier.padding(horizontal = 6.dp),
                    style = RemoteType.Step,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
