package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.FirestorePrintMarketplaceRepository
import com.example.model.AdminGlobalConfigState
import com.example.model.OperatorPricingPolicy
import com.example.model.PrintCommissionPolicy
import com.example.model.PrintLocationMatcher
import com.example.model.PrintOperatorProfile
import com.example.model.PrintOperatorStatus
import com.example.model.PrintOrderStatus
import com.example.model.PrintSettlementStatus
import kotlinx.coroutines.launch

@Composable
fun AdminMarketplacePanel(
    globalConfig: AdminGlobalConfigState,
    isSavingConfig: Boolean,
    onSaveGlobalConfig: (AdminGlobalConfigState) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repo = remember(context) { FirestorePrintMarketplaceRepository(context.applicationContext) }
    val scope = rememberCoroutineScope()
    val allOperators by repo.observeAllOperatorsForAdmin().collectAsState(initial = emptyList())
    val allOrders by repo.observeAllOrdersForAdmin().collectAsState(initial = emptyList())

    var draftCommission by remember(globalConfig.extraFlagsJson) {
        mutableIntStateOf(globalConfig.printCommissionPercent())
    }
    var draftOpBase by remember(globalConfig.extraFlagsJson) {
        mutableIntStateOf(globalConfig.operatorBaseMonthlyInr())
    }
    var draftOpExtra by remember(globalConfig.extraFlagsJson) {
        mutableIntStateOf(globalConfig.operatorExtraDeviceInr())
    }
    var draftOpDodoIds by remember(globalConfig.extraFlagsJson) {
        mutableStateOf(globalConfig.operatorDodoProductIds())
    }
    var draftStudioFreeForAll by remember(globalConfig.extraFlagsJson) {
        mutableStateOf(globalConfig.operatorStudioFreeForAll())
    }
    var adminFeedback by remember { mutableStateOf<String?>(null) }

    val globalPayouts = remember(allOrders) { PrintCommissionPolicy.summarizePayouts(allOrders) }
    val totalGrossAll = allOrders.sumOf { it.estimatedTotalInr }
    val totalCommissionAll = allOrders.sumOf { it.commissionAmountInr }
    val completedOrdersList = remember(allOrders) {
        allOrders.filter { it.status == PrintOrderStatus.COMPLETED }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 0. Instant Admin Toggle: Make 5x Pro Print Studio FREE for ALL Print Operators
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (draftStudioFreeForAll) Color(0xFFECFDF5) else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            ),
            border = BorderStroke(
                width = 1.5.dp,
                color = if (draftStudioFreeForAll) Color(0xFF10B981) else MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_operator_studio_free_card")
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LockOpen,
                        contentDescription = null,
                        tint = if (draftStudioFreeForAll) Color(0xFF15803D) else MaterialTheme.colorScheme.secondary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "सभी प्रिंटर्स के लिए Studio FREE मोड",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (draftStudioFreeForAll) Color(0xFF065F46) else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (draftStudioFreeForAll) {
                                "चालू है ✓ — सभी प्रिंट ऑपरेटर 5× Pro स्टूडियो व AI टूल्स फ्री में चला सकेंगे"
                            } else {
                                "बंद है — अभी प्रिंटर्स के लिए ऑर्डर लेना फ्री है, लेकिन स्टूडियो के लिए पेड प्लान लगेगा"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (draftStudioFreeForAll) Color(0xFF047857) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = draftStudioFreeForAll,
                        onCheckedChange = { enabled ->
                            draftStudioFreeForAll = enabled
                            onSaveGlobalConfig(
                                globalConfig
                                    .withOperatorStudioFreeForAll(enabled)
                                    .withPrintCommissionPercent(draftCommission)
                                    .withOperatorPricing(draftOpBase, draftOpExtra)
                                    .withOperatorDodoProductIds(draftOpDodoIds)
                            )
                            adminFeedback = if (enabled) {
                                "5× Pro Studio अब सभी प्रिंटर्स के लिए LIVE FREE हो गया ✓"
                            } else {
                                "5× Pro Studio अब वापस पेड प्लान पर लॉक कर दिया गया।"
                            }
                        },
                        modifier = Modifier.testTag("admin_operator_studio_free_toggle")
                    )
                }
            }
        }

        // 1. Live Global Commission & Operator Studio Multi-Device Pricing Control
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Percent, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("डिफ़ॉल्ट कमीशन व स्टूडियो प्लान प्राइसिंग", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "प्रिंटर के लिए ऑर्डर लेना 100% फ्री है — नीचे का प्लान केवल स्टूडियो व एडवांस डिज़ाइन टूल्स के लिए है।",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("डिफ़ॉल्ट कमीशन % (0–35%):", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { draftCommission = (draftCommission - 1).coerceAtLeast(PrintCommissionPolicy.MIN_COMMISSION_PERCENT) }) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease commission")
                    }
                    Text("$draftCommission%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    IconButton(onClick = { draftCommission = (draftCommission + 1).coerceAtMost(PrintCommissionPolicy.MAX_COMMISSION_PERCENT) }) {
                        Icon(Icons.Default.Add, contentDescription = "Increase commission")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("स्टूडियो 1 डिवाइस बेस (₹/माह):", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { draftOpBase = (draftOpBase - 10).coerceAtLeast(0) }) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease base price")
                    }
                    Text("₹$draftOpBase", fontWeight = FontWeight.Bold)
                    IconButton(onClick = { draftOpBase = (draftOpBase + 10).coerceAtMost(10000) }) {
                        Icon(Icons.Default.Add, contentDescription = "Increase base price")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("प्रति अतिरिक्त डिवाइस (+₹/माह):", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { draftOpExtra = (draftOpExtra - 10).coerceAtLeast(0) }) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease extra device price")
                    }
                    Text("+₹$draftOpExtra", fontWeight = FontWeight.Bold)
                    IconButton(onClick = { draftOpExtra = (draftOpExtra + 10).coerceAtMost(5000) }) {
                        Icon(Icons.Default.Add, contentDescription = "Increase extra device price")
                    }
                }
                Text(
                    text = "स्टूडियो स्लैब: 1=₹$draftOpBase | 2=₹${draftOpBase + draftOpExtra} | 3=₹${draftOpBase + draftOpExtra * 2} | 4=₹${draftOpBase + draftOpExtra * 3} | 5=₹${draftOpBase + draftOpExtra * 4}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Live KPI strip for Orders, Commission, Pending & Paid Payouts
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AdminMiniKpi("ऑर्डर", "${allOrders.size}", Modifier.weight(1f))
                    AdminMiniKpi("कुल ₹", "₹$totalGrossAll", Modifier.weight(1f))
                    AdminMiniKpi("कमीशन आय", "₹$totalCommissionAll", Modifier.weight(1f), accent = Color(0xFF15803D))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AdminMiniKpi("पेआउट बाकी", "₹${globalPayouts.pendingSettlementInr}", Modifier.weight(1f), accent = Color(0xFFB45309))
                    AdminMiniKpi("भुगतान पूर्ण", "₹${globalPayouts.paidSettlementInr}", Modifier.weight(1f), accent = Color(0xFF15803D))
                    AdminMiniKpi(
                        "Studio Pro",
                        "${allOperators.count { it.studioPlanActive }}/${allOperators.size}",
                        Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = draftOpDodoIds,
                    onValueChange = { draftOpDodoIds = it.take(600) },
                    label = { Text("ऑपरेटर स्टूडियो Dodo Product IDs (1–5 डिवाइस)") },
                    placeholder = { Text("op1:pdt_...;op2:pdt_...;op3:pdt_...;op4:pdt_...;op5:pdt_...") },
                    supportingText = { Text("${draftOpDodoIds.length}/600 • केवल स्टूडियो अनलॉक करने के लिए भुगतान") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_operator_dodo_ids_input")
                )
                Button(
                    onClick = {
                        onSaveGlobalConfig(
                            globalConfig
                                .withOperatorStudioFreeForAll(draftStudioFreeForAll)
                                .withPrintCommissionPercent(draftCommission)
                                .withOperatorPricing(draftOpBase, draftOpExtra)
                                .withOperatorDodoProductIds(draftOpDodoIds)
                        )
                    },
                    enabled = !isSavingConfig,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_save_commission_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("कमीशन व स्टूडियो प्लान लाइव सेव करें ($draftCommission%)", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (!adminFeedback.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFECFDF5),
                border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(adminFeedback.orEmpty(), style = MaterialTheme.typography.bodySmall, color = Color(0xFF065F46), modifier = Modifier.weight(1f))
                    TextButton(onClick = { adminFeedback = null }) {
                        Text("OK")
                    }
                }
            }
        }

        // 2. Per-Operator Full Management Card (Approve/Suspend + Per-Operator Commission % + Studio Pro Plan Toggle + Stats)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("रजिस्टर्ड प्रिंटर / ऑपरेटर कंट्रोल (${allOperators.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                if (allOperators.isEmpty()) {
                    Text("अभी कोई ऑपरेटर रजिस्टर्ड नहीं है।", style = MaterialTheme.typography.bodySmall)
                } else {
                    allOperators.forEach { op ->
                        val opOrders = remember(allOrders, op.ownerUid) {
                            allOrders.filter { it.operatorUid == op.ownerUid }
                        }
                        val opSummary = remember(opOrders) { PrintCommissionPolicy.summarizePayouts(opOrders) }
                        AdminOperatorControlCard(
                            operator = op,
                            globalDefaultCommission = draftCommission,
                            summary = opSummary,
                            onApprove = {
                                scope.launch {
                                    repo.adminSetOperatorStatus(op.operatorId, PrintOperatorStatus.APPROVED)
                                        .onSuccess { adminFeedback = "${op.businessName} स्वीकृत (Approved) ✓" }
                                        .onFailure { adminFeedback = it.localizedMessage }
                                }
                            },
                            onSuspend = {
                                scope.launch {
                                    repo.adminSetOperatorStatus(op.operatorId, PrintOperatorStatus.SUSPENDED)
                                        .onSuccess { adminFeedback = "${op.businessName} सस्पेंड किया गया।" }
                                        .onFailure { adminFeedback = it.localizedMessage }
                                }
                            },
                            onSaveCustomCommission = { customPct ->
                                scope.launch {
                                    repo.adminUpdateOperatorCommission(op.operatorId, customPct)
                                        .onSuccess {
                                            adminFeedback = if (customPct == null) {
                                                "${op.businessName}: ग्लोबल कमीशन ($draftCommission%) लागू ✓"
                                            } else {
                                                "${op.businessName}: कस्टम कमीशन $customPct% सेव हुआ ✓"
                                            }
                                        }
                                        .onFailure { adminFeedback = it.localizedMessage }
                                }
                            },
                            onSaveStudioPlan = { active, seats ->
                                scope.launch {
                                    repo.adminSetOperatorStudioPlan(op.operatorId, active, seats)
                                        .onSuccess {
                                            adminFeedback = if (active) {
                                                "${op.businessName}: Studio Pro चालू ($seats डिवाइस) ✓"
                                            } else {
                                                "${op.businessName}: फ्री ऑर्डर मोड पर सेट किया गया।"
                                            }
                                        }
                                        .onFailure { adminFeedback = it.localizedMessage }
                                }
                            }
                        )
                    }
                }
            }
        }

        // 3. Payout Settlement Queue (Completed Orders)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_payout_settlement_card")
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Color(0xFF15803D))
                    Text("पेआउट सेटलमेंट (पूर्ण ऑर्डर: ${completedOrdersList.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                if (completedOrdersList.isEmpty()) {
                    Text("अभी कोई पूर्ण (Completed) ऑर्डर सेटलमेंट के लिए उपलब्ध नहीं है।", style = MaterialTheme.typography.bodySmall)
                } else {
                    completedOrdersList.forEach { order ->
                        val isPaid = order.settlementStatus == PrintSettlementStatus.PAID
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isPaid) Color(0xFFECFDF5) else Color(0xFFFFFBEB),
                            border = BorderStroke(1.dp, if (isPaid) Color(0xFF10B981).copy(alpha = 0.4f) else Color(0xFFF59E0B).copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${order.operatorName} • ${order.designTitle}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(
                                        "कुल ₹${order.estimatedTotalInr} • कमीशन (${order.commissionPercent}%): ₹${order.commissionAmountInr} • देय: ₹${order.operatorPayoutInr}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (isPaid) {
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                repo.adminSetOrderSettlement(order.orderId, PrintSettlementStatus.PENDING)
                                                    .onSuccess { adminFeedback = "ऑर्डर दोबारा 'पेआउट बाकी' मार्क हुआ।" }
                                                    .onFailure { adminFeedback = it.localizedMessage }
                                            }
                                        },
                                        modifier = Modifier.testTag("admin_settlement_undo_${order.orderId}")
                                    ) {
                                        Text("Paid ✓")
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                repo.adminSetOrderSettlement(order.orderId, PrintSettlementStatus.PAID)
                                                    .onSuccess { adminFeedback = "₹${order.operatorPayoutInr} पेआउट Paid मार्क हुआ ✓" }
                                                    .onFailure { adminFeedback = it.localizedMessage }
                                            }
                                        },
                                        modifier = Modifier.testTag("admin_settlement_pay_${order.orderId}")
                                    ) {
                                        Text("Paid मार्क करें")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMiniKpi(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.onSurface
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = accent, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun AdminOperatorControlCard(
    operator: PrintOperatorProfile,
    globalDefaultCommission: Int,
    summary: com.example.model.OperatorPayoutSummary,
    onApprove: () -> Unit,
    onSuspend: () -> Unit,
    onSaveCustomCommission: (Int?) -> Unit,
    onSaveStudioPlan: (active: Boolean, seats: Int) -> Unit
) {
    var draftCustomCommission by remember(operator.operatorId, operator.customCommissionPercent, globalDefaultCommission) {
        mutableIntStateOf(operator.effectiveCommissionPercent(globalDefaultCommission))
    }
    var draftStudioActive by remember(operator.operatorId, operator.studioPlanActive) {
        mutableStateOf(operator.studioPlanActive)
    }
    var draftSeats by remember(operator.operatorId, operator.studioPlanSeats) {
        mutableIntStateOf(OperatorPricingPolicy.clampDevices(operator.studioPlanSeats))
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_operator_card_${operator.operatorId}")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(operator.businessName, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(operator.status.labelHindi, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
            val pinText = if (operator.pincode.isNotBlank()) " - ${operator.pincode}" else ""
            val hasGps = PrintLocationMatcher.extractGeoTag(operator.machineDetails) != null
            val cleanMachines = PrintLocationMatcher.stripGeoTag(operator.machineDetails)
            Text(
                "${operator.city}, ${operator.state}$pinText • ${operator.phone}${if (hasGps) " • GPS ✓" else ""}",
                style = MaterialTheme.typography.bodySmall
            )
            Text("मशीन: ${cleanMachines.ifBlank { operator.serviceIds.joinToString(", ") }}", style = MaterialTheme.typography.labelSmall)
            Text(
                text = "ऑर्डर: ${summary.totalOrders} (पूर्ण: ${summary.completedOrders}) • कमीशन आय: ₹${summary.commissionCompletedInr} • बाकी पेआउट: ₹${summary.pendingSettlementInr}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF15803D)
            )

            // Approve / Suspend Row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (operator.status != PrintOperatorStatus.APPROVED) {
                    Button(onClick = onApprove, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Approve ✓")
                    }
                }
                if (operator.status != PrintOperatorStatus.SUSPENDED) {
                    OutlinedButton(onClick = onSuspend, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Suspend")
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            // Per-Operator Custom Commission Override
            val isCustom = operator.customCommissionPercent != null
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isCustom) "कस्टम कमीशन: ${operator.customCommissionPercent}%" else "कमीशन: ग्लोबल ($globalDefaultCommission%)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("सिर्फ़ इस प्रिंटर के लिए अलग दर", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { draftCustomCommission = (draftCustomCommission - 1).coerceAtLeast(PrintCommissionPolicy.MIN_COMMISSION_PERCENT) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease operator commission")
                }
                Text("$draftCustomCommission%", fontWeight = FontWeight.ExtraBold)
                IconButton(onClick = { draftCustomCommission = (draftCustomCommission + 1).coerceAtMost(PrintCommissionPolicy.MAX_COMMISSION_PERCENT) }) {
                    Icon(Icons.Default.Add, contentDescription = "Increase operator commission")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onSaveCustomCommission(draftCustomCommission) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("कमीशन सेव ($draftCustomCommission%)")
                }
                if (isCustom) {
                    TextButton(onClick = { onSaveCustomCommission(null) }) {
                        Text("ग्लोबल करें")
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            // Studio Pro Access Grant/Revoke + Device Seats (1..5)
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Studio Pro एक्सेस", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text(
                        if (draftStudioActive) "स्टूडियो व AI डिज़ाइनर अनलॉक ($draftSeats डिवाइस)" else "सिर्फ़ फ्री ऑर्डर मोड चालू",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = draftStudioActive,
                    onCheckedChange = { draftStudioActive = it },
                    modifier = Modifier.testTag("admin_operator_studio_switch_${operator.operatorId}")
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("अनुमत डिवाइस सीट (1–5):", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                IconButton(onClick = { draftSeats = (draftSeats - 1).coerceAtLeast(OperatorPricingPolicy.MIN_DEVICES) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease seats")
                }
                Text("$draftSeats", fontWeight = FontWeight.ExtraBold)
                IconButton(onClick = { draftSeats = (draftSeats + 1).coerceAtMost(OperatorPricingPolicy.MAX_DEVICES) }) {
                    Icon(Icons.Default.Add, contentDescription = "Increase seats")
                }
                Button(
                    onClick = { onSaveStudioPlan(draftStudioActive, draftSeats) },
                    modifier = Modifier.testTag("admin_operator_studio_save_${operator.operatorId}")
                ) {
                    Text("लागू")
                }
            }
        }
    }
}
