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
import com.example.model.ShiftKind

@Immutable
data class ShiftPalette(
    val container: Color,
    val content: Color,
    val accent: Color,
)

@Immutable
data class ShiftThemeColors(
    val day: ShiftPalette,
    val night: ShiftPalette,
    val full24: ShiftPalette,
    val regular8: ShiftPalette,
    val overtime: ShiftPalette,
    val vacation: ShiftPalette,
    val sickLeave: ShiftPalette,
    val dayOff: ShiftPalette,
) {
    fun forKind(kind: ShiftKind): ShiftPalette = when (kind) {
        ShiftKind.DAY -> day
        ShiftKind.NIGHT -> night
        ShiftKind.FULL_24H -> full24
        ShiftKind.REGULAR_8H -> regular8
        ShiftKind.OVERTIME -> overtime
        ShiftKind.VACATION -> vacation
        ShiftKind.SICK_LEAVE -> sickLeave
        ShiftKind.OFF -> dayOff
    }
}

private val LightShiftColors = ShiftThemeColors(
    day = ShiftPalette(Color(0xFFFEF3C7), Color(0xFF92400E), Color(0xFFF59E0B)),
    night = ShiftPalette(Color(0xFFE0E7FF), Color(0xFF3730A3), Color(0xFF4F46E5)),
    full24 = ShiftPalette(Color(0xFFFFE4E6), Color(0xFF9F1239), Color(0xFFE11D48)),
    regular8 = ShiftPalette(Color(0xFFD1FAE5), Color(0xFF065F46), Color(0xFF059669)),
    overtime = ShiftPalette(Color(0xFFFFEDD5), Color(0xFF9A3412), Color(0xFFEA580C)),
    vacation = ShiftPalette(Color(0xFFE0F2FE), Color(0xFF075985), Color(0xFF0284C7)),
    sickLeave = ShiftPalette(Color(0xFFFCE7F3), Color(0xFF9D174D), Color(0xFFDB2777)),
    dayOff = ShiftPalette(Color(0xFFEEF2F6), Color(0xFF475569), Color(0xFF94A3B8)),
)

private val DarkShiftColors = ShiftThemeColors(
    day = ShiftPalette(Color(0xFF422C08), Color(0xFFFDE68A), Color(0xFFFBBF24)),
    night = ShiftPalette(Color(0xFF1F2256), Color(0xFFC7D2FE), Color(0xFF818CF8)),
    full24 = ShiftPalette(Color(0xFF4C0D1E), Color(0xFFFECDD3), Color(0xFFFB7185)),
    regular8 = ShiftPalette(Color(0xFF083B2E), Color(0xFFA7F3D0), Color(0xFF34D399)),
    overtime = ShiftPalette(Color(0xFF471C07), Color(0xFFFED7AA), Color(0xFFFB923C)),
    vacation = ShiftPalette(Color(0xFF0B324C), Color(0xFFBAE6FD), Color(0xFF38BDF8)),
    sickLeave = ShiftPalette(Color(0xFF4D0D2A), Color(0xFFFBCFE8), Color(0xFFF472B6)),
    dayOff = ShiftPalette(Color(0xFF1E262E), Color(0xFF94A3B8), Color(0xFF64748B)),
)

val LocalShiftColors = staticCompositionLocalOf { LightShiftColors }

private val LightColorScheme = lightColorScheme(
    primary = TealPrimaryLight,
    onPrimary = OnTealPrimaryLight,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = OnTealContainerLight,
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

private val DarkColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = OnTealPrimaryDark,
    primaryContainer = TealContainerDark,
    onPrimaryContainer = OnTealContainerDark,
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
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val shiftColors = if (darkTheme) DarkShiftColors else LightShiftColors

    CompositionLocalProvider(LocalShiftColors provides shiftColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
