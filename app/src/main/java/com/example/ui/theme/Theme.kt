package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

enum class FontSizePreset(val scale: Float, val label: String) {
    COMPACT(0.92f, "Compact"),
    STANDARD(1.0f, "Standard"),
    LARGE(1.12f, "Large")
}

@Immutable
data class ScientificColors(
    val isDark: Boolean,
    val digitKey: Color,
    val functionKey: Color,
    val operatorKey: Color,
    val clearKey: Color,
    val equalsKey: Color,
    val keyBorder: Color,
    val physicsAccent: Color,
    val chemistryAccent: Color,
    val engineeringAccent: Color,
    val solverAccent: Color,
    val graphAccent: Color,
    val displayGlowStart: Color,
    val displayGlowEnd: Color
)

private val DarkScientificColors = ScientificColors(
    isDark = true,
    digitKey = CalcKeyDigitDark,
    functionKey = CalcKeyFunctionDark,
    operatorKey = CalcKeyOperatorDark,
    clearKey = CalcKeyClearDark,
    equalsKey = CalcKeyEqualsDark,
    keyBorder = Color(0xFF283757),
    physicsAccent = PhysicsAccentDark,
    chemistryAccent = ChemistryAccentDark,
    engineeringAccent = EngineeringAccentDark,
    solverAccent = SolverAccentDark,
    graphAccent = GraphAccentDark,
    displayGlowStart = Color(0xFF0D172B),
    displayGlowEnd = Color(0xFF132240)
)

private val LightScientificColors = ScientificColors(
    isDark = false,
    digitKey = CalcKeyDigitLight,
    functionKey = CalcKeyFunctionLight,
    operatorKey = CalcKeyOperatorLight,
    clearKey = CalcKeyClearLight,
    equalsKey = CalcKeyEqualsLight,
    keyBorder = Color(0xFFDCE4F2),
    physicsAccent = PhysicsAccentLight,
    chemistryAccent = ChemistryAccentLight,
    engineeringAccent = EngineeringAccentLight,
    solverAccent = SolverAccentLight,
    graphAccent = GraphAccentLight,
    displayGlowStart = Color(0xFFFFFFFF),
    displayGlowEnd = Color(0xFFF0F6FF)
)

val LocalScientificColors = staticCompositionLocalOf { DarkScientificColors }

private val DarkColorScheme = darkColorScheme(
    primary = BluePrimaryDark,
    onPrimary = BlueOnPrimaryDark,
    primaryContainer = BlueContainerDark,
    onPrimaryContainer = BlueOnContainerDark,
    secondary = CyanSecondaryDark,
    onSecondary = CyanOnSecondaryDark,
    secondaryContainer = CyanContainerDark,
    onSecondaryContainer = CyanOnContainerDark,
    tertiary = EmeraldTertiaryDark,
    onTertiary = EmeraldOnTertiaryDark,
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = EmeraldOnContainerDark,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer
)

private val LightColorScheme = lightColorScheme(
    primary = BluePrimaryLight,
    onPrimary = BlueOnPrimaryLight,
    primaryContainer = BlueContainerLight,
    onPrimaryContainer = BlueOnContainerLight,
    secondary = CyanSecondaryLight,
    onSecondary = CyanOnSecondaryLight,
    secondaryContainer = CyanContainerLight,
    onSecondaryContainer = CyanOnContainerLight,
    tertiary = EmeraldTertiaryLight,
    onTertiary = EmeraldOnTertiaryLight,
    tertiaryContainer = EmeraldContainerLight,
    onTertiaryContainer = EmeraldOnContainerLight,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SmartCalcTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    fontSizePreset: FontSizePreset = FontSizePreset.STANDARD,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme
    val scientificColors = if (useDark) DarkScientificColors else LightScientificColors

    CompositionLocalProvider(LocalScientificColors provides scientificColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = createAppTypography(fontSizePreset.scale),
            shapes = AppShapes,
            content = content
        )
    }
}
