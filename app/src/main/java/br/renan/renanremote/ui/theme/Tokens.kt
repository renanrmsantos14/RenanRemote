package br.renan.renanremote.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Cores por papel. As ilustrações têm paleta própria (ver `ui/kit`). */
object RemotePalette {
    val Background = Color(0xFF000000)
    val Key = Color(0xFF17171A)
    val KeyRaised = Color(0xFF232327)
    /** Tecla redonda solta sobre uma ilustração. */
    val KeyOnArt = Color(0xFF26262B)
    val HeroKey = Color(0xFF1E1E22)
    val Card = Color(0xFF141416)
    val CardDeep = Color(0xFF101012)
    val Border = Color(0xFF232327)
    val Dashed = Color(0xFF3A3A41)
    val Text = Color(0xFFF2F2F7)
    val TextSecondary = Color(0xFF9A9AA0)
    val TextKey = Color(0xFFC9C9CF)
    /** Só no que está ativo e na ação principal. */
    val Accent = Color(0xFFFFB020)
    val OnAccent = Color(0xFF1A1200)
    val AccentPressed = Color(0xFFFFD27A)
    /** Brilho do toque, que apaga devagar. */
    val Flash = Color(0xFF4A3810)
    /** Só no liga/desliga e em erro. */
    val Danger = Color(0xFFFF4D5A)
    val DangerSurface = Color(0xFF2A0F13)
}

object RemoteShapes {
    val Key = RoundedCornerShape(18.dp)
    val Card = RoundedCornerShape(28.dp)
    val Thumb = RoundedCornerShape(15.dp)
    val Chip = RoundedCornerShape(17.dp)
}

object RemoteSizes {
    val KeyHeight = 54.dp
    val TallKeyHeight = 60.dp
    val RoundKey = 60.dp
    val PowerKey = 78.dp
    val HeroKey = 148.dp
    val DPad = 248.dp
    val DPadOk = 100.dp
    val MinTouch = 48.dp
    val KeyIcon = 22.dp
}

object RemoteMotion {
    val EaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
    const val PRESS_IN_MS = 80
    const val PRESS_OUT_MS = 160
    const val GLOW_FADE_MS = 600
    /** Um toque muito rápido ainda precisa ser visto. */
    const val MIN_LIT_MS = 80L
    const val PRESSED_SCALE = 0.95f
    const val CARD_PRESSED_SCALE = 0.975f
    const val DISABLED_ALPHA = 0.38f
    const val HOLD_DELAY_MS = 400L
    const val HOLD_INTERVAL_MS = 110L
    const val LED_FADE_MS = 1400
}
