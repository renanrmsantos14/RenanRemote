package br.renan.renanremote.ui.theme

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.renan.renanremote.R

@OptIn(ExperimentalTextApi::class)
private fun variableFamily(res: Int, vararg weights: Int) = FontFamily(
    weights.map { Font(res, FontWeight(it), variationSettings = FontVariation.Settings(FontVariation.weight(it))) },
)

val Geist = variableFamily(R.font.geist, 400, 500, 600, 700)
val GeistMono = variableFamily(R.font.geist_mono, 400, 500)

private fun sans(size: Float, weight: Int, tracking: Float = 0f) = TextStyle(
    fontFamily = Geist,
    fontSize = size.sp,
    fontWeight = FontWeight(weight),
    letterSpacing = tracking.em,
)

private fun mono(size: Float, weight: Int, tracking: Float = 0f) =
    sans(size, weight, tracking).copy(fontFamily = GeistMono)

object RemoteType {
    /** "Todos", no topo do Início. */
    val Display = sans(30f, 700, -0.03f)
    /** Pergunta do assistente. */
    val Question = sans(28f, 600, -0.03f)
    val FeaturedTitle = sans(19f, 600, -0.02f)
    val Title = sans(17f, 600, -0.02f)
    val CardTitle = sans(15f, 600, -0.01f)
    val Body = sans(14f, 400)
    val Secondary = sans(12.5f, 400)
    val Key = sans(14f, 600)
    val Step = sans(13f, 600)
    /** Legenda pequena sob o ícone de uma tecla. */
    val KeyCaption = sans(11f, 400)
    val Ok = sans(17f, 700, 0.02f)
    /** Rótulo em maiúsculas espaçadas; o texto já vai em maiúsculas. */
    val MonoLabel = mono(11f, 500, 0.12f)
    val Mono = mono(12f, 400)
    val MonoKey = mono(14f, 500)
    val CardReading = mono(24f, 500, -0.04f)
    val Reading = sans(104f, 600, -0.06f).copy(lineHeight = 0.9.em)
}
