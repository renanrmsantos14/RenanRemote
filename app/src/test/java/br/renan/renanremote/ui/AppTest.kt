package br.renan.renanremote.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.devices.Device
import br.renan.renanremote.devices.DeviceStore
import br.renan.renanremote.devices.Driver
import br.renan.renanremote.ir.AcAction
import br.renan.renanremote.ir.FakeEmitter
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w393dp-h873dp-xxhdpi")
class AppTest {
    private val compose = createAndroidComposeRule<ComponentActivity>()
    private val folder = TemporaryFolder()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(folder).around(compose.withActivity())

    private val emitter = FakeEmitter()

    private fun start(vararg devices: Device): DeviceStore {
        val store = DeviceStore(File(folder.root, "devices.json"), Runnable::run)
        store.replaceAll(devices.toList())
        compose.setContent { RenanRemoteApp(store, assetCatalog(), emitter, null, {}) }
        return store
    }

    private fun longPress(name: String) = compose.onNodeWithText(name).performTouchInput { longClick() }

    private fun back() = compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }

    @Test
    fun toqueLongoEditaRenomeiaEOCartaoMostraONomeNovo() {
        val store = start(sampleTv, sampleAc)
        longPress("TV Samsung")
        compose.onNodeWithText("Editar").assertIsDisplayed()
        compose.onNodeWithContentDescription("Nome").performTextReplacement("TV nova")
        compose.onNodeWithText("Cozinha").performClick()
        compose.onNodeWithContentDescription("Voltar").performClick()

        compose.onNodeWithText("TV nova").assertIsDisplayed()
        assertEquals("TV nova" to "Cozinha", store.devices.value.first().let { it.name to it.room })
    }

    @Test
    fun voltarDoSistemaTambemGravaENomeApagadoNaoVale() {
        val store = start(sampleTv)
        longPress("TV Samsung")
        compose.onNodeWithContentDescription("Nome").performTextReplacement("  ")
        compose.onNodeWithContentDescription("Cômodo").performTextReplacement("Varanda")
        back()
        compose.onNodeWithContentDescription("Sobre").assertIsDisplayed()
        assertEquals("TV Samsung" to "Varanda", store.devices.value.single().let { it.name to it.room })
    }

    @Test
    fun toqueAbreOControleEToqueLongoNaoAbre() {
        start(sampleTv)
        compose.onNodeWithText("TV Samsung").performClick()
        compose.onNodeWithContentDescription("Editar TV Samsung").assertIsDisplayed().performClick()
        compose.onNodeWithContentDescription("Nome").assertIsDisplayed()
        back()
        back()
        compose.onNodeWithContentDescription("Sobre").assertIsDisplayed()
    }

    @Test
    fun excluirPedeConfirmacaoESaiDoInicio() {
        val store = start(sampleTv, sampleAc)
        compose.onNodeWithText("Ar Consul").performClick()
        compose.onNodeWithContentDescription("Editar Ar Consul").performClick()
        compose.onNodeWithText("Excluir aparelho").performScrollTo().performClick()
        compose.onNodeWithText("Cancelar").performClick()
        assertEquals(2, store.devices.value.size)

        compose.onNodeWithText("Excluir aparelho").performScrollTo().performClick()
        compose.onNodeWithText("Excluir Ar Consul?").assertIsDisplayed()
        compose.onNodeWithText("Excluir").performClick()

        // A tela do controle aberta por baixo também sai: cai no Início.
        compose.onNodeWithContentDescription("Sobre").assertIsDisplayed()
        compose.onNodeWithText("Ar Consul").assertDoesNotExist()
        assertEquals(listOf(sampleTv), store.devices.value)
    }

    @Test
    fun moverMudaAOrdem() {
        val store = start(sampleTv, sampleAc)
        longPress("Ar Consul")
        compose.onNodeWithText("Mover antes").performScrollTo().performClick()
        compose.onNodeWithText("POSIÇÃO 1 DE 2").assertExists()
        assertEquals(listOf("ar", "tv"), store.devices.value.map { it.id })
    }

    @Test
    fun ligaDesligaDoCartaoMandaOCodigo() {
        start(sampleTv)
        compose.onNodeWithContentDescription("Ligar ou desligar TV Samsung").performClick()
        compose.runOnIdle { assertEquals(listOf(powerCode), emitter.pressed) }
        // Só o envio: não abre o controle.
        compose.onNodeWithContentDescription("Sobre").assertIsDisplayed()
    }

    @Test
    fun ligaDesligaDoCartaoAlternaQuandoLigarEDesligarSaoSeparados() {
        start(device(DeviceType.LIGHT, keys(Key.ON, Key.OFF), "Luz"))
        val power = compose.onNodeWithContentDescription("Ligar ou desligar Luz")
        repeat(3) { power.performClick() }
        compose.runOnIdle { assertEquals(listOf(code(Key.ON), code(Key.OFF), code(Key.ON)), emitter.pressed) }
    }

    @Test
    fun ligaDesligaDoArInverteEGrava() {
        val store = start(sampleAc)
        compose.onNodeWithText("23°").assertIsDisplayed()
        compose.onNodeWithContentDescription("Ligar ou desligar Ar Consul").performClick()

        compose.onNodeWithText("Quarto · Desligado").assertIsDisplayed()
        val state = (store.devices.value.single().driver as Driver.Consul).state
        assertFalse(state.power)
        assertEquals(listOf(state to AcAction.POWER), emitter.states)
    }

    @Test
    fun filtroDeComodoEsconderOsOutros() {
        start(*samples.toTypedArray())
        compose.onNodeWithText("Quarto").performClick()
        compose.onNodeWithText("TV Samsung").assertDoesNotExist()
        compose.onNodeWithText("TV do quarto").assertIsDisplayed()
        compose.onNodeWithText("Todos").performClick()
        compose.onNodeWithText("TV Samsung").assertIsDisplayed()
    }

    @Test
    fun sobreAbreALicencaEVolta() {
        start()
        compose.onNodeWithContentDescription("Sobre").performClick()
        compose.onNodeWithText("1.422 controles · commit 677dcea").assertIsDisplayed()
        compose.onNodeWithText("Licença OFL").performClick()
        compose.onNodeWithText("SIL OPEN FONT LICENSE", substring = true).assertExists()
        back()
        compose.onNodeWithText("Licença MIT").performClick()
        compose.onNodeWithText("Copyright (c) 2019 Vassilis Panos", substring = true).assertExists()
        back()
        compose.onNodeWithText("Licença OFL").assertIsDisplayed()
        back()
        compose.onNodeWithText("Adicionar aparelho").assertIsDisplayed()
    }
}
