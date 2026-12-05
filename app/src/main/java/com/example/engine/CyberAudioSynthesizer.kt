package com.example.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import com.example.model.AudioToneItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.coroutineContext
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

object CyberAudioSynthesizer {
    const val SAMPLE_RATE = 44100

    fun synthesizePcm(item: AudioToneItem): ShortArray {
        val recipe = item.recipe
        val totalSamples = (item.durationSec * SAMPLE_RATE).toInt().coerceAtLeast(SAMPLE_RATE / 4)
        val mix = DoubleArray(totalSamples)
        val dt = 1.0 / SAMPLE_RATE

        for (ev in recipe.notes) {
            val startIdx = (ev.startSec * SAMPLE_RATE).toInt().coerceIn(0, totalSamples - 1)
            val lenSamples = (ev.durationSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
            val endIdx = (startIdx + lenSamples).coerceAtMost(totalSamples)
            val attackSamples = (ev.attackSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
            val releaseStart = (lenSamples * 0.68).toInt()

            val fStart = ev.freqHz.coerceAtLeast(24.0)
            val fEnd = (ev.freqEndHz ?: ev.freqHz).coerceAtLeast(24.0)
            val hasGlide = ev.freqEndHz != null && ev.freqEndHz != ev.freqHz
            val glideRatio = if (hasGlide) fEnd / fStart else 1.0

            val hasDetune = ev.detuneCents != 0.0
            val detuneFactor = if (hasDetune) 2.0.pow(ev.detuneCents / 1200.0) else 1.0

            var phaseMain = 0.0
            var phaseDetune = 0.0
            var phaseMod = 0.0
            var phaseSub = 0.0

            for (i in startIdx until endIdx) {
                val localIdx = i - startIdx
                val t = localIdx * dt
                val norm = localIdx.toDouble() / lenSamples.toDouble()

                val env = when {
                    localIdx < attackSamples -> localIdx.toDouble() / attackSamples
                    localIdx > releaseStart -> {
                        val relProg = (localIdx - releaseStart).toDouble() / (lenSamples - releaseStart).coerceAtLeast(1)
                        (1.0 - relProg).coerceIn(0.0, 1.0) * exp(-t * (recipe.decayRate + 0.7))
                    }
                    else -> exp(-t * recipe.decayRate)
                }

                val instFreq = if (hasGlide) fStart * glideRatio.pow(norm) else fStart
                val omega = 2.0 * PI * instFreq * dt
                phaseMain += omega
                phaseMod += omega * ev.fmRatio
                phaseSub += omega * 0.5

                val mod = sin(phaseMod) * ev.fmIndex * exp(-t * 4.8)
                var sample = sin(phaseMain + mod)

                if (hasDetune) {
                    phaseDetune += omega * detuneFactor
                    sample = sample * 0.65 + sin(phaseDetune + mod * 0.5) * 0.45
                }
                if (ev.harmonicMix > 0.0) {
                    sample += ev.harmonicMix * sin(phaseMain * 3.0) * exp(-t * 6.5)
                }
                if (recipe.shimmerGain > 0.0) {
                    sample += recipe.shimmerGain * sin(phaseMain * 2.0)
                }
                if (ev.subOctave > 0.0) {
                    sample += ev.subOctave * sin(phaseSub)
                }

                mix[i] += sample * env * ev.gain
            }
        }

        val delaySamples = (recipe.delaySec * SAMPLE_RATE).toInt().coerceIn(1, totalSamples - 1)
        for (i in delaySamples until totalSamples) {
            mix[i] += mix[i - delaySamples] * recipe.delayFeedback
        }

        if (recipe.echo2Sec > 0.01) {
            val delay2Samples = (recipe.echo2Sec * SAMPLE_RATE).toInt().coerceIn(1, totalSamples - 1)
            val fb2 = (recipe.delayFeedback * 0.55).coerceIn(0.05, 0.35)
            for (i in delay2Samples until totalSamples) {
                mix[i] += mix[i - delay2Samples] * fb2
            }
        }

        val fadeSamples = (0.04 * SAMPLE_RATE).toInt().coerceAtMost(totalSamples / 4)
        val pcm = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            var sample = tanh(mix[i] * 0.88)
            if (i > totalSamples - fadeSamples) {
                val fade = (totalSamples - i).toDouble() / fadeSamples
                sample *= fade
            }
            pcm[i] = (sample * Short.MAX_VALUE * 0.92).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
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
        writeShortLE(1)
        writeShortLE(1)
        writeIntLE(SAMPLE_RATE)
        writeIntLE(byteRate)
        writeShortLE(2)
        writeShortLE(16)
        writeString("data")
        writeIntLE(dataSize)

        for (s in pcm) {
            writeShortLE(s.toInt())
        }
        return out.toByteArray()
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
        val cacheFile = File(context.cacheDir, "skn_preview_v3_${item.id}.wav")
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
            while (coroutineContext.isActive && !completed) {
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
            while (coroutineContext.isActive && offset < pcm.size) {
                val count = minOf(chunkSize, pcm.size - offset)
                val written = track.write(pcm, offset, count, AudioTrack.WRITE_BLOCKING)
                if (written <= 0) break
                offset += written
                onProgress((offset.toFloat() / pcm.size.toFloat()).coerceIn(0f, 1f))
            }
            if (coroutineContext.isActive) {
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
