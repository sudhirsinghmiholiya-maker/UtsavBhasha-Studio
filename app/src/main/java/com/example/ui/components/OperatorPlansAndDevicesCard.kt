package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.FirestoreDeviceSessionManager
import com.example.model.MerchantUpiConfig
import com.example.model.OperatorPricingPolicy
import com.example.model.PricingRegion
import com.example.model.UserAccountRole
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

/**
 * Role selector (Customer vs Print Operator/Partner), Multi-Device Seat Pricing (1..5 devices),
 * and live Firestore-backed Active Devices manager with remote device logout.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OperatorPlansAndDevicesCard(
    currentRole: UserAccountRole,
    currentDeviceSeats: Int,
    baseMonthlyInr: Int,
    extraPerDeviceInr: Int,
    commissionPercent: Int,
    operatorDodoProductIds: String = "",
    customerName: String = "",
    customerEmail: String = "",
    isSignedIn: Boolean,
    onRoleAndSeatsSaved: (UserAccountRole, Int) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sessionMgr = remember(context) { FirestoreDeviceSessionManager(context.applicationContext) }
    val uid = remember(isSignedIn) {
        runCatching { Firebase.auth.currentUser?.uid.orEmpty() }.getOrDefault("")
    }
    val localDeviceId = remember { sessionMgr.getOrCreateDeviceId(context) }
    val activeDevices by sessionMgr.observeActiveDevices(uid).collectAsState(initial = emptyList())

    var draftRole by remember(currentRole) { mutableStateOf(currentRole) }
    var draftSeats by remember(currentDeviceSeats) { mutableIntStateOf(OperatorPricingPolicy.clampDevices(currentDeviceSeats)) }
    var selectedMonths by remember { mutableIntStateOf(1) }
    var isSaving by remember { mutableStateOf(false) }

    val totalCycleInr = OperatorPricingPolicy.calculateCycleInr(
        deviceCount = draftSeats,
        months = selectedMonths,
        baseMonthlyInr = baseMonthlyInr,
        extraPerDeviceInr = extraPerDeviceInr
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("operator_plans_devices_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Devices, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text("खाते का प्रकार व मल्टी-डिवाइस ऑपरेटर प्लान", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("ग्राहक (डिज़ाइन + ऑर्डर) या प्रिंट ऑपरेटर (प्रो RIP + डायरेक्ट प्रिंटिंग)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // 1. User Role Selector
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                UserAccountRole.entries.forEach { role ->
                    val selected = draftRole == role
                    Surface(
                        onClick = { draftRole = role },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_card_${role.id}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(
                                    if (role == UserAccountRole.CUSTOMER) Icons.Default.Person else Icons.Default.Print,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(role.shortLabel, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            }
                            Text(role.descriptionHindi, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // 2. Operator Multi-Device Plan Pricing Table (1..5 devices)
            if (draftRole == UserAccountRole.PRINT_OPERATOR) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                Text(
                    text = "स्टूडियो व एडवांस टूल्स प्लान (ऑर्डर लेना 100% फ्री • कमीशन: $commissionPercent%)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (seats in OperatorPricingPolicy.MIN_DEVICES..OperatorPricingPolicy.MAX_DEVICES) {
                        val price = OperatorPricingPolicy.calculateMonthlyInr(seats, baseMonthlyInr, extraPerDeviceInr)
                        FilterChip(
                            selected = draftSeats == seats,
                            onClick = { draftSeats = seats },
                            label = { Text("$seats डिवाइस • ₹$price/माह") },
                            modifier = Modifier.testTag("operator_seat_chip_$seats")
                        )
                    }
                }

                // Billing cycle pills
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1 to "1 माह", 3 to "3 माह (10% छूट)", 12 to "1 साल (20% छूट)").forEach { (m, label) ->
                        FilterChip(
                            selected = selectedMonths == m,
                            onClick = { selectedMonths = m },
                            label = { Text(label) }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFECFDF5),
                    border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "${OperatorPricingPolicy.deviceTierLabelHindi(draftSeats)} — कुल ₹$totalCycleInr (${selectedMonths} माह)",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF065F46)
                        )
                        Text(
                            text = "✓ Corel/PS-स्तर लेयर स्टूडियो  ✓ हाई-DPI Bleed/Crop RIP PDF  ✓ Wi-Fi/USB डायरेक्ट प्रिंट  ✓ एडवांस AI डायरेक्टर",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF047857)
                        )
                        Text(
                            text = "नोट: प्रति अतिरिक्त डिवाइस केवल +₹$extraPerDeviceInr/माह जुड़ता है। Print Hub ऑर्डर पर प्लेटफ़ॉर्म कमीशन: $commissionPercent%।",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF065F46)
                        )
                    }
                }

                val operatorCheckoutUrl = remember(operatorDodoProductIds, draftSeats, selectedMonths, customerName, customerEmail, uid) {
                    MerchantUpiConfig.resolveOperatorDodoCheckoutUrl(
                        configuredOperatorIds = operatorDodoProductIds,
                        deviceCount = draftSeats,
                        cycleMonths = selectedMonths,
                        customerName = customerName,
                        customerEmail = customerEmail,
                        customerUid = uid,
                        pricingRegion = PricingRegion.INDIA_INR
                    )
                }
                OutlinedButton(
                    onClick = {
                        if (operatorCheckoutUrl == null) {
                            onShowMessage("ऑपरेटर Dodo Product ID अभी Admin पैनल → Print Hub में सेट नहीं है।")
                        } else {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(operatorCheckoutUrl)))
                            }.onFailure {
                                onShowMessage("ब्राउज़र चेकआउट खोलने में समस्या आई।")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("operator_dodo_checkout_button")
                ) {
                    Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (operatorCheckoutUrl != null) {
                            "Dodo से ऑपरेटर प्लान पे करें (₹$totalCycleInr)"
                        } else {
                            "Dodo ऑपरेटर पेमेंट (Admin ID लंबित)"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Button(
                onClick = {
                    isSaving = true
                    scope.launch {
                        if (isSignedIn) {
                            sessionMgr.registerCurrentDevice(context, draftRole, draftSeats).fold(
                                onSuccess = {
                                    onRoleAndSeatsSaved(draftRole, draftSeats)
                                    onShowMessage("रोल व $draftSeats डिवाइस सीमा सेव हुई ✓")
                                },
                                onFailure = { err ->
                                    onShowMessage(err.localizedMessage ?: "डिवाइस सेव विफल रहा।")
                                }
                            )
                        } else {
                            sessionMgr.setLocalRole(context, draftRole)
                            sessionMgr.setLocalDeviceSeats(context, draftSeats)
                            onRoleAndSeatsSaved(draftRole, draftSeats)
                            onShowMessage("मोड लोकली सेव हुआ! क्लाउड सिंक के लिए Google लॉगिन करें।")
                        }
                        isSaving = false
                    }
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_role_and_seats_button")
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    if (draftRole == UserAccountRole.PRINT_OPERATOR) {
                        "प्रिंट ऑपरेटर मोड लागू करें ($draftSeats डिवाइस)"
                    } else {
                        "ग्राहक (Customer) मोड लागू करें"
                    },
                    fontWeight = FontWeight.Bold
                )
            }

            // 3. Active Registered Devices List (Cloud Multi-Device Manager)
            if (isSignedIn && activeDevices.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Text(
                    text = "सक्रिय लॉगिन डिवाइस (${activeDevices.size}/$draftSeats)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                activeDevices.forEach { dev ->
                    val isThis = dev.deviceId == localDeviceId
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${dev.deviceModel}${if (isThis) " (यह फ़ोन)" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text("रोल: ${UserAccountRole.fromId(dev.roleId).shortLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (!isThis) {
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        sessionMgr.removeDevice(uid, dev.deviceId)
                                            .onSuccess { onShowMessage("डिवाइस लॉगआउट किया गया ✓") }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove device", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}
