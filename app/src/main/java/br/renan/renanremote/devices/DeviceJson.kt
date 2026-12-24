package br.renan.renanremote.devices

import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.catalog.ProfileKey
import br.renan.renanremote.ir.AcFan
import br.renan.renanremote.ir.AcMode
import br.renan.renanremote.ir.AcModel
import br.renan.renanremote.ir.AcState
import br.renan.renanremote.ir.IrCode
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** O formato do arquivo de aparelhos. O que não der para entender é ignorado, sem derrubar o resto. */
internal object DeviceJson {
    fun encode(devices: List<Device>): String =
        JSONObject().put("devices", JSONArray(devices.map(::encode))).toString()

    fun decode(text: String): List<Device> = try {
        JSONObject(text).getJSONArray("devices").objects().mapNotNull(::device).distinctBy { it.id }
    } catch (e: JSONException) {
        emptyList()
    }

    private fun encode(device: Device) = JSONObject()
        .put("id", device.id)
        .put("name", device.name)
        .put("room", device.room)
        .put("type", device.type.name)
        .put("brand", device.brand)
        .put("model", device.model)
        .put("driver", encode(device.driver))

    private fun encode(driver: Driver) = when (driver) {
        is Driver.Keys -> JSONObject().put("kind", "keys").put(
            "keys",
            JSONArray(
                driver.keys.map { JSONObject().putOpt("id", it.key?.name).put("name", it.name).put("code", it.code.toText()) },
            ),
        )
        is Driver.Consul -> with(driver.state) {
            JSONObject()
                .put("kind", "consul")
                .put("model", model.name)
                .put("power", power)
                .put("temp", temp)
                .put("mode", mode.name)
                .put("fan", fan.name)
        }
    }

    private fun device(json: JSONObject): Device? {
        val id = json.optString("id").ifEmpty { return null }
        val type = enumOrNull<DeviceType>(json.optString("type")) ?: return null
        val driver = json.optJSONObject("driver")?.let(::driver) ?: return null
        return Device(
            id = id,
            name = json.optString("name"),
            room = json.optString("room"),
            type = type,
            brand = json.optString("brand"),
            model = json.optString("model"),
            driver = driver,
        )
    }

    private fun driver(json: JSONObject): Driver? = when (json.optString("kind")) {
        "keys" -> json.optJSONArray("keys")?.let { keys ->
            Driver.Keys(
                keys.objects().mapNotNull { key ->
                    IrCode.parse(key.optString("code"))?.let { code ->
                        ProfileKey(enumOrNull<Key>(key.optString("id")), key.optString("name"), code)
                    }
                },
            )
        }
        "consul" -> Driver.Consul(
            acState(
                model = json.optString("model"),
                power = json.optBoolean("power"),
                temp = json.optInt("temp", AcState().temp),
                mode = json.optString("mode"),
                fan = json.optString("fan"),
            ),
        )
        else -> null
    }

    private fun JSONArray.objects(): List<JSONObject> = (0 until length()).mapNotNull(::optJSONObject)
}

/** O estado do ar a partir do que foi gravado; o que faltar ou não existir fica no padrão. */
internal fun acState(model: String?, power: Boolean, temp: Int, mode: String?, fan: String?): AcState {
    val default = AcState()
    return AcState(
        model = enumOrNull<AcModel>(model) ?: default.model,
        power = power,
        temp = temp,
        mode = enumOrNull<AcMode>(mode) ?: default.mode,
        fan = enumOrNull<AcFan>(fan) ?: default.fan,
    ).normalized()
}

private inline fun <reified T : Enum<T>> enumOrNull(name: String?): T? =
    enumValues<T>().firstOrNull { it.name == name }
