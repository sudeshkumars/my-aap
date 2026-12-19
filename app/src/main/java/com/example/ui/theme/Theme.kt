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

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

@Immutable
data class KrewtideExtendedColors(
    val isDark: Boolean,
    val heroSurface: Color,
    val electricLime: Color,
    val onElectricLime: Color,
    val electricLimeSoft: Color,
    val onElectricLimeSoft: Color,
    val categoryOrange: Color,
    val onCategoryOrange: Color,
    val categoryOrangeSoft: Color,
    val onCategoryOrangeSoft: Color,
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
)

val LocalKrewtideColors = staticCompositionLocalOf {
    KrewtideExtendedColors(
        isDark = false,
        heroSurface = LightHeroSurface,
        electricLime = ElectricLime,
        onElectricLime = OnElectricLime,
        electricLimeSoft = ElectricLimeSoft,
        onElectricLimeSoft = OnElectricLimeSoft,
        categoryOrange = CategoryOrange,
        onCategoryOrange = OnCategoryOrange,
        categoryOrangeSoft = CategoryOrangeSoft,
        onCategoryOrangeSoft = OnCategoryOrangeSoft,
        success = SuccessGreen,
        onSuccess = OnSuccessGreen,
        successContainer = SuccessContainer,
        onSuccessContainer = OnSuccessContainer,
        warning = WarningAmber,
        onWarning = OnWarningAmber,
    )
}

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
)

val KrewtideShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

object KrewtideThemeTokens {
    val colors: KrewtideExtendedColors
        @Composable get() = LocalKrewtideColors.current
}

@Composable
fun KrewtideTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        KrewtideExtendedColors(
            isDark = true,
            heroSurface = DarkHeroSurface,
            electricLime = ElectricLime,
            onElectricLime = OnElectricLime,
            electricLimeSoft = Color(0xFF2B3C00),
            onElectricLimeSoft = Color(0xFFD7FF82),
            categoryOrange = CategoryOrange,
            onCategoryOrange = Color(0xFF1A100C),
            categoryOrangeSoft = Color(0xFF472112),
            onCategoryOrangeSoft = Color(0xFFFFB59D),
            success = Color(0xFF6DD58C),
            onSuccess = Color(0xFF003919),
            successContainer = Color(0xFF14532D),
            onSuccessContainer = Color(0xFFDCFCE7),
            warning = Color(0xFFFBBF24),
            onWarning = Color(0xFF3B2400),
        )
    } else {
        KrewtideExtendedColors(
            isDark = false,
            heroSurface = LightHeroSurface,
            electricLime = ElectricLime,
            onElectricLime = OnElectricLime,
            electricLimeSoft = ElectricLimeSoft,
            onElectricLimeSoft = OnElectricLimeSoft,
            categoryOrange = CategoryOrange,
            onCategoryOrange = OnCategoryOrange,
            categoryOrangeSoft = CategoryOrangeSoft,
            onCategoryOrangeSoft = OnCategoryOrangeSoft,
            success = SuccessGreen,
            onSuccess = OnSuccessGreen,
            successContainer = SuccessContainer,
            onSuccessContainer = OnSuccessContainer,
            warning = WarningAmber,
            onWarning = OnWarningAmber,
        )
    }

    CompositionLocalProvider(LocalKrewtideColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KrewtideTypography,
            shapes = KrewtideShapes,
            content = content,
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) = KrewtideTheme(darkTheme = darkTheme, content = content)
