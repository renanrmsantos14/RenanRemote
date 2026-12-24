package br.renan.renanremote.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.devices.Device
import br.renan.renanremote.devices.Driver
import br.renan.renanremote.ir.FakeEmitter
import br.renan.renanremote.ui.about.AboutScreen
import br.renan.renanremote.ui.edit.EditScreen
import br.renan.renanremote.ui.home.HomeScreen
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RenanRemoteTheme
import br.renan.renanremote.update.UpdateUi
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Prints do Início, de Editar e de Sobre em `app/build/prints`. Só dados fictícios. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w393dp-h873dp-xxhdpi")
class GestaoScreenshotTest {
    private val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(registerActivity).around(compose)

    private fun screen(content: @Composable () -> Unit) {
        compose.setContent {
            RenanRemoteTheme { Box(Modifier.fillMaxSize().background(RemotePalette.Background)) { content() } }
        }
    }

    private fun print(name: String) = compose.onRoot().captureRoboImage("build/prints/$name.png")

    private fun home(
        name: String,
        devices: List<Device> = samples,
        update: UpdateUi? = null,
        hasEmitter: Boolean = true,
        room: String? = null,
    ) {
        screen {
            HomeScreen(
                devices, room, {}, rememberLazyListState(), FakeEmitter(hasEmitter), update,
                {}, {}, {}, {}, {}, { _, _ -> },
            )
        }
        print(name)
    }

    @Test
    fun inicio() = home("inicio")

    @Test
    fun inicioVazio() = home("inicio-vazio", emptyList())

    @Test
    fun inicioAtualizacao() = home("inicio-atualizacao", update = UpdateUi.Available("0.0.42"))

    @Test
    fun inicioBaixando() = home("inicio-baixando", update = UpdateUi.Downloading("0.0.42", 0.42f))

    @Test
    fun inicioFalhou() = home("inicio-falhou", update = UpdateUi.Failed("0.0.42"))

    @Test
    fun inicioSemEmissor() = home("inicio-sem-emissor", hasEmitter = false)

    @Test
    @Config(qualifiers = "w320dp-h693dp-xxhdpi")
    fun inicio320() = home("inicio-320")

    @Test
    fun inicioFonteGrande() {
        RuntimeEnvironment.setFontScale(1.3f)
        home("inicio-fonte-grande")
    }

    @Test
    fun inicioUmAparelho() = home("inicio-um", listOf(sampleAc))

    @Test
    @Config(qualifiers = "w393dp-h1600dp-xxhdpi")
    fun inicioNomesCompridos() {
        val long = "Televisão enorme da sala de estar dos fundos da casa"
        val room = "Sala de jantar e de visitas do andar de cima"
        val many = (samples + samples + sampleTv).mapIndexed { i, it -> it.copy(id = "$i") }
        home(
            "inicio-compridos",
            many.mapIndexed { i, it -> if (i < 3) it.copy(name = long, room = room) else it } +
                Device("x", "Luz", "", DeviceType.LIGHT, "", "", Driver.Keys(emptyList())),
        )
    }

    private fun edit() = screen {
        EditScreen(sampleTv, rooms(samples), 0, samples.size, { _, _ -> }, {}, {}, {})
    }

    @Test
    fun editar() {
        edit()
        print("editar")
    }

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun editarExcluir() {
        edit()
        compose.onNodeWithText("Excluir aparelho").performScrollTo().performClick()
        compose.onNode(isDialog()).assertExists()
        captureScreenRoboImage("build/prints/editar-excluir.png")
    }

    @Test
    fun sobre() {
        screen { AboutScreen(null, {}, {}) }
        print("sobre")
    }
}
