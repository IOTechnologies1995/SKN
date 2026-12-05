package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.model.AudioToneItem
import com.example.model.LiveWallpaperItem
import com.example.model.LiveWallpaperShader
import com.example.model.ProceduralWallStyle
import com.example.model.WallpaperItem
import com.example.model.WallpaperSource
import com.example.ui.theme.SknThemePreset

object SknCatalog {

    val wallpapers: List<WallpaperItem> = listOf(
        // 1-4: Brand-New Studio 3D Generated Wallpapers
        WallpaperItem(
            id = "wall_v2_01_chrome_singularity",
            title = "Chrome Singularity",
            subtitle = "Floating liquid chrome torus & ferrofluid rim light",
            category = "SL8 Signature",
            resolution = "2160 × 3840",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.DrawableAsset(R.drawable.img_wall_v2_liquid_chrome_1796510042950),
            accentColor = Color(0xFF00E5FF),
            featured = true
        ),
        WallpaperItem(
            id = "wall_v2_02_orbital_spire",
            title = "SL8 Orbital Spire",
            subtitle = "Brutalist titanium megastructure & optical cyan channels",
            category = "SL8 Signature",
            resolution = "2160 × 3840",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.DrawableAsset(R.drawable.img_wall_v2_orbital_spire_1796510043629),
            accentColor = Color(0xFF00E5FF),
            featured = true
        ),
        WallpaperItem(
            id = "wall_v2_03_hyperglass_helix",
            title = "Hyperglass Helix",
            subtitle = "Twisted smoked-glass & titanium ribbon with cyan caustics",
            category = "3D Cyber",
            resolution = "2160 × 3840",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.DrawableAsset(R.drawable.img_wall_v2_prism_vortex_1796510043641),
            accentColor = Color(0xFF38F0FF),
            featured = true
        ),
        WallpaperItem(
            id = "wall_v2_04_cryo_lotus",
            title = "Cryo Lotus",
            subtitle = "Alabaster ceramic & sculpted titanium daylight bloom",
            category = "Light OS",
            resolution = "2160 × 3840",
            themeTag = SknThemePreset.SL8_FROST,
            source = WallpaperSource.DrawableAsset(R.drawable.img_wall_v2_cyber_flora_1796510045141),
            accentColor = Color(0xFF009BB8),
            featured = true
        ),
        // 5-25: 21 Brand-New Creative Procedural HD Wallpapers
        WallpaperItem(
            id = "wall_v2_05_kinetic_moire",
            title = "Kinetic Moire",
            subtitle = "Dual-center optical interference arcs in SL8 cyan",
            category = "Minimal HUD",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.KINETIC_MOIRE, Color(0xFF00E5FF), Color(0xFFEAF3F7), Color(0xFF06090D)),
            accentColor = Color(0xFF00E5FF),
            featured = true
        ),
        WallpaperItem(
            id = "wall_v2_06_gravity_well",
            title = "Gravity Well",
            subtitle = "Warped spacetime wireframe funnel into obsidian core",
            category = "SL8 Signature",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.GRAVITY_WELL, Color(0xFF00E5FF), Color(0xFFB5C7D8), Color(0xFF05080C)),
            accentColor = Color(0xFF00E5FF),
            featured = true
        ),
        WallpaperItem(
            id = "wall_v2_07_holo_topography",
            title = "Holo Topography",
            subtitle = "Elevated cyber contour lines over deep carbon slate",
            category = "Minimal HUD",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.HOLO_TOPOGRAPHY, Color(0xFF00E5FF), Color(0xFF90A4B8), Color(0xFF070A0E)),
            accentColor = Color(0xFF00E5FF)
        ),
        WallpaperItem(
            id = "wall_v2_08_plasma_filament",
            title = "Plasma Filament",
            subtitle = "High-voltage branching ionic streams in electric violet",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.ULTRAVIOLET,
            source = WallpaperSource.Procedural(ProceduralWallStyle.PLASMA_FILAMENT, Color(0xFFB388FF), Color(0xFF64FFDA), Color(0xFF08070F)),
            accentColor = Color(0xFFB388FF)
        ),
        WallpaperItem(
            id = "wall_v2_09_zero_g_spheres",
            title = "Zero-G Orbs",
            subtitle = "Floating brushed chrome spheres with cyan specular rim",
            category = "3D Cyber",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.ZERO_G_SPHERES, Color(0xFF00E5FF), Color(0xFFF4F7FA), Color(0xFF06080B)),
            accentColor = Color(0xFF00E5FF)
        ),
        WallpaperItem(
            id = "wall_v2_10_chrome_kaleidoscope",
            title = "Chrome Kaleidoscope",
            subtitle = "12-fold metallic prism star in silver & ice cyan",
            category = "3D Cyber",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.CHROME_KALEIDOSCOPE, Color(0xFF00E5FF), Color(0xFFEAF3F7), Color(0xFF07090D)),
            accentColor = Color(0xFFEAF3F7)
        ),
        WallpaperItem(
            id = "wall_v2_11_pulse_waveguide",
            title = "Pulse Waveguide",
            subtitle = "Centered harmonic oscilloscope bursts on dark glass",
            category = "Minimal HUD",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.MATRIX_EMERALD,
            source = WallpaperSource.Procedural(ProceduralWallStyle.PULSE_WAVEGUIDE, Color(0xFF00E676), Color(0xFFEDF7F2), Color(0xFF060A08)),
            accentColor = Color(0xFF00E676)
        ),
        WallpaperItem(
            id = "wall_v2_12_cyber_kintsugi",
            title = "Cyber Kintsugi",
            subtitle = "Matte obsidian ceramic fused with glowing gold seams",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.AMBER_CORE,
            source = WallpaperSource.Procedural(ProceduralWallStyle.CYBER_KINTSUGI, Color(0xFFFFB300), Color(0xFFFFF3D6), Color(0xFF0A0908)),
            accentColor = Color(0xFFFFB300)
        ),
        WallpaperItem(
            id = "wall_v2_13_aether_portal",
            title = "Aether Portal",
            subtitle = "Spiraling hexagonal stargate frames in ultraviolet",
            category = "3D Cyber",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.ULTRAVIOLET,
            source = WallpaperSource.Procedural(ProceduralWallStyle.AETHER_PORTAL, Color(0xFFB388FF), Color(0xFF00E5FF), Color(0xFF070610)),
            accentColor = Color(0xFFB388FF)
        ),
        WallpaperItem(
            id = "wall_v2_14_fractal_pylon",
            title = "Fractal Ziggurat",
            subtitle = "Stepped brutalist monolith bathed in razor titanium light",
            category = "Monochrome",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.FRACTAL_PYLON, Color(0xFFEBF2F7), Color(0xFF00E5FF), Color(0xFF060709)),
            accentColor = Color(0xFFEBF2F7)
        ),
        WallpaperItem(
            id = "wall_v2_15_stellar_drift",
            title = "Stellar Chart",
            subtitle = "Orbital starfield map & tilted planetary telemetry rings",
            category = "SL8 Signature",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.STELLAR_DRIFT, Color(0xFF00E5FF), Color(0xFFF4F7FA), Color(0xFF05080E)),
            accentColor = Color(0xFF00E5FF)
        ),
        WallpaperItem(
            id = "wall_v2_16_liquid_ribbons",
            title = "Liquid Silk",
            subtitle = "Flowing vertical metallic ribbons in crimson & white",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.CRIMSON_PULSE,
            source = WallpaperSource.Procedural(ProceduralWallStyle.LIQUID_RIBBONS, Color(0xFFFF2A55), Color(0xFFF5F7FA), Color(0xFF080608)),
            accentColor = Color(0xFFFF2A55)
        ),
        WallpaperItem(
            id = "wall_v2_17_tactical_compass",
            title = "Aero Attitude HUD",
            subtitle = "Precision aerospace pitch ladder & 360-degree dial",
            category = "Minimal HUD",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.TACTICAL_COMPASS, Color(0xFF00E5FF), Color(0xFFDCE7EF), Color(0xFF070A0E)),
            accentColor = Color(0xFF00E5FF)
        ),
        WallpaperItem(
            id = "wall_v2_18_prism_caustics",
            title = "Prism Caustics",
            subtitle = "Optical dispersion rays splitting through frosted crystal",
            category = "Light OS",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_FROST,
            source = WallpaperSource.Procedural(ProceduralWallStyle.PRISM_CAUSTICS, Color(0xFF0097B2), Color(0xFF1A2330), Color(0xFFF2F6FA)),
            accentColor = Color(0xFF0097B2)
        ),
        WallpaperItem(
            id = "wall_v2_19_isometric_city",
            title = "Isometric Skyline",
            subtitle = "Minimal geometric cyber towers with luminous rooftops",
            category = "3D Cyber",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.ISOMETRIC_CITY, Color(0xFF00E5FF), Color(0xFFC8D6E4), Color(0xFF06090D)),
            accentColor = Color(0xFF00E5FF)
        ),
        WallpaperItem(
            id = "wall_v2_20_warp_horizon",
            title = "Light-Speed Burst",
            subtitle = "Radial hyper-velocity star streaks in monochrome silver",
            category = "Monochrome",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.WARP_HORIZON, Color(0xFF00E5FF), Color(0xFFFFFFFF), Color(0xFF05070A)),
            accentColor = Color(0xFFFFFFFF)
        ),
        WallpaperItem(
            id = "wall_v2_21_audio_mandala",
            title = "Harmonic Bloom",
            subtitle = "Radial acoustic frequency petals in emerald phosphor",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.MATRIX_EMERALD,
            source = WallpaperSource.Procedural(ProceduralWallStyle.AUDIO_MANDALA, Color(0xFF00E676), Color(0xFF00E5FF), Color(0xFF060A08)),
            accentColor = Color(0xFF00E676)
        ),
        WallpaperItem(
            id = "wall_v2_22_frost_origami",
            title = "Frost Origami",
            subtitle = "Crisp alabaster folded titanium planes with cyan edge",
            category = "Light OS",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_FROST,
            source = WallpaperSource.Procedural(ProceduralWallStyle.FROST_ORIGAMI, Color(0xFF008FA8), Color(0xFF18222E), Color(0xFFF4F7FA)),
            accentColor = Color(0xFF008FA8)
        ),
        WallpaperItem(
            id = "wall_v2_23_obsidian_eclipse",
            title = "Obsidian Eclipse",
            subtitle = "Pitch-black eclipse sphere & flaring crimson corona",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.CRIMSON_PULSE,
            source = WallpaperSource.Procedural(ProceduralWallStyle.OBSIDIAN_ECLIPSE, Color(0xFFFF2A55), Color(0xFFF8FAFC), Color(0xFF070507)),
            accentColor = Color(0xFFFF2A55)
        ),
        WallpaperItem(
            id = "wall_v2_24_laser_lattice",
            title = "Laser Intersect",
            subtitle = "Volumetric razor light beams crossing dark anodized glass",
            category = "Monochrome",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.LASER_LATTICE, Color(0xFFEAF3F7), Color(0xFF00E5FF), Color(0xFF05070A)),
            accentColor = Color(0xFFEAF3F7)
        ),
        WallpaperItem(
            id = "wall_v2_25_solar_flare_ring",
            title = "Dyson Halo",
            subtitle = "Asymmetric golden orbital ring circling a dark sphere",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.AMBER_CORE,
            source = WallpaperSource.Procedural(ProceduralWallStyle.SOLAR_FLARE_RING, Color(0xFFFFB300), Color(0xFFF5F2EC), Color(0xFF0A0908)),
            accentColor = Color(0xFFFFB300)
        )
    )

    val liveWallpapers: List<LiveWallpaperItem> = listOf(
        // 1. Preserved User Favorite!
        LiveWallpaperItem(
            id = "live_14_digital_aurora",
            title = "Cyber Aurora Ribbon",
            subtitle = "Glowing vertical light curtains swaying in deep space",
            fpsLabel = "60 FPS · AURORA",
            themeTag = SknThemePreset.SL8_CYAN,
            shader = LiveWallpaperShader.DIGITAL_AURORA,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFF00E676),
            backgroundColor = Color(0xFF05080C),
            featured = true
        ),
        // 2-15: 14 Brand-New Creative 60fps Live Shaders
        LiveWallpaperItem(
            id = "live_v2_02_mercury_blob",
            title = "Ferrofluid Mercury",
            subtitle = "Morphing liquid-chrome core reacting to touch & motion",
            fpsLabel = "60 FPS · LIQUID",
            themeTag = SknThemePreset.SL8_CYAN,
            shader = LiveWallpaperShader.LIQUID_MERCURY_BLOB,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFF4F7FA),
            backgroundColor = Color(0xFF06090D),
            featured = true
        ),
        LiveWallpaperItem(
            id = "live_v2_03_hyper_starfield",
            title = "Hyperdrive Starfield",
            subtitle = "True 3D warp starlight streaming with parallax steer",
            fpsLabel = "60 FPS · WARP",
            themeTag = SknThemePreset.SL8_CYAN,
            shader = LiveWallpaperShader.HYPER_STARFIELD,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFFFFFFF),
            backgroundColor = Color(0xFF05070B),
            featured = true
        ),
        LiveWallpaperItem(
            id = "live_v2_04_biolum_tendrils",
            title = "Biolum Tendrils",
            subtitle = "Luminous abyssal cyber filaments drifting smoothly",
            fpsLabel = "60 FPS · ORGANIC",
            themeTag = SknThemePreset.ULTRAVIOLET,
            shader = LiveWallpaperShader.BIOLUM_JELLY_TENDRILS,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFB388FF),
            backgroundColor = Color(0xFF060710),
            featured = true
        ),
        LiveWallpaperItem(
            id = "live_v2_05_gravity_swarm",
            title = "Kepler Orbit Swarm",
            subtitle = "Luminous orbital satellites locking onto your touch",
            fpsLabel = "60 FPS · REACTIVE",
            themeTag = SknThemePreset.AMBER_CORE,
            shader = LiveWallpaperShader.GRAVITY_ORBIT_SWARM,
            primaryColor = Color(0xFFFFB300),
            secondaryColor = Color(0xFFF5F2EC),
            backgroundColor = Color(0xFF090807)
        ),
        LiveWallpaperItem(
            id = "live_v2_06_kaleido_prism",
            title = "Kaleido Prism Spin",
            subtitle = "Breathing 8-fold rotating crystal mandala facets",
            fpsLabel = "60 FPS · PRISM",
            themeTag = SknThemePreset.ULTRAVIOLET,
            shader = LiveWallpaperShader.KALEIDO_PRISM_SPIN,
            primaryColor = Color(0xFFB388FF),
            secondaryColor = Color(0xFF64FFDA),
            backgroundColor = Color(0xFF08070F)
        ),
        LiveWallpaperItem(
            id = "live_v2_07_rain_ripples",
            title = "Cyber Glass Rain",
            subtitle = "Expanding concentric cyan ripples on dark obsidian glass",
            fpsLabel = "60 FPS · TOUCH",
            themeTag = SknThemePreset.SL8_CYAN,
            shader = LiveWallpaperShader.CYBER_RAIN_RIPPLES,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFDCE7EF),
            backgroundColor = Color(0xFF06090D)
        ),
        LiveWallpaperItem(
            id = "live_v2_08_dna_helix",
            title = "Quantum DNA Helix",
            subtitle = "Spinning 3D genetic double-helix with glowing base pairs",
            fpsLabel = "60 FPS · 3D",
            themeTag = SknThemePreset.MATRIX_EMERALD,
            shader = LiveWallpaperShader.DNA_DOUBLE_HELIX,
            primaryColor = Color(0xFF00E676),
            secondaryColor = Color(0xFF00E5FF),
            backgroundColor = Color(0xFF060A08)
        ),
        LiveWallpaperItem(
            id = "live_v2_09_plasma_arcs",
            title = "Tesla Plasma Ladder",
            subtitle = "Crackling high-voltage arcs rising between cyber rails",
            fpsLabel = "60 FPS · ENERGY",
            themeTag = SknThemePreset.SL8_CYAN,
            shader = LiveWallpaperShader.PLASMA_ELECTRIC_ARCS,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFFFFFFF),
            backgroundColor = Color(0xFF05080D)
        ),
        LiveWallpaperItem(
            id = "live_v2_10_solar_corona",
            title = "Crimson Corona",
            subtitle = "Rotating total eclipse with animated solar flare jets",
            fpsLabel = "60 FPS · CORONA",
            themeTag = SknThemePreset.CRIMSON_PULSE,
            shader = LiveWallpaperShader.SOLAR_CORONA_ECLIPSE,
            primaryColor = Color(0xFFFF2A55),
            secondaryColor = Color(0xFFF5F7FA),
            backgroundColor = Color(0xFF080608)
        ),
        LiveWallpaperItem(
            id = "live_v2_11_holo_terrain",
            title = "Holo Mountain Drift",
            subtitle = "Endless scrolling wireframe mountain topography",
            fpsLabel = "60 FPS · TERRAIN",
            themeTag = SknThemePreset.SL8_CYAN,
            shader = LiveWallpaperShader.HOLO_TOPO_TERRAIN,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFEAF3F7),
            backgroundColor = Color(0xFF06090D)
        ),
        LiveWallpaperItem(
            id = "live_v2_12_pendulum_wave",
            title = "Harmonic Pendulum",
            subtitle = "Hypnotic 16-node wave phasing in and out of sync",
            fpsLabel = "60 FPS · PHYSICS",
            themeTag = SknThemePreset.AMBER_CORE,
            shader = LiveWallpaperShader.PENDULUM_WAVE_SYNC,
            primaryColor = Color(0xFFFFB300),
            secondaryColor = Color(0xFFFFFFFF),
            backgroundColor = Color(0xFF090908)
        ),
        LiveWallpaperItem(
            id = "live_v2_13_firefly_drift",
            title = "Phosphor Fireflies",
            subtitle = "Soft glowing bokeh lanterns rising through night air",
            fpsLabel = "60 FPS · BOKEH",
            themeTag = SknThemePreset.MATRIX_EMERALD,
            shader = LiveWallpaperShader.FIREFLY_NEURAL_DRIFT,
            primaryColor = Color(0xFF00E676),
            secondaryColor = Color(0xFFEAFDF2),
            backgroundColor = Color(0xFF060A08)
        ),
        LiveWallpaperItem(
            id = "live_v2_14_kinetic_portal",
            title = "Stargate Gyro Ring",
            subtitle = "Tilted 3D interlocking kinetic portal rings in motion",
            fpsLabel = "60 FPS · GYRO",
            themeTag = SknThemePreset.CRIMSON_PULSE,
            shader = LiveWallpaperShader.KINETIC_RING_PORTAL,
            primaryColor = Color(0xFFFF2A55),
            secondaryColor = Color(0xFF00E5FF),
            backgroundColor = Color(0xFF08060A)
        ),
        LiveWallpaperItem(
            id = "live_v2_15_frost_crystal",
            title = "Cryo Snowflake Drift",
            subtitle = "Light-OS alabaster geometric frost crystals with parallax",
            fpsLabel = "60 FPS · LIGHT OS",
            themeTag = SknThemePreset.SL8_FROST,
            shader = LiveWallpaperShader.FROST_CRYSTAL_SNOW,
            primaryColor = Color(0xFF009BB8),
            secondaryColor = Color(0xFF141B24),
            backgroundColor = Color(0xFFF0F4F8)
        )
    )

    val audioTones: List<AudioToneItem> = SknAudioCatalog.allTones

    fun findLiveById(id: String?): LiveWallpaperItem =
        liveWallpapers.firstOrNull { it.id == id } ?: liveWallpapers.first()
}
