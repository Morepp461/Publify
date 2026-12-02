package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

val PublifyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PublifyTheme(
    themePresetId: String = "ocean_blue",
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val preset = PublifyThemes.byId(themePresetId)
    val colorScheme = if (darkTheme) {
        PublifyThemes.darkScheme(preset)
    } else {
        PublifyThemes.lightScheme(preset)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PublifyTypography,
        shapes = PublifyShapes,
        content = content
    )
}
