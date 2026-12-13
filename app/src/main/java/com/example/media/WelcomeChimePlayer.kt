package com.example.media

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Build
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Generates and plays a rich, enchanting polyphonic welcome symphony ("Swagat Harmony")
 * blending warm Indian Raag Yaman / Bhupali temple chimes with universal celestial harp notes.
 * Plays via [MediaPlayer] from a cached WAV file on [AudioAttributes.USAGE_MEDIA] for maximum
 * compatibility across Xiaomi/MIUI/Samsung/Pixel devices, with [AudioTrack] fallback.
 */
object WelcomeChimePlayer {
    private const val SAMPLE_RATE = 44100
    private const val WAV_CACHE_NAME = "swagat_harmony_v2.wav"
    private val playbackGeneration = AtomicLong(0L)

    @Volatile
    private var activeMediaPlayer: MediaPlayer? = null

    @Volatile
    private var activeTrack: AudioTrack? = null

    @Volatile
    private var activeFocusRequest: AudioFocusRequest? = null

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

    fun isMediaVolumeZero(context: Context): Boolean {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        val vol = runCatching { audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) }.getOrDefault(1)
        return vol <= 0
    }

    fun stopCurrent(context: Context? = null) {
        playbackGeneration.incrementAndGet()
        releaseActivePlayers(context)
    }

    private fun releaseActivePlayers(context: Context? = null) {
        runCatching {
            activeMediaPlayer?.let { mp ->
                if (runCatching { mp.isPlaying }.getOrDefault(false)) {
                    runCatching { mp.stop() }
                }
                runCatching { mp.reset() }
                runCatching { mp.release() }
            }
        }
        activeMediaPlayer = null

        runCatching {
            activeTrack?.pause()
            activeTrack?.flush()
            activeTrack?.stop()
            activeTrack?.release()
        }
        activeTrack = null

        if (context != null) {
            abandonAudioFocus(context)
        }
    }

    fun playFestiveWelcomeChime(context: Context, forcePlay: Boolean = false) {
        val appCtx = context.applicationContext ?: context
        if (!forcePlay && isMediaVolumeZero(appCtx)) {
            return
        }

        val myGen = playbackGeneration.incrementAndGet()
        releaseActivePlayers(appCtx)

        Thread({
            try {
                val pcm = buildSwagatHarmonyPcm()
                if (playbackGeneration.get() != myGen) return@Thread

                requestTransientAudioFocus(appCtx)

                val wavFile = ensureWavFile(appCtx, pcm)
                if (wavFile != null && playbackGeneration.get() == myGen) {
                    val playedViaMediaPlayer = playWithMediaPlayer(appCtx, wavFile, myGen)
                    if (playedViaMediaPlayer) return@Thread
                }

                if (playbackGeneration.get() == myGen) {
                    playWithAudioTrack(appCtx, pcm, myGen)
                }
            } catch (_: Throwable) {
                abandonAudioFocus(appCtx)
            }
        }, "WelcomeChimeThread").start()
    }

    private fun buildSwagatHarmonyPcm(): ShortArray {
        val totalSeconds = 4.25
        val totalSamples = (SAMPLE_RATE * totalSeconds).toInt()
        val mixBuffer = DoubleArray(totalSamples)

        // 1. Warm universal celestial pad / soft tanpura drone (C3 + C4 + E4 + G4)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val padAttack = (t / 0.30).coerceIn(0.0, 1.0)
            val padRelease = ((totalSeconds - t) / 0.85).coerceIn(0.0, 1.0)
            val padEnv = padAttack * padRelease
            val c3 = sin(2.0 * PI * 130.81 * t)
            val c4 = sin(2.0 * PI * 261.63 * t)
            val e4 = sin(2.0 * PI * 329.63 * t)
            val g4 = sin(2.0 * PI * 392.00 * t)
            mixBuffer[i] += padEnv * (0.28 * c3 + 0.32 * c4 + 0.22 * e4 + 0.26 * g4) * 0.26
        }

        // 2. Sparkling harp / santoor / bell chime notes with harmonic shimmer
        for (n in melodyHz.indices) {
            val startIdx = (noteStartSec[n] * SAMPLE_RATE).toInt()
            val lenSamples = (noteDurSec[n] * SAMPLE_RATE).toInt()
            val freq = melodyHz[n]
            val isAccent = (n == 0 || n == 6 || n == melodyHz.lastIndex)
            val noteGain = if (isAccent) 0.60 else 0.48

            for (i in 0 until lenSamples) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / SAMPLE_RATE
                val attack = (t / 0.010).coerceIn(0.0, 1.0)
                val decayRate = if (n >= melodyHz.size - 2) 2.0 else 3.1
                val envelope = attack * exp(-t * decayRate)
                val shimmerWave =
                    0.62 * sin(2.0 * PI * freq * t) +
                        0.14 * sin(2.0 * PI * (freq + 1.1) * t) +
                        0.18 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-t * 4.2) +
                        0.06 * sin(2.0 * PI * (freq * 3.0) * t) * exp(-t * 6.8)
                mixBuffer[idx] += shimmerWave * envelope * noteGain
            }
        }

        // 3. Soft ambient echo tail (145ms delay feedback)
        val echoDelaySamples = (0.145 * SAMPLE_RATE).toInt()
        for (i in echoDelaySamples until totalSamples) {
            mixBuffer[i] += mixBuffer[i - echoDelaySamples] * 0.28
        }

        // 4. Smooth saturation limiting for clear, rich speaker output
        val pcm = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val shaped = tanh(mixBuffer[i] * 1.25)
            val sample = (shaped * 26500.0).toInt()
            pcm[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return pcm
    }

    private fun ensureWavFile(context: Context, pcm: ShortArray): File? = runCatching {
        val file = File(context.cacheDir, WAV_CACHE_NAME)
        val expectedSize = 44L + pcm.size * 2L
        if (file.exists() && file.length() == expectedSize) {
            return@runCatching file
        }
        val dataBytes = pcm.size * 2
        val totalDataLen = dataBytes + 36
        val byteRate = SAMPLE_RATE * 2
        val header = ByteArray(44)
        // "RIFF"
        header[0] = 'R'.code.toByte(); header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte(); header[3] = 'F'.code.toByte()
        writeIntLE(header, 4, totalDataLen)
        // "WAVE"
        header[8] = 'W'.code.toByte(); header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte(); header[11] = 'E'.code.toByte()
        // "fmt "
        header[12] = 'f'.code.toByte(); header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte(); header[15] = ' '.code.toByte()
        writeIntLE(header, 16, 16) // PCM chunk size
        header[20] = 1; header[21] = 0 // PCM format = 1
        header[22] = 1; header[23] = 0 // Channels = 1 (mono)
        writeIntLE(header, 24, SAMPLE_RATE)
        writeIntLE(header, 28, byteRate)
        header[32] = 2; header[33] = 0 // Block align
        header[34] = 16; header[35] = 0 // Bits per sample = 16
        // "data"
        header[36] = 'd'.code.toByte(); header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte(); header[39] = 'a'.code.toByte()
        writeIntLE(header, 40, dataBytes)

        val pcmBytes = ByteArray(dataBytes)
        for (i in pcm.indices) {
            val v = pcm[i].toInt()
            pcmBytes[i * 2] = (v and 0xFF).toByte()
            pcmBytes[i * 2 + 1] = ((v ushr 8) and 0xFF).toByte()
        }

        FileOutputStream(file).use { out ->
            out.write(header)
            out.write(pcmBytes)
            out.flush()
        }
        file
    }.getOrNull()

    private fun writeIntLE(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value ushr 8) and 0xFF).toByte()
        buf[offset + 2] = ((value ushr 16) and 0xFF).toByte()
        buf[offset + 3] = ((value ushr 24) and 0xFF).toByte()
    }

    private fun playWithMediaPlayer(context: Context, wavFile: File, myGen: Long): Boolean {
        var mp: MediaPlayer? = null
        return try {
            mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(wavFile.absolutePath)
                setVolume(1.0f, 1.0f)
                prepare()
            }
            if (playbackGeneration.get() != myGen) {
                runCatching { mp.release() }
                return true
            }
            activeMediaPlayer = mp
            mp.setOnCompletionListener {
                runCatching { it.release() }
                if (activeMediaPlayer === it) {
                    activeMediaPlayer = null
                }
                abandonAudioFocus(context)
            }
            mp.setOnErrorListener { player, _, _ ->
                runCatching { player.release() }
                if (activeMediaPlayer === player) {
                    activeMediaPlayer = null
                }
                abandonAudioFocus(context)
                true
            }
            mp.start()
            true
        } catch (_: Throwable) {
            runCatching { mp?.release() }
            if (activeMediaPlayer === mp) {
                activeMediaPlayer = null
            }
            false
        }
    }

    private fun playWithAudioTrack(context: Context, pcm: ShortArray, myGen: Long) {
        var track: AudioTrack? = null
        try {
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

                var drainElapsed = 0L
                while (drainElapsed < 280L && playbackGeneration.get() == myGen) {
                    Thread.sleep(40L)
                    drainElapsed += 40L
                }
            }
        } catch (_: Throwable) {
            // Ignore in headless environments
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
            abandonAudioFocus(context)
        }
    }

    @Suppress("DEPRECATION")
    private fun requestTransientAudioFocus(context: Context) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAcceptsDelayedFocusGain(false)
                    .build()
                activeFocusRequest = req
                audioManager.requestAudioFocus(req)
            } else {
                audioManager.requestAudioFocus(
                    null,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun abandonAudioFocus(context: Context) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                activeFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
                activeFocusRequest = null
            } else {
                audioManager.abandonAudioFocus(null)
            }
        }
    }
}
