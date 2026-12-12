package com.example.media

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Generates and plays a rich, enchanting polyphonic welcome symphony ("Swagat Harmony")
 * blending warm Indian Raag Yaman / Bhupali temple chimes with universal celestial harp notes,
 * routed over [AudioAttributes.USAGE_MEDIA] so it is clearly audible across all devices.
 */
object WelcomeChimePlayer {
    private const val SAMPLE_RATE = 44100
    private val playbackGeneration = AtomicLong(0L)

    @Volatile
    private var activeTrack: AudioTrack? = null

    // Melodic Raag Yaman / Pentatonic welcome motif (C5, D5, E5, G5, A5, B5, C6)
    private val melodyHz = doubleArrayOf(
        523.25, // C5 (Sa)
        587.33, // D5 (Re)
        659.25, // E5 (Ga)
        783.99, // G5 (Pa)
        880.00, // A5 (Dha)
        987.77, // B5 (Ni)
        1046.50, // C6 (Sa')
        880.00, // A5 (Dha)
        783.99, // G5 (Pa)
        659.25, // E5 (Ga)
        587.33, // D5 (Re)
        523.25, // C5 (Sa)
        783.99, // G5 (Pa)
        1046.50 // C6 (Sa' grand resolve)
    )
    private val noteStartSec = doubleArrayOf(
        0.04, 0.22, 0.40, 0.58, 0.78, 0.98, 1.18,
        1.52, 1.72, 1.92, 2.12, 2.34, 2.60, 2.86
    )
    private val noteDurSec = doubleArrayOf(
        0.55, 0.55, 0.58, 0.62, 0.62, 0.68, 0.85,
        0.52, 0.55, 0.58, 0.58, 0.75, 0.85, 1.35
    )

    fun stopCurrent() {
        playbackGeneration.incrementAndGet()
        runCatching {
            activeTrack?.pause()
            activeTrack?.flush()
            activeTrack?.stop()
            activeTrack?.release()
        }
        activeTrack = null
    }

    fun playFestiveWelcomeChime(context: Context, forcePlay: Boolean = false) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        if (!forcePlay && audioManager != null) {
            if (audioManager.ringerMode == AudioManager.RINGER_MODE_SILENT) {
                return
            }
            val mediaVol = runCatching { audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) }.getOrDefault(1)
            if (mediaVol <= 0) {
                return
            }
        }

        val myGen = playbackGeneration.incrementAndGet()
        runCatching {
            activeTrack?.pause()
            activeTrack?.flush()
            activeTrack?.stop()
            activeTrack?.release()
        }
        activeTrack = null

        Thread({
            var track: AudioTrack? = null
            try {
                val totalSeconds = 4.25
                val totalSamples = (SAMPLE_RATE * totalSeconds).toInt()
                val mixBuffer = DoubleArray(totalSamples)

                // 1. Warm universal celestial pad / soft tanpura drone (C4 + G4 + E4)
                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val padAttack = (t / 0.35).coerceIn(0.0, 1.0)
                    val padRelease = ((totalSeconds - t) / 0.85).coerceIn(0.0, 1.0)
                    val padEnv = padAttack * padRelease
                    val c4 = sin(2.0 * PI * 261.63 * t)
                    val e4 = sin(2.0 * PI * 329.63 * t)
                    val g4 = sin(2.0 * PI * 392.00 * t)
                    val c3 = sin(2.0 * PI * 130.81 * t)
                    mixBuffer[i] += padEnv * (0.28 * c3 + 0.32 * c4 + 0.20 * e4 + 0.25 * g4) * 0.24
                }

                // 2. Sparkling harp / santoor / bell chime notes with subtle shimmer chorus
                for (n in melodyHz.indices) {
                    val startIdx = (noteStartSec[n] * SAMPLE_RATE).toInt()
                    val lenSamples = (noteDurSec[n] * SAMPLE_RATE).toInt()
                    val freq = melodyHz[n]
                    val isAccent = (n == 0 || n == 6 || n == melodyHz.lastIndex)
                    val noteGain = if (isAccent) 0.56 else 0.44

                    for (i in 0 until lenSamples) {
                        val idx = startIdx + i
                        if (idx >= totalSamples) break
                        val t = i.toDouble() / SAMPLE_RATE
                        val attack = (t / 0.012).coerceIn(0.0, 1.0)
                        val decayRate = if (n >= melodyHz.size - 2) 2.1 else 3.2
                        val envelope = attack * exp(-t * decayRate)
                        val shimmerWave =
                            0.62 * sin(2.0 * PI * freq * t) +
                                0.14 * sin(2.0 * PI * (freq + 1.1) * t) +
                                0.18 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-t * 4.5) +
                                0.06 * sin(2.0 * PI * (freq * 3.0) * t) * exp(-t * 7.0)
                        mixBuffer[idx] += shimmerWave * envelope * noteGain
                    }
                }

                // 3. Soft stereo-like ambient echo tail (145ms delay feedback)
                val echoDelaySamples = (0.145 * SAMPLE_RATE).toInt()
                for (i in echoDelaySamples until totalSamples) {
                    mixBuffer[i] += mixBuffer[i - echoDelaySamples] * 0.28
                }

                // 4. Normalize smoothly with soft saturation for loud, distortion-free phone speaker output
                val pcm = ShortArray(totalSamples)
                for (i in 0 until totalSamples) {
                    val shaped = tanh(mixBuffer[i] * 1.15)
                    val sample = (shaped * 24500.0).toInt()
                    pcm[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }

                if (playbackGeneration.get() != myGen) return@Thread

                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(8192)
                val streamBufferBytes = maxOf(minBuf * 2, 16384)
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
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(streamBufferBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                if (track.state == AudioTrack.STATE_INITIALIZED && playbackGeneration.get() == myGen) {
                    activeTrack = track
                    track.setVolume(1.0f)
                    track.play()

                    val chunkShorts = 2048
                    var offset = 0
                    while (offset < pcm.size && playbackGeneration.get() == myGen) {
                        val toWrite = minOf(chunkShorts, pcm.size - offset)
                        val written = track.write(pcm, offset, toWrite)
                        if (written <= 0) break
                        offset += written
                    }

                    // Allow final audio frames in stream buffer to drain cleanly
                    var drainElapsed = 0L
                    while (drainElapsed < 280L && playbackGeneration.get() == myGen) {
                        Thread.sleep(40L)
                        drainElapsed += 40L
                    }
                }
            } catch (_: Throwable) {
                // Gracefully ignore audio errors on headless/restricted environments
            } finally {
                runCatching {
                    track?.pause()
                    track?.flush()
                    track?.stop()
                    track?.release()
                }
                if (activeTrack === track) {
                    activeTrack = null
                }
            }
        }, "WelcomeChimeThread").start()
    }
}
