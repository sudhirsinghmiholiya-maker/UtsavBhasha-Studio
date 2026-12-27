package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.MerchantUpiConfig
import com.example.model.OperatorPricingPolicy
import com.example.model.PricingRegion

/**
 * Shown to Print Operators on Studio and AI Designer tabs when they are on the
 * Free Order-Only plan. Receiving & fulfilling Print Hub orders stays 100% free;
 * using the design Studio, RIP PDF export, and AI tools requires an active
 * multi-device Operator Studio Plan (1..5 devices).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OperatorStudioPaywallCard(
    featureTitle: String,
    commissionPercent: Int,
    baseMonthlyInr: Int,
    extraPerDeviceInr: Int,
    operatorDodoProductIds: String,
    currentSeats: Int,
    customerName: String,
    customerEmail: String,
    customerUid: String,
    onOpenPrintHubOrders: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var draftSeats by remember(currentSeats) {
        mutableIntStateOf(OperatorPricingPolicy.clampDevices(currentSeats))
    }
    var selectedMonths by remember { mutableIntStateOf(1) }

    val cyclePriceInr = OperatorPricingPolicy.calculateCycleInr(
        deviceCount = draftSeats,
        months = selectedMonths,
        baseMonthlyInr = baseMonthlyInr,
        extraPerDeviceInr = extraPerDeviceInr
    )
    val checkoutUrl = remember(
        operatorDodoProductIds,
        draftSeats,
        selectedMonths,
        customerName,
        customerEmail,
        customerUid
    ) {
        MerchantUpiConfig.resolveOperatorDodoCheckoutUrl(
            configuredOperatorIds = operatorDodoProductIds,
            deviceCount = draftSeats,
            cycleMonths = selectedMonths,
            customerName = customerName,
            customerEmail = customerEmail,
            customerUid = customerUid,
            pricingRegion = PricingRegion.INDIA_INR
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .testTag("operator_studio_paywall_card")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Text(
                    text = "$featureTitle — ऑपरेटर पेड प्लान",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFECFDF5),
                    border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF15803D),
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Print Hub से ऑर्डर लेना 100% फ्री (₹0/माह)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF065F46)
                            )
                            Text(
                                text = "शॉप लिस्ट करें, लोकेशन जोड़ें, ग्राहक ऑर्डर स्वीकार करें — केवल ऑर्डर पूरा होने पर $commissionPercent% कमीशन।",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF047857)
                            )
                        }
                    }
                }

                Text(
                    text = "बैनर स्टूडियो, लेयर एडिटर, 300/600 DPI RIP PDF और AI डिज़ाइनर उपयोग करने के लिए अपने डिवाइस के अनुसार ऑपरेटर स्टूडियो प्लान चुनें:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (seats in OperatorPricingPolicy.MIN_DEVICES..OperatorPricingPolicy.MAX_DEVICES) {
                        val monthly = OperatorPricingPolicy.calculateMonthlyInr(seats, baseMonthlyInr, extraPerDeviceInr)
                        FilterChip(
                            selected = draftSeats == seats,
                            onClick = { draftSeats = seats },
                            label = { Text("$seats डिवाइस • ₹$monthly/माह") },
                            modifier = Modifier.testTag("paywall_operator_seat_$seats")
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(1 to "1 माह", 3 to "3 माह (10% छूट)", 12 to "1 साल (20% छूट)").forEach { (months, label) ->
                        FilterChip(
                            selected = selectedMonths == months,
                            onClick = { selectedMonths = months },
                            label = { Text(label) }
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Text(
                    text = "${OperatorPricingPolicy.deviceTierLabelHindi(draftSeats)} — ₹$cyclePriceInr ($selectedMonths माह)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = {
                        if (checkoutUrl == null) {
                            onShowMessage("ऑपरेटर Dodo Product ID अभी Admin पैनल में सेट नहीं है। भुगतान के लिए Admin से संपर्क करें।")
                        } else {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(checkoutUrl)))
                            }.onFailure {
                                onShowMessage("पेमेंट पेज खोलने में समस्या आई।")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("operator_studio_paywall_pay_button")
                ) {
                    Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (checkoutUrl != null) {
                            "स्टूडियो प्लान अनलॉक करें (₹$cyclePriceInr)"
                        } else {
                            "ऑपरेटर स्टूडियो प्लान खरीदें (Admin से सक्रिय कराएँ)"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onOpenPrintHubOrders,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("operator_studio_paywall_open_hub_button")
                ) {
                    Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("फ्री ऑर्डर डैशबोर्ड (Print Hub) खोलें", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
