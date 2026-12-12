package com.example

import com.example.media.ReelAudioEngine
import com.example.model.ParticleDensity
import com.example.model.PosterAnimationStyle
import com.example.model.PosterDraft
import com.example.model.ReelMusicCategory
import com.example.model.ReelMusicTrack
import com.example.model.TemplateCategory
import com.example.model.VoiceOverMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs

class ReelAudioAndParticlesTest {

    @Test
    fun `all devotional and celebratory music tracks synthesize non-silent 5s PCM audio`() {
        assertEquals(3, ReelMusicTrack.devotionalTracks.size)
        assertEquals(3, ReelMusicTrack.celebratoryTracks.size)

        val silent = ReelAudioEngine.synthesizeMusicPcm(ReelMusicTrack.NONE)
        assertEquals(ReelAudioEngine.REEL_TOTAL_SAMPLES, silent.size)
        assertTrue(silent.all { it.toInt() == 0 })

        (ReelMusicTrack.devotionalTracks + ReelMusicTrack.celebratoryTracks).forEach { track ->
            val pcm = ReelAudioEngine.synthesizeMusicPcm(track)
            assertEquals(ReelAudioEngine.REEL_TOTAL_SAMPLES, pcm.size)
            val maxAmplitude = pcm.maxOf { abs(it.toInt()) }
            assertTrue("Expected audible waveform for ${track.id}, max=$maxAmplitude", maxAmplitude > 500)
        }
    }

    @Test
    fun `mixPcmTracks ducks background music when voice-over is present`() {
        val music = ShortArray(ReelAudioEngine.SAMPLE_RATE) { 10_000 }
        val voice = ShortArray(ReelAudioEngine.SAMPLE_RATE) { 6_000 }
        val quietVoice = ShortArray(ReelAudioEngine.SAMPLE_RATE) { 0 }

        val musicOnly = ReelAudioEngine.mixPcmTracks(
            musicPcm = music,
            voicePcm = quietVoice,
            musicVolume = 0.8f,
            voiceVolume = 1.0f,
            targetSamples = ReelAudioEngine.SAMPLE_RATE
        )
        val duckedWithVoice = ReelAudioEngine.mixPcmTracks(
            musicPcm = music,
            voicePcm = voice,
            musicVolume = 0.8f,
            voiceVolume = 1.0f,
            targetSamples = ReelAudioEngine.SAMPLE_RATE
        )

        // musicOnly = 10000 * 0.8 = 8000; duckedWithVoice = 10000 * 0.8 * 0.32 + 6000 = 8560 (music part 2560 < 8000)
        assertEquals(8000, musicOnly[100].toInt())
        assertEquals(8560, duckedWithVoice[100].toInt())
    }

    @Test
    fun `WAV header and file round-trip decode cleanly`() {
        val tmpFile = File.createTempFile("utsav_test_wav_", ".wav")
        try {
            val samplePcm = ShortArray(4410) { idx -> ((idx % 100) * 100).toShort() }
            ReelAudioEngine.writeWavFile(samplePcm, tmpFile, sampleRate = ReelAudioEngine.SAMPLE_RATE)
            assertTrue(tmpFile.length() == 44L + samplePcm.size * 2L)

            val readBack = ReelAudioEngine.readWavPcmResampled(tmpFile, targetSamples = 4410)
            assertTrue(readBack != null)
            assertEquals(4410, readBack!!.size)
            assertEquals(samplePcm[250], readBack[250])
        } finally {
            tmpFile.delete()
        }
    }

    @Test
    fun `particle sparkle animation, density, music, and voice-over model mappings resolve cleanly`() {
        assertEquals(
            PosterAnimationStyle.FESTIVE_PARTICLES_SPARKLE,
            PosterAnimationStyle.fromId("particles_sparkle")
        )
        assertEquals(PosterAnimationStyle.NONE, PosterAnimationStyle.fromId("unknown_style"))
        assertEquals(ParticleDensity.GENTLE, ParticleDensity.fromId("gentle"))
        assertEquals(ParticleDensity.FESTIVE, ParticleDensity.fromId("festive"))
        assertEquals(ParticleDensity.GRAND, ParticleDensity.fromId("grand"))
        assertTrue(ParticleDensity.GRAND.multiplier > ParticleDensity.GENTLE.multiplier)

        assertEquals(ReelMusicTrack.AARTI_BELLS, ReelMusicTrack.fromId("aarti_bells"))
        assertEquals(ReelMusicCategory.DEVOTIONAL, ReelMusicTrack.AARTI_BELLS.category)
        assertEquals(ReelMusicCategory.CELEBRATORY, ReelMusicTrack.UTSAV_SHEHNAI.category)
        assertEquals(VoiceOverMode.AI_SPOKEN_GREETING, VoiceOverMode.fromId("tts"))
        assertEquals(VoiceOverMode.MIC_RECORDING, VoiceOverMode.fromId("mic"))
        assertEquals(VoiceOverMode.CUSTOM_VOICE_FILE, VoiceOverMode.fromId("file"))

        val draft = PosterDraft(
            templateId = "diwali",
            category = TemplateCategory.FESTIVALS,
            badge = "शुभ दीपावली",
            title = "दीपावली की शुभकामनाएँ",
            message = "आपके घर सुख-समृद्धि आए",
            ownerOrShopName = "लक्ष्मी स्वीट्स",
            phone = "9876543210",
            addressOrTagline = "जयपुर",
            animationStyle = PosterAnimationStyle.FESTIVE_PARTICLES_SPARKLE,
            particleDensity = ParticleDensity.GRAND,
            reelMusicTrack = ReelMusicTrack.AARTI_BELLS,
            voiceOverMode = VoiceOverMode.AI_SPOKEN_GREETING,
            voiceOverScript = "आप सभी को दीपावली की हार्दिक शुभकामनाएँ!",
            musicVolume = 0.65f
        )

        assertEquals(PosterAnimationStyle.FESTIVE_PARTICLES_SPARKLE, draft.animationStyle)
        assertEquals(ParticleDensity.GRAND, draft.particleDensity)
        assertEquals(ReelMusicTrack.AARTI_BELLS, draft.reelMusicTrack)
        assertEquals(VoiceOverMode.AI_SPOKEN_GREETING, draft.voiceOverMode)
        assertEquals(0.65f, draft.musicVolume, 0.01f)
        val generatedScript = draft.defaultVoiceOverScript()
        assertTrue(generatedScript.contains("दीपावली की शुभकामनाएँ"))
        assertTrue(generatedScript.contains("लक्ष्मी स्वीट्स"))
    }
}
