package br.renan.renanremote.catalog

import br.renan.renanremote.ir.IrCode
import java.io.Reader

/** Lê o formato descrito em `tools/catalogo/README.md`. */
object CatalogReader {
    private val keysByName = Key.entries.associateBy { it.name }

    /**
     * Linha desconhecida ou código que o app não entende é ignorado, para o formato poder crescer;
     * perfil que fica sem tecla não entra. Quem chama fecha o [input] e guarda a lista.
     */
    fun read(type: DeviceType, input: Reader): List<Profile> {
        val profiles = mutableListOf<Profile>()
        var header: List<String>? = null
        var keys = mutableListOf<ProfileKey>()

        fun flush() {
            val (_, brand, model, source) = header ?: return
            if (keys.isNotEmpty()) profiles += Profile(type, brand, model, source, keys)
        }

        input.buffered().forEachLine { line ->
            val fields = line.split('\t')
            when {
                fields[0] == "P" -> {
                    flush()
                    // Perfil malformado não pode herdar as teclas seguintes no anterior.
                    header = fields.takeIf { it.size >= 4 }
                    keys = mutableListOf()
                }
                fields[0] == "K" && fields.size >= 4 -> IrCode.parse(fields[3])?.let { code ->
                    keys += ProfileKey(keysByName[fields[1]], fields[2], code)
                }
            }
        }
        flush()
        return profiles
    }

    /** Marcas presentes em [profiles], em ordem alfabética sem diferenciar maiúsculas. */
    fun brands(profiles: List<Profile>): List<Brand> = profiles
        .groupingBy { it.brand }
        .eachCount()
        .map { (name, count) -> Brand(name, count) }
        .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
}
