package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore by preferencesDataStore(name = "utsav_bhasha_prefs")

data class StudioPreferences(
    val languageCode: String = "hi",
    val isProUnlocked: Boolean = false,
    val upiId: String = "utsavbhasha@upi",
    val upiMerchantName: String = "UtsavBhasha Studio",
    val savedShopName: String = "",
    val savedPhone: String = "",
    val savedAddress: String = "",
    val savedLogoUri: String? = null,
    val customGeminiApiKey: String = "",
    val preferredGeminiModel: String = "gemini-3.8-flash",
    val useFirebaseCloudAi: Boolean = false
)

class StudioPreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val PRO_UNLOCKED = booleanPreferencesKey("pro_unlocked")
        val UPI_ID = stringPreferencesKey("upi_id")
        val UPI_MERCHANT = stringPreferencesKey("upi_merchant")
        val SHOP_NAME = stringPreferencesKey("saved_shop_name")
        val PHONE = stringPreferencesKey("saved_phone")
        val ADDRESS = stringPreferencesKey("saved_address")
        val LOGO_URI = stringPreferencesKey("saved_logo_uri")
        val GEMINI_API_KEY = stringPreferencesKey("custom_gemini_api_key")
        val GEMINI_MODEL = stringPreferencesKey("preferred_gemini_model")
        val USE_FIREBASE_AI = booleanPreferencesKey("use_firebase_cloud_ai")
    }

    val preferences: Flow<StudioPreferences> = context.studioDataStore.data.map { prefs ->
        StudioPreferences(
            languageCode = prefs[Keys.LANGUAGE] ?: "hi",
            isProUnlocked = prefs[Keys.PRO_UNLOCKED] ?: false,
            upiId = prefs[Keys.UPI_ID] ?: "utsavbhasha@upi",
            upiMerchantName = prefs[Keys.UPI_MERCHANT] ?: "UtsavBhasha Studio",
            savedShopName = prefs[Keys.SHOP_NAME] ?: "",
            savedPhone = prefs[Keys.PHONE] ?: "",
            savedAddress = prefs[Keys.ADDRESS] ?: "",
            savedLogoUri = prefs[Keys.LOGO_URI]?.takeIf { it.isNotBlank() },
            customGeminiApiKey = prefs[Keys.GEMINI_API_KEY] ?: "",
            preferredGeminiModel = prefs[Keys.GEMINI_MODEL]?.takeIf { it.isNotBlank() } ?: "gemini-3.8-flash",
            useFirebaseCloudAi = prefs[Keys.USE_FIREBASE_AI] ?: false
        )
    }

    suspend fun setLanguageCode(code: String) {
        context.studioDataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setProUnlocked(unlocked: Boolean) {
        context.studioDataStore.edit { it[Keys.PRO_UNLOCKED] = unlocked }
    }

    suspend fun updateUpiDetails(upiId: String, merchantName: String) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.UPI_ID] = upiId.trim().ifEmpty { "utsavbhasha@upi" }
            prefs[Keys.UPI_MERCHANT] = merchantName.trim().ifEmpty { "UtsavBhasha Studio" }
        }
    }

    suspend fun saveShopBranding(
        shopName: String,
        phone: String,
        address: String,
        logoUri: String?
    ) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.SHOP_NAME] = shopName.trim()
            prefs[Keys.PHONE] = phone.trim()
            prefs[Keys.ADDRESS] = address.trim()
            prefs[Keys.LOGO_URI] = logoUri.orEmpty()
        }
    }

    suspend fun saveAiSettings(
        apiKey: String,
        modelName: String,
        useFirebaseCloudAi: Boolean
    ) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.GEMINI_API_KEY] = apiKey.trim()
            prefs[Keys.GEMINI_MODEL] = modelName.trim().ifEmpty { "gemini-3.8-flash" }
            prefs[Keys.USE_FIREBASE_AI] = useFirebaseCloudAi
        }
    }
}
