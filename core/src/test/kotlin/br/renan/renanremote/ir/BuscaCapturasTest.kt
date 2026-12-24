package br.renan.renanremote.ir

import java.io.File
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * Ferramenta que gerou `resources/capturas/`: procura no Flipper-IRDB sinais brutos que são teclas de protocolo.
 * Rodar: FLIPPER_IRDB_DIR=<base> CAPTURAS_OUT=<pasta> ./gradlew :core:test --rerun
 * Sem as duas variáveis (como no CI) o teste é pulado.
 */
class BuscaCapturasTest {
    private class Raw(val where: String, val key: String, val signal: IrSignal)
    private class Found(val code: IrCode.Parsed, val raw: Raw)

    @Test
    fun gerar() {
        val base = System.getenv("FLIPPER_IRDB_DIR")
        val out = System.getenv("CAPTURAS_OUT")
        assumeTrue(base != null && out != null)

        val codes = LinkedHashMap<IrCode.Parsed, Int>()
        val raws = ArrayList<Raw>()
        val root = File(base!!)
        for (file in root.walk().filter { it.extension == "ir" }.sortedBy { it.path }) {
            for (block in flipperBlocks(file)) {
                parsedCode(block)?.let { codes.merge(it, 1, Int::plus) }
                // Há blocos brutos incompletos na base: sem nome, portadora ou durações não servem.
                if (block["type"] != "raw") continue
                val name = block["name"] ?: continue
                val carrier = block["frequency"]?.toInt() ?: continue
                val signal = IrSignal(carrier, numbers(block["data"] ?: continue))
                raws += Raw(file.relativeTo(root).path, name, signal)
            }
        }
        // Indexa pelo tamanho normalizado; os pares mais comuns da base têm preferência.
        val bySize = codes.entries.sortedByDescending { it.value }
            .flatMap { (code, _) -> listOf(false, true).map { code to IrEncoder.encode(code, it) } }
            .groupBy { IrMatch.normalize(it.second).size }
        val found = raws.mapNotNull { raw ->
            bySize[IrMatch.normalize(raw.signal).size]
                ?.firstOrNull { IrMatch.same(it.second, raw.signal) }
                ?.let { Found(it.first, raw) }
        }
        File(out!!).mkdirs()
        for ((protocol, all) in found.groupBy { it.code.protocol }) {
            // Até 3, de arquivos e teclas diferentes.
            val picked = all.distinctBy { it.raw.where }.distinctBy { it.code }.take(3)
            File(out, "${protocol.label}.txt").writeText(
                picked.joinToString("\n\n", postfix = "\n") {
                    "arquivo: ${it.raw.where}\ntecla: ${it.raw.key}\nportadora: ${it.raw.signal.carrierHz}\n" +
                        "esperado: ${it.code.toText()}\ndados: ${it.raw.signal.pattern.joinToString(" ")}"
                },
            )
            println("${protocol.label}: ${all.size} brutos de ${all.distinctBy { it.raw.where }.size} arquivos")
        }
        println("brutos lidos: ${raws.size}")
    }
}
