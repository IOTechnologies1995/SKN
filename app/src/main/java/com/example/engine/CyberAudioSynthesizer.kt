package com.example.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import com.example.model.AudioToneItem
import com.example.model.SynthTonePattern
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

object CyberAudioSynthesizer {
    const val SAMPLE_RATE = 44100

    private data class NoteEvent(
        val startSec: Float,
        val durationSec: Float,
        val freqHz: Double,
        val gain: Double = 0.6,
        val fmIndex: Double = 0.8,
        val fmRatio: Double = 2.0,
        val subOctave: Double = 0.25
    )

    fun synthesizePcm(item: AudioToneItem): ShortArray {
        val totalSamples = (item.durationSec * SAMPLE_RATE).toInt().coerceAtLeast(SAMPLE_RATE / 4)
        val mix = DoubleArray(totalSamples)
        val events = notesForPattern(item.pattern)

        for (ev in events) {
            val startIdx = (ev.startSec * SAMPLE_RATE).toInt().coerceIn(0, totalSamples - 1)
            val lenSamples = (ev.durationSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
            val endIdx = (startIdx + lenSamples).coerceAtMost(totalSamples)
            val attackSamples = (0.008 * SAMPLE_RATE).toInt().coerceAtLeast(1)
            val releaseStart = (lenSamples * 0.65).toInt()

            for (i in startIdx until endIdx) {
                val localIdx = i - startIdx
                val t = localIdx.toDouble() / SAMPLE_RATE
                val env = when {
                    localIdx < attackSamples -> localIdx.toDouble() / attackSamples
                    localIdx > releaseStart -> {
                        val relProg = (localIdx - releaseStart).toDouble() / (lenSamples - releaseStart).coerceAtLeast(1)
                        (1.0 - relProg).coerceIn(0.0, 1.0) * exp(-t * 3.2)
                    }
                    else -> exp(-t * 2.4)
                }

                val mod = sin(2.0 * PI * ev.freqHz * ev.fmRatio * t) * ev.fmIndex * exp(-t * 5.0)
                val carrier = sin(2.0 * PI * ev.freqHz * t + mod)
                val shimmer = 0.22 * sin(2.0 * PI * ev.freqHz * 2.0 * t)
                val sub = ev.subOctave * sin(2.0 * PI * (ev.freqHz * 0.5) * t)
                mix[i] += (carrier + shimmer + sub) * env * ev.gain
            }
        }

        // Subtle futuristic stereo-like feedback delay tail
        val delaySamples = (0.145 * SAMPLE_RATE).toInt()
        val feedback = if (item.durationSec > 1.5f) 0.28 else 0.18
        for (i in delaySamples until totalSamples) {
            mix[i] += mix[i - delaySamples] * feedback
        }

        // Clean soft-clip normalization & fade-out tail
        val fadeSamples = (0.04 * SAMPLE_RATE).toInt().coerceAtMost(totalSamples / 4)
        val pcm = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            var sample = tanh(mix[i] * 0.85)
            if (i > totalSamples - fadeSamples) {
                val fade = (totalSamples - i).toDouble() / fadeSamples
                sample *= fade
            }
            pcm[i] = (sample * Short.MAX_VALUE * 0.92).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return pcm
    }

    fun synthesizeWavBytes(item: AudioToneItem): ByteArray {
        val pcm = synthesizePcm(item)
        val dataSize = pcm.size * 2
        val byteRate = SAMPLE_RATE * 2
        val out = ByteArrayOutputStream(44 + dataSize)

        fun writeString(s: String) = out.write(s.toByteArray(Charsets.US_ASCII))
        fun writeIntLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
            out.write((v shr 16) and 0xFF)
            out.write((v shr 24) and 0xFF)
        }
        fun writeShortLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
        }

        writeString("RIFF")
        writeIntLE(36 + dataSize)
        writeString("WAVE")
        writeString("fmt ")
        writeIntLE(16)
        writeShortLE(1) // PCM
        writeShortLE(1) // Mono
        writeIntLE(SAMPLE_RATE)
        writeIntLE(byteRate)
        writeShortLE(2) // Block align
        writeShortLE(16) // Bits per sample
        writeString("data")
        writeIntLE(dataSize)

        for (s in pcm) {
            writeShortLE(s.toInt())
        }
        return out.toByteArray()
    }

    private fun notesForPattern(pattern: SynthTonePattern): List<NoteEvent> = when (pattern) {
        SynthTonePattern.SL8_GENESIS -> listOf(
            NoteEvent(0.00f, 0.35f, 523.25, 0.55, 1.1, 2.0, 0.35),
            NoteEvent(0.24f, 0.35f, 659.25, 0.55, 1.0, 2.0, 0.25),
            NoteEvent(0.48f, 0.35f, 783.99, 0.60, 1.2, 3.0, 0.20),
            NoteEvent(0.72f, 0.55f, 1046.50, 0.65, 1.4, 2.0, 0.30),
            NoteEvent(1.25f, 0.35f, 987.77, 0.55, 1.0, 2.0, 0.25),
            NoteEvent(1.50f, 0.35f, 783.99, 0.55, 1.0, 2.0, 0.25),
            NoteEvent(1.75f, 0.65f, 659.25, 0.60, 1.2, 2.0, 0.35),
            NoteEvent(2.35f, 0.35f, 523.25, 0.55, 1.1, 2.0, 0.35),
            NoteEvent(2.60f, 0.35f, 659.25, 0.55, 1.1, 2.0, 0.25),
            NoteEvent(2.85f, 0.40f, 783.99, 0.62, 1.3, 3.0, 0.20),
            NoteEvent(3.15f, 0.85f, 1046.50, 0.65, 1.4, 2.0, 0.35)
        )
        SynthTonePattern.CYBER_PROTOCOL -> listOf(
            NoteEvent(0.00f, 0.22f, 880.00, 0.60, 1.8, 2.5, 0.15),
            NoteEvent(0.22f, 0.22f, 1174.66, 0.60, 1.8, 2.5, 0.10),
            NoteEvent(0.44f, 0.30f, 1318.51, 0.65, 2.0, 2.0, 0.15),
            NoteEvent(0.88f, 0.22f, 880.00, 0.55, 1.6, 2.5, 0.15),
            NoteEvent(1.10f, 0.22f, 1046.50, 0.58, 1.6, 2.5, 0.15),
            NoteEvent(1.32f, 0.42f, 1567.98, 0.65, 2.1, 2.0, 0.12),
            NoteEvent(1.90f, 0.22f, 880.00, 0.60, 1.8, 2.5, 0.15),
            NoteEvent(2.12f, 0.22f, 1174.66, 0.60, 1.8, 2.5, 0.10),
            NoteEvent(2.34f, 0.30f, 1318.51, 0.65, 2.0, 2.0, 0.15),
            NoteEvent(2.78f, 0.75f, 1760.00, 0.60, 1.5, 2.0, 0.20)
        )
        SynthTonePattern.TITANIUM_PULSE -> listOf(
            NoteEvent(0.00f, 0.30f, 220.00, 0.65, 0.8, 1.5, 0.55),
            NoteEvent(0.25f, 0.20f, 440.00, 0.50, 1.4, 3.0, 0.10),
            NoteEvent(0.50f, 0.30f, 261.63, 0.65, 0.9, 1.5, 0.50),
            NoteEvent(0.75f, 0.25f, 659.25, 0.55, 1.6, 2.0, 0.10),
            NoteEvent(1.05f, 0.30f, 220.00, 0.65, 0.8, 1.5, 0.55),
            NoteEvent(1.30f, 0.20f, 523.25, 0.55, 1.5, 3.0, 0.10),
            NoteEvent(1.55f, 0.45f, 329.63, 0.65, 1.0, 2.0, 0.45),
            NoteEvent(2.10f, 0.30f, 220.00, 0.65, 0.8, 1.5, 0.55),
            NoteEvent(2.35f, 0.20f, 440.00, 0.50, 1.4, 3.0, 0.10),
            NoteEvent(2.60f, 0.30f, 293.66, 0.65, 0.9, 1.5, 0.50),
            NoteEvent(2.85f, 0.85f, 659.25, 0.60, 1.5, 2.0, 0.20)
        )
        SynthTonePattern.NEON_DRIFT -> listOf(
            NoteEvent(0.00f, 1.40f, 293.66, 0.45, 0.5, 2.0, 0.40),
            NoteEvent(0.00f, 1.40f, 440.00, 0.40, 0.4, 2.0, 0.20),
            NoteEvent(0.35f, 0.60f, 659.25, 0.52, 0.9, 2.0, 0.10),
            NoteEvent(0.85f, 0.70f, 880.00, 0.55, 0.9, 2.0, 0.10),
            NoteEvent(1.55f, 1.40f, 261.63, 0.45, 0.5, 2.0, 0.40),
            NoteEvent(1.55f, 1.40f, 392.00, 0.40, 0.4, 2.0, 0.20),
            NoteEvent(1.90f, 0.60f, 587.33, 0.52, 0.9, 2.0, 0.10),
            NoteEvent(2.45f, 0.80f, 783.99, 0.55, 1.0, 2.0, 0.10),
            NoteEvent(3.25f, 1.10f, 523.25, 0.55, 0.8, 2.0, 0.30)
        )
        SynthTonePattern.APEX_SIGNAL -> listOf(
            NoteEvent(0.00f, 0.20f, 987.77, 0.65, 1.5, 2.0, 0.15),
            NoteEvent(0.22f, 0.20f, 1318.51, 0.65, 1.5, 2.0, 0.15),
            NoteEvent(0.65f, 0.20f, 987.77, 0.65, 1.5, 2.0, 0.15),
            NoteEvent(0.87f, 0.20f, 1318.51, 0.65, 1.5, 2.0, 0.15),
            NoteEvent(1.12f, 0.38f, 1567.98, 0.68, 1.8, 2.0, 0.18),
            NoteEvent(1.75f, 0.20f, 987.77, 0.65, 1.5, 2.0, 0.15),
            NoteEvent(1.97f, 0.20f, 1318.51, 0.65, 1.5, 2.0, 0.15),
            NoteEvent(2.40f, 0.20f, 987.77, 0.65, 1.5, 2.0, 0.15),
            NoteEvent(2.62f, 0.65f, 1567.98, 0.68, 1.8, 2.0, 0.20)
        )
        SynthTonePattern.FROST_CHIME -> listOf(
            NoteEvent(0.00f, 0.55f, 1046.50, 0.50, 2.2, 3.0, 0.08),
            NoteEvent(0.28f, 0.55f, 1318.51, 0.52, 2.2, 3.0, 0.08),
            NoteEvent(0.56f, 0.55f, 1567.98, 0.54, 2.4, 3.0, 0.08),
            NoteEvent(0.84f, 0.70f, 2093.00, 0.50, 2.0, 2.0, 0.05),
            NoteEvent(1.45f, 0.55f, 1567.98, 0.50, 2.2, 3.0, 0.08),
            NoteEvent(1.75f, 0.55f, 1318.51, 0.50, 2.2, 3.0, 0.08),
            NoteEvent(2.05f, 0.60f, 1174.66, 0.52, 2.2, 3.0, 0.08),
            NoteEvent(2.55f, 0.55f, 1318.51, 0.52, 2.2, 3.0, 0.08),
            NoteEvent(2.85f, 0.90f, 1567.98, 0.55, 2.0, 2.0, 0.10)
        )
        SynthTonePattern.REDLINE_DRIVE -> listOf(
            NoteEvent(0.00f, 0.26f, 196.00, 0.70, 2.2, 1.0, 0.60),
            NoteEvent(0.26f, 0.26f, 196.00, 0.65, 2.0, 1.0, 0.55),
            NoteEvent(0.52f, 0.26f, 233.08, 0.70, 2.2, 1.5, 0.55),
            NoteEvent(0.78f, 0.35f, 293.66, 0.72, 2.4, 2.0, 0.50),
            NoteEvent(1.22f, 0.26f, 196.00, 0.70, 2.2, 1.0, 0.60),
            NoteEvent(1.48f, 0.26f, 261.63, 0.70, 2.2, 1.5, 0.55),
            NoteEvent(1.74f, 0.45f, 349.23, 0.70, 2.3, 2.0, 0.45),
            NoteEvent(2.30f, 0.26f, 196.00, 0.70, 2.2, 1.0, 0.60),
            NoteEvent(2.56f, 0.26f, 233.08, 0.70, 2.2, 1.5, 0.55),
            NoteEvent(2.82f, 0.75f, 392.00, 0.70, 2.0, 2.0, 0.45)
        )
        SynthTonePattern.ZERO_LATENCY -> listOf(
            NoteEvent(0.00f, 0.18f, 659.25, 0.60, 1.6, 2.0, 0.15),
            NoteEvent(0.18f, 0.18f, 783.99, 0.60, 1.6, 2.0, 0.15),
            NoteEvent(0.36f, 0.18f, 987.77, 0.60, 1.6, 2.0, 0.15),
            NoteEvent(0.54f, 0.24f, 1318.51, 0.65, 1.8, 2.0, 0.15),
            NoteEvent(0.90f, 0.18f, 987.77, 0.58, 1.6, 2.0, 0.15),
            NoteEvent(1.08f, 0.18f, 783.99, 0.58, 1.6, 2.0, 0.15),
            NoteEvent(1.26f, 0.35f, 1174.66, 0.64, 1.9, 2.0, 0.15),
            NoteEvent(1.75f, 0.18f, 659.25, 0.60, 1.6, 2.0, 0.15),
            NoteEvent(1.93f, 0.18f, 783.99, 0.60, 1.6, 2.0, 0.15),
            NoteEvent(2.11f, 0.18f, 987.77, 0.60, 1.6, 2.0, 0.15),
            NoteEvent(2.29f, 0.24f, 1318.51, 0.65, 1.8, 2.0, 0.15),
            NoteEvent(2.65f, 0.70f, 1567.98, 0.65, 1.8, 2.0, 0.20)
        )

        // Notification Tones
        SynthTonePattern.SL8_PING -> listOf(
            NoteEvent(0.00f, 0.28f, 987.77, 0.65, 1.8, 2.0, 0.10),
            NoteEvent(0.14f, 0.50f, 1479.98, 0.70, 2.0, 2.5, 0.08)
        )
        SynthTonePattern.LINK_SYNC -> listOf(
            NoteEvent(0.00f, 0.22f, 587.33, 0.60, 1.3, 2.0, 0.20),
            NoteEvent(0.14f, 0.24f, 880.00, 0.62, 1.5, 2.0, 0.15),
            NoteEvent(0.28f, 0.48f, 1174.66, 0.68, 1.8, 2.0, 0.12)
        )
        SynthTonePattern.DATA_DROP -> listOf(
            NoteEvent(0.00f, 0.26f, 164.81, 0.75, 0.6, 1.5, 0.65),
            NoteEvent(0.10f, 0.42f, 1760.00, 0.58, 2.2, 2.0, 0.05)
        )
        SynthTonePattern.CORE_ALERT -> listOf(
            NoteEvent(0.00f, 0.20f, 1174.66, 0.65, 1.6, 2.0, 0.15),
            NoteEvent(0.26f, 0.42f, 1567.98, 0.68, 1.8, 2.0, 0.15)
        )
        SynthTonePattern.CIPHER_CLICK -> listOf(
            NoteEvent(0.00f, 0.09f, 1650.0, 0.62, 3.0, 3.5, 0.05),
            NoteEvent(0.11f, 0.16f, 2200.0, 0.58, 2.6, 3.0, 0.05)
        )
        SynthTonePattern.PULSE_ECHO -> listOf(
            NoteEvent(0.00f, 0.65f, 739.99, 0.65, 1.2, 2.0, 0.25),
            NoteEvent(0.22f, 0.65f, 1108.73, 0.50, 1.1, 2.0, 0.15)
        )
        SynthTonePattern.PRISM_SPARK -> listOf(
            NoteEvent(0.00f, 0.35f, 1318.51, 0.55, 2.3, 3.0, 0.05),
            NoteEvent(0.08f, 0.40f, 1661.22, 0.58, 2.3, 3.0, 0.05),
            NoteEvent(0.16f, 0.48f, 1975.53, 0.62, 2.4, 3.0, 0.05)
        )
        SynthTonePattern.NODE_ONLINE -> listOf(
            NoteEvent(0.00f, 0.26f, 440.00, 0.58, 1.1, 2.0, 0.30),
            NoteEvent(0.16f, 0.30f, 659.25, 0.62, 1.3, 2.0, 0.20),
            NoteEvent(0.32f, 0.50f, 880.00, 0.68, 1.5, 2.0, 0.20)
        )
    }
}

class SknAudioPreviewPlayer(private val context: Context) {
    private var playJob: Job? = null
    private var currentMediaPlayer: MediaPlayer? = null
    private var currentTrack: AudioTrack? = null

    fun play(
        scope: CoroutineScope,
        item: AudioToneItem,
        onProgress: (Float) -> Unit,
        onComplete: () -> Unit
    ) {
        stop()
        playJob = scope.launch(Dispatchers.IO) {
            val playedViaMediaPlayer = playWithMediaPlayer(item, onProgress)
            if (!playedViaMediaPlayer && isActive) {
                playWithStreamingAudioTrack(item, onProgress)
            }
            if (isActive) {
                onProgress(1f)
                onComplete()
            }
        }
    }

    private suspend fun playWithMediaPlayer(
        item: AudioToneItem,
        onProgress: (Float) -> Unit
    ): Boolean {
        val cacheFile = File(context.cacheDir, "skn_preview_${item.id}.wav")
        val fileReady = runCatching {
            if (!cacheFile.exists() || cacheFile.length() <= 44L) {
                val wavBytes = CyberAudioSynthesizer.synthesizeWavBytes(item)
                FileOutputStream(cacheFile).use { it.write(wavBytes) }
            }
            cacheFile.exists() && cacheFile.length() > 44L
        }.getOrDefault(false)

        if (!fileReady) return false

        val player = runCatching {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(cacheFile.absolutePath)
                setVolume(1.0f, 1.0f)
                prepare()
            }
        }.getOrNull() ?: return false

        currentMediaPlayer = player
        val durationMs = player.duration.takeIf { it > 0 }
            ?: (item.durationSec * 1000f).toInt().coerceAtLeast(350)

        var completed = false
        player.setOnCompletionListener { completed = true }

        return try {
            player.start()
            val startTime = System.currentTimeMillis()
            while (kotlin.coroutines.coroutineContext.isActive && !completed) {
                val pos = runCatching { player.currentPosition }.getOrDefault(0)
                val elapsed = (System.currentTimeMillis() - startTime).toInt()
                val effectivePos = maxOf(pos, elapsed)
                onProgress((effectivePos.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f))
                if (elapsed >= durationMs + 250) break
                delay(24L)
            }
            true
        } catch (_: Throwable) {
            false
        } finally {
            releaseMediaPlayer(player)
            if (currentMediaPlayer === player) {
                currentMediaPlayer = null
            }
        }
    }

    private suspend fun playWithStreamingAudioTrack(
        item: AudioToneItem,
        onProgress: (Float) -> Unit
    ) {
        val pcm = CyberAudioSynthesizer.synthesizePcm(item)
        val minBuf = AudioTrack.getMinBufferSize(
            CyberAudioSynthesizer.SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(CyberAudioSynthesizer.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull() ?: return

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            releaseTrack(track)
            return
        }

        currentTrack = track
        try {
            track.setVolume(1.0f)
            track.play()

            val chunkSize = 2048
            var offset = 0
            while (kotlin.coroutines.coroutineContext.isActive && offset < pcm.size) {
                val count = minOf(chunkSize, pcm.size - offset)
                val written = track.write(pcm, offset, count, AudioTrack.WRITE_BLOCKING)
                if (written <= 0) break
                offset += written
                onProgress((offset.toFloat() / pcm.size.toFloat()).coerceIn(0f, 1f))
            }
            if (kotlin.coroutines.coroutineContext.isActive) {
                delay(120L)
            }
        } finally {
            releaseTrack(track)
            if (currentTrack === track) {
                currentTrack = null
            }
        }
    }

    fun stop() {
        playJob?.cancel()
        playJob = null
        currentMediaPlayer?.let { releaseMediaPlayer(it) }
        currentMediaPlayer = null
        currentTrack?.let { releaseTrack(it) }
        currentTrack = null
    }

    private fun releaseMediaPlayer(player: MediaPlayer) {
        runCatching {
            if (player.isPlaying) {
                player.stop()
            }
        }
        runCatching { player.release() }
    }

    private fun releaseTrack(track: AudioTrack) {
        runCatching {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop()
            }
            track.release()
        }
    }
}
