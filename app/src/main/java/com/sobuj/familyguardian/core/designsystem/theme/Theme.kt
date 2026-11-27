package com.sobuj.familyguardian.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sobuj.familyguardian.core.model.ThemeMode

private val LightColors = lightColorScheme(
    primary = Emerald700,
    onPrimary = Color.White,
    primaryContainer = Emerald100,
    onPrimaryContainer = Emerald900,
    secondary = SlateBlue500,
    onSecondary = Color.White,
    secondaryContainer = SlateBlue100,
    onSecondaryContainer = SlateBlue900,
    tertiary = Amber500,
    onTertiary = Slate900,
    error = Red600,
    onError = Color.White,
    errorContainer = Red100,
    onErrorContainer = Red900,
    background = Gray50,
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Gray200,
    onSurfaceVariant = Slate500,
    outline = Slate300,
    outlineVariant = Gray250,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Gray100,
    surfaceContainer = Gray150,
    surfaceContainerHigh = Gray200,
    surfaceContainerHighest = Gray250,
)

private val DarkColors = darkColorScheme(
    primary = Emerald400,
    onPrimary = Emerald950,
    primaryContainer = Emerald900,
    onPrimaryContainer = Emerald100,
    secondary = SlateBlue200,
    onSecondary = SlateBlue900,
    secondaryContainer = SlateBlue800,
    onSecondaryContainer = SlateBlue100,
    tertiary = Amber300,
    onTertiary = Amber900,
    error = Red400,
    onError = Red900,
    errorContainer = RedDarkContainer,
    onErrorContainer = Red100,
    background = MidnightNavy,
    onBackground = Slate200,
    surface = MidnightNavy,
    onSurface = Slate200,
    surfaceVariant = Navy700,
    onSurfaceVariant = Slate400,
    outline = Navy600,
    outlineVariant = Navy700,
    surfaceContainerLowest = NavyDeepest,
    surfaceContainerLow = Navy900,
    surfaceContainer = Navy800,
    surfaceContainerHigh = Navy700,
    surfaceContainerHighest = Navy600,
)

private val AmoledColors = DarkColors.copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceVariant = Color(0xFF1F1F1F),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0A0A0A),
    surfaceContainer = Color(0xFF101010),
    surfaceContainerHigh = Color(0xFF171717),
    surfaceContainerHighest = Color(0xFF1F1F1F),
    outline = Color(0xFF2E2E2E),
    outlineVariant = Color(0xFF1F1F1F),
)

/** Semantic colors that Material 3 does not provide: warning and emergency. */
@Immutable
data class GuardianExtendedColors(
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val emergency: Color,
    val onEmergency: Color,
    val emergencyContainer: Color,
    val onEmergencyContainer: Color,
)

private val LightExtendedColors = GuardianExtendedColors(
    warning = Amber500,
    onWarning = Slate900,
    warningContainer = Amber100,
    onWarningContainer = Amber900,
    emergency = Red600,
    onEmergency = Color.White,
    emergencyContainer = Red100,
    onEmergencyContainer = Red900,
)

private val DarkExtendedColors = GuardianExtendedColors(
    warning = Amber300,
    onWarning = Amber900,
    warningContainer = AmberDarkContainer,
    onWarningContainer = Amber100,
    emergency = Red600,
    onEmergency = Color.White,
    emergencyContainer = RedDarkContainer,
    onEmergencyContainer = Red100,
)

private val LocalGuardianColors = staticCompositionLocalOf { LightExtendedColors }

private val GuardianShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun FamilyGuardianTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val darkTheme = themeMode.isDark(isSystemInDarkTheme())
    val colorScheme = when {
        themeMode == ThemeMode.AMOLED -> AmoledColors
        darkTheme -> DarkColors
        else -> LightColors
    }
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalGuardianColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GuardianTypography,
            shapes = GuardianShapes,
            content = content,
        )
    }
}

object GuardianTheme {
    val extendedColors: GuardianExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalGuardianColors.current
}
