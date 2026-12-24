package br.renan.renanremote.ui.remote

import android.app.Application
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.devices.Device
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ir.FakeEmitter
import br.renan.renanremote.ui.theme.RenanRemoteTheme
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Os controles com aparelhos do catálogo, em `app/build/prints/controle-*.png`. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w393dp-h873dp-xxhdpi")
class RemoteScreenshotTest {
    private val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(registerActivity).around(compose)

    /** Ilustrações paradas: o print não depende do instante da animação. */
    @Before
    fun still() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
    }

    private val tv get() = real(DeviceType.TV, "Samsung", "Samsung UN60JU6500", "TV Samsung 75″")

    private val house
        get() = listOf(
            tv,
            real(DeviceType.AUDIO, "Vizio", "Vizio SB3651 E6", "Soundbar"),
            consul(AcState(power = true, temp = 23)),
            real(DeviceType.TV, "BGH", "BGH BLE2814D", "TV do quarto", "Quarto"),
        )

    @Composable
    private fun Screen(device: Device, devices: List<Device>, emitter: Boolean = true) {
        RenanRemoteTheme {
            DeviceRemote(device, devices, FakeEmitter(emitter), {}, {}, {}, {})
        }
    }

    private fun shot(name: String, device: Device, devices: List<Device> = house, emitter: Boolean = true) {
        // O aparelho aberto sempre está na lista, como no app.
        val all = if (devices.any { it.id == device.id }) devices else devices.take(3) + device
        compose.setContent { Screen(device, all, emitter) }
        capture(name)
    }

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(name: String) {
        compose.waitForIdle()
        captureScreenRoboImage("build/prints/controle-$name.png")
    }

    /** A tela inteira, com a folha que estiver aberta por cima. */
    private fun sheet(name: String, device: Device, opener: String) {
        compose.setContent { Screen(device, house) }
        compose.onNodeWithContentDescription(opener).performClick()
        capture(name)
    }

    @Test
    fun televisao() = shot("tv", tv)

    @Test
    fun poucasTeclas() = shot("tv-poucas-teclas", house[3])

    @Test
    fun maisTeclas() = sheet("tv-mais-teclas", tv, "Mais teclas")

    @Test
    fun numeros() = sheet("tv-numeros", tv, "Teclado numérico")

    @Test
    fun decodificador() =
        shot("decodificador", real(DeviceType.SET_TOP_BOX, "ARRIS", "ARRIS VIP 2952 V2", "Decodificador"))

    @Test
    fun som() = shot("som", house[1])

    @Test
    fun projetor() =
        shot("projetor", real(DeviceType.PROJECTOR, "ViewSonic", "ViewSonic Projector PA503W-2", "Projetor"))

    @Test
    fun ventilador() = shot("ventilador", real(DeviceType.FAN, "Rowenta", "Rowenta VU5650F0", "Ventilador", "Quarto"))

    @Test
    fun luz() = shot("luz", real(DeviceType.LIGHT, "Lethe", "Lethe RGB LED full", "Fita de LED", "Quarto"))

    @Test
    fun arConsul() = shot("ar-consul", house[2])

    @Test
    fun arConsulDesligado() = shot("ar-consul-desligado", consul(AcState(power = false, temp = 23)))

    @Test
    fun arBasico() = shot("ar-basico", real(DeviceType.AC, "Chigo", "Chigo KRF-51G 79F", "Ar do escritório", "Escritório"))

    @Test
    fun semEmissor() = shot("sem-emissor", tv, emitter = false)

    @Test
    fun nomeCompridoEOitoNaBarra() {
        val long = tv.copy(id = "longo", name = "Televisão grande da sala de estar dos fundos")
        val others = (1..7).map { house[1 + it % 3].copy(id = "a$it") }
        shot("tv-nome-comprido", long, others.take(3) + long + others.drop(3))
    }

    @Test
    @Config(qualifiers = "w320dp-h693dp-xxhdpi")
    fun estreita() = shot("tv-320", tv)

    @Test
    fun fonteGrande() {
        RuntimeEnvironment.setFontScale(1.3f)
        shot("tv-fonte-grande", tv)
    }
}
