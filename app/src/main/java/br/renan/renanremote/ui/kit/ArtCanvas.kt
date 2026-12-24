package br.renan.renanremote.ui.kit

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import kotlin.math.max
import kotlin.math.min

/** Peças de desenho das ilustrações, em coordenadas de "viewBox" como no SVG do protótipo. */

/**
 * Desenha no retângulo ([x], [y], [width], [height]) ajustado à tela: inteiro (sobra fundo) ou,
 * com [slice], cobrindo tudo. [alignY]: 0 encosta em cima, 1 embaixo.
 */
internal fun DrawScope.viewBox(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    slice: Boolean = false,
    alignY: Float = 0.5f,
    draw: DrawScope.() -> Unit,
) {
    val sx = size.width / width
    val sy = size.height / height
    val s = if (slice) max(sx, sy) else min(sx, sy)
    withTransform({
        translate((size.width - width * s) / 2 - x * s, (size.height - height * s) * alignY - y * s)
        scale(s, s, pivot = Offset.Zero)
    }) { draw() }
}

internal fun DrawScope.box(x: Float, y: Float, w: Float, h: Float, color: Color, r: Float = 0f, alpha: Float = 1f) {
    drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(r), alpha = alpha)
}

internal fun DrawScope.outline(x: Float, y: Float, w: Float, h: Float, color: Color, r: Float, width: Float) {
    drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(r), style = Stroke(width))
}

internal fun DrawScope.dot(cx: Float, cy: Float, r: Float, color: Color, alpha: Float = 1f) {
    drawCircle(color, r, Offset(cx, cy), alpha = alpha)
}

// Desenho roda só na thread principal, então um mapa simples basta.
private val paths = HashMap<String, Path>()

internal fun svgPath(data: String): Path = paths.getOrPut(data) { PathParser().parsePathString(data).toPath() }

internal fun DrawScope.shape(data: String, color: Color, alpha: Float = 1f) {
    drawPath(svgPath(data), color, alpha = alpha)
}

internal fun DrawScope.shape(data: String, brush: Brush) {
    drawPath(svgPath(data), brush)
}

internal fun DrawScope.line(
    data: String,
    color: Color,
    width: Float,
    alpha: Float = 1f,
    effect: PathEffect? = null,
) {
    drawPath(
        svgPath(data),
        color,
        alpha = alpha,
        style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = effect),
    )
}

/** Halo que some nas bordas, como a luz de um abajur na parede. */
internal fun DrawScope.glow(cx: Float, cy: Float, rx: Float, ry: Float, color: Color, alpha: Float) {
    withTransform({ scale(1f, ry / rx, pivot = Offset(cx, cy)) }) {
        drawCircle(
            Brush.radialGradient(
                listOf(color.copy(alpha = alpha), color.copy(alpha = 0f)),
                center = Offset(cx, cy),
                radius = rx,
            ),
            radius = rx,
            center = Offset(cx, cy),
        )
    }
}
