package br.renan.renanremote.ui.add

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import br.renan.renanremote.catalog.Candidates
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.ir.FakeEmitter
import br.renan.renanremote.ui.assetCatalog
import br.renan.renanremote.ui.printRoot
import br.renan.renanremote.ui.profiles
import br.renan.renanremote.ui.turnOffAnimations
import br.renan.renanremote.ui.withActivity
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Os passos do assistente, em `app/build/prints/adicionar-*.png`. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w393dp-h873dp-xxhdpi")
class AddDeviceScreenshotTest {
    private val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val rules = compose.withActivity()

    @Before
    fun still() = turnOffAnimations()

    private val tvs by lazy { profiles(DeviceType.TV) }

    private fun shot(
        name: String,
        hasEmitter: Boolean = true,
        rooms: List<String> = listOf("Sala"),
        waitFor: String? = null,
        prepare: AddDeviceState.() -> Unit = {},
    ) {
        val state = AddDeviceState(FakeEmitter(hasEmitter)).apply(prepare)
        compose.setContent {
            AddDeviceScreen(state, assetCatalog(), hasEmitter, rooms, onDone = {}, onCancel = {})
        }
        if (waitFor != null) compose.waitUntilAtLeastOneExists(hasText(waitFor), 10_000)
        compose.printRoot("adicionar-$name")
    }

    private fun AddDeviceState.brand(query: String = "") {
        pickType(DeviceType.TV)
        search(query)
    }

    /** Uma marca com os 14 códigos do protótipo: os 14 mais comuns de TV, vestidos de Samsung. */
    private fun AddDeviceState.fourteen() {
        brand()
        val some = Candidates.of(tvs).take(14).flatMap { it.profiles }.map { it.copy(brand = "Samsung") }
        pickBrand("Samsung", some)
    }

    private fun AddDeviceState.third() {
        fourteen()
        repeat(2) {
            press()
            no()
        }
    }

    private fun AddDeviceState.samsung() {
        brand()
        pickBrand("Samsung", tvs)
    }

    private fun AddDeviceState.pressYes() {
        press()
        yes()
    }

    @Test
    fun tipo() = shot("tipo")

    @Test
    fun marca() = shot("marca", waitFor = "MAIS COMUNS") { brand() }

    @Test
    fun marcaBusca() = shot("marca-busca", waitFor = "Samsung") { brand("sam") }

    @Test
    fun marcaVazia() = shot("marca-vazia", waitFor = "Nenhuma marca com esse nome") { brand("zzz") }

    @Test
    fun marcaAr() = shot("marca-ar", waitFor = "MAIS COMUNS") { pickType(DeviceType.AC) }

    @Test
    fun marcaKomeco() = shot("marca-komeco", waitFor = "Komeco") {
        pickType(DeviceType.AC)
        search("kom")
    }

    @Test
    fun testeKomeco() = shot("teste-komeco") {
        pickType(DeviceType.AC)
        pickBrand("Komeco", profiles(DeviceType.AC))
    }

    @Test
    fun teste() = shot("teste") { third() }

    @Test
    fun testePergunta() = shot("teste-pergunta") {
        third()
        press()
    }

    @Test
    fun testeBuscaAutomatica() = shot("teste-busca-automatica") {
        brand()
        searchAll(tvs)
        repeat(30) {
            press()
            no()
        }
        press()
    }

    @Test
    fun desempate() = shot("desempate") {
        samsung()
        pressYes()
        press()
    }

    @Test
    fun nenhum() = shot("nenhum", waitFor = "Procurar em todas as marcas") {
        samsung()
        repeat(6) {
            press()
            no()
        }
    }

    @Test
    fun nome() = shot("nome", rooms = listOf("Sala", "Varanda")) {
        samsung()
        while (step is Step.Test) pressYes()
        room("Sala")
    }

    @Test
    fun consul() = shot("consul") {
        pickType(DeviceType.AC)
        pickBrand(CONSUL, emptyList())
        press()
    }

    @Test
    fun semEmissor() = shot("sem-emissor", hasEmitter = false) {
        samsung()
        press()
    }

    @Test
    @Config(qualifiers = "w320dp-h693dp-xxhdpi")
    fun teste320() = shot("teste-320") {
        third()
        press()
    }

    @Test
    fun testeFonteGrande() {
        RuntimeEnvironment.setFontScale(1.3f)
        shot("teste-fonte-grande") {
            third()
            press()
        }
    }

    @Test
    fun marcaNomeComprido() = shot("teste-marca-comprida") {
        pickType(DeviceType.FAN)
        pickBrand("Better Homes and Gardens", profiles(DeviceType.FAN))
        press()
    }
}
