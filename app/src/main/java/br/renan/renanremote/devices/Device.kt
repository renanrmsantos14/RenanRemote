package br.renan.renanremote.devices

import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.catalog.ProfileKey
import br.renan.renanremote.ir.AcModel
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ir.IrCode

/** Um aparelho salvo. O controle vai gravado junto: depois de salvo, não depende mais do catálogo. */
data class Device(
    val id: String,
    val name: String,
    val room: String,
    val type: DeviceType,
    val brand: String,
    val model: String,
    val driver: Driver,
)

sealed interface Driver {
    /** Teclas vindas do catálogo: cada toque manda o código da tecla. */
    data class Keys(val keys: List<ProfileKey>) : Driver {
        fun code(key: Key): IrCode? = keys.firstOrNull { it.key == key }?.code
    }

    /** Ar Consul: cada toque manda o estado inteiro (modelo, ligado, temperatura, modo e ventilação). */
    data class Consul(val state: AcState) : Driver
}

/** O "modelo" mostrado num ar Consul. */
internal val AcModel.title: String get() = "Modelo $name"
