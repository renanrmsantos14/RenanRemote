package br.renan.renanremote.ui.kit

import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope

/** Traços de ar: tracejado que escorre para baixo quando [t] avança. */
private fun DrawScope.airFlow(paths: List<String>, width: Float, t: Float?) {
    val dashes = PathEffect.dashPathEffect(floatArrayOf(7f, 11f), if (t == null) 0f else 18f * (1f - t))
    paths.forEach { line(it, Art.Air, width, effect = dashes) }
}

internal fun DrawScope.acScene(on: Boolean, t: Float?) {
    drawRect(Art.AcRoomBg)
    // Em área alta (tela do ar) o aparelho encosta em cima e sobra espaço para a leitura.
    viewBox(-40f, -8f, 430f, 186f, alignY = if (size.height > size.width) 0f else 0.5f) {
        box(70f, 26f, 210f, 64f, Art.UnitShadow, 18f)
        box(70f, 20f, 210f, 64f, Art.Unit, 18f)
        box(92f, 62f, 166f, 8f, Art.UnitLine, 4f)
        dot(254f, 40f, 4f, if (on) Art.Sun else Art.Metal)
        box(92f, 36f, 44f, 6f, Art.UnitMark, 3f)
        if (on) {
            airFlow(
                listOf(
                    "M112 102c-4 18 4 34-8 54",
                    "M144 102c-2 20 2 36-4 58",
                    "M175 102c0 22 0 38 0 62",
                    "M206 102c2 20-2 36 4 58",
                    "M238 102c4 18-4 34 8 54",
                ),
                4f,
                t,
            )
        }
    }
}

internal fun DrawScope.acTile(on: Boolean, t: Float?) {
    drawRect(Art.AcBg)
    viewBox(0f, 0f, 160f, 104f) {
        box(24f, 19f, 112f, 36f, Art.UnitShadow, 10f)
        box(24f, 15f, 112f, 36f, Art.Unit, 10f)
        box(36f, 38f, 88f, 5f, Art.UnitLine, 2.5f)
        dot(122f, 26f, 2.5f, if (on) Art.Sun else Art.Metal)
        if (on) airFlow(listOf("M54 62c-2 10 2 18-4 30", "M80 62c0 12 0 20 0 32", "M106 62c2 10-2 18 4 30"), 3f, t)
    }
}

internal fun DrawScope.acThumb(on: Boolean, t: Float?) {
    drawRect(Art.AcBg)
    viewBox(0f, 0f, 104f, 104f) {
        box(12f, 30f, 80f, 28f, Art.Unit, 8f)
        box(22f, 48f, 60f, 4f, Art.UnitLine, 2f)
        if (on) airFlow(listOf("M34 68v14", "M52 68v18", "M70 68v14"), 3.5f, t)
    }
}
