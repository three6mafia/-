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
import com.example.model.AppAccentTheme
import com.example.model.ShiftColorPreset
import com.example.model.ShiftIconPreset
import com.example.model.ShiftKind
import com.example.model.ShiftTypeTimeConfig

@Immutable
data class ShiftPalette(
    val container: Color,
    val content: Color,
    val accent: Color,
)

fun ShiftColorPreset.toPalette(isDark: Boolean): ShiftPalette =
    if (isDark) {
        ShiftPalette(
            container = Color(darkContainerHex),
            content = Color(darkContentHex),
            accent = Color(accentHex),
        )
    } else {
        ShiftPalette(
            container = Color(lightContainerHex),
            content = Color(lightContentHex),
            accent = Color(accentHex),
        )
    }

@Immutable
data class ShiftThemeColors(
    val isDark: Boolean = false,
    val palettes: Map<ShiftKind, ShiftPalette> = emptyMap(),
    val icons: Map<ShiftKind, ShiftIconPreset> = emptyMap(),
) {
    val day: ShiftPalette get() = forKind(ShiftKind.DAY)
    val night: ShiftPalette get() = forKind(ShiftKind.NIGHT)
    val full24: ShiftPalette get() = forKind(ShiftKind.FULL_24H)
    val regular8: ShiftPalette get() = forKind(ShiftKind.REGULAR_8H)
    val overtime: ShiftPalette get() = forKind(ShiftKind.OVERTIME)
    val vacation: ShiftPalette get() = forKind(ShiftKind.VACATION)
    val sickLeave: ShiftPalette get() = forKind(ShiftKind.SICK_LEAVE)
    val dayOff: ShiftPalette get() = forKind(ShiftKind.OFF)

    fun forKind(kind: ShiftKind): ShiftPalette =
        palettes[kind] ?: ShiftColorPreset.defaultFor(kind).toPalette(isDark)

    fun iconForKind(kind: ShiftKind): ShiftIconPreset =
        icons[kind] ?: ShiftIconPreset.defaultFor(kind)
}

val LocalShiftColors = staticCompositionLocalOf { ShiftThemeColors() }

private fun buildLightColorScheme(accent: AppAccentTheme) = lightColorScheme(
    primary = Color(accent.primaryLightHex),
    onPrimary = OnTealPrimaryLight,
    primaryContainer = Color(accent.containerLightHex),
    onPrimaryContainer = Color(accent.onContainerLightHex),
    secondary = SlateSecondaryLight,
    onSecondary = OnSlateSecondaryLight,
    secondaryContainer = SlateContainerLight,
    onSecondaryContainer = OnSlateContainerLight,
    tertiary = AmberTertiaryLight,
    onTertiary = OnAmberTertiaryLight,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = OnAmberContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = ErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
)

private fun buildDarkColorScheme(accent: AppAccentTheme) = darkColorScheme(
    primary = Color(accent.primaryDarkHex),
    onPrimary = OnTealPrimaryDark,
    primaryContainer = Color(accent.containerDarkHex),
    onPrimaryContainer = Color(accent.onContainerDarkHex),
    secondary = SlateSecondaryDark,
    onSecondary = OnSlateSecondaryDark,
    secondaryContainer = SlateContainerDark,
    onSecondaryContainer = OnSlateContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = OnAmberTertiaryDark,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = OnAmberContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

enum class ThemePreference(val labelKk: String) {
    SYSTEM("Жүйелік"),
    LIGHT("Ашық"),
    DARK("Қараңғы"),
}

@Composable
fun JumysKestesiTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    accentTheme: AppAccentTheme = AppAccentTheme.TEAL,
    shiftTypeConfigs: Map<ShiftKind, ShiftTypeTimeConfig> = emptyMap(),
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }
    val colorScheme = if (darkTheme) buildDarkColorScheme(accentTheme) else buildLightColorScheme(accentTheme)
    val palettes = ShiftKind.entries.associateWith { kind ->
        val preset = shiftTypeConfigs[kind]?.colorPreset ?: ShiftColorPreset.defaultFor(kind)
        preset.toPalette(darkTheme)
    }
    val icons = ShiftKind.entries.associateWith { kind ->
        shiftTypeConfigs[kind]?.iconPreset ?: ShiftIconPreset.defaultFor(kind)
    }
    val shiftColors = ShiftThemeColors(
        isDark = darkTheme,
        palettes = palettes,
        icons = icons,
    )

    CompositionLocalProvider(LocalShiftColors provides shiftColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
