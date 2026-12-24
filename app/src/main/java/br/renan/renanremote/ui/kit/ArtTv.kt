package br.renan.renanremote.ui.kit

import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect

internal fun DrawScope.tvScene(on: Boolean) = room {
    shape("M163 136h24l5 10h-34z", Art.Black)
    box(72f, 20f, 206f, 118f, Art.Black, 8f)
    outline(72f, 20f, 206f, 118f, Art.Bezel, 8f, 1.5f)
    if (on) {
        clipRect(78f, 26f, 272f, 132f) {
            box(78f, 26f, 194f, 106f, Art.Sky, 4f)
            dot(214f, 80f, 22f, Art.Sun)
            shape("M78 104q42-34 86-6t108-10v44H78z", Art.Hill)
            shape("M78 118q56-22 106-4t88-6v24H78z", Art.HillNear)
        }
    } else {
        box(78f, 26f, 194f, 106f, Art.ScreenOff, 4f)
        dot(262f, 124f, 2.5f, Art.Off)
    }
    plant()
}

internal fun DrawScope.tvTile(on: Boolean) {
    drawRect(Art.TvOffBg)
    viewBox(0f, 0f, 160f, 104f) {
        box(26f, 16f, 108f, 64f, Art.Frame, 6f)
        box(31f, 21f, 98f, 54f, Art.ScreenOff, 3f)
        if (on) {
            clipRect(31f, 21f, 129f, 75f) {
                box(31f, 21f, 98f, 54f, Art.Sky, 3f)
                dot(103f, 44f, 11f, Art.Sun)
                shape("M31 58q21-17 43-3t55-5v30H31z", Art.Hill)
                shape("M31 66q28-11 53-2t45-3v14H31z", Art.HillNear)
            }
        } else {
            dot(124f, 71f, 1.8f, Art.Off)
        }
        box(18f, 90f, 124f, 5f, Art.Frame, 2.5f)
        box(70f, 80f, 20f, 10f, Art.Frame)
    }
}

internal fun DrawScope.tvThumb(on: Boolean) {
    drawRect(Art.RoomBg)
    viewBox(118f, 22f, 160f, 160f) {
        box(128f, 62f, 140f, 80f, Art.Black, 6f)
        outline(128f, 62f, 140f, 80f, Art.Bezel, 6f, 2f)
        if (on) {
            clipRect(134f, 68f, 262f, 136f) {
                box(134f, 68f, 128f, 68f, Art.Sky, 3f)
                dot(222f, 100f, 14f, Art.Sun)
                shape("M134 118q30-22 62-4t66-6v28H134z", Art.Hill)
            }
        } else {
            box(134f, 68f, 128f, 68f, Art.ScreenOff, 3f)
            dot(252f, 127f, 3f, Art.Off)
        }
    }
}
