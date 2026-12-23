package com.example.security

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import com.example.BuildConfig
import java.security.MessageDigest

data class AdminIntegrityReport(
    val isTrusted: Boolean,
    val packageName: String,
    val expectedPackageName: String,
    val certSha256: String,
    val isPackageValid: Boolean,
    val isSignatureValid: Boolean,
    val isDebuggerSafe: Boolean,
    val isCertPinned: Boolean,
    val isDebugBuild: Boolean,
    val reasonHindi: String
) {
    val shortFingerprint: String
        get() = if (certSha256.length > 23) {
            "${certSha256.take(11)}…${certSha256.takeLast(11)}"
        } else {
            certSha256.ifBlank { "Unavailable" }
        }
}

/**
 * Client-side anti-tamper & APK repackaging guard for Admin Panel.
 * Note: Authoritative enforcement always lives on the server (firestore.rules),
 * which strictly verifies the signed-in Google account email & verified flag.
 */
object AdminSecurityLock {
    const val EXPECTED_PACKAGE_NAME = "com.aistudio.utsavbhasha.kpvxrm"

    @Volatile
    private var cachedReport: AdminIntegrityReport? = null

    fun verify(context: Context, forceRefresh: Boolean = false): AdminIntegrityReport {
        if (!forceRefresh) {
            cachedReport?.let { return it }
        }
        val appContext = context.applicationContext
        val actualPackage = appContext.packageName.orEmpty()
        val isDebugBuild = BuildConfig.DEBUG
        val actualSha256 = readSigningCertSha256(appContext)
        val pinnedRaw = BuildConfig.TRUSTED_CERT_SHA256.trim()
        val report = evaluate(
            actualPackageName = actualPackage,
            actualCertSha256 = actualSha256,
            pinnedCertSha256 = pinnedRaw,
            isDebugBuild = isDebugBuild,
            isDebuggerConnected = Debug.isDebuggerConnected()
        )
        cachedReport = report
        return report
    }

    fun evaluate(
        actualPackageName: String,
        actualCertSha256: String,
        pinnedCertSha256: String,
        isDebugBuild: Boolean,
        isDebuggerConnected: Boolean
    ): AdminIntegrityReport {
        val isPackageValid = actualPackageName == EXPECTED_PACKAGE_NAME
        val normalizedActual = normalizeHex(actualCertSha256)
        val normalizedPinnedList = pinnedCertSha256
            .split(',', ';')
            .map { normalizeHex(it) }
            .filter { it.length >= 32 }
        val isCertPinned = normalizedPinnedList.isNotEmpty()

        val isSignatureValid = when {
            isDebugBuild -> true
            !isCertPinned -> normalizedActual.isNotBlank()
            else -> normalizedActual.isNotBlank() && normalizedActual in normalizedPinnedList
        }

        val isDebuggerSafe = isDebugBuild || !isDebuggerConnected

        val isTrusted = isPackageValid && isSignatureValid && isDebuggerSafe
        val reasonHindi = when {
            !isPackageValid ->
                "असुरक्षित APK पहचाना गया (पैकेज नाम बदल दिया गया है) — Admin Panel लॉक।"
            !isSignatureValid ->
                "APK सिग्नेचर मिलान नहीं हुआ — संशोधित या क्लोन APK पर Admin Panel लॉक।"
            !isDebuggerSafe ->
                "सक्रिय डीबगर पहचाना गया — सुरक्षा के लिए Admin Panel लॉक।"
            isCertPinned ->
                "पूर्ण सुरक्षा चालू ✓ (Server Rule + Package Lock + Release Cert Pin)"
            isDebugBuild ->
                "डिबग प्रीव्यू सक्रिय ✓ (रिलीज़ से पहले नीचे दिया SHA-256 पिन करें)"
            else ->
                "Server Rule + Package Lock सक्रिय ✓ (अतिरिक्त लॉक के लिए SHA-256 पिन जोड़ें)"
        }

        return AdminIntegrityReport(
            isTrusted = isTrusted,
            packageName = actualPackageName,
            expectedPackageName = EXPECTED_PACKAGE_NAME,
            certSha256 = formatColonHex(normalizedActual),
            isPackageValid = isPackageValid,
            isSignatureValid = isSignatureValid,
            isDebuggerSafe = isDebuggerSafe,
            isCertPinned = isCertPinned,
            isDebugBuild = isDebugBuild,
            reasonHindi = reasonHindi
        )
    }

    fun normalizeHex(raw: String): String =
        raw.filter { it.isLetterOrDigit() }.uppercase()

    fun formatColonHex(normalized: String): String {
        if (normalized.isBlank()) return ""
        return normalized.chunked(2).joinToString(":")
    }

    @Suppress("DEPRECATION")
    private fun readSigningCertSha256(context: Context): String {
        return runCatching {
            val pm = context.packageManager
            val pkgName = context.packageName
            val certBytes: ByteArray? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(pkgName, PackageManager.GET_SIGNING_CERTIFICATES)
                val signingInfo = info.signingInfo ?: return ""
                val sigs = if (signingInfo.hasMultipleSigners()) {
                    signingInfo.apkContentsSigners
                } else {
                    signingInfo.signingCertificateHistory
                }
                sigs?.firstOrNull()?.toByteArray()
            } else {
                val info = pm.getPackageInfo(pkgName, PackageManager.GET_SIGNATURES)
                info.signatures?.firstOrNull()?.toByteArray()
            }
            if (certBytes == null || certBytes.isEmpty()) return ""
            val digest = MessageDigest.getInstance("SHA-256").digest(certBytes)
            digest.joinToString(":") { byte -> "%02X".format(byte) }
        }.getOrDefault("")
    }
}
