package br.renan.renanremote.ui.kit

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate

/** Ventilador de pé: grade de raio [r] centrada em ([cx], [cy]); o pé desce até [floor]. */
private fun DrawScope.fan(cx: Float, cy: Float, r: Float, floor: Float, on: Boolean, t: Float?) {
    box(cx - r * 0.07f, cy, r * 0.14f, floor - cy, Art.Speaker)
    box(cx - r * 0.62f, floor - r * 0.08f, r * 1.24f, r * 0.17f, Art.SpeakerEdge, r * 0.085f)
    dot(cx, cy, r, Art.UnitShadow)
    val blade = if (on) Art.Leaf else Art.Frame
    rotate(if (t == null) 0f else t * 360f, Offset(cx, cy)) {
        for (i in 0..2) {
            rotate(i * 120f, Offset(cx, cy)) {
                shape(
                    "M$cx ${cy}c${-r * 0.3f} ${-r * 0.34f} ${-r * 0.2f} ${-r * 0.86f} ${r * 0.14f} ${-r * 0.84f}" +
                        "c${r * 0.42f} ${r * 0.04f} ${r * 0.46f} ${r * 0.62f} ${-r * 0.14f} ${r * 0.84f}z",
                    blade,
                )
            }
        }
    }
    drawCircle(Art.Metal, r, Offset(cx, cy), style = Stroke(r * 0.07f))
    drawCircle(Art.Metal, r * 0.62f, Offset(cx, cy), alpha = 0.35f, style = Stroke(r * 0.03f))
    dot(cx, cy, r * 0.2f, Art.Unit)
    dot(cx, cy, r * 0.07f, if (on) Art.Sun else Art.Metal)
}

private fun DrawScope.breeze(paths: List<String>, width: Float) {
    paths.forEachIndexed { i, path -> line(path, Art.Air, width, alpha = if (i == 1) 0.9f else 0.6f) }
}

internal fun DrawScope.fanScene(on: Boolean, t: Float?) = room(cabinet = false) {
    fan(160f, 58f, 58f, 172f, on, t)
    if (on) breeze(listOf("M232 30q18-8 34 0t30 0", "M236 58q20-8 38 0t34 0", "M232 86q18-8 34 0t30 0"), 4f)
    plant(-262f)
}

internal fun DrawScope.fanTile(on: Boolean, t: Float?) {
    drawRect(Art.FanBg)
    viewBox(0f, 0f, 160f, 104f) {
        fan(68f, 42f, 32f, 94f, on, t)
        if (on) breeze(listOf("M110 28q9-5 17 0t15 0", "M112 43q10-5 19 0t17 0", "M110 58q9-5 17 0t15 0"), 3f)
    }
}

internal fun DrawScope.fanThumb(on: Boolean, t: Float?) {
    drawRect(Art.FanBg)
    viewBox(0f, 0f, 104f, 104f) { fan(52f, 44f, 32f, 90f, on, t) }
}
