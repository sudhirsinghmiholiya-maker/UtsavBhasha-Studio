package com.example.export

import android.app.Activity
import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.media.ReelAudioEngine
import com.example.model.ParticleDensity
import com.example.model.PosterAnimationStyle
import com.example.model.PosterDraft
import com.example.model.ReelMusicTrack
import com.example.model.StudioLanguage
import com.example.model.VoiceOverMode
import java.io.File
import java.io.FileInputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

enum class ReelExportDestination(
    val id: String,
    val title: String,
    val subtitle: String
) {
    GALLERY(
        id = "gallery",
        title = "फ़ोन गैलरी (Movies)",
        subtitle = "Movies/UtsavBhasha Studio में सेव करें"
    ),
    CUSTOM_FOLDER(
        id = "custom_folder",
        title = "फ़ोल्डर खुद चुनें (Save As)",
        subtitle = "अपनी पसंद के फ़ोल्डर, SD कार्ड या नाम से सेव करें"
    ),
    DIRECT_SHARE_ONLY(
        id = "direct_share",
        title = "सीधे शेयर करें (WhatsApp / अन्य)",
        subtitle = "गैलरी में कॉपी बनाए बिना सीधे शेयर शीट खोलें"
    )
}

data class VideoExportOutcome(
    val galleryPath: String,
    val shareCacheFile: File,
    val widthPx: Int,
    val heightPx: Int,
    val hasAudio: Boolean = false,
    val hasVoice: Boolean = false,
    val durationSeconds: Int = 5,
    val fileSizeBytes: Long = shareCacheFile.length(),
    val savedToGallery: Boolean = true
)

/**
 * Hardware-accelerated on-device Animated Reels / Status MP4 exporter.
 * Zero server cost, zero native binary bloat: uses Android MediaCodec (H.264) + MediaMuxer.
 */
object PosterVideoExporter {

    private const val MIME_TYPE = MediaFormat.MIMETYPE_VIDEO_AVC
    private const val FPS = 30
    private const val DURATION_SECONDS = 5
    private const val TOTAL_FRAMES = FPS * DURATION_SECONDS
    private const val BIT_RATE = 5_500_000

    suspend fun exportAnimatedReel(
        context: Context,
        draft: PosterDraft,
        language: StudioLanguage,
        saveToGallery: Boolean = true
    ): Result<VideoExportOutcome> = runCatching {
        val (videoW, videoH) = resolveEvenVideoDimensions(
            draft.resolvedWidthPx(),
            draft.resolvedHeightPx()
        )
        val effectiveStyle = if (draft.animationStyle == PosterAnimationStyle.NONE) {
            PosterAnimationStyle.FESTIVE_PARTICLES_SPARKLE
        } else {
            draft.animationStyle
        }

        // Render base poster frame once at target video resolution
        val baseDraft = draft.copy(
            customWidthPx = videoW,
            customHeightPx = videoH
        )
        val baseBitmap = PosterBitmapRenderer.renderHighResBitmapForSize(
            context = context,
            draft = baseDraft,
            language = language,
            targetWidth = videoW,
            targetHeight = videoH
        )

        val wantsAudio = draft.reelMusicTrack != ReelMusicTrack.NONE ||
            draft.voiceOverMode != VoiceOverMode.NONE
        val resolvedAudio = if (wantsAudio) {
            ReelAudioEngine.resolveReelAudioDetailed(context, draft, language)
        } else {
            null
        }
        val mixedAudioPcm = resolvedAudio?.mixedPcm
        val targetDurationSec = (resolvedAudio?.videoDurationSeconds ?: DURATION_SECONDS)
            .coerceIn(DURATION_SECONDS, ReelAudioEngine.MAX_REEL_DURATION_SECONDS)

        val shareDir = File(context.cacheDir, "shared_posters").apply { mkdirs() }
        pruneOldVideos(shareDir, keepLatest = 3)
        val ts = System.currentTimeMillis()
        val outFile = File(shareDir, "utsav_reel_${ts}.mp4")
        val videoEncodeFile = if (mixedAudioPcm != null) {
            File(shareDir, "tmp_video_${ts}.mp4")
        } else {
            outFile
        }

        var hasAudioTrack = false
        try {
            encodeBitmapSequenceToMp4(
                baseBitmap = baseBitmap,
                style = effectiveStyle,
                particleDensity = draft.particleDensity,
                accentColorArgb = draft.effectiveTheme().accentColor.value.toInt(),
                bgColorArgb = draft.effectiveTheme().gradientStart.value.toInt(),
                width = videoW,
                height = videoH,
                durationSeconds = targetDurationSec,
                outFile = videoEncodeFile
            )
            if (mixedAudioPcm != null) {
                hasAudioTrack = ReelAudioMuxer.muxAudioIntoVideo(
                    videoOnlyMp4 = videoEncodeFile,
                    mixedPcm = mixedAudioPcm,
                    finalOutMp4 = outFile
                )
                if (!hasAudioTrack || !outFile.exists() || outFile.length() <= 0L) {
                    videoEncodeFile.copyTo(outFile, overwrite = true)
                    hasAudioTrack = false
                }
                runCatching { videoEncodeFile.delete() }
            }
        } finally {
            if (!baseBitmap.isRecycled) {
                baseBitmap.recycle()
            }
            if (videoEncodeFile != outFile) {
                runCatching { videoEncodeFile.delete() }
            }
        }

        val galleryPath = if (saveToGallery) {
            saveMp4FileToGallery(
                context = context,
                mp4File = outFile,
                filenamePrefix = "UtsavBhasha_Reel_${draft.templateId}"
            )
        } else {
            "Cache (Direct Share Only)"
        }

        VideoExportOutcome(
            galleryPath = galleryPath,
            shareCacheFile = outFile,
            widthPx = videoW,
            heightPx = videoH,
            hasAudio = hasAudioTrack,
            hasVoice = hasAudioTrack && (resolvedAudio?.hasVoice == true),
            durationSeconds = targetDurationSec,
            fileSizeBytes = outFile.length(),
            savedToGallery = saveToGallery
        )
    }

    internal fun resolveEvenVideoDimensions(rawW: Int, rawH: Int): Pair<Int, Int> {
        val aspect = rawW.toFloat() / rawH.toFloat().coerceAtLeast(1f)
        val targetShortEdge = 720f
        val (scaledW, scaledH) = if (rawW <= rawH) {
            targetShortEdge to (targetShortEdge / aspect)
        } else {
            (targetShortEdge * aspect) to targetShortEdge
        }
        val w = ((scaledW / 16f).roundToInt() * 16).coerceIn(512, 1280)
        val h = ((scaledH / 16f).roundToInt() * 16).coerceIn(512, 1280)
        return w to h
    }

    private fun encodeBitmapSequenceToMp4(
        baseBitmap: Bitmap,
        style: PosterAnimationStyle,
        particleDensity: ParticleDensity,
        accentColorArgb: Int,
        bgColorArgb: Int,
        width: Int,
        height: Int,
        durationSeconds: Int = DURATION_SECONDS,
        outFile: File
    ) {
        val format = MediaFormat.createVideoFormat(MIME_TYPE, width, height).apply {
            setInteger(
                MediaFormat.KEY_COLOR_FORMAT,
                MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface
            )
            setInteger(MediaFormat.KEY_BIT_RATE, BIT_RATE)
            setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val encoder = MediaCodec.createEncoderByType(MIME_TYPE)
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        var trackIndex = -1
        var inputSurface: android.view.Surface? = null

        try {
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            inputSurface = encoder.createInputSurface()
            encoder.start()

            muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val bufferInfo = MediaCodec.BufferInfo()

            val totalFrames = (FPS * durationSeconds).coerceAtLeast(TOTAL_FRAMES)
            for (frameIndex in 0 until totalFrames) {
                val progress = frameIndex.toFloat() / totalFrames.toFloat()
                val canvas = inputSurface.lockCanvas(null)
                try {
                    drawAnimatedFrame(
                        canvas = canvas,
                        baseBitmap = baseBitmap,
                        style = style,
                        particleDensity = particleDensity,
                        progress = progress,
                        width = width.toFloat(),
                        height = height.toFloat(),
                        accentColorArgb = accentColorArgb,
                        bgColorArgb = bgColorArgb
                    )
                } finally {
                    inputSurface.unlockCanvasAndPost(canvas)
                }

                drainEncoder(
                    encoder = encoder,
                    muxer = muxer,
                    bufferInfo = bufferInfo,
                    endOfStream = false,
                    onTrackAdded = { newTrack ->
                        trackIndex = newTrack
                        muxerStarted = true
                    },
                    isMuxerStarted = { muxerStarted },
                    trackIndexProvider = { trackIndex }
                )
            }

            encoder.signalEndOfInputStream()
            drainEncoder(
                encoder = encoder,
                muxer = muxer,
                bufferInfo = bufferInfo,
                endOfStream = true,
                onTrackAdded = { newTrack ->
                    trackIndex = newTrack
                    muxerStarted = true
                },
                isMuxerStarted = { muxerStarted },
                trackIndexProvider = { trackIndex }
            )
        } finally {
            runCatching { inputSurface?.release() }
            runCatching { encoder.stop() }
            runCatching { encoder.release() }
            if (muxerStarted) {
                runCatching { muxer?.stop() }
            }
            runCatching { muxer?.release() }
        }
    }

    private fun drainEncoder(
        encoder: MediaCodec,
        muxer: MediaMuxer,
        bufferInfo: MediaCodec.BufferInfo,
        endOfStream: Boolean,
        onTrackAdded: (Int) -> Unit,
        isMuxerStarted: () -> Boolean,
        trackIndexProvider: () -> Int
    ) {
        val timeoutUs = 10_000L
        while (true) {
            val outputIndex = encoder.dequeueOutputBuffer(bufferInfo, timeoutUs)
            when {
                outputIndex == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!endOfStream) break
                }

                outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    if (!isMuxerStarted()) {
                        val newTrack = muxer.addTrack(encoder.outputFormat)
                        muxer.start()
                        onTrackAdded(newTrack)
                    }
                }

                outputIndex >= 0 -> {
                    val encodedData = encoder.getOutputBuffer(outputIndex)
                        ?: error("Encoder outputBuffer $outputIndex was null")

                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                        bufferInfo.size = 0
                    }

                    if (bufferInfo.size > 0 && isMuxerStarted()) {
                        encodedData.position(bufferInfo.offset)
                        encodedData.limit(bufferInfo.offset + bufferInfo.size)
                        muxer.writeSampleData(trackIndexProvider(), encodedData, bufferInfo)
                    }

                    encoder.releaseOutputBuffer(outputIndex, false)
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        break
                    }
                }
            }
        }
    }

    internal fun drawAnimatedFrame(
        canvas: Canvas,
        baseBitmap: Bitmap,
        style: PosterAnimationStyle,
        progress: Float,
        width: Float,
        height: Float,
        accentColorArgb: Int,
        bgColorArgb: Int,
        particleDensity: ParticleDensity = ParticleDensity.FESTIVE
    ) {
        canvas.drawColor(bgColorArgb)
        val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        when (style) {
            PosterAnimationStyle.FESTIVE_PARTICLES_SPARKLE -> {
                canvas.drawBitmap(
                    baseBitmap,
                    Rect(0, 0, baseBitmap.width, baseBitmap.height),
                    RectF(0f, 0f, width, height),
                    bmpPaint
                )
                drawParticlesAndSparkles(
                    canvas = canvas,
                    progress = progress,
                    width = width,
                    height = height,
                    accentColorArgb = accentColorArgb,
                    densityMultiplier = particleDensity.multiplier
                )
            }

            PosterAnimationStyle.SLIDE_REVEAL -> {
                val intro = (progress / 0.25f).coerceIn(0f, 1f)
                val eased = 1f - (1f - intro) * (1f - intro)
                val offsetY = (1f - eased) * height * 0.08f
                val alpha = (90 + (165 * eased)).toInt().coerceIn(0, 255)
                val subtleScale = 0.96f + 0.04f * eased
                bmpPaint.alpha = alpha
                val matrix = Matrix().apply {
                    setScale(subtleScale, subtleScale, width / 2f, height / 2f)
                    postTranslate(0f, offsetY)
                }
                canvas.drawBitmap(baseBitmap, matrix, bmpPaint)
                drawSparkles(
                    canvas,
                    progress,
                    width,
                    height,
                    accentColorArgb,
                    count = (16 * particleDensity.multiplier).roundToInt().coerceIn(10, 32)
                )
            }

            PosterAnimationStyle.ZOOM_GLOW -> {
                val pulse = 1f + 0.055f * (0.5f - 0.5f * cos(progress * 2f * PI.toFloat()))
                val matrix = Matrix().apply {
                    setScale(pulse, pulse, width / 2f, height / 2f)
                }
                canvas.drawBitmap(baseBitmap, matrix, bmpPaint)
                // Soft sweeping diagonal highlight sheen
                val sweepX = -width * 0.3f + (width * 1.6f) * progress
                val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColorArgb
                    alpha = 26
                }
                canvas.save()
                canvas.rotate(22f, width / 2f, height / 2f)
                canvas.drawRect(sweepX, -height, sweepX + width * 0.14f, height * 2f, sheenPaint)
                canvas.restore()
            }

            PosterAnimationStyle.CONFETTI_CELEBRATION -> {
                canvas.drawBitmap(
                    baseBitmap,
                    Rect(0, 0, baseBitmap.width, baseBitmap.height),
                    RectF(0f, 0f, width, height),
                    bmpPaint
                )
                drawConfetti(canvas, progress, width, height, accentColorArgb)
            }

            PosterAnimationStyle.FESTIVE_SPARKLE,
            PosterAnimationStyle.NONE -> {
                canvas.drawBitmap(
                    baseBitmap,
                    Rect(0, 0, baseBitmap.width, baseBitmap.height),
                    RectF(0f, 0f, width, height),
                    bmpPaint
                )
                drawSparkles(
                    canvas,
                    progress,
                    width,
                    height,
                    accentColorArgb,
                    count = (24 * particleDensity.multiplier).roundToInt().coerceIn(14, 42)
                )
            }
        }
    }

    private fun drawParticlesAndSparkles(
        canvas: Canvas,
        progress: Float,
        width: Float,
        height: Float,
        accentColorArgb: Int,
        densityMultiplier: Float
    ) {
        val minDim = min(width, height)
        val palette = intArrayOf(
            accentColorArgb,
            0xFFFDE047.toInt(),
            0xFFFFEDD5.toInt(),
            0xFFFB923C.toInt()
        )
        val emberCount = (28 * densityMultiplier).roundToInt().coerceIn(16, 48)
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val corePaint = Paint(Paint.ANTI_ALIAS_FLAG)

        // 1. Floating golden/diya ember particles with soft halo
        for (i in 0 until emberCount) {
            val seedX = ((i * 59 + 17) % 94 + 3) / 100f
            val baseY = ((i * 37 + 13) % 96 + 2) / 100f
            val speed = 0.28f + (i % 4) * 0.08f
            val y = ((baseY - progress * speed + 1f) % 1f) * height
            val drift = sin((progress * 2f * PI + i * 0.8f).toFloat()) * minDim * 0.028f
            val x = seedX * width + drift
            val pulse = 0.45f + 0.55f * sin((progress * 4f * PI + i).toFloat()).coerceIn(0f, 1f)
            val coreR = minDim * (0.0045f + (i % 3) * 0.0022f)
            val color = palette[i % palette.size]

            glowPaint.color = color
            glowPaint.alpha = (55 * pulse).toInt().coerceIn(18, 95)
            canvas.drawCircle(x, y, coreR * 2.8f, glowPaint)

            corePaint.color = color
            corePaint.alpha = (160 + 90 * pulse).toInt().coerceIn(120, 255)
            canvas.drawCircle(x, y, coreR, corePaint)
        }

        // 2. Twinkling 8-point & 4-point star sparkles
        val starCount = (18 * densityMultiplier).roundToInt().coerceIn(10, 30)
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until starCount) {
            val x = ((i * 83 + 29) % 90 + 5) / 100f * width
            val y = ((i * 47 + 19) % 88 + 6) / 100f * height
            val phase = (progress * 2.5f + i * 0.19f) % 1f
            val twinkle = sin(phase * PI).toFloat().coerceIn(0f, 1f)
            if (twinkle > 0.15f) {
                val radius = minDim * (0.010f + 0.014f * twinkle)
                starPaint.color = if (i % 3 == 0) 0xFFFFFFFF.toInt() else accentColorArgb
                starPaint.alpha = (80 + 175 * twinkle).toInt().coerceIn(0, 255)
                starPaint.strokeWidth = max(1.6f, radius * 0.16f)
                canvas.drawLine(x - radius, y, x + radius, y, starPaint)
                canvas.drawLine(x, y - radius, x, y + radius, starPaint)
                val diag = radius * 0.58f
                canvas.drawLine(x - diag, y - diag, x + diag, y + diag, starPaint)
                canvas.drawLine(x - diag, y + diag, x + diag, y - diag, starPaint)
                canvas.drawCircle(x, y, radius * 0.24f, starPaint)
            }
        }
    }

    private fun drawSparkles(
        canvas: Canvas,
        progress: Float,
        width: Float,
        height: Float,
        accentColorArgb: Int,
        count: Int
    ) {
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColorArgb
        }
        val minDim = min(width, height)
        for (i in 0 until count) {
            val seedX = ((i * 73 + 19) % 94 + 3) / 100f
            val baseSeedY = ((i * 41 + 11) % 92 + 4) / 100f
            val y = ((baseSeedY - progress * (0.18f + (i % 3) * 0.06f) + 1f) % 1f) * height
            val x = seedX * width + sin((progress * 2f * PI + i).toFloat()) * minDim * 0.015f
            val phase = (progress * 2f + i * 0.23f) % 1f
            val twinkle = sin(phase * PI).toFloat().coerceIn(0f, 1f)
            val radius = minDim * (0.006f + 0.010f * twinkle)
            starPaint.alpha = (45 + 195 * twinkle).toInt().coerceIn(0, 255)
            canvas.drawCircle(x, y, radius, starPaint)
            if (twinkle > 0.55f) {
                starPaint.strokeWidth = max(1.5f, radius * 0.35f)
                canvas.drawLine(x - radius * 1.9f, y, x + radius * 1.9f, y, starPaint)
                canvas.drawLine(x, y - radius * 1.9f, x, y + radius * 1.9f, starPaint)
            }
        }
    }

    private fun drawConfetti(
        canvas: Canvas,
        progress: Float,
        width: Float,
        height: Float,
        accentColorArgb: Int
    ) {
        val palette = intArrayOf(
            accentColorArgb,
            0xFFF43F5E.toInt(),
            0xFF38BDF8.toInt(),
            0xFF34D399.toInt(),
            0xFFFACC15.toInt()
        )
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val minDim = min(width, height)
        for (i in 0 until 34) {
            val startX = ((i * 67 + 13) % 96 + 2) / 100f * width
            val startY = ((i * 53 + 7) % 100) / 100f
            val speed = 1.0f + (i % 3) * 0.25f
            val y = ((startY + progress * speed) % 1f) * height
            val sway = sin((progress * 2f * PI + i).toFloat()) * minDim * 0.03f
            val w = minDim * 0.018f
            val h = minDim * 0.010f
            paint.color = palette[i % palette.size]
            paint.alpha = 210
            canvas.save()
            canvas.translate(startX + sway, y)
            canvas.rotate((progress * 360f + i * 35f))
            canvas.drawRoundRect(-w / 2f, -h / 2f, w / 2f, h / 2f, 3f, 3f, paint)
            canvas.restore()
        }
    }

    private fun saveMp4FileToGallery(
        context: Context,
        mp4File: File,
        filenamePrefix: String
    ): String {
        val fileName = "${filenamePrefix}_${System.currentTimeMillis()}.mp4"
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(
                    MediaStore.Video.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_MOVIES}/UtsavBhasha Studio"
                )
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("Could not create MediaStore video entry")
            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(mp4File).use { input ->
                    input.copyTo(out)
                }
            } ?: error("Could not open MediaStore video output stream")
            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            "Movies/UtsavBhasha Studio/$fileName"
        } else {
            val dir = File(
                context.getExternalFilesDir(Environment.DIRECTORY_MOVIES),
                "UtsavBhasha Studio"
            ).apply { mkdirs() }
            val dest = File(dir, fileName)
            mp4File.copyTo(dest, overwrite = true)
            dest.absolutePath
        }
    }

    fun copyVideoToSafUri(
        context: Context,
        mp4File: File,
        destinationUri: Uri
    ): Result<String> = runCatching {
        context.contentResolver.openOutputStream(destinationUri)?.use { out ->
            FileInputStream(mp4File).use { input ->
                input.copyTo(out)
            }
        } ?: error("चुने गए फ़ोल्डर में फ़ाइल लिखने की अनुमति नहीं मिली।")
        val displayName = runCatching {
            context.contentResolver.query(
                destinationUri,
                arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        }.getOrNull()
        displayName?.takeIf { it.isNotBlank() }
            ?: destinationUri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            ?: "UtsavBhasha_Reel.mp4"
    }

    fun openVideoPreview(
        context: Context,
        mp4File: File
    ): Result<Unit> = runCatching {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            mp4File
        )
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "video/mp4")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(viewIntent, "वीडियो चलाकर देखें"))
    }

    fun shareVideoReel(
        context: Context,
        mp4File: File,
        caption: String,
        title: String,
        target: PosterBitmapRenderer.ShareTarget
    ): Result<PosterBitmapRenderer.ShareOutcome> = runCatching {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            mp4File
        )
        val safeTitle = title.ifBlank { "UtsavBhasha Studio Reel" }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            putExtra(Intent.EXTRA_SUBJECT, safeTitle)
            clipData = ClipData.newUri(context.contentResolver, safeTitle, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val pm = context.packageManager
        val pkgCandidates = when (target) {
            PosterBitmapRenderer.ShareTarget.WHATSAPP -> listOf("com.whatsapp", "com.whatsapp.w4b")
            PosterBitmapRenderer.ShareTarget.INSTAGRAM -> listOf("com.instagram.android")
            PosterBitmapRenderer.ShareTarget.SYSTEM_CHOOSER -> emptyList()
        }

        val resolvedPkg = pkgCandidates.firstOrNull { pkg ->
            val probe = Intent(sendIntent).setPackage(pkg)
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.resolveActivity(probe, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.resolveActivity(probe, 0)
            }
            resolved != null
        }

        if (resolvedPkg != null) {
            if (target == PosterBitmapRenderer.ShareTarget.INSTAGRAM) {
                PosterBitmapRenderer.copyCaptionToClipboard(context, caption)
            }
            val targeted = Intent(sendIntent).apply {
                setPackage(resolvedPkg)
                if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(targeted)
            PosterBitmapRenderer.ShareOutcome(
                launchedTarget = target,
                statusMessage = if (target == PosterBitmapRenderer.ShareTarget.INSTAGRAM) {
                    "Opening Instagram Reels/Stories (caption copied)."
                } else {
                    null
                }
            )
        } else {
            val chooser = Intent.createChooser(sendIntent, "Share Animated Reel").apply {
                putExtra(Intent.EXTRA_TITLE, safeTitle)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            PosterBitmapRenderer.ShareOutcome(
                launchedTarget = PosterBitmapRenderer.ShareTarget.SYSTEM_CHOOSER,
                statusMessage = if (target == PosterBitmapRenderer.ShareTarget.SYSTEM_CHOOSER) {
                    null
                } else {
                    "${target.displayName} not installed — opened Share Sheet."
                }
            )
        }
    }

    private fun pruneOldVideos(dir: File, keepLatest: Int) {
        val videos = dir.listFiles { _, name -> name.endsWith(".mp4") }
            ?.sortedByDescending { it.lastModified() }
            ?: return
        if (videos.size > keepLatest) {
            videos.drop(keepLatest).forEach { runCatching { it.delete() } }
        }
    }
}
