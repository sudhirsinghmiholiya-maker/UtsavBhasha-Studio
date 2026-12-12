package com.example.export

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import com.example.media.ReelAudioEngine
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Encodes mixed mono 44.1kHz PCM audio to AAC and remuxes it cleanly alongside
 * an encoded H.264 video MP4 into a single synchronized MP4 Reel file.
 */
object ReelAudioMuxer {

    private const val AUDIO_MIME = MediaFormat.MIMETYPE_AUDIO_AAC
    private const val AUDIO_BIT_RATE = 96_000

    fun muxAudioIntoVideo(
        videoOnlyMp4: File,
        mixedPcm: ShortArray,
        finalOutMp4: File
    ): Boolean {
        val tempAacMp4 = File(finalOutMp4.parentFile, "tmp_audio_${System.currentTimeMillis()}.mp4")
        return try {
            val encodedAudio = encodePcmToAacMp4(
                pcm = mixedPcm,
                sampleRate = ReelAudioEngine.SAMPLE_RATE,
                outFile = tempAacMp4
            )
            if (!encodedAudio || !tempAacMp4.exists() || tempAacMp4.length() <= 0L) {
                return false
            }
            combineVideoAndAudioMp4(videoOnlyMp4, tempAacMp4, finalOutMp4)
        } catch (_: Throwable) {
            false
        } finally {
            runCatching { tempAacMp4.delete() }
        }
    }

    private fun encodePcmToAacMp4(
        pcm: ShortArray,
        sampleRate: Int,
        outFile: File
    ): Boolean {
        val format = MediaFormat.createAudioFormat(AUDIO_MIME, sampleRate, 1).apply {
            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            setInteger(MediaFormat.KEY_BIT_RATE, AUDIO_BIT_RATE)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16_384)
        }

        val encoder = MediaCodec.createEncoderByType(AUDIO_MIME)
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        var trackIndex = -1

        return try {
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            encoder.start()
            muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            val bufferInfo = MediaCodec.BufferInfo()
            var sampleOffset = 0
            var inputDone = false
            var outputDone = false
            val maxSamplesPerChunk = 1024

            while (!outputDone) {
                if (!inputDone) {
                    val inIdx = encoder.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val inBuf = encoder.getInputBuffer(inIdx)!!
                        inBuf.clear()
                        if (sampleOffset >= pcm.size) {
                            val eosPts = (sampleOffset.toLong() * 1_000_000L) / sampleRate
                            encoder.queueInputBuffer(
                                inIdx,
                                0,
                                0,
                                eosPts,
                                MediaCodec.BUFFER_FLAG_END_OF_STREAM
                            )
                            inputDone = true
                        } else {
                            val maxShortsByCap = inBuf.remaining() / 2
                            val count = minOf(maxSamplesPerChunk, pcm.size - sampleOffset, maxShortsByCap)
                            val chunkBytes = ByteBuffer.allocate(count * 2).order(ByteOrder.LITTLE_ENDIAN)
                            for (i in 0 until count) {
                                chunkBytes.putShort(pcm[sampleOffset + i])
                            }
                            inBuf.put(chunkBytes.array())
                            val ptsUs = (sampleOffset.toLong() * 1_000_000L) / sampleRate
                            encoder.queueInputBuffer(inIdx, 0, count * 2, ptsUs, 0)
                            sampleOffset += count
                        }
                    }
                }

                val outIdx = encoder.dequeueOutputBuffer(bufferInfo, 10_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        if (!muxerStarted) {
                            trackIndex = muxer.addTrack(encoder.outputFormat)
                            muxer.start()
                            muxerStarted = true
                        }
                    }
                    outIdx >= 0 -> {
                        val encoded = encoder.getOutputBuffer(outIdx)
                        if (encoded != null) {
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                                bufferInfo.size = 0
                            }
                            if (bufferInfo.size > 0 && muxerStarted) {
                                encoded.position(bufferInfo.offset)
                                encoded.limit(bufferInfo.offset + bufferInfo.size)
                                muxer.writeSampleData(trackIndex, encoded, bufferInfo)
                            }
                        }
                        encoder.releaseOutputBuffer(outIdx, false)
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            outputDone = true
                        }
                    }
                }
            }
            muxerStarted
        } finally {
            runCatching { encoder.stop() }
            runCatching { encoder.release() }
            if (muxerStarted) {
                runCatching { muxer?.stop() }
            }
            runCatching { muxer?.release() }
        }
    }

    private fun combineVideoAndAudioMp4(
        videoMp4: File,
        audioMp4: File,
        finalOutMp4: File
    ): Boolean {
        val videoExtractor = MediaExtractor()
        val audioExtractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        return try {
            videoExtractor.setDataSource(videoMp4.absolutePath)
            audioExtractor.setDataSource(audioMp4.absolutePath)

            val srcVideoTrack = findTrackIndex(videoExtractor, "video/")
            val srcAudioTrack = findTrackIndex(audioExtractor, "audio/")
            if (srcVideoTrack < 0 || srcAudioTrack < 0) return false

            videoExtractor.selectTrack(srcVideoTrack)
            audioExtractor.selectTrack(srcAudioTrack)

            muxer = MediaMuxer(finalOutMp4.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val dstVideoTrack = muxer.addTrack(videoExtractor.getTrackFormat(srcVideoTrack))
            val dstAudioTrack = muxer.addTrack(audioExtractor.getTrackFormat(srcAudioTrack))
            muxer.start()
            muxerStarted = true

            val buffer = ByteBuffer.allocate(256 * 1024)
            val info = MediaCodec.BufferInfo()

            copySamples(videoExtractor, muxer, dstVideoTrack, buffer, info)
            copySamples(audioExtractor, muxer, dstAudioTrack, buffer, info)
            true
        } finally {
            runCatching { videoExtractor.release() }
            runCatching { audioExtractor.release() }
            if (muxerStarted) {
                runCatching { muxer?.stop() }
            }
            runCatching { muxer?.release() }
        }
    }

    private fun findTrackIndex(extractor: MediaExtractor, prefix: String): Int {
        for (i in 0 until extractor.trackCount) {
            val mime = extractor.getTrackFormat(i).getString(MediaFormat.KEY_MIME).orEmpty()
            if (mime.startsWith(prefix)) return i
        }
        return -1
    }

    private fun copySamples(
        extractor: MediaExtractor,
        muxer: MediaMuxer,
        dstTrack: Int,
        buffer: ByteBuffer,
        info: MediaCodec.BufferInfo
    ) {
        while (true) {
            buffer.clear()
            val sampleSize = extractor.readSampleData(buffer, 0)
            if (sampleSize < 0) break
            info.offset = 0
            info.size = sampleSize
            info.presentationTimeUs = extractor.sampleTime.coerceAtLeast(0L)
            @Suppress("DEPRECATION")
            info.flags = extractor.sampleFlags
            muxer.writeSampleData(dstTrack, buffer, info)
            extractor.advance()
        }
    }
}
