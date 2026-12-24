package br.renan.renanremote.ui.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteSizes
import br.renan.renanremote.ui.theme.RemoteType

enum class DPadKey(internal val description: String) {
    Up("Cima"), Down("Baixo"), Left("Esquerda"), Right("Direita"), Ok("OK"),
}

/** Direcional circular. As setas repetem ao segurar; fora de [enabled] a tecla fica apagada. */
@Composable
fun DPad(
    onKey: (DPadKey) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Set<DPadKey> = DPadKey.entries.toSet(),
    onRepeat: (DPadKey) -> Unit = onKey,
) {
    DPadFrame(modifier) { key, place ->
        val ok = key == DPadKey.Ok
        RemoteKey(
            description = key.description,
            onClick = { onKey(key) },
            modifier = place,
            tone = if (ok) KeyTone.Accent else KeyTone.Ghost,
            shape = CircleShape,
            enabled = key in enabled,
            repeat = !ok,
            onRepeat = { onRepeat(key) },
        ) {
            DPadContent(key)
        }
    }
}

/** Desenho do direcional, sem toque. */
@Composable
fun DPadFace(
    modifier: Modifier = Modifier,
    pressed: DPadKey? = null,
    enabled: Set<DPadKey> = DPadKey.entries.toSet(),
) {
    DPadFrame(modifier) { key, place ->
        KeyFace(
            pressed = key == pressed,
            modifier = place,
            enabled = key in enabled,
            tone = if (key == DPadKey.Ok) KeyTone.Accent else KeyTone.Ghost,
            shape = CircleShape,
        ) {
            DPadContent(key)
        }
    }
}

@Composable
private fun DPadContent(key: DPadKey) {
    when (key) {
        DPadKey.Up -> KeyIcon(RemoteIcons.Up)
        DPadKey.Down -> KeyIcon(RemoteIcons.Down)
        DPadKey.Left -> KeyIcon(RemoteIcons.Left)
        DPadKey.Right -> KeyIcon(RemoteIcons.Right)
        // O texto repete a descrição da tecla, que já vai para o leitor de tela.
        DPadKey.Ok -> Text("OK", style = RemoteType.Ok, maxLines = 1)
    }
}

@Composable
private fun DPadFrame(modifier: Modifier, key: @Composable (DPadKey, Modifier) -> Unit) {
    Box(modifier.size(RemoteSizes.DPad).background(RemotePalette.Key, CircleShape)) {
        fun BoxScope.arrow(alignment: Alignment) = Modifier.align(alignment).padding(8.dp).size(RemoteSizes.RoundKey)
        key(DPadKey.Up, arrow(Alignment.TopCenter))
        key(DPadKey.Down, arrow(Alignment.BottomCenter))
        key(DPadKey.Left, arrow(Alignment.CenterStart))
        key(DPadKey.Right, arrow(Alignment.CenterEnd))
        key(DPadKey.Ok, Modifier.align(Alignment.Center).size(RemoteSizes.DPadOk))
    }
}
