package br.renan.renanremote.ui.kit

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.renan.renanremote.R
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.ui.printPath
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteType
import br.renan.renanremote.ui.theme.RenanRemoteTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Galeria das peças do tema novo, em `app/build/prints/kit-*.png`. Só dados fictícios. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w393dp-h873dp-xxhdpi")
class KitScreenshotTest {
    private fun shot(name: String, gap: Dp = 12.dp, content: @Composable ColumnScope.() -> Unit) {
        captureRoboImage(printPath("kit-$name")) {
            RenanRemoteTheme {
                Column(
                    Modifier.fillMaxSize().background(RemotePalette.Background).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(gap),
                    content = content,
                )
            }
        }
    }

    @Composable
    private fun Label(text: String) {
        Text(text.uppercase(), style = RemoteType.MonoLabel, color = RemotePalette.TextSecondary)
    }

    @Composable
    private fun Keys(content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }

    @Test
    fun teclas() = shot("teclas") {
        for ((label, pressed, enabled) in listOf(
            Triple("Normal", false, true),
            Triple("Apertada", true, true),
            Triple("Desligada: o controle não tem", false, false),
        )) {
            Label(label)
            Keys {
                for (tone in listOf(KeyTone.Normal, KeyTone.Raised, KeyTone.Accent, KeyTone.Danger)) {
                    KeyFace(pressed, Modifier.weight(1f).height(54.dp), enabled, tone) {
                        KeyIcon(if (tone == KeyTone.Danger) RemoteIcons.Power else RemoteIcons.Home)
                    }
                }
            }
            Keys {
                for (tone in listOf(KeyTone.Normal, KeyTone.Accent, KeyTone.Danger)) {
                    KeyFace(pressed, Modifier.size(60.dp), enabled, tone, CircleShape) {
                        KeyIcon(if (tone == KeyTone.Danger) RemoteIcons.Power else RemoteIcons.Mute)
                    }
                }
                KeyFace(pressed, Modifier.weight(1f).height(54.dp), enabled) { KeyText("123", RemoteType.MonoKey) }
            }
        }
        Label("Rótulo comprido")
        Keys {
            LabelKey("Modo de imagem cinema", {}, Modifier.weight(1f))
            LabelKey("Fonte de entrada HDMI", {}, Modifier.weight(1f))
            LabelKey("Info", {}, Modifier.width(80.dp))
        }
        Label("Com legenda")
        Keys {
            CaptionKey(RemoteIcons.Swing, "Oscilar", {}, Modifier.weight(1f))
            CaptionKey(RemoteIcons.Bolt, "Turbo", {}, Modifier.weight(1f))
            CaptionKey(RemoteIcons.Moon, "Sono", {}, Modifier.weight(1f))
            CaptionKey(RemoteIcons.Timer, "Timer", {}, Modifier.weight(1f), enabled = false)
        }
    }

    @Test
    fun icones() = shot("icones", gap = 16.dp) {
        with(RemoteIcons) {
            listOf(
                Power, Mute, Source, Back, Home, Menu, PlayPause, Rewind, Forward, More, Plus, Minus,
                Up, Down, Left, Right, Settings, Trash, Edit, Bluetooth, Swing, Timer, Brightness, Moon,
                Bolt, Snow, Drop, Check, Close, Tv, Ac, Soundbar, StreamingBox, Projector, Fan, Bulb,
            )
        }.chunked(6).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                row.forEach { androidx.compose.material3.Icon(it, null, Modifier.size(40.dp)) }
            }
        }
    }

    /** O ícone como o launcher mostra: só os 72 dp do meio das camadas de 108 dp, recortados na forma. */
    @Composable
    private fun AppIcon(size: Dp, shape: Shape, tint: Color? = null) {
        val layers = if (tint == null) {
            listOf(R.drawable.ic_launcher_tile, R.drawable.ic_launcher_foreground)
        } else {
            listOf(R.drawable.ic_launcher_monochrome)
        }
        val filter = tint?.let { ColorFilter.tint(it) }
        // O fundo claro só aparece no temático; no colorido, o ic_launcher_tile cobre tudo.
        Box(Modifier.size(size).clip(shape).background(Color(0xFFCFE8D8)), contentAlignment = Alignment.Center) {
            layers.forEach {
                Image(painterResource(it), null, Modifier.requiredSize(size * 1.5f), colorFilter = filter)
            }
        }
    }

    @Test
    fun iconeDoApp() = shot("icone-do-app", gap = 14.dp) {
        val squircle = RoundedCornerShape(27)
        Label("Tela inicial")
        for (wallpaper in listOf(Color(0xFF1B263B), Color(0xFFE9E4DA))) {
            Row(
                Modifier.fillMaxWidth().clip(RemoteShapes.Card).background(wallpaper).padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppIcon(96.dp, squircle)
                AppIcon(56.dp, squircle)
                AppIcon(56.dp, CircleShape)
                AppIcon(40.dp, squircle)
            }
        }
        Label("Ícone temático")
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            AppIcon(56.dp, squircle, tint = Color(0xFF12372A))
            AppIcon(56.dp, CircleShape, tint = Color(0xFF12372A))
        }
    }

    @Test
    fun direcional() = shot("direcional") {
        Keys {
            Spacer(Modifier.weight(1f))
            CircleKey(RemoteIcons.Source, "Entrada", {})
            PowerKey({})
            CircleKey(RemoteIcons.Mute, "Mudo", {})
            Spacer(Modifier.weight(1f))
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DPad(onKey = {}) }
        Label("Cima apertada, esquerda e direita desligadas")
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            DPadFace(pressed = DPadKey.Up, enabled = setOf(DPadKey.Up, DPadKey.Down, DPadKey.Ok))
        }
    }

    @Test
    fun balancins() = shot("balancins") {
        Keys {
            IconKey(RemoteIcons.Back, "Voltar", {}, Modifier.weight(1f))
            IconKey(RemoteIcons.Home, "Início", {}, Modifier.weight(1f))
            IconKey(RemoteIcons.Menu, "Menu", {}, Modifier.weight(1f))
            LabelKey("123", {}, Modifier.weight(1f), mono = true)
        }
        Keys {
            Rocker("Volume", {}, {}, Modifier.weight(1f), RockerOrientation.Horizontal)
            Rocker(
                "Canal", {}, {}, Modifier.weight(1f), RockerOrientation.Horizontal,
                increaseIcon = RemoteIcons.Up, decreaseIcon = RemoteIcons.Down,
            )
        }
        Keys {
            IconKey(RemoteIcons.Rewind, "Voltar vídeo", {}, Modifier.weight(1f))
            IconKey(RemoteIcons.PlayPause, "Reproduzir ou pausar", {}, Modifier.weight(1f))
            IconKey(RemoteIcons.Forward, "Avançar vídeo", {}, Modifier.weight(1f))
            IconKey(RemoteIcons.More, "Mais teclas", {}, Modifier.weight(1f))
        }
        Label("Vertical: normal, mais apertado, desligado")
        Keys {
            Spacer(Modifier.weight(1f))
            Rocker("Volume", {}, {})
            RockerFace("Canal", increaseIcon = RemoteIcons.Up, decreaseIcon = RemoteIcons.Down, increasePressed = true)
            RockerFace("Temp.", enabled = false)
            Spacer(Modifier.weight(1f))
        }
    }

    @Test
    fun chips() = shot("chips") {
        Label("Modo")
        Keys {
            for (mode in listOf("Frio", "Calor", "Ventilar", "Seco")) {
                ChoiceChip(mode, mode == "Frio", {}, Modifier.weight(1f))
            }
        }
        Label("Vários")
        Keys {
            ChoiceChip("Sala", true, {}, Modifier.weight(1f), multiple = true)
            ChoiceChip("Quarto", true, {}, Modifier.weight(1f), multiple = true)
            ChoiceChip("Cozinha", false, {}, Modifier.weight(1f), multiple = true)
        }
        Label("Apertado e desligado")
        Keys {
            ChoiceChipFace("Calor", false, Modifier.weight(1f), pressed = true)
            ChoiceChipFace("Frio", true, Modifier.weight(1f), pressed = true)
            ChoiceChipFace("Seco", false, Modifier.weight(1f), enabled = false)
        }
        Label("Etapas")
        Keys {
            StepChip("TV", StepState.Done)
            StepChip("Samsung", StepState.Done)
            StepChip("Teste", StepState.Current)
            StepChip("Nome", StepState.Upcoming)
        }
    }

    @Test
    fun assistente() = shot("assistente", gap = 4.dp) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleKey(RemoteIcons.Left, "Voltar", {}, diameter = 48.dp)
            Spacer(Modifier.weight(1f))
            StepChip("TV", StepState.Done)
            StepChip("Samsung", StepState.Done)
            StepChip("Teste", StepState.Current)
        }
        DeviceArt(DeviceType.TV, Modifier.fillMaxWidth().height(160.dp).clip(RemoteShapes.Card), on = false)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            SignalWaves(Modifier.size(110.dp, 90.dp), animate = false)
        }
        Box(Modifier.fillMaxWidth().height(210.dp), contentAlignment = Alignment.Center) {
            HeroKey("Enviar Ligar", {}, pulsing = false)
        }
    }

    private val names = listOf("TV", "Ar", "Som", "Decodificador", "Projetor", "Ventilador", "Luz")

    private fun scenes(name: String, on: Boolean) = shot("ilustracoes-$name", gap = 8.dp) {
        DeviceType.entries.chunked(2).forEach { pair ->
            Keys {
                pair.forEach { type ->
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        DeviceArt(
                            type,
                            Modifier.fillMaxWidth().height(112.dp).clip(RemoteShapes.Key),
                            on = on,
                            animate = false,
                        )
                        Label(names[type.ordinal])
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Label("Miniaturas")
        for (row in DeviceType.entries.chunked(4)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { type ->
                    DeviceArt(
                        type,
                        Modifier.size(64.dp).clip(RemoteShapes.Thumb),
                        size = ArtSize.Thumb,
                        on = on,
                        animate = false,
                    )
                }
            }
        }
    }

    @Test
    fun ilustracoes() = scenes("ligadas", on = true)

    @Test
    fun ilustracoesDesligadas() = scenes("desligadas", on = false)

    private fun rooms(name: String, types: List<DeviceType>) = shot("salas-$name", gap = 8.dp) {
        types.forEach { type ->
            DeviceArt(type, Modifier.fillMaxWidth().height(268.dp).clip(RemoteShapes.Card), animate = false)
        }
    }

    @Test
    fun salas1() = rooms("1", listOf(DeviceType.TV, DeviceType.AUDIO, DeviceType.SET_TOP_BOX))

    @Test
    fun salas2() = rooms("2", listOf(DeviceType.PROJECTOR, DeviceType.FAN, DeviceType.LIGHT))

    @Test
    fun arTela() = shot("ar-cena") {
        DeviceArt(DeviceType.AC, Modifier.fillMaxWidth().height(398.dp).clip(RemoteShapes.Card), animate = false)
    }

    @Test
    fun envio() = shot("envio", gap = 22.dp) {
        Label("Acabou de enviar")
        DeviceHeaderFace(DeviceType.TV, "TV Samsung 75″", "Sala · Samsung", "Volume +", 1f, onBack = {})
        Label("Em repouso")
        DeviceHeaderFace(DeviceType.AC, "Ar Consul", "Quarto · ligado", "23 °C", 0.35f, onBack = {})
        Label("Nome e comando compridos")
        DeviceHeaderFace(
            DeviceType.PROJECTOR, "Projetor do escritório dos fundos", "Escritório · Epson",
            "Fonte de entrada HDMI", 1f, onBack = {},
        )
        Label("Sem emissor")
        DeviceHeaderFace(DeviceType.AUDIO, "Soundbar", "Sala · JBL", null, 0.35f, hasEmitter = false, onBack = {})
    }

    /** O Início do protótipo montado com as peças, para comparar lado a lado. */
    @Composable
    private fun ColumnScope.home(featuredPower: Boolean = true) {
        Row(
            Modifier.fillMaxWidth().height(46.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text("Todos", style = RemoteType.Display, maxLines = 1)
            Text("Sala", style = RemoteType.Ok, color = RemotePalette.TextSecondary, maxLines = 1)
            Text("Quarto", style = RemoteType.Ok, color = RemotePalette.TextSecondary, maxLines = 1)
            Spacer(Modifier.weight(1f))
            CircleKey(RemoteIcons.Plus, "Adicionar aparelho", {}, diameter = 48.dp, iconTint = RemotePalette.Accent)
        }
        DeviceCard(
            DeviceType.TV, "TV Samsung 75″", "Sala · Samsung", {},
            Modifier.weight(1f), featured = true, artHeight = Dp.Unspecified,
            onPower = if (featuredPower) ({}) else null,
        )
        Keys {
            DeviceCard(DeviceType.AC, "Ar Consul", "Quarto · Frio", {}, Modifier.weight(1f), reading = "23°")
            DeviceCard(DeviceType.AUDIO, "Soundbar", "Sala · JBL", {}, Modifier.weight(1f))
        }
        Keys {
            DeviceCard(DeviceType.TV, "TV do quarto", "Quarto · LG", {}, Modifier.weight(1f), on = false)
            AddDeviceCard({}, Modifier.weight(1f).height(160.dp))
        }
    }

    @Test
    fun cartoes() = shot("cartoes", gap = 14.dp) { home() }

    @Test
    fun cartoesComLigaDesliga() = shot("cartoes-liga", gap = 14.dp) {
        Keys {
            DeviceCard(DeviceType.AC, "Ar Consul", "Quarto", {}, Modifier.weight(1f), reading = "23°", onPower = {})
            DeviceCard(DeviceType.AUDIO, "Soundbar", "Sala · JBL", {}, Modifier.weight(1f), onPower = {})
        }
        Keys {
            DeviceCard(DeviceType.TV, "TV do quarto", "Quarto · LG", {}, Modifier.weight(1f), on = false, onPower = {})
            DeviceCard(
                DeviceType.LIGHT, "Luminária da sala de jantar", "Sala de jantar · Intral", {},
                Modifier.weight(1f), onPower = {},
            )
        }
        DeviceCard(DeviceType.AC, "Ar Consul", "Quarto · Frio", {}, featured = true, reading = "23°", onPower = {})
    }

    @Test
    fun fonteGrande() {
        RuntimeEnvironment.setFontScale(1.3f)
        shot("fonte-grande", gap = 10.dp) {
            DeviceHeaderFace(DeviceType.TV, "TV Samsung 75″", "Sala · Samsung", "Volume +", 1f, onBack = {})
            Keys {
                for (mode in listOf("Frio", "Calor", "Ventilar", "Seco")) {
                    ChoiceChip(mode, mode == "Frio", {}, Modifier.weight(1f))
                }
            }
            Keys {
                Rocker("Volume", {}, {}, Modifier.weight(1f), RockerOrientation.Horizontal)
                Rocker("Canal", {}, {}, Modifier.weight(1f), RockerOrientation.Horizontal)
            }
            Keys {
                CaptionKey(RemoteIcons.Swing, "Oscilar", {}, Modifier.weight(1f))
                CaptionKey(RemoteIcons.Bolt, "Turbo", {}, Modifier.weight(1f))
                CaptionKey(RemoteIcons.Moon, "Sono", {}, Modifier.weight(1f))
                CaptionKey(RemoteIcons.Timer, "Timer", {}, Modifier.weight(1f))
            }
            Keys {
                StepChip("TV", StepState.Done)
                StepChip("Samsung", StepState.Done)
                StepChip("Teste", StepState.Current)
            }
            Keys {
                DeviceCard(
                    DeviceType.AC, "Ar Consul", "Quarto · Frio", {}, Modifier.weight(1f),
                    reading = "23°", onPower = {},
                )
                DeviceCard(DeviceType.TV, "TV do quarto", "Quarto · LG", {}, Modifier.weight(1f), onPower = {})
            }
            NoEmitterNotice()
        }
    }

    @Test
    @Config(qualifiers = "w320dp-h693dp-xxhdpi")
    fun estreita() = shot("320", gap = 10.dp) {
        DeviceHeaderFace(DeviceType.TV, "TV Samsung 75″", "Sala · Samsung", "Volume +", 1f, onBack = {})
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DPad(onKey = {}) }
        Keys {
            Rocker("Volume", {}, {}, Modifier.weight(1f), RockerOrientation.Horizontal)
            Rocker("Canal", {}, {}, Modifier.weight(1f), RockerOrientation.Horizontal)
        }
        Keys {
            for (mode in listOf("Frio", "Calor", "Ventilar", "Seco")) {
                ChoiceChip(mode, mode == "Frio", {}, Modifier.weight(1f))
            }
        }
        Keys {
            DeviceCard(
                DeviceType.AC, "Ar Consul", "Quarto · Frio", {}, Modifier.weight(1f),
                reading = "23°", onPower = {},
            )
            DeviceCard(DeviceType.AUDIO, "Soundbar", "Sala · JBL", {}, Modifier.weight(1f), onPower = {})
        }
    }
}
