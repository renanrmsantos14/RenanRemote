package br.renan.renanremote.ui.kit

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import br.renan.renanremote.ui.theme.RemoteMotion
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Chama [first] já e [again] após a espera inicial e depois a cada intervalo, até ser cancelada. */
internal suspend fun repeatWhileHeld(first: () -> Unit, again: () -> Unit) {
    first()
    delay(RemoteMotion.HOLD_DELAY_MS)
    while (true) {
        again()
        delay(RemoteMotion.HOLD_INTERVAL_MS)
    }
}

/** Tecla acesa: acompanha o dedo, mas fica acesa por um tempo mínimo num toque muito rápido. */
@Composable
internal fun rememberLit(source: InteractionSource): Boolean {
    var lit by remember { mutableStateOf(false) }
    LaunchedEffect(source) {
        var minimum: Job? = null
        var release: Job? = null
        source.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    release?.cancel()
                    lit = true
                    minimum = launch { delay(RemoteMotion.MIN_LIT_MS) }
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> release = launch {
                    minimum?.join()
                    lit = false
                }
            }
        }
    }
    return lit
}

/**
 * Toque que repete enquanto o dedo fica: dispara ao encostar, como no controle de verdade.
 * Quem usa cuida da semântica de clique (leitor de tela).
 */
@Composable
internal fun Modifier.holdRepeat(
    source: MutableInteractionSource,
    onFire: () -> Unit,
    onRepeat: () -> Unit,
    onDown: () -> Unit,
): Modifier {
    val fire by rememberUpdatedState(onFire)
    val again by rememberUpdatedState(onRepeat)
    val down by rememberUpdatedState(onDown)
    return pointerInput(source) {
        coroutineScope {
            detectTapGestures(
                onPress = { position ->
                    val press = PressInteraction.Press(position)
                    source.tryEmit(press)
                    down()
                    val repeating = launch(start = CoroutineStart.UNDISPATCHED) { repeatWhileHeld({ fire() }, { again() }) }
                    var released = false
                    try {
                        released = tryAwaitRelease()
                    } finally {
                        repeating.cancel()
                        source.tryEmit(if (released) PressInteraction.Release(press) else PressInteraction.Cancel(press))
                    }
                },
            )
        }
    }
}
