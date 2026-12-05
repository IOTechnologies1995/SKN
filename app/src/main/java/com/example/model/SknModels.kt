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
    KINETIC_MOIRE,
    GRAVITY_WELL,
    HOLO_TOPOGRAPHY,
    PLASMA_FILAMENT,
    ZERO_G_SPHERES,
    CHROME_KALEIDOSCOPE,
    PULSE_WAVEGUIDE,
    CYBER_KINTSUGI,
    AETHER_PORTAL,
    FRACTAL_PYLON,
    STELLAR_DRIFT,
    LIQUID_RIBBONS,
    TACTICAL_COMPASS,
    PRISM_CAUSTICS,
    ISOMETRIC_CITY,
    WARP_HORIZON,
    AUDIO_MANDALA,
    FROST_ORIGAMI,
    OBSIDIAN_ECLIPSE,
    LASER_LATTICE,
    SOLAR_FLARE_RING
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
    DIGITAL_AURORA,
    LIQUID_MERCURY_BLOB,
    HYPER_STARFIELD,
    BIOLUM_JELLY_TENDRILS,
    GRAVITY_ORBIT_SWARM,
    KALEIDO_PRISM_SPIN,
    CYBER_RAIN_RIPPLES,
    DNA_DOUBLE_HELIX,
    PLASMA_ELECTRIC_ARCS,
    SOLAR_CORONA_ECLIPSE,
    HOLO_TOPO_TERRAIN,
    PENDULUM_WAVE_SYNC,
    FIREFLY_NEURAL_DRIFT,
    KINETIC_RING_PORTAL,
    FROST_CRYSTAL_SNOW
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
    val subOctave: Double = 0.22,
    val freqEndHz: Double? = null,
    val detuneCents: Double = 0.0,
    val harmonicMix: Double = 0.0,
    val attackSec: Double = 0.008
)

data class ToneSynthRecipe(
    val notes: List<SynthNote>,
    val delaySec: Double = 0.145,
    val delayFeedback: Double = 0.24,
    val shimmerGain: Double = 0.22,
    val decayRate: Double = 2.4,
    val echo2Sec: Double = 0.0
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
