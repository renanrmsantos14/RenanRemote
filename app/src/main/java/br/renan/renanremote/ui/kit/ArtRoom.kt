package br.renan.renanremote.ui.kit

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.min

/** Sala das cenas grandes: parede com luz, chão e, se [cabinet], o rack. Base da grade em y = 200. */
internal fun DrawScope.room(cabinet: Boolean = true, content: DrawScope.() -> Unit) {
    drawRect(Art.RoomBg)
    // Ajusta pela largura (340 de 350 unidades) para o vaso nunca sair; em área baixa e larga, pela altura.
    val s = min(size.width / 340f, size.height / 190f)
    withTransform({
        translate(size.width / 2 - 175f * s, size.height - 200f * s)
        scale(s, s, pivot = Offset.Zero)
    }) {
        glow(175f, 84f, 210f, 150f, Art.Sun, 0.13f)
        box(-200f, 168f, 750f, 32f, Art.Floor)
        if (cabinet) {
            box(46f, 146f, 258f, 28f, Art.Cabinet, 7f)
            box(50f, 146f, 250f, 3f, Art.CabinetEdge, 1.5f)
            box(60f, 174f, 8f, 10f, Art.CabinetFoot)
            box(282f, 174f, 8f, 10f, Art.CabinetFoot)
            box(150f, 158f, 50f, 5f, Art.CabinetEdge, 2.5f)
        }
        content()
    }
}

/** Vaso de planta apoiado em ([x] = 312, base 174) como no protótipo, deslocado por [dx]. */
internal fun DrawScope.plant(dx: Float = 0f) {
    box(312f + dx, 146f, 22f, 28f, Art.Pot, 6f)
    val x = 323f + dx
    shape("M$x 146c-2-18-13-25-18-23 0 11 8 19 18 23z", Art.Leaf)
    shape("M$x 146c2-22 13-31 19-29 0 13-8 23-19 29z", Art.Leaf)
    shape("M$x 146c-2-15 2-29 5-33 4 8 3 23-5 33z", Art.LeafShade)
}
