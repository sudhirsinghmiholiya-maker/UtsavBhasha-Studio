package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Log
import java.security.MessageDigest
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeUnit

private const val AUTH_TAG = "Auth"

data class GoogleSignInProfile(
    val email: String = "",
    val displayName: String = ""
)

@Volatile
private var activeAutoSignInJob: Job? = null

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext?.findActivity()
    else -> null
}

private const val FIREBASE_MISSING_MSG =
    "इस APK में Firebase (google-services.json) जुड़ा नहीं है। कृपया GitHub बिल्ड में app/google-services.json जोड़ें, या 'बिना लॉगिन के स्टूडियो खोलें' चुनें।"

fun isFirebaseAuthAvailable(context: Context): Boolean {
    val appCtx = context.applicationContext ?: context
    return FirebaseApp.getApps(appCtx).isNotEmpty() ||
        runCatching { FirebaseApp.initializeApp(appCtx) != null }.getOrDefault(false)
}

private fun requireFirebaseAuth(context: Context? = null): FirebaseAuth {
    val hasApp = if (context != null) {
        isFirebaseAuthAvailable(context)
    } else {
        runCatching { FirebaseApp.getInstance() }.isSuccess
    }
    if (!hasApp) {
        throw IllegalStateException(FIREBASE_MISSING_MSG)
    }
    return runCatching { Firebase.auth }.getOrNull()
        ?: throw IllegalStateException(FIREBASE_MISSING_MSG)
}

private const val EXPECTED_DEBUG_SHA1 = "E8:E1:C0:42:12:2D:5A:0C:1C:09:17:5A:56:0B:52:28:8F:7E:E2:66"
private const val FALLBACK_WEB_CLIENT_ID = "924953161886-2lqu5l77on93r95dbgm3ok3014to2nqn.apps.googleusercontent.com"

@Suppress("DEPRECATION")
fun getAppSigningSha1(context: Context): String? = runCatching {
    val pm = context.packageManager
    val pkg = context.packageName
    val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES)
        val signingInfo = info.signingInfo
        if (signingInfo == null) null
        else if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners
        else signingInfo.signingCertificateHistory
    } else {
        pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES).signatures
    }
    val certBytes = signatures?.firstOrNull()?.toByteArray() ?: return@runCatching null
    val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
    digest.joinToString(":") { "%02X".format(it) }
}.getOrNull()

@Suppress("DiscouragedApi")
fun resolveWebClientId(context: Context): String {
    // 1. Resource identifier via the resource namespace package ("com.example")
    val fromNamespace = runCatching {
        val resId = context.resources.getIdentifier("default_web_client_id", "string", "com.example")
        if (resId != 0) context.getString(resId) else null
    }.getOrNull()
    if (!fromNamespace.isNullOrBlank()) return fromNamespace

    // 2. Resource identifier via context.packageName ("com.aistudio.utsavbhasha.kpvxrm")
    val fromPackage = runCatching {
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resId != 0) context.getString(resId) else null
    }.getOrNull()
    if (!fromPackage.isNullOrBlank()) return fromPackage

    // 3. Guaranteed fallback client ID from app/google-services.json (OAuth Client Type 3)
    return FALLBACK_WEB_CLIENT_ID
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: (GoogleSignInProfile) -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    val appCtx = context.applicationContext ?: context
    val hasFirebase = FirebaseApp.getApps(appCtx).isNotEmpty()
    val auth = if (hasFirebase) runCatching { Firebase.auth }.getOrNull() else null
    if (auth?.currentUser != null) {
        val current = auth.currentUser
        onAuthSuccess(
            GoogleSignInProfile(
                email = current?.email.orEmpty(),
                displayName = current?.displayName.orEmpty()
            )
        )
        return
    }
    if (auth == null || credentialManager == null) {
        onUnauthenticated()
        return
    }
    val clientId = resolveWebClientId(context)
    if (clientId.isBlank()) {
        onUnauthenticated()
        return
    }
    val hostContext = context.findActivity() ?: context
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    activeAutoSignInJob?.cancel()
    activeAutoSignInJob = scope.launch {
        try {
            val result = withTimeoutOrNull(1800L) {
                credentialManager.getCredential(hostContext, request)
            }
            val cred = result?.credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                auth.signInWithCredential(GoogleAuthProvider.getCredential(googleCred.idToken, null)).await()
                onAuthSuccess(
                    GoogleSignInProfile(
                        email = googleCred.id,
                        displayName = googleCred.displayName.orEmpty()
                    )
                )
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: (GoogleSignInProfile) -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val previousAutoJob = activeAutoSignInJob
    activeAutoSignInJob = null
    previousAutoJob?.cancel()

    if (credentialManager == null) {
        onAuthError("इस डिवाइस पर Google Credential सेवा उपलब्ध नहीं है।")
        return
    }
    val clientId = resolveWebClientId(context)
    if (clientId.isBlank()) {
        onAuthError("इस APK में Google Sign-In सेटअप शामिल नहीं है।")
        return
    }
    val activity = context.findActivity()
    if (activity == null) {
        onAuthError("कृपया मुख्य ऐप स्क्रीन से साइन-इन करें।")
        return
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        var fallbackStartMs = 0L
        try {
            if (previousAutoJob != null) {
                runCatching { previousAutoJob.join() }
            }
            val startMs = System.currentTimeMillis()
            val result = try {
                credentialManager.getCredential(activity, primaryRequest)
            } catch (primaryErr: GetCredentialException) {
                val elapsed = System.currentTimeMillis() - startMs
                // Only skip the fallback picker if the sheet had enough time to open and the user cleanly dismissed it.
                if (primaryErr is GetCredentialCancellationException && elapsed >= 2500L) {
                    throw primaryErr
                }
                Log.w(
                    AUTH_TAG,
                    "GetSignInWithGoogleOption failed in ${elapsed}ms (${primaryErr::class.simpleName}: ${primaryErr.message}); trying GetGoogleIdOption picker",
                    primaryErr
                )
                val fallbackOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                fallbackStartMs = System.currentTimeMillis()
                credentialManager.getCredential(activity, fallbackRequest)
            }
            val cred = result.credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                val appCtx = activity.applicationContext ?: activity
                val hasFirebase = isFirebaseAuthAvailable(appCtx)
                if (hasFirebase) {
                    Firebase.auth.signInWithCredential(
                        GoogleAuthProvider.getCredential(googleCred.idToken, null)
                    ).await()
                }
                onAuthSuccess(
                    GoogleSignInProfile(
                        email = googleCred.id,
                        displayName = googleCred.displayName.orEmpty()
                    )
                )
            } else {
                onAuthError("अमान्य लॉगिन क्रेडेंशियल प्राप्त हुआ।")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Google Sign-In cancelled or aborted: ${e.message}", e)
            val detail = e.localizedMessage.orEmpty()
            val appCtx = activity.applicationContext ?: activity
            val hasFirebase = isFirebaseAuthAvailable(appCtx)
            val installedSha1 = getAppSigningSha1(activity)
            val shaMismatch = installedSha1 != null &&
                !installedSha1.equals(EXPECTED_DEBUG_SHA1, ignoreCase = true)
            val instantAbort = fallbackStartMs > 0L && (System.currentTimeMillis() - fallbackStartMs) < 1500L
            val isTechnicalFailure = instantAbort ||
                detail.contains("sync", ignoreCase = true) ||
                detail.contains("developer", ignoreCase = true) ||
                detail.contains("reauth", ignoreCase = true) ||
                detail.contains("whitelisted", ignoreCase = true) ||
                detail.contains("16:", ignoreCase = true) ||
                detail.contains("28444", ignoreCase = true)
            when {
                shaMismatch -> {
                    onAuthError(
                        "इस APK की Keystore SHA-1 Firebase से मैच नहीं है!\n" +
                            "APK SHA-1: $installedSha1\n" +
                            "सही SHA-1: $EXPECTED_DEBUG_SHA1\n" +
                            "कृपया AI Studio Version के apk फ़ोल्डर से आधिकारिक APK इंस्टॉल करें (या Firebase Console में यह SHA-1 जोड़ें)।"
                    )
                }
                !hasFirebase -> {
                    onAuthError(
                        "इस APK में Firebase (google-services.json) मौजूद नहीं है, इसलिए Google Sign-In/रजिस्टर पूरा नहीं हो सका। कृपया पुराना ऐप अनइंस्टॉल करके AI Studio Version के apk फ़ोल्डर से नया APK इंस्टॉल करें।"
                    )
                }
                isTechnicalFailure -> {
                    val reasonSuffix = if (detail.isNotBlank()) " ($detail)" else ""
                    onAuthError(
                        "Google साइन-इन शीट Play Services द्वारा बंद हो गई$reasonSuffix। फोन Settings → Google → Sign in with Google प्रॉम्प्ट्स चालू करें।"
                    )
                }
                else -> onAuthCancelled()
            }
        } catch (e: NoCredentialException) {
            Log.w(AUTH_TAG, "No Google credential found on device: ${e.message}", e)
            val installedSha1 = getAppSigningSha1(activity)
            val shaHint = if (installedSha1 != null && !installedSha1.equals(EXPECTED_DEBUG_SHA1, ignoreCase = true)) {
                "\nAPK SHA-1: $installedSha1 (Firebase से अलग है)"
            } else {
                ""
            }
            onAuthError(
                "इस डिवाइस में कोई सक्रिय Google अकाउंट नहीं मिला या 'Sign in with Google' प्रॉम्प्ट्स बंद हैं। कृपया फोन Settings → Google → Sign in with Google प्रॉम्प्ट्स चालू करें।$shaHint"
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            val rawMsg = e.localizedMessage.orEmpty()
            val installedSha1 = getAppSigningSha1(activity)
            val friendly = when {
                rawMsg.contains("28444") ||
                    rawMsg.contains("Developer console", ignoreCase = true) ||
                    rawMsg.contains("10:", ignoreCase = true) ->
                    "Google Sign-In SHA-1 / Client ID मैच नहीं हो रहा है। APK SHA-1: ${installedSha1 ?: "unknown"}"
                rawMsg.contains("network", ignoreCase = true) ->
                    "इंटरनेट कनेक्शन कमजोर है। कृपया नेटवर्क जांचकर पुनः प्रयास करें।"
                else -> rawMsg.ifBlank { "Google Sign-In विफल रहा। कृपया पुनः प्रयास करें।" }
            }
            onAuthError(friendly)
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager?.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Throwable) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                runCatching { Firebase.auth.signOut() }
                onSignOutComplete()
            }
        }
    }
}

suspend fun registerUserWithEmailPassword(
    name: String,
    phone: String,
    email: String,
    password: String
): Result<FirebaseUser> = runCatching {
    val auth = requireFirebaseAuth()
    val authResult = auth.createUserWithEmailAndPassword(email.trim(), password).await()
    val user = checkNotNull(authResult.user) { "यूज़र अकाउंट नहीं बन सका।" }
    if (name.isNotBlank()) {
        runCatching {
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(name.trim())
                .build()
            user.updateProfile(profileUpdates).await()
        }
    }
    runCatching {
        user.sendEmailVerification().await()
    }
    user
}

suspend fun signInWithEmailPassword(
    email: String,
    password: String
): Result<FirebaseUser> = runCatching {
    val auth = requireFirebaseAuth()
    val authResult = auth.signInWithEmailAndPassword(email.trim(), password).await()
    checkNotNull(authResult.user) { "लॉगिन विफल रहा।" }
}

fun sendRegistrationPhoneOtp(
    context: Context,
    e164PhoneNumber: String,
    resendToken: PhoneAuthProvider.ForceResendingToken? = null,
    onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken) -> Unit,
    onAutoVerified: (PhoneAuthCredential) -> Unit,
    onFailed: (error: Throwable, isServerPhoneAuthUnavailable: Boolean) -> Unit
) {
    val activity = context.findActivity()
    if (activity == null) {
        onFailed(IllegalStateException("कृपया मुख्य ऐप स्क्रीन से रजिस्टर करें।"), false)
        return
    }
    val cleanE164 = e164PhoneNumber.replace(" ", "").trim()
    if (!isFirebaseAuthAvailable(activity)) {
        onFailed(IllegalStateException(FIREBASE_MISSING_MSG), false)
        return
    }
    val auth = runCatching { Firebase.auth }.getOrNull()
    if (auth == null) {
        onFailed(IllegalStateException(FIREBASE_MISSING_MSG), false)
        return
    }

    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            onAutoVerified(credential)
        }

        override fun onVerificationFailed(e: FirebaseException) {
            val code = (e as? FirebaseAuthException)?.errorCode.orEmpty()
            val msg = e.localizedMessage.orEmpty()
            val unavailable = code == "ERROR_OPERATION_NOT_ALLOWED" ||
                code == "ERROR_APP_NOT_AUTHORIZED" ||
                code == "ERROR_MISSING_CLIENT_IDENTIFIER" ||
                code == "ERROR_INVALID_APP_CREDENTIAL" ||
                code == "ERROR_CAPTCHA_CHECK_FAILED" ||
                code == "ERROR_WEB_CONTEXT_CANCELED" ||
                msg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ||
                msg.contains("not enabled", ignoreCase = true) ||
                msg.contains("BILLING_NOT_ENABLED", ignoreCase = true) ||
                msg.contains("missing-client-identifier", ignoreCase = true) ||
                msg.contains("app-not-authorized", ignoreCase = true) ||
                msg.contains("reCAPTCHA", ignoreCase = true) ||
                msg.contains("captcha", ignoreCase = true) ||
                msg.contains("PlayIntegrity", ignoreCase = true) ||
                msg.contains("play integrity", ignoreCase = true) ||
                msg.contains("region", ignoreCase = true) ||
                msg.contains("SMS unable", ignoreCase = true)
            Log.w(AUTH_TAG, "Phone OTP verification failed (unavailable=$unavailable, code=$code): ${e.message}", e)
            onFailed(e, unavailable)
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            onCodeSent(verificationId, token)
        }
    }

    val optionsBuilder = PhoneAuthOptions.newBuilder(auth)
        .setPhoneNumber(cleanE164)
        .setTimeout(60L, TimeUnit.SECONDS)
        .setActivity(activity)
        .setCallbacks(callbacks)
    if (resendToken != null) {
        optionsBuilder.setForceResendingToken(resendToken)
    }

    try {
        PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
    } catch (t: Throwable) {
        Log.e(AUTH_TAG, "verifyPhoneNumber threw synchronously", t)
        onFailed(t, true)
    }
}

suspend fun completePhoneOtpRegistration(
    credential: PhoneAuthCredential,
    name: String,
    email: String,
    password: String
): Result<Unit> = runCatching {
    val auth = requireFirebaseAuth()
    val authResult = auth.signInWithCredential(credential).await()
    val user = checkNotNull(authResult.user) { "यूज़र अकाउंट नहीं बन सका।" }
    val isNewUser = authResult.additionalUserInfo?.isNewUser == true
    try {
        val emailCred = EmailAuthProvider.getCredential(email.trim(), password)
        user.linkWithCredential(emailCred).await()
    } catch (linkError: Throwable) {
        if (isNewUser) {
            runCatching { user.delete().await() }
        }
        runCatching { auth.signOut() }
        throw linkError
    }
    if (name.isNotBlank()) {
        runCatching {
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(name.trim())
                .build()
            user.updateProfile(profileUpdates).await()
        }
    }
    auth.signOut()
}

suspend fun verifyEmailVerificationCodeInApp(codeOrLink: String): Result<Boolean> = runCatching {
    val code = extractOobCode(codeOrLink)
    require(code.isNotBlank()) { "कृपया वैध वेरिफिकेशन कोड या ईमेल लिंक दर्ज करें।" }
    val auth = requireFirebaseAuth()
    auth.applyActionCode(code).await()
    val user = auth.currentUser
    if (user != null) {
        user.reload().await()
        val verified = auth.currentUser?.isEmailVerified == true
        if (verified) {
            auth.signOut()
        }
        verified
    } else {
        true
    }
}

suspend fun reloadAndSignOutIfEmailVerified(): Result<Boolean> = runCatching {
    val auth = requireFirebaseAuth()
    val user = checkNotNull(auth.currentUser) { "कोई एक्टिव अकाउंट नहीं मिला।" }
    user.reload().await()
    val verified = auth.currentUser?.let { isUserEmailVerifiedOrGoogle(it) } == true
    if (verified) {
        auth.signOut()
    }
    verified
}

suspend fun resendEmailVerification(): Result<Unit> = runCatching {
    val auth = requireFirebaseAuth()
    val user = checkNotNull(auth.currentUser) { "कोई एक्टिव अकाउंट नहीं मिला।" }
    user.sendEmailVerification().await()
}

suspend fun reloadAndCheckEmailVerified(): Result<Boolean> = runCatching {
    val auth = requireFirebaseAuth()
    val user = checkNotNull(auth.currentUser) { "कोई एक्टिव अकाउंट नहीं मिला।" }
    user.reload().await()
    val refreshed = auth.currentUser
    refreshed?.let { isUserEmailVerifiedOrGoogle(it) } == true
}

fun isUserEmailVerifiedOrGoogle(user: FirebaseUser): Boolean {
    return user.isEmailVerified ||
        user.providerData.any {
            it.providerId == GoogleAuthProvider.PROVIDER_ID ||
                it.providerId == PhoneAuthProvider.PROVIDER_ID
        }
}

fun isEmailPasswordUser(user: FirebaseUser): Boolean {
    return user.providerData.any { it.providerId == EmailAuthProvider.PROVIDER_ID }
}

suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
    requireFirebaseAuth().sendPasswordResetEmail(email.trim()).await()
}

fun extractOobCode(rawInput: String): String {
    val trimmed = rawInput.trim()
    if (trimmed.contains("oobCode=", ignoreCase = true)) {
        val parsed = runCatching { Uri.parse(trimmed).getQueryParameter("oobCode") }.getOrNull()
        if (!parsed.isNullOrBlank()) return parsed.trim()
    }
    return trimmed
}

suspend fun verifyResetCode(codeOrLink: String): Result<String> = runCatching {
    val code = extractOobCode(codeOrLink)
    require(code.isNotBlank()) { "कृपया वैध रीसेट कोड या ईमेल लिंक दर्ज करें।" }
    requireFirebaseAuth().verifyPasswordResetCode(code).await()
}

suspend fun confirmResetPassword(
    codeOrLink: String,
    newPassword: String
): Result<Unit> = runCatching {
    val code = extractOobCode(codeOrLink)
    require(code.isNotBlank()) { "कृपया वैध रीसेट कोड या ईमेल लिंक दर्ज करें।" }
    requireFirebaseAuth().confirmPasswordReset(code, newPassword).await()
}

suspend fun updatePasswordWithVerification(
    currentPassword: String,
    newPassword: String
): Result<Unit> = runCatching {
    val auth = requireFirebaseAuth()
    val user = checkNotNull(auth.currentUser) { "कृपया पहले लॉगिन करें।" }
    user.reload().await()
    val refreshed = checkNotNull(auth.currentUser) { "कृपया पहले लॉगिन करें।" }
    require(isUserEmailVerifiedOrGoogle(refreshed)) {
        "पासवर्ड बदलने से पहले अपनी ईमेल ID वेरीफाई करना ज़रूरी है।"
    }
    val email = refreshed.email.orEmpty()
    require(email.isNotBlank()) { "इस अकाउंट में ईमेल ID उपलब्ध नहीं है।" }
    val credential = EmailAuthProvider.getCredential(email, currentPassword)
    refreshed.reauthenticate(credential).await()
    refreshed.updatePassword(newPassword).await()
}

fun mapFirebaseAuthErrorMessage(error: Throwable, fallback: String): String {
    val code = (error as? FirebaseAuthException)?.errorCode.orEmpty()
    val msg = error.localizedMessage.orEmpty()
    return when {
        code == "ERROR_OPERATION_NOT_ALLOWED" ||
            msg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ||
            msg.contains("not enabled", ignoreCase = true) ->
            "Firebase Console में Email/Password लॉगिन चालू नहीं है (Authentication → Sign-in method → Email/Password चालू करें), या अभी तुरंत नीचे 'Google से लॉगिन / रजिस्टर' बटन का उपयोग करें।"
        code == "ERROR_INVALID_EMAIL" || msg.contains("badly formatted", ignoreCase = true) ->
            "ईमेल ID का फ़ॉर्मेट सही नहीं है। कृपया सही ईमेल दर्ज करें।"
        code == "ERROR_USER_NOT_FOUND" || msg.contains("user-not-found", ignoreCase = true) ->
            "इस ईमेल ID से कोई अकाउंट रजिस्टर्ड नहीं मिला।"
        code == "ERROR_WRONG_PASSWORD" ||
            code == "ERROR_INVALID_CREDENTIAL" ||
            msg.contains("invalid-credential", ignoreCase = true) ||
            msg.contains("wrong-password", ignoreCase = true) ->
            "ईमेल ID या पासवर्ड गलत है। कृपया पुनः जांचें।"
        code == "ERROR_EMAIL_ALREADY_IN_USE" ||
            code == "ERROR_CREDENTIAL_ALREADY_IN_USE" ||
            msg.contains("already in use", ignoreCase = true) ->
            "यह ईमेल ID या मोबाइल नंबर पहले से रजिस्टर्ड है। कृपया लॉगिन करें या 'पासवर्ड भूल गए?' से नया पासवर्ड सेट करें।"
        code == "ERROR_INVALID_VERIFICATION_CODE" || msg.contains("invalid-verification-code", ignoreCase = true) ->
            "दर्ज किया गया OTP गलत है। कृपया सही OTP डालें।"
        code == "ERROR_SESSION_EXPIRED" || msg.contains("session-expired", ignoreCase = true) ->
            "यह OTP एक्सपायर हो चुका है। कृपया 'दोबारा OTP भेजें' दबाएं।"
        code == "ERROR_INVALID_PHONE_NUMBER" || msg.contains("invalid-phone-number", ignoreCase = true) ->
            "मोबाइल नंबर का फ़ॉर्मेट सही नहीं है। कृपया सही कंट्री कोड और नंबर जांचें।"
        code == "ERROR_WEAK_PASSWORD" || msg.contains("weak-password", ignoreCase = true) ->
            "पासवर्ड बहुत छोटा या कमज़ोर है। कृपया 8 से 32 अक्षरों का मजबूत पासवर्ड बनाएं।"
        code == "ERROR_EXPIRED_ACTION_CODE" || msg.contains("expired", ignoreCase = true) ->
            "यह वेरिफिकेशन / रीसेट कोड एक्सपायर हो चुका है। कृपया नया कोड भेजें।"
        code == "ERROR_INVALID_ACTION_CODE" || msg.contains("action code", ignoreCase = true) ->
            "वेरिफिकेशन कोड या लिंक अमान्य है या पहले इस्तेमाल हो चुका है।"
        code == "ERROR_TOO_MANY_REQUESTS" || msg.contains("too-many-requests", ignoreCase = true) ->
            "बहुत अधिक प्रयास किए गए हैं। कृपया कुछ मिनट बाद पुनः प्रयास करें।"
        msg.contains("network", ignoreCase = true) ->
            "इंटरनेट कनेक्शन उपलब्ध नहीं है। कृपया नेटवर्क जांचकर पुनः प्रयास करें।"
        else -> msg.ifBlank { fallback }
    }
}


