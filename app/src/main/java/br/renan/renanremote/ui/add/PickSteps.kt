package br.renan.renanremote.ui.add

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.CatalogReader
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.ui.Field
import br.renan.renanremote.ui.SectionLabel
import br.renan.renanremote.ui.fold
import br.renan.renanremote.ui.kit.DeviceArt
import br.renan.renanremote.ui.kit.KeyTone
import br.renan.renanremote.ui.kit.LabelKey
import br.renan.renanremote.ui.kit.RemoteKey
import br.renan.renanremote.ui.kit.label
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteType

private const val COMMON_BRANDS = 6

@Composable
internal fun TypeStep(onPick: (DeviceType) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Title("O que vai controlar?")
        for (pair in DeviceType.entries.chunked(2)) {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (type in pair) TypeCard(type, { onPick(type) }, Modifier.weight(1f).fillMaxHeight())
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TypeCard(type: DeviceType, onClick: () -> Unit, modifier: Modifier) {
    RemoteKey(null, onClick, modifier, shape = RemoteShapes.Card, background = RemotePalette.Card) {
        Column(Modifier.fillMaxSize().border(1.dp, RemotePalette.Border, RemoteShapes.Card).padding(6.dp)) {
            DeviceArt(type, Modifier.fillMaxWidth().height(94.dp).clip(RoundedCornerShape(23.dp)), animate = false)
            Text(
                type.label,
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                style = RemoteType.CardTitle,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun BrandStep(
    step: Step.PickBrand,
    loaded: Loaded?,
    onSearch: (String) -> Unit,
    onBrand: (String) -> Unit,
    onSearchAll: () -> Unit,
    onRetry: () -> Unit,
) {
    val profiles = loaded?.profiles
    val (common, all) = remember(profiles, step.type) {
        val found = CatalogReader.brands(profiles.orEmpty()).filter { knownBrand(it.name).isNotEmpty() }
        val consul = step.type == DeviceType.AC
        val names = found.map { it.name }.filterNot { consul && it == CONSUL }
        // Consul vem primeiro: é a marca embutida, com o controle completo do ar.
        val common = listOfNotNull(CONSUL.takeIf { consul }) +
            found.filterNot { consul && it.name == CONSUL }.sortedByDescending { it.profileCount }.map { it.name }
        val all = if (consul) (names + CONSUL).sortedWith(String.CASE_INSENSITIVE_ORDER) else names
        common.take(COMMON_BRANDS) to all
    }
    val query = fold(step.query)
    val matches = if (query.isEmpty()) all else all.filter { query in fold(it) }
    val list = rememberLazyListState()
    LaunchedEffect(query) { list.scrollToItem(0) }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StepField(step.query, onSearch, "Buscar marca", clearable = true)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                loaded?.failed == true -> Problem("Não deu para ler as marcas", onRetry)
                profiles == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                all.isEmpty() -> Problem("Nenhuma marca no catálogo", onRetry)
                matches.isEmpty() -> Message("Nenhuma marca com esse nome")
                else -> LazyColumn(
                    Modifier.fillMaxSize(),
                    state = list,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 8.dp),
                ) {
                    if (query.isEmpty() && all.size > common.size) {
                        item { SectionLabel("MAIS COMUNS", stepSection) }
                        items(common) { BrandRow(it, onBrand) }
                        item { SectionLabel("TODAS", stepSection) }
                    }
                    items(matches) { BrandRow(it, onBrand) }
                }
            }
        }
        if (profiles != null) {
            LabelKey("Minha marca não está aqui", onSearchAll, Modifier.fillMaxWidth(), tone = KeyTone.Raised)
        }
    }
}

@Composable
private fun BrandRow(brand: String, onClick: (String) -> Unit) {
    RemoteKey(null, { onClick(brand) }, Modifier.fillMaxWidth()) {
        Text(
            brand,
            Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 18.dp, vertical = 16.dp),
            style = RemoteType.Key,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Rótulo de grupo nos passos do assistente. */
internal val stepSection = Modifier.padding(top = 4.dp).semantics { heading() }

/** O campo do assistente: a busca de marca, o nome e o cômodo. */
@Composable
internal fun StepField(
    value: String,
    onValue: (String) -> Unit,
    name: String,
    placeholder: String = name,
    clearable: Boolean = false,
) {
    Field(
        value,
        onValue,
        name,
        textStyle = RemoteType.Body.copy(fontSize = RemoteType.Title.fontSize),
        inset = 18.dp,
        capitalization = KeyboardCapitalization.Words,
        centered = true,
        placeholder = placeholder,
        clearable = clearable,
    )
}

@Composable
internal fun Title(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.semantics { heading() }, style = RemoteType.Question)
}

@Composable
private fun Message(text: String) {
    Text(
        text,
        Modifier.fillMaxWidth().padding(vertical = 32.dp),
        color = RemotePalette.TextSecondary,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun Problem(text: String, onRetry: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Message(text)
        LabelKey("Tentar de novo", onRetry, Modifier.fillMaxWidth())
    }
}
