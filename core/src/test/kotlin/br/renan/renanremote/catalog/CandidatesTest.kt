package br.renan.renanremote.catalog

import br.renan.renanremote.ir.IrCode
import br.renan.renanremote.ir.IrEncoder
import br.renan.renanremote.ir.IrProtocol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CandidatesTest {
    private fun nec(command: Long) = IrCode.Parsed(IrProtocol.NEC, 4, command)

    private fun tv(model: String, vararg keys: Pair<Key?, IrCode>, names: Map<IrCode, String> = emptyMap()) =
        Profile(
            DeviceType.TV, "Marca", model, "TVs/Marca/$model.ir",
            keys.map { (key, code) -> ProfileKey(key, names[code] ?: key?.name ?: "extra", code) },
        )

    /** A mesma tecla como um controle de verdade a gravaria: tempos um pouco diferentes. */
    private fun recorded(code: IrCode): IrCode {
        val signal = IrEncoder.encode(code)
        return IrCode.Raw(signal.carrierHz, IntArray(signal.pattern.size) { signal.pattern[it] + if (it % 2 == 0) 40 else -35 })
    }

    @Test
    fun `tv samsung comeca pelo codigo que a tv do usuario usa`() {
        val samsung = readCatalog(DeviceType.TV).filter { it.brand == "Samsung" }
        val candidates = Candidates.of(samsung)
        assertEquals(IrCode.Parsed(IrProtocol.SAMSUNG32, 0x07, 0x02), candidates.first().code)
        assertEquals(Key.POWER, candidates.first().key)
        assertTrue("perfis no primeiro: ${candidates.first().profiles.size}", candidates.first().profiles.size >= 30)
        assertTrue("candidatos: ${candidates.size}", candidates.size <= 6)
    }

    @Test
    fun `busca automatica percorre o tipo inteiro do mais comum ao mais raro`() {
        for (type in DeviceType.entries) {
            val profiles = readCatalog(type)
            val candidates = Candidates.of(profiles)
            val sizes = candidates.map { it.profiles.size }
            assertEquals("$type em ordem", sizes.sortedDescending(), sizes)
            val testable = profiles.count { p -> Candidates.testKeys(type).any { p.code(it) != null } }
            assertEquals("$type: todo perfil testável aparece uma vez", testable, sizes.sum())
            assertTrue("$type: gravações iguais se juntam", candidates.size < testable)
        }
    }

    @Test
    fun `gravacao bruta da mesma tecla entra no mesmo candidato`() {
        val a = tv("A", Key.POWER to nec(8))
        val b = tv("B", Key.POWER to recorded(nec(8)))
        val c = tv("C", Key.POWER to nec(9))
        val candidates = Candidates.of(listOf(b, a, c))
        assertEquals(2, candidates.size)
        assertEquals(listOf(b, a), candidates[0].profiles)
        assertEquals("fica o código por protocolo", nec(8), candidates[0].code)
    }

    @Test
    fun `gravacoes de rc5 com o bit de alternancia entram no candidato do codigo, em qualquer ordem`() {
        val code = IrCode.Parsed(IrProtocol.RC5, 0, 0x0C)
        fun raw(model: String, toggle: Boolean) = IrEncoder.encode(code, toggle).let {
            tv(model, Key.POWER to IrCode.Raw(it.carrierHz, it.pattern))
        }
        val profiles = listOf(raw("A", toggle = false), raw("B", toggle = true), tv("C", Key.POWER to code))
        for (order in listOf(profiles, profiles.reversed())) {
            assertEquals(listOf(code), Candidates.of(order).map { it.code })
            assertEquals(3, Candidates.of(order).single().profiles.size)
        }
    }

    @Test
    fun `perfil sem ligar e testado pela tecla seguinte e perfil sem tecla de teste fica de fora`() {
        val soMudo = tv("A", Key.MUTE to nec(1))
        val soMenu = tv("B", Key.MENU to nec(2))
        val candidates = Candidates.of(listOf(soMudo, soMenu))
        assertEquals(listOf(Key.MUTE), candidates.map { it.key })
        assertTrue(Candidates.of(emptyList()).isEmpty())
    }

    @Test
    fun `perfis com o mesmo ligar e volume diferente pedem mais uma tecla`() {
        val a = tv("A", Key.POWER to nec(8), Key.VOL_UP to nec(2))
        val b = tv("B", Key.POWER to nec(8), Key.VOL_UP to nec(3))
        val c = tv("C", Key.POWER to nec(8), Key.VOL_UP to nec(3))
        val semVolume = tv("D", Key.POWER to nec(8))
        val options = Candidates.refine(listOf(a, b, c, semVolume), asked = emptySet())!!
        assertEquals(listOf(Key.VOL_UP, Key.VOL_UP), options.map { it.key })
        assertEquals(listOf(nec(3), nec(2)), options.map { it.code })
        assertEquals("quem não tem a tecla segue nos dois", listOf(b, c, semVolume), options[0].profiles)
        assertEquals(listOf(a, semVolume), options[1].profiles)
    }

    @Test
    fun `sem divergencia ou com a tecla ja perguntada nao ha mais pergunta`() {
        val a = tv("A", Key.POWER to nec(8), Key.VOL_UP to nec(2))
        val b = tv("B", Key.POWER to nec(8), Key.VOL_UP to nec(3))
        assertNull(Candidates.refine(listOf(a, a.copy(model = "A2")), asked = emptySet()))
        assertNull(Candidates.refine(listOf(a, b), asked = setOf(Key.VOL_UP)))
        assertNull(Candidates.refine(emptyList(), asked = emptySet()))
    }

    @Test
    fun `juntar perfis une as teclas e a maioria decide onde discordam`() {
        val extra = nec(0x40)
        val a = tv("A", Key.POWER to nec(8), Key.MUTE to nec(5))
        val b = tv("B", Key.POWER to nec(8), Key.MUTE to nec(6), null to extra, names = mapOf(extra to "Netflix"))
        val c = tv("C", Key.POWER to nec(8), Key.MUTE to nec(6), Key.MENU to nec(7), null to extra, names = mapOf(extra to "NETFLIX"))
        val merged = Candidates.merge(listOf(a, b, c))
        assertEquals("A", merged.model)
        assertEquals(listOf(Key.POWER, Key.MUTE, null, Key.MENU), merged.keys.map { it.key })
        assertEquals(nec(6), merged.code(Key.MUTE))
        assertEquals("tecla sem id se junta pelo nome", listOf("Netflix"), merged.keys.filter { it.key == null }.map { it.name })
        assertEquals(a, Candidates.merge(listOf(a)))
    }

    @Test
    fun `juntar perfis nao perde tecla sem id que tem mais de um codigo`() {
        val hub1 = nec(0x41)
        val hub2 = nec(0x42)
        val hub = mapOf<IrCode, String>(hub1 to "smart_hub", hub2 to "Smart_Hub")
        val a = tv("A", Key.POWER to nec(8), null to hub1, null to hub2, names = hub)
        val b = tv("B", Key.POWER to nec(8), null to hub2, names = hub)
        val c = tv("C", Key.POWER to nec(8), null to hub2, names = hub)
        assertEquals(listOf(nec(8), hub2, hub1), Candidates.merge(listOf(a, b, c)).keys.map { it.code })
    }
}
