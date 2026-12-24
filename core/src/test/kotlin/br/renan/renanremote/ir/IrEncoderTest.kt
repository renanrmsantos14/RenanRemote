package br.renan.renanremote.ir

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IrEncoderTest {
    private fun parsed(protocol: IrProtocol, address: Long = 0x04, command: Long = 0x08) =
        IrCode.Parsed(protocol, address, command)

    @Test
    fun samsungIgualAoCodigoProvadoNaTv() {
        for (key in SamsungKey.entries) {
            val proven = IrSignal(SamsungIr.CARRIER_HZ, SamsungIr.pattern(SamsungIr.frame(key.command)))
            val encoded = IrEncoder.encode(parsed(IrProtocol.SAMSUNG32, 0x07, key.command.toLong()))
            assertTrue(key.name, IrMatch.same(encoded, proven))
        }
    }

    @Test
    fun todoProtocoloTerminaEmPausa() {
        for (protocol in IrProtocol.entries) {
            for (signal in listOf(IrEncoder.encode(parsed(protocol)), IrEncoder.repeat(parsed(protocol)))) {
                assertEquals(protocol.name, 0, signal.pattern.size % 2)
                assertTrue(protocol.name, signal.pattern.all { it > 0 })
            }
        }
    }

    @Test
    fun repeticaoDoNecEQuadroCurto() {
        for (protocol in listOf(IrProtocol.NEC, IrProtocol.NEC_EXT, IrProtocol.NEC42, IrProtocol.NEC42_EXT)) {
            assertArrayEquals(intArrayOf(9000, 2250, 560, 98_190), IrEncoder.repeat(parsed(protocol)).pattern)
        }
    }

    /** Não há captura de NEC42: ele é o NEC42ext (que tem) com os campos invertidos preenchidos. */
    @Test
    fun nec42EONec42ExtComOsInversos() {
        val a = 0x0123L
        val c = 0x45L
        val extended = parsed(IrProtocol.NEC42_EXT, a or ((a xor 0x1FFF) shl 13), c or ((c xor 0xFF) shl 8))
        assertArrayEquals(IrEncoder.encode(extended).pattern, IrEncoder.encode(parsed(IrProtocol.NEC42, a, c)).pattern)
    }

    @Test
    fun sonyVaiTresVezesEPioneerDuas() {
        val sirc = parsed(IrProtocol.SIRC)
        assertEquals(IrEncoder.repeat(sirc).pattern.size * 3, IrEncoder.encode(sirc).pattern.size)
        val pioneer = parsed(IrProtocol.PIONEER)
        assertEquals(IrEncoder.repeat(pioneer).pattern.size * 2, IrEncoder.encode(pioneer).pattern.size)
    }

    @Test
    fun alternanciaDoRc5ERc6MudaSoOBitDeAlternancia() {
        // Posição do bit de alternância, em unidades de meio bit, e o tamanho dele.
        val cases = listOf(
            Triple(IrProtocol.RC5, 888, 4 to 2),
            Triple(IrProtocol.RC5X, 888, 4 to 2),
            // RC6: cabeçalho (8 meios bits) + partida e modo (8); a alternância ocupa 4.
            Triple(IrProtocol.RC6, 444, 16 to 4),
        )
        for ((protocol, unit, toggleBit) in cases) {
            val (at, length) = toggleBit
            // RC5 não transmite a primeira metade desligada: devolve para alinhar as posições.
            val lead = if (protocol == IrProtocol.RC6) 0 else 1
            fun levels(toggle: Boolean): List<Boolean> {
                val pattern = IrEncoder.encode(parsed(protocol), toggle).pattern
                val body = pattern.dropLast(1).flatMapIndexed { i, d -> List((d + unit / 2) / unit) { i % 2 == 0 } }
                return List(lead) { false } + body
            }
            val off = levels(false)
            val on = levels(true)
            val size = minOf(off.size, on.size)
            val changed = (0 until size).filter { off[it] != on[it] }
            assertEquals(protocol.name, (at until at + length).toList(), changed)
        }
    }

    @Test
    fun bitsAlemDoProtocoloSaoIgnorados() {
        for (protocol in IrProtocol.entries) {
            val huge = IrEncoder.encode(parsed(protocol, -1L, -1L))
            assertTrue(protocol.name, huge.pattern.sum() < 2_000_000)
        }
        assertArrayEquals(
            IrEncoder.encode(parsed(IrProtocol.NEC, 0x04, 0x08)).pattern,
            IrEncoder.encode(parsed(IrProtocol.NEC, 0xFF04, 0x1208)).pattern,
        )
    }

    @Test
    fun brutoPassaDiretoEGanhaPausaSeFaltar() {
        val odd = IrEncoder.encode(IrCode.Raw(36_045, intArrayOf(900, 900, 900)))
        assertEquals(36_045, odd.carrierHz)
        assertArrayEquals(intArrayOf(900, 900, 900, 40_000), odd.pattern)
        val even = IrCode.Raw(38_029, intArrayOf(900, 900))
        assertArrayEquals(even.pattern, IrEncoder.encode(even).pattern)
        assertArrayEquals(even.pattern, IrEncoder.repeat(even).pattern)
    }
}
