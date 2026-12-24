package br.renan.renanremote.catalog

import br.renan.renanremote.ir.IrCode

/** Tipos de aparelho do app, cada um com o seu arquivo em `assets/catalogo/`. */
enum class DeviceType(val fileName: String) {
    TV("tv.txt"),
    AUDIO("som.txt"),
    SET_TOP_BOX("decodificador.txt"),
    PROJECTOR("projetor.txt"),
    FAN("ventilador.txt"),
    LIGHT("luz.txt"),
    AC("ar.txt"),
}

/** [name] é o nome original na base; [key] é nulo quando a tecla não tem id padronizado. */
data class ProfileKey(val key: Key?, val name: String, val code: IrCode)

/** Um controle da base; [source] é o caminho do arquivo dentro do Flipper-IRDB. */
data class Profile(
    val type: DeviceType,
    val brand: String,
    val model: String,
    val source: String,
    val keys: List<ProfileKey>,
) {
    fun code(key: Key): IrCode? = keys.firstOrNull { it.key == key }?.code
}

data class Brand(val name: String, val profileCount: Int)
