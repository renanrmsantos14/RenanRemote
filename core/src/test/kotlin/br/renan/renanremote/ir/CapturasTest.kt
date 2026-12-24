package br.renan.renanremote.ir

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Capturas brutas de controles de verdade (Flipper-IRDB, CC0), em `resources/capturas/<protocolo>.txt`. */
class CapturasTest {
    private fun IrCode.Parsed.matches(capture: IrSignal) =
        listOf(false, true).any { IrMatch.same(IrEncoder.encode(this, it), capture) }

    @Test
    fun codificadorBateComAsCapturasReais() {
        val files = File(checkNotNull(javaClass.getResource("/capturas")).toURI()).listFiles().orEmpty()
        assertTrue("sem capturas", files.isNotEmpty())
        for (file in files) {
            for (record in file.readText().trim().split("\n\n")) {
                val fields = record.lines().associate { it.substringBefore(": ") to it.substringAfter(": ") }
                val expected = IrCode.parse(fields.getValue("esperado")) as IrCode.Parsed
                val capture = IrSignal(fields.getValue("portadora").toInt(), numbers(fields.getValue("dados")))
                val where = "${fields["arquivo"]} ${fields["tecla"]}"
                assertTrue(where, expected.matches(capture))
                assertFalse(where, expected.copy(command = expected.command xor 1).matches(capture))
            }
        }
    }
}
