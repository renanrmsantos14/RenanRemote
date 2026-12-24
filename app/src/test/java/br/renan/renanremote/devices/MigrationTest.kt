package br.renan.renanremote.devices

import android.content.Context
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import br.renan.renanremote.catalog.CatalogAssets
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.ir.AcFan
import br.renan.renanremote.ir.AcMode
import br.renan.renanremote.ir.AcModel
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ir.IrCode
import br.renan.renanremote.ir.IrProtocol
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MigrationTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val catalog = CatalogAssets(context.assets::open)
    private val prefs: SharedPreferences get() = context.getSharedPreferences("remote", Context.MODE_PRIVATE)
    private val store by lazy { DeviceStore(File(folder.root, "devices.json")) }

    private fun migrate(updated: Boolean = true) = runBlocking { migrateLegacy(prefs, updated, store, catalog) }

    private fun assertSamsung(device: Device) {
        assertEquals("TV Samsung", device.name)
        assertEquals("Samsung", device.brand)
        assertEquals("", device.room)
        assertEquals(IrCode.Parsed(IrProtocol.SAMSUNG32, 7, 2), (device.driver as Driver.Keys).code(Key.POWER))
    }

    @Test
    fun arAbertoVemPrimeiroComOEstado() {
        prefs.edit()
            .putString("device", "AC")
            .putString("ac_model", "B")
            .putBoolean("ac_power", true)
            .putInt("ac_temp", 25)
            .putString("ac_mode", "HEAT")
            .putString("ac_fan", "HIGH")
            .commit()
        migrate()

        val (ac, tv) = store.devices.value
        assertEquals("Ar Consul", ac.name)
        assertEquals(
            Driver.Consul(AcState(AcModel.B, power = true, temp = 25, mode = AcMode.HEAT, fan = AcFan.HIGH)),
            ac.driver,
        )
        assertSamsung(tv)
        assertEquals("as preferências antigas ficam", "AC", prefs.getString("device", null))
    }

    @Test
    fun quemSoUsouATvNaoTemPreferenciaMasMigra() {
        migrate(updated = true)
        val (tv, ac) = store.devices.value
        assertSamsung(tv)
        assertEquals(Driver.Consul(AcState().normalized()), ac.driver)
    }

    @Test
    fun instalacaoNovaNaoCriaNadaNemDepoisDeAtualizar() {
        migrate(updated = false)
        assertTrue(store.devices.value.isEmpty())
        migrate(updated = true)
        assertTrue(store.devices.value.isEmpty())
    }

    @Test
    fun jaMigradoNaoMexe() {
        prefs.edit().putString("device", "TV").commit()
        migrate()
        store.remove(store.devices.value.first().id)
        val left = store.devices.value
        migrate()
        assertEquals(left, store.devices.value)
    }
}
