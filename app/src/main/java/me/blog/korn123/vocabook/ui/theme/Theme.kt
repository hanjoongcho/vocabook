package me.blog.korn123.vocabook.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// AAFactory 공용 런처 배경 청록(#07ABB3)을 앱 primary로 사용한다.
// 대비(WCAG 2.1)는 각 토큰 옆 주석 참고: 본문 텍스트 4.5:1, 큰 글씨·UI 요소 3:1.
val TealPrimary = Color(0xFF07ABB3)
val TealOnPrimary = Color(0xFF00363A) // on #07ABB3 → 4.71:1 (흰색은 2.81:1로 AA 미달)
val TealPrimaryContainer = Color(0xFFC4EDF0)
val TealOnPrimaryContainer = Color(0xFF00363A) // on #C4EDF0 → 10.52:1
val CoralSecondary = Color(0xFFC2410C) // 청록의 보색 포인트(따뜻한 코랄)
val CoralOnSecondary = Color(0xFFFFFFFF) // 5.18:1
val CoralSecondaryContainer = Color(0xFFFFE0CE)
val CoralOnSecondaryContainer = Color(0xFF4A1A05) // on #FFE0CE → 11.66:1
val AmberTertiary = Color(0xFFA16207) // 앰버/골드 포인트
val AmberOnTertiary = Color(0xFFFFFFFF) // 4.92:1
val AmberTertiaryContainer = Color(0xFFFFEBC2)
val AmberOnTertiaryContainer = Color(0xFF3D2A00) // on #FFEBC2 → 11.71:1
val PaperBackground = Color(0xFFF5F9FA)
val CardSurface = Color(0xFFFFFFFF)
val InkDark = Color(0xFF172226)
val InkMuted = Color(0xFF56666A) // on white → 5.99:1
val OutlineMid = Color(0xFF7B8D90) // on white → 3.47:1
val OutlineSoft = Color(0xFFC2D3D5)
val CorrectGreen = Color(0xFF1B7A43) // white on it → 5.37:1, on CorrectContainer → 4.64:1
val CorrectContainer = Color(0xFFDDF4E5)
val WrongRed = Color(0xFFC02A2A) // on white → 5.82:1, on WrongContainer → 4.77:1
val WrongContainer = Color(0xFFFBE3E3)

private val VocabookColorScheme =
    lightColorScheme(
        primary = TealPrimary,
        onPrimary = TealOnPrimary,
        primaryContainer = TealPrimaryContainer,
        onPrimaryContainer = TealOnPrimaryContainer,
        secondary = CoralSecondary,
        onSecondary = CoralOnSecondary,
        secondaryContainer = CoralSecondaryContainer,
        onSecondaryContainer = CoralOnSecondaryContainer,
        tertiary = AmberTertiary,
        onTertiary = AmberOnTertiary,
        tertiaryContainer = AmberTertiaryContainer,
        onTertiaryContainer = AmberOnTertiaryContainer,
        background = PaperBackground,
        onBackground = InkDark,
        surface = CardSurface,
        onSurface = InkDark,
        surfaceVariant = Color(0xFFDDEBED),
        onSurfaceVariant = InkMuted,
        inverseSurface = Color(0xFF2B3537),
        inverseOnSurface = Color(0xFFECF2F3),
        outline = OutlineMid,
        outlineVariant = OutlineSoft,
        error = Color(0xFFB3261E),
        onError = Color.White,
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        scrim = Color.Black,
        surfaceBright = Color(0xFFFAFDFD),
        surfaceDim = Color(0xFFD6E2E4),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF0F6F7),
        surfaceContainer = Color(0xFFEAF2F3),
        surfaceContainerHigh = Color(0xFFE4EEEF),
        surfaceContainerHighest = Color(0xFFDEE9EB),
    )

@Composable
fun VocabookTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VocabookColorScheme,
        content = content,
    )
}
