package com.pegah.tv.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Paleta PegaH: degradê escuro (roxo/azul/preto) + vermelho de destaque. */
object Brand {
    val Red = Color(0xFFFF2E63)
    val Purple = Color(0xFF7A5CFF)
    val Blue = Color(0xFF3DA5FF)
    val Green = Color(0xFF39D9A3)
    val Yellow = Color(0xFFF5C518)
    val Ink = Color(0xFF0C0A1A)
    val Surface = Color(0xFF1A1536)
    val Surface2 = Color(0xFF221C44)
    val Line = Color(0xFF2F2860)
    val Dim = Color(0xFFA99FC9)
    val Text = Color(0xFFECE9F5)
    val OnRed = Color(0xFF1A0410)
}

private val PegahColors = darkColorScheme(
    primary = Brand.Red,
    onPrimary = Brand.OnRed,
    secondary = Brand.Purple,
    tertiary = Brand.Blue,
    background = Brand.Ink,
    onBackground = Brand.Text,
    surface = Brand.Surface,
    onSurface = Brand.Text,
    surfaceVariant = Brand.Surface2,
    outline = Brand.Line,
)

/** Fundo degradê usado nas telas. */
fun pegahBackground(): Brush = Brush.linearGradient(
    colors = listOf(Color(0xFF140E2A), Color(0xFF0C0A1A), Color(0xFF070610)),
    start = Offset(0f, 0f),
    end = Offset(0f, 2600f),
)

val heroGradient = Brush.linearGradient(listOf(Color(0xFF3A1E6E), Color(0xFF132A54)))

@Composable
fun PegahTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = PegahColors, typography = PegahTypography, content = content)
}

/** Modifier de fundo da tela. */
@Composable
fun Modifier.screenBackground(): Modifier = this
    .fillMaxSize()
    .background(pegahBackground())
