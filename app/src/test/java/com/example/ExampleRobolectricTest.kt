package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.FirestoreDeviceSessionManager
import com.example.data.StudioPreferencesRepository
import com.example.data.TemplateCatalog
import com.example.export.QrCodeGenerator
import com.example.model.PosterAnimationStyle
import com.example.model.SavedPosterDraft
import com.example.model.StudioLanguage
import com.example.model.UserAccountRole
import com.example.ui.components.UserTypeSelectionDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.UtsavBhashaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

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

    @Test
    fun `AuthScreen asks user type first and displays both Customer and Print Operator login options`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        FirestoreDeviceSessionManager.clearRoleConfirmationSync(context)

        composeRule.setContent {
            UtsavBhashaTheme(language = StudioLanguage.HINDI) {
                AuthScreen(
                    onContinueWithoutLogin = {},
                    onAuthSuccess = {}
                )
            }
        }

        // Step 1: Must explicitly prompt Customer vs Print Operator first
        composeRule.onNodeWithText("पहले अपना यूज़र टाइप चुनें").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auth_step_pick_customer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auth_step_pick_operator").performScrollTo().assertIsDisplayed()

        // Selecting Print Operator reveals Step 2 with Login mode & BOTH login buttons
        composeRule.onNodeWithTag("auth_step_pick_operator").performScrollTo().performClick()
        composeRule.onNodeWithTag("auth_change_role_button").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_login_as_customer_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auth_login_as_operator_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("google_sign_in_customer_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("google_sign_in_operator_button").performScrollTo().assertIsDisplayed()

        // Tapping "बदलें" returns cleanly to Step 1 user-type prompt
        composeRule.onNodeWithTag("auth_change_role_button").performScrollTo().performClick()
        composeRule.onNodeWithText("पहले अपना यूज़र टाइप चुनें").assertIsDisplayed()
    }

    @Test
    fun `UserTypeSelectionDialog and sync role persistence confirm chosen account role`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        FirestoreDeviceSessionManager.clearRoleConfirmationSync(context)
        assertFalse(FirestoreDeviceSessionManager.readHasConfirmedRole(context))

        var picked: UserAccountRole? = null
        composeRule.setContent {
            UtsavBhashaTheme(language = StudioLanguage.HINDI) {
                UserTypeSelectionDialog(
                    currentRole = null,
                    dismissible = false,
                    onSelectRole = { role -> picked = role },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("dialog_role_chooser_customer").assertIsDisplayed()
        composeRule.onNodeWithTag("dialog_role_chooser_operator").assertIsDisplayed()
        composeRule.onNodeWithTag("dialog_role_chooser_operator").performClick()
        assertEquals(UserAccountRole.PRINT_OPERATOR, picked)

        FirestoreDeviceSessionManager.saveExplicitAuthRoleSync(
            context = context,
            role = UserAccountRole.PRINT_OPERATOR,
            seats = 3,
            markConfirmed = true
        )
        assertTrue(FirestoreDeviceSessionManager.readHasConfirmedRole(context))
        assertEquals(UserAccountRole.PRINT_OPERATOR, FirestoreDeviceSessionManager.readLocalRole(context))
        assertEquals(3, FirestoreDeviceSessionManager.readLocalDeviceSeats(context))
    }

    @Test
    fun `MainActivity launches cleanly without crashing`() {
        val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java)
            .create()
            .start()
            .resume()
        assertNotNull(controller.get())
    }

    @Test
    fun `Firebase google-services resources and Web Client ID resolve cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(com.example.auth.isFirebaseAuthAvailable(context))
        assertEquals(
            "924953161886-2lqu5l77on93r95dbgm3ok3014to2nqn.apps.googleusercontent.com",
            com.example.auth.resolveWebClientId(context)
        )
    }
}
