package com.example.ui.screens

import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.auth.CountryDialCode
import com.example.auth.CountryPhoneCodes
import com.example.auth.attemptAutoSignIn
import com.example.auth.completePhoneOtpRegistration
import com.example.auth.isFirebaseAuthAvailable
import com.example.auth.mapFirebaseAuthErrorMessage
import com.example.auth.onGoogleSignInClicked
import com.example.auth.registerUserWithEmailPassword
import com.example.auth.reloadAndSignOutIfEmailVerified
import com.example.auth.resendEmailVerification
import com.example.auth.sendRegistrationPhoneOtp
import com.example.auth.signInWithEmailPassword
import com.example.auth.verifyEmailVerificationCodeInApp
import com.example.model.OperatorPricingPolicy
import com.example.model.PrintCommissionPolicy
import com.example.model.UserAccountRole
import com.example.ui.components.UserTypeSelectionCards
import com.google.firebase.Firebase
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class RegistrationProfileDraft(
    val displayName: String = "",
    val shopName: String = "",
    val phoneNumber: String = "",
    val address: String = "",
    val email: String = "",
    val accountRole: UserAccountRole = UserAccountRole.CUSTOMER,
    val city: String = "",
    val deviceSeats: Int = 1,
    val isRoleExplicitlyChosen: Boolean = true
) {
    fun hasAnyField(): Boolean {
        return displayName.isNotBlank() ||
            shopName.isNotBlank() ||
            phoneNumber.isNotBlank() ||
            address.isNotBlank() ||
            email.isNotBlank() ||
            city.isNotBlank() ||
            accountRole == UserAccountRole.PRINT_OPERATOR
    }
}

private const val MIN_PHONE_DIGITS = 5
private const val MAX_PHONE_DIGITS = 15
private const val MIN_PASSWORD_LENGTH = 8
private const val MAX_PASSWORD_LENGTH = 32
private const val OTP_RESEND_SECONDS = 60

private enum class RegistrationOtpMode {
    NONE,
    PHONE_SMS_OTP,
    EMAIL_CODE_FALLBACK
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    onRegistrationFlowActiveChange: (Boolean) -> Unit = {},
    onRegistrationProfileDraft: (RegistrationProfileDraft) -> Unit = {},
    onContinueWithoutLogin: (() -> Unit)? = null,
    onAuthSuccess: (RegistrationProfileDraft) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val isFirebaseReady = remember(context) { isFirebaseAuthAvailable(context) }
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    var isCheckingSession by remember { mutableStateOf(true) }
    var isSubmitting by remember { mutableStateOf(false) }
    var isGoogleSigningIn by remember { mutableStateOf(false) }
    var activeGoogleRoleId by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    // Step 1: Always explicitly ask User Type (Customer vs Print Operator / Partner) first
    var hasPickedRoleStep by rememberSaveable { mutableStateOf(false) }
    var isRegisterMode by rememberSaveable { mutableStateOf(true) }
    var selectedAccountRoleId by rememberSaveable { mutableStateOf(UserAccountRole.CUSTOMER.id) }
    val selectedAccountRole = remember(selectedAccountRoleId) {
        UserAccountRole.fromId(selectedAccountRoleId)
    }
    var registerShopName by rememberSaveable { mutableStateOf("") }
    var registerCity by rememberSaveable { mutableStateOf("") }
    var registerDeviceSeats by rememberSaveable { mutableIntStateOf(1) }
    var registerName by rememberSaveable { mutableStateOf("") }
    var selectedCountryIso by rememberSaveable { mutableStateOf(CountryPhoneCodes.defaultCountry.isoCode) }
    val selectedCountry = remember(selectedCountryIso) { CountryPhoneCodes.findByIso(selectedCountryIso) }
    var showCountryPicker by remember { mutableStateOf(false) }
    var registerPhone by rememberSaveable { mutableStateOf("") }
    var registerEmail by rememberSaveable { mutableStateOf("") }
    var registerPassword by rememberSaveable { mutableStateOf("") }
    var registerConfirmPassword by rememberSaveable { mutableStateOf("") }
    var isRegisterPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var isRegisterConfirmVisible by rememberSaveable { mutableStateOf(false) }

    // Registration OTP Verification Dialog state
    var otpMode by remember { mutableStateOf(RegistrationOtpMode.NONE) }
    var phoneVerificationId by remember { mutableStateOf<String?>(null) }
    var phoneResendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var otpInput by remember { mutableStateOf("") }
    var otpResendCountdown by remember { mutableIntStateOf(0) }
    var otpDialogError by remember { mutableStateOf<String?>(null) }
    var otpDialogInfo by remember { mutableStateOf<String?>(null) }
    var isVerifyingOtp by remember { mutableStateOf(false) }
    var isResendingOtp by remember { mutableStateOf(false) }
    var pendingName by remember { mutableStateOf("") }
    var pendingPhoneDisplay by remember { mutableStateOf("") }
    var pendingPhoneE164 by remember { mutableStateOf("") }
    var pendingEmail by remember { mutableStateOf("") }
    var pendingPassword by remember { mutableStateOf("") }
    var pendingRoleId by remember { mutableStateOf(UserAccountRole.CUSTOMER.id) }
    var pendingShopName by remember { mutableStateOf("") }
    var pendingCity by remember { mutableStateOf("") }
    var pendingDeviceSeats by remember { mutableIntStateOf(1) }

    // Login inputs
    var loginEmail by rememberSaveable { mutableStateOf("") }
    var loginPassword by rememberSaveable { mutableStateOf("") }
    var isLoginPasswordVisible by rememberSaveable { mutableStateOf(false) }

    // Forgot password modal state
    var showForgotPasswordDialog by remember { mutableStateOf(false) }

    fun finishOtpAndPromptLogin(message: String) {
        onRegistrationProfileDraft(
            RegistrationProfileDraft(
                displayName = pendingName,
                shopName = pendingShopName,
                phoneNumber = pendingPhoneDisplay,
                address = pendingCity,
                accountRole = UserAccountRole.fromId(pendingRoleId),
                city = pendingCity,
                deviceSeats = pendingDeviceSeats
            )
        )
        onRegistrationFlowActiveChange(false)
        otpMode = RegistrationOtpMode.NONE
        otpInput = ""
        otpDialogError = null
        otpDialogInfo = null
        isVerifyingOtp = false
        isResendingOtp = false
        isSubmitting = false
        hasPickedRoleStep = true
        isRegisterMode = false
        selectedAccountRoleId = pendingRoleId
        loginEmail = pendingEmail
        loginPassword = ""
        registerPassword = ""
        registerConfirmPassword = ""
        errorMessage = null
        successMessage = message
    }

    LaunchedEffect(otpMode, otpResendCountdown) {
        if (otpMode != RegistrationOtpMode.NONE && otpResendCountdown > 0) {
            delay(1000L)
            otpResendCountdown -= 1
        }
    }

    DisposableEffect(lifecycleOwner, otpMode) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME &&
                otpMode == RegistrationOtpMode.EMAIL_CODE_FALLBACK &&
                !isVerifyingOtp
            ) {
                scope.launch {
                    val verified = reloadAndSignOutIfEmailVerified().getOrNull() == true
                    if (verified) {
                        finishOtpAndPromptLogin(
                            "रजिस्ट्रेशन और वेरीफिकेशन सफल! अब कृपया लॉगिन करें।"
                        )
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { profile ->
                isCheckingSession = false
                onAuthSuccess(
                    RegistrationProfileDraft(
                        displayName = profile.displayName,
                        email = profile.email,
                        accountRole = com.example.data.FirestoreDeviceSessionManager.readLocalRole(context),
                        deviceSeats = com.example.data.FirestoreDeviceSessionManager.readLocalDeviceSeats(context),
                        isRoleExplicitlyChosen = com.example.data.FirestoreDeviceSessionManager.readHasConfirmedRole(context)
                    )
                )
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

            BackHandler(enabled = hasPickedRoleStep && otpMode == RegistrationOtpMode.NONE && !showForgotPasswordDialog && !showCountryPicker) {
                hasPickedRoleStep = false
                errorMessage = null
                successMessage = null
            }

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
                    if (!hasPickedRoleStep) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "पहले अपना यूज़र टाइप चुनें",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "यह ऐप दो तरह के यूज़र के लिए बनाया गया है — आप ग्राहक हैं या प्रिंट ऑपरेटर / पार्टनर?",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            UserTypeSelectionCards(
                                selectedRole = null,
                                onSelectRole = { pickedRole ->
                                    selectedAccountRoleId = pickedRole.id
                                    hasPickedRoleStep = true
                                    errorMessage = null
                                    successMessage = null
                                },
                                isForAuthStep = true,
                                customerTestTag = "auth_step_pick_customer",
                                operatorTestTag = "auth_step_pick_operator"
                            )
                            if (!isFirebaseReady && onContinueWithoutLogin != null) {
                                Spacer(modifier = Modifier.height(2.dp))
                                OutlinedButton(
                                    onClick = onContinueWithoutLogin,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("auth_step_continue_guest")
                                ) {
                                    Text(
                                        text = "बिना लॉगिन के स्टूडियो खोलें",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                    // Selected User Type header banner with 1-tap Change button
                    Surface(
                        color = if (selectedAccountRole == UserAccountRole.CUSTOMER) {
                            Color(0xFF991B1B).copy(alpha = 0.08f)
                        } else {
                            Color(0xFFFEF3C7).copy(alpha = 0.65f)
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.2.dp,
                            if (selectedAccountRole == UserAccountRole.CUSTOMER) Color(0xFF991B1B).copy(alpha = 0.5f) else Color(0xFFD97706).copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (selectedAccountRole == UserAccountRole.CUSTOMER) Icons.Default.Person else Icons.Default.Print,
                                contentDescription = selectedAccountRole.shortLabel,
                                tint = if (selectedAccountRole == UserAccountRole.CUSTOMER) Color(0xFF991B1B) else Color(0xFFB45309),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (selectedAccountRole == UserAccountRole.CUSTOMER) {
                                    "ग्राहक / यूज़र (Customer)"
                                } else {
                                    "प्रिंट ऑपरेटर / Partner"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selectedAccountRole == UserAccountRole.CUSTOMER) Color(0xFF991B1B) else Color(0xFF92400E),
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    hasPickedRoleStep = false
                                    errorMessage = null
                                    successMessage = null
                                },
                                modifier = Modifier.testTag("auth_change_role_button")
                            ) {
                                Text("बदलें", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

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

                    // Account Role Selector (Customer / Creator vs Print Operator / Partner)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isRegisterMode) "आप किस रूप में रजिस्टर कर रहे हैं?" else "लॉगिन खाता प्रकार चुनें",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                UserAccountRole.CUSTOMER to Icons.Default.Person,
                                UserAccountRole.PRINT_OPERATOR to Icons.Default.Print
                            ).forEach { (role, icon) ->
                                val selected = selectedAccountRole == role
                                Surface(
                                    onClick = { selectedAccountRoleId = role.id },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) {
                                        Color(0xFF991B1B).copy(alpha = 0.10f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    },
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) Color(0xFF991B1B) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 66.dp)
                                        .testTag("auth_role_${role.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = role.shortLabel,
                                                tint = if (selected) Color(0xFF991B1B) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = if (role == UserAccountRole.CUSTOMER) "ग्राहक (Customer)" else "प्रिंट ऑपरेटर / Partner",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color(0xFF991B1B) else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2
                                            )
                                        }
                                        Text(
                                            text = if (role == UserAccountRole.CUSTOMER) {
                                                "पोस्टर बनाएँ व प्रिंट ऑर्डर दें"
                                            } else {
                                                "पार्टनर शॉप जोड़ें व ऑर्डर पाएँ"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (isRegisterMode && selectedAccountRole == UserAccountRole.PRINT_OPERATOR) {
                        Surface(
                            color = Color(0xFFFEF3C7).copy(alpha = 0.45f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "प्रिंट ऑपरेटर / पार्टनर विवरण (वैकल्पिक — बाद में भी बदल सकते हैं)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF92400E)
                                )
                                OutlinedTextField(
                                    value = registerShopName,
                                    onValueChange = { registerShopName = it.take(80) },
                                    label = { Text("शॉप / फ्लेक्स / प्रेस नाम") },
                                    leadingIcon = { Icon(Icons.Default.Storefront, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_operator_shop_input")
                                )
                                OutlinedTextField(
                                    value = registerCity,
                                    onValueChange = { registerCity = it.take(60) },
                                    label = { Text("शहर / मार्केट का नाम") },
                                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_operator_city_input")
                                )
                                Text(
                                    text = "पार्टनर लॉगिन डिवाइस प्लान (1–5 डिवाइस):",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF78350F)
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (seats in OperatorPricingPolicy.MIN_DEVICES..OperatorPricingPolicy.MAX_DEVICES) {
                                        val monthly = OperatorPricingPolicy.calculateMonthlyInr(seats)
                                        FilterChip(
                                            selected = registerDeviceSeats == seats,
                                            onClick = { registerDeviceSeats = seats },
                                            label = { Text("$seats डिवाइस • ₹$monthly/माह") }
                                        )
                                    }
                                }
                                Text(
                                    text = "पारदर्शी कमीशन: Print Hub के ज़रिए मिले हर ऑर्डर पर डिफ़ॉल्ट ${PrintCommissionPolicy.DEFAULT_COMMISSION_PERCENT}% प्लेटफ़ॉर्म कमीशन लागू होता है (Admin द्वारा नियंत्रित, अधिकतम ${PrintCommissionPolicy.MAX_COMMISSION_PERCENT}%)।",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF78350F)
                                )
                            }
                        }
                    }

                    if (!isFirebaseReady) {
                        Surface(
                            color = Color(0xFFFFFBEB),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "इस APK में Firebase (google-services.json) कॉन्फ़िगर नहीं है, इसलिए ईमेल/पासवर्ड रजिस्ट्रेशन अभी उपलब्ध नहीं है। आप नीचे 'Login with Google' आज़मा सकते हैं या बिना लॉगिन के स्टूडियो इस्तेमाल कर सकते हैं।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF92400E)
                                )
                                if (onContinueWithoutLogin != null) {
                                    OutlinedButton(
                                        onClick = onContinueWithoutLogin,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("auth_continue_guest_button")
                                    ) {
                                        Text(
                                            text = "बिना लॉगिन के स्टूडियो खोलें",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!isRegisterMode) {
                        Text(
                            text = "अपने अकाउंट में लॉगिन करें",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "अपनी रजिस्टर्ड ईमेल आईडी और पासवर्ड डालकर लॉगिन करें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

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

                        // 2. Country Code Dropdown + Mobile Number
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.width(126.dp)
                            ) {
                                OutlinedTextField(
                                    value = "${selectedCountry.flagEmoji} ${selectedCountry.dialCode}",
                                    onValueChange = {},
                                    readOnly = true,
                                    enabled = false,
                                    label = { Text("कोड", maxLines = 1) },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = "Select country code"
                                        )
                                    },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clip(OutlinedTextFieldDefaults.shape)
                                        .clickable { showCountryPicker = true }
                                        .testTag("auth_country_code_dropdown")
                                )
                            }

                            OutlinedTextField(
                                value = registerPhone,
                                onValueChange = { input ->
                                    registerPhone = input.filter { it.isDigit() }.take(MAX_PHONE_DIGITS)
                                    errorMessage = null
                                    successMessage = null
                                },
                                label = { Text("आपका मोबाइल नंबर") },
                                leadingIcon = {
                                    Icon(Icons.Default.Phone, contentDescription = null)
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("auth_register_phone_input")
                            )
                        }

                        // 3. Email ID
                        OutlinedTextField(
                            value = registerEmail,
                            onValueChange = {
                                registerEmail = it.trim()
                                errorMessage = null
                                successMessage = null
                            },
                            label = { Text("ईमेल आईडी") },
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
                            SelectionContainer {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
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

                    // Main Submit Action(s): In Register mode, always show BOTH clear role buttons directly here
                    if (isRegisterMode) {
                        val submitRegistrationForRole: (UserAccountRole) -> Unit = { targetRole ->
                            selectedAccountRoleId = targetRole.id
                            errorMessage = null
                            successMessage = null
                            val cleanName = registerName.trim()
                            val phoneDigits = registerPhone.filter { it.isDigit() }
                            val cleanPhone = "${selectedCountry.dialCode} $phoneDigits".trim()
                            val cleanEmail = registerEmail.trim()

                            when {
                                cleanName.isBlank() -> {
                                    errorMessage = "कृपया अपना पूरा नाम दर्ज करें।"
                                }
                                phoneDigits.length < MIN_PHONE_DIGITS || phoneDigits.length > MAX_PHONE_DIGITS -> {
                                    errorMessage = "कृपया वैध मोबाइल नंबर दर्ज करें।"
                                }
                                !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                                    errorMessage = "कृपया सही ईमेल आईडी दर्ज करें (उदा: rahul@gmail.com)।"
                                }
                                registerPassword.length < MIN_PASSWORD_LENGTH -> {
                                    errorMessage = "पासवर्ड कम से कम $MIN_PASSWORD_LENGTH अक्षरों का होना चाहिए।"
                                }
                                registerPassword.length > MAX_PASSWORD_LENGTH -> {
                                    errorMessage = "पासवर्ड अधिकतम $MAX_PASSWORD_LENGTH अक्षरों का हो सकता है।"
                                }
                                registerPassword != registerConfirmPassword -> {
                                    errorMessage = "पासवर्ड और कन्फर्म पासवर्ड मेल नहीं खा रहे हैं।"
                                }
                                else -> {
                                    val e164Phone = "${selectedCountry.dialCode}$phoneDigits"
                                    pendingName = cleanName
                                    pendingPhoneDisplay = cleanPhone
                                    pendingPhoneE164 = e164Phone
                                    pendingEmail = cleanEmail
                                    pendingPassword = registerPassword
                                    pendingRoleId = targetRole.id
                                    pendingShopName = registerShopName.trim()
                                    pendingCity = registerCity.trim()
                                    pendingDeviceSeats = registerDeviceSeats

                                    isSubmitting = true
                                    onRegistrationFlowActiveChange(true)
                                    sendRegistrationPhoneOtp(
                                        context = context,
                                        e164PhoneNumber = e164Phone,
                                        onCodeSent = { verificationId, token ->
                                            isSubmitting = false
                                            phoneVerificationId = verificationId
                                            phoneResendToken = token
                                            otpInput = ""
                                            otpDialogError = null
                                            otpDialogInfo = "आपके नंबर $cleanPhone पर OTP भेजा गया है।"
                                            otpResendCountdown = OTP_RESEND_SECONDS
                                            otpMode = RegistrationOtpMode.PHONE_SMS_OTP
                                        },
                                        onAutoVerified = { credential ->
                                            scope.launch {
                                                val linkResult = completePhoneOtpRegistration(
                                                    credential = credential,
                                                    name = pendingName,
                                                    email = pendingEmail,
                                                    password = pendingPassword
                                                )
                                                isSubmitting = false
                                                linkResult.fold(
                                                    onSuccess = {
                                                        finishOtpAndPromptLogin(
                                                            "रजिस्ट्रेशन और OTP वेरीफिकेशन सफल! अब कृपया लॉगिन करें।"
                                                        )
                                                    },
                                                    onFailure = { err ->
                                                        onRegistrationFlowActiveChange(false)
                                                        errorMessage = mapFirebaseAuthErrorMessage(
                                                            err,
                                                            "रजिस्ट्रेशन में समस्या आई। कृपया पुनः प्रयास करें।"
                                                        )
                                                    }
                                                )
                                            }
                                        },
                                        onFailed = { err, isServerPhoneAuthUnavailable ->
                                            if (isServerPhoneAuthUnavailable) {
                                                scope.launch {
                                                    val fallbackResult = registerUserWithEmailPassword(
                                                        name = pendingName,
                                                        phone = pendingPhoneDisplay,
                                                        email = pendingEmail,
                                                        password = pendingPassword
                                                    )
                                                    isSubmitting = false
                                                    fallbackResult.fold(
                                                        onSuccess = {
                                                            otpInput = ""
                                                            otpDialogError = null
                                                            otpDialogInfo = "वेरिफिकेशन कोड/लिंक $pendingEmail पर भेजा गया है।"
                                                            otpResendCountdown = OTP_RESEND_SECONDS
                                                            otpMode = RegistrationOtpMode.EMAIL_CODE_FALLBACK
                                                        },
                                                        onFailure = { fallbackErr ->
                                                            onRegistrationFlowActiveChange(false)
                                                            errorMessage = mapFirebaseAuthErrorMessage(
                                                                fallbackErr,
                                                                "रजिस्ट्रेशन में समस्या आई। कृपया पुनः प्रयास करें।"
                                                            )
                                                        }
                                                    )
                                                }
                                            } else {
                                                isSubmitting = false
                                                onRegistrationFlowActiveChange(false)
                                                errorMessage = mapFirebaseAuthErrorMessage(
                                                    err,
                                                    "OTP भेजने में समस्या आई। कृपया मोबाइल नंबर जांचें।"
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val isCustomerSelected = selectedAccountRole == UserAccountRole.CUSTOMER
                            val customerBtnColors = if (isCustomerSelected) {
                                ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF991B1B),
                                    contentColor = Color.White
                                )
                            } else {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = Color(0xFF991B1B)
                                )
                            }
                            val operatorBtnColors = if (!isCustomerSelected) {
                                ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF991B1B),
                                    contentColor = Color.White
                                )
                            } else {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = Color(0xFF991B1B)
                                )
                            }

                            Button(
                                onClick = { submitRegistrationForRole(UserAccountRole.CUSTOMER) },
                                enabled = !isSubmitting && !isGoogleSigningIn,
                                shape = RoundedCornerShape(14.dp),
                                colors = customerBtnColors,
                                border = if (isCustomerSelected) null else BorderStroke(1.5.dp, Color(0xFF991B1B)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("auth_register_as_customer_button")
                            ) {
                                if (isSubmitting && isCustomerSelected) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "ग्राहक के रूप में रजिस्टर करें (Register as Customer)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Button(
                                onClick = { submitRegistrationForRole(UserAccountRole.PRINT_OPERATOR) },
                                enabled = !isSubmitting && !isGoogleSigningIn,
                                shape = RoundedCornerShape(14.dp),
                                colors = operatorBtnColors,
                                border = if (!isCustomerSelected) null else BorderStroke(1.5.dp, Color(0xFF991B1B)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("auth_register_as_operator_button")
                            ) {
                                if (isSubmitting && !isCustomerSelected) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Print,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "प्रिंट ऑपरेटर / पार्टनर के रूप में रजिस्टर करें",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        // Login Mode: Always show BOTH explicit role login buttons (Customer & Print Operator / Partner)
                        val submitLoginForRole: (UserAccountRole) -> Unit = { targetRole ->
                            selectedAccountRoleId = targetRole.id
                            errorMessage = null
                            successMessage = null
                            val cleanEmail = loginEmail.trim()
                            when {
                                !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                                    errorMessage = "कृपया वैध ईमेल आईडी दर्ज करें।"
                                }
                                loginPassword.isBlank() -> {
                                    errorMessage = "कृपया पासवर्ड दर्ज करें।"
                                }
                                else -> {
                                    scope.launch {
                                        isSubmitting = true
                                        val result = signInWithEmailPassword(cleanEmail, loginPassword)
                                        isSubmitting = false
                                        result.fold(
                                            onSuccess = { user ->
                                                onAuthSuccess(
                                                    RegistrationProfileDraft(
                                                        displayName = user.displayName.orEmpty(),
                                                        shopName = registerShopName.trim(),
                                                        address = registerCity.trim(),
                                                        email = user.email.orEmpty().ifBlank { cleanEmail },
                                                        accountRole = targetRole,
                                                        city = registerCity.trim(),
                                                        deviceSeats = registerDeviceSeats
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
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val isCustomerSelected = selectedAccountRole == UserAccountRole.CUSTOMER
                            val customerBtnColors = if (isCustomerSelected) {
                                ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF991B1B),
                                    contentColor = Color.White
                                )
                            } else {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = Color(0xFF991B1B)
                                )
                            }
                            val operatorBtnColors = if (!isCustomerSelected) {
                                ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF991B1B),
                                    contentColor = Color.White
                                )
                            } else {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = Color(0xFF991B1B)
                                )
                            }

                            Button(
                                onClick = { submitLoginForRole(UserAccountRole.CUSTOMER) },
                                enabled = !isSubmitting && !isGoogleSigningIn,
                                shape = RoundedCornerShape(14.dp),
                                colors = customerBtnColors,
                                border = if (isCustomerSelected) null else BorderStroke(1.5.dp, Color(0xFF991B1B)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("auth_login_as_customer_button")
                            ) {
                                if (isSubmitting && isCustomerSelected) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "ग्राहक के रूप में लॉगिन करें (Customer Login)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Button(
                                onClick = { submitLoginForRole(UserAccountRole.PRINT_OPERATOR) },
                                enabled = !isSubmitting && !isGoogleSigningIn,
                                shape = RoundedCornerShape(14.dp),
                                colors = operatorBtnColors,
                                border = if (!isCustomerSelected) null else BorderStroke(1.5.dp, Color(0xFF991B1B)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("auth_login_as_operator_button")
                            ) {
                                if (isSubmitting && !isCustomerSelected) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Print,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "प्रिंट ऑपरेटर / पार्टनर लॉगिन करें",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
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
                            text = "या Google से लॉगिन करें",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f))
                    }

                    // Two explicit Google Sign-In options: Customer & Print Operator / Partner
                    val startGoogleSignInForRole: (UserAccountRole) -> Unit = { targetRole ->
                        selectedAccountRoleId = targetRole.id
                        errorMessage = null
                        successMessage = null
                        isGoogleSigningIn = true
                        activeGoogleRoleId = targetRole.id
                        val capturedDraft = if (isRegisterMode) {
                            val rawDigits = registerPhone.filter { it.isDigit() }
                            RegistrationProfileDraft(
                                displayName = registerName.trim(),
                                shopName = registerShopName.trim(),
                                phoneNumber = if (rawDigits.isNotBlank()) "${selectedCountry.dialCode} $rawDigits" else "",
                                address = registerCity.trim(),
                                accountRole = targetRole,
                                city = registerCity.trim(),
                                deviceSeats = registerDeviceSeats
                            )
                        } else {
                            RegistrationProfileDraft(
                                accountRole = targetRole,
                                deviceSeats = registerDeviceSeats
                            )
                        }
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = { profile ->
                                isGoogleSigningIn = false
                                activeGoogleRoleId = null
                                onAuthSuccess(
                                    capturedDraft.copy(
                                        displayName = profile.displayName.ifBlank { capturedDraft.displayName },
                                        email = profile.email
                                    )
                                )
                            },
                            onAuthError = { msg ->
                                isGoogleSigningIn = false
                                activeGoogleRoleId = null
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isGoogleSigningIn = false
                                activeGoogleRoleId = null
                                errorMessage = "Google साइन-इन रद्द हुआ या पूरा नहीं हो सका। यदि आपने बैक नहीं दबाया, तो फोन की Settings → Google → Sign in with Google प्रॉम्प्ट्स चालू करें और सुनिश्चित करें कि APK का SHA-1 मैच है।"
                            }
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val isCustomerSelected = selectedAccountRole == UserAccountRole.CUSTOMER
                        val googleCustomerBusy = isGoogleSigningIn && activeGoogleRoleId == UserAccountRole.CUSTOMER.id
                        val googleOperatorBusy = isGoogleSigningIn && activeGoogleRoleId == UserAccountRole.PRINT_OPERATOR.id

                        OutlinedButton(
                            onClick = { startGoogleSignInForRole(UserAccountRole.CUSTOMER) },
                            enabled = !isSubmitting && !isGoogleSigningIn,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (isCustomerSelected) 2.dp else 1.2.dp,
                                color = Color(0xFF991B1B)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isCustomerSelected) Color(0xFF991B1B).copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                                contentColor = Color(0xFF991B1B)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("google_sign_in_customer_button")
                        ) {
                            if (googleCustomerBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color(0xFF991B1B),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isRegisterMode) "Google से ग्राहक लॉगिन / रजिस्टर" else "Google से ग्राहक लॉगिन",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { startGoogleSignInForRole(UserAccountRole.PRINT_OPERATOR) },
                            enabled = !isSubmitting && !isGoogleSigningIn,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (!isCustomerSelected) 2.dp else 1.2.dp,
                                color = Color(0xFF991B1B)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (!isCustomerSelected) Color(0xFF991B1B).copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                                contentColor = Color(0xFF991B1B)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("google_sign_in_operator_button")
                        ) {
                            if (googleOperatorBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color(0xFF991B1B),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Print,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isRegisterMode) "Google से प्रिंट ऑपरेटर / पार्टनर जुड़ें" else "Google से ऑपरेटर / पार्टनर लॉगिन",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    }
                }
            }
        }
    }

    if (otpMode != RegistrationOtpMode.NONE) {
        RegistrationOtpDialog(
            mode = otpMode,
            phoneDisplay = pendingPhoneDisplay,
            emailDisplay = pendingEmail,
            otpInput = otpInput,
            onOtpInputChange = { value ->
                otpInput = if (otpMode == RegistrationOtpMode.PHONE_SMS_OTP) {
                    value.filter { it.isDigit() }.take(6)
                } else {
                    value
                }
                otpDialogError = null
            },
            resendCountdown = otpResendCountdown,
            isVerifying = isVerifyingOtp,
            isResending = isResendingOtp,
            errorMessage = otpDialogError,
            infoMessage = otpDialogInfo,
            onVerifyClick = {
                otpDialogError = null
                otpDialogInfo = null
                if (otpMode == RegistrationOtpMode.PHONE_SMS_OTP) {
                    val code = otpInput.trim()
                    val verId = phoneVerificationId
                    if (code.length < 6 || verId.isNullOrBlank()) {
                        otpDialogError = "कृपया 6 अंकों का वैध OTP दर्ज करें।"
                        return@RegistrationOtpDialog
                    }
                    scope.launch {
                        isVerifyingOtp = true
                        val credential = PhoneAuthProvider.getCredential(verId, code)
                        val result = completePhoneOtpRegistration(
                            credential = credential,
                            name = pendingName,
                            email = pendingEmail,
                            password = pendingPassword
                        )
                        isVerifyingOtp = false
                        result.fold(
                            onSuccess = {
                                finishOtpAndPromptLogin(
                                    "रजिस्ट्रेशन और OTP वेरीफिकेशन सफल! अब कृपया लॉगिन करें।"
                                )
                            },
                            onFailure = { err ->
                                otpDialogError = mapFirebaseAuthErrorMessage(
                                    err,
                                    "OTP सत्यापित करने में समस्या आई। कृपया पुनः प्रयास करें।"
                                )
                            }
                        )
                    }
                } else {
                    val codeOrLink = otpInput.trim()
                    scope.launch {
                        isVerifyingOtp = true
                        val result = if (codeOrLink.isNotBlank()) {
                            verifyEmailVerificationCodeInApp(codeOrLink)
                        } else {
                            reloadAndSignOutIfEmailVerified()
                        }
                        isVerifyingOtp = false
                        result.fold(
                            onSuccess = { verified ->
                                if (verified) {
                                    finishOtpAndPromptLogin(
                                        "रजिस्ट्रेशन और वेरीफिकेशन सफल! अब कृपया लॉगिन करें।"
                                    )
                                } else {
                                    otpDialogError = "अभी तक वेरीफिकेशन पूरा नहीं हुआ है। कृपया प्राप्त कोड दर्ज करें या ईमेल लिंक पर क्लिक करें।"
                                }
                            },
                            onFailure = { err ->
                                otpDialogError = mapFirebaseAuthErrorMessage(
                                    err,
                                    "वेरीफिकेशन में समस्या आई। कृपया कोड पुनः जांचें।"
                                )
                            }
                        )
                    }
                }
            },
            onResendClick = {
                otpDialogError = null
                otpDialogInfo = null
                if (otpMode == RegistrationOtpMode.PHONE_SMS_OTP) {
                    isResendingOtp = true
                    sendRegistrationPhoneOtp(
                        context = context,
                        e164PhoneNumber = pendingPhoneE164,
                        resendToken = phoneResendToken,
                        onCodeSent = { newVerId, newToken ->
                            isResendingOtp = false
                            phoneVerificationId = newVerId
                            phoneResendToken = newToken
                            otpResendCountdown = OTP_RESEND_SECONDS
                            otpDialogInfo = "नया OTP $pendingPhoneDisplay पर भेज दिया गया है।"
                        },
                        onAutoVerified = { credential ->
                            scope.launch {
                                isResendingOtp = false
                                isVerifyingOtp = true
                                val linkResult = completePhoneOtpRegistration(
                                    credential = credential,
                                    name = pendingName,
                                    email = pendingEmail,
                                    password = pendingPassword
                                )
                                isVerifyingOtp = false
                                linkResult.fold(
                                    onSuccess = {
                                        finishOtpAndPromptLogin(
                                            "रजिस्ट्रेशन और OTP वेरीफिकेशन सफल! अब कृपया लॉगिन करें।"
                                        )
                                    },
                                    onFailure = { err ->
                                        otpDialogError = mapFirebaseAuthErrorMessage(
                                            err,
                                            "वेरीफिकेशन में समस्या आई। कृपया पुनः प्रयास करें।"
                                        )
                                    }
                                )
                            }
                        },
                        onFailed = { err, _ ->
                            isResendingOtp = false
                            otpDialogError = mapFirebaseAuthErrorMessage(
                                err,
                                "OTP दोबारा भेजने में समस्या आई।"
                            )
                        }
                    )
                } else {
                    scope.launch {
                        isResendingOtp = true
                        val result = resendEmailVerification()
                        isResendingOtp = false
                        result.fold(
                            onSuccess = {
                                otpResendCountdown = OTP_RESEND_SECONDS
                                otpDialogInfo = "नया वेरिफिकेशन कोड/लिंक $pendingEmail पर भेज दिया गया है।"
                            },
                            onFailure = { err ->
                                otpDialogError = mapFirebaseAuthErrorMessage(
                                    err,
                                    "दोबारा कोड भेजने में समस्या आई।"
                                )
                            }
                        )
                    }
                }
            },
            onDismiss = {
                if (!isVerifyingOtp && !isResendingOtp) {
                    runCatching { Firebase.auth.signOut() }
                    onRegistrationFlowActiveChange(false)
                    otpMode = RegistrationOtpMode.NONE
                    otpInput = ""
                    otpDialogError = null
                    otpDialogInfo = null
                }
            }
        )
    }

    if (showCountryPicker) {
        CountryCodePickerDialog(
            selectedCountry = selectedCountry,
            onCountrySelected = { country ->
                selectedCountryIso = country.isoCode
                showCountryPicker = false
                errorMessage = null
                successMessage = null
            },
            onDismiss = { showCountryPicker = false }
        )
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

@Composable
private fun RegistrationOtpDialog(
    mode: RegistrationOtpMode,
    phoneDisplay: String,
    emailDisplay: String,
    otpInput: String,
    onOtpInputChange: (String) -> Unit,
    resendCountdown: Int,
    isVerifying: Boolean,
    isResending: Boolean,
    errorMessage: String?,
    infoMessage: String?,
    onVerifyClick: () -> Unit,
    onResendClick: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Sms,
                contentDescription = null,
                tint = Color(0xFF991B1B),
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = "OTP वेरीफिकेशन",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (mode == RegistrationOtpMode.PHONE_SMS_OTP) {
                        "$phoneDisplay पर भेजा गया 6 अंकों का OTP नीचे दर्ज करें।"
                    } else {
                        "$emailDisplay पर भेजा गया वेरिफिकेशन कोड (या ईमेल लिंक) नीचे डालें।"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = otpInput,
                    onValueChange = onOtpInputChange,
                    label = {
                        Text(
                            if (mode == RegistrationOtpMode.PHONE_SMS_OTP) {
                                "OTP दर्ज करें"
                            } else {
                                "OTP / वेरिफिकेशन कोड"
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (mode == RegistrationOtpMode.PHONE_SMS_OTP) {
                            KeyboardType.Number
                        } else {
                            KeyboardType.Text
                        }
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("registration_otp_input")
                )

                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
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
                        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = infoMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF065F46),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                TextButton(
                    onClick = onResendClick,
                    enabled = resendCountdown == 0 && !isVerifying && !isResending,
                    modifier = Modifier
                        .align(Alignment.End)
                        .testTag("registration_otp_resend_button")
                ) {
                    Text(
                        text = if (isResending) {
                            "भेजा जा रहा है..."
                        } else if (resendCountdown > 0) {
                            "दोबारा OTP भेजें (${resendCountdown}s)"
                        } else {
                            "दोबारा OTP भेजें"
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onVerifyClick,
                enabled = !isVerifying && !isResending,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF991B1B),
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("registration_otp_verify_button")
            ) {
                if (isVerifying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("OTP वेरीफाई करें", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isVerifying && !isResending
            ) {
                Text("रद्द करें")
            }
        }
    )
}

@Composable
private fun CountryCodePickerDialog(
    selectedCountry: CountryDialCode,
    onCountrySelected: (CountryDialCode) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredCountries = remember(searchQuery) { CountryPhoneCodes.filter(searchQuery) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "कंट्री कोड चुनें",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close country picker"
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("देश या कोड खोजें (उदा: India, +91, UAE)") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("country_code_search_input")
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                ) {
                    if (filteredCountries.isEmpty()) {
                        item {
                            Text(
                                text = "कोई देश नहीं मिला।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        items(
                            items = filteredCountries,
                            key = { "${it.isoCode}_${it.dialCode}" }
                        ) { country ->
                            val isSelected = country.isoCode == selectedCountry.isoCode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onCountrySelected(country) }
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                        else Color.Transparent
                                    )
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = country.flagEmoji,
                                    fontSize = 20.sp
                                )
                                Text(
                                    text = country.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = country.dialCode,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}
