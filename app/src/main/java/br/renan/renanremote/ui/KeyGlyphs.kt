package br.renan.renanremote.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

/** Símbolos das teclas, desenhados em grade de 24 unidades com traço arredondado. */
enum class KeyGlyph { POWER, SOURCE, MUTE, PLUS, MINUS, CH_UP, CH_DOWN, BACK, HOME, MENU, EXIT, INFO }

@Composable
fun KeyGlyphIcon(glyph: KeyGlyph, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = size.minDimension / 24f
        val stroke = Stroke(width = 2.2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)

        fun line(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(
            color = tint,
            start = Offset(x1 * s, y1 * s),
            end = Offset(x2 * s, y2 * s),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )

        fun poly(vararg points: Pair<Float, Float>, closed: Boolean = false) {
            val path = Path()
            points.forEachIndexed { i, (x, y) ->
                if (i == 0) path.moveTo(x * s, y * s) else path.lineTo(x * s, y * s)
            }
            if (closed) path.close()
            drawPath(path, tint, style = stroke)
        }

        when (glyph) {
            KeyGlyph.POWER -> {
                drawArc(
                    color = tint,
                    startAngle = -60f,
                    sweepAngle = 300f,
                    useCenter = false,
                    topLeft = Offset(4f * s, 5f * s),
                    size = Size(16f * s, 16f * s),
                    style = stroke,
                )
                line(12f, 3f, 12f, 12f)
            }
            KeyGlyph.SOURCE -> {
                line(4f, 12f, 14f, 12f)
                poly(10f to 8f, 14f to 12f, 10f to 16f)
                line(18f, 5f, 18f, 19f)
            }
            KeyGlyph.MUTE -> {
                poly(4f to 9f, 8f to 9f, 13f to 5f, 13f to 19f, 8f to 15f, 4f to 15f, closed = true)
                line(16f, 9f, 21f, 15f)
                line(21f, 9f, 16f, 15f)
            }
            KeyGlyph.PLUS -> {
                line(12f, 6f, 12f, 18f)
                line(6f, 12f, 18f, 12f)
            }
            KeyGlyph.MINUS -> line(6f, 12f, 18f, 12f)
            KeyGlyph.CH_UP -> poly(6f to 14f, 12f to 8f, 18f to 14f)
            KeyGlyph.CH_DOWN -> poly(6f to 10f, 12f to 16f, 18f to 10f)
            KeyGlyph.BACK -> {
                line(19f, 12f, 6f, 12f)
                poly(11f to 7f, 6f to 12f, 11f to 17f)
            }
            KeyGlyph.HOME -> {
                poly(4f to 11f, 12f to 4f, 20f to 11f)
                poly(6f to 10f, 6f to 20f, 18f to 20f, 18f to 10f)
            }
            KeyGlyph.MENU -> {
                line(5f, 7f, 19f, 7f)
                line(5f, 12f, 19f, 12f)
                line(5f, 17f, 19f, 17f)
            }
            KeyGlyph.EXIT -> {
                line(7f, 7f, 17f, 17f)
                line(17f, 7f, 7f, 17f)
            }
            KeyGlyph.INFO -> {
                drawCircle(tint, radius = 9f * s, center = Offset(12f * s, 12f * s), style = stroke)
                drawCircle(tint, radius = 1.5f * s, center = Offset(12f * s, 8f * s))
                line(12f, 11f, 12f, 17f)
            }
        }
    }
}
