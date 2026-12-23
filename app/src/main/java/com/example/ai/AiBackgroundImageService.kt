package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import java.io.File
import java.io.FileOutputStream

/**
 * Generates high-resolution poster / banner / card backgrounds at runtime via Firebase AI Logic
 * using gemini-nano-banana-2.1 (no API key needed, zero mock/fallback images).
 */
class AiBackgroundImageService {
    private val imageModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    suspend fun generateBackgroundImageUri(
        context: Context,
        prompt: String,
        stylePreset: AiBgStylePreset = AiBgStylePreset.LUXURY_GOLD
    ): Result<String> {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isBlank()) {
            return Result.failure(IllegalArgumentException("कृपया बैकग्राउंड का विवरण लिखें।"))
        }
        val fullPrompt = buildString {
            append(cleanPrompt)
            append(". ")
            append(stylePreset.promptHint)
            append(". Print-ready high resolution, balanced negative space in the center for text overlay, CMYK-safe harmonious palette, no words, no letters, no logos, no watermarks.")
        }
        return try {
            val bitmap: Bitmap? = withTimeout(60_000L) {
                val response = imageModel.generateContent(fullPrompt)
                response.candidates.firstOrNull()
                    ?.content?.parts?.filterIsInstance<ImagePart>()
                    ?.firstOrNull()
                    ?.image
            }
            if (bitmap == null) {
                Result.failure(IllegalStateException("AI ने इस प्रॉम्प्ट के लिए कोई इमेज नहीं लौटाई। कृपया दूसरा प्रॉम्प्ट आज़माएँ।"))
            } else {
                val dir = File(context.filesDir, "ai_backgrounds").apply { mkdirs() }
                val file = File(dir, "ai_bg_${System.currentTimeMillis()}.png")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
                }
                bitmap.recycle()
                Result.success(Uri.fromFile(file).toString())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("AI बैकग्राउंड बनाने में समय समाप्त हो गया (60s)। कृपया दोबारा प्रयास करें।"))
        } catch (e: QuotaExceededException) {
            Result.failure(Exception("इमेज जनरेशन कोटा पूरा हो गया है या Firebase Blaze बिलिंग आवश्यक है।"))
        } catch (e: Exception) {
            Log.e(TAG, "AI background generation failed", e)
            Result.failure(Exception(e.localizedMessage ?: "AI बैकग्राउंड जनरेशन विफल रहा।"))
        }
    }

    companion object {
        private const val TAG = "AiBackgroundImage"
    }
}
