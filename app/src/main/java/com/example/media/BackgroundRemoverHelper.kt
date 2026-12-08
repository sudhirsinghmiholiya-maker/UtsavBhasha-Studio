package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.FloatBuffer
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class BackgroundRemovalOutcome(
    val cutoutUriString: String,
    val usedMlKit: Boolean
)

/**
 * 100% on-device Background Remover (zero server cost).
 * Primary engine: Google ML Kit Subject Segmentation (portraits, products, objects).
 * Seamless fallback: Smart perimeter flood-fill & chroma cutout when offline Play Services
 * model has not been downloaded yet.
 */
object BackgroundRemoverHelper {

    suspend fun removeBackground(
        context: Context,
        sourceUriString: String
    ): Result<BackgroundRemovalOutcome> = withContext(Dispatchers.Default) {
        runCatching {
            val source = loadScaledSourceBitmap(context, sourceUriString, maxDimension = 960)
                ?: error("Could not read image for background removal")

            val mlResult = runCatching { tryMlKitSubjectSegmentation(source) }.getOrNull()
            val (cutoutBitmap, usedMlKit) = if (mlResult != null) {
                mlResult to true
            } else {
                smartBorderChromaCutout(source) to false
            }

            if (cutoutBitmap !== source) {
                source.recycle()
            }

            val cutoutDir = File(context.cacheDir, "cutouts").apply { mkdirs() }
            pruneOldCutouts(cutoutDir, keepLatest = 5)
            val outFile = File(cutoutDir, "cutout_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { stream ->
                cutoutBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            cutoutBitmap.recycle()

            BackgroundRemovalOutcome(
                cutoutUriString = Uri.fromFile(outFile).toString(),
                usedMlKit = usedMlKit
            )
        }
    }

    private suspend fun tryMlKitSubjectSegmentation(source: Bitmap): Bitmap? {
        val options = SubjectSegmenterOptions.Builder()
            .enableForegroundConfidenceMask()
            .build()
        val segmenter = SubjectSegmentation.getClient(options)
        val inputImage = InputImage.fromBitmap(source, 0)

        val mask: FloatBuffer? = suspendCancellableCoroutine { cont ->
            segmenter.process(inputImage)
                .addOnSuccessListener { result ->
                    if (cont.isActive) cont.resume(result.foregroundConfidenceMask)
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
        }
        runCatching { segmenter.close() }

        if (mask == null) return null

        val w = source.width
        val h = source.height
        val total = w * h
        if (mask.remaining() < total) return null

        val pixels = IntArray(total)
        source.getPixels(pixels, 0, w, 0, 0, w, h)

        var foregroundCount = 0
        for (i in 0 until total) {
            val conf = mask.get()
            // Soft feathered transition between 0.30 and 0.65 confidence
            val alphaNorm = ((conf - 0.30f) / 0.35f).coerceIn(0f, 1f)
            if (alphaNorm > 0.25f) foregroundCount++
            val c = pixels[i]
            val origA = Color.alpha(c)
            val newA = (origA * alphaNorm).toInt().coerceIn(0, 255)
            pixels[i] = Color.argb(newA, Color.red(c), Color.green(c), Color.blue(c))
        }

        // Guard against empty mask
        if (foregroundCount < (total * 0.02f).toInt()) return null

        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, w, 0, 0, w, h)
        }
    }

    /**
     * Pure Kotlin border-connected chroma flood-fill with soft edge feathering.
     * Ideal for logos, product photos on studio backdrops, and offline fallback.
     */
    internal fun smartBorderChromaCutout(source: Bitmap): Bitmap {
        val w = source.width
        val h = source.height
        val total = w * h
        val pixels = IntArray(total)
        source.getPixels(pixels, 0, w, 0, 0, w, h)

        // Sample corners & border midpoints to determine dominant background color
        val sampleCoords = listOf(
            0 to 0, (w - 1) to 0, 0 to (h - 1), (w - 1) to (h - 1),
            w / 2 to 0, w / 2 to (h - 1), 0 to h / 2, (w - 1) to h / 2
        )
        var sumR = 0L
        var sumG = 0L
        var sumB = 0L
        sampleCoords.forEach { (sx, sy) ->
            val p = pixels[sy * w + sx]
            sumR += Color.red(p)
            sumG += Color.green(p)
            sumB += Color.blue(p)
        }
        val bgR = (sumR / sampleCoords.size).toInt()
        val bgG = (sumG / sampleCoords.size).toInt()
        val bgB = (sumB / sampleCoords.size).toInt()

        val visited = BooleanArray(total)
        val isBg = BooleanArray(total)
        val queue = IntArray(total)
        var head = 0
        var tail = 0

        val thresholdDist = 58f
        val featherDist = 82f

        fun colorDistFromBg(pixel: Int): Float {
            val dr = (Color.red(pixel) - bgR).toFloat()
            val dg = (Color.green(pixel) - bgG).toFloat()
            val db = (Color.blue(pixel) - bgB).toFloat()
            return sqrt(dr * dr + dg * dg + db * db)
        }

        fun enqueueIfSeed(idx: Int) {
            if (!visited[idx] && colorDistFromBg(pixels[idx]) <= thresholdDist + 14f) {
                visited[idx] = true
                queue[tail++] = idx
            }
        }

        for (x in 0 until w) {
            enqueueIfSeed(x)
            enqueueIfSeed((h - 1) * w + x)
        }
        for (y in 0 until h) {
            enqueueIfSeed(y * w)
            enqueueIfSeed(y * w + (w - 1))
        }

        while (head < tail) {
            val curr = queue[head++]
            isBg[curr] = true
            val cx = curr % w
            val cy = curr / w

            val neighbors = intArrayOf(
                if (cx > 0) curr - 1 else -1,
                if (cx < w - 1) curr + 1 else -1,
                if (cy > 0) curr - w else -1,
                if (cy < h - 1) curr + w else -1
            )
            for (n in neighbors) {
                if (n >= 0 && !visited[n]) {
                    visited[n] = true
                    if (colorDistFromBg(pixels[n]) <= thresholdDist) {
                        queue[tail++] = n
                    }
                }
            }
        }

        // Apply transparency and soft edge anti-aliasing around foreground boundary
        for (i in 0 until total) {
            val c = pixels[i]
            if (isBg[i]) {
                pixels[i] = Color.argb(0, Color.red(c), Color.green(c), Color.blue(c))
            } else {
                val dist = colorDistFromBg(c)
                if (dist < featherDist) {
                    val cx = i % w
                    val cy = i / w
                    val hasBgNeighbor =
                        (cx > 0 && isBg[i - 1]) ||
                            (cx < w - 1 && isBg[i + 1]) ||
                            (cy > 0 && isBg[i - w]) ||
                            (cy < h - 1 && isBg[i + w])
                    if (hasBgNeighbor) {
                        val factor = ((dist - 24f) / (featherDist - 24f)).coerceIn(0.25f, 1f)
                        val newA = (Color.alpha(c) * factor).toInt().coerceIn(0, 255)
                        pixels[i] = Color.argb(newA, Color.red(c), Color.green(c), Color.blue(c))
                    }
                }
            }
        }

        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, w, 0, 0, w, h)
        }
    }

    private fun loadScaledSourceBitmap(context: Context, uriString: String, maxDimension: Int): Bitmap? {
        return try {
            val uri = Uri.parse(uriString)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val origMax = max(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
            var sampleSize = 1
            while (origMax / sampleSize > maxDimension) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val curMax = max(decoded.width, decoded.height)
            if (curMax <= maxDimension) {
                if (decoded.config == Bitmap.Config.ARGB_8888) decoded
                else decoded.copy(Bitmap.Config.ARGB_8888, false).also { decoded.recycle() }
            } else {
                val scale = maxDimension.toFloat() / curMax.toFloat()
                val scaled = Bitmap.createScaledBitmap(
                    decoded,
                    max(1, (decoded.width * scale).toInt()),
                    max(1, (decoded.height * scale).toInt()),
                    true
                )
                decoded.recycle()
                scaled
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun pruneOldCutouts(dir: File, keepLatest: Int) {
        val files = dir.listFiles()?.sortedByDescending { it.lastModified() } ?: return
        if (files.size > keepLatest) {
            files.drop(keepLatest).forEach { runCatching { it.delete() } }
        }
    }
}
