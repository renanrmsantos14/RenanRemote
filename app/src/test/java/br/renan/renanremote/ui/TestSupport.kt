package br.renan.renanremote.ui

import android.app.Application
import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.test.core.app.ApplicationProvider
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.catalog.ProfileKey
import br.renan.renanremote.devices.Device
import br.renan.renanremote.devices.Driver
import br.renan.renanremote.ir.AcModel
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ir.IrCode
import br.renan.renanremote.ir.IrProtocol
import org.junit.rules.ExternalResource
import org.robolectric.Shadows.shadowOf

/** Sem o ui-test-manifest, a atividade vazia do teste precisa ser registrada antes da regra do Compose. */
val registerActivity = object : ExternalResource() {
    override fun before() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(app.packageManager).addActivityIfNotPresent(ComponentName(app, ComponentActivity::class.java))
    }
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
