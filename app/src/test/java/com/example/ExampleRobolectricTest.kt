package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.StudioPreferencesRepository
import com.example.data.TemplateCatalog
import com.example.export.QrCodeGenerator
import com.example.model.PosterAnimationStyle
import com.example.model.SavedPosterDraft
import com.example.model.StudioLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("UtsavBhasha Studio", appName)
    }

    @Test
    fun `saved drafts preserve bg removal, transforms, QR sticker, and animation style`() {
        val draft = TemplateCatalog.createDraftFromTemplate(
            template = TemplateCatalog.findById("global_restaurant_menu"),
            language = StudioLanguage.SPANISH,
            savedName = "Casa Verde",
            savedPhone = "+34 600123456",
            savedAddress = "Madrid",
            savedLogoUri = null,
            isProUnlocked = true
        ).copy(
            photoUri = "content://media/dish.jpg",
            photoRemovedBgUri = "file:///cache/cutouts/dish_cutout.png",
            qrContent = "https://wa.me/34600123456",
            qrLabel = "Order Menu",
            animationStyle = PosterAnimationStyle.FESTIVE_SPARKLE,
            productItems = listOf(
                com.example.model.ProductOfferItem("Paella Special", "€24", "€18", "content://img/paella.jpg"),
                com.example.model.ProductOfferItem("Tapas Combo", "€16", "€12", null)
            )
        ).clampedWithTransforms(
            photoX = 0.15f,
            photoY = -0.10f,
            zoom = 1.45f,
            qrX = -0.25f,
            qrY = 0.30f,
            qrSizeScale = 1.25f
        )

        val encoded = StudioPreferencesRepository.encodeSavedDrafts(
            listOf(
                SavedPosterDraft(
                    draftId = "global_1",
                    savedTitle = "Casa Verde Menu",
                    languageCode = "es",
                    updatedAtMillis = 123456789L,
                    draft = draft
                )
            )
        )
        val decoded = StudioPreferencesRepository.decodeSavedDrafts(encoded)
        assertEquals(1, decoded.size)
        val restored = decoded.first().draft
        assertEquals("file:///cache/cutouts/dish_cutout.png", restored.photoRemovedBgUri)
        assertEquals(0.15f, restored.photoOffsetX, 0.001f)
        assertEquals(-0.10f, restored.photoOffsetY, 0.001f)
        assertEquals(1.45f, restored.photoZoom, 0.001f)
        assertEquals("https://wa.me/34600123456", restored.qrContent)
        assertEquals("Order Menu", restored.qrLabel)
        assertEquals(-0.25f, restored.qrOffsetX, 0.001f)
        assertEquals(0.30f, restored.qrOffsetY, 0.001f)
        assertEquals(1.25f, restored.qrScale, 0.001f)
        assertEquals(PosterAnimationStyle.FESTIVE_SPARKLE, restored.animationStyle)
        assertEquals(2, restored.activeProductItems().size)
        assertEquals("€18", restored.productItems[0].offerPrice)
        assertEquals("content://img/paella.jpg", restored.productItems[0].imageUri)
    }

    @Test
    fun `QrCodeGenerator produces bitmap for valid input and null for blank`() {
        assertNull(QrCodeGenerator.generateQrStickerBitmap(content = "   "))
        val bitmap = QrCodeGenerator.generateQrStickerBitmap(
            content = "https://wa.me/919876543210",
            label = "Chat Now"
        )
        assertNotNull(bitmap)
        assertEquals(280, bitmap!!.width)
    }
}
