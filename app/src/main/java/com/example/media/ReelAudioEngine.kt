package com.example.media

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaRecorder
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.content.ContextCompat
import com.example.i18n.LanguageManager
import com.example.model.PosterDraft
import com.example.model.ReelMusicTrack
import com.example.model.StudioLanguage
import com.example.model.VoiceOverMode
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

object ReelAudioEngine {

    const val SAMPLE_RATE = 44_100
    const val REEL_DURATION_SECONDS = 5
    const val MAX_REEL_DURATION_SECONDS = 15
    const val REEL_TOTAL_SAMPLES = SAMPLE_RATE * REEL_DURATION_SECONDS
    const val MAX_REEL_TOTAL_SAMPLES = SAMPLE_RATE * MAX_REEL_DURATION_SECONDS

    data class VoiceSynthesisResult(
        val file: File?,
        val durationSeconds: Float = 0f,
        val statusMessage: String,
        val errorMessage: String? = null,
        val usedFallbackLocale: Boolean = false
    )

    data class ResolvedReelAudio(
        val mixedPcm: ShortArray?,
        val durationSeconds: Float,
        val videoDurationSeconds: Int,
        val hasMusic: Boolean,
        val hasVoice: Boolean,
        val voiceFile: File? = null,
        val voiceDurationSeconds: Float = 0f,
        val statusMessage: String,
        val voiceError: String? = null
    )

    fun synthesizeMusicPcm(
        track: ReelMusicTrack,
        durationSeconds: Int = REEL_DURATION_SECONDS
    ): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationSeconds).coerceAtLeast(SAMPLE_RATE)
        if (track == ReelMusicTrack.NONE || track == ReelMusicTrack.CUSTOM_AUDIO) {
            return ShortArray(totalSamples)
        }
        val out = ShortArray(totalSamples)
        when (track) {
            ReelMusicTrack.AARTI_BELLS -> synthesizeAartiBells(out)
            ReelMusicTrack.BHAJAN_TANPURA -> synthesizeBhajanTanpura(out)
            ReelMusicTrack.DEVOTIONAL_BANSURI -> synthesizeDevotionalBansuri(out)
            ReelMusicTrack.UTSAV_SHEHNAI -> synthesizeUtsavShehnai(out)
            ReelMusicTrack.SHUBH_VIVAH_BEAT -> synthesizeShubhVivahBeat(out)
            ReelMusicTrack.CELEBRATION_JOY -> synthesizeCelebrationJoy(out)
            ReelMusicTrack.NONE,
            ReelMusicTrack.CUSTOM_AUDIO -> Unit
        }
        return out
    }

    private fun synthesizeAartiBells(out: ShortArray) {
        val bellHits = doubleArrayOf(0.05, 0.95, 1.85, 2.75, 3.65, 4.40)
        val bellFreqs = doubleArrayOf(783.99, 880.0, 1046.50, 783.99, 987.77, 1046.50)
        for (i in out.indices) {
            val t = i.toDouble() / SAMPLE_RATE
            val shankhFade = fadeEnvelope(t, out.size.toDouble() / SAMPLE_RATE)
            val drone = (0.34 * sin(2.0 * PI * 130.81 * t) +
                0.22 * sin(2.0 * PI * 196.00 * t) +
                0.14 * sin(2.0 * PI * 261.63 * t)) * shankhFade

            var bellSum = 0.0
            for (b in bellHits.indices) {
                val dt = t - bellHits[b]
                if (dt >= 0.0 && dt < 1.3) {
                    val env = (dt / 0.008).coerceIn(0.0, 1.0) * exp(-dt * 4.5)
                    val f = bellFreqs[b]
                    bellSum += env * (0.65 * sin(2.0 * PI * f * dt) +
                        0.25 * sin(2.0 * PI * f * 2.0 * dt) +
                        0.12 * sin(2.0 * PI * f * 2.756 * dt))
                }
            }
            val sample = (drone * 4200.0 + bellSum * 9200.0).roundToInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun synthesizeBhajanTanpura(out: ShortArray) {
        val notes = doubleArrayOf(293.66, 329.63, 392.00, 440.00, 587.33, 440.00, 392.00, 293.66)
        val noteDur = 0.62
        for (i in out.indices) {
            val t = i.toDouble() / SAMPLE_RATE
            val envAll = fadeEnvelope(t, out.size.toDouble() / SAMPLE_RATE)
            val tanpura = (0.42 * sin(2.0 * PI * 146.83 * t) +
                0.28 * sin(2.0 * PI * 220.00 * t) +
                0.20 * sin(2.0 * PI * 293.66 * t) +
                0.10 * sin(2.0 * PI * 440.00 * t)) * envAll

            val idx = ((t / noteDur).toInt()).coerceIn(0, notes.lastIndex)
            val localT = t - idx * noteDur
            val chimeEnv = (localT / 0.03).coerceIn(0.0, 1.0) * exp(-localT * 3.8)
            val chime = chimeEnv * (0.75 * sin(2.0 * PI * notes[idx] * localT) +
                0.25 * sin(2.0 * PI * notes[idx] * 2.0 * localT))

            val sample = (tanpura * 4800.0 + chime * 6200.0).roundToInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun synthesizeDevotionalBansuri(out: ShortArray) {
        // Raag Bhupali (Sa Re Ga Pa Dha Sa')
        val melody = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.00, 1046.50, 880.00, 783.99, 659.25, 523.25)
        val noteLen = 0.50
        for (i in out.indices) {
            val t = i.toDouble() / SAMPLE_RATE
            val envAll = fadeEnvelope(t, out.size.toDouble() / SAMPLE_RATE)
            val tanpura = 0.35 * sin(2.0 * PI * 130.81 * t) + 0.22 * sin(2.0 * PI * 196.00 * t)
            val idx = ((t / noteLen).toInt()).coerceIn(0, melody.lastIndex)
            val lt = t - idx * noteLen
            val vibrato = 1.0 + 0.006 * sin(2.0 * PI * 5.2 * lt)
            val freq = melody[idx] * vibrato
            val fluteEnv = (lt / 0.06).coerceIn(0.0, 1.0) * ((noteLen - lt) / 0.08).coerceIn(0.0, 1.0)
            val flute = fluteEnv * (0.86 * sin(2.0 * PI * freq * t) + 0.14 * sin(2.0 * PI * freq * 2.0 * t))
            val sample = ((tanpura * 3400.0 + flute * 8200.0) * envAll).roundToInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun synthesizeUtsavShehnai(out: ShortArray) {
        val melody = doubleArrayOf(392.00, 440.00, 493.88, 587.33, 659.25, 783.99, 659.25, 587.33, 493.88, 587.33)
        val noteLen = 0.50
        for (i in out.indices) {
            val t = i.toDouble() / SAMPLE_RATE
            val envAll = fadeEnvelope(t, out.size.toDouble() / SAMPLE_RATE)
            val idx = ((t / noteLen).toInt()).coerceIn(0, melody.lastIndex)
            val lt = t - idx * noteLen
            val env = (lt / 0.03).coerceIn(0.0, 1.0) * exp(-lt * 1.4)
            val f = melody[idx] * (1.0 + 0.008 * sin(2.0 * PI * 6.0 * t))
            // Warm reed-like odd+even harmonics
            val shehnai = env * (0.60 * sin(2.0 * PI * f * t) +
                0.24 * sin(2.0 * PI * f * 2.0 * t) +
                0.16 * sin(2.0 * PI * f * 3.0 * t))
            // Soft festive beat every 0.5s
            val beatT = t % 0.5
            val dhol = exp(-beatT * 20.0) * sin(2.0 * PI * (115.0 * exp(-beatT * 8.0) + 55.0) * beatT)
            val sample = ((shehnai * 7600.0 + dhol * 3400.0) * envAll).roundToInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun synthesizeShubhVivahBeat(out: ShortArray) {
        val chord = doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 783.99, 659.25, 587.33, 783.99, 659.25, 523.25)
        for (i in out.indices) {
            val t = i.toDouble() / SAMPLE_RATE
            val envAll = fadeEnvelope(t, out.size.toDouble() / SAMPLE_RATE)
            val beatStep = (t / 0.25).toInt()
            val bt = t % 0.25
            val drum = if (beatStep % 2 == 0) {
                exp(-bt * 18.0) * sin(2.0 * PI * 98.0 * bt)
            } else {
                exp(-bt * 28.0) * (0.7 * sin(2.0 * PI * 320.0 * bt) + 0.3 * sin(2.0 * PI * 640.0 * bt))
            }
            val melIdx = ((t / 0.5).toInt()).coerceIn(0, chord.lastIndex)
            val mLt = t % 0.5
            val chime = (mLt / 0.02).coerceIn(0.0, 1.0) * exp(-mLt * 3.2) *
                (0.7 * sin(2.0 * PI * chord[melIdx] * mLt) + 0.3 * sin(2.0 * PI * chord[melIdx] * 2.0 * mLt))
            val sample = ((drum * 5200.0 + chime * 6600.0) * envAll).roundToInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun synthesizeCelebrationJoy(out: ShortArray) {
        val arp = doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 880.00, 1046.50, 783.99, 659.25, 587.33, 659.25, 783.99, 1046.50, 1318.51, 1046.50)
        val stepDur = 0.35
        for (i in out.indices) {
            val t = i.toDouble() / SAMPLE_RATE
            val envAll = fadeEnvelope(t, out.size.toDouble() / SAMPLE_RATE)
            val idx = ((t / stepDur).toInt()).coerceIn(0, arp.lastIndex)
            val lt = t - idx * stepDur
            val env = (lt / 0.015).coerceIn(0.0, 1.0) * exp(-lt * 6.5)
            val f = arp[idx]
            val tone = env * (0.76 * sin(2.0 * PI * f * lt) + 0.24 * sin(2.0 * PI * f * 2.0 * lt))
            val bass = 0.25 * sin(2.0 * PI * 261.63 * t)
            val sample = ((tone * 9400.0 + bass * 3200.0) * envAll).roundToInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun fadeEnvelope(t: Double, totalSec: Double): Double {
        val fadeIn = (t / 0.15).coerceIn(0.0, 1.0)
        val fadeOut = ((totalSec - t) / 0.35).coerceIn(0.0, 1.0)
        return fadeIn * fadeOut
    }

    fun mixPcmTracks(
        musicPcm: ShortArray?,
        voicePcm: ShortArray?,
        musicVolume: Float = 0.72f,
        voiceVolume: Float = 1.0f,
        targetSamples: Int = REEL_TOTAL_SAMPLES
    ): ShortArray {
        val hasVoice = voicePcm != null && voicePcm.any { kotlin.math.abs(it.toInt()) > 120 }
        val effectiveMusicGain = if (hasVoice) {
            musicVolume.coerceIn(0f, 1f) * 0.32f
        } else {
            musicVolume.coerceIn(0f, 1f)
        }
        val effectiveVoiceGain = voiceVolume.coerceIn(0f, 1.25f)
        val out = ShortArray(targetSamples)
        for (i in 0 until targetSamples) {
            val m = if (musicPcm != null && musicPcm.isNotEmpty()) {
                musicPcm[i % musicPcm.size].toFloat() * effectiveMusicGain
            } else {
                0f
            }
            val v = if (voicePcm != null && i < voicePcm.size) {
                voicePcm[i].toFloat() * effectiveVoiceGain
            } else {
                0f
            }
            out[i] = (m + v).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    fun buildWavHeaderBytes(pcmDataByteLength: Int, sampleRate: Int = SAMPLE_RATE, channels: Int = 1): ByteArray {
        val totalDataLen = pcmDataByteLength + 36
        val byteRate = sampleRate * channels * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray(Charsets.US_ASCII))
        header.putInt(totalDataLen)
        header.put("WAVE".toByteArray(Charsets.US_ASCII))
        header.put("fmt ".toByteArray(Charsets.US_ASCII))
        header.putInt(16) // PCM chunk size
        header.putShort(1.toShort()) // PCM format
        header.putShort(channels.toShort())
        header.putInt(sampleRate)
        header.putInt(byteRate)
        header.putShort((channels * 2).toShort())
        header.putShort(16.toShort()) // bits per sample
        header.put("data".toByteArray(Charsets.US_ASCII))
        header.putInt(pcmDataByteLength)
        return header.array()
    }

    fun writeWavFile(pcm: ShortArray, outFile: File, sampleRate: Int = SAMPLE_RATE) {
        outFile.parentFile?.mkdirs()
        val dataBytes = ByteBuffer.allocate(pcm.size * 2).order(ByteOrder.LITTLE_ENDIAN)
        pcm.forEach { dataBytes.putShort(it) }
        val raw = dataBytes.array()
        FileOutputStream(outFile).use { fos ->
            fos.write(buildWavHeaderBytes(raw.size, sampleRate = sampleRate, channels = 1))
            fos.write(raw)
        }
    }

    fun readWavPcmResampled(file: File, targetSamples: Int = REEL_TOTAL_SAMPLES): ShortArray? {
        if (!file.exists() || file.length() <= 44L) return null
        return runCatching {
            val bytes = file.readBytes()
            if (bytes.size <= 44) return null
            val hdr = ByteBuffer.wrap(bytes, 0, 44).order(ByteOrder.LITTLE_ENDIAN)
            if (String(bytes, 0, 4, Charsets.US_ASCII) != "RIFF") return null
            val channels = hdr.getShort(22).toInt().coerceAtLeast(1)
            val srcRate = hdr.getInt(24).coerceAtLeast(8000)
            // Find 'data' chunk robustly
            var offset = 12
            var dataStart = 44
            var dataSize = bytes.size - 44
            while (offset + 8 <= bytes.size) {
                val tag = String(bytes, offset, 4, Charsets.US_ASCII)
                val chunkSize = ByteBuffer.wrap(bytes, offset + 4, 4).order(ByteOrder.LITTLE_ENDIAN).int
                if (tag == "data") {
                    dataStart = offset + 8
                    dataSize = chunkSize.coerceIn(0, bytes.size - dataStart)
                    break
                }
                offset += 8 + chunkSize.coerceAtLeast(0)
            }
            val sampleCount = dataSize / (2 * channels)
            if (sampleCount <= 0) return null
            val mono = ShortArray(sampleCount)
            val bb = ByteBuffer.wrap(bytes, dataStart, dataSize).order(ByteOrder.LITTLE_ENDIAN)
            for (i in 0 until sampleCount) {
                var sum = 0
                for (c in 0 until channels) {
                    sum += bb.short.toInt()
                }
                mono[i] = (sum / channels).toShort()
            }
            resampleLinear(mono, srcRate, SAMPLE_RATE, targetSamples, loopIfShorter = false)
        }.getOrNull()
    }

    fun resampleLinear(
        input: ShortArray,
        srcSampleRate: Int,
        dstSampleRate: Int,
        maxOutputSamples: Int,
        loopIfShorter: Boolean
    ): ShortArray {
        if (input.isEmpty()) return ShortArray(0)
        val ratio = srcSampleRate.toDouble() / dstSampleRate.toDouble().coerceAtLeast(1.0)
        val naturalLength = ((input.size.toDouble() / ratio).roundToInt()).coerceAtLeast(1)
        val finalLen = if (loopIfShorter) maxOutputSamples else naturalLength.coerceAtMost(maxOutputSamples)
        val out = ShortArray(finalLen)
        for (i in 0 until finalLen) {
            val srcPos = if (loopIfShorter) {
                (i * ratio) % input.size
            } else {
                (i * ratio).coerceAtMost((input.size - 1).toDouble())
            }
            val idx0 = srcPos.toInt().coerceIn(0, input.lastIndex)
            val idx1 = if (loopIfShorter) (idx0 + 1) % input.size else (idx0 + 1).coerceAtMost(input.lastIndex)
            val frac = srcPos - idx0
            val v = input[idx0] * (1.0 - frac) + input[idx1] * frac
            out[i] = v.roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    suspend fun resolveReelMixedAudioPcm(
        context: Context,
        draft: PosterDraft,
        language: StudioLanguage
    ): ShortArray? = resolveReelAudioDetailed(context, draft, language).mixedPcm

    suspend fun resolveReelAudioDetailed(
        context: Context,
        draft: PosterDraft,
        language: StudioLanguage,
        voiceOnly: Boolean = false
    ): ResolvedReelAudio = withContext(Dispatchers.IO) {
        var voiceFile: File? = null
        var voiceError: String? = null
        var voiceStatusNote = ""

        val voicePcm: ShortArray? = when (draft.voiceOverMode) {
            VoiceOverMode.NONE -> null
            VoiceOverMode.AI_SPOKEN_GREETING -> {
                val script = draft.voiceOverScript.ifBlank { draft.defaultVoiceOverScript() }
                if (script.isNotBlank()) {
                    val synth = synthesizeTtsVoiceOverDetailed(context, script, language)
                    voiceFile = synth.file
                    voiceError = synth.errorMessage
                    voiceStatusNote = synth.statusMessage
                    synth.file?.let { readWavPcmResampled(it, MAX_REEL_TOTAL_SAMPLES) }
                } else {
                    voiceError = "पहले Spoken Greeting Script लिखें।"
                    null
                }
            }
            VoiceOverMode.MIC_RECORDING,
            VoiceOverMode.CUSTOM_VOICE_FILE -> {
                val uri = draft.voiceOverUri
                if (!uri.isNullOrBlank()) {
                    decodeAudioSourceToPcm(context, uri, loopIfShorter = false, maxSamples = MAX_REEL_TOTAL_SAMPLES)
                } else {
                    voiceError = "पहले वॉइस रिकॉर्ड या ऑडियो फ़ाइल चुनें।"
                    null
                }
            }
        }

        val voiceDurationSec = if (voicePcm != null && voicePcm.isNotEmpty()) {
            voicePcm.size.toFloat() / SAMPLE_RATE.toFloat()
        } else {
            0f
        }
        val targetVideoSeconds = if (voiceDurationSec > 0f) {
            kotlin.math.ceil(voiceDurationSec + 0.6f)
                .toInt()
                .coerceIn(REEL_DURATION_SECONDS, MAX_REEL_DURATION_SECONDS)
        } else {
            REEL_DURATION_SECONDS
        }
        val targetSamples = if (voiceOnly && voicePcm != null && voicePcm.isNotEmpty()) {
            voicePcm.size
        } else {
            targetVideoSeconds * SAMPLE_RATE
        }

        val musicPcm: ShortArray? = if (voiceOnly) {
            null
        } else {
            when (draft.reelMusicTrack) {
                ReelMusicTrack.NONE -> null
                ReelMusicTrack.CUSTOM_AUDIO -> {
                    val uri = draft.customMusicUri
                    if (!uri.isNullOrBlank()) {
                        decodeAudioSourceToPcm(context, uri, loopIfShorter = true, maxSamples = targetSamples)
                    } else {
                        null
                    }
                }
                else -> synthesizeMusicPcm(draft.reelMusicTrack, targetVideoSeconds)
            }
        }

        if (musicPcm == null && voicePcm == null) {
            return@withContext ResolvedReelAudio(
                mixedPcm = null,
                durationSeconds = 0f,
                videoDurationSeconds = REEL_DURATION_SECONDS,
                hasMusic = false,
                hasVoice = false,
                voiceFile = voiceFile,
                voiceDurationSeconds = 0f,
                statusMessage = voiceStatusNote.ifBlank { "कोई ऑडियो उपलब्ध नहीं है।" },
                voiceError = voiceError
            )
        }

        val mixed = mixPcmTracks(
            musicPcm = musicPcm,
            voicePcm = voicePcm,
            musicVolume = draft.musicVolume,
            voiceVolume = 1.12f,
            targetSamples = targetSamples
        )
        val totalDurationSec = mixed.size.toFloat() / SAMPLE_RATE.toFloat()
        val summary = buildString {
            if (voicePcm != null) {
                append(voiceStatusNote.ifBlank { "वॉइस तैयार (${String.format(java.util.Locale.US, "%.1f", voiceDurationSec)}s)" })
            }
            if (musicPcm != null) {
                if (isNotEmpty()) append(" + ")
                append(draft.reelMusicTrack.label)
            }
        }.ifBlank { "ऑडियो तैयार" }

        ResolvedReelAudio(
            mixedPcm = mixed,
            durationSeconds = totalDurationSec,
            videoDurationSeconds = targetVideoSeconds,
            hasMusic = musicPcm != null,
            hasVoice = voicePcm != null,
            voiceFile = voiceFile,
            voiceDurationSeconds = voiceDurationSec,
            statusMessage = summary,
            voiceError = voiceError
        )
    }

    fun decodeAudioSourceToPcm(
        context: Context,
        uriString: String,
        loopIfShorter: Boolean,
        maxSamples: Int = REEL_TOTAL_SAMPLES
    ): ShortArray? {
        val parsed = runCatching { Uri.parse(uriString) }.getOrNull() ?: return null
        if (parsed.scheme == "file" && parsed.path != null) {
            val file = File(parsed.path!!)
            readWavPcmResampled(file, maxSamples)?.let { decoded ->
                return if (loopIfShorter && decoded.size < maxSamples) {
                    resampleLinear(decoded, SAMPLE_RATE, SAMPLE_RATE, maxSamples, loopIfShorter = true)
                } else {
                    decoded
                }
            }
        }

        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        return runCatching {
            extractor.setDataSource(context, parsed, null)
            var audioTrackIndex = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val trackFormat = extractor.getTrackFormat(i)
                val mime = trackFormat.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    format = trackFormat
                    break
                }
            }
            if (audioTrackIndex < 0 || format == null) return null
            extractor.selectTrack(audioTrackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME)!!
            var sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            var channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)

            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val pcmOut = ByteArrayOutputStream()
            val maxSeconds = ((maxSamples.toFloat() / SAMPLE_RATE.toFloat()) + 1f).toInt().coerceIn(REEL_DURATION_SECONDS + 1, MAX_REEL_DURATION_SECONDS + 2)
            val maxSourceBytes = sampleRate * channels * 2 * maxSeconds
            val bufferInfo = MediaCodec.BufferInfo()
            var sawInputEos = false
            var sawOutputEos = false

            while (!sawOutputEos && pcmOut.size() < maxSourceBytes) {
                if (!sawInputEos) {
                    val inIdx = codec.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)!!
                        val sampleSize = extractor.readSampleData(inBuf, 0)
                        if (sampleSize < 0) {
                            codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            sawInputEos = true
                        } else {
                            codec.queueInputBuffer(inIdx, 0, sampleSize, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }
                val outIdx = codec.dequeueOutputBuffer(bufferInfo, 10_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outFmt = codec.outputFormat
                        if (outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            sampleRate = outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                        }
                        if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                            channels = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
                        }
                    }
                    outIdx >= 0 -> {
                        val outBuf = codec.getOutputBuffer(outIdx)
                        if (outBuf != null && bufferInfo.size > 0) {
                            outBuf.position(bufferInfo.offset)
                            outBuf.limit(bufferInfo.offset + bufferInfo.size)
                            val chunk = ByteArray(bufferInfo.size)
                            outBuf.get(chunk)
                            pcmOut.write(chunk)
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            sawOutputEos = true
                        }
                    }
                }
            }

            val rawBytes = pcmOut.toByteArray()
            val frameCount = rawBytes.size / (2 * channels)
            if (frameCount <= 0) return null
            val mono = ShortArray(frameCount)
            val bb = ByteBuffer.wrap(rawBytes).order(ByteOrder.LITTLE_ENDIAN)
            for (i in 0 until frameCount) {
                var sum = 0
                for (c in 0 until channels) {
                    sum += bb.short.toInt()
                }
                mono[i] = (sum / channels).toShort()
            }
            resampleLinear(mono, sampleRate, SAMPLE_RATE, maxSamples, loopIfShorter = loopIfShorter)
        }.getOrNull().also {
            runCatching { codec?.stop() }
            runCatching { codec?.release() }
            runCatching { extractor.release() }
        }
    }

    suspend fun synthesizeTtsVoiceOverToFile(
        context: Context,
        text: String,
        language: StudioLanguage
    ): File? = synthesizeTtsVoiceOverDetailed(context, text, language).file

    suspend fun synthesizeTtsVoiceOverDetailed(
        context: Context,
        text: String,
        language: StudioLanguage
    ): VoiceSynthesisResult {
        val cleanText = text.trim().take(360)
        if (cleanText.isBlank()) {
            return VoiceSynthesisResult(
                file = null,
                statusMessage = "स्क्रिप्ट खाली है",
                errorMessage = "कृपया पहले बोलने वाला संदेश लिखें।"
            )
        }

        val synthResult = withTimeoutOrNull(18_000L) {
            val dir = File(context.cacheDir, "voiceovers").apply { mkdirs() }
            // Keep cache small
            dir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(5)?.forEach {
                runCatching { it.delete() }
            }
            val outFile = File(dir, "tts_voice_${System.currentTimeMillis()}.wav")
            val targetLocale = LanguageManager.localeFor(language)

            withContext(Dispatchers.Main) {
                suspendCancellableCoroutine { cont: CancellableContinuation<VoiceSynthesisResult> ->
                    var tts: TextToSpeech? = null
                    val finished = AtomicBoolean(false)
                    var fallbackUsed = false
                    fun finish(result: VoiceSynthesisResult) {
                        if (finished.compareAndSet(false, true)) {
                            runCatching { tts?.stop() }
                            runCatching { tts?.shutdown() }
                            if (cont.isActive) cont.resume(result)
                        }
                    }

                    tts = TextToSpeech(context.applicationContext) { status ->
                        if (status != TextToSpeech.SUCCESS) {
                            finish(
                                VoiceSynthesisResult(
                                    file = null,
                                    statusMessage = "TTS इंजन उपलब्ध नहीं",
                                    errorMessage = "फ़ोन में Text-to-Speech इंजन चालू नहीं है। सेटिंग → Text-to-Speech में Google Speech चालू करें।"
                                )
                            )
                            return@TextToSpeech
                        }
                        val engine = tts ?: run {
                            finish(
                                VoiceSynthesisResult(
                                    file = null,
                                    statusMessage = "TTS शुरू नहीं हुआ",
                                    errorMessage = "कृपया दोबारा प्रयास करें या 'Speak Live' आज़माएँ।"
                                )
                            )
                            return@TextToSpeech
                        }
                        val langSupport = engine.setLanguage(targetLocale)
                        if (langSupport == TextToSpeech.LANG_MISSING_DATA || langSupport == TextToSpeech.LANG_NOT_SUPPORTED) {
                            fallbackUsed = true
                            engine.setLanguage(java.util.Locale.getDefault())
                        }
                        engine.setSpeechRate(0.95f)
                        engine.setPitch(1.0f)
                        val utteranceId = "utsav_vo_${System.currentTimeMillis()}"
                        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(id: String?) = Unit
                            override fun onDone(id: String?) {
                                if (id == utteranceId) {
                                    if (outFile.exists() && outFile.length() > 44L) {
                                        val pcm = readWavPcmResampled(outFile, MAX_REEL_TOTAL_SAMPLES)
                                        val durSec = if (pcm != null && pcm.isNotEmpty()) {
                                            pcm.size.toFloat() / SAMPLE_RATE.toFloat()
                                        } else 0f
                                        val msg = if (fallbackUsed) {
                                            "${language.nativeName} वॉइस पैक नहीं मिला — डिफ़ॉल्ट आवाज़ में बनी (${String.format(java.util.Locale.US, "%.1f", durSec)}s)"
                                        } else {
                                            "${language.nativeName} आवाज़ तैयार ✓ (${String.format(java.util.Locale.US, "%.1f", durSec)}s)"
                                        }
                                        finish(
                                            VoiceSynthesisResult(
                                                file = outFile,
                                                durationSeconds = durSec,
                                                statusMessage = msg,
                                                usedFallbackLocale = fallbackUsed
                                            )
                                        )
                                    } else {
                                        finish(
                                            VoiceSynthesisResult(
                                                file = null,
                                                statusMessage = "ऑडियो फ़ाइल खाली बनी",
                                                errorMessage = "फ़ोन के TTS ने फ़ाइल सेव नहीं की। 'Speak Live' से सीधे सुनें या सेटिंग में ${language.nativeName} वॉइस पैक डाउनलोड करें।"
                                            )
                                        )
                                    }
                                }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(id: String?) {
                                if (id == utteranceId) {
                                    finish(
                                        VoiceSynthesisResult(
                                            file = null,
                                            statusMessage = "आवाज़ जनरेट नहीं हो सकी",
                                            errorMessage = "${language.nativeName} आवाज़ बनाने में त्रुटि आई। 'Speak Live' या 'Record My Voice' का उपयोग करें।"
                                        )
                                    )
                                }
                            }

                            override fun onError(id: String?, errorCode: Int) {
                                if (id == utteranceId) {
                                    finish(
                                        VoiceSynthesisResult(
                                            file = null,
                                            statusMessage = "TTS त्रुटि ($errorCode)",
                                            errorMessage = "${language.nativeName} वॉइस पैक उपलब्ध नहीं या व्यस्त है — 'Speak Live' से सुनें या दोबारा कोशिश करें।"
                                        )
                                    )
                                }
                            }
                        })
                        val params = Bundle()
                        val synthRes = engine.synthesizeToFile(cleanText, params, outFile, utteranceId)
                        if (synthRes != TextToSpeech.SUCCESS) {
                            finish(
                                VoiceSynthesisResult(
                                    file = null,
                                    statusMessage = "फ़ाइल निर्माण विफल",
                                    errorMessage = "यह फ़ोन ऑटो-फ़ाइल वॉइस सपोर्ट नहीं करता। 'Speak Live' से तुरंत सुनें।"
                                )
                            )
                        }
                    }

                    cont.invokeOnCancellation {
                        if (finished.compareAndSet(false, true)) {
                            runCatching { tts.stop() }
                            runCatching { tts.shutdown() }
                        }
                    }
                }
            }
        }

        return synthResult ?: VoiceSynthesisResult(
            file = null,
            statusMessage = "वॉइस टाइमआउट",
            errorMessage = "आवाज़ बनने में ज़्यादा समय लगा (18s)। छोटा संदेश लिखें या 'Speak Live' दबाएँ।"
        )
    }
}

/**
 * Fallback live speaker using Android TextToSpeech.speak() when synthesizeToFile()
 * is blocked or unavailable on a device, so the user can always hear the script immediately.
 */
object LiveVoiceSpeaker {
    private var activeTts: TextToSpeech? = null
    private val activeFlag = AtomicBoolean(false)

    fun stop() {
        activeFlag.set(false)
        runCatching { activeTts?.stop() }
        runCatching { activeTts?.shutdown() }
        activeTts = null
    }

    fun speak(
        context: Context,
        text: String,
        language: StudioLanguage,
        onStarted: () -> Unit = {},
        onFinished: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        stop()
        val clean = text.trim().take(360)
        if (clean.isBlank()) {
            onError("कृपया पहले बोलने वाला संदेश लिखें।")
            return
        }
        val locale = LanguageManager.localeFor(language)
        activeFlag.set(true)
        var ttsRef: TextToSpeech? = null
        ttsRef = TextToSpeech(context.applicationContext) { status ->
            if (!activeFlag.get()) {
                runCatching { ttsRef?.shutdown() }
                return@TextToSpeech
            }
            val engine = ttsRef
            if (status != TextToSpeech.SUCCESS || engine == null) {
                activeFlag.set(false)
                onError("फ़ोन में Text-to-Speech उपलब्ध नहीं है।")
                return@TextToSpeech
            }
            activeTts = engine
            val support = engine.setLanguage(locale)
            if (support == TextToSpeech.LANG_MISSING_DATA || support == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(java.util.Locale.getDefault())
            }
            engine.setSpeechRate(0.95f)
            val id = "utsav_live_${System.currentTimeMillis()}"
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    if (utteranceId == id) onStarted()
                }
                override fun onDone(utteranceId: String?) {
                    if (utteranceId == id) {
                        stop()
                        onFinished()
                    }
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    if (utteranceId == id) {
                        stop()
                        onError("लाइव आवाज़ नहीं चल सकी। फ़ोन TTS सेटिंग जांचें।")
                    }
                }
                override fun onError(utteranceId: String?, errorCode: Int) {
                    if (utteranceId == id) {
                        stop()
                        onError("लाइव आवाज़ त्रुटि ($errorCode)।")
                    }
                }
            })
            val res = engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, id)
            if (res != TextToSpeech.SUCCESS) {
                stop()
                onError("स्पीकर चालू नहीं हो सका।")
            }
        }
    }
}

object MicVoiceRecorder {
    private val recording = AtomicBoolean(false)
    private var recorderThread: Thread? = null
    private var currentFile: File? = null

    fun isRecording(): Boolean = recording.get()

    fun hasMicPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED

    fun startRecording(
        context: Context,
        onProgressSec: (Float) -> Unit,
        onFinished: (File?) -> Unit
    ): Boolean {
        if (!hasMicPermission(context) || !recording.compareAndSet(false, true)) {
            return false
        }
        val dir = File(context.cacheDir, "voiceovers").apply { mkdirs() }
        val targetFile = File(dir, "mic_voice_${System.currentTimeMillis()}.wav")
        currentFile = targetFile

        val minBuf = AudioRecord.getMinBufferSize(
            ReelAudioEngine.SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val audioRecord = runCatching {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                ReelAudioEngine.SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuf * 2
            )
        }.getOrNull()

        if (audioRecord == null || audioRecord.state != AudioRecord.STATE_INITIALIZED) {
            runCatching { audioRecord?.release() }
            recording.set(false)
            return false
        }

        recorderThread = Thread({
            val samplesList = ArrayList<Short>(ReelAudioEngine.REEL_TOTAL_SAMPLES)
            val buf = ShortArray(minBuf / 2)
            val maxSamples = (ReelAudioEngine.SAMPLE_RATE * 5.2).toInt()
            var savedFile: File? = null
            try {
                audioRecord.startRecording()
                while (recording.get() && samplesList.size < maxSamples) {
                    val read = audioRecord.read(buf, 0, buf.size)
                    if (read > 0) {
                        for (i in 0 until read) {
                            if (samplesList.size < maxSamples) samplesList.add(buf[i])
                        }
                        onProgressSec(samplesList.size.toFloat() / ReelAudioEngine.SAMPLE_RATE.toFloat())
                    }
                }
                if (samplesList.isNotEmpty()) {
                    ReelAudioEngine.writeWavFile(samplesList.toShortArray(), targetFile)
                    savedFile = targetFile
                }
            } catch (_: Throwable) {
                savedFile = null
            } finally {
                recording.set(false)
                runCatching {
                    audioRecord.stop()
                    audioRecord.release()
                }
                onFinished(savedFile)
            }
        }, "MicVoiceRecorderThread").apply { start() }
        return true
    }

    fun stopRecording() {
        recording.set(false)
    }
}

object ReelAudioPreviewPlayer {
    private val isPlaying = AtomicBoolean(false)
    @Volatile
    private var activeTrack: AudioTrack? = null

    fun isPreviewPlaying(): Boolean = isPlaying.get()

    fun stop() {
        isPlaying.set(false)
        runCatching {
            activeTrack?.stop()
            activeTrack?.release()
        }
        activeTrack = null
    }

    suspend fun playPreview(
        context: Context,
        draft: PosterDraft,
        language: StudioLanguage,
        voiceOnly: Boolean = false,
        onPrepared: (ReelAudioEngine.ResolvedReelAudio) -> Unit = {},
        onProgress: (elapsedSec: Float, totalSec: Float) -> Unit = { _, _ -> },
        onError: (String) -> Unit = {},
        onComplete: () -> Unit
    ) {
        stop()
        LiveVoiceSpeaker.stop()
        val resolved = ReelAudioEngine.resolveReelAudioDetailed(
            context = context,
            draft = draft,
            language = language,
            voiceOnly = voiceOnly
        )
        withContext(Dispatchers.Main) {
            onPrepared(resolved)
        }
        val mixedPcm = resolved.mixedPcm
        if (mixedPcm == null || mixedPcm.isEmpty()) {
            withContext(Dispatchers.Main) {
                resolved.voiceError?.let { onError(it) }
                onComplete()
            }
            return
        }
        playPcmBuffer(
            pcm = mixedPcm,
            onProgress = onProgress,
            onError = onError,
            onComplete = onComplete
        )
    }

    suspend fun playPcmBuffer(
        pcm: ShortArray,
        onProgress: (elapsedSec: Float, totalSec: Float) -> Unit = { _, _ -> },
        onError: (String) -> Unit = {},
        onComplete: () -> Unit
    ) {
        stop()
        LiveVoiceSpeaker.stop()
        if (pcm.isEmpty()) {
            withContext(Dispatchers.Main) { onComplete() }
            return
        }
        if (!isPlaying.compareAndSet(false, true)) return

        val totalSec = (pcm.size.toFloat() / ReelAudioEngine.SAMPLE_RATE.toFloat()).coerceAtLeast(0.5f)
        withContext(Dispatchers.IO) {
            var track: AudioTrack? = null
            var playbackError: String? = null
            try {
                val bufBytes = pcm.size * 2
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(ReelAudioEngine.SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                if (track.state == AudioTrack.STATE_INITIALIZED) {
                    activeTrack = track
                    track.write(pcm, 0, pcm.size)
                    track.play()
                    val stepMs = 80L
                    var waitedMs = 0L
                    val maxWaitMs = ((totalSec * 1000f).toLong()) + 200L
                    while (isPlaying.get() && waitedMs < maxWaitMs) {
                        val elapsed = (waitedMs / 1000f).coerceAtMost(totalSec)
                        withContext(Dispatchers.Main) {
                            onProgress(elapsed, totalSec)
                        }
                        Thread.sleep(stepMs)
                        waitedMs += stepMs
                    }
                    if (isPlaying.get()) {
                        withContext(Dispatchers.Main) {
                            onProgress(totalSec, totalSec)
                        }
                    }
                } else {
                    playbackError = "ऑडियो प्लेयर शुरू नहीं हो सका।"
                }
            } catch (t: Throwable) {
                playbackError = t.localizedMessage ?: "ऑडियो चलाने में समस्या आई।"
            } finally {
                isPlaying.set(false)
                runCatching {
                    track?.stop()
                    track?.release()
                }
                if (activeTrack === track) activeTrack = null
                withContext(Dispatchers.Main) {
                    if (playbackError != null) onError(playbackError)
                    onComplete()
                }
            }
        }
    }
}
