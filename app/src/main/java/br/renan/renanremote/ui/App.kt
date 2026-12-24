package br.renan.renanremote.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.CatalogAssets
import br.renan.renanremote.devices.Device
import br.renan.renanremote.devices.DeviceStore
import br.renan.renanremote.devices.Driver
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ir.IrEmitter
import br.renan.renanremote.ui.about.AboutScreen
import br.renan.renanremote.ui.add.AddDevice
import br.renan.renanremote.ui.edit.EditScreen
import br.renan.renanremote.ui.home.HomeScreen
import br.renan.renanremote.ui.kit.CircleKey
import br.renan.renanremote.ui.kit.RemoteIcons
import br.renan.renanremote.ui.remote.DeviceRemote
import br.renan.renanremote.ui.theme.RemoteMotion
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteType
import br.renan.renanremote.ui.theme.RenanRemoteTheme
import br.renan.renanremote.ui.theme.rememberAnimationsEnabled
import br.renan.renanremote.update.UpdateUi

private enum class Route { Home, Remote, Add, Edit, About }

/** Uma tela da pilha; [id] é o aparelho, nas telas que falam de um. */
private data class Screen(val route: Route, val id: String? = null)

private val Home = Screen(Route.Home)

private val StackSaver = listSaver<List<Screen>, String>(
    save = { stack -> stack.map { "${it.route.name}:${it.id.orEmpty()}" } },
    restore = { saved ->
        saved.map { Screen(Route.valueOf(it.substringBefore(':')), it.substringAfter(':').ifEmpty { null }) }
    },
)

/** O app inteiro: as telas e a navegação entre elas. */
@Composable
fun RenanRemoteApp(
    store: DeviceStore,
    catalog: CatalogAssets,
    emitter: IrEmitter,
    update: UpdateUi?,
    onInstallUpdate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val devices by store.devices.collectAsState()
    var stack by rememberSaveable(stateSaver = StackSaver) { mutableStateOf(listOf(Home)) }
    // O filtro e a rolagem do Início ficam aqui para valerem na volta.
    var room by rememberSaveable { mutableStateOf<String?>(null) }
    val homeScroll = rememberLazyListState()
    val animations = rememberAnimationsEnabled()

    val push = { screen: Screen -> if (stack.last() != screen) stack = stack + screen }
    val pop = { if (stack.size > 1) stack = stack.dropLast(1) }
    val replaceTop = { screen: Screen -> stack = stack.dropLast(1) + screen }
    val saveState = { device: Device, state: AcState -> store.update(device.copy(driver = Driver.Consul(state))) }

    // Aparelho excluído leva junto as telas dele. Lê o store direto: o estado da composição pode estar atrás.
    LaunchedEffect(devices) {
        val ids = store.devices.value.map { it.id }.toSet()
        stack = stack.filter { it.id == null || it.id in ids }
    }
    BackHandler(enabled = stack.size > 1) { pop() }

    RenanRemoteTheme {
        Box(modifier.fillMaxSize().background(RemotePalette.Background).systemBarsPadding()) {
            AnimatedContent(
                targetState = stack.last() to stack.size,
                contentKey = { it.first },
                transitionSpec = {
                    if (!animations) return@AnimatedContent EnterTransition.None togetherWith ExitTransition.None
                    val side = if (targetState.second >= initialState.second) 1 else -1
                    val enter = tween<Float>(200, easing = RemoteMotion.EaseOut)
                    (fadeIn(enter) + slideInHorizontally(tween(200, easing = RemoteMotion.EaseOut)) { side * it / 12 })
                        .togetherWith(fadeOut(tween(90)))
                },
                label = "tela",
            ) { (screen, _) ->
                val device = devices.firstOrNull { it.id == screen.id }
                when (screen.route) {
                    Route.Home -> HomeScreen(
                        devices = devices,
                        room = room,
                        onRoom = { room = it },
                        scroll = homeScroll,
                        emitter = emitter,
                        update = update,
                        onInstallUpdate = onInstallUpdate,
                        onOpen = { push(Screen(Route.Remote, it.id)) },
                        onEdit = { push(Screen(Route.Edit, it.id)) },
                        onAdd = { push(Screen(Route.Add)) },
                        onAbout = { push(Screen(Route.About)) },
                        onConsulState = saveState,
                    )
                    Route.Remote -> if (device != null) {
                        DeviceRemote(
                            device = device,
                            devices = devices,
                            emitter = emitter,
                            onConsulState = { saveState(device, it) },
                            onSwitch = { replaceTop(Screen(Route.Remote, it.id)) },
                            onHome = { stack = listOf(Home) },
                            onEdit = { push(Screen(Route.Edit, device.id)) },
                        )
                    }
                    Route.Add -> AddDevice(
                        catalog = catalog,
                        emitter = emitter,
                        rooms = rooms(devices),
                        onDone = {
                            store.add(it)
                            replaceTop(Screen(Route.Remote, it.id))
                        },
                        onCancel = pop,
                    )
                    Route.Edit -> if (device != null) {
                        EditScreen(
                            device = device,
                            rooms = rooms(devices),
                            position = devices.indexOf(device),
                            count = devices.size,
                            onSave = { name, newRoom -> store.update(device.copy(name = name, room = newRoom)) },
                            onMove = { store.move(device.id, it) },
                            onDelete = { store.remove(device.id) },
                            onBack = pop,
                        )
                    }
                    Route.About -> AboutScreen(update, onInstallUpdate, onBack = pop)
                }
            }
        }
    }
}

/** Cômodos já usados, na ordem dos aparelhos, sem repetir por causa de maiúsculas. */
internal fun rooms(devices: List<Device>): List<String> =
    devices.map { it.room }.filter { it.isNotBlank() }.distinctBy { it.lowercase() }

/** Topo das telas internas: voltar e o nome da tela. */
@Composable
internal fun TopBar(title: String, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CircleKey(RemoteIcons.Left, "Voltar", onBack, diameter = 48.dp)
        Text(
            title,
            modifier = Modifier.semantics { heading() },
            style = RemoteType.FeaturedTitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
