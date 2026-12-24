package br.renan.renanremote.ui.add

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Key
import br.renan.renanremote.ui.kit.Art
import br.renan.renanremote.ui.kit.DeviceArt
import br.renan.renanremote.ui.kit.HeroKey
import br.renan.renanremote.ui.kit.KeyIcon
import br.renan.renanremote.ui.kit.KeyText
import br.renan.renanremote.ui.kit.KeyTone
import br.renan.renanremote.ui.kit.LabelKey
import br.renan.renanremote.ui.kit.NoEmitterNotice
import br.renan.renanremote.ui.kit.RemoteIcons
import br.renan.renanremote.ui.kit.RemoteKey
import br.renan.renanremote.ui.kit.SignalWaves
import br.renan.renanremote.ui.theme.RemotePalette
import br.renan.renanremote.ui.theme.RemoteShapes
import br.renan.renanremote.ui.theme.RemoteType

/** Até aqui cada código ganha um pedaço da barra; acima disso os pedaços somem de tão finos. */
private const val MAX_SEGMENTS = 24

@Composable
internal fun TestStep(
    step: Step.Test,
    hasEmitter: Boolean,
    onPress: () -> Unit,
    onNo: () -> Unit,
    onYes: () -> Unit,
    onPrevious: () -> Unit,
) {
    val key = step.trial.key
    val tiebreak = step.confirmed != null
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (!hasEmitter) NoEmitterNotice()
        Stage(step, hasEmitter, onPress, Modifier.weight(1f))
        Progress(if (tiebreak) "MAIS UMA TECLA" else "PERFIL TESTADO", step.index, step.trials.size, onPrevious)
        // A pergunta ocupa o lugar desde o começo, para a tecla grande não pular no primeiro toque.
        Column(
            if (step.sent) Modifier else Modifier.drawWithContent {}.clearAndSetSemantics {},
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Title(question(step.type, key), Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LabelKey("Não, próximo", onNo, Modifier.weight(0.85f).height(60.dp), enabled = step.sent)
                RemoteKey(null, onYes, Modifier.weight(1.15f).height(60.dp), KeyTone.Accent, enabled = step.sent) {
                    Row(
                        Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        KeyIcon(RemoteIcons.CheckBold, 18.dp)
                        KeyText("Sim, funcionou")
                    }
                }
            }
        }
    }
}

/** O cartão do teste: ilustração, ondas, tecla grande e a instrução. */
@Composable
private fun Stage(step: Step.Test, hasEmitter: Boolean, onPress: () -> Unit, modifier: Modifier) {
    val key = step.trial.key
    // A ilustração tem fundo próprio: o cartão começa nessa cor e escurece abaixo dela.
    val artColor = artBackground(step.type)
    // A borda vai no contêiner para ficar por cima da ilustração.
    val frame = Modifier.clip(RemoteShapes.Card).border(1.dp, RemotePalette.Border, RemoteShapes.Card)
    BoxWithConstraints(modifier.fillMaxWidth().then(frame)) {
        // Em tela baixa a ilustração encolhe e depois cede lugar; a tecla e a instrução ficam.
        val art = (maxHeight - 300.dp).coerceAtMost(170.dp)
        val showArt = art >= 60.dp
        val height = maxHeight
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    val end = if (showArt) art.toPx() else 0f
                    drawRect(RemotePalette.CardDeep)
                    if (showArt) {
                        drawRect(
                            Brush.verticalGradient(
                                0f to artColor,
                                end / (end + 80.dp.toPx()) to artColor,
                                1f to RemotePalette.CardDeep,
                                endY = end + 80.dp.toPx(),
                            ),
                            size = Size(size.width, end + 80.dp.toPx()),
                        )
                    }
                },
        )
        if (showArt) DeviceArt(step.type, Modifier.fillMaxWidth().height(art), on = false, animate = false)
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = if (showArt) art else 0.dp)
                .verticalScroll(rememberScrollState())
                .heightIn(min = (height - if (showArt) art else 0.dp).coerceAtLeast(0.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            if (height >= 300.dp) SignalWaves(Modifier.size(110.dp, 76.dp).alpha(if (hasEmitter) 1f else 0.3f), hasEmitter)
            HeroKey(
                "Enviar ${keyName(key)}",
                onPress,
                Modifier.padding(vertical = 14.dp),
                icon = keyIcon(key),
                tint = if (key in powerKeys) RemotePalette.Danger else RemotePalette.Text,
                pulsing = hasEmitter,
            )
            // Sem emissor o aviso do topo diz tudo: pedir para apontar e tocar seria mentir.
            if (hasEmitter) {
                Text(
                    when {
                        step.failed -> "Não saiu. Toque de novo"
                        step.confirmed != null -> tiebreakInstruction(step.type, key)
                        else -> instruction(step.type, key)
                    },
                    Modifier.padding(horizontal = 20.dp).padding(bottom = 12.dp),
                    color = if (step.failed) RemotePalette.Danger else RemotePalette.TextSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun Progress(label: String, index: Int, total: Int, onPrevious: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(label, Modifier.weight(1f), style = RemoteType.MonoLabel, color = RemotePalette.TextSecondary)
            if (index > 0) {
                RemoteKey("Código anterior", onPrevious, tone = KeyTone.Ghost) {
                    Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        KeyIcon(RemoteIcons.Left, 16.dp, RemotePalette.TextKey)
                        Text("Anterior", style = RemoteType.Secondary, color = RemotePalette.TextKey)
                    }
                }
            }
            Text(
                "%02d / %02d".format(index + 1, total),
                Modifier.clearAndSetSemantics { contentDescription = "Código ${index + 1} de $total" },
                style = RemoteType.Mono,
            )
        }
        Row(Modifier.fillMaxWidth().height(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (total <= MAX_SEGMENTS) {
                repeat(total) {
                    val color = if (it <= index) RemotePalette.Accent else RemotePalette.KeyRaised
                    Box(Modifier.weight(1f).fillMaxHeight().background(color, CircleShape))
                }
            } else {
                Box(Modifier.fillMaxSize().background(RemotePalette.KeyRaised, CircleShape)) {
                    Box(
                        Modifier.fillMaxWidth((index + 1f) / total).fillMaxHeight()
                            .background(RemotePalette.Accent, CircleShape),
                    )
                }
            }
        }
    }
}

/** A cor de fundo que a ilustração enxuta de cada tipo pinta. */
private fun artBackground(type: DeviceType): Color = when (type) {
    DeviceType.TV -> Art.TvOffBg
    DeviceType.AC -> Art.AcBg
    DeviceType.AUDIO -> Art.SoundBg
    DeviceType.SET_TOP_BOX -> Art.BoxBg
    DeviceType.PROJECTOR -> Art.ProjectorBg
    DeviceType.FAN -> Art.FanBg
    DeviceType.LIGHT -> Art.LightBg
}

private val powerKeys = setOf(Key.POWER, Key.POWER_ON, Key.POWER_OFF, Key.ON, Key.OFF)

private fun keyIcon(key: Key): ImageVector = when (key) {
    in powerKeys -> RemoteIcons.PowerThin
    Key.MUTE -> RemoteIcons.Mute
    Key.VOL_UP, Key.TEMP_UP, Key.SPEED_UP -> RemoteIcons.Plus
    Key.CH_UP, Key.UP -> RemoteIcons.Up
    Key.MENU -> RemoteIcons.Menu
    Key.OK -> RemoteIcons.Check
    Key.HOME -> RemoteIcons.Home
    Key.INPUT -> RemoteIcons.Source
    Key.BACK -> RemoteIcons.Back
    Key.BLUETOOTH -> RemoteIcons.Bluetooth
    Key.PLAY_PAUSE -> RemoteIcons.PlayPause
    Key.SPEED -> RemoteIcons.Fan
    Key.OSCILLATE -> RemoteIcons.Swing
    Key.TIMER -> RemoteIcons.Timer
    Key.BRIGHT_UP -> RemoteIcons.Brightness
    Key.COOL -> RemoteIcons.Snow
    else -> RemoteIcons.More
}

@Composable
internal fun NoneFoundStep(
    step: Step.NoneFound,
    onRetry: () -> Unit,
    onSearchAll: (() -> Unit)?,
    onCancel: () -> Unit,
) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            DeviceArt(step.type, Modifier.fillMaxWidth().height(180.dp).clip(RemoteShapes.Card), on = false)
            Title("Nenhum funcionou")
            Text(
                "Chegue perto e aponte o topo do celular.",
                color = RemotePalette.TextSecondary,
                textAlign = TextAlign.Center,
            )
        }
        val full = Modifier.fillMaxWidth()
        if (step.trials.isNotEmpty()) LabelKey("Tentar de novo", onRetry, full, tone = KeyTone.Accent)
        if (step.brand != null && onSearchAll != null) LabelKey("Procurar em todas as marcas", onSearchAll, full)
        LabelKey("Cancelar", onCancel, full, tone = KeyTone.Ghost)
    }
}
