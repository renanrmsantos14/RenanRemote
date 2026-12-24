package br.renan.renanremote.devices

import android.content.SharedPreferences
import br.renan.renanremote.catalog.Candidates
import br.renan.renanremote.catalog.CatalogAssets
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.ir.AcState
import java.util.UUID

/**
 * Passa quem usava o app de TV Samsung e ar Consul fixos para a lista de aparelhos. Roda uma vez:
 * depois da primeira gravação do [store] não faz mais nada. As preferências antigas ficam.
 *
 * [prefs] são as antigas (`"remote"`). [updated] diz que o app foi atualizado por cima: o antigo só
 * gravava preferência ao trocar de aparelho ou mexer no ar, então quem só usou a TV não tem nenhuma.
 */
suspend fun migrateLegacy(prefs: SharedPreferences, updated: Boolean, store: DeviceStore, catalog: CatalogAssets) {
    if (store.saved) return
    if (prefs.all.isEmpty() && !updated) {
        // Instalação nova: grava a lista vazia para a próxima atualização não a tratar como uso antigo.
        store.replaceAll(emptyList())
        return
    }
    val devices = listOf(samsungTv(catalog), consulAc(prefs))
    store.replaceAll(if (prefs.getString("device", null) == "AC") devices.reversed() else devices)
}

private suspend fun samsungTv(catalog: CatalogAssets): Device {
    val samsung = catalog.profiles(DeviceType.TV).filter { it.brand == "Samsung" }
    val profile = Candidates.merge(Candidates.of(samsung).first().profiles)
    return Device(
        id = UUID.randomUUID().toString(),
        name = "TV Samsung",
        room = "",
        type = DeviceType.TV,
        brand = "Samsung",
        model = profile.model,
        driver = Driver.Keys(profile.keys),
    )
}

private fun consulAc(prefs: SharedPreferences): Device {
    val state = acState(
        model = prefs.getString("ac_model", null),
        power = prefs.getBoolean("ac_power", false),
        temp = prefs.getInt("ac_temp", AcState().temp),
        mode = prefs.getString("ac_mode", null),
        fan = prefs.getString("ac_fan", null),
    )
    return Device(
        id = UUID.randomUUID().toString(),
        name = "Ar Consul",
        room = "",
        type = DeviceType.AC,
        brand = "Consul",
        model = "Modelo ${state.model.name}",
        driver = Driver.Consul(state),
    )
}
