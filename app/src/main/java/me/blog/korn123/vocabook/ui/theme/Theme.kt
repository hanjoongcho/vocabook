package me.blog.korn123.vocabook.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val IndigoPrimary = Color(0xFF4F46E5)
val IndigoContainer = Color(0xFFE4E2FF)
val TealSecondary = Color(0xFF0E9384)
val TealContainer = Color(0xFFD3F3EE)
val AmberTertiary = Color(0xFFF59E0B)
val PaperBackground = Color(0xFFF8F7FC)
val CardSurface = Color(0xFFFFFFFF)
val InkDark = Color(0xFF1E1B2E)
val InkMuted = Color(0xFF6B6880)
val CorrectGreen = Color(0xFF2E9E5B)
val CorrectContainer = Color(0xFFDDF4E5)
val WrongRed = Color(0xFFD94343)
val WrongContainer = Color(0xFFFBE3E3)

private val VocabookColorScheme =
    lightColorScheme(
        primary = IndigoPrimary,
        onPrimary = Color.White,
        primaryContainer = IndigoContainer,
        onPrimaryContainer = Color(0xFF1B1152),
        secondary = TealSecondary,
        onSecondary = Color.White,
        secondaryContainer = TealContainer,
        onSecondaryContainer = Color(0xFF00332D),
        tertiary = AmberTertiary,
        background = PaperBackground,
        onBackground = InkDark,
        surface = CardSurface,
        onSurface = InkDark,
        onSurfaceVariant = InkMuted,
    )

@Composable
fun VocabookTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VocabookColorScheme,
        content = content,
    )
}
