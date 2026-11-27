package app.mobilepcgaming

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object C {
    val Bg = Color(0xFF0A0510)
    val Bg2 = Color(0xFF1A0B2E)
    val Bar = Color(0xFF0F0819)
    val Card = Color(0xFF1B0F30)
    val Purple = Color(0xFF7C3AED)
    val Lilac = Color(0xFFB66DFF)
    val Red = Color(0xFFEF4444)
    val Green = Color(0xFF22C55E)
    val Amber = Color(0xFFF59E0B)
    val Text = Color(0xFFF6EEFF)
    val Muted = Color(0xFFB9A6D6)
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = C.Purple,
            onPrimary = Color.White,
            secondary = C.Lilac,
            background = C.Bg,
            surface = C.Card,
            surfaceVariant = Color(0xFF2A1848),
            onBackground = C.Text,
            onSurface = C.Text,
        ),
        content = content,
    )
}
