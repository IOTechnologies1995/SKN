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
    ALL("All (60)"),
    RINGTONE("Ringtones (30)"),
    NOTIFICATION("Notifications (30)")
}

enum class WallpaperTarget(val label: String) {
    HOME("Home Screen"),
    LOCK("Lock Screen"),
    BOTH("Home & Lock")
}

enum class WallpaperColorVariant(
    val id: String,
    val label: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val backgroundColor: Color,
    val hueShiftDegrees: Float,
    val saturationScale: Float = 1.0f,
    val invertLight: Boolean = false
) {
    ORIGINAL(
        id = "original",
        label = "Original",
        primaryColor = Color(0xFF00E5FF),
        secondaryColor = Color(0xFFF4F7FA),
        backgroundColor = Color(0xFF07090C),
        hueShiftDegrees = 0f
    ),
    SL8_CYAN(
        id = "sl8_cyan",
        label = "SL8 Cyan",
        primaryColor = Color(0xFF00E5FF),
        secondaryColor = Color(0xFFF4F7FA),
        backgroundColor = Color(0xFF07090C),
        hueShiftDegrees = 0f,
        saturationScale = 1.15f
    ),
    SL8_FROST(
        id = "sl8_frost",
        label = "Frost",
        primaryColor = Color(0xFF0097B2),
        secondaryColor = Color(0xFF141B24),
        backgroundColor = Color(0xFFF0F4F8),
        hueShiftDegrees = 0f,
        saturationScale = 0.9f,
        invertLight = true
    ),
    AMBER_CORE(
        id = "amber_core",
        label = "Amber",
        primaryColor = Color(0xFFFFB300),
        secondaryColor = Color(0xFFF5F2EC),
        backgroundColor = Color(0xFF0A0908),
        hueShiftDegrees = -142f,
        saturationScale = 1.2f
    ),
    CRIMSON_PULSE(
        id = "crimson_pulse",
        label = "Crimson",
        primaryColor = Color(0xFFFF2A55),
        secondaryColor = Color(0xFFF5F7FA),
        backgroundColor = Color(0xFF080608),
        hueShiftDegrees = 158f,
        saturationScale = 1.25f
    ),
    PHOSPHOR(
        id = "phosphor",
        label = "Phosphor",
        primaryColor = Color(0xFF00E676),
        secondaryColor = Color(0xFFEDF7F2),
        backgroundColor = Color(0xFF060A08),
        hueShiftDegrees = -48f,
        saturationScale = 1.2f
    ),
    ULTRAVIOLET(
        id = "ultraviolet",
        label = "Violet",
        primaryColor = Color(0xFFB388FF),
        secondaryColor = Color(0xFF64FFDA),
        backgroundColor = Color(0xFF08070F),
        hueShiftDegrees = 78f,
        saturationScale = 1.18f
    ),
    TITANIUM(
        id = "titanium",
        label = "Titanium",
        primaryColor = Color(0xFFEBF2F7),
        secondaryColor = Color(0xFF8A99AA),
        backgroundColor = Color(0xFF060709),
        hueShiftDegrees = 0f,
        saturationScale = 0.0f
    );

    companion object {
        fun fromId(id: String?): WallpaperColorVariant =
            entries.firstOrNull { it.id == id } ?: ORIGINAL
    }
}

enum class ProceduralWallStyle {
    SL8_BLUEPRINT_GRID,
    CARBON_ISO_WAVE,
    HEX_ARMOR_CORE,
    MONOLITH_STEALTH,
    AMBER_REACTOR,
    CRIMSON_BLADE,
    PHOSPHOR_MATRIX,
    ULTRAVIOLET_PRISM,
    ORBITAL_RADAR,
    CIRCUIT_CONDUIT,
    NEON_CANYON,
    CYBER_SOLAR_DISC,
    SHATTER_POLY,
    VECTOR_TUNNEL,
    SONAR_CONCENTRIC,
    DATA_PILLARS,
    CRYSTAL_LATTICE,
    HORIZON_LASER,
    CHEVRON_ARMOR,
    QUANTUM_GYRO,
    TITANIUM_WEAVE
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
    ORBITAL_HUD_CORE,
    DATA_STREAM_SL8,
    QUANTUM_WAVEFIELD,
    HEX_PULSE_LATTICE,
    FROST_PRISM_DRIFT,
    CYBER_TUNNEL_WARP,
    NEURAL_CONSTELLATION,
    SONAR_RADAR_SWEEP,
    AUDIO_SPECTRUM_BARS,
    CIRCUIT_PULSE_TRACES,
    PARTICLE_VORTEX,
    CHEVRON_VELOCITY,
    DIGITAL_AURORA,
    MATRIX_GLYPH_CELLS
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

data class SynthNote(
    val startSec: Float,
    val durationSec: Float,
    val freqHz: Double,
    val gain: Double = 0.60,
    val fmIndex: Double = 1.2,
    val fmRatio: Double = 2.0,
    val subOctave: Double = 0.22
)

data class ToneSynthRecipe(
    val notes: List<SynthNote>,
    val delaySec: Double = 0.145,
    val delayFeedback: Double = 0.24,
    val shimmerGain: Double = 0.22,
    val decayRate: Double = 2.4
)

data class AudioToneItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: AudioCategory,
    val durationSec: Float,
    val bpmOrFreqLabel: String,
    val themeTag: SknThemePreset,
    val recipe: ToneSynthRecipe,
    val accentColor: Color,
    val waveformBars: List<Float>,
    val featured: Boolean = false
)
