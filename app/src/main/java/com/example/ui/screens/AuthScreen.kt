package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.credentials.CredentialManager
import com.example.auth.attemptAutoSignIn
import com.example.auth.mapFirebaseAuthErrorMessage
import com.example.auth.onGoogleSignInClicked
import com.example.auth.registerUserWithEmailPassword
import com.example.auth.signInWithEmailPassword
import kotlinx.coroutines.launch

data class RegistrationProfileDraft(
    val displayName: String = "",
    val shopName: String = "",
    val phoneNumber: String = "",
    val address: String = ""
) {
    fun hasAnyField(): Boolean {
        return displayName.isNotBlank() ||
            shopName.isNotBlank() ||
            phoneNumber.isNotBlank() ||
            address.isNotBlank()
    }
}

private const val MIN_PHONE_DIGITS = 10
private const val MAX_PHONE_DIGITS = 15
private const val MIN_PASSWORD_LENGTH = 8
private const val MAX_PASSWORD_LENGTH = 32

@Composable
fun AuthScreen(
    onAuthSuccess: (RegistrationProfileDraft) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    var isCheckingSession by remember { mutableStateOf(true) }
    var isSubmitting by remember { mutableStateOf(false) }
    var isGoogleSigningIn by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    // Register inputs
    var isRegisterMode by rememberSaveable { mutableStateOf(true) }
    var registerName by rememberSaveable { mutableStateOf("") }
    var registerPhone by rememberSaveable { mutableStateOf("") }
    var registerEmail by rememberSaveable { mutableStateOf("") }
    var registerPassword by rememberSaveable { mutableStateOf("") }
    var registerConfirmPassword by rememberSaveable { mutableStateOf("") }
    var isRegisterPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var isRegisterConfirmVisible by rememberSaveable { mutableStateOf(false) }

    // Login inputs
    var loginEmail by rememberSaveable { mutableStateOf("") }
    var loginPassword by rememberSaveable { mutableStateOf("") }
    var isLoginPasswordVisible by rememberSaveable { mutableStateOf(false) }

    // Forgot password modal state
    var showForgotPasswordDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingSession = false
                onAuthSuccess(RegistrationProfileDraft())
            },
            onUnauthenticated = {
                isCheckingSession = false
            },
            scope = scope
        )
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
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFFFDE68A), Color(0xFFF59E0B))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = "UtsavBhasha Studio Logo",
                    tint = Color(0xFF5A0D18),
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "UtsavBhasha Studio",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFFFF8EB),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "27 भाषाओं में पोस्टर, बधाई कार्ड व ब्रांडिंग स्टूडियो",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFFDE68A),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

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
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SegmentedButton(
                            selected = isRegisterMode,
                            onClick = {
                                isRegisterMode = true
                                errorMessage = null
                                successMessage = null
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            modifier = Modifier.testTag("auth_mode_register_tab")
                        ) {
                            Text(
                                text = "नया रजिस्टर",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        SegmentedButton(
                            selected = !isRegisterMode,
                            onClick = {
                                isRegisterMode = false
                                errorMessage = null
                                successMessage = null
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            modifier = Modifier.testTag("auth_mode_login_tab")
                        ) {
                            Text(
                                text = "लॉगिन",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Text(
                        text = if (isRegisterMode) {
                            "अकाउंट बनाएं (Email Verification)"
                        } else {
                            "अपने अकाउंट में लॉगिन करें"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = if (isRegisterMode) {
                            "अपना नाम, मोबाइल नंबर, ईमेल ID और पासवर्ड भरें। केवल आपकी ईमेल ID वेरीफाई होगी।"
                        } else {
                            "अपनी रजिस्टर्ड ईमेल आईडी और पासवर्ड डालकर लॉगिन करें।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (isRegisterMode) {
                        // 1. Full Name
                        OutlinedTextField(
                            value = registerName,
                            onValueChange = {
                                registerName = it.take(50)
                                errorMessage = null
                                successMessage = null
                            },
                            label = { Text("आपका पूरा नाम") },
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null)
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_register_name_input")
                        )

                        // 2. Mobile Number
                        OutlinedTextField(
                            value = registerPhone,
                            onValueChange = { input ->
                                val hasPlus = input.startsWith("+")
                                val digits = input.filter { it.isDigit() }.take(MAX_PHONE_DIGITS)
                                registerPhone = if (hasPlus) "+$digits" else digits
                                errorMessage = null
                                successMessage = null
                            },
                            label = { Text("आपका मोबाइल नंबर") },
                            supportingText = { Text("न्यूनतम $MIN_PHONE_DIGITS और अधिकतम $MAX_PHONE_DIGITS अंक") },
                            leadingIcon = {
                                Icon(Icons.Default.Phone, contentDescription = null)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_register_phone_input")
                        )

                        // 3. Email ID (for verification)
                        OutlinedTextField(
                            value = registerEmail,
                            onValueChange = {
                                registerEmail = it.trim()
                                errorMessage = null
                                successMessage = null
                            },
                            label = { Text("आपकी ईमेल ID (वेरिफिकेशन के लिए)") },
                            leadingIcon = {
                                Icon(Icons.Default.Email, contentDescription = null)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_register_email_input")
                        )

                        // 4. Password
                        OutlinedTextField(
                            value = registerPassword,
                            onValueChange = {
                                registerPassword = it.take(MAX_PASSWORD_LENGTH)
                                errorMessage = null
                                successMessage = null
                            },
                            label = { Text("पासवर्ड ($MIN_PASSWORD_LENGTH से $MAX_PASSWORD_LENGTH अक्षर)") },
                            supportingText = { Text("न्यूनतम $MIN_PASSWORD_LENGTH और अधिकतम $MAX_PASSWORD_LENGTH अक्षर") },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null)
                            },
                            trailingIcon = {
                                IconButton(onClick = { isRegisterPasswordVisible = !isRegisterPasswordVisible }) {
                                    Icon(
                                        imageVector = if (isRegisterPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (isRegisterPasswordVisible) "Hide password" else "Show password"
                                    )
                                }
                            },
                            visualTransformation = if (isRegisterPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_register_password_input")
                        )

                        // 5. Confirm Password
                        OutlinedTextField(
                            value = registerConfirmPassword,
                            onValueChange = {
                                registerConfirmPassword = it.take(MAX_PASSWORD_LENGTH)
                                errorMessage = null
                                successMessage = null
                            },
                            label = { Text("कन्फर्म पासवर्ड") },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null)
                            },
                            trailingIcon = {
                                IconButton(onClick = { isRegisterConfirmVisible = !isRegisterConfirmVisible }) {
                                    Icon(
                                        imageVector = if (isRegisterConfirmVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (isRegisterConfirmVisible) "Hide confirm password" else "Show confirm password"
                                    )
                                }
                            },
                            visualTransformation = if (isRegisterConfirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_register_confirm_password_input")
                        )
                    } else {
                        // Login Mode inputs
                        OutlinedTextField(
                            value = loginEmail,
                            onValueChange = {
                                loginEmail = it.trim()
                                errorMessage = null
                                successMessage = null
                            },
                            label = { Text("आपकी ईमेल ID") },
                            leadingIcon = {
                                Icon(Icons.Default.Email, contentDescription = null)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_login_email_input")
                        )

                        OutlinedTextField(
                            value = loginPassword,
                            onValueChange = {
                                loginPassword = it.take(MAX_PASSWORD_LENGTH)
                                errorMessage = null
                                successMessage = null
                            },
                            label = { Text("पासवर्ड") },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null)
                            },
                            trailingIcon = {
                                IconButton(onClick = { isLoginPasswordVisible = !isLoginPasswordVisible }) {
                                    Icon(
                                        imageVector = if (isLoginPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (isLoginPasswordVisible) "Hide password" else "Show password"
                                    )
                                }
                            },
                            visualTransformation = if (isLoginPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_login_password_input")
                        )

                        TextButton(
                            onClick = {
                                errorMessage = null
                                successMessage = null
                                showForgotPasswordDialog = true
                            },
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("auth_forgot_password_button")
                        ) {
                            Text(
                                text = "पासवर्ड भूल गए? ईमेल से रीसेट करें",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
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

                    if (!successMessage.isNullOrBlank()) {
                        Surface(
                            color = Color(0xFFECFDF5),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF10B981)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = successMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF065F46),
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Main Submit Button (Register or Login)
                    Button(
                        onClick = {
                            errorMessage = null
                            successMessage = null
                            if (isRegisterMode) {
                                val cleanName = registerName.trim()
                                val cleanPhone = registerPhone.trim()
                                val cleanEmail = registerEmail.trim()

                                val phoneDigits = cleanPhone.count { it.isDigit() }
                                if (cleanName.isBlank()) {
                                    errorMessage = "कृपया अपना पूरा नाम दर्ज करें।"
                                    return@Button
                                }
                                if (phoneDigits < MIN_PHONE_DIGITS) {
                                    errorMessage = "कृपया कम से कम $MIN_PHONE_DIGITS अंकों का वैध मोबाइल नंबर दर्ज करें।"
                                    return@Button
                                }
                                if (phoneDigits > MAX_PHONE_DIGITS) {
                                    errorMessage = "मोबाइल नंबर अधिकतम $MAX_PHONE_DIGITS अंकों का हो सकता है।"
                                    return@Button
                                }
                                if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                                    errorMessage = "कृपया सही ईमेल आईडी दर्ज करें (उदा: rahul@gmail.com)।"
                                    return@Button
                                }
                                if (registerPassword.length < MIN_PASSWORD_LENGTH) {
                                    errorMessage = "पासवर्ड कम से कम $MIN_PASSWORD_LENGTH अक्षरों का होना चाहिए।"
                                    return@Button
                                }
                                if (registerPassword.length > MAX_PASSWORD_LENGTH) {
                                    errorMessage = "पासवर्ड अधिकतम $MAX_PASSWORD_LENGTH अक्षरों का हो सकता है।"
                                    return@Button
                                }
                                if (registerPassword != registerConfirmPassword) {
                                    errorMessage = "पासवर्ड और कन्फर्म पासवर्ड मेल नहीं खा रहे हैं।"
                                    return@Button
                                }

                                scope.launch {
                                    isSubmitting = true
                                    val result = registerUserWithEmailPassword(
                                        name = cleanName,
                                        phone = cleanPhone,
                                        email = cleanEmail,
                                        password = registerPassword
                                    )
                                    isSubmitting = false
                                    result.fold(
                                        onSuccess = {
                                            onAuthSuccess(
                                                RegistrationProfileDraft(
                                                    displayName = cleanName,
                                                    phoneNumber = cleanPhone
                                                )
                                            )
                                        },
                                        onFailure = { err ->
                                            errorMessage = mapFirebaseAuthErrorMessage(
                                                err,
                                                "रजिस्ट्रेशन में समस्या आई। कृपया पुनः प्रयास करें।"
                                            )
                                        }
                                    )
                                }
                            } else {
                                // Login Mode
                                val cleanEmail = loginEmail.trim()
                                if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                                    errorMessage = "कृपया वैध ईमेल आईडी दर्ज करें।"
                                    return@Button
                                }
                                if (loginPassword.isBlank()) {
                                    errorMessage = "कृपया पासवर्ड दर्ज करें।"
                                    return@Button
                                }

                                scope.launch {
                                    isSubmitting = true
                                    val result = signInWithEmailPassword(cleanEmail, loginPassword)
                                    isSubmitting = false
                                    result.fold(
                                        onSuccess = { user ->
                                            onAuthSuccess(
                                                RegistrationProfileDraft(
                                                    displayName = user.displayName.orEmpty()
                                                )
                                            )
                                        },
                                        onFailure = { err ->
                                            errorMessage = mapFirebaseAuthErrorMessage(
                                                err,
                                                "लॉगिन विफल रहा। कृपया पुनः प्रयास करें।"
                                            )
                                        }
                                    )
                                }
                            }
                        },
                        enabled = !isSubmitting && !isGoogleSigningIn,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF991B1B),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("auth_submit_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (isRegisterMode) Icons.Default.MarkEmailRead else Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isRegisterMode) {
                                    "रजिस्टर करें और ईमेल वेरीफाई करें"
                                } else {
                                    "पासवर्ड से लॉगिन करें"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Divider
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f))
                        Text(
                            text = "या",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f))
                    }

                    // Google Sign-In 1-Tap Option
                    OutlinedButton(
                        onClick = {
                            errorMessage = null
                            successMessage = null
                            isGoogleSigningIn = true
                            val capturedDraft = if (isRegisterMode) {
                                RegistrationProfileDraft(
                                    displayName = registerName.trim(),
                                    phoneNumber = registerPhone.trim()
                                )
                            } else {
                                RegistrationProfileDraft()
                            }
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isGoogleSigningIn = false
                                    onAuthSuccess(capturedDraft)
                                },
                                onAuthError = { msg ->
                                    isGoogleSigningIn = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isGoogleSigningIn = false
                                    errorMessage = "Google चयन रद्द किया गया।"
                                }
                            )
                        },
                        enabled = !isSubmitting && !isGoogleSigningIn,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isGoogleSigningIn) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Google से 1-टैप में बिना पासवर्ड लॉगिन करें",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showForgotPasswordDialog) {
        ForgotPasswordResetDialog(
            initialEmail = loginEmail.ifBlank { registerEmail },
            minPasswordLength = MIN_PASSWORD_LENGTH,
            maxPasswordLength = MAX_PASSWORD_LENGTH,
            onPasswordResetCompleted = { verifiedEmail ->
                showForgotPasswordDialog = false
                isRegisterMode = false
                if (verifiedEmail.isNotBlank()) {
                    loginEmail = verifiedEmail
                }
                loginPassword = ""
                errorMessage = null
                successMessage = "पासवर्ड रीसेट प्रक्रिया पूरी हो गई है। अब अपने नए पासवर्ड से लॉगिन करें।"
            },
            onDismiss = { showForgotPasswordDialog = false }
        )
    }
}

