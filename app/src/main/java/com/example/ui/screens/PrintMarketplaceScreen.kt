package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.FirestorePrintMarketplaceRepository
import com.example.model.GeoPoint
import com.example.model.MarketplaceFulfillmentMode
import com.example.model.MatchedPrintOperator
import com.example.model.PosterDraft
import com.example.model.PrintCommissionPolicy
import com.example.model.PrintJobSpec
import com.example.model.PrintLocationMatcher
import com.example.model.PrintOperatorProfile
import com.example.model.PrintOperatorStatus
import com.example.model.PrintOrderRecord
import com.example.model.PrintOrderStatus
import com.example.model.PrintPartnerCategory
import com.example.ui.components.PrintUserLocationStore
import com.example.ui.components.SavedUserLocationPrefs
import com.example.ui.components.UserLocationFilterCard
import com.example.ui.components.readLastKnownCoarseGeoPoint
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrintMarketplaceScreen(
    isSignedIn: Boolean,
    currentUserDisplayName: String,
    currentUserPhone: String,
    activeDraft: PosterDraft,
    activePrintSpec: PrintJobSpec,
    commissionPercent: Int,
    operatorBaseMonthlyInr: Int = com.example.model.OperatorPricingPolicy.DEFAULT_BASE_MONTHLY_INR,
    operatorExtraDeviceInr: Int = com.example.model.OperatorPricingPolicy.DEFAULT_EXTRA_DEVICE_INR,
    operatorDodoProductIds: String = "",
    currentUserEmail: String = "",
    currentRole: com.example.model.UserAccountRole = com.example.model.UserAccountRole.CUSTOMER,
    currentDeviceSeats: Int = 1,
    operatorStudioFreeForAll: Boolean = false,
    showOperatorTab: Boolean = true,
    onRoleAndSeatsSaved: (com.example.model.UserAccountRole, Int) -> Unit = { _, _ -> },
    onSignInClick: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = androidx.compose.ui.platform.LocalContext.current
    val repo = remember(context) { FirestorePrintMarketplaceRepository(context.applicationContext) }
    val scope = rememberCoroutineScope()
    val currentUid = remember(isSignedIn) {
        runCatching { Firebase.auth.currentUser?.uid.orEmpty() }.getOrDefault("")
    }

    val approvedOperators by repo.observeApprovedOperators().collectAsState(initial = emptyList())
    val myOperatorProfile by repo.observeMyOperatorProfile(currentUid).collectAsState(initial = null)
    val myCustomerOrders by repo.observeCustomerOrders(currentUid).collectAsState(initial = emptyList())
    val myOperatorOrders by repo.observeOperatorOrders(currentUid).collectAsState(initial = emptyList())

    var selectedTab by remember(currentRole, showOperatorTab) {
        mutableIntStateOf(
            if (showOperatorTab && currentRole == com.example.model.UserAccountRole.PRINT_OPERATOR) 2 else 0
        )
    }
    var selectedCategory by remember { mutableStateOf<PrintPartnerCategory?>(null) }
    var cityQuery by remember { mutableStateOf("") }
    var operatorToOrderFrom by remember { mutableStateOf<MatchedPrintOperator?>(null) }

    val savedLocation = remember(context) { PrintUserLocationStore.load(context) }
    var userCountry by remember { mutableStateOf(savedLocation.country) }
    var userCity by remember { mutableStateOf(savedLocation.city) }
    var userPostalCode by remember { mutableStateOf(savedLocation.postalCode) }
    var userGeoPoint by remember { mutableStateOf(savedLocation.geoPoint) }

    LaunchedEffect(userCountry, userCity, userPostalCode, userGeoPoint) {
        PrintUserLocationStore.save(
            context,
            SavedUserLocationPrefs(
                country = userCountry,
                city = userCity,
                postalCode = userPostalCode,
                geoPoint = userGeoPoint
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("print_hub_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Print Hub व ऑपरेटर मार्केटप्लेस",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "फ्लेक्स, प्रेस, कार्ड व 3D प्रिंटर से सुरक्षित ऑर्डर • कमीशन: ${commissionPercent}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Default.Print, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }

        // Security Escrow & Multi-Device Sync Info Strip
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text(
                    text = "मल्टी-डिवाइस क्लाउड सिंक चालू: ग्राहक, ऑपरेटर और प्लेटफ़ॉर्म के बीच सुरक्षित ऑर्डर ट्रैकिंग (${commissionPercent}% प्लेटफ़ॉर्म कमीशन)।",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        if (!isSignedIn || currentUid.isBlank()) {
            Card(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                    Text("Print Hub खोलने के लिए लॉगिन करें", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "आप अपने फोन, टैबलेट या अन्य डिवाइस से लॉगिन करके ऑर्डर दे सकते हैं या अपना फ्लेक्स/3D प्रिंटर शॉप रजिस्टर कर सकते हैं।",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = onSignInClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("print_hub_signin_button")
                    ) {
                        Text("Google से लॉगिन करें", fontWeight = FontWeight.Bold)
                    }
                }
            }
            return@Column
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("प्रिंट शॉप", maxLines = 1) },
                icon = { Icon(Icons.Default.Storefront, contentDescription = null) },
                modifier = Modifier.testTag("print_hub_tab_shops")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("मेरे ऑर्डर (${myCustomerOrders.size})", maxLines = 1) },
                icon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null) },
                modifier = Modifier.testTag("print_hub_tab_orders")
            )
            if (showOperatorTab) {
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("ऑपरेटर", maxLines = 1) },
                    icon = { Icon(Icons.Default.AddBusiness, contentDescription = null) },
                    modifier = Modifier.testTag("print_hub_tab_operator")
                )
            }
        }

        when (selectedTab) {
            0 -> {
                if (activeDraft.title.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "प्रिंट के लिए तैयार डिज़ाइन: ${activeDraft.title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "साइज़: ${activePrintSpec.sizeLabel} • नीचे अपने बाज़ार का ऑपरेटर चुनकर ऑर्डर भेजें",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                UserLocationFilterCard(
                    country = userCountry,
                    city = userCity,
                    postalCode = userPostalCode,
                    geoPoint = userGeoPoint,
                    onCountryChange = { userCountry = it },
                    onCityChange = { userCity = it },
                    onPostalCodeChange = { userPostalCode = it },
                    onGeoPointCaptured = { userGeoPoint = it },
                    onShowMessage = onShowMessage
                )
                OutlinedTextField(
                    value = cityQuery,
                    onValueChange = { cityQuery = it },
                    label = { Text("दुकान, मशीन या प्रिंट सेवा खोजें") },
                    placeholder = { Text("जैसे: Flex, 3D, शादी कार्ड, Offset, Jaipur...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("print_hub_search_input")
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("सभी") }
                    )
                    PrintPartnerCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.shortLabel) }
                        )
                    }
                }

                val matchedOperators = remember(
                    approvedOperators,
                    userCity,
                    userPostalCode,
                    userCountry,
                    userGeoPoint,
                    selectedCategory,
                    cityQuery
                ) {
                    PrintLocationMatcher.matchAndSortOperators(
                        operators = approvedOperators,
                        userCity = userCity,
                        userPostalCode = userPostalCode,
                        userCountry = userCountry,
                        userGeo = userGeoPoint,
                        selectedCategory = selectedCategory,
                        query = cityQuery
                    )
                }

                if (matchedOperators.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("अभी आपके क्षेत्र/श्रेणी में कोई वेरीफाइड प्रिंटर शॉप उपलब्ध नहीं है।", fontWeight = FontWeight.Bold)
                            Text(
                                "यदि आप खुद फ्लेक्स मशीन, प्रिंटिंग प्रेस या 3D प्रिंटर चलाते हैं, तो 'ऑपरेटर' टैब में अपनी लोकेशन व पिनकोड/ZIP के साथ शॉप जोड़ें!",
                                style = MaterialTheme.typography.bodySmall
                            )
                            OutlinedButton(onClick = { selectedTab = 2 }) {
                                Text("ऑपरेटर के रूप में रजिस्टर करें")
                            }
                        }
                    }
                } else {
                    matchedOperators.forEach { matched ->
                        OperatorShopCard(
                            matched = matched,
                            onOrderClick = { operatorToOrderFrom = matched }
                        )
                    }
                }
            }

            1 -> {
                if (myCustomerOrders.isEmpty()) {
                    Text(
                        "अभी आपने कोई फिजिकल प्रिंट ऑर्डर नहीं लगाया है। 'प्रिंट शॉप' टैब से वेरीफाइड दुकान चुनें।",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                } else {
                    myCustomerOrders.forEach { order ->
                        CustomerOrderCard(
                            order = order,
                            onAcceptQuote = {
                                scope.launch {
                                    repo.updateOrderStatusAndQuote(order.orderId, PrintOrderStatus.ACCEPTED)
                                        .onSuccess { onShowMessage("कोटेशन स्वीकार हुआ ✓") }
                                        .onFailure { onShowMessage(it.localizedMessage ?: "अपडेट विफल") }
                                }
                            },
                            onCancel = {
                                scope.launch {
                                    repo.updateOrderStatusAndQuote(order.orderId, PrintOrderStatus.CANCELLED)
                                        .onSuccess { onShowMessage("ऑर्डर रद्द किया गया।") }
                                        .onFailure { onShowMessage(it.localizedMessage ?: "रद्द नहीं हो सका") }
                                }
                            }
                        )
                    }
                }
            }

            else -> {
                val myEffectiveCommission = myOperatorProfile?.effectiveCommissionPercent(commissionPercent) ?: commissionPercent
                val myPayoutSummary = remember(myOperatorOrders) {
                    PrintCommissionPolicy.summarizePayouts(myOperatorOrders)
                }
                com.example.ui.components.OperatorPlansAndDevicesCard(
                    currentRole = currentRole,
                    currentDeviceSeats = myOperatorProfile?.studioPlanSeats ?: currentDeviceSeats,
                    baseMonthlyInr = operatorBaseMonthlyInr,
                    extraPerDeviceInr = operatorExtraDeviceInr,
                    commissionPercent = myEffectiveCommission,
                    operatorDodoProductIds = operatorDodoProductIds,
                    customerName = currentUserDisplayName,
                    customerEmail = currentUserEmail,
                    isSignedIn = isSignedIn,
                    onRoleAndSeatsSaved = onRoleAndSeatsSaved,
                    onShowMessage = onShowMessage
                )
                Spacer(modifier = Modifier.height(6.dp))
                OperatorPayoutLedgerCard(
                    summary = myPayoutSummary,
                    effectiveCommissionPercent = myEffectiveCommission,
                    isCustomCommission = myOperatorProfile?.customCommissionPercent != null,
                    studioPlanActive = myOperatorProfile?.studioPlanActive == true || operatorStudioFreeForAll,
                    studioPlanSeats = myOperatorProfile?.studioPlanSeats ?: currentDeviceSeats,
                    isFreePromoActive = operatorStudioFreeForAll
                )
                Spacer(modifier = Modifier.height(6.dp))
                OperatorPortalSection(
                    existingProfile = myOperatorProfile,
                    incomingOrders = myOperatorOrders,
                    commissionPercent = myEffectiveCommission,
                    defaultCountry = userCountry,
                    onShowMessage = onShowMessage,
                    onSaveProfile = { bName, oName, phone, city, state, pin, services, rate, turn, machines ->
                        scope.launch {
                            repo.saveOperatorRegistration(
                                businessName = bName,
                                ownerName = oName,
                                phone = phone,
                                city = city,
                                state = state,
                                pincode = pin,
                                serviceIds = services,
                                startingRateText = rate,
                                turnaroundText = turn,
                                machineDetails = machines,
                                existingStatus = myOperatorProfile?.status
                            ).onSuccess {
                                onShowMessage(
                                    if (myOperatorProfile?.status == PrintOperatorStatus.APPROVED) {
                                        "शॉप व लोकेशन विवरण अपडेट हुआ ✓"
                                    } else {
                                        "रजिस्ट्रेशन सबमिट हुआ! Admin अनुमोदन के बाद आपकी शॉप लोकेशन के अनुसार लाइव होगी।"
                                    }
                                )
                            }.onFailure { err ->
                                onShowMessage(err.localizedMessage ?: "सेव विफल")
                            }
                        }
                    },
                    onUpdateOrder = { orderId, newStatus, quoteAmount ->
                        val lockedCommission = myOperatorOrders.firstOrNull { it.orderId == orderId }?.commissionPercent
                            ?: commissionPercent
                        scope.launch {
                            repo.updateOrderStatusAndQuote(
                                orderId = orderId,
                                newStatus = newStatus,
                                quotedTotalInr = quoteAmount,
                                commissionPercent = if (quoteAmount != null) lockedCommission else null
                            ).onSuccess {
                                onShowMessage("ऑर्डर स्थिति अपडेट: ${newStatus.labelHindi}")
                            }.onFailure { err ->
                                onShowMessage(err.localizedMessage ?: "अपडेट विफल")
                            }
                        }
                    }
                )
            }
        }
    }

    // Place Print Order Dialog with Self-Pickup / Local Delivery & Commission Split Preview
    operatorToOrderFrom?.let { matched ->
        val operatorEffectiveCommission = matched.operator.effectiveCommissionPercent(commissionPercent)
        PlaceOrderDialog(
            matched = matched,
            defaultName = currentUserDisplayName,
            defaultPhone = currentUserPhone,
            defaultCity = userCity.ifBlank { matched.operator.city },
            defaultPostalCode = userPostalCode,
            designTitle = activeDraft.title.ifBlank { "Custom Poster" },
            sizeSpec = activePrintSpec.sizeLabel,
            commissionPercent = operatorEffectiveCommission,
            onDismiss = { operatorToOrderFrom = null },
            onSubmit = { name, phone, city, address, catId, qty, estTotal, notes ->
                scope.launch {
                    repo.placePrintOrder(
                        operator = matched.operator,
                        customerName = name,
                        customerPhone = phone,
                        customerCity = city,
                        deliveryAddress = address,
                        serviceCategoryId = catId,
                        designTitle = activeDraft.title.ifBlank { "Custom Design" },
                        sizeSpec = activePrintSpec.slugSummary(),
                        quantity = qty,
                        estimatedTotalInr = estTotal,
                        commissionPercent = operatorEffectiveCommission,
                        notes = notes
                    ).onSuccess {
                        operatorToOrderFrom = null
                        selectedTab = 1
                        onShowMessage("ऑर्डर सफलतापूर्वक भेजा गया ✓ ऑपरेटर जल्द कोटेशन भेजेंगे।")
                    }.onFailure { err ->
                        onShowMessage(err.localizedMessage ?: "ऑर्डर विफल रहा")
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OperatorShopCard(
    matched: MatchedPrintOperator,
    onOrderClick: () -> Unit
) {
    val operator = matched.operator
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (matched.matchRank <= 2) 1.5.dp else 1.dp,
            color = if (matched.matchRank <= 2) Color(0xFF15803D).copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(operator.businessName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Color(0xFF15803D), modifier = Modifier.size(18.dp))
                Text("★ ${operator.formattedRating()}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (matched.matchRank <= 3) Color(0xFF15803D).copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "📍 ${matched.badgeHindi}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (matched.matchRank <= 3) Color(0xFF166534) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (matched.supportsPickup) {
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)) {
                        Text("Pickup ₹0", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                    }
                }
                if (matched.supportsLocalDelivery) {
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)) {
                        Text("Local Delivery", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                val pinSuffix = if (operator.pincode.isNotBlank()) " - ${operator.pincode}" else ""
                Text("${operator.city}, ${operator.state}$pinSuffix • ${matched.displayTurnaround}", style = MaterialTheme.typography.bodySmall)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                operator.serviceCategories().forEach { cat ->
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(cat.shortLabel, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
            }
            if (matched.cleanMachineDetails.isNotBlank()) {
                Text(
                    text = "मशीनें: ${matched.cleanMachineDetails}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            if (operator.startingRateText.isNotBlank()) {
                Text("दरें: ${operator.startingRateText}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
            Button(
                onClick = onOrderClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("order_from_${operator.operatorId}")
            ) {
                Text("इस ऑपरेटर से प्रिंट ऑर्डर करें", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CustomerOrderCard(
    order: PrintOrderRecord,
    onAcceptQuote: () -> Unit,
    onCancel: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(order.designTitle.ifBlank { order.category().labelHindi }, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(order.status.labelHindi, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
            }
            Text("शॉप: ${order.operatorName} • Qty: ${order.quantity}", style = MaterialTheme.typography.bodySmall)
            Text("राशि: ₹${order.estimatedTotalInr} (सुरक्षा कमीशन ${order.commissionPercent}%)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            if (order.deliveryAddress.isNotBlank()) {
                Text("डिलीवरी/पिकअप: ${order.deliveryAddress}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (order.status == PrintOrderStatus.QUOTED) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onAcceptQuote, modifier = Modifier.weight(1f)) {
                        Text("कोटेशन स्वीकार करें")
                    }
                    OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                        Text("रद्द करें")
                    }
                }
            } else if (order.status == PrintOrderStatus.PENDING) {
                TextButton(onClick = onCancel) { Text("ऑर्डर रद्द करें") }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OperatorPortalSection(
    existingProfile: PrintOperatorProfile?,
    incomingOrders: List<PrintOrderRecord>,
    commissionPercent: Int,
    defaultCountry: String,
    onShowMessage: (String) -> Unit,
    onSaveProfile: (
        businessName: String,
        ownerName: String,
        phone: String,
        city: String,
        state: String,
        pincode: String,
        serviceIds: List<String>,
        startingRate: String,
        turnaround: String,
        machines: String
    ) -> Unit,
    onUpdateOrder: (orderId: String, newStatus: PrintOrderStatus, quoteAmount: Int?) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val initialStateCountry = remember(existingProfile?.state, defaultCountry) {
        if (!existingProfile?.state.isNullOrBlank()) {
            PrintLocationMatcher.parseStateAndCountry(existingProfile.state)
        } else {
            "" to defaultCountry
        }
    }
    val initialModes = remember(existingProfile?.turnaroundText) {
        PrintLocationMatcher.parseFulfillmentModes(existingProfile?.turnaroundText.orEmpty())
    }
    var businessName by remember(existingProfile?.businessName) { mutableStateOf(existingProfile?.businessName.orEmpty()) }
    var ownerName by remember(existingProfile?.ownerName) { mutableStateOf(existingProfile?.ownerName.orEmpty()) }
    var phone by remember(existingProfile?.phone) { mutableStateOf(existingProfile?.phone.orEmpty()) }
    var city by remember(existingProfile?.city) { mutableStateOf(existingProfile?.city.orEmpty()) }
    var state by remember(existingProfile?.state) { mutableStateOf(initialStateCountry.first) }
    var country by remember(existingProfile?.state, defaultCountry) { mutableStateOf(initialStateCountry.second) }
    var pincode by remember(existingProfile?.pincode) { mutableStateOf(existingProfile?.pincode.orEmpty()) }
    var rates by remember(existingProfile?.startingRateText) { mutableStateOf(existingProfile?.startingRateText.orEmpty().ifBlank { "₹12/sq.ft से शुरू" }) }
    var turnaround by remember(existingProfile?.turnaroundText) {
        mutableStateOf(PrintLocationMatcher.stripTurnaroundModes(existingProfile?.turnaroundText.orEmpty()).ifBlank { "24 घंटे" })
    }
    var supportsPickup by remember(existingProfile?.turnaroundText) { mutableStateOf(initialModes.first) }
    var supportsLocalDelivery by remember(existingProfile?.turnaroundText) { mutableStateOf(initialModes.second) }
    var machines by remember(existingProfile?.machineDetails) {
        mutableStateOf(PrintLocationMatcher.stripGeoTag(existingProfile?.machineDetails.orEmpty()))
    }
    var shopGeoPoint by remember(existingProfile?.machineDetails) {
        mutableStateOf(PrintLocationMatcher.extractGeoTag(existingProfile?.machineDetails.orEmpty()))
    }
    var selectedServices by remember(existingProfile?.serviceIds) {
        mutableStateOf(existingProfile?.serviceIds?.toSet() ?: setOf(PrintPartnerCategory.FLEX_BANNER.id))
    }

    val shopGpsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val found = readLastKnownCoarseGeoPoint(context)
            if (found != null) {
                shopGeoPoint = found
                onShowMessage("शॉप की GPS लोकेशन जुड़ गई ✓ अब Save बटन दबाएँ।")
            } else {
                onShowMessage("GPS सिग्नल अभी नहीं मिला — आप पिनकोड / ZIP कोड से भी मैच होंगे।")
            }
        } else {
            onShowMessage("लोकेशन अनुमति नहीं मिली — पिनकोड / ZIP कोड जरूर भरें।")
        }
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("प्रिंटर / फ्लेक्स / 3D शॉप रजिस्ट्रेशन", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (existingProfile != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (existingProfile.status == PrintOperatorStatus.APPROVED) Color(0xFF15803D).copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            existingProfile.status.labelHindi,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            OutlinedTextField(value = businessName, onValueChange = { businessName = it.take(100) }, label = { Text("शॉप / प्रेस का नाम *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = ownerName, onValueChange = { ownerName = it.take(80) }, label = { Text("मालिक का नाम") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = phone, onValueChange = { phone = it.take(20) }, label = { Text("WhatsApp फ़ोन *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.weight(1f))
            }
            Text("देश (Country):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PrintLocationMatcher.supportedCountries.forEach { c ->
                    FilterChip(selected = country.equals(c, ignoreCase = true), onClick = { country = c }, label = { Text(c) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = city, onValueChange = { city = it.take(60) }, label = { Text("शहर / मार्केट *") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = state, onValueChange = { state = it.take(36) }, label = { Text("राज्य / Region") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pincode,
                    onValueChange = { pincode = PrintLocationMatcher.normalizePostalCode(it) },
                    label = { Text("पिनकोड / ZIP / पोस्टकोड *") },
                    placeholder = { Text("302001 / 75001") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("operator_pincode_input")
                )
                OutlinedTextField(
                    value = turnaround,
                    onValueChange = { turnaround = it.take(36) },
                    label = { Text("डिलीवरी समय (24 घंटे)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedButton(
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        val found = readLastKnownCoarseGeoPoint(context)
                        if (found != null) {
                            shopGeoPoint = found
                            onShowMessage("शॉप लोकेशन कैप्चर हुई ✓")
                        } else {
                            onShowMessage("GPS उपलब्ध नहीं है — पिनकोड / ZIP जरूर भरें।")
                        }
                    } else {
                        shopGpsLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("operator_save_gps_button")
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (shopGeoPoint != null && shopGeoPoint!!.isValid()) {
                        "शॉप की लाइव लोकेशन सेव है ✓ (अपडेट करें)"
                    } else {
                        "मेरी शॉप की लोकेशन जोड़ें (आस-पास के ग्राहक मिलेंगे)"
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text("डिलीवरी / पिकअप विकल्प:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = supportsPickup,
                    onClick = {
                        if (supportsPickup && !supportsLocalDelivery) return@FilterChip
                        supportsPickup = !supportsPickup
                    },
                    label = { Text("दुकान से पिकअप (₹0)") }
                )
                FilterChip(
                    selected = supportsLocalDelivery,
                    onClick = {
                        if (supportsLocalDelivery && !supportsPickup) return@FilterChip
                        supportsLocalDelivery = !supportsLocalDelivery
                    },
                    label = { Text("लोकल डिलीवरी उपलब्ध") }
                )
            }
            Text("उपलब्ध मशीनें / सेवाएँ चुनें:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PrintPartnerCategory.entries.forEach { cat ->
                    val checked = cat.id in selectedServices
                    FilterChip(
                        selected = checked,
                        onClick = {
                            selectedServices = if (checked && selectedServices.size > 1) selectedServices - cat.id
                            else selectedServices + cat.id
                        },
                        label = { Text(cat.shortLabel) }
                    )
                }
            }
            OutlinedTextField(value = rates, onValueChange = { rates = it.take(80) }, label = { Text("शुरुआती दरें") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = machines, onValueChange = { machines = it.take(180) }, label = { Text("मशीन विवरण (जैसे Solvent 10ft / Epson / Bambu 3D)") }, maxLines = 2, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    if (businessName.isNotBlank() && phone.length >= 7 && city.isNotBlank()) {
                        val encodedState = PrintLocationMatcher.encodeStateAndCountry(state, country)
                        val encodedTurnaround = PrintLocationMatcher.encodeTurnaroundWithModes(turnaround, supportsPickup, supportsLocalDelivery)
                        val encodedMachines = PrintLocationMatcher.encodeGeoIntoMachineDetails(machines, shopGeoPoint)
                        onSaveProfile(businessName, ownerName, phone, city, encodedState, pincode, selectedServices.toList(), rates, encodedTurnaround, encodedMachines)
                    } else {
                        onShowMessage("कृपया शॉप का नाम, वैध फ़ोन और शहर ज़रूर भरें।")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_operator_profile_button")
            ) {
                Text(if (existingProfile == null) "ऑपरेटर रजिस्टर करें (Admin वेरिफ़िकेशन हेतु)" else "शॉप विवरण अपडेट करें", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (incomingOrders.isNotEmpty()) {
        Text("आने वाले ग्राहक ऑर्डर (${incomingOrders.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        incomingOrders.forEach { order ->
            var quoteInput by remember(order.orderId, order.estimatedTotalInr) { mutableStateOf(order.estimatedTotalInr.toString()) }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${order.designTitle} • ${order.status.labelHindi}", fontWeight = FontWeight.Bold)
                    Text("ग्राहक: ${order.customerName} (${order.customerPhone}) • ${order.customerCity}", style = MaterialTheme.typography.bodySmall)
                    if (order.deliveryAddress.isNotBlank()) {
                        Text("डिलीवरी/पिकअप: ${order.deliveryAddress}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("साइज़: ${order.sizeSpec} • Qty: ${order.quantity}", style = MaterialTheme.typography.bodySmall)
                    val split = PrintCommissionPolicy.calculateOrderSplit(quoteInput.toIntOrNull() ?: order.estimatedTotalInr, order.commissionPercent)
                    Text(
                        "कुल: ₹${split.grossAmountInr} • प्लेटफ़ॉर्म शुल्क (${split.commissionPercent}%): ₹${split.commissionAmountInr} • आपका नेट: ₹${split.operatorPayoutInr}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF15803D)
                    )
                    if (order.status == PrintOrderStatus.PENDING) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = quoteInput,
                                onValueChange = { quoteInput = it.filter(Char::isDigit).take(7) },
                                label = { Text("पक्की कीमत (₹)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = { onUpdateOrder(order.orderId, PrintOrderStatus.QUOTED, quoteInput.toIntOrNull()) }) {
                                Text("कोट भेजें")
                            }
                        }
                    } else if (order.status == PrintOrderStatus.ACCEPTED) {
                        Button(onClick = { onUpdateOrder(order.orderId, PrintOrderStatus.PRINTING, null) }) {
                            Text("प्रिंटिंग शुरू करें")
                        }
                    } else if (order.status == PrintOrderStatus.PRINTING) {
                        Button(onClick = { onUpdateOrder(order.orderId, PrintOrderStatus.READY, null) }) {
                            Text("ऑर्डर तैयार है")
                        }
                    } else if (order.status == PrintOrderStatus.READY) {
                        Button(onClick = { onUpdateOrder(order.orderId, PrintOrderStatus.COMPLETED, null) }) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("डिलीवर / पूर्ण")
                        }
                    }
                    if (order.status == PrintOrderStatus.COMPLETED) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (order.settlementStatus == com.example.model.PrintSettlementStatus.PAID) {
                                Color(0xFFECFDF5)
                            } else {
                                Color(0xFFFFFBEB)
                            }
                        ) {
                            Text(
                                text = "सेटलमेंट: ${order.settlementStatus.labelHindi}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (order.settlementStatus == com.example.model.PrintSettlementStatus.PAID) {
                                    Color(0xFF065F46)
                                } else {
                                    Color(0xFF92400E)
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OperatorPayoutLedgerCard(
    summary: com.example.model.OperatorPayoutSummary,
    effectiveCommissionPercent: Int,
    isCustomCommission: Boolean,
    studioPlanActive: Boolean,
    studioPlanSeats: Int,
    isFreePromoActive: Boolean = false
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("operator_payout_ledger_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("आपकी कमाई व पेआउट खाता", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (studioPlanActive) Color(0xFFECFDF5) else MaterialTheme.colorScheme.surface
                ) {
                    Text(
                        text = when {
                            isFreePromoActive -> "Admin Offer: Studio FREE ✓"
                            studioPlanActive -> "Studio Pro ($studioPlanSeats डिवाइस) ✓"
                            else -> "फ्री ऑर्डर मोड"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (studioPlanActive) Color(0xFF065F46) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = "लागू प्लेटफ़ॉर्म कमीशन: $effectiveCommissionPercent%${if (isCustomCommission) " (कस्टम Admin दर)" else " (स्टैंडर्ड दर)"} • कुल ऑर्डर: ${summary.totalOrders} (पूर्ण: ${summary.completedOrders})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("नेट कमाई", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹${summary.netPayoutCompletedInr}", fontWeight = FontWeight.ExtraBold, color = Color(0xFF15803D))
                    }
                }
                Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFFFFBEB), modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("पेआउट बाकी", style = MaterialTheme.typography.labelSmall, color = Color(0xFF92400E))
                        Text("₹${summary.pendingSettlementInr}", fontWeight = FontWeight.ExtraBold, color = Color(0xFFB45309))
                    }
                }
                Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFECFDF5), modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("प्राप्त पेआउट", style = MaterialTheme.typography.labelSmall, color = Color(0xFF065F46))
                        Text("₹${summary.paidSettlementInr}", fontWeight = FontWeight.ExtraBold, color = Color(0xFF15803D))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlaceOrderDialog(
    matched: MatchedPrintOperator,
    defaultName: String,
    defaultPhone: String,
    defaultCity: String,
    defaultPostalCode: String,
    designTitle: String,
    sizeSpec: String,
    commissionPercent: Int,
    onDismiss: () -> Unit,
    onSubmit: (name: String, phone: String, city: String, address: String, catId: String, qty: Int, estTotal: Int, notes: String) -> Unit
) {
    val operator = matched.operator
    val initialMode = when {
        matched.supportsPickup -> MarketplaceFulfillmentMode.SELF_PICKUP
        else -> MarketplaceFulfillmentMode.LOCAL_DELIVERY
    }
    var name by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf(defaultPhone) }
    var city by remember { mutableStateOf(defaultCity) }
    var postalCode by remember { mutableStateOf(defaultPostalCode.ifBlank { operator.pincode }) }
    var address by remember { mutableStateOf("") }
    var fulfillmentMode by remember { mutableStateOf(initialMode) }
    var qtyText by remember { mutableStateOf("100") }
    var notes by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf(operator.serviceCategories().firstOrNull() ?: PrintPartnerCategory.FLEX_BANNER) }

    val qty = qtyText.toIntOrNull()?.coerceIn(1, 10000) ?: 1
    val estTotal = PrintCommissionPolicy.estimateJobInr(selectedCat, qty, 72f, 36f)
    val split = PrintCommissionPolicy.calculateOrderSplit(estTotal, commissionPercent)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("प्रिंट ऑर्डर: ${operator.businessName}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("डिज़ाइन: $designTitle • 📍 ${matched.badgeHindi}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    operator.serviceCategories().forEach { cat ->
                        FilterChip(selected = selectedCat == cat, onClick = { selectedCat = cat }, label = { Text(cat.shortLabel) })
                    }
                }
                Text("डिलीवरी / पिकअप तरीका:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (matched.supportsPickup) {
                        FilterChip(
                            selected = fulfillmentMode == MarketplaceFulfillmentMode.SELF_PICKUP,
                            onClick = { fulfillmentMode = MarketplaceFulfillmentMode.SELF_PICKUP },
                            label = { Text(MarketplaceFulfillmentMode.SELF_PICKUP.shortLabel) }
                        )
                    }
                    if (matched.supportsLocalDelivery) {
                        FilterChip(
                            selected = fulfillmentMode == MarketplaceFulfillmentMode.LOCAL_DELIVERY,
                            onClick = { fulfillmentMode = MarketplaceFulfillmentMode.LOCAL_DELIVERY },
                            label = { Text(MarketplaceFulfillmentMode.LOCAL_DELIVERY.shortLabel) }
                        )
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it.take(80) }, label = { Text("आपका नाम *") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it.take(20) }, label = { Text("मोबाइल / WhatsApp *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true)
                OutlinedTextField(value = city, onValueChange = { city = it.take(60) }, label = { Text("शहर *") }, singleLine = true)
                OutlinedTextField(
                    value = postalCode,
                    onValueChange = { postalCode = PrintLocationMatcher.normalizePostalCode(it) },
                    label = { Text("पिनकोड / ZIP कोड") },
                    singleLine = true
                )
                if (fulfillmentMode == MarketplaceFulfillmentMode.LOCAL_DELIVERY) {
                    OutlinedTextField(value = address, onValueChange = { address = it.take(180) }, label = { Text("लोकल डिलीवरी पता") }, maxLines = 2)
                }
                OutlinedTextField(value = qtyText, onValueChange = { qtyText = it.filter(Char::isDigit).take(5) }, label = { Text("मात्रा (Qty)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(value = notes, onValueChange = { notes = it.take(240) }, label = { Text("विशेष निर्देश (मटेरियल/फिनिश)") }, maxLines = 2)
                HorizontalDivider()
                Text(
                    "अनुमानित कुल: ₹${split.grossAmountInr}\nप्लेटफ़ॉर्म सुरक्षा शुल्क (${split.commissionPercent}%): ₹${split.commissionAmountInr}\nऑपरेटर हिस्सा: ₹${split.operatorPayoutInr}\n${fulfillmentMode.labelHindi}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.length >= 7 && city.isNotBlank()) {
                        val finalAddress = PrintLocationMatcher.formatDeliveryAddressPayload(
                            mode = fulfillmentMode,
                            rawAddress = address,
                            postalCode = postalCode
                        )
                        onSubmit(name, phone, city, finalAddress, selectedCat.id, qty, estTotal, notes)
                    }
                }
            ) { Text("ऑर्डर भेजें") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("बंद करें") }
        }
    )
}
