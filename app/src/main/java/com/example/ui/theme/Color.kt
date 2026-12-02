package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

enum class SknThemePreset(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val isDark: Boolean,
    val accentHex: Color,
    val surfacePreview: Color,
    val secondaryPreview: Color
) {
    SL8_CYAN(
        id = "sl8_cyan",
        displayName = "SL8 Cyan",
        subtitle = "Flagship SL8 OS",
        isDark = true,
        accentHex = Color(0xFF00E5FF),
        surfacePreview = Color(0xFF07090C),
        secondaryPreview = Color(0xFFF4F7FA)
    ),
    SL8_FROST(
        id = "sl8_frost",
        displayName = "SL8 Frost",
        subtitle = "Daylight Cyber",
        isDark = false,
        accentHex = Color(0xFF009BB8),
        surfacePreview = Color(0xFFF4F7FA),
        secondaryPreview = Color(0xFF10151C)
    ),
    AMBER_CORE(
        id = "amber_core",
        displayName = "Amber Core",
        subtitle = "Industrial HUD",
        isDark = true,
        accentHex = Color(0xFFFFB300),
        surfacePreview = Color(0xFF0A0908),
        secondaryPreview = Color(0xFFF5F2EC)
    ),
    CRIMSON_PULSE(
        id = "crimson_pulse",
        displayName = "Crimson Pulse",
        subtitle = "Stealth Redline",
        isDark = true,
        accentHex = Color(0xFFFF2A55),
        surfacePreview = Color(0xFF080608),
        secondaryPreview = Color(0xFFF5F7FA)
    ),
    MATRIX_EMERALD(
        id = "matrix_emerald",
        displayName = "Phosphor",
        subtitle = "Terminal Matrix",
        isDark = true,
        accentHex = Color(0xFF00E676),
        surfacePreview = Color(0xFF060A08),
        secondaryPreview = Color(0xFFF0F7F4)
    ),
    ULTRAVIOLET(
        id = "ultraviolet",
        displayName = "Ultraviolet",
        subtitle = "Prism Synth",
        isDark = true,
        accentHex = Color(0xFFB388FF),
        surfacePreview = Color(0xFF08070F),
        secondaryPreview = Color(0xFF64FFDA)
    );

    companion object {
        fun fromId(id: String?): SknThemePreset =
            entries.firstOrNull { it.id == id } ?: SL8_CYAN
    }
}

fun colorSchemeForPreset(preset: SknThemePreset): ColorScheme = when (preset) {
    SknThemePreset.SL8_CYAN -> darkColorScheme(
        primary = Color(0xFF00E5FF),
        onPrimary = Color(0xFF021A20),
        primaryContainer = Color(0xFF003B47),
        onPrimaryContainer = Color(0xFF9CF4FF),
        secondary = Color(0xFFEBF2F7),
        onSecondary = Color(0xFF0C1219),
        secondaryContainer = Color(0xFF1D2631),
        onSecondaryContainer = Color(0xFFE2ECF4),
        tertiary = Color(0xFF8A99AA),
        onTertiary = Color(0xFF0B1016),
        background = Color(0xFF07090C),
        onBackground = Color(0xFFF4F7FA),
        surface = Color(0xFF0D1117),
        onSurface = Color(0xFFF4F7FA),
        surfaceVariant = Color(0xFF161D26),
        onSurfaceVariant = Color(0xFF9BAAB9),
        surfaceContainerLowest = Color(0xFF050709),
        surfaceContainerLow = Color(0xFF0D1117),
        surfaceContainer = Color(0xFF131922),
        surfaceContainerHigh = Color(0xFF1B232F),
        surfaceContainerHighest = Color(0xFF242E3D),
        outline = Color(0xFF334154),
        outlineVariant = Color(0xFF1E2733),
        error = Color(0xFFFF5252),
        onError = Color(0xFF290005)
    )

    SknThemePreset.SL8_FROST -> lightColorScheme(
        primary = Color(0xFF008FA8),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD1F4FB),
        onPrimaryContainer = Color(0xFF002B34),
        secondary = Color(0xFF11161D),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE2E8EF),
        onSecondaryContainer = Color(0xFF141B24),
        tertiary = Color(0xFF566575),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFF2F5F8),
        onBackground = Color(0xFF0C1117),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF0C1117),
        surfaceVariant = Color(0xFFE5ECF2),
        onSurfaceVariant = Color(0xFF4B5968),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF8FAFC),
        surfaceContainer = Color(0xFFEDF2F7),
        surfaceContainerHigh = Color(0xFFE3EAF1),
        surfaceContainerHighest = Color(0xFFD8E1EA),
        outline = Color(0xFFB7C4D1),
        outlineVariant = Color(0xFFD6E0E9),
        error = Color(0xFFD32F2F),
        onError = Color(0xFFFFFFFF)
    )

    SknThemePreset.AMBER_CORE -> darkColorScheme(
        primary = Color(0xFFFFB300),
        onPrimary = Color(0xFF211600),
        primaryContainer = Color(0xFF473100),
        onPrimaryContainer = Color(0xFFFFE099),
        secondary = Color(0xFFF5F2EC),
        onSecondary = Color(0xFF16130F),
        secondaryContainer = Color(0xFF27221C),
        onSecondaryContainer = Color(0xFFECE5DA),
        tertiary = Color(0xFF9C9184),
        onTertiary = Color(0xFF14110E),
        background = Color(0xFF0A0908),
        onBackground = Color(0xFFF6F3EE),
        surface = Color(0xFF12100E),
        onSurface = Color(0xFFF6F3EE),
        surfaceVariant = Color(0xFF1D1A16),
        onSurfaceVariant = Color(0xFFAFA599),
        surfaceContainerLowest = Color(0xFF060505),
        surfaceContainerLow = Color(0xFF12100E),
        surfaceContainer = Color(0xFF181512),
        surfaceContainerHigh = Color(0xFF231F1B),
        surfaceContainerHighest = Color(0xFF2E2924),
        outline = Color(0xFF423B33),
        outlineVariant = Color(0xFF29241F),
        error = Color(0xFFFF5252),
        onError = Color(0xFF290005)
    )

    SknThemePreset.CRIMSON_PULSE -> darkColorScheme(
        primary = Color(0xFFFF2A55),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF4F0718),
        onPrimaryContainer = Color(0xFFFFC1CE),
        secondary = Color(0xFFF4F7FA),
        onSecondary = Color(0xFF140D11),
        secondaryContainer = Color(0xFF281C22),
        onSecondaryContainer = Color(0xFFF0E4E9),
        tertiary = Color(0xFF998C93),
        onTertiary = Color(0xFF140E11),
        background = Color(0xFF080608),
        onBackground = Color(0xFFF5F6F8),
        surface = Color(0xFF110C10),
        onSurface = Color(0xFFF5F6F8),
        surfaceVariant = Color(0xFF1E161C),
        onSurfaceVariant = Color(0xFFB3A4AC),
        surfaceContainerLowest = Color(0xFF050405),
        surfaceContainerLow = Color(0xFF110C10),
        surfaceContainer = Color(0xFF181116),
        surfaceContainerHigh = Color(0xFF241A21),
        surfaceContainerHighest = Color(0xFF30232C),
        outline = Color(0xFF463340),
        outlineVariant = Color(0xFF2A1E26),
        error = Color(0xFFFF7043),
        onError = Color(0xFF290900)
    )

    SknThemePreset.MATRIX_EMERALD -> darkColorScheme(
        primary = Color(0xFF00E676),
        onPrimary = Color(0xFF022010),
        primaryContainer = Color(0xFF044224),
        onPrimaryContainer = Color(0xFFA7FFCE),
        secondary = Color(0xFFEDF7F2),
        onSecondary = Color(0xFF0B1410),
        secondaryContainer = Color(0xFF1A2820),
        onSecondaryContainer = Color(0xFFE0F0E8),
        tertiary = Color(0xFF839B8F),
        onTertiary = Color(0xFF0B130F),
        background = Color(0xFF060A08),
        onBackground = Color(0xFFF0F7F4),
        surface = Color(0xFF0C130F),
        onSurface = Color(0xFFF0F7F4),
        surfaceVariant = Color(0xFF15201A),
        onSurfaceVariant = Color(0xFF98B0A3),
        surfaceContainerLowest = Color(0xFF040705),
        surfaceContainerLow = Color(0xFF0C130F),
        surfaceContainer = Color(0xFF111A15),
        surfaceContainerHigh = Color(0xFF1A2720),
        surfaceContainerHighest = Color(0xFF23342B),
        outline = Color(0xFF31483C),
        outlineVariant = Color(0xFF1D2C24),
        error = Color(0xFFFF5252),
        onError = Color(0xFF290005)
    )

    SknThemePreset.ULTRAVIOLET -> darkColorScheme(
        primary = Color(0xFFB388FF),
        onPrimary = Color(0xFF1B0A38),
        primaryContainer = Color(0xFF392066),
        onPrimaryContainer = Color(0xFFE8DDFF),
        secondary = Color(0xFF64FFDA),
        onSecondary = Color(0xFF02201B),
        secondaryContainer = Color(0xFF1D1A2F),
        onSecondaryContainer = Color(0xFFE8E4FA),
        tertiary = Color(0xFF938DAB),
        onTertiary = Color(0xFF100E1B),
        background = Color(0xFF08070F),
        onBackground = Color(0xFFF3F1FA),
        surface = Color(0xFF100E1B),
        onSurface = Color(0xFFF3F1FA),
        surfaceVariant = Color(0xFF1B182D),
        onSurfaceVariant = Color(0xFFA7A1BF),
        surfaceContainerLowest = Color(0xFF05040A),
        surfaceContainerLow = Color(0xFF100E1B),
        surfaceContainer = Color(0xFF161426),
        surfaceContainerHigh = Color(0xFF211E36),
        surfaceContainerHighest = Color(0xFF2C2847),
        outline = Color(0xFF403A63),
        outlineVariant = Color(0xFF26223D),
        error = Color(0xFFFF5252),
        onError = Color(0xFF290005)
    )
}
