package br.renan.renanremote.ui.kit

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.ui.theme.rememberAnimationsEnabled

/** [Scene]: cartão ou topo de tela (preenche o espaço). [Thumb]: quadrado pequeno. */
enum class ArtSize { Scene, Thumb }

/**
 * Ilustração do aparelho. [on] falso desenha o aparelho desligado. Só o ar, o som e o ventilador
 * se mexem, quando [on] e [animate] e o sistema não desligou as animações. O tamanho vem do [modifier].
 */
@Composable
fun DeviceArt(
    type: DeviceType,
    modifier: Modifier = Modifier,
    size: ArtSize = ArtSize.Scene,
    on: Boolean = true,
    animate: Boolean = true,
) {
    val moves = type == DeviceType.AC || type == DeviceType.AUDIO || type == DeviceType.FAN
    val period = when (type) {
        DeviceType.AC -> 1500
        DeviceType.AUDIO -> 1800
        else -> 1400
    }
    val phase = rememberPhase(moves && on && animate, period)
    // Sem BoxWithConstraints: quem usa pode pedir altura intrínseca (cartões iguais na linha).
    Canvas(modifier.fillMaxSize().clipToBounds()) {
        // A cena de sala só cabe em área grande; em cartão pequeno vai a composição enxuta.
        val room = this.size.height >= 200.dp.toPx() && this.size.width >= 260.dp.toPx()
        // Lida só no desenho: a animação repinta sem recompor.
        val t = phase?.value
        when {
            size == ArtSize.Thumb -> thumbArt(type, on, t)
            room -> sceneArt(type, on, t)
            else -> tileArt(type, on, t)
        }
    }
}

/** Ondas do sinal saindo do celular em direção ao aparelho (topo do assistente). */
@Composable
fun SignalWaves(modifier: Modifier = Modifier, animate: Boolean = true) {
    val phase = rememberPhase(animate, 1800)
    Canvas(modifier) {
        viewBox(120f, 140f, 110f, 90f) { signalWaves(phase?.value) }
    }
}

/** 0 a 1 em laço, ou nulo quando parado (o desenho usa a pose de repouso). */
@Composable
private fun rememberPhase(running: Boolean, periodMs: Int): State<Float>? {
    if (!running || !rememberAnimationsEnabled()) return null
    return rememberInfiniteTransition(label = "arte").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(periodMs, easing = LinearEasing)),
        label = "fase",
    )
}
