package br.renan.renanremote.ui.kit

import androidx.compose.ui.graphics.drawscope.DrawScope
import br.renan.renanremote.ui.theme.RemoteMotion

/** Ondas de dentro para fora. Paradas, a de fora é a mais forte, como no protótipo. */
private fun DrawScope.waves(arcs: List<String>, width: Float, t: Float?) {
    arcs.forEachIndexed { i, arc ->
        line(arc, Art.Sun, width, alpha = waveAlpha(t, i))
    }
}

internal fun waveAlpha(t: Float?, index: Int): Float {
    if (t == null) return 0.55f + 0.2f * index
    // Cada onda sai 0,22 s depois da anterior: sobe até 30% do ciclo e apaga no resto.
    val p = (t - index * 0.122f + 1f) % 1f
    val level = if (p < 0.3f) RemoteMotion.EaseOut.transform(p / 0.3f)
    else 1f - RemoteMotion.EaseOut.transform((p - 0.3f) / 0.7f)
    return 0.15f + 0.85f * level
}

internal fun DrawScope.signalWaves(t: Float?) = waves(
    listOf("M153 218a32 32 0 0 1 44 0", "M139 198a52 52 0 0 1 72 0", "M125 178a72 72 0 0 1 100 0"),
    5f,
    t,
)

private fun DrawScope.speaker(x: Float, y: Float, on: Boolean) {
    // Desenho do cartão (132 × 24) com o canto de cima em (x, y).
    box(x, y, 132f, 24f, Art.Speaker, 12f)
    box(x + 8, y + 1, 116f, 2.5f, Art.SpeakerEdge, 1.2f)
    for (dx in listOf(20f, 32f, 44f, 88f, 100f, 112f)) dot(x + dx, y + 13, 3f, Art.SpeakerDot)
    dot(x + 66, y + 13, 4f, if (on) Art.Sun else Art.Off)
}

internal fun DrawScope.soundScene(on: Boolean, t: Float?) = room {
    box(79f, 112f, 192f, 34f, Art.Speaker, 17f)
    box(91f, 113f, 168f, 3.5f, Art.SpeakerEdge, 1.7f)
    for (x in listOf(108f, 126f, 144f, 206f, 224f, 242f)) dot(x, 130f, 4.5f, Art.SpeakerDot)
    dot(175f, 130f, 6f, if (on) Art.Sun else Art.Off)
    if (on) {
        waves(
            listOf("M154 92a30 30 0 0 1 42 0", "M139 74a51 51 0 0 1 72 0", "M124 56a72 72 0 0 1 102 0"),
            5f,
            t,
        )
    }
    plant()
}

internal fun DrawScope.soundTile(on: Boolean, t: Float?) {
    drawRect(Art.SoundBg)
    viewBox(0f, 0f, 160f, 104f) {
        speaker(14f, 62f, on)
        if (on) waves(listOf("M66 50a20 20 0 0 1 28 0", "M56 38a34 34 0 0 1 48 0", "M46 26a48 48 0 0 1 68 0"), 3.5f, t)
    }
}

internal fun DrawScope.soundThumb(on: Boolean, t: Float?) {
    drawRect(Art.SoundBg)
    viewBox(0f, 0f, 104f, 104f) {
        box(12f, 62f, 80f, 22f, Art.Speaker, 11f)
        for (x in listOf(27f, 39f, 65f, 77f)) dot(x, 73f, 3f, Art.SpeakerDot)
        dot(52f, 73f, 4f, if (on) Art.Sun else Art.Off)
        if (on) waves(listOf("M42 48a14 14 0 0 1 20 0", "M32 36a28 28 0 0 1 40 0"), 4.5f, t)
    }
}
