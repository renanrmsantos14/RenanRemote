package br.renan.renanremote.ui.add

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import br.renan.renanremote.catalog.CatalogAssets
import br.renan.renanremote.devices.Device
import br.renan.renanremote.ir.FakeEmitter
import br.renan.renanremote.ui.assetCatalog
import br.renan.renanremote.ui.openAsset
import br.renan.renanremote.ui.turnOffAnimations
import br.renan.renanremote.ui.withActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w393dp-h873dp-xxhdpi")
class AddDeviceScreenTest {
    private val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val rules = compose.withActivity()

    @Before
    fun still() = turnOffAnimations()

    private val emitter = FakeEmitter()
    private var done: Device? = null
    private var cancelled = false

    private fun open(catalog: CatalogAssets = assetCatalog()) = compose.setContent {
        AddDevice(catalog, emitter, listOf("Sala"), onDone = { done = it }, onCancel = { cancelled = true })
    }

    private fun click(text: String) = compose.onNodeWithText(text).performClick()

    private fun waitFor(text: String) = compose.waitUntilAtLeastOneExists(hasText(text), 10_000)

    private fun testKey() = compose.onNode(hasContentDescription("Enviar", substring = true))

    private fun exists(text: String) = compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun caminhoFelizInteiro() {
        open()
        click("TV")
        waitFor("Minha marca não está aqui")
        compose.onNodeWithContentDescription("Buscar marca").performTextReplacement("sams")
        click("Samsung")
        assertEquals(false, exists("Sim, funcionou"))
        testKey().performClick()
        compose.onNodeWithText("A TV ligou ou desligou?").assertExists()
        click("Sim, funcionou")
        var questions = 0
        while (!exists("Salvar")) {
            testKey().performClick()
            click("Sim, funcionou")
            check(++questions <= 3)
        }
        compose.onNodeWithContentDescription("Nome").performTextReplacement("TV da sala")
        click("Sala")
        click("Salvar")
        compose.runOnIdle {
            assertEquals(listOf("TV da sala", "Sala", "Samsung"), listOf(done!!.name, done!!.room, done!!.brand))
        }
    }

    @Test
    fun toqueDuploNoSimNaoSalvaSemPassarPeloNome() {
        open()
        click("Ar-condicionado")
        waitFor("Minha marca não está aqui")
        compose.onNodeWithContentDescription("Buscar marca").performTextReplacement("consul")
        click("Consul")
        testKey().performClick()
        compose.onNodeWithText("O ar ligou?").assertExists()
        compose.mainClock.autoAdvance = false
        click("Sim, funcionou")
        compose.mainClock.advanceTimeBy(SAVE_GUARD_MS / 2)
        // O "Salvar" aparece no lugar do "Sim": o segundo toque cai nele.
        click("Salvar")
        compose.mainClock.advanceTimeBy(100)
        assertEquals(null, done)

        compose.mainClock.advanceTimeBy(SAVE_GUARD_MS)
        click("Salvar")
        compose.mainClock.advanceTimeBy(100)
        assertEquals("Ar Consul", done?.name)
    }

    @Test
    fun voltarNoPrimeiroPassoSaiSemSalvar() {
        open()
        compose.onNodeWithContentDescription("Voltar").performClick()
        compose.runOnIdle {
            assertEquals(true, cancelled)
            assertNull(done)
        }
    }

    @Test
    fun voltarDoSistemaRecuaUmPasso() {
        open()
        click("TV")
        waitFor("Minha marca não está aqui")
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText("O que vai controlar?").assertExists()
        compose.runOnIdle { assertEquals(false, cancelled) }
    }

    @Test
    fun falhaAoLerMostraTentarDeNovoEVoltaALer() {
        var fail = true
        open(CatalogAssets { path -> if (fail) throw IOException() else openAsset(path) })
        click("TV")
        waitFor("Não deu para ler as marcas")
        fail = false
        click("Tentar de novo")
        waitFor("Minha marca não está aqui")
    }

    @Test
    fun catalogoVazioAvisaSemTravar() {
        open(CatalogAssets { "".byteInputStream() })
        click("Ventilador")
        waitFor("Nenhuma marca no catálogo")
        click("Tentar de novo")
        waitFor("Nenhuma marca no catálogo")
    }
}
