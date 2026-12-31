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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val OneUiDarkColorScheme = darkColorScheme(
    primary = OneUiDarkAccent,
    onPrimary = Color(0xFF0A1633),
    primaryContainer = OneUiDarkAccentSoft,
    onPrimaryContainer = OneUiDarkAccent,
    secondary = OneUiDarkAccent,
    onSecondary = Color(0xFF0A1633),
    secondaryContainer = Color(0xFF282A32),
    onSecondaryContainer = OneUiDarkTextPrimary,
    background = OneUiDarkBg,
    onBackground = OneUiDarkTextPrimary,
    surface = OneUiDarkSurface,
    onSurface = OneUiDarkTextPrimary,
    surfaceVariant = OneUiDarkBgSecondary,
    onSurfaceVariant = OneUiDarkTextSecondary,
    outline = OneUiDarkDivider,
    outlineVariant = Color(0xFF27282E),
    error = Color(0xFFF87171),
    onError = Color(0xFF3F0A0A),
    errorContainer = Color(0xFF45161B),
    onErrorContainer = Color(0xFFFCA5A5),
)

private val OneUiLightColorScheme = lightColorScheme(
    primary = OneUiLightAccent,
    onPrimary = Color.White,
    primaryContainer = OneUiLightAccentSoft,
    onPrimaryContainer = OneUiLightAccent,
    secondary = OneUiLightAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFECEEF3),
    onSecondaryContainer = OneUiLightTextPrimary,
    background = OneUiLightBgSecondary,
    onBackground = OneUiLightTextPrimary,
    surface = OneUiLightSurface,
    onSurface = OneUiLightTextPrimary,
    surfaceVariant = Color(0xFFF0F1F5),
    onSurfaceVariant = OneUiLightTextSecondary,
    outline = OneUiLightDivider,
    outlineVariant = Color(0xFFF0F0F2),
    error = CallRed,
    onError = Color.White,
    errorContainer = CallRedSoft,
    onErrorContainer = Color(0xFF991B1B),
)

val OneUiShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Immutable
data class OneUiExtendedColors(
    val canvasBackground: Color,
    val cardSurface: Color,
    val subtleSurface: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSoft: Color,
    val isDark: Boolean,
)

val LocalOneUiColors = staticCompositionLocalOf {
    OneUiExtendedColors(
        canvasBackground = OneUiLightBgSecondary,
        cardSurface = OneUiLightSurface,
        subtleSurface = OneUiLightBg,
        divider = OneUiLightDivider,
        textPrimary = OneUiLightTextPrimary,
        textSecondary = OneUiLightTextSecondary,
        accent = OneUiLightAccent,
        accentSoft = OneUiLightAccentSoft,
        isDark = false,
    )
}

@Composable
fun OneUiPhoneTheme(
    themeMode: String = "SYSTEM",
    languageCode: String = "ar",
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) OneUiDarkColorScheme else OneUiLightColorScheme
    val extendedColors = if (isDark) {
        OneUiExtendedColors(
            canvasBackground = OneUiDarkBg,
            cardSurface = OneUiDarkSurface,
            subtleSurface = OneUiDarkBgSecondary,
            divider = OneUiDarkDivider,
            textPrimary = OneUiDarkTextPrimary,
            textSecondary = OneUiDarkTextSecondary,
            accent = OneUiDarkAccent,
            accentSoft = OneUiDarkAccentSoft,
            isDark = true,
        )
    } else {
        OneUiExtendedColors(
            canvasBackground = OneUiLightBgSecondary,
            cardSurface = OneUiLightSurface,
            subtleSurface = OneUiLightBg,
            divider = OneUiLightDivider,
            textPrimary = OneUiLightTextPrimary,
            textSecondary = OneUiLightTextSecondary,
            accent = OneUiLightAccent,
            accentSoft = OneUiLightAccentSoft,
            isDark = false,
        )
    }

    val layoutDirection = if (languageCode == "en") LayoutDirection.Ltr else LayoutDirection.Rtl

    CompositionLocalProvider(
        LocalOneUiColors provides extendedColors,
        LocalLayoutDirection provides layoutDirection,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = OneUiTypography,
            shapes = OneUiShapes,
            content = content,
        )
    }
}
