package br.renan.renanremote.devices

import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.catalog.ProfileKey
import br.renan.renanremote.ir.AcFan
import br.renan.renanremote.ir.AcMode
import br.renan.renanremote.ir.AcModel
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ir.IrCode
import br.renan.renanremote.ir.IrProtocol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DeviceStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file: File get() = File(folder.root, "devices.json")

    private val tv = Device(
        "tv", "TV da sala", "Sala", DeviceType.TV, "Samsung", "BN59",
        Driver.Keys(
            listOf(
                ProfileKey(Key.POWER, "Power", IrCode.Parsed(IrProtocol.SAMSUNG32, 7, 2)),
                ProfileKey(null, "Ambiente", IrCode.Raw(38000, intArrayOf(9000, 4500, 560))),
            ),
        ),
    )
    private val ac = Device(
        "ar", "Ar", "", DeviceType.AC, "Consul", "B",
        Driver.Consul(AcState(AcModel.B, power = true, temp = 25, mode = AcMode.HEAT, fan = AcFan.HIGH)),
    )
    private val fan = Device("v", "Ventilador", "Quarto", DeviceType.FAN, "Arno", "", Driver.Keys(emptyList()))

    @Test
    fun gravaELeDeVolta() {
        DeviceStore(file, Runnable::run).apply {
            add(tv)
            add(ac)
        }
        assertEquals(listOf(tv, ac), DeviceStore(file, Runnable::run).devices.value)
        assertFalse(File(file.path + ".tmp").exists())
    }

    @Test
    fun movePersisteEPosicaoForaDaListaVaiParaAPonta() {
        val store = DeviceStore(file, Runnable::run)
        listOf(tv, ac, fan).forEach(store::add)
        store.move("v", 0)
        assertEquals(listOf(fan, tv, ac), DeviceStore(file, Runnable::run).devices.value)
        store.move("v", 99)
        assertEquals(listOf(tv, ac, fan), DeviceStore(file, Runnable::run).devices.value)
    }

    @Test
    fun atualizaERemovePeloId() {
        val store = DeviceStore(file, Runnable::run)
        store.add(tv)
        store.add(ac)
        store.update(tv.copy(name = "Outra"))
        store.remove("ar")
        // Atualizar um excluído não o traz de volta.
        store.update(ac)
        assertEquals(listOf(tv.copy(name = "Outra")), DeviceStore(file, Runnable::run).devices.value)
    }

    @Test
    fun arquivoCorrompidoViraListaVazia() {
        for (text in listOf("", "{", "[1,2]", """{"devices":3}""", "\u0000\u0001")) {
            file.writeText(text)
            assertEquals(emptyList<Device>(), DeviceStore(file, Runnable::run).devices.value)
        }
    }

    @Test
    fun ignoraOQueNaoEntende() {
        file.writeText(
            """{"versao":9,"devices":[
                7,
                {"id":"x","type":"GELADEIRA","driver":{"kind":"keys","keys":[]}},
                {"id":"y","type":"TV","driver":{"kind":"wifi"}},
                {"id":"tv","name":"TV","type":"TV","novo":true,"driver":{"kind":"keys","keys":[
                    {"name":"Power","id":"TECLA_NOVA","code":"P Samsung32 7 2"},
                    {"name":"Ruim","code":"Z 1"}]}}
            ]}""",
        )
        val only = DeviceStore(file, Runnable::run).devices.value.single()
        assertEquals("tv", only.id)
        assertEquals(
            listOf(ProfileKey(null, "Power", IrCode.Parsed(IrProtocol.SAMSUNG32, 7, 2))),
            (only.driver as Driver.Keys).keys,
        )
    }
}
