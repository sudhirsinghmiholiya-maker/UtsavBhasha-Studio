package com.example.ui.components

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.export.QrCodeGenerator

enum class QrSetupMode(val label: String) {
    UPI_PAY("💳 UPI पेमेंट QR"),
    GOOGLE_MAPS("📍 Maps लोकेशन QR"),
    WHATSAPP("💬 WhatsApp QR")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DigitalUpiQrDialog(
    initialMode: QrSetupMode = QrSetupMode.UPI_PAY,
    initialShopName: String,
    initialPhone: String,
    initialAddress: String,
    initialUpiId: String = "",
    onApplyQrToCurrentPoster: (qrUrl: String, qrLabel: String) -> Unit,
    onOpenDigitalVisitingCard: (
        qrUrl: String,
        qrLabel: String,
        shopName: String,
        phone: String,
        address: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var mode by remember { mutableStateOf(initialMode) }
    var shopName by remember { mutableStateOf(initialShopName) }
    var upiId by remember {
        mutableStateOf(
            initialUpiId.ifBlank {
                val digits = initialPhone.filter { it.isDigit() }.takeLast(10)
                if (digits.length == 10) "$digits@ybl" else ""
            }
        )
    }
    var amountInr by remember { mutableStateOf("") }
    var mapsLocation by remember {
        mutableStateOf(
            listOf(initialShopName, initialAddress).filter { it.isNotBlank() }.joinToString(", ")
        )
    }
    var phone by remember { mutableStateOf(initialPhone) }
    var stickerLabel by remember {
        mutableStateOf(
            when (initialMode) {
                QrSetupMode.UPI_PAY -> "Pay UPI 💳"
                QrSetupMode.GOOGLE_MAPS -> "Find Shop 📍"
                QrSetupMode.WHATSAPP -> "WhatsApp 💬"
            }
        )
    }

    val isUpiValid = upiId.isBlank() || QrCodeGenerator.isValidUpiId(upiId)
    val previewUrl = remember(mode, upiId, shopName, amountInr, mapsLocation, phone) {
        when (mode) {
            QrSetupMode.UPI_PAY -> QrCodeGenerator.buildUpiPaymentQrUrl(
                upiId = upiId,
                payeeName = shopName,
                amountInr = amountInr,
                note = "Shop Payment"
            )
            QrSetupMode.GOOGLE_MAPS -> QrCodeGenerator.buildGoogleMapsQrUrl(mapsLocation)
            QrSetupMode.WHATSAPP -> QrCodeGenerator.buildWhatsappQrUrl(phone)
        }
    }
    val canConfirm = when (mode) {
        QrSetupMode.UPI_PAY -> upiId.isNotBlank() && QrCodeGenerator.isValidUpiId(upiId)
        QrSetupMode.GOOGLE_MAPS -> mapsLocation.isNotBlank()
        QrSetupMode.WHATSAPP -> phone.filter { it.isDigit() }.length >= 8
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.QrCode2, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("UPI QR & डिजिटल विज़िटिंग कार्ड", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QrSetupMode.entries.forEach { entry ->
                        FilterChip(
                            selected = mode == entry,
                            onClick = {
                                mode = entry
                                stickerLabel = when (entry) {
                                    QrSetupMode.UPI_PAY -> "Pay UPI 💳"
                                    QrSetupMode.GOOGLE_MAPS -> "Find Shop 📍"
                                    QrSetupMode.WHATSAPP -> "WhatsApp 💬"
                                }
                            },
                            label = { Text(entry.label) },
                            modifier = Modifier.testTag("qr_dialog_mode_${entry.name.lowercase()}")
                        )
                    }
                }

                OutlinedTextField(
                    value = shopName,
                    onValueChange = { shopName = it },
                    label = { Text("दुकान / व्यापार का नाम") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("qr_dialog_shop_name")
                )

                when (mode) {
                    QrSetupMode.UPI_PAY -> {
                        OutlinedTextField(
                            value = upiId,
                            onValueChange = { upiId = it },
                            label = { Text("आपकी असली UPI ID (Paytm / PhonePe / GPay)") },
                            placeholder = { Text("उदा: 9876543210@ybl या shop@okaxis") },
                            isError = !isUpiValid,
                            supportingText = {
                                Text(
                                    if (!isUpiValid) {
                                        "सही UPI ID डालें (उदा: name@ybl, name@okicici)"
                                    } else {
                                        "ग्राहक स्कैन करते ही सीधे आपके बैंक में पेमेंट कर पाएंगे"
                                    }
                                )
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("qr_dialog_upi_input")
                        )
                        OutlinedTextField(
                            value = amountInr,
                            onValueChange = { amountInr = it },
                            label = { Text("फिक्स राशि ₹ (वैकल्पिक — खाली छोड़ें ओपन के लिए)") },
                            placeholder = { Text("जैसे: 499") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("qr_dialog_upi_amount")
                        )
                    }

                    QrSetupMode.GOOGLE_MAPS -> {
                        OutlinedTextField(
                            value = mapsLocation,
                            onValueChange = { mapsLocation = it },
                            label = { Text("दुकान का पूरा पता या Google Maps लिंक") },
                            placeholder = { Text("उदा: Main Market, Jaipur") },
                            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("qr_dialog_maps_input")
                        )
                    }

                    QrSetupMode.WHATSAPP -> {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("WhatsApp नंबर (10 अंक)") },
                            placeholder = { Text("9876543210") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("qr_dialog_whatsapp_input")
                        )
                    }
                }

                OutlinedTextField(
                    value = stickerLabel,
                    onValueChange = { stickerLabel = it.take(18) },
                    label = { Text("QR स्टीकर पर लिखने वाला टेक्स्ट") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("qr_dialog_label_input")
                )

                if (previewUrl.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "QR डेटा: $previewUrl",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        onOpenDigitalVisitingCard(
                            previewUrl,
                            stickerLabel.ifBlank { "Pay UPI 💳" },
                            shopName,
                            phone,
                            mapsLocation
                        )
                    },
                    enabled = canConfirm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("qr_dialog_open_visiting_card_button")
                ) {
                    Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("🪪 1-पेज डिजिटल विज़िटिंग कार्ड खोलें", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        onApplyQrToCurrentPoster(previewUrl, stickerLabel.ifBlank { "Scan Me" })
                    },
                    enabled = canConfirm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("qr_dialog_apply_poster_button")
                ) {
                    Text("मौजूदा पोस्टर पर यह QR लगाएं")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("बंद करें")
            }
        }
    )
}
