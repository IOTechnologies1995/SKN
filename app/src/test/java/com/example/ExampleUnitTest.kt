package com.example

import com.example.data.SknAudioCatalog
import com.example.data.SknCatalog
import com.example.engine.CyberAudioSynthesizer
import com.example.model.AudioCategory
import com.example.model.LiveWallpaperShader
import com.example.model.WallpaperColorVariant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ExampleUnitTest {

    @Test
    fun catalogMatchesRequestedCountsAndUniqueIds() {
        assertEquals(30, SknAudioCatalog.ringtones.size)
        assertEquals(30, SknAudioCatalog.notificationTones.size)
        assertEquals(60, SknCatalog.audioTones.size)
        assertEquals(25, SknCatalog.wallpapers.size)
        assertEquals(15, SknCatalog.liveWallpapers.size)
        assertTrue(WallpaperColorVariant.entries.size >= 8)

        assertEquals(30, SknCatalog.audioTones.count { it.category == AudioCategory.RINGTONE })
        assertEquals(30, SknCatalog.audioTones.count { it.category == AudioCategory.NOTIFICATION })
        assertEquals(60, SknCatalog.audioTones.map { it.id }.toSet().size)
        assertEquals(25, SknCatalog.wallpapers.map { it.id }.toSet().size)
        assertEquals(15, SknCatalog.liveWallpapers.map { it.id }.toSet().size)
    }

    @Test
    fun cyberAuroraRibbonLiveWallpaperIsPreserved() {
        val aurora = SknCatalog.liveWallpapers.firstOrNull { it.title == "Cyber Aurora Ribbon" }
        assertNotNull("Cyber Aurora Ribbon must be preserved", aurora)
        assertEquals("live_14_digital_aurora", aurora?.id)
        assertEquals(LiveWallpaperShader.DIGITAL_AURORA, aurora?.shader)
    }

    @Test
    fun all60CatalogAudioTonesSynthesizeValidAudibleWav() {
        for (tone in SknCatalog.audioTones) {
            val pcm = CyberAudioSynthesizer.synthesizePcm(tone)
            val peak = pcm.maxOf { abs(it.toInt()) }
            assertTrue("Expected audible peak for ${tone.id}, got $peak", peak > 5000)

            val wav = CyberAudioSynthesizer.synthesizeWavBytes(tone)
            assertTrue("WAV too short for ${tone.id}", wav.size > 44)
            assertEquals("RIFF", String(wav, 0, 4, Charsets.US_ASCII))
            assertEquals("WAVE", String(wav, 8, 4, Charsets.US_ASCII))
            assertEquals("data", String(wav, 36, 4, Charsets.US_ASCII))
        }
    }
}
