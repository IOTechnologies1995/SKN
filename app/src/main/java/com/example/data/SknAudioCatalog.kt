package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.AudioCategory
import com.example.model.AudioToneItem
import com.example.model.SynthNote
import com.example.model.ToneSynthRecipe
import com.example.ui.theme.SknThemePreset
import kotlin.math.pow

object SknAudioCatalog {

    private fun midiToHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    private fun buildRingtone(
        id: String,
        title: String,
        subtitle: String,
        bpmLabel: String,
        themeTag: SknThemePreset,
        accent: Color,
        midiSequence: List<Int>,
        stepSec: Float,
        noteLen: Float,
        fmIndex: Double,
        fmRatio: Double,
        subOctave: Double,
        delayFeedback: Double = 0.28,
        shimmerGain: Double = 0.24,
        featured: Boolean = false
    ): AudioToneItem {
        val notes = mutableListOf<SynthNote>()
        var time = 0f
        midiSequence.forEachIndexed { idx, midi ->
            if (midi > 0) {
                val accented = idx % 4 == 0
                notes.add(
                    SynthNote(
                        startSec = time,
                        durationSec = if (idx == midiSequence.lastIndex) noteLen * 1.8f else noteLen,
                        freqHz = midiToHz(midi),
                        gain = if (accented) 0.66 else 0.54,
                        fmIndex = fmIndex,
                        fmRatio = fmRatio,
                        subOctave = if (accented) subOctave + 0.12 else subOctave
                    )
                )
            }
            time += stepSec
        }
        val duration = (time + 0.55f).coerceIn(3.2f, 4.8f)
        val bars = List(16) { i ->
            val m = midiSequence[i % midiSequence.size]
            if (m <= 0) 0.20f else (0.35f + ((m - 48).coerceIn(0, 36) / 36f) * 0.65f).coerceIn(0.25f, 1.0f)
        }
        return AudioToneItem(
            id = id,
            title = title,
            subtitle = subtitle,
            category = AudioCategory.RINGTONE,
            durationSec = duration,
            bpmOrFreqLabel = bpmLabel,
            themeTag = themeTag,
            recipe = ToneSynthRecipe(
                notes = notes,
                delaySec = (stepSec * 0.75).coerceIn(0.11, 0.22),
                delayFeedback = delayFeedback,
                shimmerGain = shimmerGain,
                decayRate = 2.2
            ),
            accentColor = accent,
            waveformBars = bars,
            featured = featured
        )
    }

    private fun buildNotification(
        id: String,
        title: String,
        subtitle: String,
        freqLabel: String,
        themeTag: SknThemePreset,
        accent: Color,
        midiOffsets: List<Pair<Float, Int>>,
        noteLen: Float,
        fmIndex: Double,
        fmRatio: Double,
        subOctave: Double = 0.12,
        shimmerGain: Double = 0.28,
        delayFeedback: Double = 0.18,
        featured: Boolean = false
    ): AudioToneItem {
        val notes = midiOffsets.mapIndexed { idx, (start, midi) ->
            SynthNote(
                startSec = start,
                durationSec = if (idx == midiOffsets.lastIndex) noteLen * 1.45f else noteLen,
                freqHz = midiToHz(midi),
                gain = if (idx == midiOffsets.lastIndex) 0.68 else 0.60,
                fmIndex = fmIndex,
                fmRatio = fmRatio,
                subOctave = subOctave
            )
        }
        val endSec = (midiOffsets.maxOfOrNull { it.first } ?: 0.2f) + noteLen * 1.8f + 0.18f
        val bars = List(12) { idx ->
            val peakIdx = ((midiOffsets.lastOrNull()?.first ?: 0.2f) / endSec * 6f).toInt().coerceIn(1, 5)
            val dist = kotlin.math.abs(idx - peakIdx)
            (1.0f - dist * 0.13f).coerceIn(0.08f, 1.0f)
        }
        return AudioToneItem(
            id = id,
            title = title,
            subtitle = subtitle,
            category = AudioCategory.NOTIFICATION,
            durationSec = endSec.coerceIn(0.42f, 1.25f),
            bpmOrFreqLabel = freqLabel,
            themeTag = themeTag,
            recipe = ToneSynthRecipe(
                notes = notes,
                delaySec = 0.115,
                delayFeedback = delayFeedback,
                shimmerGain = shimmerGain,
                decayRate = 3.1
            ),
            accentColor = accent,
            waveformBars = bars,
            featured = featured
        )
    }

    val ringtones: List<AudioToneItem> = listOf(
        buildRingtone("ring_01_sl8_genesis", "SL8 Genesis", "Flagship cyan arpeggio & deep sub-pulse", "124 BPM · SYNTH", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(72, 76, 79, 84, 0, 83, 79, 76, 72, 76, 79, 84, 86, 84), 0.24f, 0.36f, 1.2, 2.0, 0.32, featured = true),
        buildRingtone("ring_02_cyber_protocol", "Cyber Protocol", "Staccato digital bell telemetry sequence", "132 BPM · BELL", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(81, 86, 88, 0, 81, 84, 91, 0, 81, 86, 88, 93, 91, 88), 0.22f, 0.26f, 2.0, 2.5, 0.14, featured = true),
        buildRingtone("ring_03_titanium_pulse", "Titanium Pulse", "Minimalist industrial groove with crisp highs", "118 BPM · PULSE", SknThemePreset.SL8_CYAN, Color(0xFFE8F1F5), listOf(57, 69, 60, 76, 57, 72, 64, 0, 57, 69, 62, 76, 72, 69), 0.25f, 0.32f, 1.1, 1.5, 0.48),
        buildRingtone("ring_04_neon_drift", "Neon Drift", "Atmospheric cyber pad with shimmering leads", "108 BPM · PAD", SknThemePreset.ULTRAVIOLET, Color(0xFFB388FF), listOf(62, 69, 74, 76, 81, 0, 60, 67, 72, 74, 79, 84), 0.30f, 0.65f, 0.6, 2.0, 0.35, delayFeedback = 0.34),
        buildRingtone("ring_05_apex_signal", "Apex Signal", "High-clarity urgent call for noisy spaces", "140 BPM · ALERT", SknThemePreset.AMBER_CORE, Color(0xFFFFB300), listOf(83, 88, 0, 83, 88, 91, 0, 83, 88, 0, 83, 88, 95, 91), 0.21f, 0.24f, 1.7, 2.0, 0.16),
        buildRingtone("ring_06_frost_chime", "Frost Chime", "Crystalline glass-marimba harmonic cascade", "116 BPM · GLASS", SknThemePreset.SL8_FROST, Color(0xFF009BB8), listOf(84, 88, 91, 96, 0, 91, 88, 86, 88, 91, 96, 91), 0.28f, 0.54f, 2.2, 3.0, 0.08),
        buildRingtone("ring_07_redline_drive", "Redline Drive", "Punchy low-end stealth synth riff", "128 BPM · BASS", SknThemePreset.CRIMSON_PULSE, Color(0xFFFF2A55), listOf(55, 55, 58, 62, 0, 55, 60, 65, 0, 55, 58, 67, 65, 62), 0.23f, 0.28f, 2.3, 1.0, 0.56),
        buildRingtone("ring_08_zero_latency", "Zero Latency", "Geometric micro-pluck cyber melody", "136 BPM · PLUCK", SknThemePreset.MATRIX_EMERALD, Color(0xFF00E676), listOf(76, 79, 83, 88, 83, 79, 86, 0, 76, 79, 83, 88, 91, 88), 0.20f, 0.22f, 1.7, 2.0, 0.15),
        buildRingtone("ring_09_orbital_link", "Orbital Link", "Ascending satellite relay arpeggio", "122 BPM · RELAY", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(67, 74, 79, 83, 86, 83, 79, 0, 69, 76, 81, 86, 88, 86), 0.24f, 0.34f, 1.3, 2.0, 0.26),
        buildRingtone("ring_10_obsidian_echo", "Obsidian Echo", "Deep brooding cyber bassline with glass tops", "112 BPM · DEEP", SknThemePreset.SL8_CYAN, Color(0xFF8A99AA), listOf(50, 62, 65, 69, 0, 50, 62, 72, 69, 0, 53, 65, 74, 69), 0.26f, 0.42f, 1.0, 1.5, 0.52),
        buildRingtone("ring_11_vector_bloom", "Vector Bloom", "Bright uplifting sci-fi pentatonic motif", "126 BPM · BRIGHT", SknThemePreset.SL8_FROST, Color(0xFF00B8D4), listOf(74, 78, 81, 86, 0, 81, 86, 90, 86, 81, 78, 86), 0.25f, 0.40f, 1.5, 2.5, 0.15),
        buildRingtone("ring_12_quantum_step", "Quantum Step", "Syncopated futuristic quantized synth steps", "134 BPM · STEP", SknThemePreset.ULTRAVIOLET, Color(0xFFB388FF), listOf(72, 0, 79, 75, 84, 79, 0, 72, 75, 82, 84, 87, 84, 79), 0.21f, 0.25f, 1.8, 2.0, 0.25),
        buildRingtone("ring_13_chrome_pulse", "Chrome Pulse", "Clean metallic percussion-synth call", "120 BPM · METAL", SknThemePreset.SL8_CYAN, Color(0xFFF4F7FA), listOf(79, 79, 84, 0, 77, 77, 84, 0, 79, 84, 86, 88, 84), 0.25f, 0.30f, 2.5, 3.5, 0.12),
        buildRingtone("ring_14_amber_beacon", "Amber Beacon", "Warm industrial telemetry call tone", "118 BPM · HUD", SknThemePreset.AMBER_CORE, Color(0xFFFFB300), listOf(69, 73, 76, 81, 0, 76, 73, 69, 73, 76, 81, 85), 0.27f, 0.42f, 1.2, 2.0, 0.30),
        buildRingtone("ring_15_stealth_grid", "Stealth Grid", "Crisp nocturnal cyber thriller riff", "130 BPM · DARK", SknThemePreset.CRIMSON_PULSE, Color(0xFFFF2A55), listOf(64, 67, 71, 64, 72, 71, 67, 0, 64, 67, 71, 76, 74, 71), 0.22f, 0.29f, 1.9, 1.5, 0.42),
        buildRingtone("ring_16_matrix_runner", "Matrix Runner", "Rapid phosphor terminal cascade", "142 BPM · FAST", SknThemePreset.MATRIX_EMERALD, Color(0xFF00E676), listOf(69, 72, 76, 81, 76, 72, 79, 83, 81, 76, 72, 79, 84, 88), 0.19f, 0.24f, 1.6, 2.0, 0.22),
        buildRingtone("ring_17_prism_horizon", "Prism Horizon", "Wide shimmering synthwave chord arpeggio", "114 BPM · WAVE", SknThemePreset.ULTRAVIOLET, Color(0xFF64FFDA), listOf(65, 72, 77, 81, 84, 81, 0, 67, 74, 79, 83, 86, 84), 0.27f, 0.50f, 0.9, 2.0, 0.32),
        buildRingtone("ring_18_cryo_glass", "Cryo Glass", "Delicate ice-white bell resonance", "110 BPM · CRYO", SknThemePreset.SL8_FROST, Color(0xFF009BB8), listOf(88, 91, 95, 0, 86, 91, 93, 0, 88, 91, 95, 98, 95), 0.26f, 0.52f, 2.4, 3.0, 0.06),
        buildRingtone("ring_19_sl8_overdrive", "SL8 Overdrive", "High-energy cyber flagship call anthem", "138 BPM · LEAD", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(74, 74, 81, 86, 84, 81, 79, 74, 74, 81, 86, 88, 91, 86), 0.21f, 0.28f, 1.8, 2.0, 0.35),
        buildRingtone("ring_20_neural_sync", "Neural Sync", "Hypnotic dual-octave cyber sequence", "124 BPM · SYNC", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(60, 72, 67, 79, 64, 76, 67, 79, 62, 74, 69, 81, 72, 84), 0.23f, 0.32f, 1.4, 2.0, 0.25),
        buildRingtone("ring_21_reactor_core", "Reactor Core", "Heavy sub-harmonic industrial pulse", "122 BPM · CORE", SknThemePreset.AMBER_CORE, Color(0xFFFFB300), listOf(52, 52, 59, 64, 0, 52, 55, 62, 64, 0, 52, 59, 67, 64), 0.24f, 0.34f, 2.1, 1.0, 0.55),
        buildRingtone("ring_22_crimson_siren", "Crimson Beacon", "Sharp tactical alternating dual-tone", "136 BPM · TAC", SknThemePreset.CRIMSON_PULSE, Color(0xFFFF2A55), listOf(81, 76, 81, 88, 0, 81, 76, 81, 86, 0, 81, 84, 88, 93), 0.21f, 0.26f, 1.9, 2.5, 0.18),
        buildRingtone("ring_23_emerald_stream", "Emerald Stream", "Liquid bio-digital flowing melody", "120 BPM · FLOW", SknThemePreset.MATRIX_EMERALD, Color(0xFF00E676), listOf(71, 74, 78, 83, 86, 83, 78, 74, 76, 79, 83, 88, 86), 0.24f, 0.38f, 1.1, 2.0, 0.24),
        buildRingtone("ring_24_astral_circuit", "Astral Circuit", "Space-age crystalline synth cadence", "116 BPM · SPACE", SknThemePreset.ULTRAVIOLET, Color(0xFFB388FF), listOf(76, 83, 88, 91, 0, 88, 83, 79, 83, 88, 95, 91), 0.27f, 0.48f, 1.5, 3.0, 0.16),
        buildRingtone("ring_25_mono_blade", "Mono Blade", "Ultra-minimal monochrome precision ticks", "130 BPM · MIN", SknThemePreset.SL8_CYAN, Color(0xFFEBF2F7), listOf(72, 0, 72, 79, 0, 72, 77, 0, 72, 79, 84, 0, 79, 72), 0.22f, 0.20f, 2.2, 3.0, 0.15),
        buildRingtone("ring_26_laser_arc", "Laser Arc", "Sweeping bright cyan laser harmonics", "128 BPM · LASER", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(77, 81, 84, 89, 88, 84, 81, 0, 79, 83, 86, 91, 89, 84), 0.23f, 0.34f, 1.6, 2.5, 0.22),
        buildRingtone("ring_27_frost_orbit", "Frost Orbit", "Airy minimal daylight ringtone", "112 BPM · AIRY", SknThemePreset.SL8_FROST, Color(0xFF009BB8), listOf(79, 83, 86, 91, 0, 86, 83, 79, 81, 86, 91, 95), 0.27f, 0.46f, 1.4, 2.0, 0.12),
        buildRingtone("ring_28_volt_runner", "Volt Runner", "Snappy energetic electric bass-lead combo", "140 BPM · VOLT", SknThemePreset.AMBER_CORE, Color(0xFFFFB300), listOf(62, 69, 74, 77, 74, 69, 76, 81, 74, 69, 77, 81, 86, 81), 0.20f, 0.24f, 1.9, 2.0, 0.38),
        buildRingtone("ring_29_cipher_call", "Cipher Call", "Encrypted rhythmic digital code sequence", "134 BPM · CODE", SknThemePreset.MATRIX_EMERALD, Color(0xFF00E676), listOf(84, 84, 79, 84, 0, 86, 84, 79, 0, 84, 88, 91, 88, 84), 0.21f, 0.22f, 2.0, 3.0, 0.12),
        buildRingtone("ring_30_sl8_finale", "SL8 Horizon Prime", "Grand layered SL8 OS flagship signature", "122 BPM · PRIME", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(64, 71, 76, 79, 83, 88, 0, 83, 79, 76, 83, 88, 91, 95), 0.25f, 0.44f, 1.3, 2.0, 0.34)
    )

    val notificationTones: List<AudioToneItem> = listOf(
        buildNotification("notif_01_sl8_ping", "SL8 Ping", "Signature two-note cyan glass ping", "1.2 kHz · CHIME", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(0.0f to 83, 0.13f to 90), 0.28f, 1.8, 2.0, featured = true),
        buildNotification("notif_02_link_sync", "Link Sync", "Crisp ascending harmonic lock-in tone", "880 Hz · SYNC", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(0.0f to 74, 0.12f to 81, 0.24f to 86), 0.24f, 1.5, 2.0, featured = true),
        buildNotification("notif_03_data_drop", "Data Drop", "Minimal sub-thump with sparkle blip", "SUB + 2.4 kHz", SknThemePreset.SL8_CYAN, Color(0xFFE8F1F5), listOf(0.0f to 52, 0.09f to 93), 0.26f, 2.0, 2.0, subOctave = 0.50),
        buildNotification("notif_04_core_alert", "Core Alert", "Precision dual-tone tactical notification", "1.5 kHz · HUD", SknThemePreset.AMBER_CORE, Color(0xFFFFB300), listOf(0.0f to 86, 0.22f to 91), 0.22f, 1.7, 2.0),
        buildNotification("notif_05_cipher_click", "Cipher Click", "Tactile mechanical-digital double tick", "TACTILE · CLICK", SknThemePreset.SL8_FROST, Color(0xFF009BB8), listOf(0.0f to 92, 0.10f to 97), 0.11f, 3.0, 3.5, subOctave = 0.04),
        buildNotification("notif_06_pulse_echo", "Pulse Echo", "Soft resonant cyber sonar ripple", "740 Hz · SONAR", SknThemePreset.ULTRAVIOLET, Color(0xFFB388FF), listOf(0.0f to 78, 0.20f to 85), 0.42f, 1.1, 2.0, delayFeedback = 0.30),
        buildNotification("notif_07_prism_spark", "Prism Spark", "Bright crystalline triad flash", "1.8 kHz · PRISM", SknThemePreset.CRIMSON_PULSE, Color(0xFFFF2A55), listOf(0.0f to 88, 0.07f to 92, 0.14f to 95), 0.28f, 2.3, 3.0),
        buildNotification("notif_08_node_online", "Node Online", "Clean ascending power-up triad chime", "660 Hz · BOOT", SknThemePreset.MATRIX_EMERALD, Color(0xFF00E676), listOf(0.0f to 69, 0.13f to 76, 0.26f to 81), 0.26f, 1.4, 2.0),
        buildNotification("notif_09_cyan_blip", "Cyan Blip", "Ultra-fast single surgical OS blip", "1.4 kHz · BLIP", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(0.0f to 89), 0.22f, 1.6, 2.0),
        buildNotification("notif_10_packet_ack", "Packet ACK", "Quick confirmation double chime", "1.1 kHz · ACK", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(0.0f to 81, 0.11f to 88), 0.19f, 1.5, 2.5),
        buildNotification("notif_11_glass_drop", "Glass Drop", "Pure alabaster water-glass droplet", "1.6 kHz · FROST", SknThemePreset.SL8_FROST, Color(0xFF009BB8), listOf(0.0f to 91, 0.14f to 96), 0.30f, 2.1, 3.0, subOctave = 0.05),
        buildNotification("notif_12_hud_lock", "HUD Lock", "Tight 3-tick targeting lock sound", "1.9 kHz · LOCK", SknThemePreset.AMBER_CORE, Color(0xFFFFB300), listOf(0.0f to 84, 0.08f to 84, 0.16f to 91), 0.14f, 2.2, 2.5),
        buildNotification("notif_13_stealth_tap", "Stealth Tap", "Subtle low-key obsidian tap", "520 Hz · QUIET", SknThemePreset.SL8_CYAN, Color(0xFF8A99AA), listOf(0.0f to 72, 0.12f to 79), 0.20f, 0.8, 1.5, subOctave = 0.32),
        buildNotification("notif_14_redline_ping", "Redline Ping", "Sharp crimson high-priority alert", "1.7 kHz · HIGH", SknThemePreset.CRIMSON_PULSE, Color(0xFFFF2A55), listOf(0.0f to 93, 0.12f to 88, 0.24f to 95), 0.18f, 2.0, 2.0),
        buildNotification("notif_15_bio_chime", "Bio Chime", "Warm phosphor harmonic interval", "980 Hz · BIO", SknThemePreset.MATRIX_EMERALD, Color(0xFF00E676), listOf(0.0f to 79, 0.15f to 86), 0.32f, 1.2, 2.0),
        buildNotification("notif_16_violet_shimmer", "Violet Shimmer", "Ethereal rising 4-note micro-arp", "1.3 kHz · ARP", SknThemePreset.ULTRAVIOLET, Color(0xFFB388FF), listOf(0.0f to 81, 0.08f to 84, 0.16f to 88, 0.24f to 93), 0.24f, 1.6, 2.0),
        buildNotification("notif_17_beacon_one", "Beacon One", "Clean descending cyber confirmation", "1.0 kHz · DOWN", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(0.0f to 88, 0.14f to 81), 0.28f, 1.5, 2.0),
        buildNotification("notif_18_laser_tick", "Laser Tick", "Razor-short futuristic UI tick", "2.6 kHz · TICK", SknThemePreset.SL8_CYAN, Color(0xFFF4F7FA), listOf(0.0f to 98, 0.08f to 102), 0.10f, 2.8, 3.0, subOctave = 0.02),
        buildNotification("notif_19_sub_sonar", "Sub Sonar", "Deep resonant submarine-cyber pulse", "440 Hz · DEEP", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(0.0f to 64, 0.18f to 76), 0.38f, 0.9, 2.0, subOctave = 0.45),
        buildNotification("notif_20_amber_tick", "Amber Signal", "Crisp dual-harmonic gold chime", "1.2 kHz · GOLD", SknThemePreset.AMBER_CORE, Color(0xFFFFB300), listOf(0.0f to 81, 0.14f to 85, 0.26f to 88), 0.22f, 1.6, 2.0),
        buildNotification("notif_21_frost_bell", "Frost Bell", "Minimal pure white studio bell", "1.5 kHz · BELL", SknThemePreset.SL8_FROST, Color(0xFF009BB8), listOf(0.0f to 90), 0.42f, 2.4, 3.0, subOctave = 0.04),
        buildNotification("notif_22_quantum_pop", "Quantum Pop", "Snappy upward pitch-jump pop", "920 Hz · POP", SknThemePreset.ULTRAVIOLET, Color(0xFF64FFDA), listOf(0.0f to 74, 0.06f to 86), 0.18f, 1.7, 2.0),
        buildNotification("notif_23_matrix_beep", "Matrix Beep", "Classic sleek terminal status double-beep", "1.3 kHz · TERM", SknThemePreset.MATRIX_EMERALD, Color(0xFF00E676), listOf(0.0f to 88, 0.13f to 88), 0.13f, 1.9, 2.0),
        buildNotification("notif_24_crimson_snap", "Crimson Snap", "Crisp percussive redline alert", "1.6 kHz · SNAP", SknThemePreset.CRIMSON_PULSE, Color(0xFFFF2A55), listOf(0.0f to 60, 0.05f to 91, 0.16f to 96), 0.16f, 2.3, 2.5, subOctave = 0.35),
        buildNotification("notif_25_orbit_chime", "Orbit Chime", "Soft dual-fifth celestial chime", "830 Hz · ORBIT", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(0.0f to 76, 0.16f to 83), 0.36f, 1.2, 2.0),
        buildNotification("notif_26_titanium_ding", "Titanium Ding", "Metallic precision anodized ping", "1.9 kHz · METAL", SknThemePreset.SL8_CYAN, Color(0xFFEBF2F7), listOf(0.0f to 93, 0.10f to 96), 0.26f, 2.7, 3.5),
        buildNotification("notif_27_relay_tri", "Relay Triad", "Fast three-step telemetry handshake", "1.1 kHz · TRI", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(0.0f to 79, 0.09f to 84, 0.18f to 91), 0.22f, 1.6, 2.0),
        buildNotification("notif_28_amber_drop", "Amber Drop", "Warm descending glass-amber alert", "980 Hz · DROP", SknThemePreset.AMBER_CORE, Color(0xFFFFB300), listOf(0.0f to 88, 0.13f to 83, 0.25f to 79), 0.24f, 1.5, 2.0),
        buildNotification("notif_29_prism_echo", "Prism Echo", "Bright sparkling dual-octave ping", "1.4 kHz · ECHO", SknThemePreset.ULTRAVIOLET, Color(0xFFB388FF), listOf(0.0f to 84, 0.12f to 96), 0.32f, 2.0, 2.5, delayFeedback = 0.28),
        buildNotification("notif_30_sl8_ready", "SL8 Ready", "Signature four-note OS confirmation", "1.2 kHz · SL8", SknThemePreset.SL8_CYAN, Color(0xFF00E5FF), listOf(0.0f to 76, 0.09f to 79, 0.18f to 83, 0.27f to 88), 0.26f, 1.5, 2.0)
    )

    val allTones: List<AudioToneItem> = ringtones + notificationTones
}
