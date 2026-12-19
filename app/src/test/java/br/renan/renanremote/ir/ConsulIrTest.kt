package br.renan.renanremote.ir

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Os quadros esperados são capturas de controles Consul originais (base SmartIR, códigos 1241 e 1240),
 * decodificadas byte a byte. Se algum mudar, o encoder está errado.
 */
class ConsulIrTest {

    private fun hex(state: AcState, action: AcAction): String =
        ConsulIr.bytes(state, action).joinToString(" ") { "%02X".format(it) }

    private fun a(mode: AcMode, fan: AcFan, temp: Int) = AcState(AcModel.A, true, temp, mode, fan)

    private fun b(power: Boolean, mode: AcMode, fan: AcFan, temp: Int) = AcState(AcModel.B, power, temp, mode, fan)

    @Test
    fun modeloABateComCapturas() {
        assertEquals(
            "83 06 00 62 00 00 80 00 00 00 00 00 00 E2 00 02 00 00 00 00 02",
            hex(a(AcMode.COOL, AcFan.AUTO, 24), AcAction.TEMP),
        )
        assertEquals(
            "83 06 00 E2 00 00 80 00 00 00 00 00 00 62 00 02 00 00 00 00 02",
            hex(a(AcMode.COOL, AcFan.AUTO, 32), AcAction.TEMP),
        )
        assertEquals(
            "83 06 03 62 00 00 80 00 00 00 00 00 00 E1 00 02 00 00 00 00 02",
            hex(a(AcMode.COOL, AcFan.LOW, 24), AcAction.TEMP),
        )
        assertEquals(
            "83 06 01 62 00 00 80 00 00 00 00 00 00 E3 00 02 00 00 00 00 02",
            hex(a(AcMode.COOL, AcFan.HIGH, 24), AcAction.TEMP),
        )
        assertEquals(
            "83 06 02 00 00 00 80 00 00 00 00 00 00 82 00 02 00 00 00 00 02",
            hex(a(AcMode.HEAT, AcFan.MID, 18), AcAction.TEMP),
        )
        assertEquals(
            "83 06 02 74 00 00 80 00 00 00 00 00 00 F6 00 11 00 00 00 00 11",
            hex(a(AcMode.FAN, AcFan.MID, 24), AcAction.FAN),
        )
        assertEquals(
            "83 06 00 73 00 00 80 00 00 00 00 00 00 F3 00 02 00 00 00 00 02",
            hex(a(AcMode.DRY, AcFan.LOW, 24), AcAction.TEMP),
        )
        // Liga/desliga capturado com o ar em ventilar, velocidade baixa.
        assertEquals(
            "83 06 07 74 00 00 80 00 00 00 00 00 00 F3 00 01 00 00 00 00 01",
            hex(a(AcMode.FAN, AcFan.LOW, 24), AcAction.POWER),
        )
    }

    @Test
    fun modeloBBateComCapturas() {
        assertEquals("18 80 00 00 01 00 99", hex(b(true, AcMode.COOL, AcFan.LOW, 18), AcAction.TEMP))
        assertEquals("18 8C 00 00 01 00 A5", hex(b(true, AcMode.COOL, AcFan.LOW, 24), AcAction.TEMP))
        assertEquals("18 8D 00 00 01 00 A6", hex(b(true, AcMode.COOL, AcFan.LOW, 25), AcAction.TEMP))
        assertEquals("18 8C 00 00 11 00 B5", hex(b(true, AcMode.COOL, AcFan.MID, 24), AcAction.FAN))
        assertEquals("18 8C 00 00 21 00 C5", hex(b(true, AcMode.COOL, AcFan.HIGH, 24), AcAction.FAN))
        assertEquals("18 8C 00 00 02 00 A6", hex(b(true, AcMode.HEAT, AcFan.LOW, 24), AcAction.MODE))
        // 30 °C: byte de temperatura da captura (0x96); modo e soma recalculados.
        assertEquals("18 96 00 00 02 00 B0", hex(b(true, AcMode.HEAT, AcFan.LOW, 30), AcAction.TEMP))
        assertEquals("18 8D 00 00 00 00 A5", hex(b(true, AcMode.AUTO, AcFan.HIGH, 25), AcAction.MODE))
        assertEquals("18 00 00 00 01 00 19", hex(b(false, AcMode.COOL, AcFan.LOW, 24), AcAction.POWER))
    }

    @Test
    fun padraoDoModeloATemTresBlocos() {
        val p = ConsulIr.pattern(a(AcMode.COOL, AcFan.AUTO, 24), AcAction.TEMP)
        // cabeçalho (2) + 168 bits x 2 + 3 marcas de fim de bloco + 2 pausas entre blocos
        assertEquals(2 + 168 * 2 + 3 + 2, p.size)
        assertEquals(8950, p[0])
        assertEquals(4484, p[1])
        // Primeiro byte 0x83, do bit menos significativo: 1 1 0 0 0 0 0 1.
        assertEquals(listOf(1649, 1649, 533, 533, 533, 533, 533, 1649), (0 until 8).map { p[3 + it * 2] })
        // Pausa depois do bloco de 6 bytes.
        assertEquals(7920, p[2 + 48 * 2 + 1])
        // Termina em marca (índice par), como o ConsumerIrManager espera.
        assertEquals(0, (p.size - 1) % 2)
        assertEquals(597, p.last())
    }

    @Test
    fun padraoDoModeloBRepeteOQuadroTresVezes() {
        val p = ConsulIr.pattern(b(true, AcMode.COOL, AcFan.LOW, 24), AcAction.TEMP)
        val one = 2 + 56 * 2 + 2 // cabeçalho, bits, marca final e pausa
        assertEquals(one * 3 - 1, p.size)
        assertEquals(listOf(9000, 4500), listOf(p[0], p[1]))
        assertEquals(13500, p[one - 1])
        assertEquals(p.slice(0 until one - 1), p.slice(one until 2 * one - 1))
        assertEquals(560, p.last())
    }

    @Test
    fun estadoSeAjustaAoModelo() {
        val s = AcState(AcModel.B, true, 32, AcMode.DRY, AcFan.AUTO).normalized()
        assertEquals(AcState(AcModel.B, true, 30, AcMode.COOL, AcFan.LOW), s)
        // No modelo A, ventilar não tem velocidade automática.
        assertEquals(AcFan.LOW, AcState(AcModel.A, true, 24, AcMode.FAN, AcFan.AUTO).normalized().fan)
    }
}
