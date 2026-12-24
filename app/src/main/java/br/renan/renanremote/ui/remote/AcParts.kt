package br.renan.renanremote.ui.remote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import br.renan.renanremote.ui.kit.CircleKey
import br.renan.renanremote.ui.kit.KeyTone
import br.renan.renanremote.ui.kit.RemoteIcons
import br.renan.renanremote.ui.kit.RemoteKey
import br.renan.renanremote.ui.theme.RemoteMotion
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteType

/**
 * Rodapé do cartão do ar: a temperatura grande (ou um rótulo, quando não há número) e a linha de
 * baixo à esquerda, mais e menos à direita (com [keys]); [up] ou [down] nulo deixa a tecla apagada.
 * [fix] é uma ação de texto abaixo da linha (rótulo e o que ela faz).
 */
@Composable
internal fun BoxScope.Temperature(
    temp: Int?,
    line: String,
    dimmed: Boolean,
    up: (() -> Unit)?,
    down: (() -> Unit)?,
    keys: Boolean = true,
    fix: Pair<String, () -> Unit>? = null,
) {
    Row(
        Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 24.dp, end = 16.dp, bottom = 16.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(Modifier.weight(1f).padding(bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (temp != null) {
                Row(Modifier.alpha(if (dimmed) RemoteMotion.DISABLED_ALPHA else 1f)) {
                    // Leitura gigante: não cresce com a fonte do sistema, que já não caberia no cartão.
                    val size = with(LocalDensity.current) { 104.dp.toSp() }
                    Text("$temp", style = RemoteType.Reading.copy(fontSize = size), maxLines = 1)
                    Text(
                        "°C",
                        modifier = Modifier.padding(start = 2.dp, top = 8.dp),
                        style = RemoteType.Question,
                        color = RemotePalette.TextSecondary,
                        maxLines = 1,
                    )
                }
            }
            Text(line, style = RemoteType.Body, color = RemotePalette.TextSecondary)
            if (fix != null) {
                val (label, action) = fix
                RemoteKey(null, action, Modifier.offset(x = (-12).dp), KeyTone.Ghost) {
                    Text(
                        label,
                        Modifier.align(Alignment.Center).padding(horizontal = 12.dp),
                        style = RemoteType.Secondary,
                        color = RemotePalette.Accent,
                        maxLines = 1,
                    )
                }
            }
        }
        if (keys) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StepKey(up, RemoteIcons.Plus, "Temperatura mais")
                StepKey(down, RemoteIcons.Minus, "Temperatura menos")
            }
        }
    }
}

@Composable
private fun StepKey(send: (() -> Unit)?, icon: ImageVector, description: String) {
    CircleKey(
        icon,
        description,
        { send?.invoke() },
        enabled = send != null,
        background = RemotePalette.KeyOnArt,
    )
}
