package br.renan.renanremote.ui

import android.app.Application
import android.content.ComponentName
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import br.renan.renanremote.catalog.CatalogAssets
import br.renan.renanremote.catalog.CatalogReader
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.catalog.Profile
import br.renan.renanremote.catalog.ProfileKey
import br.renan.renanremote.devices.Device
import br.renan.renanremote.devices.Driver
import br.renan.renanremote.ir.AcModel
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ir.IrCode
import br.renan.renanremote.ir.IrProtocol
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.io.InputStream

private val app get() = ApplicationProvider.getApplicationContext<Application>()

/** Sem o ui-test-manifest, a atividade vazia do teste precisa ser registrada antes da regra do Compose. */
fun ComposeContentTestRule.withActivity(): RuleChain = RuleChain.outerRule(
    object : ExternalResource() {
        override fun before() {
            shadowOf(app.packageManager).addActivityIfNotPresent(ComponentName(app, ComponentActivity::class.java))
        }
    },
).around(this)

/** Sem animações: anéis e ondas ficam na pose parada, e o print não depende do instante. */
fun turnOffAnimations() {
    Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
}

fun openAsset(path: String): InputStream = app.assets.open(path)

fun assetCatalog() = CatalogAssets(::openAsset)

private val catalog = mutableMapOf<DeviceType, List<Profile>>()

/** O catálogo de verdade, o mesmo arquivo que vai no APK; lido do disco para valer sem Android. */
fun profiles(type: DeviceType): List<Profile> = catalog.getOrPut(type) {
    File("src/main/assets/catalogo", type.fileName).reader().use { CatalogReader.read(type, it) }
}

fun printPath(name: String) = "build/prints/$name.png"

fun ComposeContentTestRule.printRoot(name: String) = onRoot().captureRoboImage(printPath(name))

/** A tela inteira, com folha ou diálogo por cima. */
@OptIn(ExperimentalRoborazziApi::class)
fun printScreen(name: String) = captureScreenRoboImage(printPath(name))

/** Um código diferente por tecla, para o teste saber qual saiu. */
fun code(key: Key?): IrCode = IrCode.Parsed(IrProtocol.NEC, 1, (key?.ordinal ?: 999).toLong())

fun keys(vararg ids: Key): List<ProfileKey> = ids.map { ProfileKey(it, it.name, code(it)) }

fun device(type: DeviceType, keys: List<ProfileKey>, name: String = "Aparelho") =
    Device(name, name, "Sala", type, "Marca", "modelo", Driver.Keys(keys))

fun consul(state: AcState) =
    Device("ar", "Ar Consul", "Quarto", DeviceType.AC, "Consul", "Consul", Driver.Consul(state))

/** Um controle de verdade do catálogo. */
fun real(type: DeviceType, brand: String, model: String, name: String, room: String = "Sala"): Device {
    val profile = profiles(type).first { it.brand == brand && it.model == model }
    return Device(name, name, room, type, brand, model, Driver.Keys(profile.keys))
}

val powerCode = IrCode.Parsed(IrProtocol.SAMSUNG32, 7, 2)

private val power = Driver.Keys(listOf(ProfileKey(Key.POWER, "Power", powerCode)))

/** Os aparelhos do protótipo. */
val sampleTv = Device("tv", "TV Samsung", "Sala", DeviceType.TV, "Samsung", "BN59-01199F", power)
val sampleAc = Device(
    "ar", "Ar Consul", "Quarto", DeviceType.AC, "Consul", "A",
    Driver.Consul(AcState(AcModel.A, power = true, temp = 23)),
)
val sampleSound = Device("som", "Soundbar", "Sala", DeviceType.AUDIO, "JBL", "Bar 2.1", power)
val sampleBedroomTv = Device("lg", "TV do quarto", "Quarto", DeviceType.TV, "LG", "AKB", power)
val samples = listOf(sampleTv, sampleAc, sampleSound, sampleBedroomTv)
