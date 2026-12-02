package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.SknThemePreset

enum class StoreTab(val label: String) {
    DISCOVER("Discover"),
    WALLPAPERS("Walls"),
    LIVE("Live"),
    AUDIO("Audio"),
    VAULT("Vault")
}

enum class AudioCategory(val label: String) {
    ALL("All Audio"),
    RINGTONE("Ringtones"),
    NOTIFICATION("Notifications")
}

enum class WallpaperTarget(val label: String) {
    HOME("Home Screen"),
    LOCK("Lock Screen"),
    BOTH("Home & Lock")
}

enum class ProceduralWallStyle {
    SL8_BLUEPRINT_GRID,
    CARBON_ISO_WAVE,
    HEX_ARMOR_CORE,
    MONOLITH_STEALTH,
    AMBER_REACTOR,
    CRIMSON_BLADE,
    PHOSPHOR_MATRIX,
    ULTRAVIOLET_PRISM
}

sealed class WallpaperSource {
    data class DrawableAsset(@DrawableRes val resId: Int) : WallpaperSource()
    data class Procedural(
        val style: ProceduralWallStyle,
        val primaryColor: Color,
        val secondaryColor: Color,
        val backgroundColor: Color
    ) : WallpaperSource()
}

data class WallpaperItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val resolution: String,
    val themeTag: SknThemePreset,
    val source: WallpaperSource,
    val accentColor: Color,
    val featured: Boolean = false
)

enum class LiveWallpaperShader {
    CYBER_GRID_HORIZON,
    DATA_STREAM_SL8,
    ORBITAL_HUD_CORE,
    QUANTUM_WAVEFIELD,
    HEX_PULSE_LATTICE,
    FROST_PRISM_DRIFT
}

data class LiveWallpaperItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val fpsLabel: String,
    val themeTag: SknThemePreset,
    val shader: LiveWallpaperShader,
    val primaryColor: Color,
    val secondaryColor: Color,
    val backgroundColor: Color,
    val featured: Boolean = false
)

enum class SynthTonePattern {
    // Ringtones
    SL8_GENESIS,
    CYBER_PROTOCOL,
    TITANIUM_PULSE,
    NEON_DRIFT,
    APEX_SIGNAL,
    FROST_CHIME,
    REDLINE_DRIVE,
    ZERO_LATENCY,
    // Notification tones
    SL8_PING,
    LINK_SYNC,
    DATA_DROP,
    CORE_ALERT,
    CIPHER_CLICK,
    PULSE_ECHO,
    PRISM_SPARK,
    NODE_ONLINE
}

data class AudioToneItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: AudioCategory,
    val durationSec: Float,
    val bpmOrFreqLabel: String,
    val themeTag: SknThemePreset,
    val pattern: SynthTonePattern,
    val accentColor: Color,
    val waveformBars: List<Float>,
    val featured: Boolean = false
)
