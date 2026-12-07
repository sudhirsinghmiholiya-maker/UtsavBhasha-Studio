package com.example.media

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates and plays a gentle, melodic festive pentatonic welcome chime using built-in
 * Android [AudioTrack] PCM synthesis (zero external audio asset bloat, safe under silent/vibrate modes).
 */
object WelcomeChimePlayer {
    private const val SAMPLE_RATE = 22050
    private val isPlaying = AtomicBoolean(false)

    // Warm celebratory C-major / Bhupali-inspired arpeggio frequencies (Sa, Ga, Pa, Dha, Sa')
    private val notesHz = doubleArrayOf(523.25, 659.25, 783.99, 880.00, 1046.50)
    private val noteStartSec = doubleArrayOf(0.0, 0.16, 0.32, 0.48, 0.66)
    private val noteDurSec = doubleArrayOf(0.45, 0.45, 0.45, 0.45, 0.72)

    fun playFestiveWelcomeChime(context: Context) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        if (audioManager != null && audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
            return
        }
        if (!isPlaying.compareAndSet(false, true)) return

        Thread({
            var track: AudioTrack? = null
            try {
                val totalSeconds = 1.45
                val totalSamples = (SAMPLE_RATE * totalSeconds).toInt()
                val pcm = ShortArray(totalSamples)

                for (n in notesHz.indices) {
                    val startIdx = (noteStartSec[n] * SAMPLE_RATE).toInt()
                    val lenSamples = (noteDurSec[n] * SAMPLE_RATE).toInt()
                    val freq = notesHz[n]

                    for (i in 0 until lenSamples) {
                        val idx = startIdx + i
                        if (idx >= totalSamples) break
                        val t = i.toDouble() / SAMPLE_RATE
                        val attack = (t / 0.025).coerceIn(0.0, 1.0)
                        val decay = exp(-t * 4.2)
                        val envelope = attack * decay
                        // Fundamental + gentle soft octave overtone for temple-bell warmth
                        val wave = 0.78 * sin(2.0 * PI * freq * t) +
                            0.22 * sin(2.0 * PI * (freq * 2.0) * t)
                        val mixed = pcm[idx] + (wave * envelope * 6500.0).toInt()
                        pcm[idx] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                }

                val bufferBytes = pcm.size * 2
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                if (track.state == AudioTrack.STATE_INITIALIZED) {
                    track.write(pcm, 0, pcm.size)
                    track.play()
                    Thread.sleep((totalSeconds * 1000).toLong() + 80L)
                }
            } catch (_: Throwable) {
                // Gracefully ignore audio errors on headless/restricted environments
            } finally {
                runCatching {
                    track?.stop()
                    track?.release()
                }
                isPlaying.set(false)
            }
        }, "WelcomeChimeThread").start()
    }
}
