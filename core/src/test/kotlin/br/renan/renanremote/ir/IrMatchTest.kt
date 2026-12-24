package br.renan.renanremote.ir

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IrMatchTest {
    private fun frameOnly(signal: IrSignal) = signal.pattern.copyOf(signal.pattern.size - 1)

    @Test
    fun necComQuadrosDeRepeticaoViraUmQuadro() {
        val code = IrCode.Parsed(IrProtocol.NEC, 0x04, 0x08)
        val one = IrEncoder.encode(code)
        val again = IrEncoder.repeat(code).pattern
        val held = IrSignal(one.carrierHz, one.pattern + again + again)
        assertArrayEquals(frameOnly(one), IrMatch.normalize(held))
    }

    @Test
    fun sonyTresVezesViraUmQuadro() {
        val code = IrCode.Parsed(IrProtocol.SIRC, 0x01, 0x15)
        assertArrayEquals(frameOnly(IrEncoder.repeat(code)), IrMatch.normalize(IrEncoder.encode(code)))
    }

    @Test
    fun secoesDiferentesSaoMantidas() {
        val signal = IrSignal(38_000, intArrayOf(3000, 1500, 500, 500, 500, 500, 500, 30_000, 3000, 1500, 500, 1500, 500, 1500, 500))
        assertArrayEquals(signal.pattern, IrMatch.normalize(signal))
    }

    @Test
    fun toleraDesvioMasNaoOutraTeclaNemOutraPortadora() {
        val a = IrEncoder.encode(IrCode.Parsed(IrProtocol.NEC, 0x04, 0x08))
        val skewed = IntArray(a.pattern.size) { a.pattern[it] * 11 / 10 }
        assertTrue(IrMatch.same(a, IrSignal(40_000, skewed)))
        assertFalse(IrMatch.same(a, IrSignal(56_000, skewed)))
        assertFalse(IrMatch.same(a, IrEncoder.encode(IrCode.Parsed(IrProtocol.NEC, 0x04, 0x09))))
    }

    @Test
    fun sinalVazio() {
        assertEquals(0, IrMatch.normalize(IrSignal(38_000, intArrayOf())).size)
    }
}
