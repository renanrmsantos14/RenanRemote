package br.renan.renanremote.catalog

import br.renan.renanremote.ir.IrCode
import br.renan.renanremote.ir.IrEncoder
import br.renan.renanremote.ir.IrMatch
import br.renan.renanremote.ir.IrProtocol
import java.io.File
import java.io.StringReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Confere o asset de verdade, o mesmo que vai dentro do app. */
class CatalogTest {
    private val catalog: Map<DeviceType, List<Profile>> by lazy {
        DeviceType.entries.associateWith(::readCatalog)
    }

    private fun rawKeys(type: DeviceType): List<List<String>> =
        File(catalogFolder, type.fileName).readLines().map { it.split('\t') }.filter { it[0] == "K" }

    @Test
    fun `todo codigo e todo id do asset sao validos`() {
        val ids = Key.entries.map { it.name }.toSet()
        for (type in DeviceType.entries) {
            for (fields in rawKeys(type)) {
                assertEquals("$type $fields", 4, fields.size)
                assertTrue("$type: id ${fields[1]}", fields[1].isEmpty() || fields[1] in ids)
                assertNotNull("$type: $fields", IrCode.parse(fields[3]))
            }
        }
    }

    @Test
    fun `todo sinal do asset cabe numa transmissao do android`() {
        for ((type, profiles) in catalog) {
            for (profile in profiles) {
                for (key in profile.keys) {
                    val micros = IrEncoder.encode(key.code).pattern.sumOf { it.toLong() }
                    assertTrue("$type ${profile.source} ${key.name}: $micros µs", micros <= 2_000_000)
                }
            }
        }
    }

    @Test
    fun `nenhum perfil vazio nem com id repetido`() {
        for ((type, profiles) in catalog) {
            for (profile in profiles) {
                val ids = profile.keys.mapNotNull { it.key }
                assertTrue("$type ${profile.source}", profile.keys.isNotEmpty())
                assertEquals("$type ${profile.source}", ids.toSet().size, ids.size)
            }
        }
    }

    @Test
    fun `perfis, marcas e teclas batem com o indice`() {
        val index = File(catalogFolder, "indice.txt").readLines()
            .filterNot { it.startsWith("#") || it.startsWith("commit") }
            .map { it.split('\t') }
            .associate { it[0] to it.drop(1).map(String::toInt) }

        assertEquals(DeviceType.entries.size, index.size)
        for ((type, profiles) in catalog) {
            val brands = CatalogReader.brands(profiles)
            val counts = listOf(brands.size, profiles.size, profiles.sumOf { it.keys.size })
            assertEquals(type.name, index[type.fileName.removeSuffix(".txt")], counts)
            assertTrue("$type: ${brands.size} marcas", brands.size >= 20)
            assertEquals(
                "$type: marcas que só diferem em maiúsculas",
                brands.size,
                brands.map { it.name.lowercase() }.toSet().size,
            )
        }
    }

    @Test
    fun `tv samsung tem o ligar conhecido`() {
        val power = IrCode.Parsed(IrProtocol.SAMSUNG32, 7, 2)
        val samsung = catalog.getValue(DeviceType.TV).filter { it.brand == "Samsung" }

        assertTrue(samsung.any { it.code(Key.POWER) == power })
        assertEquals("P Samsung32 7 2", power.toText())
    }

    @Test
    fun `ar komeco tem desligar, frio e calor grau a grau e os tres modos sem grau`() {
        val komeco = catalog.getValue(DeviceType.AC).single { it.brand == "Komeco" }
        val ids = komeco.keys.map { it.key?.name }

        val degrees = (17..30).flatMap { listOf("COOL_$it", "HEAT_$it") }
        assertEquals((listOf("OFF", "DRY", "FAN", "AUTO") + degrees).toSet(), ids.toSet())
    }

    @Test
    fun `ar komeco manda o mesmo sinal de um controle gravado por outra base`() {
        // A tabela do Komeco (SmartIR) e a gravação do Timberk (Flipper-IRDB) são o mesmo protocolo, o do Midea.
        val ac = catalog.getValue(DeviceType.AC)
        val komeco = ac.single { it.brand == "Komeco" }
        val recorded = ac.single { it.source == "ACs/Timberk/Timberk_RG05D4-BGE.ir" }

        for (key in listOf(Key.OFF, Key.COOL_17, Key.COOL_23, Key.HEAT_23, Key.HEAT_30, Key.FAN)) {
            val ours = IrEncoder.encode(komeco.code(key)!!)
            val theirs = IrEncoder.encode(recorded.code(key)!!)
            assertTrue("$key", IrMatch.same(ours, theirs))
        }
        assertFalse(IrMatch.same(IrEncoder.encode(komeco.code(Key.COOL_17)!!), IrEncoder.encode(komeco.code(Key.COOL_18)!!)))
    }

    @Test
    fun `marcas comuns de tv tem ligar, volume e mudo`() {
        val needed = listOf(Key.POWER, Key.VOL_UP, Key.MUTE)
        for (brand in listOf("LG", "Sony", "Philips", "TCL")) {
            val found = catalog.getValue(DeviceType.TV)
                .filter { it.brand.equals(brand, ignoreCase = true) }
                .any { profile -> needed.all { profile.code(it) != null } }
            assertTrue(brand, found)
        }
    }

    @Test
    fun `leitor ignora o que nao conhece`() {
        val text = listOf(
            "# comentário",
            "K\tPOWER\tsem perfil\tP NEC 1 2",
            "P\tMarca\tModelo\tTVs/Marca/Modelo.ir",
            "X\tregistro futuro",
            "",
            "K\tPOWER\tPower\tP NEC 1 2\tcampo futuro",
            "K\tTECLA_FUTURA\tNova\tP NEC 1 3",
            "K\t\tOutra\tP Futuro 1 4",
            "P\tMarca\tSem teclas\tTVs/Marca/Vazio.ir",
        ).joinToString("\n")

        val profile = CatalogReader.read(DeviceType.TV, StringReader(text)).single()

        assertEquals("Modelo", profile.model)
        assertEquals(listOf(Key.POWER, null), profile.keys.map { it.key })
        assertEquals(IrCode.Parsed(IrProtocol.NEC, 1, 2), profile.code(Key.POWER))
        assertNull(profile.code(Key.MUTE))
    }

    @Test
    fun `arquivo vazio da lista vazia`() {
        assertEquals(emptyList<Profile>(), CatalogReader.read(DeviceType.TV, StringReader("")))
    }

    @Test
    fun `marcas saem em ordem sem diferenciar maiusculas`() {
        val profiles = listOf("beta", "Alfa", "beta", "Gama").map {
            Profile(DeviceType.TV, it, "m", "s", emptyList())
        }

        assertEquals(
            listOf(Brand("Alfa", 1), Brand("beta", 2), Brand("Gama", 1)),
            CatalogReader.brands(profiles),
        )
    }
}
