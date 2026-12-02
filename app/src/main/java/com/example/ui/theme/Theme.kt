package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalSknThemePreset = staticCompositionLocalOf { SknThemePreset.SL8_CYAN }

val SknShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SknTheme(
    preset: SknThemePreset = SknThemePreset.SL8_CYAN,
    content: @Composable () -> Unit
) {
    val colorScheme = colorSchemeForPreset(preset)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !preset.isDark
            insetsController.isAppearanceLightNavigationBars = !preset.isDark
        }
    }

    CompositionLocalProvider(LocalSknThemePreset provides preset) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SknTypography,
            shapes = SknShapes,
            content = content
        )
    }
}
