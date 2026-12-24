package br.renan.renanremote.ui.add

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.CatalogAssets
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Profile
import br.renan.renanremote.devices.Device
import br.renan.renanremote.ir.IrEmitter
import br.renan.renanremote.ui.kit.CircleKey
import br.renan.renanremote.ui.kit.RemoteIcons
import br.renan.renanremote.ui.kit.StepChip
import br.renan.renanremote.ui.kit.StepState
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RenanRemoteTheme
import kotlinx.coroutines.CancellationException

/**
 * Assistente de adicionar aparelho: tipo, marca, teste e nome. [rooms] são os cômodos já usados;
 * [onDone] recebe o aparelho pronto para salvar e [onCancel] sai sem salvar.
 */
@Composable
fun AddDevice(
    catalog: CatalogAssets,
    emitter: IrEmitter,
    rooms: List<String>,
    onDone: (Device) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = remember(emitter) { AddDeviceState(emitter) }
    AddDeviceScreen(state, catalog, emitter.available, rooms, onDone, onCancel, modifier)
}

/** Os perfis de um tipo: nulo enquanto lê; [failed] quando a leitura não deu certo. */
internal class Loaded(val type: DeviceType, val profiles: List<Profile>? = null, val failed: Boolean = false)

/** A tela sobre um [state] pronto, para os testes começarem em qualquer passo. */
@Composable
internal fun AddDeviceScreen(
    state: AddDeviceState,
    catalog: CatalogAssets,
    hasEmitter: Boolean,
    rooms: List<String>,
    onDone: (Device) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by remember(state) {
        mutableStateOf(state.step).also { shown -> state.onChange = { shown.value = it } }
    }
    val type = when (val current = step) {
        is Step.PickBrand -> current.type
        is Step.NoneFound -> current.type
        else -> null
    }
    var attempt by remember { mutableIntStateOf(0) }
    var loaded by remember { mutableStateOf<Loaded?>(null) }
    LaunchedEffect(type, attempt) {
        if (type == null) return@LaunchedEffect
        loaded = Loaded(type)
        loaded = try {
            Loaded(type, catalog.profiles(type))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Loaded(type, failed = true)
        }
    }
    val current = loaded?.takeIf { it.type == type }
    val goBack = { if (!state.back()) onCancel() }
    BackHandler(onBack = goBack)

    RenanRemoteTheme {
        Column(
            modifier
                .fillMaxSize()
                .background(RemotePalette.Background)
                .safeDrawingPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TopBar(step, goBack)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (val shown = step) {
                    Step.PickType -> TypeStep(state::pickType)
                    is Step.PickBrand -> BrandStep(
                        step = shown,
                        loaded = current,
                        onSearch = state::search,
                        onBrand = { brand -> state.pickBrand(brand, current?.profiles.orEmpty()) },
                        onSearchAll = { current?.profiles?.let(state::searchAll) },
                        onRetry = { attempt++ },
                    )
                    is Step.Test -> TestStep(shown, hasEmitter, state::press, state::no, state::yes, state::previous)
                    is Step.NoneFound -> NoneFoundStep(
                        step = shown,
                        onRetry = state::retry,
                        onSearchAll = current?.profiles?.let { profiles -> { state.searchAll(profiles) } },
                        onCancel = onCancel,
                    )
                    is Step.Name -> NameStep(
                        step = shown,
                        rooms = rooms,
                        onName = state::rename,
                        onRoom = state::room,
                        onSave = { state.save()?.let(onDone) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TopBar(step: Step, onBack: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Sem largura para três etapas, o tipo sai depois da marca escolhida: a ilustração já o mostra.
        val compact = maxWidth / LocalDensity.current.fontScale < 330.dp
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CircleKey(RemoteIcons.Left, "Voltar", onBack, diameter = 48.dp)
            Row(
                Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                when (step) {
                    Step.PickType -> StepChip("Tipo", StepState.Current)
                    is Step.PickBrand -> {
                        StepChip(step.type.shortLabel, StepState.Done)
                        StepChip("Marca", StepState.Current)
                    }
                    is Step.Test -> Done(step.type, step.brand, "Teste", compact)
                    is Step.NoneFound -> Done(step.type, step.brand, "Teste", compact)
                    is Step.Name -> Done(step.type, step.brand, "Nome", compact)
                }
            }
        }
    }
}

@Composable
private fun RowScope.Done(type: DeviceType, brand: String?, current: String, compact: Boolean) {
    if (!compact) StepChip(type.shortLabel, StepState.Done)
    // Só a marca encolhe: nome comprido ganha reticências sem empurrar a etapa atual para fora.
    StepChip(brand?.ifEmpty { null } ?: "Todas", StepState.Done, Modifier.weight(1f, fill = false))
    StepChip(current, StepState.Current)
}
