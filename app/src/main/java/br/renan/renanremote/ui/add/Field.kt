package br.renan.renanremote.ui.add

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import br.renan.renanremote.ui.kit.CircleKey
import br.renan.renanremote.ui.kit.KeyTone
import br.renan.renanremote.ui.kit.RemoteIcons
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteType

/** Campo de uma linha na pele das teclas. */
@Composable
internal fun Field(
    value: String,
    onValue: (String) -> Unit,
    name: String,
    modifier: Modifier = Modifier,
    placeholder: String = name,
    clearable: Boolean = false,
) {
    val focus = LocalFocusManager.current
    val style = RemoteType.Body.copy(fontSize = RemoteType.Title.fontSize, color = RemotePalette.Text)
    Row(
        modifier.fillMaxWidth().clip(RemoteShapes.Key).background(RemotePalette.Key).heightIn(min = 54.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value,
            onValue,
            Modifier.weight(1f).semantics { contentDescription = name },
            textStyle = style,
            singleLine = true,
            cursorBrush = SolidColor(RemotePalette.Accent),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
            decorationBox = { input ->
                Box(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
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
