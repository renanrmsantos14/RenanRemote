package br.renan.renanremote.ui.kit

import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect

private fun DrawScope.projectionScreen(x: Float, y: Float, w: Float, h: Float, on: Boolean) {
    box(x - 6, y - 5, w + 12, 5f, Art.CabinetEdge, 2.5f)
    if (!on) {
        box(x, y, w, h, Art.Frame, 3f)
        return
    }
    clipRect(x, y, x + w, y + h) {
        box(x, y, w, h, Art.Sky, 3f)
        dot(x + w * 0.7f, y + h * 0.42f, h * 0.17f, Art.Sun)
        shape("M$x ${y + h * 0.68f}q${w * 0.22f} ${-h * 0.32f} ${w * 0.45f} ${-h * 0.05f}t${w * 0.55f} ${-h * 0.1f}v${h}h${-w}z", Art.Hill)
        shape("M$x ${y + h * 0.83f}q${w * 0.3f} ${-h * 0.2f} ${w * 0.55f} ${-h * 0.03f}t${w * 0.45f} ${-h * 0.06f}v${h}h${-w}z", Art.HillNear)
    }
}

private fun DrawScope.projector(x: Float, y: Float, w: Float, h: Float, on: Boolean) {
    box(x + w * 0.12f, y + h - 2, w * 0.14f, h * 0.2f, Art.Metal)
    box(x + w * 0.74f, y + h - 2, w * 0.14f, h * 0.2f, Art.Metal)
    box(x, y, w, h, Art.Unit, h * 0.28f)
    for (i in 0..3) box(x + w * (0.1f + i * 0.07f), y + h * 0.3f, w * 0.03f, h * 0.4f, Art.UnitLine, 1.5f)
    dot(x + w * 0.73f, y + h * 0.5f, h * 0.34f, Art.Frame)
    dot(x + w * 0.73f, y + h * 0.5f, h * 0.2f, if (on) Art.Air else Art.ScreenOff)
}

internal fun DrawScope.projectorScene(on: Boolean) = room {
    if (on) shape("M126 130L142 22L282 104z", Art.Air, alpha = 0.12f)
    projectionScreen(142f, 22f, 140f, 82f, on)
    projector(62f, 116f, 88f, 28f, on)
    plant()
}

internal fun DrawScope.projectorTile(on: Boolean) {
    drawRect(Art.ProjectorBg)
    viewBox(0f, 0f, 160f, 104f) {
        if (on) shape("M58 77L68 14L144 60z", Art.Air, alpha = 0.14f)
        projectionScreen(68f, 14f, 76f, 46f, on)
        projector(16f, 66f, 58f, 22f, on)
    }
}

internal fun DrawScope.projectorThumb(on: Boolean) {
    drawRect(Art.ProjectorBg)
    viewBox(0f, 0f, 104f, 104f) {
        if (on) shape("M62 58L90 14v62z", Art.Air, alpha = 0.18f)
        projector(12f, 42f, 68f, 32f, on)
    }
}
