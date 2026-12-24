package br.renan.renanremote.ir

import java.io.File
import kotlin.math.abs
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * Confere o codificador contra os vetores `.irtest` do firmware do Flipper (GPLv3: ficam fora do repo).
 * Precisa de FLIPPER_IRTEST_DIR; no CI é pulado.
 */
class VetoresFlipperTest {
    private class Message(val code: IrCode.Parsed, val repeat: Boolean)

    /** Os `.irtest`; sem a variável, o teste que pede é pulado. */
    private fun vectorFiles(): List<File> {
        val dir = System.getenv("FLIPPER_IRTEST_DIR")
        assumeTrue(dir != null)
        return File(dir!!).listFiles().orEmpty().sorted()
    }

    /** Blocos com nome viram listas de mensagens: o que vem depois de um `parsed_array` pertence a ele. */
    private fun sections(file: File): Pair<Map<String, List<Message>>, Map<String, IntArray>> {
        val messages = LinkedHashMap<String, MutableList<Message>>()
        val raws = LinkedHashMap<String, IntArray>()
        var current: MutableList<Message>? = null
        for (block in flipperBlocks(file)) {
            val name = block["name"]
            if (name != null) {
                current = null
                if (block["type"] == "raw") raws[name] = numbers(block.getValue("data"))
                else current = ArrayList<Message>().also { messages[name] = it }
            } else {
                parsedCode(block)?.let { current?.add(Message(it, block["repeat"] == "true")) }
            }
        }
        return messages to raws
    }

    private fun segments(pattern: IntArray): List<Pair<Int, IntArray>> {
        val out = ArrayList<Pair<Int, IntArray>>()
        var gap = 0
        var start = 0
        for (i in 1..pattern.size step 2) {
            if (i < pattern.size - 1 && pattern[i] < 7_000) continue
            var frame = pattern.copyOfRange(start, minOf(i, pattern.size))
            // Gravação que acaba numa pausa curta: o quadro termina na marca.
            if (frame.size % 2 == 0 && frame.isNotEmpty()) frame = frame.copyOf(frame.size - 1)
            out += gap to frame
            gap = pattern.getOrElse(i) { 0 }
            start = i + 1
        }
        return out
    }

    private fun near(a: IntArray, b: IntArray) = a.size == b.size && a.indices.all { abs(a[it] - b[it]) <= 120 }

    /** `encoder_inputN` → `encoder_expectedN`: a saída exata do codificador do Flipper, com a tolerância dele. */
    @Test
    fun vetoresDeCodificacao() {
        val files = vectorFiles()
        val report = StringBuilder()
        var failures = 0
        for (file in files) {
            val (messages, raws) = sections(file)
            var passed = 0
            var total = 0
            for ((name, list) in messages.filterKeys { it.startsWith("encoder_input") }) {
                // A primeira duração do esperado é o silêncio antes do sinal.
                val raw = raws.getValue(name.replace("input", "expected"))
                val expected = segments(raw.copyOfRange(1, raw.size))
                var toggle = true
                var previousGap = 0
                list.forEachIndexed { i, message ->
                    // O Flipper começa em 0 e alterna a cada toque novo, nunca na repetição.
                    if (!message.repeat) toggle = !toggle
                    val ours = IrEncoder.repeat(message.code, toggle).pattern
                    val (gap, frame) = expected[i]
                    // No RC5 a pausa do Flipper inclui a primeira metade desligada do quadro.
                    val gapOk = !message.repeat || abs(gap - previousGap) <= 120 || abs(gap - previousGap - 888) <= 120
                    total++
                    if (gapOk && near(frame, ours.copyOf(ours.size - 1))) passed++
                    previousGap = ours.last()
                }
                failures += abs(expected.size - list.size)
            }
            failures += total - passed
            if (total > 0) report.appendLine("${file.name}: codificação $passed/$total")
        }
        println(report)
        assertTrue(report.toString(), report.isNotEmpty() && failures == 0)
    }

    /** `decoder_inputN` → `decoder_expectedN`: captura real e as mensagens nela. Cada uma tem de aparecer. */
    @Test
    fun vetoresDeDecodificacao() {
        val files = vectorFiles()
        val report = StringBuilder()
        var failures = 0
        for (file in files) {
            val (messages, raws) = sections(file)
            var passed = 0
            var total = 0
            for ((name, list) in messages.filterKeys { it.startsWith("decoder_expected") }) {
                val raw = raws.getValue(name.replace("expected", "input"))
                // A gravação começa na pausa anterior ao primeiro quadro.
                val frames = segments(raw.copyOfRange(1, raw.size)).map { IrSignal(0, it.second) }
                for (code in list.filterNot { it.repeat }.map { it.code }.distinct()) {
                    total++
                    val found = listOf(false, true).any { toggle ->
                        val ours = IrSignal(0, IrMatch.normalize(IrEncoder.encode(code, toggle)))
                        frames.any { IrMatch.same(ours, it) }
                    }
                    if (found) passed++ else report.appendLine("  falhou $name ${code.toText()}")
                }
            }
            failures += total - passed
            if (total > 0) report.appendLine("${file.name}: decodificação $passed/$total")
        }
        println(report)
        assertTrue(report.toString(), report.isNotEmpty() && failures == 0)
    }
}
