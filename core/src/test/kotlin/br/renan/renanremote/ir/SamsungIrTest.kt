package br.renan.renanremote.ir

import org.junit.Assert.assertEquals
import org.junit.Test

class SamsungIrTest {

    // Códigos Samsung32 conhecidos (endereço 0x07). Se algum mudar, o encoder está errado.
    @Test
    fun quadrosBatemComCodigosConhecidos() {
        assertEquals(0xE0E040BF.toInt(), SamsungIr.frame(SamsungKey.POWER.command))
        assertEquals(0xE0E0807F.toInt(), SamsungIr.frame(SamsungKey.SOURCE.command))
        assertEquals(0xE0E0E01F.toInt(), SamsungIr.frame(SamsungKey.VOL_UP.command))
        assertEquals(0xE0E0D02F.toInt(), SamsungIr.frame(SamsungKey.VOL_DOWN.command))
        assertEquals(0xE0E0F00F.toInt(), SamsungIr.frame(SamsungKey.MUTE.command))
        assertEquals(0xE0E048B7.toInt(), SamsungIr.frame(SamsungKey.CH_UP.command))
        assertEquals(0xE0E008F7.toInt(), SamsungIr.frame(SamsungKey.CH_DOWN.command))
        assertEquals(0xE0E020DF.toInt(), SamsungIr.frame(SamsungKey.D1.command))
        assertEquals(0xE0E08877.toInt(), SamsungIr.frame(SamsungKey.D0.command))
        assertEquals(0xE0E016E9.toInt(), SamsungIr.frame(SamsungKey.ENTER.command))
    }

    @Test
    fun padraoTemCabecalhoBitsEMarcaFinal() {
        val p = SamsungIr.pattern(SamsungIr.frame(SamsungKey.POWER.command))
        // 2 do cabeçalho + 32 bits x 2 + 1 marca final
        assertEquals(67, p.size)
        assertEquals(4500, p[0])
        assertEquals(4500, p[1])
        // Termina em marca (índice par), como o ConsumerIrManager espera.
        assertEquals(560, p[p.size - 1])
        assertEquals(0, (p.size - 1) % 2)
    }
}
