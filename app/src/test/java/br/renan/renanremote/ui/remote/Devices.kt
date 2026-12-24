package br.renan.renanremote.ui.remote

import android.app.Application
import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.test.core.app.ApplicationProvider
import br.renan.renanremote.catalog.CatalogReader
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.catalog.Profile
import br.renan.renanremote.catalog.ProfileKey
import br.renan.renanremote.devices.Device
import br.renan.renanremote.devices.Driver
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ir.IrCode
import br.renan.renanremote.ir.IrProtocol
import org.junit.rules.ExternalResource
import org.robolectric.Shadows.shadowOf

/** Sem o ui-test-manifest, a atividade vazia do teste precisa ser registrada antes da regra do Compose. */
internal val registerActivity = object : ExternalResource() {
    override fun before() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(app.packageManager).addActivityIfNotPresent(ComponentName(app, ComponentActivity::class.java))
    }
}

/** Um código diferente por tecla, para o teste saber qual saiu. */
internal fun code(key: Key?, command: Int = key?.ordinal ?: 999): IrCode =
    IrCode.Parsed(IrProtocol.NEC, 1, command.toLong())

internal fun keys(vararg ids: Key): List<ProfileKey> = ids.map { ProfileKey(it, it.name, code(it)) }

internal fun device(
    type: DeviceType,
    keys: List<ProfileKey>,
    name: String = "Aparelho",
    id: String = name,
    room: String = "Sala",
    brand: String = "Marca",
) = Device(id, name, room, type, brand, "modelo", Driver.Keys(keys))

internal fun consul(state: AcState, name: String = "Ar Consul") =
    Device("ar", name, "Quarto", DeviceType.AC, "Consul", "Consul", Driver.Consul(state))

private val catalog = mutableMapOf<DeviceType, List<Profile>>()

internal fun profiles(type: DeviceType): List<Profile> = catalog.getOrPut(type) {
    val assets = ApplicationProvider.getApplicationContext<Application>().assets
    assets.open("catalogo/${type.fileName}").reader().use { CatalogReader.read(type, it) }
}

/** Um controle de verdade do catálogo. */
internal fun real(type: DeviceType, brand: String, model: String, name: String, room: String = "Sala"): Device {
    val profile = profiles(type).first { it.brand == brand && it.model == model }
    return Device(name, name, room, type, brand, model, Driver.Keys(profile.keys))
}
