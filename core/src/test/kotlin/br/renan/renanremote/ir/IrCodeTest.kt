package br.renan.renanremote.ir

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IrCodeTest {
    @Test
    fun parsedVaiEVoltaPeloTexto() {
        val code = IrCode.Parsed(IrProtocol.NEC_EXT, 0xBF00, 0xF20D)
        assertEquals("P NECext BF00 F20D", code.toText())
        assertEquals(code, IrCode.parse(code.toText()))
    }

    @Test
    fun brutoVaiEVoltaPeloTexto() {
        val code = IrCode.Raw(38000, intArrayOf(4500, 4500, 560, 1690))
        assertEquals("R 38000 4500,4500,560,1690", code.toText())
        assertEquals(code, IrCode.parse(code.toText()))
    }

    @Test
    fun textoInvalidoViraNulo() {
        assertNull(IrCode.parse(""))
        assertNull(IrCode.parse("P Inexistente 1 2"))
        assertNull(IrCode.parse("P NEC XYZ 2"))
        assertNull(IrCode.parse("R 38000 100,-5"))
        assertNull(IrCode.parse("R 0 100,200"))
        assertNull(IrCode.parse("R 38000"))
    }
}
