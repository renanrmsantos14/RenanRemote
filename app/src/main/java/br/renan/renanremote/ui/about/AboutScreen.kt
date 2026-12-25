package br.renan.renanremote.ui.about

import android.content.res.AssetManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import br.renan.renanremote.BuildConfig
import br.renan.renanremote.ui.SectionLabel
import br.renan.renanremote.ui.TopBar
import br.renan.renanremote.ui.home.UpdateBanner
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteType
import br.renan.renanremote.update.UpdateUi
import java.text.NumberFormat
import java.util.Locale

private const val SOURCE_CODE = "github.com/renanrmsantos14/RenanRemote"

/** Versão, atualização e créditos. Tudo vem de dentro do app: funciona sem internet. */
@Composable
fun AboutScreen(update: UpdateUi?, onInstallUpdate: () -> Unit, onBack: () -> Unit) {
    var notice by rememberSaveable { mutableStateOf<Notice?>(null) }
    val assets = LocalContext.current.assets
    notice?.let {
        License(it, assets, onBack = { notice = null })
        return
    }
    val catalog = remember(assets) { CatalogInfo.read(assets.text("catalogo/indice.txt")) }
    val uri = LocalUriHandler.current

    Page {
        TopBar("Sobre", onBack)
        Block("RenanRemote") {
            Text("v${BuildConfig.VERSION_NAME} · ${BuildConfig.BUILD_TIME}", style = RemoteType.MonoKey)
            if (update == null) Detail("Nenhuma atualização encontrada")
        }
        if (update != null) UpdateBanner(update, onInstallUpdate)
        Block("Catálogo de códigos") {
            val count = NumberFormat.getIntegerInstance(Locale("pt", "BR")).format(catalog.controls)
            Text("Flipper-IRDB (CC0)", style = RemoteType.CardTitle)
            Detail("$count controles · commit ${catalog.commit.take(7)}")
        }
        Block("Ar Komeco", onClick = { notice = Notice.SmartIr }) {
            Text("SmartIR", style = RemoteType.CardTitle)
            Detail("Licença MIT")
        }
        Block("Fonte", onClick = { notice = Notice.Geist }) {
            Text("Geist", style = RemoteType.CardTitle)
            Detail("Licença OFL")
        }
        Block("Código-fonte", onClick = { uri.openUri("https://$SOURCE_CODE") }) {
            Text(SOURCE_CODE, style = RemoteType.Body)
        }
    }
}

internal class CatalogInfo(val commit: String, val controls: Int) {
    companion object {
        /** `indice.txt`: a linha `commit` e uma linha por tipo, com a contagem de perfis na terceira coluna. */
        fun read(text: String): CatalogInfo {
            val rows = text.lines().map { it.split('\t') }
            return CatalogInfo(
                commit = rows.firstOrNull { it[0] == "commit" }?.getOrNull(1).orEmpty(),
                controls = rows.filter { it[0] != "commit" && !it[0].startsWith("#") }
                    .sumOf { it.getOrNull(2)?.toIntOrNull() ?: 0 },
            )
        }
    }
}

/** Licenças que pedem o texto junto da obra. */
private enum class Notice(val title: String, val asset: String) {
    SmartIr("Licença do SmartIR", "licencas/smartir-mit.txt"),
    Geist("Licença da Geist", "licencas/geist-ofl.txt"),
}

@Composable
private fun License(notice: Notice, assets: AssetManager, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val text = remember(notice, assets) { assets.text(notice.asset) }
    Page {
        TopBar(notice.title, onBack)
        Text(text, style = RemoteType.Secondary, color = RemotePalette.TextKey)
    }
}

private fun AssetManager.text(path: String): String = open(path).use { it.readBytes().decodeToString() }

@Composable
private fun Page(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content,
    )
}

@Composable
private fun Block(title: String, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RemoteShapes.Card)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .background(RemotePalette.Card)
            .border(1.dp, RemotePalette.Border, RemoteShapes.Card)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        SectionLabel(title)
        content()
    }
}

@Composable
private fun Detail(text: String) {
    Text(text, style = RemoteType.Secondary, color = RemotePalette.TextSecondary)
}
