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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.FirestorePrintMarketplaceRepository
import com.example.model.AdminGlobalConfigState
import com.example.model.PrintCommissionPolicy
import com.example.model.PrintOperatorStatus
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
    val totalGross = allOrders.sumOf { it.estimatedTotalInr }
    val totalCommission = allOrders.sumOf { it.commissionAmountInr }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Live Commission & Operator Multi-Device Pricing Control
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Percent, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("कमीशन व ऑपरेटर मल्टी-डिवाइस प्राइसिंग", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("प्रोडक्ट कमीशन % (अधिकतम 35%):", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { draftCommission = (draftCommission - 1).coerceAtLeast(PrintCommissionPolicy.MIN_COMMISSION_PERCENT) }) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease commission")
                    }
                    Text("$draftCommission%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    IconButton(onClick = { draftCommission = (draftCommission + 1).coerceAtMost(PrintCommissionPolicy.MAX_COMMISSION_PERCENT) }) {
                        Icon(Icons.Default.Add, contentDescription = "Increase commission")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("ऑपरेटर 1 डिवाइस बेस (₹/माह):", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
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
                    text = "स्लैब: 1=₹$draftOpBase | 2=₹${draftOpBase + draftOpExtra} | 3=₹${draftOpBase + draftOpExtra * 2} | 4=₹${draftOpBase + draftOpExtra * 3} | 5=₹${draftOpBase + draftOpExtra * 4}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "कुल ऑर्डर: ${allOrders.size} • कुल बिज़नेस: ₹$totalGross • आपकी कुल कमीशन आय: ₹$totalCommission",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF15803D)
                )
                OutlinedTextField(
                    value = draftOpDodoIds,
                    onValueChange = { draftOpDodoIds = it.take(600) },
                    label = { Text("ऑपरेटर Dodo Product IDs (1–5 डिवाइस)") },
                    placeholder = { Text("op1:pdt_...;op2:pdt_...;op3:pdt_...;op4:pdt_...;op5:pdt_... (या op1_3m:pdt_...)") },
                    supportingText = { Text("${draftOpDodoIds.length}/600 • ऑपरेटर सीधे Dodo से अपना 1–5 डिवाइस प्लान खरीद सकेंगे") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_operator_dodo_ids_input")
                )
                Button(
                    onClick = {
                        onSaveGlobalConfig(
                            globalConfig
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
                    Text("कमीशन व ऑपरेटर प्लान लाइव सेव करें ($draftCommission%)", fontWeight = FontWeight.Bold)
                }
            }
        }

        // 2. Operator Approval Queue
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("रजिस्टर्ड फ्लेक्स / 3D / प्रेस ऑपरेटर्स (${allOperators.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                if (allOperators.isEmpty()) {
                    Text("अभी कोई ऑपरेटर रजिस्टर्ड नहीं है।", style = MaterialTheme.typography.bodySmall)
                } else {
                    allOperators.forEach { op ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(op.businessName, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(op.status.labelHindi, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                                val pinText = if (op.pincode.isNotBlank()) " - ${op.pincode}" else ""
                                val hasGps = com.example.model.PrintLocationMatcher.extractGeoTag(op.machineDetails) != null
                                val cleanMachines = com.example.model.PrintLocationMatcher.stripGeoTag(op.machineDetails)
                                Text("${op.city}, ${op.state}$pinText • ${op.phone}${if (hasGps) " • GPS ✓" else ""}", style = MaterialTheme.typography.bodySmall)
                                Text("मशीन: ${cleanMachines.ifBlank { op.serviceIds.joinToString(", ") }}", style = MaterialTheme.typography.labelSmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (op.status != PrintOperatorStatus.APPROVED) {
                                        Button(
                                            onClick = { scope.launch { repo.adminSetOperatorStatus(op.operatorId, PrintOperatorStatus.APPROVED) } },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Approve ✓")
                                        }
                                    }
                                    if (op.status != PrintOperatorStatus.SUSPENDED) {
                                        OutlinedButton(
                                            onClick = { scope.launch { repo.adminSetOperatorStatus(op.operatorId, PrintOperatorStatus.SUSPENDED) } },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Suspend")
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
}
