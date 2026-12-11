package com.example.ui.screens

import android.content.Intent
import android.util.Patterns
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.auth.confirmResetPassword
import com.example.auth.mapFirebaseAuthErrorMessage
import com.example.auth.reloadAndCheckEmailVerified
import com.example.auth.resendEmailVerification
import com.example.auth.sendPasswordReset
import com.example.auth.updatePasswordWithVerification
import com.example.auth.verifyResetCode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val RESEND_COOLDOWN_SECONDS = 60

private fun formatCountdownSeconds(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
}

private enum class ForgotPasswordStep {
    ENTER_EMAIL,
    LINK_SENT,
    IN_APP_RESET,
    RESET_DONE
}

@Composable
fun EmailVerificationPendingScreen(
    email: String,
    displayName: String,
    initialCooldownSeconds: Int = RESEND_COOLDOWN_SECONDS,
    onVerifiedContinue: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var isChecking by remember { mutableStateOf(false) }
    var isResending by remember { mutableStateOf(false) }
    var resendCooldownSeconds by rememberSaveable {
        mutableIntStateOf(initialCooldownSeconds.coerceIn(0, RESEND_COOLDOWN_SECONDS))
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(resendCooldownSeconds) {
        if (resendCooldownSeconds > 0) {
            delay(1000L)
            resendCooldownSeconds -= 1
        }
    }

    // Automatically re-check verification status when returning from the email app/browser
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && !isChecking) {
                scope.launch {
                    val result = reloadAndCheckEmailVerified()
                    if (result.getOrNull() == true) {
                        onVerifiedContinue()
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4B0A16),
                        Color(0xFF7B1626),
                        Color(0xFF2B0B12)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFFFDE68A), Color(0xFFF59E0B))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MarkEmailRead,
                    contentDescription = "Email Verification",
                    tint = Color(0xFF5A0D18),
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "✉️ अपना ईमेल वेरीफाई करें",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (displayName.isNotBlank()) {
                        Text(
                            text = "नमस्ते, $displayName!",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Surface(
                        color = Color(0xFFECFDF5),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "वेरिफिकेशन ईमेल भेजा गया:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF047857)
                                )
                                Surface(
                                    color = Color(0xFFFEF3C7),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "वेरिफिकेशन बाकी",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF92400E),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = email.ifBlank { "आपकी रजिस्टर्ड ईमेल ID" },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF065F46)
                            )
                        }
                    }

                    // Clear 3-step instructions card
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("verify_email_instructions_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "ईमेल वेरीफाई करने के 3 आसान चरण:",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            VerificationInstructionStep(
                                stepNumber = "1",
                                title = "ईमेल इनबॉक्स (या Spam / Promotions) खोलें",
                                subtitle = "अपने Gmail / ईमेल ऐप में UtsavBhasha से आया वेरिफिकेशन संदेश ढूँढें।"
                            )
                            VerificationInstructionStep(
                                stepNumber = "2",
                                title = "नीले वेरिफिकेशन लिंक पर क्लिक करें",
                                subtitle = "लिंक खुलने पर ब्राउज़र में 'Your email has been verified' दिखने तक प्रतीक्षा करें।"
                            )
                            VerificationInstructionStep(
                                stepNumber = "3",
                                title = "ऐप पर वापस आकर कन्फर्म करें",
                                subtitle = "वापस आते ही यह स्क्रीन अपने-आप आगे बढ़ जाएगी या नीचे हरा बटन दबाएं।"
                            )
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (!infoMessage.isNullOrBlank()) {
                        Surface(
                            color = Color(0xFFECFDF5),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF10B981)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = infoMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF065F46),
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            errorMessage = null
                            infoMessage = null
                            scope.launch {
                                isChecking = true
                                val result = reloadAndCheckEmailVerified()
                                isChecking = false
                                result.fold(
                                    onSuccess = { verified ->
                                        if (verified) {
                                            onVerifiedContinue()
                                        } else {
                                            errorMessage = "अभी तक ईमेल वेरिफाई नहीं हुआ है। कृपया ईमेल में आए लिंक पर क्लिक करने के बाद पुनः जाँचें।"
                                        }
                                    },
                                    onFailure = { err ->
                                        errorMessage = mapFirebaseAuthErrorMessage(
                                            err,
                                            "वेरिफिकेशन स्थिति जांचने में समस्या आई। कृपया पुनः प्रयास करें।"
                                        )
                                    }
                                )
                            }
                        },
                        enabled = !isChecking && !isResending,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF15803D),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("verify_email_check_button")
                    ) {
                        if (isChecking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "मैंने ईमेल वेरीफाई कर लिया ✓",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Resend countdown banner when cooldown active
                    if (resendCooldownSeconds > 0) {
                        Surface(
                            color = Color(0xFFFFFBEB),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("verify_email_countdown_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Timer,
                                            contentDescription = null,
                                            tint = Color(0xFFB45309),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "दोबारा भेजने का टाइमर चालू है",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF92400E)
                                        )
                                    }
                                    Text(
                                        text = formatCountdownSeconds(resendCooldownSeconds),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFB45309)
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { resendCooldownSeconds / RESEND_COOLDOWN_SECONDS.toFloat() },
                                    color = Color(0xFFD97706),
                                    trackColor = Color(0xFFFDE68A),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            errorMessage = null
                            infoMessage = null
                            scope.launch {
                                isResending = true
                                val result = resendEmailVerification()
                                isResending = false
                                result.fold(
                                    onSuccess = {
                                        resendCooldownSeconds = RESEND_COOLDOWN_SECONDS
                                        infoMessage = "नया वेरिफिकेशन ईमेल $email पर भेज दिया गया है। कृपया इनबॉक्स या Spam चेक करें।"
                                    },
                                    onFailure = { err ->
                                        val mapped = mapFirebaseAuthErrorMessage(
                                            err,
                                            "वेरिफिकेशन ईमेल दोबारा भेजने में समस्या आई।"
                                        )
                                        if (mapped.contains("कुछ मिनट", ignoreCase = true) ||
                                            err.localizedMessage.orEmpty().contains("too-many-requests", ignoreCase = true)
                                        ) {
                                            resendCooldownSeconds = RESEND_COOLDOWN_SECONDS
                                        }
                                        errorMessage = mapped
                                    }
                                )
                            }
                        },
                        enabled = !isChecking && !isResending && resendCooldownSeconds == 0,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("verify_email_resend_button")
                    ) {
                        if (isResending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (resendCooldownSeconds > 0) Icons.Default.Timer else Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (resendCooldownSeconds > 0) {
                                    "दोबारा ईमेल भेजें (${formatCountdownSeconds(resendCooldownSeconds)})"
                                } else {
                                    "दोबारा वेरिफिकेशन ईमेल भेजें"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                val opened = runCatching {
                                    val emailIntent = Intent(Intent.ACTION_MAIN).apply {
                                        addCategory(Intent.CATEGORY_APP_EMAIL)
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(emailIntent)
                                }.isSuccess
                                if (!opened) {
                                    infoMessage = "कृपया अपने फोन में Gmail या Email ऐप खोलें और $email का इनबॉक्स चेक करें।"
                                }
                            },
                            modifier = Modifier.testTag("verify_email_open_mail_app_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ईमेल ऐप खोलें")
                        }

                        TextButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("verify_email_signout_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ईमेल बदलें")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerificationInstructionStep(
    stepNumber: String,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = CircleShape,
            modifier = Modifier.size(22.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stepNumber,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ForgotPasswordResetDialog(
    initialEmail: String,
    minPasswordLength: Int = 8,
    maxPasswordLength: Int = 32,
    onPasswordResetCompleted: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var step by rememberSaveable { mutableStateOf(ForgotPasswordStep.ENTER_EMAIL) }
    var emailInput by rememberSaveable { mutableStateOf(initialEmail.trim()) }
    var resetCodeOrLink by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var isNewPassVisible by rememberSaveable { mutableStateOf(false) }
    var isConfirmPassVisible by rememberSaveable { mutableStateOf(false) }
    var verifiedAccountEmail by rememberSaveable { mutableStateOf(initialEmail.trim()) }
    var isLoading by remember { mutableStateOf(false) }
    var resendCooldownSeconds by rememberSaveable { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(resendCooldownSeconds) {
        if (resendCooldownSeconds > 0) {
            delay(1000L)
            resendCooldownSeconds -= 1
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        icon = {
            Icon(
                imageVector = when (step) {
                    ForgotPasswordStep.RESET_DONE -> Icons.Default.CheckCircle
                    ForgotPasswordStep.LINK_SENT -> Icons.Default.MarkEmailRead
                    else -> Icons.Default.LockReset
                },
                contentDescription = null,
                tint = if (step == ForgotPasswordStep.RESET_DONE || step == ForgotPasswordStep.LINK_SENT) {
                    Color(0xFF15803D)
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.size(40.dp)
            )
        },
        title = {
            Text(
                text = when (step) {
                    ForgotPasswordStep.ENTER_EMAIL -> "पासवर्ड भूल गए? रीसेट करें"
                    ForgotPasswordStep.LINK_SENT -> "✉️ रीसेट ईमेल भेजा गया!"
                    ForgotPasswordStep.IN_APP_RESET -> "नया पासवर्ड सेट करें"
                    ForgotPasswordStep.RESET_DONE -> "🎉 पासवर्ड बदल गया!"
                },
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (step) {
                    ForgotPasswordStep.ENTER_EMAIL -> {
                        Text(
                            text = "अपनी रजिस्टर्ड ईमेल ID दर्ज करें। पासवर्ड रीसेट करने से पहले आपकी ईमेल ID पर वेरिफिकेशन व रीसेट लिंक भेजा जाएगा।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it.trim() },
                            label = { Text("आपकी रजिस्टर्ड ईमेल ID") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forgot_password_email_input")
                        )
                        TextButton(
                            onClick = {
                                errorMessage = null
                                infoMessage = null
                                step = ForgotPasswordStep.IN_APP_RESET
                            },
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("forgot_password_have_code_button")
                        ) {
                            Text("पहले से रीसेट लिंक/कोड है? यहाँ डालें")
                        }
                    }

                    ForgotPasswordStep.LINK_SENT -> {
                        Surface(
                            color = Color(0xFFECFDF5),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "ईमेल: $emailInput",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF065F46)
                                )
                                Text(
                                    text = "ईमेल पर पासवर्ड रीसेट व वेरिफिकेशन लिंक भेज दिया गया है।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF047857)
                                )
                            }
                        }

                        Text(
                            text = "1. अपने ईमेल इनबॉक्स (या Spam फ़ोल्डर) में आए लिंक पर क्लिक करके नया पासवर्ड ($minPasswordLength से $maxPasswordLength अक्षर) सेट करें।\n2. या ईमेल में मिले रीसेट लिंक/कोड को कॉपी करके नीचे ऐप के अंदर नया पासवर्ड सेट करें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedButton(
                            onClick = {
                                errorMessage = null
                                infoMessage = null
                                step = ForgotPasswordStep.IN_APP_RESET
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forgot_password_open_inapp_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ईमेल लिंक / कोड से यहीं पासवर्ड सेट करें")
                        }

                        TextButton(
                            onClick = {
                                errorMessage = null
                                infoMessage = null
                                scope.launch {
                                    isLoading = true
                                    sendPasswordReset(emailInput).fold(
                                        onSuccess = {
                                            isLoading = false
                                            resendCooldownSeconds = RESEND_COOLDOWN_SECONDS
                                            infoMessage = "नया रीसेट ईमेल $emailInput पर दोबारा भेज दिया गया है।"
                                        },
                                        onFailure = { err ->
                                            isLoading = false
                                            val mapped = mapFirebaseAuthErrorMessage(
                                                err,
                                                "रीसेट ईमेल दोबारा भेजने में समस्या आई।"
                                            )
                                            if (mapped.contains("कुछ मिनट", ignoreCase = true) ||
                                                err.localizedMessage.orEmpty().contains("too-many-requests", ignoreCase = true)
                                            ) {
                                                resendCooldownSeconds = RESEND_COOLDOWN_SECONDS
                                            }
                                            errorMessage = mapped
                                        }
                                    )
                                }
                            },
                            enabled = !isLoading && resendCooldownSeconds == 0,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forgot_password_resend_button")
                        ) {
                            Text(
                                text = if (resendCooldownSeconds > 0) {
                                    "दोबारा रीसेट ईमेल भेजें (${formatCountdownSeconds(resendCooldownSeconds)})"
                                } else {
                                    "दोबारा रीसेट ईमेल भेजें"
                                }
                            )
                        }
                    }

                    ForgotPasswordStep.IN_APP_RESET -> {
                        Text(
                            text = "ईमेल में मिला रीसेट लिंक (या oobCode) पेस्ट करें और अपना नया पासवर्ड बनाएं।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = resetCodeOrLink,
                            onValueChange = { resetCodeOrLink = it },
                            label = { Text("ईमेल रीसेट लिंक या कोड") },
                            supportingText = { Text("ईमेल से कॉपी किया हुआ पूरा लिंक या कोड पेस्ट करें") },
                            leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forgot_password_code_input")
                        )

                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it.take(maxPasswordLength) },
                            label = { Text("नया पासवर्ड ($minPasswordLength से $maxPasswordLength अक्षर)") },
                            supportingText = { Text("न्यूनतम $minPasswordLength और अधिकतम $maxPasswordLength अक्षर") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { isNewPassVisible = !isNewPassVisible }) {
                                    Icon(
                                        imageVector = if (isNewPassVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (isNewPassVisible) "Hide password" else "Show password"
                                    )
                                }
                            },
                            visualTransformation = if (isNewPassVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forgot_password_new_pass_input")
                        )

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it.take(maxPasswordLength) },
                            label = { Text("कन्फर्म नया पासवर्ड") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { isConfirmPassVisible = !isConfirmPassVisible }) {
                                    Icon(
                                        imageVector = if (isConfirmPassVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (isConfirmPassVisible) "Hide password" else "Show password"
                                    )
                                }
                            },
                            visualTransformation = if (isConfirmPassVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forgot_password_confirm_pass_input")
                        )
                    }

                    ForgotPasswordStep.RESET_DONE -> {
                        Surface(
                            color = Color(0xFFECFDF5),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "आपका पासवर्ड सफलतापूर्वक अपडेट हो गया है!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF065F46)
                                )
                                if (verifiedAccountEmail.isNotBlank()) {
                                    Text(
                                        text = "वेरिफाइड ईमेल: $verifiedAccountEmail",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF047857)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "अब आप अपने नए पासवर्ड से लॉगिन कर सकते हैं।",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (!infoMessage.isNullOrBlank()) {
                    Surface(
                        color = Color(0xFFECFDF5),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF10B981)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = infoMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF065F46),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            when (step) {
                ForgotPasswordStep.ENTER_EMAIL -> {
                    Button(
                        onClick = {
                            errorMessage = null
                            infoMessage = null
                            val cleanEmail = emailInput.trim()
                            if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                                errorMessage = "कृपया सही ईमेल ID दर्ज करें।"
                                return@Button
                            }
                            scope.launch {
                                isLoading = true
                                sendPasswordReset(cleanEmail).fold(
                                    onSuccess = {
                                        isLoading = false
                                        verifiedAccountEmail = cleanEmail
                                        resendCooldownSeconds = RESEND_COOLDOWN_SECONDS
                                        step = ForgotPasswordStep.LINK_SENT
                                    },
                                    onFailure = { err ->
                                        isLoading = false
                                        errorMessage = mapFirebaseAuthErrorMessage(
                                            err,
                                            "पासवर्ड रीसेट ईमेल भेजने में समस्या आई।"
                                        )
                                    }
                                )
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier.testTag("forgot_password_send_link_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("रीसेट ईमेल भेजें", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                ForgotPasswordStep.LINK_SENT -> {
                    Button(
                        onClick = { onPasswordResetCompleted(emailInput.trim()) },
                        modifier = Modifier.testTag("forgot_password_back_to_login_button")
                    ) {
                        Text("लॉगिन पर जाएं ✓", fontWeight = FontWeight.Bold)
                    }
                }

                ForgotPasswordStep.IN_APP_RESET -> {
                    Button(
                        onClick = {
                            errorMessage = null
                            infoMessage = null
                            if (resetCodeOrLink.trim().isBlank()) {
                                errorMessage = "कृपया ईमेल में मिला रीसेट लिंक या कोड पेस्ट करें।"
                                return@Button
                            }
                            if (newPassword.length < minPasswordLength) {
                                errorMessage = "नया पासवर्ड कम से कम $minPasswordLength अक्षरों का होना चाहिए।"
                                return@Button
                            }
                            if (newPassword.length > maxPasswordLength) {
                                errorMessage = "नया पासवर्ड अधिकतम $maxPasswordLength अक्षरों का हो सकता है।"
                                return@Button
                            }
                            if (newPassword != confirmPassword) {
                                errorMessage = "नया पासवर्ड और कन्फर्म पासवर्ड मेल नहीं खा रहे हैं।"
                                return@Button
                            }
                            scope.launch {
                                isLoading = true
                                val verifyResult = verifyResetCode(resetCodeOrLink)
                                verifyResult.fold(
                                    onSuccess = { verifiedEmail ->
                                        verifiedAccountEmail = verifiedEmail
                                        confirmResetPassword(resetCodeOrLink, newPassword).fold(
                                            onSuccess = {
                                                isLoading = false
                                                step = ForgotPasswordStep.RESET_DONE
                                            },
                                            onFailure = { err ->
                                                isLoading = false
                                                errorMessage = mapFirebaseAuthErrorMessage(
                                                    err,
                                                    "नया पासवर्ड सेव करने में समस्या आई।"
                                                )
                                            }
                                        )
                                    },
                                    onFailure = { err ->
                                        isLoading = false
                                        errorMessage = mapFirebaseAuthErrorMessage(
                                            err,
                                            "यह रीसेट कोड या लिंक अमान्य या एक्सपायर हो चुका है।"
                                        )
                                    }
                                )
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier.testTag("forgot_password_confirm_reset_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("नया पासवर्ड सेव करें ✓", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                ForgotPasswordStep.RESET_DONE -> {
                    Button(
                        onClick = { onPasswordResetCompleted(verifiedAccountEmail) },
                        modifier = Modifier.testTag("forgot_password_done_login_button")
                    ) {
                        Text("नए पासवर्ड से लॉगिन करें ✓", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        dismissButton = {
            if (step != ForgotPasswordStep.RESET_DONE) {
                TextButton(
                    onClick = {
                        when (step) {
                            ForgotPasswordStep.IN_APP_RESET -> {
                                errorMessage = null
                                step = if (emailInput.isNotBlank()) ForgotPasswordStep.LINK_SENT else ForgotPasswordStep.ENTER_EMAIL
                            }
                            else -> onDismiss()
                        }
                    },
                    enabled = !isLoading
                ) {
                    Text(if (step == ForgotPasswordStep.IN_APP_RESET) "पीछे" else "बंद करें")
                }
            }
        }
    )
}

@Composable
fun ChangeOrResetPasswordDialog(
    userEmail: String,
    isEmailVerified: Boolean,
    minPasswordLength: Int = 8,
    maxPasswordLength: Int = 32,
    onSuccessMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var currentPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var showCurrent by rememberSaveable { mutableStateOf(false) }
    var showNew by rememberSaveable { mutableStateOf(false) }
    var showConfirm by rememberSaveable { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        icon = {
            Icon(
                imageVector = Icons.Default.LockReset,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = "पासवर्ड बदलें / रीसेट करें",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = if (isEmailVerified) Color(0xFFECFDF5) else Color(0xFFFFFBEB),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isEmailVerified) Color(0xFF10B981) else Color(0xFFF59E0B)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isEmailVerified) {
                            "✓ वेरिफाइड ईमेल: $userEmail"
                        } else {
                            "⚠️ ईमेल वेरिफाई नहीं है: $userEmail"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isEmailVerified) Color(0xFF065F46) else Color(0xFF92400E),
                        modifier = Modifier.padding(10.dp)
                    )
                }

                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it.take(maxPasswordLength) },
                    label = { Text("वर्तमान पासवर्ड") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showCurrent = !showCurrent }) {
                            Icon(
                                imageVector = if (showCurrent) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    visualTransformation = if (showCurrent) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it.take(maxPasswordLength) },
                    label = { Text("नया पासवर्ड ($minPasswordLength से $maxPasswordLength अक्षर)") },
                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showNew = !showNew }) {
                            Icon(
                                imageVector = if (showNew) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    visualTransformation = if (showNew) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it.take(maxPasswordLength) },
                    label = { Text("कन्फर्म नया पासवर्ड") },
                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showConfirm = !showConfirm }) {
                            Icon(
                                imageVector = if (showConfirm) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider()

                TextButton(
                    onClick = {
                        errorMessage = null
                        infoMessage = null
                        if (userEmail.isBlank()) {
                            errorMessage = "अकाउंट ईमेल उपलब्ध नहीं है।"
                            return@TextButton
                        }
                        scope.launch {
                            isLoading = true
                            sendPasswordReset(userEmail).fold(
                                onSuccess = {
                                    isLoading = false
                                    infoMessage = "पासवर्ड रीसेट लिंक $userEmail पर भेज दिया गया है। इनबॉक्स चेक करें।"
                                },
                                onFailure = { err ->
                                    isLoading = false
                                    errorMessage = mapFirebaseAuthErrorMessage(
                                        err,
                                        "रीसेट लिंक भेजने में समस्या आई।"
                                    )
                                }
                            )
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("वर्तमान पासवर्ड भूल गए? ईमेल पर रीसेट लिंक भेजें")
                }

                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (!infoMessage.isNullOrBlank()) {
                    Surface(
                        color = Color(0xFFECFDF5),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF10B981)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = infoMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF065F46),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    errorMessage = null
                    infoMessage = null
                    if (currentPassword.isBlank()) {
                        errorMessage = "कृपया वर्तमान पासवर्ड दर्ज करें।"
                        return@Button
                    }
                    if (newPassword.length < minPasswordLength) {
                        errorMessage = "नया पासवर्ड कम से कम $minPasswordLength अक्षरों का होना चाहिए।"
                        return@Button
                    }
                    if (newPassword.length > maxPasswordLength) {
                        errorMessage = "नया पासवर्ड अधिकतम $maxPasswordLength अक्षरों का हो सकता है।"
                        return@Button
                    }
                    if (newPassword != confirmPassword) {
                        errorMessage = "नया पासवर्ड और कन्फर्म पासवर्ड मेल नहीं खा रहे हैं।"
                        return@Button
                    }
                    scope.launch {
                        isLoading = true
                        updatePasswordWithVerification(currentPassword, newPassword).fold(
                            onSuccess = {
                                isLoading = false
                                onSuccessMessage("पासवर्ड सफलतापूर्वक अपडेट हो गया है ✓")
                                onDismiss()
                            },
                            onFailure = { err ->
                                isLoading = false
                                errorMessage = mapFirebaseAuthErrorMessage(
                                    err,
                                    "पासवर्ड अपडेट करने में समस्या आई।"
                                )
                            }
                        )
                    }
                },
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("पासवर्ड अपडेट करें", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("बंद करें")
            }
        }
    )
}
