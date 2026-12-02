package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class PublifyThemePreset(
    val id: String,
    val label: String,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val lightPrimaryContainer: Color,
    val darkPrimaryContainer: Color
)

object PublifyThemes {
    val OceanBlue = Color(0xFF168BDB)
    val SuccessGreen = Color(0xFF16A34A)
    val WarningAmber = Color(0xFFD97706)
    val DangerRed = Color(0xFFDC2626)
    val InfoCyan = Color(0xFF0284C7)

    val presets: List<PublifyThemePreset> = listOf(
        PublifyThemePreset(
            id = "ocean_blue",
            label = "Ocean Blue",
            primary = Color(0xFF168BDB),
            secondary = Color(0xFF0E7490),
            tertiary = Color(0xFF0284C7),
            lightPrimaryContainer = Color(0xFFD9EEFC),
            darkPrimaryContainer = Color(0xFF0B4670)
        ),
        PublifyThemePreset(
            id = "emerald_pulse",
            label = "Emerald Pulse",
            primary = Color(0xFF0F9D58),
            secondary = Color(0xFF0D9488),
            tertiary = Color(0xFF16A34A),
            lightPrimaryContainer = Color(0xFFD1FAE5),
            darkPrimaryContainer = Color(0xFF065F46)
        ),
        PublifyThemePreset(
            id = "cobalt_indigo",
            label = "Cobalt Indigo",
            primary = Color(0xFF4F46E5),
            secondary = Color(0xFF2563EB),
            tertiary = Color(0xFF0EA5E9),
            lightPrimaryContainer = Color(0xFFE0E7FF),
            darkPrimaryContainer = Color(0xFF312E81)
        ),
        PublifyThemePreset(
            id = "coral_sunrise",
            label = "Coral Sunrise",
            primary = Color(0xFFE11D48),
            secondary = Color(0xFFF97316),
            tertiary = Color(0xFFEC4899),
            lightPrimaryContainer = Color(0xFFFFE4E6),
            darkPrimaryContainer = Color(0xFF881337)
        ),
        PublifyThemePreset(
            id = "amber_horizon",
            label = "Amber Horizon",
            primary = Color(0xFFD97706),
            secondary = Color(0xFFB45309),
            tertiary = Color(0xFF0284C7),
            lightPrimaryContainer = Color(0xFFFEF3C7),
            darkPrimaryContainer = Color(0xFF78350F)
        ),
        PublifyThemePreset(
            id = "teal_harbor",
            label = "Teal Harbor",
            primary = Color(0xFF0D9488),
            secondary = Color(0xFF0284C7),
            tertiary = Color(0xFF14B8A6),
            lightPrimaryContainer = Color(0xFFCCFBF1),
            darkPrimaryContainer = Color(0xFF134E4A)
        ),
        PublifyThemePreset(
            id = "slate_graphite",
            label = "Slate Graphite",
            primary = Color(0xFF334155),
            secondary = Color(0xFF168BDB),
            tertiary = Color(0xFF475569),
            lightPrimaryContainer = Color(0xFFE2E8F0),
            darkPrimaryContainer = Color(0xFF1E293B)
        ),
        PublifyThemePreset(
            id = "violet_studio",
            label = "Violet Studio",
            primary = Color(0xFF7C3AED),
            secondary = Color(0xFF4F46E5),
            tertiary = Color(0xFF06B6D4),
            lightPrimaryContainer = Color(0xFFEDE9FE),
            darkPrimaryContainer = Color(0xFF4C1D95)
        ),
        PublifyThemePreset(
            id = "forest_sage",
            label = "Forest Sage",
            primary = Color(0xFF15803D),
            secondary = Color(0xFF0F766E),
            tertiary = Color(0xFF65A30D),
            lightPrimaryContainer = Color(0xFFDCFCE7),
            darkPrimaryContainer = Color(0xFF14532D)
        ),
        PublifyThemePreset(
            id = "crimson_editorial",
            label = "Crimson Editorial",
            primary = Color(0xFFB91C1C),
            secondary = Color(0xFF0F172A),
            tertiary = Color(0xFFD97706),
            lightPrimaryContainer = Color(0xFFFEE2E2),
            darkPrimaryContainer = Color(0xFF7F1D1D)
        )
    )

    fun byId(id: String): PublifyThemePreset =
        presets.firstOrNull { it.id == id } ?: presets.first()

    fun lightScheme(preset: PublifyThemePreset): ColorScheme = lightColorScheme(
        primary = preset.primary,
        onPrimary = Color.White,
        primaryContainer = preset.lightPrimaryContainer,
        onPrimaryContainer = Color(0xFF0A1929),
        secondary = preset.secondary,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE0F2FE),
        onSecondaryContainer = Color(0xFF0C4A6E),
        tertiary = preset.tertiary,
        onTertiary = Color.White,
        background = Color(0xFFF6F8FB),
        onBackground = Color(0xFF0F172A),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF0F172A),
        surfaceVariant = Color(0xFFEEF2F7),
        onSurfaceVariant = Color(0xFF475569),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF8FAFC),
        surfaceContainer = Color(0xFFF1F5F9),
        surfaceContainerHigh = Color(0xFFE2E8F0),
        outline = Color(0xFFCBD5E1),
        outlineVariant = Color(0xFFE2E8F0),
        error = DangerRed,
        onError = Color.White
    )

    fun darkScheme(preset: PublifyThemePreset): ColorScheme = darkColorScheme(
        primary = preset.primary,
        onPrimary = Color.White,
        primaryContainer = preset.darkPrimaryContainer,
        onPrimaryContainer = Color(0xFFE0F2FE),
        secondary = preset.secondary,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF164E63),
        onSecondaryContainer = Color(0xFFCFFAFE),
        tertiary = preset.tertiary,
        onTertiary = Color.White,
        background = Color(0xFF0B1120),
        onBackground = Color(0xFFF1F5F9),
        surface = Color(0xFF111827),
        onSurface = Color(0xFFF8FAFC),
        surfaceVariant = Color(0xFF1E293B),
        onSurfaceVariant = Color(0xFF94A3B8),
        surfaceContainerLowest = Color(0xFF090E1A),
        surfaceContainerLow = Color(0xFF131C2E),
        surfaceContainer = Color(0xFF182235),
        surfaceContainerHigh = Color(0xFF22304A),
        outline = Color(0xFF334155),
        outlineVariant = Color(0xFF1E293B),
        error = Color(0xFFF87171),
        onError = Color(0xFF450A0A)
    )
}
