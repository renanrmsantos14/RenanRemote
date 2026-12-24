package br.renan.renanremote.ui.kit

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.DrawScope

/** Cúpula de abajur com a luz descendo; [x] é o centro e [y] o topo da cúpula. */
private fun DrawScope.lampShade(x: Float, y: Float, w: Float, h: Float, reach: Float, on: Boolean) {
    if (on) {
        shape(
            "M${x - w / 2} ${y + h}h${w}l${w * 0.45f} ${reach}h${-w * 1.9f}z",
            Brush.verticalGradient(
                listOf(Art.Warm.copy(alpha = 0.34f), Art.Warm.copy(alpha = 0f)),
                startY = y + h,
                endY = y + h + reach,
            ),
        )
        glow(x, y + h, w, w * 0.8f, Art.Warm, 0.35f)
        dot(x, y + h, h * 0.22f, Art.Warm)
    }
    shape("M${x - w * 0.3f} ${y}h${w * 0.6f}l${w * 0.2f} ${h}h${-w}z", if (on) Art.Pot else Art.Cabinet)
    box(x - w / 2, y + h - 3, w, 4f, if (on) Art.Warm else Art.CabinetEdge, 2f)
}

internal fun DrawScope.lightScene(on: Boolean) = room(cabinet = false) {
    // Poltrona.
    box(64f, 104f, 92f, 56f, Art.Cabinet, 18f)
    box(52f, 132f, 24f, 34f, Art.CabinetEdge, 10f)
    box(144f, 132f, 24f, 34f, Art.CabinetEdge, 10f)
    box(72f, 140f, 76f, 22f, Art.Speaker, 8f)
    box(62f, 166f, 8f, 12f, Art.CabinetFoot)
    box(150f, 166f, 8f, 12f, Art.CabinetFoot)
    box(233f, 40f, 6f, 130f, Art.SpeakerEdge)
    box(212f, 168f, 48f, 8f, Art.SpeakerEdge, 4f)
    lampShade(236f, 12f, 82f, 48f, 108f, on)
    plant()
}

internal fun DrawScope.lightTile(on: Boolean) {
    drawRect(Art.LightBg)
    viewBox(0f, 0f, 160f, 104f) {
        box(78f, 40f, 4f, 52f, Art.SpeakerEdge)
        box(62f, 90f, 36f, 6f, Art.SpeakerEdge, 3f)
        lampShade(80f, 12f, 56f, 32f, 50f, on)
    }
}

internal fun DrawScope.lightThumb(on: Boolean) {
    drawRect(Art.LightBg)
    viewBox(0f, 0f, 104f, 104f) {
        box(50f, 46f, 4f, 40f, Art.SpeakerEdge)
        box(36f, 84f, 32f, 6f, Art.SpeakerEdge, 3f)
        lampShade(52f, 16f, 60f, 34f, 40f, on)
    }
}
