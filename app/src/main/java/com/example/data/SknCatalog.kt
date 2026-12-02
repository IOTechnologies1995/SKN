package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.model.AudioCategory
import com.example.model.AudioToneItem
import com.example.model.LiveWallpaperItem
import com.example.model.LiveWallpaperShader
import com.example.model.ProceduralWallStyle
import com.example.model.SynthTonePattern
import com.example.model.WallpaperItem
import com.example.model.WallpaperSource
import com.example.ui.theme.SknThemePreset

object SknCatalog {

    val wallpapers: List<WallpaperItem> = listOf(
        WallpaperItem(
            id = "wall_sl8_core",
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
            id = "wall_cyber_horizon",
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
            id = "wall_quantum_shard",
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
            id = "wall_frost_circuit",
            title = "SL8 Frost Circuit",
            subtitle = "Alabaster armor plating & optical cyan conduits",
            category = "Light OS",
            resolution = "2160 × 3840",
            themeTag = SknThemePreset.SL8_FROST,
            source = WallpaperSource.DrawableAsset(R.drawable.img_wall_frost_circuit_1796175976128),
            accentColor = Color(0xFF009BB8),
            featured = true
        ),
        WallpaperItem(
            id = "wall_sl8_blueprint",
            title = "SL8 Blueprint HUD",
            subtitle = "Technical schematic coordinate plane & telemetry",
            category = "Minimal HUD",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(
                style = ProceduralWallStyle.SL8_BLUEPRINT_GRID,
                primaryColor = Color(0xFF00E5FF),
                secondaryColor = Color(0xFFEAF3F7),
                backgroundColor = Color(0xFF07090C)
            ),
            accentColor = Color(0xFF00E5FF)
        ),
        WallpaperItem(
            id = "wall_carbon_wave",
            title = "Carbon Iso-Wave",
            subtitle = "Layered titanium contour fields with cyan glow",
            category = "Minimal HUD",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(
                style = ProceduralWallStyle.CARBON_ISO_WAVE,
                primaryColor = Color(0xFF00E5FF),
                secondaryColor = Color(0xFF7D8B9B),
                backgroundColor = Color(0xFF090C11)
            ),
            accentColor = Color(0xFF00E5FF)
        ),
        WallpaperItem(
            id = "wall_hex_vault",
            title = "Hex Armor Vault",
            subtitle = "Interlocking cyber honeycomb with core illumination",
            category = "3D Cyber",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(
                style = ProceduralWallStyle.HEX_ARMOR_CORE,
                primaryColor = Color(0xFF00E5FF),
                secondaryColor = Color(0xFFFFFFFF),
                backgroundColor = Color(0xFF070A0E)
            ),
            accentColor = Color(0xFF00E5FF)
        ),
        WallpaperItem(
            id = "wall_monolith_stealth",
            title = "Monolith Stealth",
            subtitle = "Matte obsidian, gunmetal & razor white horizon",
            category = "Monochrome",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.SL8_CYAN,
            source = WallpaperSource.Procedural(
                style = ProceduralWallStyle.MONOLITH_STEALTH,
                primaryColor = Color(0xFFF4F7FA),
                secondaryColor = Color(0xFF00E5FF),
                backgroundColor = Color(0xFF060709)
            ),
            accentColor = Color(0xFFEBF2F7)
        ),
        WallpaperItem(
            id = "wall_amber_reactor",
            title = "Amber Reactor",
            subtitle = "Concentric industrial telemetry rings in gold",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.AMBER_CORE,
            source = WallpaperSource.Procedural(
                style = ProceduralWallStyle.AMBER_REACTOR,
                primaryColor = Color(0xFFFFB300),
                secondaryColor = Color(0xFFF5F2EC),
                backgroundColor = Color(0xFF0A0908)
            ),
            accentColor = Color(0xFFFFB300)
        ),
        WallpaperItem(
            id = "wall_crimson_blade",
            title = "Crimson Redline",
            subtitle = "Razor diagonal stealth blades & neon edge",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.CRIMSON_PULSE,
            source = WallpaperSource.Procedural(
                style = ProceduralWallStyle.CRIMSON_BLADE,
                primaryColor = Color(0xFFFF2A55),
                secondaryColor = Color(0xFFF5F7FA),
                backgroundColor = Color(0xFF080608)
            ),
            accentColor = Color(0xFFFF2A55)
        ),
        WallpaperItem(
            id = "wall_phosphor_matrix",
            title = "Phosphor Grid",
            subtitle = "Emerald bio-terminal geometric memory blocks",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.MATRIX_EMERALD,
            source = WallpaperSource.Procedural(
                style = ProceduralWallStyle.PHOSPHOR_MATRIX,
                primaryColor = Color(0xFF00E676),
                secondaryColor = Color(0xFFEDF7F2),
                backgroundColor = Color(0xFF060A08)
            ),
            accentColor = Color(0xFF00E676)
        ),
        WallpaperItem(
            id = "wall_ultraviolet_prism",
            title = "Ultraviolet Prism",
            subtitle = "Refracting synth-violet & ice-cyan energy waves",
            category = "Themed",
            resolution = "1440 × 3200",
            themeTag = SknThemePreset.ULTRAVIOLET,
            source = WallpaperSource.Procedural(
                style = ProceduralWallStyle.ULTRAVIOLET_PRISM,
                primaryColor = Color(0xFFB388FF),
                secondaryColor = Color(0xFF64FFDA),
                backgroundColor = Color(0xFF08070F)
            ),
            accentColor = Color(0xFFB388FF)
        )
    )

    val liveWallpapers: List<LiveWallpaperItem> = listOf(
        LiveWallpaperItem(
            id = "live_cyber_grid",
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
            id = "live_orbital_hud",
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
            id = "live_data_stream",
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
            id = "live_quantum_wave",
            title = "Quantum Wavefield",
            subtitle = "Harmonic interference ribbons drifting in obsidian",
            fpsLabel = "60 FPS · FLUID",
            themeTag = SknThemePreset.ULTRAVIOLET,
            shader = LiveWallpaperShader.QUANTUM_WAVEFIELD,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFB388FF),
            backgroundColor = Color(0xFF070810)
        ),
        LiveWallpaperItem(
            id = "live_hex_pulse",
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
            id = "live_frost_prism",
            title = "Frost Prism Drift",
            subtitle = "Clean alabaster daylight shards & cyan optical lines",
            fpsLabel = "60 FPS · LIGHT OS",
            themeTag = SknThemePreset.SL8_FROST,
            shader = LiveWallpaperShader.FROST_PRISM_DRIFT,
            primaryColor = Color(0xFF009BB8),
            secondaryColor = Color(0xFF141B24),
            backgroundColor = Color(0xFFF0F4F8)
        )
    )

    val audioTones: List<AudioToneItem> = listOf(
        // Ringtones
        AudioToneItem(
            id = "ring_sl8_genesis",
            title = "SL8 Genesis",
            subtitle = "Signature cyan arpeggio & deep sub-pulse",
            category = AudioCategory.RINGTONE,
            durationSec = 4.2f,
            bpmOrFreqLabel = "124 BPM · SYNTH",
            themeTag = SknThemePreset.SL8_CYAN,
            pattern = SynthTonePattern.SL8_GENESIS,
            accentColor = Color(0xFF00E5FF),
            waveformBars = listOf(0.3f, 0.7f, 0.95f, 0.5f, 0.85f, 0.6f, 0.9f, 1.0f, 0.45f, 0.8f, 0.65f, 0.9f, 0.5f, 0.35f, 0.75f, 0.4f),
            featured = true
        ),
        AudioToneItem(
            id = "ring_cyber_protocol",
            title = "Cyber Protocol",
            subtitle = "Precision staccato digital bell sequence",
            category = AudioCategory.RINGTONE,
            durationSec = 3.8f,
            bpmOrFreqLabel = "132 BPM · BELL",
            themeTag = SknThemePreset.SL8_CYAN,
            pattern = SynthTonePattern.CYBER_PROTOCOL,
            accentColor = Color(0xFF00E5FF),
            waveformBars = listOf(0.8f, 0.25f, 0.9f, 0.3f, 0.75f, 0.95f, 0.2f, 0.85f, 0.6f, 0.3f, 0.9f, 0.4f, 0.8f, 0.25f, 0.7f, 0.3f),
            featured = true
        ),
        AudioToneItem(
            id = "ring_titanium_pulse",
            title = "Titanium Pulse",
            subtitle = "Minimalist industrial groove with crisp hi-harmonics",
            category = AudioCategory.RINGTONE,
            durationSec = 4.0f,
            bpmOrFreqLabel = "118 BPM · PULSE",
            themeTag = SknThemePreset.SL8_CYAN,
            pattern = SynthTonePattern.TITANIUM_PULSE,
            accentColor = Color(0xFFE8F1F5),
            waveformBars = listOf(0.95f, 0.4f, 0.55f, 0.85f, 0.95f, 0.35f, 0.6f, 0.8f, 0.95f, 0.45f, 0.5f, 0.9f, 0.85f, 0.4f, 0.65f, 0.3f)
        ),
        AudioToneItem(
            id = "ring_neon_drift",
            title = "Neon Drift",
            subtitle = "Lush cyber pad layered with shimmering leads",
            category = AudioCategory.RINGTONE,
            durationSec = 4.5f,
            bpmOrFreqLabel = "108 BPM · PAD",
            themeTag = SknThemePreset.ULTRAVIOLET,
            pattern = SynthTonePattern.NEON_DRIFT,
            accentColor = Color(0xFFB388FF),
            waveformBars = listOf(0.4f, 0.55f, 0.7f, 0.8f, 0.85f, 0.9f, 0.75f, 0.65f, 0.7f, 0.85f, 0.95f, 0.8f, 0.7f, 0.6f, 0.5f, 0.35f)
        ),
        AudioToneItem(
            id = "ring_apex_signal",
            title = "Apex Signal",
            subtitle = "Clean urgent telemetry call for noisy environments",
            category = AudioCategory.RINGTONE,
            durationSec = 3.6f,
            bpmOrFreqLabel = "140 BPM · ALERT",
            themeTag = SknThemePreset.AMBER_CORE,
            pattern = SynthTonePattern.APEX_SIGNAL,
            accentColor = Color(0xFFFFB300),
            waveformBars = listOf(0.9f, 0.9f, 0.2f, 0.9f, 0.9f, 0.2f, 0.5f, 0.95f, 0.95f, 0.2f, 0.9f, 0.9f, 0.2f, 0.6f, 0.85f, 0.25f)
        ),
        AudioToneItem(
            id = "ring_frost_chime",
            title = "Frost Chime",
            subtitle = "Crystalline glass-marimba harmonic cascade",
            category = AudioCategory.RINGTONE,
            durationSec = 4.0f,
            bpmOrFreqLabel = "116 BPM · GLASS",
            themeTag = SknThemePreset.SL8_FROST,
            pattern = SynthTonePattern.FROST_CHIME,
            accentColor = Color(0xFF009BB8),
            waveformBars = listOf(0.35f, 0.8f, 0.65f, 0.9f, 0.5f, 0.75f, 0.95f, 0.6f, 0.45f, 0.85f, 0.7f, 0.55f, 0.8f, 0.5f, 0.4f, 0.25f)
        ),
        AudioToneItem(
            id = "ring_redline_drive",
            title = "Redline Drive",
            subtitle = "Punchy low-end stealth synth riff",
            category = AudioCategory.RINGTONE,
            durationSec = 3.8f,
            bpmOrFreqLabel = "128 BPM · BASS",
            themeTag = SknThemePreset.CRIMSON_PULSE,
            pattern = SynthTonePattern.REDLINE_DRIVE,
            accentColor = Color(0xFFFF2A55),
            waveformBars = listOf(1.0f, 0.7f, 0.85f, 0.4f, 0.95f, 0.8f, 0.55f, 0.9f, 1.0f, 0.65f, 0.85f, 0.45f, 0.9f, 0.75f, 0.5f, 0.35f)
        ),
        AudioToneItem(
            id = "ring_zero_latency",
            title = "Zero Latency",
            subtitle = "Geometric micro-pluck cyber melody",
            category = AudioCategory.RINGTONE,
            durationSec = 3.6f,
            bpmOrFreqLabel = "136 BPM · PLUCK",
            themeTag = SknThemePreset.MATRIX_EMERALD,
            pattern = SynthTonePattern.ZERO_LATENCY,
            accentColor = Color(0xFF00E676),
            waveformBars = listOf(0.6f, 0.9f, 0.3f, 0.75f, 0.45f, 0.95f, 0.35f, 0.8f, 0.5f, 0.9f, 0.3f, 0.85f, 0.4f, 0.7f, 0.55f, 0.25f)
        ),

        // Notification tones
        AudioToneItem(
            id = "notif_sl8_ping",
            title = "SL8 Ping",
            subtitle = "Signature two-note cyan glass ping",
            category = AudioCategory.NOTIFICATION,
            durationSec = 0.75f,
            bpmOrFreqLabel = "1.2 kHz · CHIME",
            themeTag = SknThemePreset.SL8_CYAN,
            pattern = SynthTonePattern.SL8_PING,
            accentColor = Color(0xFF00E5FF),
            waveformBars = listOf(0.2f, 0.95f, 0.6f, 0.35f, 0.9f, 0.75f, 0.5f, 0.35f, 0.22f, 0.15f, 0.1f, 0.08f),
            featured = true
        ),
        AudioToneItem(
            id = "notif_link_sync",
            title = "Link Sync",
            subtitle = "Crisp ascending harmonic lock-in tone",
            category = AudioCategory.NOTIFICATION,
            durationSec = 0.85f,
            bpmOrFreqLabel = "880 Hz · SYNC",
            themeTag = SknThemePreset.SL8_CYAN,
            pattern = SynthTonePattern.LINK_SYNC,
            accentColor = Color(0xFF00E5FF),
            waveformBars = listOf(0.4f, 0.65f, 0.8f, 0.55f, 0.95f, 0.85f, 0.6f, 0.4f, 0.25f, 0.15f, 0.1f, 0.06f),
            featured = true
        ),
        AudioToneItem(
            id = "notif_data_drop",
            title = "Data Drop",
            subtitle = "Minimal sub-thump with crystalline sparkle blip",
            category = AudioCategory.NOTIFICATION,
            durationSec = 0.65f,
            bpmOrFreqLabel = "SUB + 2.4 kHz",
            themeTag = SknThemePreset.SL8_CYAN,
            pattern = SynthTonePattern.DATA_DROP,
            accentColor = Color(0xFFE8F1F5),
            waveformBars = listOf(0.95f, 0.8f, 0.45f, 0.3f, 0.9f, 0.5f, 0.25f, 0.15f, 0.1f, 0.08f, 0.06f, 0.05f)
        ),
        AudioToneItem(
            id = "notif_core_alert",
            title = "Core Alert",
            subtitle = "Precision dual-tone tactical notification",
            category = AudioCategory.NOTIFICATION,
            durationSec = 0.80f,
            bpmOrFreqLabel = "1.5 kHz · HUD",
            themeTag = SknThemePreset.AMBER_CORE,
            pattern = SynthTonePattern.CORE_ALERT,
            accentColor = Color(0xFFFFB300),
            waveformBars = listOf(0.85f, 0.7f, 0.25f, 0.15f, 0.95f, 0.8f, 0.45f, 0.25f, 0.15f, 0.1f, 0.08f, 0.05f)
        ),
        AudioToneItem(
            id = "notif_cipher_click",
            title = "Cipher Click",
            subtitle = "Subtle tactile mechanical-digital double tick",
            category = AudioCategory.NOTIFICATION,
            durationSec = 0.45f,
            bpmOrFreqLabel = "TACTILE · CLICK",
            themeTag = SknThemePreset.SL8_FROST,
            pattern = SynthTonePattern.CIPHER_CLICK,
            accentColor = Color(0xFF009BB8),
            waveformBars = listOf(0.9f, 0.3f, 0.1f, 0.85f, 0.4f, 0.18f, 0.1f, 0.07f, 0.05f, 0.05f, 0.05f, 0.05f)
        ),
        AudioToneItem(
            id = "notif_pulse_echo",
            title = "Pulse Echo",
            subtitle = "Soft resonant cyber sonar ripple",
            category = AudioCategory.NOTIFICATION,
            durationSec = 1.05f,
            bpmOrFreqLabel = "740 Hz · SONAR",
            themeTag = SknThemePreset.ULTRAVIOLET,
            pattern = SynthTonePattern.PULSE_ECHO,
            accentColor = Color(0xFFB388FF),
            waveformBars = listOf(0.95f, 0.7f, 0.45f, 0.65f, 0.5f, 0.35f, 0.45f, 0.3f, 0.2f, 0.25f, 0.15f, 0.08f)
        ),
        AudioToneItem(
            id = "notif_prism_spark",
            title = "Prism Spark",
            subtitle = "Bright crystalline high-frequency triad flash",
            category = AudioCategory.NOTIFICATION,
            durationSec = 0.70f,
            bpmOrFreqLabel = "1.8 kHz · PRISM",
            themeTag = SknThemePreset.CRIMSON_PULSE,
            pattern = SynthTonePattern.PRISM_SPARK,
            accentColor = Color(0xFFFF2A55),
            waveformBars = listOf(0.55f, 0.85f, 1.0f, 0.75f, 0.55f, 0.4f, 0.28f, 0.18f, 0.12f, 0.08f, 0.06f, 0.05f)
        ),
        AudioToneItem(
            id = "notif_node_online",
            title = "Node Online",
            subtitle = "Clean ascending power-up triad chime",
            category = AudioCategory.NOTIFICATION,
            durationSec = 0.90f,
            bpmOrFreqLabel = "660 Hz · BOOT",
            themeTag = SknThemePreset.MATRIX_EMERALD,
            pattern = SynthTonePattern.NODE_ONLINE,
            accentColor = Color(0xFF00E676),
            waveformBars = listOf(0.45f, 0.6f, 0.7f, 0.85f, 0.95f, 0.8f, 0.6f, 0.42f, 0.3f, 0.2f, 0.12f, 0.08f)
        )
    )

    fun findLiveById(id: String?): LiveWallpaperItem =
        liveWallpapers.firstOrNull { it.id == id } ?: liveWallpapers.first()
}
