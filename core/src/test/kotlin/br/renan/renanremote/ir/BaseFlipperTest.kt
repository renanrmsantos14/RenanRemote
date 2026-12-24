package br.renan.renanremote.ir

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Codifica tudo o que há na base. Precisa de FLIPPER_IRDB_DIR; no CI é pulado. */
class BaseFlipperTest {
    @Test
    fun todoSinalParsedCodifica() {
        val base = System.getenv("FLIPPER_IRDB_DIR")
        assumeTrue(base != null)
        var count = 0
        for (file in File(base!!).walk().filter { it.extension == "ir" }) {
            for (code in flipperBlocks(file).mapNotNull(::parsedCode)) {
                for (signal in listOf(IrEncoder.encode(code), IrEncoder.repeat(code))) {
                    assertTrue(file.path, signal.pattern.all { it > 0 } && signal.pattern.sum() < 2_000_000)
                }
                count++
            }
        }
        println("sinais parsed codificados: $count")
        assertTrue(count > 0)
    }
}
