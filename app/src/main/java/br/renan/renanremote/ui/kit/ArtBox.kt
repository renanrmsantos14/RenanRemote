package br.renan.renanremote.ui.kit

import androidx.compose.ui.graphics.drawscope.DrawScope

/** Selo de "tocando" que flutua sobre a caixinha. */
private fun DrawScope.playBadge(x: Float, y: Float, w: Float, h: Float, on: Boolean) {
    box(x, y, w, h, if (on) Art.Stream else Art.Frame, h * 0.24f)
    val cx = x + w / 2
    val cy = y + h / 2
    val r = h * 0.22f
    shape("M${cx - r * 0.7f} ${cy - r}l${r * 1.7f} ${r}l${-r * 1.7f} ${r}z", if (on) Art.Unit else Art.Metal)
}

private fun DrawScope.streamingBox(x: Float, y: Float, w: Float, h: Float, on: Boolean) {
    box(x, y, w, h, Art.Black, h * 0.32f)
    outline(x, y, w, h, Art.Bezel, h * 0.32f, 1.5f)
    box(x + w * 0.12f, y + h * 0.45f, w * 0.3f, h * 0.12f, Art.Frame, h * 0.06f)
    dot(x + w * 0.84f, y + h * 0.52f, h * 0.1f, if (on) Art.Air else Art.Off)
}

private fun DrawScope.smallRemote(x: Float, y: Float) {
    box(x, y, 46f, 12f, Art.Unit, 6f)
    dot(x + 9, y + 6, 3f, Art.Pot)
    for (dx in listOf(20f, 28f, 36f)) dot(x + dx, y + 6, 1.8f, Art.Metal)
}

internal fun DrawScope.boxScene(on: Boolean) = room {
    playBadge(132f, 44f, 86f, 58f, on)
    streamingBox(108f, 118f, 110f, 28f, on)
    smallRemote(232f, 134f)
    plant()
}

internal fun DrawScope.boxTile(on: Boolean) {
    drawRect(Art.BoxBg)
    viewBox(0f, 0f, 160f, 104f) {
        playBadge(56f, 12f, 48f, 34f, on)
        streamingBox(38f, 62f, 84f, 24f, on)
        box(24f, 90f, 112f, 4f, Art.Frame, 2f)
    }
}

internal fun DrawScope.boxThumb(on: Boolean) {
    drawRect(Art.BoxBg)
    viewBox(0f, 0f, 104f, 104f) {
        playBadge(28f, 16f, 48f, 34f, on)
        streamingBox(14f, 62f, 76f, 24f, on)
    }
}
