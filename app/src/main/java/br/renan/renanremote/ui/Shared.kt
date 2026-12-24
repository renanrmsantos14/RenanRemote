package br.renan.renanremote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.renan.renanremote.devices.Device
import br.renan.renanremote.ui.kit.ChoiceChip
import br.renan.renanremote.ui.kit.CircleKey
import br.renan.renanremote.ui.kit.KeyTone
import br.renan.renanremote.ui.kit.RemoteIcons
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteType
import java.text.Normalizer

private val suggestedRooms = listOf("Sala", "Quarto", "Cozinha", "Escritório")

/** Cômodos já usados, na ordem dos aparelhos, sem repetir por causa de maiúsculas. */
internal fun rooms(devices: List<Device>): List<String> =
    devices.map { it.room }.filter { it.isNotBlank() }.distinctBy { it.lowercase() }

/** Sem maiúsculas nem acentos, para a busca e para não repetir cômodo. */
internal fun fold(text: String): String =
    Normalizer.normalize(text.trim(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "").lowercase()

/** As partes preenchidas de uma segunda linha, como "Sala · Samsung". */
internal fun joinDots(vararg parts: String): String = parts.filter { it.isNotBlank() }.joinToString(" · ")

/** Topo das telas internas: a tecla de voltar e o que a tela puser ao lado. */
@Composable
internal fun TopBar(onBack: () -> Unit, gap: Dp = 14.dp, content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(gap),
    ) {
        CircleKey(RemoteIcons.Left, "Voltar", onBack, diameter = 48.dp)
        content()
    }
}

@Composable
internal fun TopBar(title: String, onBack: () -> Unit) {
    TopBar(onBack) {
        Text(
            title,
            modifier = Modifier.semantics { heading() },
            style = RemoteType.FeaturedTitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Rótulo de grupo em maiúsculas. */
@Composable
internal fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(text.uppercase(), modifier, style = RemoteType.MonoLabel, color = RemotePalette.TextSecondary)
}

/**
 * Campo de uma linha na pele das teclas. Com [centered] o texto fica no meio da altura mínima; sem,
 * encostado no alto.
 */
@Composable
internal fun Field(
    value: String,
    onValue: (String) -> Unit,
    name: String,
    textStyle: TextStyle,
    inset: Dp,
    capitalization: KeyboardCapitalization,
    centered: Boolean,
    placeholder: String = "",
    clearable: Boolean = false,
) {
    val focus = LocalFocusManager.current
    val style = textStyle.copy(color = RemotePalette.Text)
    Row(
        Modifier.fillMaxWidth().clip(RemoteShapes.Key).background(RemotePalette.Key).heightIn(min = 54.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value,
            onValue,
            Modifier.weight(1f).heightIn(min = if (centered) 0.dp else 54.dp).semantics { contentDescription = name },
            textStyle = style,
            singleLine = true,
            cursorBrush = SolidColor(RemotePalette.Accent),
            keyboardOptions = KeyboardOptions(capitalization = capitalization, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
            decorationBox = { input ->
                Box(Modifier.padding(horizontal = inset, vertical = 14.dp)) {
                    if (value.isEmpty()) Text(placeholder, style = style, color = RemotePalette.TextSecondary)
                    input()
                }
            },
        )
        if (clearable && value.isNotEmpty()) {
            CircleKey(RemoteIcons.Close, "Limpar busca", { onValue("") }, diameter = 48.dp, tone = KeyTone.Ghost)
        }
    }
}

/**
 * Os cômodos já usados e os sugeridos, em linhas de [columns]. [sameAs] diz quando dois nomes são o
 * mesmo cômodo. As linhas entram direto na coluna de quem chama, com o espaçamento dela.
 */
@Composable
internal fun RoomChips(
    rooms: List<String>,
    current: String,
    columns: Int,
    sameAs: (String) -> String,
    onPick: (room: String, selected: Boolean) -> Unit,
) {
    (rooms + suggestedRooms).distinctBy(sameAs).chunked(columns).forEach { line ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            line.forEach { room ->
                val selected = sameAs(room) == sameAs(current.trim())
                ChoiceChip(room, selected, { onPick(room, selected) }, Modifier.weight(1f))
            }
            repeat(columns - line.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}
