package br.renan.renanremote.ui.add

import br.renan.renanremote.catalog.Candidates
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.devices.Driver
import br.renan.renanremote.ir.AcModel
import br.renan.renanremote.ir.FakeEmitter
import br.renan.renanremote.ir.IrCode
import br.renan.renanremote.ir.IrProtocol
import br.renan.renanremote.ui.profiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AddDeviceStateTest {
    private val emitter = FakeEmitter()
    private val state = AddDeviceState(emitter) { "id" }
    private val tvs by lazy { profiles(DeviceType.TV) }
    private val samsungPower = IrCode.Parsed(IrProtocol.SAMSUNG32, 7, 2)

    private val test get() = state.step as Step.Test
    private val name get() = state.step as Step.Name

    private fun samsung() {
        state.pickType(DeviceType.TV)
        state.pickBrand("Samsung", tvs)
    }

    private fun pressYes() {
        state.press()
        state.yes()
    }

    private fun pressNo() {
        state.press()
        state.no()
    }

    @Test
    fun samsungComecaPeloCodigoMaisComumENaoAvanca() {
        samsung()
        state.press()
        assertEquals(listOf<IrCode>(samsungPower), emitter.pressed)
        assertEquals(0 to 6, test.index to test.trials.size)
        state.no()
        assertEquals(1, test.index)
        state.press()
        assertNotEquals(samsungPower, emitter.pressed.last())
    }

    @Test
    fun simPedeDesempateEOAparelhoSaiCompleto() {
        samsung()
        pressYes()
        assertTrue(test.confirmed!!.size > 1)
        assertEquals(0, test.index)
        var questions = 0
        while (state.step is Step.Test) {
            pressYes()
            questions++
        }
        assertTrue("perguntas: $questions", questions in 1..3)
        val device = state.save()!!
        val remote = device.driver as Driver.Keys
        assertEquals(samsungPower, remote.code(Key.POWER))
        assertTrue("teclas: ${remote.keys.size}", remote.keys.size > 30)
        assertEquals(DeviceType.TV to "Samsung", device.type to device.brand)
        assertEquals("TV Samsung", device.name)
        assertEquals("id", device.id)
        assertNull("o segundo toque em Salvar não duplica", state.save())
    }

    @Test
    fun desempateSemRespostaSegueComOsControlesQueJaHavia() {
        samsung()
        pressYes()
        val before = test.confirmed!!
        val firstKey = test.trial.key
        repeat(test.trials.size) { pressNo() }
        val next = state.step
        if (next is Step.Test) {
            assertEquals(before, next.confirmed)
            assertNotEquals(firstKey, next.trial.key)
        }
        var rounds = 1
        while (state.step is Step.Test) {
            rounds++
            repeat(test.trials.size) { pressNo() }
        }
        assertTrue("no máximo 3 teclas: $rounds", rounds <= 3)
        assertEquals(before.first().model, name.model)
    }

    @Test
    fun marcaDeUmCandidatoSoVaiDiretoAoNome() {
        val brand = tvs.groupBy { it.brand }.entries.first { (_, list) -> list.size == 1 && Candidates.of(list).size == 1 }.key
        state.pickType(DeviceType.TV)
        state.pickBrand(brand, tvs)
        assertEquals(1, test.trials.size)
        pressYes()
        assertEquals(brand, name.brand)
    }

    @Test
    fun buscaAutomaticaPercorreTodosOsCodigosDeTv() {
        state.pickType(DeviceType.TV)
        state.searchAll(tvs)
        val expected = Candidates.of(tvs).map { it.code }
        assertEquals(97, expected.size)
        repeat(97) { pressNo() }
        assertEquals(expected, emitter.pressed)
        assertTrue(state.step is Step.NoneFound)
        state.retry()
        assertEquals(0, test.index)
        assertTrue(state.back())
        assertTrue(state.step is Step.PickBrand)
    }

    @Test
    fun naBuscaAutomaticaAMarcaVemDoControleConfirmado() {
        state.pickType(DeviceType.TV)
        state.searchAll(tvs)
        pressYes()
        val brand = test.confirmed!!.first().brand
        // Sem resposta no desempate, os controles confirmados continuam os mesmos.
        while (state.step is Step.Test) pressNo()
        assertEquals(brand, name.brand)
        assertEquals("TV $brand", name.name)
    }

    @Test
    fun deNenhumFuncionouDaMarcaProcuraEmTodas() {
        samsung()
        repeat(6) { pressNo() }
        state.searchAll(tvs)
        assertNull(test.brand)
        assertEquals(97, test.trials.size)
    }

    @Test
    fun consulModeloBSalvaOEstadoLigado() {
        state.pickType(DeviceType.AC)
        state.pickBrand(CONSUL, emptyList())
        assertEquals(2, test.trials.size)
        assertEquals("o A inverte: com o ar desligado antes, o sim deixa o estado certo", Key.POWER_ON, test.trial.key)
        pressNo()
        assertEquals("o B só liga", Key.POWER_ON, test.trial.key)
        state.press()
        assertEquals(AcModel.B, emitter.states.last().first.model)
        assertTrue(emitter.states.last().first.power)
        state.yes()
        val device = state.save()!!
        val consul = (device.driver as Driver.Consul).state
        assertEquals(AcModel.B, consul.model)
        assertTrue(consul.power)
        assertEquals(listOf("Ar Consul", "Consul", "Modelo B"), listOf(device.name, device.brand, device.model))
    }

    private fun komeco() {
        state.pickType(DeviceType.AC)
        state.pickBrand("Komeco", profiles(DeviceType.AC))
    }

    @Test
    fun arKomecoTestaPrimeiroOControleZhJt03ESalvaDe16A32() {
        komeco()
        assertEquals(3, test.trials.size)
        assertEquals("o perfil não tem ligar: o teste é desligar, com o ar ligado", Key.OFF, test.trial.key)
        pressYes()
        val device = state.save()!!
        assertEquals("Controle ZH/JT-03", device.model)
        val keys = device.driver as Driver.Keys
        assertEquals(emitter.pressed.single(), keys.code(Key.OFF))
        for (key in listOf(Key.COOL_16, Key.COOL_32, Key.HEAT_16, Key.HEAT_32, Key.DRY, Key.FAN, Key.AUTO)) {
            assertNotNull("$key", keys.code(key))
        }
    }

    @Test
    fun naBuscaAutomaticaOControleRepetidoEmOutraMarcaContaUmaVez() {
        val acs = profiles(DeviceType.AC)
        assertEquals("o catálogo repete esse controle em Chigo e Komeco", 2, acs.count { it.model == "Chigo CS-21H3A-B155AF" })
        state.pickType(DeviceType.AC)
        state.searchAll(acs)
        val sources = test.trials.flatMap { (it as Trial.Catalog).candidate.profiles }.map { it.source }
        assertEquals(sources.distinct(), sources)
    }

    @Test
    fun arKomecoQueNaoObedeceAoPrimeiroCodigoTestaOsOutrosDois() {
        komeco()
        pressNo()
        state.press()
        assertEquals("Chigo CS-21H3A-B155AF", (test.trial as Trial.Catalog).candidate.profiles.single().model)
        state.no()
        pressYes()
        val device = state.save()!!
        assertEquals("SmartIR 2620", device.model)
        val keys = device.driver as Driver.Keys
        assertEquals(emitter.pressed.last(), keys.code(Key.OFF))
        assertEquals("três sinais diferentes", 3, emitter.pressed.map { it.toText() }.toSet().size)
        assertNotNull(keys.code(Key.COOL_17))
        assertNull("a tabela desse controle começa em 17", keys.code(Key.COOL_16))
    }

    @Test
    fun voltarRecuaUmPassoSemPerderAEscolha() {
        assertFalse(state.back())
        state.pickType(DeviceType.TV)
        state.search("sam")
        state.pickBrand("Samsung", tvs)
        pressNo()
        pressYes()
        assertTrue(state.back())
        assertNull(test.confirmed)
        assertEquals(1 to true, test.index to test.sent)
        assertTrue(state.back())
        assertEquals(Step.PickBrand(DeviceType.TV, "sam"), state.step)
        assertTrue(state.back())
        assertEquals(Step.PickType, state.step)
        assertFalse(state.back())
    }

    @Test
    fun respostaSemEnvioNaoContaEToqueRepetidoEnviaDeNovo() {
        samsung()
        state.no()
        state.yes()
        assertEquals(0, test.index)
        repeat(3) { state.press() }
        assertEquals(3, emitter.pressed.size)
        // Resposta dupla muito rápida: a segunda não pula um código que nem foi enviado.
        state.no()
        state.no()
        assertEquals(1, test.index)
        state.previous()
        assertEquals(0 to false, test.index to test.sent)
    }

    @Test
    fun semEmissorNadaEEnviadoNemRespondido() {
        val off = FakeEmitter(available = false)
        val state = AddDeviceState(off)
        state.pickType(DeviceType.TV)
        state.pickBrand("Samsung", tvs)
        state.press()
        state.yes()
        state.no()
        val step = state.step as Step.Test
        assertFalse(step.sent)
        assertEquals(0, step.index)
        assertTrue(off.pressed.isEmpty())
    }

    @Test
    fun tipoSemPerfilCaiEmNenhumFuncionou() {
        state.pickType(DeviceType.FAN)
        state.searchAll(emptyList())
        assertTrue(state.step is Step.NoneFound)
    }

    @Test
    fun aInstrucaoPedeOEstadoCertoDoAparelho() {
        assertEquals("Deixe a luz apagada, aponte e toque", instruction(DeviceType.LIGHT, Key.ON))
        assertEquals("A luz acendeu?", question(DeviceType.LIGHT, Key.ON))
        assertEquals("Deixe a TV desligada, aponte e toque", instruction(DeviceType.TV, Key.POWER_ON))
        assertEquals("Deixe o ventilador ligado, aponte e toque", instruction(DeviceType.FAN, Key.POWER_OFF))
        assertEquals("A TV ligou ou desligou?", question(DeviceType.TV, Key.POWER))
        assertEquals("O volume do som aumentou?", question(DeviceType.AUDIO, Key.VOL_UP))
        // O teste de ligar pode ter desligado a TV; desligada, ela não responde ao desempate.
        assertEquals("Com a TV ligada, teste Canal +", tiebreakInstruction(DeviceType.TV, Key.CH_UP))
    }
}
