package br.renan.renanremote.ui.remote

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.ui.kit.DeviceArt
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteType

/**
 * Miolo do controle. Ocupa a altura que sobra e só rola quando não cabe (tela baixa, fonte grande):
 * tecla que repete dispara ao encostar e não combina com arrasto. [minHeight] é o mínimo das telas
 * com cartão elástico.
 */
@Composable
internal fun RemoteBody(
    modifier: Modifier = Modifier,
    minHeight: Dp = 0.dp,
    arrangement: Arrangement.Vertical = Arrangement.spacedBy(10.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val scroll = rememberScrollState()
        Column(
            Modifier.fillMaxWidth()
                .verticalScroll(scroll, enabled = scroll.canScrollForward || scroll.canScrollBackward)
                .heightIn(min = max(maxHeight, minHeight)),
            verticalArrangement = arrangement,
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}

/** Linha de teclas de largura cheia. */
@Composable
internal fun KeyRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** Primeira linha: três teclas redondas espalhadas, com o liga/desliga no meio. */
@Composable
internal fun TopRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** Rótulo de grupo em maiúsculas, alinhado à esquerda. */
@Composable
internal fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        modifier = Modifier.fillMaxWidth(),
        style = RemoteType.MonoLabel,
        color = RemotePalette.TextSecondary,
    )
}

/** Cartão com a ilustração do aparelho ao fundo e teclas por cima. */
@Composable
internal fun ArtCard(
    type: DeviceType,
    modifier: Modifier = Modifier,
    on: Boolean = true,
    animate: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier.fillMaxWidth().clip(RemoteShapes.Card).background(RemotePalette.Card)
            .border(1.dp, RemotePalette.Border, RemoteShapes.Card),
    ) {
        DeviceArt(type, Modifier.matchParentSize(), on = on, animate = animate)
        content()
    }
}
