package io.github.sgh1101.wifiscan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// 라이트: 바탕(background)은 옅은 쿨 그레이, 카드·시트(surface)는 흰색으로 단계를 나눠요.
private val LightColors = lightColorScheme(
    primary = Blue,
    onPrimary = Color.White,
    primaryContainer = Sky,
    onPrimaryContainer = BlueDeep,
    inversePrimary = NightBlue,
    secondary = BlueDark,
    onSecondary = Color.White,
    secondaryContainer = Haze,
    onSecondaryContainer = Navy,
    // 주황은 경고(헷갈리는 글자)에만 써요.
    tertiary = Amber,
    onTertiary = Color.White,
    tertiaryContainer = AmberSoft,
    onTertiaryContainer = AmberText,
    background = Mist,
    onBackground = Navy,
    surface = Color.White,
    onSurface = Navy,
    surfaceVariant = Haze,
    onSurfaceVariant = Slate600,
    surfaceTint = Blue,
    inverseSurface = Navy,
    inverseOnSurface = Color.White,
    outline = Slate300,
    outlineVariant = Slate200,
    error = ErrorRed,
    onError = Color.White,
    surfaceBright = Color.White,
    surfaceDim = MistHighest,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = MistLow,
    surfaceContainer = MistContainer,
    surfaceContainerHigh = MistHigh,
    surfaceContainerHighest = MistHighest,
)

private val DarkColors = darkColorScheme(
    primary = NightBlue,
    onPrimary = Night,
    primaryContainer = NightCard,
    onPrimaryContainer = NightOnCard,
    inversePrimary = Blue,
    secondary = NightBlue,
    onSecondary = Night,
    secondaryContainer = NightHaze,
    onSecondaryContainer = NightOnCard,
    tertiary = Amber,
    onTertiary = Night,
    tertiaryContainer = AmberNightSoft,
    onTertiaryContainer = AmberNightText,
    background = Night,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightHaze,
    onSurfaceVariant = NightTextSoft,
    surfaceTint = NightBlue,
    inverseSurface = NightText,
    inverseOnSurface = Navy,
    outline = NightOutline,
    outlineVariant = Color(0xFF1E293B),
    error = ErrorRedNight,
    onError = Night,
    surfaceBright = NightHighest,
    surfaceDim = Night,
    surfaceContainerLowest = Color(0xFF070C16),
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightContainer,
    surfaceContainerHigh = NightHigh,
    surfaceContainerHighest = NightHighest,
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun WifiScanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
