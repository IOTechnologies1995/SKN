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
        // 1-4: Studio 3D Generated Wallpapers
        WallpaperItem(
            id = "wall_01_sl8_core",
            title = "SL8 Core Monolith",
            subtitle = "Obsidian glass with precision cyan edge lasers",
            category = "SL8 Signature",
            resolution = "2160 × 3840",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.DrawableAsset(R.drawable.img_wall_sl8_core_1796175973045),
            accentColor = Color(0xFF00E5FF),
            featured = true
        ),
        WallpaperItem(
            id = "wall_02_cyber_horizon",
            title = "Cyan Horizon",
            subtitle = "Carbon fiber ridges split by an orbital beam",
            category = "SL8 Signature",
            resolution = "2160 × 3840",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.DrawableAsset(R.drawable.img_wall_cyber_horizon_1796175973210),
            accentColor = Color(0xFF00E5FF),
            featured = true
        ),
        WallpaperItem(
            id = "wall_03_quantum_shard",
            title = "Quantum Shard",
            subtitle = "Refracted titanium crystal suspended in void",
            category = "3D Cyber",
            resolution = "2160 × 3840",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.DrawableAsset(R.drawable.img_wall_quantum_shard_1796175976027),
            accentColor = Color(0xFF38F0FF),
            featured = true
        ),
        WallpaperItem(
            id = "wall_04_frost_circuit",
            title = "SL8 Frost Circuit",
            subtitle = "Alabaster armor plating & optical cyan conduits",
            category = "Light OS",
            resolution = "2160 × 3840",
            themeTag = SknThemePreset.SL8_FROST,
            source = WallpaperSource.DrawableAsset(R.drawable.img_wall_frost_circuit_1796175976128),
            accentColor = Color(0xFF009BB8),
            featured = true
        ),
        // 5-25: 21 Crisp Procedural HD Vector Wallpapers
        WallpaperItem(
            id = "wall_05_sl8_blueprint",
            title = "SL8 Blueprint HUD",
            subtitle = "Technical schematic coordinate plane & telemetry",
            category = "Minimal HUD",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.SL8_BLUEPRINT_GRID, Color(0xFF00E5FF), Color(0xFFEAF3F7), Color(0xFF07090C)),
            accentColor = Color(0xFF00E5FF),
            featured = true
        ),
        WallpaperItem(
            id = "wall_06_carbon_wave",
            title = "Carbon Iso-Wave",
            subtitle = "Layered titanium contour fields with cyan glow",
            category = "Minimal HUD",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.CARBON_ISO_WAVE, Color(0xFF00E5FF), Color(0xFF7D8B9B), Color(0xFF090C11)),
            accentColor = Color(0xFF00E5FF),
            featured = true
        ),
        WallpaperItem(
            id = "wall_07_hex_vault",
            title = "Hex Armor Vault",
            subtitle = "Interlocking cyber honeycomb with core illumination",
            category = "3D Cyber",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.HEX_ARMOR_CORE, Color(0xFF00E5FF), Color(0xFFFFFFFF), Color(0xFF070A0E)),
            accentColor = Color(0xFF00E5FF)
        ),
        WallpaperItem(
            id = "wall_08_monolith_stealth",
            title = "Monolith Stealth",
            subtitle = "Matte obsidian, gunmetal & razor white horizon",
            category = "Monochrome",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.MONOLITH_STEALTH, Color(0xFFF4F7FA), Color(0xFF00E5FF), Color(0xFF060709)),
            accentColor = Color(0xFFEBF2F7)
        ),
        WallpaperItem(
            id = "wall_09_amber_reactor",
            title = "Amber Reactor",
            subtitle = "Concentric industrial telemetry rings in gold",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.AMBER_CORE,
            source = WallpaperSource.Procedural(ProceduralWallStyle.AMBER_REACTOR, Color(0xFFFFB300), Color(0xFFF5F2EC), Color(0xFF0A0908)),
            accentColor = Color(0xFFFFB300)
        ),
        WallpaperItem(
            id = "wall_10_crimson_blade",
            title = "Crimson Redline",
            subtitle = "Razor diagonal stealth blades & neon edge",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.CRIMSON_PULSE,
            source = WallpaperSource.Procedural(ProceduralWallStyle.CRIMSON_BLADE, Color(0xFFFF2A55), Color(0xFFF5F7FA), Color(0xFF080608)),
            accentColor = Color(0xFFFF2A55)
        ),
        WallpaperItem(
            id = "wall_11_phosphor_matrix",
            title = "Phosphor Grid",
            subtitle = "Emerald bio-terminal geometric memory blocks",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.MATRIX_EMERALD,
            source = WallpaperSource.Procedural(ProceduralWallStyle.PHOSPHOR_MATRIX, Color(0xFF00E676), Color(0xFFEDF7F2), Color(0xFF060A08)),
            accentColor = Color(0xFF00E676)
        ),
        WallpaperItem(
            id = "wall_12_ultraviolet_prism",
            title = "Ultraviolet Prism",
            subtitle = "Refracting synth-violet & ice-cyan energy waves",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.ULTRAVIOLET,
            source = WallpaperSource.Procedural(ProceduralWallStyle.ULTRAVIOLET_PRISM, Color(0xFFB388FF), Color(0xFF64FFDA), Color(0xFF08070F)),
            accentColor = Color(0xFFB388FF)
        ),
        WallpaperItem(
            id = "wall_13_orbital_radar",
            title = "Orbital Radar",
            subtitle = "Tactical telemetry sweep with polar range ticks",
            category = "Minimal HUD",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.ORBITAL_RADAR, Color(0xFF00E5FF), Color(0xFFEBF2F7), Color(0xFF070A0E)),
            accentColor = Color(0xFF00E5FF)
        ),
        WallpaperItem(
            id = "wall_14_circuit_conduit",
            title = "Optical Bus",
            subtitle = "Precision right-angle fiber optic PCB busways",
            category = "SL8 Signature",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.CIRCUIT_CONDUIT, Color(0xFF00E5FF), Color(0xFFDDE8F0), Color(0xFF07090C)),
            accentColor = Color(0xFF00E5FF)
        ),
        WallpaperItem(
            id = "wall_15_neon_canyon",
            title = "Synth Ridge",
            subtitle = "Stacked wireframe mountain peaks over dark slate",
            category = "3D Cyber",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.ULTRAVIOLET,
            source = WallpaperSource.Procedural(ProceduralWallStyle.NEON_CANYON, Color(0xFF00E5FF), Color(0xFFB388FF), Color(0xFF07070F)),
            accentColor = Color(0xFF00E5FF)
        ),
        WallpaperItem(
            id = "wall_16_cyber_solar",
            title = "Eclipse Core",
            subtitle = "Sliced geometric solar disc over obsidian horizon",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.AMBER_CORE,
            source = WallpaperSource.Procedural(ProceduralWallStyle.CYBER_SOLAR_DISC, Color(0xFFFFB300), Color(0xFFFF2A55), Color(0xFF0A0808)),
            accentColor = Color(0xFFFFB300)
        ),
        WallpaperItem(
            id = "wall_17_shatter_poly",
            title = "Shatter Facet",
            subtitle = "Low-poly dark obsidian shard triangulation",
            category = "3D Cyber",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.SHATTER_POLY, Color(0xFF00E5FF), Color(0xFF9BAAB9), Color(0xFF06080B)),
            accentColor = Color(0xFF00E5FF)
        ),
        WallpaperItem(
            id = "wall_18_vector_tunnel",
            title = "Hyper Corridor",
            subtitle = "Nested perspective wireframe frames into deep void",
            category = "SL8 Signature",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.VECTOR_TUNNEL, Color(0xFF00E5FF), Color(0xFFF4F7FA), Color(0xFF06090D)),
            accentColor = Color(0xFF00E5FF)
        ),
        WallpaperItem(
            id = "wall_19_sonar_concentric",
            title = "Acoustic Ripple",
            subtitle = "Clean geometric wave interference rings in frost",
            category = "Light OS",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_FROST,
            source = WallpaperSource.Procedural(ProceduralWallStyle.SONAR_CONCENTRIC, Color(0xFF009BB8), Color(0xFF141B24), Color(0xFFF2F5F8)),
            accentColor = Color(0xFF009BB8)
        ),
        WallpaperItem(
            id = "wall_20_data_pillars",
            title = "Telemetry Bars",
            subtitle = "Vertical architectural equalizer columns in chrome",
            category = "Monochrome",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.DATA_PILLARS, Color(0xFFEBF2F7), Color(0xFF00E5FF), Color(0xFF07090C)),
            accentColor = Color(0xFFEBF2F7)
        ),
        WallpaperItem(
            id = "wall_21_crystal_lattice",
            title = "Cryo Lattice",
            subtitle = "Alabaster daylight diamond mesh & cyan vertices",
            category = "Light OS",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_FROST,
            source = WallpaperSource.Procedural(ProceduralWallStyle.CRYSTAL_LATTICE, Color(0xFF008FA8), Color(0xFF1B232F), Color(0xFFF4F7FA)),
            accentColor = Color(0xFF008FA8)
        ),
        WallpaperItem(
            id = "wall_22_horizon_laser",
            title = "Zero Horizon",
            subtitle = "Single razor cyan energy plane cutting pitch black",
            category = "Monochrome",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.HORIZON_LASER, Color(0xFF00E5FF), Color(0xFFFFFFFF), Color(0xFF040608)),
            accentColor = Color(0xFF00E5FF)
        ),
        WallpaperItem(
            id = "wall_23_chevron_armor",
            title = "Tactical Chevron",
            subtitle = "Stacked angular armor plates with crimson edge",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.CRIMSON_PULSE,
            source = WallpaperSource.Procedural(ProceduralWallStyle.CHEVRON_ARMOR, Color(0xFFFF2A55), Color(0xFFE8EEF2), Color(0xFF080608)),
            accentColor = Color(0xFFFF2A55)
        ),
        WallpaperItem(
            id = "wall_24_quantum_gyro",
            title = "Quantum Gyro",
            subtitle = "Interlocking 3D orbital rings in emerald & white",
            category = "Minimal HUD",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.MATRIX_EMERALD,
            source = WallpaperSource.Procedural(ProceduralWallStyle.QUANTUM_GYRO, Color(0xFF00E676), Color(0xFFF0F7F4), Color(0xFF060A08)),
            accentColor = Color(0xFF00E676)
        ),
        WallpaperItem(
            id = "wall_25_titanium_weave",
            title = "Titanium Carbon",
            subtitle = "Precision diagonal micro-weave with ice highlights",
            category = "Monochrome",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(ProceduralWallStyle.TITANIUM_WEAVE, Color(0xFFDCE7EF), Color(0xFF00E5FF), Color(0xFF080A0E)),
            accentColor = Color(0xFFDCE7EF)
        )
    )

    val liveWallpapers: List<LiveWallpaperItem> = listOf(
        LiveWallpaperItem(
            id = "live_01_cyber_grid",
            title = "SL8 Cyber Horizon",
            subtitle = "Infinite perspective neon cyan grid & pulse scan",
            fpsLabel = "60 FPS · REALTIME",
            themeTag = SknThemePreset.SL8_CYAN,
            shader = LiveWallpaperShader.CYBER_GRID_HORIZON,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFF4F7FA),
            backgroundColor = Color(0xFF06090D),
            featured = true
        ),
        LiveWallpaperItem(
            id = "live_02_orbital_hud",
            title = "Orbital Core HUD",
            subtitle = "Rotating gyroscopic SL8 targeting arcs & beacon",
            fpsLabel = "60 FPS · VECTOR",
            themeTag = SknThemePreset.SL8_CYAN,
            shader = LiveWallpaperShader.ORBITAL_HUD_CORE,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFDCE7EF),
            backgroundColor = Color(0xFF070A0F),
            featured = true
        ),
        LiveWallpaperItem(
            id = "live_03_data_stream",
            title = "SL8 Telemetry Rain",
            subtitle = "Sleek cascading data bars & white packet nodes",
            fpsLabel = "60 FPS · STREAM",
            themeTag = SknThemePreset.SL8_CYAN,
            shader = LiveWallpaperShader.DATA_STREAM_SL8,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFFFFFFF),
            backgroundColor = Color(0xFF06080B),
            featured = true
        ),
        LiveWallpaperItem(
            id = "live_04_quantum_wave",
            title = "Quantum Wavefield",
            subtitle = "Harmonic interference ribbons drifting in obsidian",
            fpsLabel = "60 FPS · FLUID",
            themeTag = SknThemePreset.ULTRAVIOLET,
            shader = LiveWallpaperShader.QUANTUM_WAVEFIELD,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFB388FF),
            backgroundColor = Color(0xFF070810),
            featured = true
        ),
        LiveWallpaperItem(
            id = "live_05_hex_pulse",
            title = "Hex Armor Pulse",
            subtitle = "Breathing tactical honeycomb with traveling ripples",
            fpsLabel = "60 FPS · REACTIVE",
            themeTag = SknThemePreset.AMBER_CORE,
            shader = LiveWallpaperShader.HEX_PULSE_LATTICE,
            primaryColor = Color(0xFFFFB300),
            secondaryColor = Color(0xFF00E5FF),
            backgroundColor = Color(0xFF09090A)
        ),
        LiveWallpaperItem(
            id = "live_06_frost_prism",
            title = "Frost Prism Drift",
            subtitle = "Clean alabaster daylight shards & cyan optical lines",
            fpsLabel = "60 FPS · LIGHT OS",
            themeTag = SknThemePreset.SL8_FROST,
            shader = LiveWallpaperShader.FROST_PRISM_DRIFT,
            primaryColor = Color(0xFF009BB8),
            secondaryColor = Color(0xFF141B24),
            backgroundColor = Color(0xFFF0F4F8)
        ),
        LiveWallpaperItem(
            id = "live_07_tunnel_warp",
            title = "Hyper Tunnel Warp",
            subtitle = "Infinite zooming cyber frames rushing forward",
            fpsLabel = "60 FPS · WARP",
            themeTag = SknThemePreset.SL8_CYAN,
            shader = LiveWallpaperShader.CYBER_TUNNEL_WARP,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFF4F7FA),
            backgroundColor = Color(0xFF05070B)
        ),
        LiveWallpaperItem(
            id = "live_08_neural_mesh",
            title = "Neural Mesh Link",
            subtitle = "Drifting cyber nodes linking dynamically in real time",
            fpsLabel = "60 FPS · MESH",
            themeTag = SknThemePreset.SL8_CYAN,
            shader = LiveWallpaperShader.NEURAL_CONSTELLATION,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFEAF3F7),
            backgroundColor = Color(0xFF070A0F)
        ),
        LiveWallpaperItem(
            id = "live_09_radar_sweep",
            title = "Tactical Radar Sweep",
            subtitle = "Rotating SL8 sonar scanner with live echo blips",
            fpsLabel = "60 FPS · HUD",
            themeTag = SknThemePreset.MATRIX_EMERALD,
            shader = LiveWallpaperShader.SONAR_RADAR_SWEEP,
            primaryColor = Color(0xFF00E676),
            secondaryColor = Color(0xFFEDF7F2),
            backgroundColor = Color(0xFF060A08)
        ),
        LiveWallpaperItem(
            id = "live_10_spectrum_bars",
            title = "SL8 Equalizer Pulse",
            subtitle = "Reactive kinetic cyber audio bar horizon",
            fpsLabel = "60 FPS · KINETIC",
            themeTag = SknThemePreset.SL8_CYAN,
            shader = LiveWallpaperShader.AUDIO_SPECTRUM_BARS,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFFFFFFF),
            backgroundColor = Color(0xFF07090C)
        ),
        LiveWallpaperItem(
            id = "live_11_circuit_flow",
            title = "Optical Circuit Flow",
            subtitle = "Glowing data packets racing across silicon pathways",
            fpsLabel = "60 FPS · CIRCUIT",
            themeTag = SknThemePreset.SL8_CYAN,
            shader = LiveWallpaperShader.CIRCUIT_PULSE_TRACES,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFB3C4D4),
            backgroundColor = Color(0xFF06090D)
        ),
        LiveWallpaperItem(
            id = "live_12_particle_vortex",
            title = "Singularity Vortex",
            subtitle = "Orbiting cyan & violet light particles spiraling smoothly",
            fpsLabel = "60 FPS · ORBIT",
            themeTag = SknThemePreset.ULTRAVIOLET,
            shader = LiveWallpaperShader.PARTICLE_VORTEX,
            primaryColor = Color(0xFFB388FF),
            secondaryColor = Color(0xFF64FFDA),
            backgroundColor = Color(0xFF08070F)
        ),
        LiveWallpaperItem(
            id = "live_13_chevron_velocity",
            title = "Redline Chevrons",
            subtitle = "Forward-surging stealth chevrons with laser edge",
            fpsLabel = "60 FPS · VELOCITY",
            themeTag = SknThemePreset.CRIMSON_PULSE,
            shader = LiveWallpaperShader.CHEVRON_VELOCITY,
            primaryColor = Color(0xFFFF2A55),
            secondaryColor = Color(0xFFF4F7FA),
            backgroundColor = Color(0xFF080608)
        ),
        LiveWallpaperItem(
            id = "live_14_digital_aurora",
            title = "Cyber Aurora Ribbon",
            subtitle = "Glowing vertical light curtains swaying in deep space",
            fpsLabel = "60 FPS · AURORA",
            themeTag = SknThemePreset.SL8_CYAN,
            shader = LiveWallpaperShader.DIGITAL_AURORA,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFF00E676),
            backgroundColor = Color(0xFF05080C)
        ),
        LiveWallpaperItem(
            id = "live_15_matrix_cells",
            title = "Quantum Block Matrix",
            subtitle = "Pulsing cyber memory tiles illuminating across a grid",
            fpsLabel = "60 FPS · MATRIX",
            themeTag = SknThemePreset.AMBER_CORE,
            shader = LiveWallpaperShader.MATRIX_GLYPH_CELLS,
            primaryColor = Color(0xFFFFB300),
            secondaryColor = Color(0xFFF5F2EC),
            backgroundColor = Color(0xFF090807)
        )
    )

    val audioTones: List<AudioToneItem> = SknAudioCatalog.allTones

    fun findLiveById(id: String?): LiveWallpaperItem =
        liveWallpapers.firstOrNull { it.id == id } ?: liveWallpapers.first()
}
