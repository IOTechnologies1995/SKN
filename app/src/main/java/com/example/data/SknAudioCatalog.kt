package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.AudioCategory
import com.example.model.AudioToneItem
import com.example.model.SynthNote
import com.example.model.ToneSynthRecipe
import com.example.ui.theme.SknThemePreset
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sin

object SknAudioCatalog {

    private fun midi(n: Int): Double = 440.0 * 2.0.pow((n - 69) / 12.0)

    private fun bars(seed: Int, count: Int = 20): List<Float> =
        List(count) { i ->
            val v = 0.24f + 0.68f * abs(sin(seed * 1.19 + i * 0.63 + sin(i * 0.37 + seed))).toFloat()
            v.coerceIn(0.18f, 0.98f)
        }

    private fun ringSequence(
        id: String,
        title: String,
        subtitle: String,
        bpmLabel: String,
        theme: SknThemePreset,
        accent: Color,
        seed: Int,
        notes: List<SynthNote>,
        durationSec: Float = 4.4f,
        delaySec: Double = 0.16,
        delayFeedback: Double = 0.28,
        shimmer: Double = 0.20,
        decay: Double = 2.1,
        echo2Sec: Double = 0.0,
        featured: Boolean = false
    ): AudioToneItem = AudioToneItem(
        id = id,
        title = title,
        subtitle = subtitle,
        category = AudioCategory.RINGTONE,
        durationSec = durationSec,
        bpmOrFreqLabel = bpmLabel,
        themeTag = theme,
        recipe = ToneSynthRecipe(
            notes = notes,
            delaySec = delaySec,
            delayFeedback = delayFeedback,
            shimmerGain = shimmer,
            decayRate = decay,
            echo2Sec = echo2Sec
        ),
        accentColor = accent,
        waveformBars = bars(seed),
        featured = featured
    )

    private fun notifSequence(
        id: String,
        title: String,
        subtitle: String,
        freqLabel: String,
        theme: SknThemePreset,
        accent: Color,
        seed: Int,
        notes: List<SynthNote>,
        durationSec: Float = 0.95f,
        delaySec: Double = 0.11,
        delayFeedback: Double = 0.20,
        shimmer: Double = 0.24,
        decay: Double = 4.8,
        echo2Sec: Double = 0.0,
        featured: Boolean = false
    ): AudioToneItem = AudioToneItem(
        id = id,
        title = title,
        subtitle = subtitle,
        category = AudioCategory.NOTIFICATION,
        durationSec = durationSec,
        bpmOrFreqLabel = freqLabel,
        themeTag = theme,
        recipe = ToneSynthRecipe(
            notes = notes,
            delaySec = delaySec,
            delayFeedback = delayFeedback,
            shimmerGain = shimmer,
            decayRate = decay,
            echo2Sec = echo2Sec
        ),
        accentColor = accent,
        waveformBars = bars(seed, 16),
        featured = featured
    )

    private fun arpPattern(
        midiNotes: List<Int>,
        stepSec: Float,
        noteDur: Float,
        repeats: Int = 2,
        bassMidi: List<Int> = emptyList(),
        fmIndex: Double = 1.2,
        fmRatio: Double = 2.0,
        detune: Double = 6.0,
        harmonic: Double = 0.12,
        sub: Double = 0.18,
        attack: Double = 0.006
    ): List<SynthNote> {
        val out = mutableListOf<SynthNote>()
        val cycleLen = midiNotes.size * stepSec
        for (r in 0 until repeats) {
            val baseT = r * cycleLen
            midiNotes.forEachIndexed { idx, m ->
                out += SynthNote(
                    startSec = baseT + idx * stepSec,
                    durationSec = noteDur,
                    freqHz = midi(m),
                    gain = if (idx % 4 == 0) 0.62 else 0.50,
                    fmIndex = fmIndex,
                    fmRatio = fmRatio,
                    subOctave = sub,
                    detuneCents = detune,
                    harmonicMix = harmonic,
                    attackSec = attack
                )
            }
            if (bassMidi.isNotEmpty()) {
                val bassStep = cycleLen / bassMidi.size
                bassMidi.forEachIndexed { bi, bm ->
                    out += SynthNote(
                        startSec = baseT + bi * bassStep,
                        durationSec = bassStep * 0.85f,
                        freqHz = midi(bm),
                        gain = 0.56,
                        fmIndex = 0.65,
                        fmRatio = 1.0,
                        subOctave = 0.45,
                        detuneCents = 4.0,
                        attackSec = 0.010
                    )
                }
            }
        }
        return out
    }

    private fun chordProgression(
        chords: List<List<Int>>,
        chordDur: Float,
        gapSec: Float = 0.06f,
        fmIndex: Double = 0.8,
        fmRatio: Double = 2.0,
        detune: Double = 10.0,
        harmonic: Double = 0.08,
        attack: Double = 0.045,
        staggerSec: Float = 0.03f
    ): List<SynthNote> {
        val out = mutableListOf<SynthNote>()
        chords.forEachIndexed { ci, chord ->
            val baseT = ci * (chordDur + gapSec)
            chord.forEachIndexed { ni, m ->
                out += SynthNote(
                    startSec = baseT + ni * staggerSec,
                    durationSec = chordDur,
                    freqHz = midi(m),
                    gain = 0.38,
                    fmIndex = fmIndex,
                    fmRatio = fmRatio,
                    subOctave = if (ni == 0) 0.25 else 0.08,
                    detuneCents = detune,
                    harmonicMix = harmonic,
                    attackSec = attack
                )
            }
        }
        return out
    }

    private fun glidePattern(
        pairs: List<Pair<Int, Int>>,
        stepSec: Float,
        noteDur: Float,
        repeats: Int = 2,
        fmIndex: Double = 0.9,
        fmRatio: Double = 1.5
    ): List<SynthNote> {
        val out = mutableListOf<SynthNote>()
        val cycleLen = pairs.size * stepSec
        for (r in 0 until repeats) {
            pairs.forEachIndexed { i, (m1, m2) ->
                out += SynthNote(
                    startSec = r * cycleLen + i * stepSec,
                    durationSec = noteDur,
                    freqHz = midi(m1),
                    freqEndHz = midi(m2),
                    gain = 0.62,
                    fmIndex = fmIndex,
                    fmRatio = fmRatio,
                    subOctave = 0.20,
                    detuneCents = 5.0,
                    attackSec = 0.005
                )
            }
        }
        return out
    }

    // 30 Brand-New Creative Ringtones
    val ringtones: List<AudioToneItem> = listOf(
        ringSequence(
            id = "ring_v2_01_sl8_horizon_anthem",
            title = "SL8 Horizon Anthem",
            subtitle = "Signature cyan-era SL8 chord bloom & crystal lead",
            bpmLabel = "122 BPM",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF00E5FF),
            seed = 101,
            notes = arpPattern(
                midiNotes = listOf(69, 76, 81, 83, 88, 83, 76, 81),
                stepSec = 0.24f,
                noteDur = 0.42f,
                repeats = 2,
                bassMidi = listOf(45, 52, 41, 48),
                fmIndex = 1.15,
                fmRatio = 2.0,
                detune = 9.0,
                harmonic = 0.14
            ),
            durationSec = 4.6f,
            delaySec = 0.24,
            echo2Sec = 0.36,
            featured = true
        ),
        ringSequence(
            id = "ring_v2_02_neo_tokyo_drift",
            title = "Neo-Tokyo Drift",
            subtitle = "Driving synthwave pentatonic arpeggio & deep bass",
            bpmLabel = "130 BPM",
            theme = SknThemePreset.ULTRAVIOLET,
            accent = Color(0xFFB388FF),
            seed = 102,
            notes = arpPattern(
                midiNotes = listOf(62, 65, 69, 74, 72, 69, 65, 69, 62, 69, 74, 77),
                stepSec = 0.17f,
                noteDur = 0.26f,
                repeats = 2,
                bassMidi = listOf(38, 38, 41, 43),
                fmIndex = 1.8,
                fmRatio = 2.0,
                detune = 12.0,
                harmonic = 0.24
            ),
            durationSec = 4.5f,
            delaySec = 0.17,
            decay = 2.7,
            featured = true
        ),
        ringSequence(
            id = "ring_v2_03_glass_harbor",
            title = "Glass Harbor",
            subtitle = "Sparkling crystalline marimba & water-drop chimes",
            bpmLabel = "112 BPM",
            theme = SknThemePreset.SL8_FROST,
            accent = Color(0xFF00B8D4),
            seed = 103,
            notes = arpPattern(
                midiNotes = listOf(76, 83, 88, 86, 83, 79, 83, 88, 91, 88),
                stepSec = 0.20f,
                noteDur = 0.36f,
                repeats = 2,
                bassMidi = listOf(52, 55),
                fmIndex = 2.2,
                fmRatio = 3.5,
                detune = 4.0,
                sub = 0.08
            ),
            durationSec = 4.4f,
            delaySec = 0.20,
            shimmer = 0.32,
            decay = 2.9,
            featured = true
        ),
        ringSequence(
            id = "ring_v2_04_hyperdrive_ignition",
            title = "Hyperdrive Ignition",
            subtitle = "Rising plasma turbine sweep into soaring triad hook",
            bpmLabel = "128 BPM",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF00E5FF),
            seed = 104,
            notes = listOf(
                SynthNote(0.0f, 0.75f, midi(48), gain = 0.55, freqEndHz = midi(67), fmIndex = 1.6, detuneCents = 14.0, attackSec = 0.04),
                SynthNote(0.70f, 0.55f, midi(72), gain = 0.62, fmIndex = 1.2, detuneCents = 8.0),
                SynthNote(1.10f, 0.55f, midi(76), gain = 0.62, fmIndex = 1.2, detuneCents = 8.0),
                SynthNote(1.50f, 0.70f, midi(79), gain = 0.66, fmIndex = 1.4, detuneCents = 10.0),
                SynthNote(2.25f, 0.65f, midi(50), gain = 0.55, freqEndHz = midi(69), fmIndex = 1.6, detuneCents = 14.0, attackSec = 0.04),
                SynthNote(2.90f, 0.55f, midi(74), gain = 0.62, fmIndex = 1.2, detuneCents = 8.0),
                SynthNote(3.30f, 0.55f, midi(79), gain = 0.64, fmIndex = 1.3, detuneCents = 10.0),
                SynthNote(3.70f, 0.85f, midi(84), gain = 0.70, fmIndex = 1.5, detuneCents = 12.0)
            ),
            durationSec = 4.7f,
            delaySec = 0.18,
            echo2Sec = 0.31,
            decay = 1.9
        ),
        ringSequence(
            id = "ring_v2_05_midnight_monorail",
            title = "Midnight Monorail",
            subtitle = "Hypnotic minimal techno chord stabs & sub groove",
            bpmLabel = "126 BPM",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF38F0FF),
            seed = 105,
            notes = arpPattern(
                midiNotes = listOf(57, 64, 67, 64, 57, 64, 69, 67, 55, 62, 67, 62),
                stepSec = 0.18f,
                noteDur = 0.22f,
                repeats = 2,
                bassMidi = listOf(45, 45, 43, 43),
                fmIndex = 2.0,
                fmRatio = 1.5,
                detune = 7.0,
                harmonic = 0.20,
                attack = 0.003
            ),
            durationSec = 4.5f,
            delaySec = 0.18,
            decay = 3.1
        ),
        ringSequence(
            id = "ring_v2_06_solaris_harp",
            title = "Solaris Harp",
            subtitle = "Sweeping celestial Lydian harp arpeggios in orbit",
            bpmLabel = "98 BPM",
            theme = SknThemePreset.AMBER_CORE,
            accent = Color(0xFFFFB300),
            seed = 106,
            notes = chordProgression(
                chords = listOf(
                    listOf(60, 64, 67, 71, 78, 84),
                    listOf(62, 66, 69, 73, 76, 86),
                    listOf(60, 64, 67, 71, 76, 83),
                    listOf(55, 62, 67, 71, 74, 79)
                ),
                chordDur = 1.05f,
                gapSec = 0.04f,
                fmIndex = 1.3,
                fmRatio = 3.0,
                detune = 6.0,
                attack = 0.012,
                staggerSec = 0.075f
            ),
            durationSec = 4.8f,
            delaySec = 0.22,
            echo2Sec = 0.35,
            shimmer = 0.28,
            decay = 1.6,
            featured = true
        ),
        ringSequence(
            id = "ring_v2_07_velvet_synthline",
            title = "Velvet Synthline",
            subtitle = "Warm detuned analog pad chords in D minor 9",
            bpmLabel = "92 BPM",
            theme = SknThemePreset.ULTRAVIOLET,
            accent = Color(0xFFB388FF),
            seed = 107,
            notes = chordProgression(
                chords = listOf(
                    listOf(50, 57, 60, 64, 69),
                    listOf(48, 55, 60, 62, 67),
                    listOf(46, 53, 57, 60, 65),
                    listOf(45, 52, 57, 60, 64)
                ),
                chordDur = 1.0f,
                gapSec = 0.12f,
                fmIndex = 0.55,
                fmRatio = 1.0,
                detune = 15.0,
                harmonic = 0.10,
                attack = 0.075,
                staggerSec = 0.02f
            ),
            durationSec = 4.8f,
            delaySec = 0.25,
            shimmer = 0.18,
            decay = 1.25
        ),
        ringSequence(
            id = "ring_v2_08_valkyrie_signal",
            title = "Valkyrie Signal",
            subtitle = "Heroic brassy FM call-to-action synth fanfare",
            bpmLabel = "124 BPM",
            theme = SknThemePreset.CRIMSON_PULSE,
            accent = Color(0xFFFF2A55),
            seed = 108,
            notes = arpPattern(
                midiNotes = listOf(64, 71, 76, 76, 74, 71, 76, 83),
                stepSec = 0.25f,
                noteDur = 0.44f,
                repeats = 2,
                bassMidi = listOf(40, 47, 43, 45),
                fmIndex = 2.4,
                fmRatio = 1.0,
                detune = 11.0,
                harmonic = 0.30,
                attack = 0.015
            ),
            durationSec = 4.4f,
            delaySec = 0.19,
            decay = 1.9
        ),
        ringSequence(
            id = "ring_v2_09_cryo_bell_tower",
            title = "Cryo Bell Tower",
            subtitle = "Icy tubular cyber bells with silver octave ring",
            bpmLabel = "104 BPM",
            theme = SknThemePreset.SL8_FROST,
            accent = Color(0xFF009BB8),
            seed = 109,
            notes = arpPattern(
                midiNotes = listOf(84, 79, 81, 76, 79, 84, 88, 79),
                stepSec = 0.28f,
                noteDur = 0.65f,
                repeats = 2,
                fmIndex = 2.8,
                fmRatio = 2.756,
                detune = 3.0,
                sub = 0.05,
                attack = 0.003
            ),
            durationSec = 4.9f,
            delaySec = 0.28,
            shimmer = 0.34,
            decay = 1.5
        ),
        ringSequence(
            id = "ring_v2_10_starlight_kalimba",
            title = "Starlight Kalimba",
            subtitle = "Delicate plucked cyber thumb-piano groove",
            bpmLabel = "116 BPM",
            theme = SknThemePreset.MATRIX_EMERALD,
            accent = Color(0xFF00E676),
            seed = 110,
            notes = arpPattern(
                midiNotes = listOf(72, 76, 79, 84, 79, 76, 74, 79, 83, 86),
                stepSec = 0.20f,
                noteDur = 0.32f,
                repeats = 2,
                fmIndex = 1.5,
                fmRatio = 4.0,
                detune = 2.0,
                sub = 0.15,
                attack = 0.002
            ),
            durationSec = 4.4f,
            delaySec = 0.15,
            decay = 3.2
        ),
        ringSequence(
            id = "ring_v2_11_neon_samurai",
            title = "Neon Samurai",
            subtitle = "Hirajoshi Japanese scale cyber-koto pluck cascade",
            bpmLabel = "118 BPM",
            theme = SknThemePreset.CRIMSON_PULSE,
            accent = Color(0xFFFF2A55),
            seed = 111,
            notes = arpPattern(
                midiNotes = listOf(69, 71, 72, 76, 77, 76, 72, 71, 81, 77, 76, 72),
                stepSec = 0.18f,
                noteDur = 0.30f,
                repeats = 2,
                bassMidi = listOf(45, 41),
                fmIndex = 2.6,
                fmRatio = 3.0,
                detune = 5.0,
                harmonic = 0.22,
                attack = 0.002
            ),
            durationSec = 4.6f,
            delaySec = 0.18,
            decay = 2.8
        ),
        ringSequence(
            id = "ring_v2_12_orbital_sunrise",
            title = "Orbital Sunrise",
            subtitle = "Slowly blooming ambient fifths & glassy shimmer",
            bpmLabel = "84 BPM",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF00E5FF),
            seed = 112,
            notes = chordProgression(
                chords = listOf(
                    listOf(55, 62, 67, 74),
                    listOf(57, 64, 69, 76),
                    listOf(60, 67, 72, 79),
                    listOf(62, 69, 74, 81)
                ),
                chordDur = 1.15f,
                gapSec = 0.04f,
                fmIndex = 0.6,
                fmRatio = 2.0,
                detune = 12.0,
                attack = 0.09,
                staggerSec = 0.05f
            ),
            durationSec = 5.0f,
            delaySec = 0.26,
            echo2Sec = 0.41,
            shimmer = 0.30,
            decay = 1.3
        ),
        ringSequence(
            id = "ring_v2_13_turbo_arcade",
            title = "Turbo Arcade 2099",
            subtitle = "High-energy future-retro chiptune FM micro-arp",
            bpmLabel = "148 BPM",
            theme = SknThemePreset.AMBER_CORE,
            accent = Color(0xFFFFB300),
            seed = 113,
            notes = arpPattern(
                midiNotes = listOf(72, 76, 79, 84, 79, 76, 74, 77, 81, 86, 81, 77, 79, 83, 86, 91),
                stepSec = 0.115f,
                noteDur = 0.16f,
                repeats = 2,
                bassMidi = listOf(48, 50, 55, 48),
                fmIndex = 2.5,
                fmRatio = 2.0,
                detune = 0.0,
                harmonic = 0.38,
                attack = 0.002
            ),
            durationSec = 4.1f,
            delaySec = 0.115,
            decay = 3.8
        ),
        ringSequence(
            id = "ring_v2_14_deep_ocean_sonar",
            title = "Deep Ocean Sonar",
            subtitle = "Warm abyssal sub-pulse & resonant aqua chimes",
            bpmLabel = "96 BPM",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF00B8D4),
            seed = 114,
            notes = glidePattern(
                pairs = listOf(52 to 52, 76 to 79, 71 to 71, 64 to 67, 50 to 50, 74 to 79, 69 to 71, 62 to 64),
                stepSec = 0.27f,
                noteDur = 0.48f,
                repeats = 2,
                fmIndex = 0.7,
                fmRatio = 2.0
            ),
            durationSec = 4.6f,
            delaySec = 0.27,
            echo2Sec = 0.40,
            shimmer = 0.24,
            decay = 1.8
        ),
        ringSequence(
            id = "ring_v2_15_chrome_waltz",
            title = "Chrome Waltz",
            subtitle = "Graceful 3/4 metallic music-box future waltz",
            bpmLabel = "108 BPM",
            theme = SknThemePreset.SL8_FROST,
            accent = Color(0xFFE0F7FA),
            seed = 115,
            notes = arpPattern(
                midiNotes = listOf(69, 76, 81, 72, 76, 84, 71, 76, 83, 69, 76, 81),
                stepSec = 0.19f,
                noteDur = 0.38f,
                repeats = 2,
                bassMidi = listOf(57, 60, 59, 57),
                fmIndex = 1.9,
                fmRatio = 3.0,
                detune = 4.0,
                sub = 0.06,
                attack = 0.003
            ),
            durationSec = 4.8f,
            delaySec = 0.19,
            shimmer = 0.28,
            decay = 2.4
        ),
        ringSequence(
            id = "ring_v2_16_pulse_runner",
            title = "Pulse Runner",
            subtitle = "Syncopated 136 BPM cyberpunk bassline & synth lead",
            bpmLabel = "136 BPM",
            theme = SknThemePreset.MATRIX_EMERALD,
            accent = Color(0xFF00E676),
            seed = 116,
            notes = arpPattern(
                midiNotes = listOf(64, 67, 71, 64, 74, 71, 67, 71, 62, 67, 71, 76),
                stepSec = 0.165f,
                noteDur = 0.24f,
                repeats = 2,
                bassMidi = listOf(40, 40, 43, 47),
                fmIndex = 2.1,
                fmRatio = 1.5,
                detune = 9.0,
                harmonic = 0.25,
                attack = 0.003
            ),
            durationSec = 4.3f,
            delaySec = 0.165,
            decay = 3.0
        ),
        ringSequence(
            id = "ring_v2_17_aether_choir",
            title = "Aether Choir",
            subtitle = "Silk-attack stacked major-9th luminous cyber choir",
            bpmLabel = "86 BPM",
            theme = SknThemePreset.ULTRAVIOLET,
            accent = Color(0xFFCE93D8),
            seed = 117,
            notes = chordProgression(
                chords = listOf(
                    listOf(53, 60, 64, 67, 72),
                    listOf(55, 62, 66, 69, 74),
                    listOf(57, 64, 67, 71, 76),
                    listOf(52, 59, 64, 67, 71)
                ),
                chordDur = 1.1f,
                gapSec = 0.06f,
                fmIndex = 0.45,
                fmRatio = 2.0,
                detune = 16.0,
                attack = 0.11,
                staggerSec = 0.015f
            ),
            durationSec = 4.9f,
            delaySec = 0.24,
            shimmer = 0.26,
            decay = 1.2
        ),
        ringSequence(
            id = "ring_v2_18_quantum_bounce",
            title = "Quantum Bounce",
            subtitle = "Playful elastic pitch-gliding cyber marimba rhythm",
            bpmLabel = "128 BPM",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF00E5FF),
            seed = 118,
            notes = glidePattern(
                pairs = listOf(67 to 72, 72 to 76, 76 to 74, 79 to 84, 76 to 72, 74 to 79, 72 to 67, 79 to 86),
                stepSec = 0.21f,
                noteDur = 0.26f,
                repeats = 2,
                fmIndex = 1.2,
                fmRatio = 2.0
            ),
            durationSec = 3.9f,
            delaySec = 0.14,
            decay = 3.2
        ),
        ringSequence(
            id = "ring_v2_19_glacier_windchime",
            title = "Glacier Windchime",
            subtitle = "Airy high-register crystal windchime cascades",
            bpmLabel = "102 BPM",
            theme = SknThemePreset.SL8_FROST,
            accent = Color(0xFF80DEEA),
            seed = 119,
            notes = arpPattern(
                midiNotes = listOf(88, 91, 95, 93, 88, 86, 91, 95, 98, 95),
                stepSec = 0.19f,
                noteDur = 0.45f,
                repeats = 2,
                fmIndex = 2.3,
                fmRatio = 3.5,
                detune = 7.0,
                sub = 0.04,
                attack = 0.004
            ),
            durationSec = 4.4f,
            delaySec = 0.22,
            echo2Sec = 0.34,
            shimmer = 0.35,
            decay = 2.2
        ),
        ringSequence(
            id = "ring_v2_20_redline_telemetry",
            title = "Redline Telemetry",
            subtitle = "Crisp tactical radar pulse & low percussive thump",
            bpmLabel = "140 BPM",
            theme = SknThemePreset.CRIMSON_PULSE,
            accent = Color(0xFFFF2A55),
            seed = 120,
            notes = arpPattern(
                midiNotes = listOf(76, 76, 83, 76, 79, 76, 84, 83),
                stepSec = 0.21f,
                noteDur = 0.18f,
                repeats = 2,
                bassMidi = listOf(40, 40, 40, 43),
                fmIndex = 2.2,
                fmRatio = 2.5,
                detune = 3.0,
                harmonic = 0.28,
                attack = 0.002
            ),
            durationSec = 3.8f,
            delaySec = 0.105,
            decay = 4.2
        ),
        ringSequence(
            id = "ring_v2_21_ultraviolet_lounge",
            title = "Ultraviolet Lounge",
            subtitle = "Smooth Rhodes FM electric piano neo-soul chords",
            bpmLabel = "94 BPM",
            theme = SknThemePreset.ULTRAVIOLET,
            accent = Color(0xFFB388FF),
            seed = 121,
            notes = chordProgression(
                chords = listOf(
                    listOf(55, 62, 65, 69, 72),
                    listOf(53, 60, 64, 67, 71),
                    listOf(52, 59, 62, 67, 71),
                    listOf(57, 64, 67, 71, 74)
                ),
                chordDur = 0.92f,
                gapSec = 0.14f,
                fmIndex = 1.4,
                fmRatio = 1.0,
                detune = 6.0,
                attack = 0.008,
                staggerSec = 0.025f
            ),
            durationSec = 4.6f,
            delaySec = 0.21,
            shimmer = 0.14,
            decay = 1.75
        ),
        ringSequence(
            id = "ring_v2_22_prism_cascade",
            title = "Prism Cascade",
            subtitle = "Ascending & descending major-7th glass waterfalls",
            bpmLabel = "132 BPM",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF64FFDA),
            seed = 122,
            notes = arpPattern(
                midiNotes = listOf(67, 71, 74, 78, 83, 86, 83, 78, 74, 71, 74, 78, 83, 90),
                stepSec = 0.145f,
                noteDur = 0.28f,
                repeats = 2,
                fmIndex = 1.5,
                fmRatio = 2.0,
                detune = 8.0,
                sub = 0.12
            ),
            durationSec = 4.5f,
            delaySec = 0.145,
            echo2Sec = 0.29,
            shimmer = 0.28,
            decay = 2.5
        ),
        ringSequence(
            id = "ring_v2_23_titan_heartbeat",
            title = "Titan Heartbeat",
            subtitle = "Cinematic deep sub-bass pulse with silver harmonics",
            bpmLabel = "88 BPM",
            theme = SknThemePreset.AMBER_CORE,
            accent = Color(0xFFFFB300),
            seed = 123,
            notes = listOf(
                SynthNote(0.00f, 0.35f, midi(40), freqEndHz = midi(33), gain = 0.78, fmIndex = 0.6, subOctave = 0.55, attackSec = 0.004),
                SynthNote(0.26f, 0.35f, midi(40), freqEndHz = midi(31), gain = 0.65, fmIndex = 0.5, subOctave = 0.55, attackSec = 0.004),
                SynthNote(0.55f, 0.90f, midi(76), gain = 0.48, fmIndex = 1.6, fmRatio = 3.0, detuneCents = 8.0),
                SynthNote(0.85f, 0.90f, midi(83), gain = 0.48, fmIndex = 1.6, fmRatio = 3.0, detuneCents = 8.0),
                SynthNote(1.90f, 0.35f, midi(40), freqEndHz = midi(33), gain = 0.78, fmIndex = 0.6, subOctave = 0.55, attackSec = 0.004),
                SynthNote(2.16f, 0.35f, midi(40), freqEndHz = midi(31), gain = 0.65, fmIndex = 0.5, subOctave = 0.55, attackSec = 0.004),
                SynthNote(2.45f, 0.95f, midi(79), gain = 0.48, fmIndex = 1.6, fmRatio = 3.0, detuneCents = 8.0),
                SynthNote(2.80f, 1.15f, midi(88), gain = 0.54, fmIndex = 1.8, fmRatio = 3.0, detuneCents = 10.0)
            ),
            durationSec = 4.4f,
            delaySec = 0.24,
            shimmer = 0.22,
            decay = 1.7
        ),
        ringSequence(
            id = "ring_v2_24_cyber_bossa",
            title = "Cyber Bossa",
            subtitle = "Breezy syncopated futuristic bossa-nova synth groove",
            bpmLabel = "114 BPM",
            theme = SknThemePreset.MATRIX_EMERALD,
            accent = Color(0xFF00E676),
            seed = 124,
            notes = listOf(
                SynthNote(0.00f, 0.34f, midi(65), gain = 0.50, fmIndex = 1.1, detuneCents = 6.0),
                SynthNote(0.00f, 0.34f, midi(69), gain = 0.44, fmIndex = 1.1, detuneCents = 6.0),
                SynthNote(0.00f, 0.34f, midi(72), gain = 0.44, fmIndex = 1.1, detuneCents = 6.0),
                SynthNote(0.45f, 0.26f, midi(76), gain = 0.56, fmIndex = 1.3),
                SynthNote(0.75f, 0.36f, midi(74), gain = 0.54, fmIndex = 1.3),
                SynthNote(1.20f, 0.34f, midi(64), gain = 0.50, fmIndex = 1.1, detuneCents = 6.0),
                SynthNote(1.20f, 0.34f, midi(67), gain = 0.44, fmIndex = 1.1, detuneCents = 6.0),
                SynthNote(1.20f, 0.34f, midi(71), gain = 0.44, fmIndex = 1.1, detuneCents = 6.0),
                SynthNote(1.65f, 0.26f, midi(74), gain = 0.56, fmIndex = 1.3),
                SynthNote(1.95f, 0.42f, midi(72), gain = 0.58, fmIndex = 1.3),
                SynthNote(2.50f, 0.34f, midi(62), gain = 0.50, fmIndex = 1.1, detuneCents = 6.0),
                SynthNote(2.50f, 0.34f, midi(65), gain = 0.44, fmIndex = 1.1, detuneCents = 6.0),
                SynthNote(2.50f, 0.34f, midi(69), gain = 0.44, fmIndex = 1.1, detuneCents = 6.0),
                SynthNote(2.95f, 0.26f, midi(72), gain = 0.56, fmIndex = 1.3),
                SynthNote(3.25f, 0.70f, midi(76), gain = 0.60, fmIndex = 1.3, detuneCents = 8.0)
            ),
            durationSec = 4.3f,
            delaySec = 0.16,
            decay = 2.4
        ),
        ringSequence(
            id = "ring_v2_25_astral_beacon",
            title = "Astral Beacon",
            subtitle = "Echoing deep-space lighthouse fifths & shimmer tails",
            bpmLabel = "90 BPM",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF00E5FF),
            seed = 125,
            notes = arpPattern(
                midiNotes = listOf(74, 81, 86, 81, 72, 79, 84, 79),
                stepSec = 0.30f,
                noteDur = 0.65f,
                repeats = 2,
                fmIndex = 1.0,
                fmRatio = 2.0,
                detune = 11.0,
                attack = 0.025
            ),
            durationSec = 5.1f,
            delaySec = 0.30,
            echo2Sec = 0.45,
            shimmer = 0.32,
            decay = 1.5
        ),
        ringSequence(
            id = "ring_v2_26_mercury_drop",
            title = "Mercury Drop",
            subtitle = "Liquid pitch-gliding droplets in hypnotic cadence",
            bpmLabel = "120 BPM",
            theme = SknThemePreset.SL8_FROST,
            accent = Color(0xFFE0F7FA),
            seed = 126,
            notes = glidePattern(
                pairs = listOf(69 to 81, 74 to 86, 72 to 84, 76 to 88, 79 to 91, 76 to 88, 74 to 86, 72 to 84),
                stepSec = 0.22f,
                noteDur = 0.22f,
                repeats = 2,
                fmIndex = 0.6,
                fmRatio = 2.0
            ),
            durationSec = 4.1f,
            delaySec = 0.165,
            shimmer = 0.26,
            decay = 3.5
        ),
        ringSequence(
            id = "ring_v2_27_emerald_rain",
            title = "Emerald Rain",
            subtitle = "Polyrhythmic neon raindrop plucks in F# minor",
            bpmLabel = "118 BPM",
            theme = SknThemePreset.MATRIX_EMERALD,
            accent = Color(0xFF00E676),
            seed = 127,
            notes = arpPattern(
                midiNotes = listOf(66, 73, 76, 78, 81, 78, 73, 76, 69, 73, 78, 85),
                stepSec = 0.175f,
                noteDur = 0.28f,
                repeats = 2,
                bassMidi = listOf(42, 45, 49, 42),
                fmIndex = 1.7,
                fmRatio = 3.0,
                detune = 5.0,
                attack = 0.003
            ),
            durationSec = 4.5f,
            delaySec = 0.175,
            decay = 2.9
        ),
        ringSequence(
            id = "ring_v2_28_zero_g_carousel",
            title = "Zero-G Carousel",
            subtitle = "Dreamy detuned lo-fi cyber calliope melody",
            bpmLabel = "106 BPM",
            theme = SknThemePreset.ULTRAVIOLET,
            accent = Color(0xFFCE93D8),
            seed = 128,
            notes = arpPattern(
                midiNotes = listOf(72, 76, 79, 83, 81, 79, 76, 74, 72, 74, 76, 79),
                stepSec = 0.185f,
                noteDur = 0.36f,
                repeats = 2,
                fmIndex = 0.9,
                fmRatio = 2.0,
                detune = 18.0,
                attack = 0.02
            ),
            durationSec = 4.7f,
            delaySec = 0.22,
            shimmer = 0.18,
            decay = 1.9
        ),
        ringSequence(
            id = "ring_v2_29_kinetic_lockstep",
            title = "Kinetic Lockstep",
            subtitle = "Crisp mechanical clicks & bright staccato synth stabs",
            bpmLabel = "134 BPM",
            theme = SknThemePreset.AMBER_CORE,
            accent = Color(0xFFFFB300),
            seed = 129,
            notes = arpPattern(
                midiNotes = listOf(69, 69, 76, 72, 74, 69, 79, 76, 69, 69, 81, 79),
                stepSec = 0.16f,
                noteDur = 0.15f,
                repeats = 2,
                bassMidi = listOf(45, 48, 50, 45),
                fmIndex = 2.5,
                fmRatio = 2.0,
                detune = 4.0,
                harmonic = 0.32,
                attack = 0.002
            ),
            durationSec = 4.1f,
            delaySec = 0.12,
            decay = 4.5
        ),
        ringSequence(
            id = "ring_v2_30_supernova_bloom",
            title = "Supernova Bloom",
            subtitle = "Cinematic swelling progression with glittering finale",
            bpmLabel = "100 BPM",
            theme = SknThemePreset.CRIMSON_PULSE,
            accent = Color(0xFFFF2A55),
            seed = 130,
            notes = chordProgression(
                chords = listOf(
                    listOf(57, 64, 69, 72),
                    listOf(53, 60, 65, 69, 72),
                    listOf(55, 62, 67, 71, 74),
                    listOf(60, 67, 72, 76, 79, 84)
                ),
                chordDur = 1.05f,
                gapSec = 0.05f,
                fmIndex = 1.25,
                fmRatio = 2.0,
                detune = 12.0,
                harmonic = 0.16,
                attack = 0.06,
                staggerSec = 0.04f
            ),
            durationSec = 4.9f,
            delaySec = 0.21,
            echo2Sec = 0.33,
            shimmer = 0.30,
            decay = 1.4
        )
    )

    // 30 Brand-New Creative Notification Tones
    val notificationTones: List<AudioToneItem> = listOf(
        notifSequence(
            id = "notif_v2_01_dewdrop_glass",
            title = "Dewdrop Glass",
            subtitle = "Liquid rising water-drop pitch glide in crystal",
            freqLabel = "GLIDE · 0.6s",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF00E5FF),
            seed = 201,
            notes = listOf(
                SynthNote(0.00f, 0.18f, midi(74), freqEndHz = midi(86), gain = 0.72, fmIndex = 0.4, subOctave = 0.0, attackSec = 0.003),
                SynthNote(0.14f, 0.32f, midi(86), gain = 0.52, fmIndex = 1.2, fmRatio = 3.0, subOctave = 0.0, attackSec = 0.004)
            ),
            durationSec = 0.75f,
            delaySec = 0.11,
            shimmer = 0.28,
            decay = 5.2,
            featured = true
        ),
        notifSequence(
            id = "notif_v2_02_sl8_feather_ping",
            title = "SL8 Feather Ping",
            subtitle = "Signature airy pure harmonic two-note SL8 chime",
            freqLabel = "SL8 · 0.9s",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF00E5FF),
            seed = 202,
            notes = listOf(
                SynthNote(0.00f, 0.38f, midi(81), gain = 0.62, fmIndex = 0.9, fmRatio = 2.0, detuneCents = 6.0),
                SynthNote(0.13f, 0.52f, midi(88), gain = 0.66, fmIndex = 1.1, fmRatio = 2.0, detuneCents = 8.0)
            ),
            durationSec = 0.95f,
            delaySec = 0.14,
            shimmer = 0.30,
            decay = 4.0,
            featured = true
        ),
        notifSequence(
            id = "notif_v2_03_warp_blink",
            title = "Warp Blink",
            subtitle = "Sci-fi micro-warp dip snapping into bright lock",
            freqLabel = "CHIRP · 0.6s",
            theme = SknThemePreset.ULTRAVIOLET,
            accent = Color(0xFFB388FF),
            seed = 203,
            notes = listOf(
                SynthNote(0.00f, 0.14f, midi(84), freqEndHz = midi(72), gain = 0.65, fmIndex = 1.5, attackSec = 0.003),
                SynthNote(0.13f, 0.26f, midi(74), freqEndHz = midi(86), gain = 0.70, fmIndex = 1.3, attackSec = 0.003)
            ),
            durationSec = 0.68f,
            delaySec = 0.10,
            decay = 5.5,
            featured = true
        ),
        notifSequence(
            id = "notif_v2_04_crystal_double_tap",
            title = "Crystal Double-Tap",
            subtitle = "Two ultra-crisp diamond bell clicks",
            freqLabel = "3.5 kHz · 0.7s",
            theme = SknThemePreset.SL8_FROST,
            accent = Color(0xFF00B8D4),
            seed = 204,
            notes = listOf(
                SynthNote(0.00f, 0.16f, midi(88), gain = 0.64, fmIndex = 2.6, fmRatio = 3.5, subOctave = 0.0, attackSec = 0.002),
                SynthNote(0.12f, 0.32f, midi(93), gain = 0.68, fmIndex = 2.4, fmRatio = 3.5, subOctave = 0.0, attackSec = 0.002)
            ),
            durationSec = 0.72f,
            delaySec = 0.11,
            shimmer = 0.34,
            decay = 6.0
        ),
        notifSequence(
            id = "notif_v2_05_holo_bloom",
            title = "Holo Bloom",
            subtitle = "Warm rapid major-9th holographic chord swell",
            freqLabel = "MAJ9 · 1.2s",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF64FFDA),
            seed = 205,
            notes = listOf(
                SynthNote(0.00f, 0.75f, midi(69), gain = 0.42, fmIndex = 0.7, detuneCents = 10.0, attackSec = 0.05),
                SynthNote(0.04f, 0.75f, midi(73), gain = 0.42, fmIndex = 0.7, detuneCents = 10.0, attackSec = 0.05),
                SynthNote(0.08f, 0.75f, midi(76), gain = 0.44, fmIndex = 0.7, detuneCents = 10.0, attackSec = 0.05),
                SynthNote(0.12f, 0.80f, midi(83), gain = 0.46, fmIndex = 0.8, detuneCents = 10.0, attackSec = 0.05)
            ),
            durationSec = 1.25f,
            delaySec = 0.18,
            shimmer = 0.25,
            decay = 2.4,
            featured = true
        ),
        notifSequence(
            id = "notif_v2_06_magnetic_snap",
            title = "Magnetic Snap",
            subtitle = "Tactile low-to-high cyber lock click",
            freqLabel = "TACTILE · 0.5s",
            theme = SknThemePreset.AMBER_CORE,
            accent = Color(0xFFFFB300),
            seed = 206,
            notes = listOf(
                SynthNote(0.00f, 0.08f, midi(57), freqEndHz = midi(48), gain = 0.74, fmIndex = 2.0, subOctave = 0.4, attackSec = 0.001),
                SynthNote(0.07f, 0.18f, midi(76), freqEndHz = midi(81), gain = 0.68, fmIndex = 1.8, subOctave = 0.05, attackSec = 0.002)
            ),
            durationSec = 0.52f,
            delaySec = 0.08,
            decay = 7.5
        ),
        notifSequence(
            id = "notif_v2_07_comet_whistle",
            title = "Comet Whistle",
            subtitle = "Silky downward stardust pitch sweep with echo",
            freqLabel = "SWEEP · 0.9s",
            theme = SknThemePreset.ULTRAVIOLET,
            accent = Color(0xFFCE93D8),
            seed = 207,
            notes = listOf(
                SynthNote(0.00f, 0.42f, midi(95), freqEndHz = midi(79), gain = 0.60, fmIndex = 0.5, detuneCents = 9.0, subOctave = 0.0, attackSec = 0.015)
            ),
            durationSec = 0.95f,
            delaySec = 0.16,
            echo2Sec = 0.28,
            shimmer = 0.30,
            decay = 3.2
        ),
        notifSequence(
            id = "notif_v2_08_aqua_bubble",
            title = "Aqua Bubble",
            subtitle = "Playful upward resonant liquid bubble pop",
            freqLabel = "POP · 0.55s",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF00E5FF),
            seed = 208,
            notes = listOf(
                SynthNote(0.00f, 0.15f, midi(65), freqEndHz = midi(84), gain = 0.74, fmIndex = 0.3, subOctave = 0.0, attackSec = 0.003),
                SynthNote(0.11f, 0.16f, midi(72), freqEndHz = midi(89), gain = 0.55, fmIndex = 0.3, subOctave = 0.0, attackSec = 0.003)
            ),
            durationSec = 0.56f,
            delaySec = 0.09,
            shimmer = 0.14,
            decay = 6.2
        ),
        notifSequence(
            id = "notif_v2_09_koto_flick",
            title = "Koto Flick",
            subtitle = "Expressive cyber-string pluck & overtone shimmer",
            freqLabel = "PLUCK · 0.9s",
            theme = SknThemePreset.CRIMSON_PULSE,
            accent = Color(0xFFFF2A55),
            seed = 209,
            notes = listOf(
                SynthNote(0.00f, 0.10f, midi(76), gain = 0.54, fmIndex = 2.5, fmRatio = 3.0, attackSec = 0.002),
                SynthNote(0.08f, 0.52f, midi(81), gain = 0.68, fmIndex = 2.6, fmRatio = 3.0, harmonicMix = 0.25, attackSec = 0.002)
            ),
            durationSec = 0.90f,
            delaySec = 0.14,
            decay = 3.8
        ),
        notifSequence(
            id = "notif_v2_10_sonar_whisper",
            title = "Sonar Whisper",
            subtitle = "Soft deep submarine ping with resonant echo",
            freqLabel = "SONAR · 1.2s",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF0097B2),
            seed = 210,
            notes = listOf(
                SynthNote(0.00f, 0.55f, midi(79), gain = 0.62, fmIndex = 0.45, fmRatio = 2.0, subOctave = 0.22, attackSec = 0.008)
            ),
            durationSec = 1.25f,
            delaySec = 0.24,
            echo2Sec = 0.48,
            delayFeedback = 0.34,
            shimmer = 0.16,
            decay = 3.0
        ),
        notifSequence(
            id = "notif_v2_11_prism_spark",
            title = "Prism Spark",
            subtitle = "Rapid 3-note glittering upward sparkle burst",
            freqLabel = "SPARK · 0.8s",
            theme = SknThemePreset.SL8_FROST,
            accent = Color(0xFF80DEEA),
            seed = 211,
            notes = listOf(
                SynthNote(0.00f, 0.22f, midi(81), gain = 0.58, fmIndex = 1.8, fmRatio = 3.0, subOctave = 0.0),
                SynthNote(0.075f, 0.24f, midi(85), gain = 0.60, fmIndex = 1.8, fmRatio = 3.0, subOctave = 0.0),
                SynthNote(0.15f, 0.42f, midi(93), gain = 0.64, fmIndex = 1.6, fmRatio = 3.0, subOctave = 0.0)
            ),
            durationSec = 0.85f,
            delaySec = 0.12,
            shimmer = 0.34,
            decay = 4.6
        ),
        notifSequence(
            id = "notif_v2_12_laser_latch",
            title = "Laser Latch",
            subtitle = "Razor-sharp sci-fi shield activation zip",
            freqLabel = "ZIP · 0.55s",
            theme = SknThemePreset.CRIMSON_PULSE,
            accent = Color(0xFFFF2A55),
            seed = 212,
            notes = listOf(
                SynthNote(0.00f, 0.22f, midi(96), freqEndHz = midi(67), gain = 0.66, fmIndex = 2.4, fmRatio = 1.5, harmonicMix = 0.30, attackSec = 0.002),
                SynthNote(0.18f, 0.18f, midi(79), gain = 0.58, fmIndex = 1.8, attackSec = 0.002)
            ),
            durationSec = 0.58f,
            delaySec = 0.09,
            decay = 6.2
        ),
        notifSequence(
            id = "notif_v2_13_frost_chime",
            title = "Frost Chime",
            subtitle = "Cool icy major-7th crystalline glass bell",
            freqLabel = "ICE · 1.1s",
            theme = SknThemePreset.SL8_FROST,
            accent = Color(0xFF009BB8),
            seed = 213,
            notes = listOf(
                SynthNote(0.00f, 0.60f, midi(79), gain = 0.48, fmIndex = 2.0, fmRatio = 2.756, subOctave = 0.0),
                SynthNote(0.06f, 0.65f, midi(86), gain = 0.48, fmIndex = 2.0, fmRatio = 2.756, subOctave = 0.0),
                SynthNote(0.12f, 0.72f, midi(90), gain = 0.46, fmIndex = 2.0, fmRatio = 2.756, subOctave = 0.0)
            ),
            durationSec = 1.15f,
            delaySec = 0.18,
            shimmer = 0.32,
            decay = 2.8
        ),
        notifSequence(
            id = "notif_v2_14_sub_thump_confirm",
            title = "Sub Thump Confirm",
            subtitle = "Minimal deep tactile sub-bass pulse + micro-tick",
            freqLabel = "SUB · 0.55s",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF38F0FF),
            seed = 214,
            notes = listOf(
                SynthNote(0.00f, 0.24f, midi(48), freqEndHz = midi(36), gain = 0.80, fmIndex = 0.5, subOctave = 0.60, attackSec = 0.003),
                SynthNote(0.05f, 0.14f, midi(84), gain = 0.42, fmIndex = 1.4, subOctave = 0.0, attackSec = 0.002)
            ),
            durationSec = 0.56f,
            delaySec = 0.09,
            shimmer = 0.10,
            decay = 6.0
        ),
        notifSequence(
            id = "notif_v2_15_starbird_chirp",
            title = "Starbird Chirp",
            subtitle = "Melodic dual-pitch rising cyber birdcall",
            freqLabel = "BIRDCALL · 0.7s",
            theme = SknThemePreset.MATRIX_EMERALD,
            accent = Color(0xFF00E676),
            seed = 215,
            notes = listOf(
                SynthNote(0.00f, 0.13f, midi(81), freqEndHz = midi(88), gain = 0.64, fmIndex = 0.7, subOctave = 0.0, attackSec = 0.005),
                SynthNote(0.15f, 0.18f, midi(86), freqEndHz = midi(93), gain = 0.66, fmIndex = 0.7, subOctave = 0.0, attackSec = 0.005)
            ),
            durationSec = 0.72f,
            delaySec = 0.12,
            shimmer = 0.22,
            decay = 5.4
        ),
        notifSequence(
            id = "notif_v2_16_telemetry_blip",
            title = "Telemetry Blip",
            subtitle = "Clean triple-pulse aerospace cockpit alert",
            freqLabel = "HUD · 0.75s",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF00E5FF),
            seed = 216,
            notes = listOf(
                SynthNote(0.00f, 0.09f, midi(84), gain = 0.62, fmIndex = 1.6, attackSec = 0.002),
                SynthNote(0.11f, 0.09f, midi(84), gain = 0.62, fmIndex = 1.6, attackSec = 0.002),
                SynthNote(0.22f, 0.22f, midi(91), gain = 0.68, fmIndex = 1.6, attackSec = 0.002)
            ),
            durationSec = 0.76f,
            delaySec = 0.10,
            decay = 6.4
        ),
        notifSequence(
            id = "notif_v2_17_velvet_chord",
            title = "Velvet Chord",
            subtitle = "Soft Rhodes FM electric piano notification ding",
            freqLabel = "EP · 1.1s",
            theme = SknThemePreset.ULTRAVIOLET,
            accent = Color(0xFFB388FF),
            seed = 217,
            notes = listOf(
                SynthNote(0.00f, 0.68f, midi(64), gain = 0.44, fmIndex = 1.3, fmRatio = 1.0, detuneCents = 6.0),
                SynthNote(0.02f, 0.68f, midi(67), gain = 0.44, fmIndex = 1.3, fmRatio = 1.0, detuneCents = 6.0),
                SynthNote(0.04f, 0.72f, midi(71), gain = 0.44, fmIndex = 1.3, fmRatio = 1.0, detuneCents = 6.0),
                SynthNote(0.06f, 0.76f, midi(74), gain = 0.46, fmIndex = 1.3, fmRatio = 1.0, detuneCents = 6.0)
            ),
            durationSec = 1.15f,
            delaySec = 0.17,
            shimmer = 0.12,
            decay = 2.6
        ),
        notifSequence(
            id = "notif_v2_18_phase_whoosh",
            title = "Phase Whoosh",
            subtitle = "Smooth upward detuned shimmer swell",
            freqLabel = "PHASE · 0.9s",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF64FFDA),
            seed = 218,
            notes = listOf(
                SynthNote(0.00f, 0.48f, midi(64), freqEndHz = midi(76), gain = 0.56, fmIndex = 1.1, detuneCents = 18.0, attackSec = 0.08),
                SynthNote(0.05f, 0.50f, midi(71), freqEndHz = midi(83), gain = 0.52, fmIndex = 1.1, detuneCents = 18.0, attackSec = 0.08)
            ),
            durationSec = 0.92f,
            delaySec = 0.15,
            shimmer = 0.28,
            decay = 3.0
        ),
        notifSequence(
            id = "notif_v2_19_kalimba_drop",
            title = "Kalimba Drop",
            subtitle = "Warm wooden-cyber two-note melodic pluck",
            freqLabel = "WOOD · 0.8s",
            theme = SknThemePreset.AMBER_CORE,
            accent = Color(0xFFFFB300),
            seed = 219,
            notes = listOf(
                SynthNote(0.00f, 0.24f, midi(74), gain = 0.66, fmIndex = 1.4, fmRatio = 4.0, attackSec = 0.002),
                SynthNote(0.14f, 0.36f, midi(79), gain = 0.68, fmIndex = 1.4, fmRatio = 4.0, attackSec = 0.002)
            ),
            durationSec = 0.82f,
            delaySec = 0.13,
            shimmer = 0.12,
            decay = 4.8
        ),
        notifSequence(
            id = "notif_v2_20_orbit_dock",
            title = "Orbit Dock",
            subtitle = "Satisfying descending-into-tonic docking chime",
            freqLabel = "DOCK · 0.95s",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF00E5FF),
            seed = 220,
            notes = listOf(
                SynthNote(0.00f, 0.24f, midi(83), gain = 0.58, fmIndex = 1.2, detuneCents = 6.0),
                SynthNote(0.14f, 0.24f, midi(79), gain = 0.60, fmIndex = 1.2, detuneCents = 6.0),
                SynthNote(0.28f, 0.45f, midi(72), gain = 0.66, fmIndex = 1.0, detuneCents = 8.0)
            ),
            durationSec = 0.98f,
            delaySec = 0.14,
            decay = 3.8
        ),
        notifSequence(
            id = "notif_v2_21_sparkle_cascade",
            title = "Sparkle Cascade",
            subtitle = "4-note tiny crystal waterfall alert",
            freqLabel = "ARP · 0.9s",
            theme = SknThemePreset.SL8_FROST,
            accent = Color(0xFFE0F7FA),
            seed = 221,
            notes = listOf(
                SynthNote(0.00f, 0.20f, midi(91), gain = 0.54, fmIndex = 1.7, fmRatio = 3.0, subOctave = 0.0),
                SynthNote(0.06f, 0.20f, midi(88), gain = 0.54, fmIndex = 1.7, fmRatio = 3.0, subOctave = 0.0),
                SynthNote(0.12f, 0.20f, midi(84), gain = 0.56, fmIndex = 1.7, fmRatio = 3.0, subOctave = 0.0),
                SynthNote(0.18f, 0.40f, midi(79), gain = 0.62, fmIndex = 1.5, fmRatio = 3.0, subOctave = 0.0)
            ),
            durationSec = 0.92f,
            delaySec = 0.13,
            shimmer = 0.34,
            decay = 4.4
        ),
        notifSequence(
            id = "notif_v2_22_crimson_alert",
            title = "Crimson Alert",
            subtitle = "Distinctive double-bevel priority notice",
            freqLabel = "PRIORITY · 0.8s",
            theme = SknThemePreset.CRIMSON_PULSE,
            accent = Color(0xFFFF2A55),
            seed = 222,
            notes = listOf(
                SynthNote(0.00f, 0.18f, midi(76), gain = 0.66, fmIndex = 2.3, harmonicMix = 0.26, attackSec = 0.003),
                SynthNote(0.00f, 0.18f, midi(83), gain = 0.52, fmIndex = 2.3, harmonicMix = 0.26, attackSec = 0.003),
                SynthNote(0.22f, 0.26f, midi(79), gain = 0.68, fmIndex = 2.3, harmonicMix = 0.26, attackSec = 0.003),
                SynthNote(0.22f, 0.26f, midi(86), gain = 0.54, fmIndex = 2.3, harmonicMix = 0.26, attackSec = 0.003)
            ),
            durationSec = 0.82f,
            delaySec = 0.11,
            decay = 5.0
        ),
        notifSequence(
            id = "notif_v2_23_bamboo_click",
            title = "Bamboo Click",
            subtitle = "Organic zen-cyber pitched percussion knock",
            freqLabel = "ZEN · 0.55s",
            theme = SknThemePreset.MATRIX_EMERALD,
            accent = Color(0xFF00E676),
            seed = 223,
            notes = listOf(
                SynthNote(0.00f, 0.11f, midi(71), freqEndHz = midi(69), gain = 0.74, fmIndex = 1.9, fmRatio = 2.5, subOctave = 0.05, attackSec = 0.001),
                SynthNote(0.11f, 0.14f, midi(76), freqEndHz = midi(74), gain = 0.70, fmIndex = 1.9, fmRatio = 2.5, subOctave = 0.05, attackSec = 0.001)
            ),
            durationSec = 0.55f,
            delaySec = 0.08,
            shimmer = 0.08,
            decay = 8.2
        ),
        notifSequence(
            id = "notif_v2_24_neon_coin",
            title = "Neon Coin",
            subtitle = "Bright nostalgic future-arcade double chime",
            freqLabel = "ARCADE · 0.8s",
            theme = SknThemePreset.AMBER_CORE,
            accent = Color(0xFFFFB300),
            seed = 224,
            notes = listOf(
                SynthNote(0.00f, 0.11f, midi(83), gain = 0.64, fmIndex = 2.1, harmonicMix = 0.32, attackSec = 0.002),
                SynthNote(0.095f, 0.44f, midi(88), gain = 0.68, fmIndex = 2.1, harmonicMix = 0.32, attackSec = 0.002)
            ),
            durationSec = 0.82f,
            delaySec = 0.12,
            decay = 4.2
        ),
        notifSequence(
            id = "notif_v2_25_aether_breath",
            title = "Aether Breath",
            subtitle = "Gentle high-register airy harmonic sigh",
            freqLabel = "AIR · 1.1s",
            theme = SknThemePreset.SL8_FROST,
            accent = Color(0xFF80DEEA),
            seed = 225,
            notes = listOf(
                SynthNote(0.00f, 0.65f, midi(86), gain = 0.48, fmIndex = 0.35, detuneCents = 14.0, subOctave = 0.0, attackSec = 0.09),
                SynthNote(0.08f, 0.65f, midi(91), gain = 0.46, fmIndex = 0.35, detuneCents = 14.0, subOctave = 0.0, attackSec = 0.09)
            ),
            durationSec = 1.12f,
            delaySec = 0.19,
            shimmer = 0.30,
            decay = 2.6
        ),
        notifSequence(
            id = "notif_v2_26_quantum_flicker",
            title = "Quantum Flicker",
            subtitle = "Rapid shimmering octave flutter burst",
            freqLabel = "FLUTTER · 0.7s",
            theme = SknThemePreset.ULTRAVIOLET,
            accent = Color(0xFFB388FF),
            seed = 226,
            notes = listOf(
                SynthNote(0.00f, 0.10f, midi(76), gain = 0.58, fmIndex = 1.4, attackSec = 0.002),
                SynthNote(0.07f, 0.10f, midi(88), gain = 0.60, fmIndex = 1.4, attackSec = 0.002),
                SynthNote(0.14f, 0.10f, midi(76), gain = 0.58, fmIndex = 1.4, attackSec = 0.002),
                SynthNote(0.21f, 0.28f, midi(88), gain = 0.64, fmIndex = 1.4, attackSec = 0.002)
            ),
            durationSec = 0.72f,
            delaySec = 0.10,
            shimmer = 0.26,
            decay = 5.8
        ),
        notifSequence(
            id = "notif_v2_27_titanium_clink",
            title = "Titanium Clink",
            subtitle = "Clean metallic bar resonance chime",
            freqLabel = "METAL · 0.9s",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFFDCE7EF),
            seed = 227,
            notes = listOf(
                SynthNote(0.00f, 0.58f, midi(85), gain = 0.64, fmIndex = 3.1, fmRatio = 2.756, subOctave = 0.0, attackSec = 0.001)
            ),
            durationSec = 0.92f,
            delaySec = 0.14,
            shimmer = 0.22,
            decay = 3.8
        ),
        notifSequence(
            id = "notif_v2_28_amber_glow",
            title = "Amber Glow",
            subtitle = "Warm golden fifth interval resonant bell",
            freqLabel = "5TH · 1.0s",
            theme = SknThemePreset.AMBER_CORE,
            accent = Color(0xFFFFB300),
            seed = 228,
            notes = listOf(
                SynthNote(0.00f, 0.58f, midi(74), gain = 0.56, fmIndex = 1.1, detuneCents = 7.0, attackSec = 0.01),
                SynthNote(0.11f, 0.64f, midi(81), gain = 0.60, fmIndex = 1.1, detuneCents = 7.0, attackSec = 0.01)
            ),
            durationSec = 1.05f,
            delaySec = 0.16,
            shimmer = 0.20,
            decay = 3.1
        ),
        notifSequence(
            id = "notif_v2_29_pulse_echo",
            title = "Pulse Echo",
            subtitle = "Single crisp laser-glass ping with triple rhythm echo",
            freqLabel = "ECHO · 1.1s",
            theme = SknThemePreset.MATRIX_EMERALD,
            accent = Color(0xFF00E676),
            seed = 229,
            notes = listOf(
                SynthNote(0.00f, 0.20f, midi(84), gain = 0.72, fmIndex = 1.6, fmRatio = 2.0, attackSec = 0.002)
            ),
            durationSec = 1.10f,
            delaySec = 0.17,
            echo2Sec = 0.34,
            delayFeedback = 0.42,
            shimmer = 0.24,
            decay = 5.5
        ),
        notifSequence(
            id = "notif_v2_30_sl8_complete",
            title = "SL8 Complete",
            subtitle = "Resolved triumphant 3-note SL8 OS confirmation",
            freqLabel = "SL8 · 1.0s",
            theme = SknThemePreset.SL8_CYAN,
            accent = Color(0xFF00E5FF),
            seed = 230,
            notes = listOf(
                SynthNote(0.00f, 0.22f, midi(76), gain = 0.58, fmIndex = 1.0, detuneCents = 6.0),
                SynthNote(0.11f, 0.22f, midi(79), gain = 0.60, fmIndex = 1.0, detuneCents = 6.0),
                SynthNote(0.22f, 0.52f, midi(84), gain = 0.66, fmIndex = 1.2, detuneCents = 9.0)
            ),
            durationSec = 1.02f,
            delaySec = 0.15,
            shimmer = 0.28,
            decay = 3.5
        )
    )

    val allTones: List<AudioToneItem> = ringtones + notificationTones
}
