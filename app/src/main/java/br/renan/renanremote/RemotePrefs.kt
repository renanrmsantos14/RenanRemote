package br.renan.renanremote

import android.content.Context
import br.renan.renanremote.ir.AcFan
import br.renan.renanremote.ir.AcMode
import br.renan.renanremote.ir.AcModel
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ui.Device

/** Guarda o aparelho aberto e o último estado do ar, para o app voltar como foi deixado. */
class RemotePrefs(context: Context) {
    private val prefs = context.getSharedPreferences("remote", Context.MODE_PRIVATE)

    var device: Device
        get() = enumOr(prefs.getString("device", null), Device.TV)
        set(value) = prefs.edit().putString("device", value.name).apply()

    var ac: AcState
        get() = AcState(
            model = enumOr(prefs.getString("ac_model", null), AcModel.A),
            power = prefs.getBoolean("ac_power", false),
            temp = prefs.getInt("ac_temp", 24),
            mode = enumOr(prefs.getString("ac_mode", null), AcMode.COOL),
            fan = enumOr(prefs.getString("ac_fan", null), AcFan.AUTO),
        ).normalized()
        set(value) = prefs.edit()
            .putString("ac_model", value.model.name)
            .putBoolean("ac_power", value.power)
            .putInt("ac_temp", value.temp)
            .putString("ac_mode", value.mode.name)
            .putString("ac_fan", value.fan.name)
            .apply()

    private inline fun <reified T : Enum<T>> enumOr(name: String?, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: fallback
}
