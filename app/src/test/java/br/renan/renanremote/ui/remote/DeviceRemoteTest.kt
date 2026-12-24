package br.renan.renanremote.ui.remote

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.catalog.ProfileKey
import br.renan.renanremote.devices.Device
import br.renan.renanremote.devices.Driver
import br.renan.renanremote.ir.AcAction
import br.renan.renanremote.ir.AcMode
import br.renan.renanremote.ir.AcModel
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ir.FakeEmitter
import br.renan.renanremote.ui.code
import br.renan.renanremote.ui.consul
import br.renan.renanremote.ui.device
import br.renan.renanremote.ui.keys
import br.renan.renanremote.ui.theme.RenanRemoteTheme
import br.renan.renanremote.ui.withActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
// Sem o desenho nativo o toque não chega à janela da folha.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w393dp-h873dp-xxhdpi")
class DeviceRemoteTest {
    private val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val rules = compose.withActivity()

    private val emitter = FakeEmitter()
    private val states = mutableListOf<AcState>()
    private val switched = mutableListOf<Device>()
    private var homes = 0
    private var edits = 0

    private val tv = device(DeviceType.TV, keys(Key.POWER, Key.VOL_UP, Key.VOL_DOWN, Key.UP, Key.OK), "TV")

    private fun show(first: Device, devices: List<Device> = listOf(first), emitter: FakeEmitter = this.emitter) {
        var current by mutableStateOf(first)
        compose.setContent {
            RenanRemoteTheme {
                DeviceRemote(
                    device = current,
                    devices = devices,
                    emitter = emitter,
                    onConsulState = {
                        states += it
                        current = current.copy(driver = Driver.Consul(it))
                    },
                    onSwitch = {
                        switched += it
                        current = it
                    },
                    onHome = { homes++ },
                    onEdit = { edits++ },
                )
            }
        }
    }

    private fun key(description: String) = compose.onNodeWithContentDescription(description)

    private fun hold(description: String) {
        compose.mainClock.autoAdvance = false
        key(description).performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(1000)
        key(description).performTouchInput { up() }
        compose.mainClock.autoAdvance = true
    }

    @Test
    fun tocarVolumeMandaOCodigoDoAparelhoEMostraOComando() {
        show(tv)
        key("Volume mais").performClick()
        compose.onNodeWithText("Volume +").assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(listOf(code(Key.VOL_UP)), emitter.pressed)
            assertTrue(emitter.held.isEmpty())
        }
    }

    @Test
    fun teclaQueOControleNaoTemNaoMandaNada() {
        show(tv)
        key("Canal mais").assertIsNotEnabled().performClick()
        key("Mudo").assertIsNotEnabled().performClick()
        key("Teclado numérico").assertIsNotEnabled()
        compose.runOnIdle { assertTrue(emitter.pressed.isEmpty()) }
    }

    @Test
    fun segurarVolumeMandaUmToqueEDepoisSoRepeticoes() {
        show(tv)
        hold("Volume mais")
        compose.runOnIdle {
            assertEquals(listOf(code(Key.VOL_UP)), emitter.pressed)
            assertEquals(List(6) { code(Key.VOL_UP) }, emitter.held)
        }
    }

    @Test
    fun segurarASetaRepeteComoRepeticao() {
        show(tv)
        hold("Cima")
        compose.runOnIdle {
            assertEquals(listOf(code(Key.UP)), emitter.pressed)
            assertEquals(6, emitter.held.size)
        }
    }

    @Test
    fun segurarOutraTeclaEnviaUmaVezSo() {
        show(tv)
        hold("Ligar ou desligar")
        compose.runOnIdle {
            assertEquals(listOf(code(Key.POWER)), emitter.pressed)
            assertTrue(emitter.held.isEmpty())
        }
    }

    @Test
    fun maisTeclasListaATeclaSemIdPeloNomeOriginalEEnvia() {
        val extra = ProfileKey(null, "Ambient_mode", code(null))
        show(device(DeviceType.TV, keys(Key.POWER, Key.SLEEP) + extra))
        key("Mais teclas").performClick()
        compose.onNodeWithText("Sono").assertIsDisplayed()
        compose.onNodeWithText("Ambient_mode").performClick()
        compose.runOnIdle { assertEquals(listOf(extra.code), emitter.pressed) }
        key("Fechar").performClick()
        compose.onNodeWithText("Mais teclas").assertDoesNotExist()
    }

    @Test
    fun tecladoNumericoEnviaODigito() {
        show(device(DeviceType.TV, keys(Key.DIGIT_0, Key.DIGIT_7)))
        key("Teclado numérico").performClick()
        compose.onNodeWithText("7").performClick()
        compose.runOnIdle { assertEquals(listOf(code(Key.DIGIT_7)), emitter.pressed) }
    }

    @Test
    fun aparelhoComDuasTeclasMostraORestoApagado() {
        show(device(DeviceType.TV, keys(Key.POWER, Key.MUTE)))
        for (name in listOf("Entrada", "Cima", "OK", "Voltar", "Volume menos", "Avançar", "Mais teclas")) {
            key(name).assertIsNotEnabled()
        }
        key("Mudo").performClick()
        compose.runOnIdle { assertEquals(listOf(code(Key.MUTE)), emitter.pressed) }
    }

    @Test
    fun projetorComLigarEDesligarSeparados() {
        show(device(DeviceType.PROJECTOR, keys(Key.POWER_ON, Key.POWER_OFF)))
        compose.onNodeWithText("Ligar").performClick()
        compose.onNodeWithText("Desligar", useUnmergedTree = false).assertIsDisplayed()
        compose.runOnIdle { assertEquals(listOf(code(Key.POWER_ON)), emitter.pressed) }
    }

    @Test
    fun arConsulSobeUmGrauEGravaOEstado() {
        show(consul(AcState(power = true, temp = 23)))
        key("Temperatura mais").performClick()
        val expected = AcState(power = true, temp = 24)
        compose.onNodeWithText("24").assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(listOf(expected to AcAction.TEMP), emitter.states)
            assertEquals(listOf(expected), states)
        }
    }

    @Test
    fun arConsulSemTemperaturaNoModoOMaisNaoAge() {
        show(consul(AcState(power = true, mode = AcMode.DRY)))
        key("Temperatura mais").assertIsNotEnabled().performClick()
        key("Ventilação alta").assertIsNotEnabled().performClick()
        compose.runOnIdle {
            assertTrue(emitter.states.isEmpty())
            assertTrue(states.isEmpty())
        }
    }

    @Test
    fun arConsulDesligadoSoOLigaDesligaAge() {
        show(consul(AcState(power = false)))
        key("Temperatura menos").assertIsNotEnabled()
        compose.onNodeWithText("Calor").assertIsNotEnabled()
        key("Ligar ou desligar").performClick()
        compose.runOnIdle { assertEquals(listOf(AcState(power = true) to AcAction.POWER), emitter.states) }
        val heat = compose.onNode(hasText("Calor") and hasClickAction())
        heat.performClick()
        heat.assertIsSelected()
    }

    @Test
    fun arConsulModeloAAcertaOEstadoSemEnviar() {
        // O liga/desliga do A só inverte: se o app ficou ao contrário do ar, a pessoa acerta aqui.
        show(consul(AcState(model = AcModel.A, power = false)))
        compose.onNodeWithText("O ar está ligado?").performClick()
        compose.onNodeWithText("O ar está desligado?").assertIsDisplayed()
        key("Temperatura mais").assertIsEnabled()
        compose.runOnIdle {
            assertTrue(emitter.states.isEmpty())
            assertEquals(listOf(AcState(model = AcModel.A, power = true)), states)
        }
    }

    @Test
    fun arConsulModeloBNaoPerguntaOEstado() {
        show(consul(AcState(model = AcModel.B, power = false)))
        compose.onNodeWithText("O ar está ligado?").assertDoesNotExist()
    }

    @Test
    fun arBasicoNoSecoOMaisMandaFrioEMarcaFrio() {
        show(device(DeviceType.AC, keys(Key.OFF, Key.DRY, Key.COOL_23, Key.COOL_24)))
        compose.onNodeWithText("Seco").performClick()
        key("Temperatura mais").performClick()
        compose.onNode(hasText("Frio") and hasClickAction()).assertIsSelected()
        compose.runOnIdle { assertEquals(listOf(code(Key.DRY), code(Key.COOL_24)), emitter.pressed) }
    }

    @Test
    fun arBasicoMandaOEstadoGravadoDaTemperaturaEDoModo() {
        show(device(DeviceType.AC, keys(Key.OFF, Key.COOL_22, Key.COOL_23, Key.COOL_24, Key.HEAT_23)))
        key("Temperatura mais").performClick()
        compose.onNodeWithText("Calor").performClick()
        key("Temperatura mais").assertIsNotEnabled()
        key("Desligar").performClick()
        compose.runOnIdle {
            assertEquals(listOf(code(Key.COOL_24), code(Key.HEAT_23), code(Key.OFF)), emitter.pressed)
        }
    }

    @Test
    fun arBasicoSemTemperaturasNaoTemSeletor() {
        show(device(DeviceType.AC, keys(Key.POWER, Key.MODE)))
        compose.onNodeWithContentDescription("Temperatura mais").assertDoesNotExist()
        compose.onNodeWithText("Controle básico").assertIsDisplayed()
        compose.onNodeWithText("Modo").performClick()
        compose.runOnIdle { assertEquals(listOf(code(Key.MODE)), emitter.pressed) }
    }

    @Test
    fun luzSemCorNaoMostraCores() {
        show(device(DeviceType.LIGHT, keys(Key.ON, Key.OFF)))
        compose.onNodeWithText("CORES").assertDoesNotExist()
        compose.onNodeWithText("Acender").performClick()
        compose.runOnIdle { assertEquals(listOf(code(Key.ON)), emitter.pressed) }
    }

    @Test
    fun barraDeTrocaChamaOAparelhoCerto() {
        val all = (1..8).map { device(DeviceType.TV, keys(Key.VOL_UP), "TV $it") }
        show(all.first(), all)
        key("TV 1").assertIsSelected()
        key("TV 3").performClick()
        key("TV 3").assertIsSelected()
        key("Todos os aparelhos").performClick()
        compose.runOnIdle {
            assertEquals(listOf(all[2]), switched)
            assertEquals(1, homes)
        }
    }

    @Test
    fun comOitoAparelhosOAtualApareceNaBarra() {
        val all = (1..8).map { device(DeviceType.TV, keys(Key.VOL_UP), "TV $it") }
        show(all.last(), all)
        key("TV 8").assertIsDisplayed().assertIsSelected()
    }

    @Test
    fun comUmAparelhoABarraSoTemOInicio() {
        show(tv)
        key("TV").assertDoesNotExist()
        key("Todos os aparelhos").assertIsDisplayed()
    }

    @Test
    fun topoVoltaAoInicioEAbreAEdicao() {
        show(tv)
        key("Voltar aos aparelhos").performClick()
        key("Editar TV").performClick()
        compose.runOnIdle {
            assertEquals(1, homes)
            assertEquals(1, edits)
        }
    }

    @Test
    fun semEmissorNadaERegistradoEOAvisoAparece() {
        val dead = FakeEmitter(available = false)
        show(consul(AcState(power = true, temp = 23)), emitter = dead)
        compose.onNodeWithText("Sem emissor IR").assertIsDisplayed()
        key("Temperatura mais").performClick()
        compose.onNodeWithText("24 °C").assertDoesNotExist()
        compose.onNodeWithText("23").assertIsDisplayed()
        compose.runOnIdle {
            assertTrue(dead.states.isEmpty())
            assertTrue(states.isEmpty())
        }
    }
}
