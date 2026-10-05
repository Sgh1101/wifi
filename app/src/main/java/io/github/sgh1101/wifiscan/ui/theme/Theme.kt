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

private val LightColors = lightColorScheme(
    primary = Blue,
    onPrimary = Color.White,
    primaryContainer = Sky,
    onPrimaryContainer = BlueDark,
    inversePrimary = NightBlue,
    secondary = BlueDark,
    onSecondary = Color.White,
    secondaryContainer = Sky,
    onSecondaryContainer = BlueDark,
    // 주황은 경고(헷갈리는 글자)에만 써요.
    tertiary = Amber,
    onTertiary = Color.White,
    tertiaryContainer = AmberSoft,
    onTertiaryContainer = AmberText,
    background = Color.White,
    onBackground = Navy,
    surface = Color.White,
    onSurface = Navy,
    surfaceVariant = Sky,
    onSurfaceVariant = Slate600,
    surfaceTint = Blue,
    inverseSurface = Navy,
    inverseOnSurface = Color.White,
    outline = Slate300,
    outlineVariant = Slate200,
    error = ErrorRed,
    onError = Color.White,
    surfaceBright = Color.White,
    surfaceDim = Slate200,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Slate50,
    surfaceContainerHighest = Slate100,
)

private val DarkColors = darkColorScheme(
    primary = NightBlue,
    onPrimary = Night,
    primaryContainer = NightCard,
    onPrimaryContainer = NightOnCard,
    inversePrimary = Blue,
    secondary = NightBlue,
    onSecondary = Night,
    secondaryContainer = NightCard,
    onSecondaryContainer = NightOnCard,
    tertiary = Amber,
    onTertiary = Night,
    tertiaryContainer = AmberNightSoft,
    onTertiaryContainer = AmberNightText,
    background = Night,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightCard,
    onSurfaceVariant = NightTextSoft,
    surfaceTint = NightBlue,
    inverseSurface = NightText,
    inverseOnSurface = Navy,
    outline = NightOutline,
    outlineVariant = Color(0xFF1E293B),
    error = ErrorRedNight,
    onError = Night,
    surfaceBright = Color(0xFF22324F),
    surfaceDim = Night,
    surfaceContainerLowest = Color(0xFF070C16),
    surfaceContainerLow = NightSurface,
    surfaceContainer = Color(0xFF132038),
    surfaceContainerHigh = Color(0xFF182742),
    surfaceContainerHighest = Color(0xFF1E2F4D),
)

private val AppShapes = Shapes(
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
