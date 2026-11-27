package app.mobilepcgaming

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFFE53935),
            onPrimary = Color.White,
            secondary = Color(0xFFB57EDC),
            background = Color(0xFF14091F),
            surface = Color(0xFF1E1030),
            surfaceVariant = Color(0xFF2A1840),
            onBackground = Color(0xFFF3E9FF),
            onSurface = Color(0xFFF3E9FF),
        ),
        content = content,
    )
}
