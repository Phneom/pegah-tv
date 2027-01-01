package com.pegah.tv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta do protótipo: degradê escuro (roxo/azul/preto) + vermelho de destaque.
private val Red = Color(0xFFFF2E63)
private val Purple = Color(0xFF7A5CFF)
private val Ink = Color(0xFF0C0A1A)
private val Surface = Color(0xFF1A1536)
private val OnDark = Color(0xFFECE9F5)

private val PegahColors = darkColorScheme(
    primary = Red,
    onPrimary = Color(0xFF1A0410),
    secondary = Purple,
    background = Ink,
    onBackground = OnDark,
    surface = Surface,
    onSurface = OnDark,
)

@Composable
fun PegahTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = PegahColors, content = content)
}
