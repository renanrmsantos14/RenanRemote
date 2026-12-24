package br.renan.renanremote.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import br.renan.renanremote.ui.kit.KeyTone
import br.renan.renanremote.ui.kit.LabelKey
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteType
import br.renan.renanremote.update.UpdateUi

/** Aviso de versão nova: baixar, acompanhar o download ou tentar de novo. */
@Composable
fun UpdateBanner(update: UpdateUi, onInstall: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .background(RemotePalette.Card, RemoteShapes.Card)
            .border(1.dp, RemotePalette.Border, RemoteShapes.Card)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (update) {
            is UpdateUi.Available -> {
                Text("Versão ${update.version} disponível", style = RemoteType.CardTitle)
                LabelKey("Atualizar", onInstall, Modifier.fillMaxWidth(), tone = KeyTone.Accent)
            }
            is UpdateUi.Downloading -> {
                val progress by animateFloatAsState(update.progress, label = "download")
                Text("Baixando ${(update.progress * 100).toInt()}%", style = RemoteType.CardTitle)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(RemotePalette.KeyRaised)
                        .semantics { progressBarRangeInfo = ProgressBarRangeInfo(update.progress, 0f..1f) },
                ) {
                    Box(Modifier.fillMaxWidth(progress).height(6.dp).background(RemotePalette.Accent))
                }
            }
            is UpdateUi.Failed -> {
                Text(
                    "Não foi possível baixar a ${update.version}",
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = RemoteType.CardTitle,
                    color = RemotePalette.Danger,
                )
                LabelKey("Tentar de novo", onInstall, Modifier.fillMaxWidth(), tone = KeyTone.Raised)
            }
        }
    }
}
