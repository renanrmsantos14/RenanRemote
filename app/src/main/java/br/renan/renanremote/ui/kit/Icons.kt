package br.renan.renanremote.ui.kit

import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** Ícones de traço do protótipo, em grade de 24 unidades. A cor vem do `tint` de quem desenha. */
object RemoteIcons {
    val Power by icon("M12 3v9", "M6.3 6.8a8 8 0 1 0 11.4 0")
    /** Traço fino para o ícone grande do assistente. */
    val PowerThin by icon("M12 3v9", "M6.3 6.8a8 8 0 1 0 11.4 0", width = 1.5f)
    val Plus by icon("M12 5v14M5 12h14")
    val Minus by icon("M5 12h14")
    val Up by icon("M6 14.5l6-6 6 6")
    val Down by icon("M6 9.5l6 6 6-6")
    val Left by icon("M14.5 6l-6 6 6 6")
    val Right by icon("M9.5 6l6 6-6 6")
    val Back by icon("M9 14L4 9l5-5", "M4 9h10.5a5.5 5.5 0 0 1 0 11H11")
    val Home by icon("M4 11l8-7 8 7", "M6 9.5V19a1 1 0 0 0 1 1h3v-5h4v5h3a1 1 0 0 0 1-1V9.5")
    val Menu by icon("M4 7h16M4 12h16M4 17h16")
    val Source by icon("M3 12h11", "M10.5 8l4 4-4 4", "M14 4h5a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-5")
    val Mute by icon("M4 9.5h3.5L12 6v12l-4.5-3.5H4z", "M16.5 9.5l5 5M21.5 9.5l-5 5")
    val Tv by icon(rect(3f, 5f, 18f, 12f, 2f), "M8 21h8M12 17v4")
    val Ac by icon(rect(3f, 5f, 18f, 8f, 2f), "M7 10h10", "M8 16.5v2M12 16.5v3.5M16 16.5v2")
    val Soundbar by icon(rect(2f, 9f, 20f, 6f, 3f), "M6.5 12h.01M10 12h4M17.5 12h.01")
    val StreamingBox by icon(rect(3f, 9f, 18f, 10f, 2.5f), "M10.5 11.8v4.4l3.8-2.2z", "M8 5.5h8")
    val Projector by icon(rect(2f, 7f, 20f, 10f, 2f), circle(16f, 12f, 2.5f), "M6 11h4M6 20v-3M18 20v-3")
    val Fan by icon(
        circle(12f, 12f, 1.7f),
        "M12 10.3C10.6 6.4 12 3 14.6 3.4c2.6.4 2.6 4.6-2.6 6.9z",
        "M13.5 12.9c4.1-.8 6.9 1.4 6 3.8-.9 2.5-5 1.3-6-3.8z",
        "M10.5 12.9c-2.7 3.2-6.2 3.5-7.2 1.1-1-2.4 2.4-5 7.2-1.1z",
    )
    val Bulb by icon("M9 17.5h6M10 21h4", "M9 14.5C7.2 13.4 6 11.4 6 9.2a6 6 0 0 1 12 0c0 2.2-1.2 4.2-3 5.3v3H9z")
    val Snow by icon("M12 3v18M4.2 7.5l15.6 9M19.8 7.5l-15.6 9", "M9.5 4.5L12 7l2.5-2.5M9.5 19.5L12 17l2.5 2.5")
    val Brightness by icon(
        circle(12f, 12f, 4f),
        "M12 2.5V5M12 19v2.5M2.5 12H5M19 12h2.5M5.3 5.3l1.8 1.8M16.9 16.9l1.8 1.8M18.7 5.3l-1.8 1.8M7.1 16.9l-1.8 1.8",
    )
    val Drop by icon("M12 3.5s6 6.2 6 10.5a6 6 0 0 1-12 0c0-4.3 6-10.5 6-10.5z")
    val Check by icon("M5 12.5l4.5 4.5L19 7.5")
    val CheckBold by icon("M5 12.5l4.5 4.5L19 7.5", width = 2.6f)
    val Swing by icon("M4 6h16", "M7.5 10c0 3.8.8 5.8 2.5 8M12 10v9M16.5 10c0 3.8-.8 5.8-2.5 8")
    val Moon by icon("M20 14.5A8 8 0 0 1 9.5 4a8 8 0 1 0 10.5 10.5z")
    val Bolt by icon("M13 3L5 13.5h6L10 21l8-10.5h-6z")
    val Timer by icon(circle(12f, 12f, 8.5f), "M12 7.5V12l3 2")
    val PlayPause by icon("M5 5.5v13l9-6.5z", "M17.5 6v12M21 6v12")
    val Rewind by icon("M11.5 6.5v11L4 12zM20 6.5v11L12.5 12z")
    val Forward by icon("M12.5 6.5v11L20 12zM4 6.5v11l7.5-5.5z")
    val More by icon("M5.5 12h.01M12 12h.01M18.5 12h.01", width = 3f)
    val Close by icon("M6 6l12 12M18 6L6 18")
    val Settings by icon(
        circle(12f, 12f, 3f),
        "M10.3 3h3.4l.5 2.6 1.6.9 2.5-.9 1.7 3-2 1.7v1.8l2 1.7-1.7 3-2.5-.9-1.6.9-.5 2.6h-3.4l-.5-2.6-1.6-.9-2.5.9-1.7-3 2-1.7v-1.8l-2-1.7 1.7-3 2.5.9 1.6-.9z",
    )
    val Trash by icon("M4 7h16M9.5 7V4.5h5V7", "M6 7l1 12.5a1.5 1.5 0 0 0 1.5 1.5h7a1.5 1.5 0 0 0 1.5-1.5L18 7", "M10 11v6M14 11v6")
    val Edit by icon("M4 20l1-4.5L16 4.5a2.1 2.1 0 0 1 3 0l.5.5a2.1 2.1 0 0 1 0 3L8.5 19z", "M14 6.5l3.5 3.5")
    val Bluetooth by icon("M7 7.5l10 9-5 4.5V3l5 4.5-10 9")
}

private fun icon(vararg paths: String, width: Float = 1.8f) = lazy {
    val builder = ImageVector.Builder(
        defaultWidth = 22.dp,
        defaultHeight = 22.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    )
    paths.forEach { data ->
        builder.addPath(
            pathData = PathParser().parsePathString(data).toNodes(),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
    builder.build()
}

private fun rect(x: Float, y: Float, w: Float, h: Float, r: Float) =
    "M${x + r} ${y}h${w - 2 * r}a$r $r 0 0 1 $r ${r}v${h - 2 * r}a$r $r 0 0 1 ${-r} ${r}" +
        "h${-(w - 2 * r)}a$r $r 0 0 1 ${-r} ${-r}v${-(h - 2 * r)}a$r $r 0 0 1 $r ${-r}z"

private fun circle(cx: Float, cy: Float, r: Float) =
    "M${cx - r} ${cy}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0z"
