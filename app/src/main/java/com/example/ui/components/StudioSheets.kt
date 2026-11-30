package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.StudioLanguage
import com.example.model.uiStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSelectorSheet(
    selectedLanguage: StudioLanguage,
    onSelectLanguage: (StudioLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val strings = selectedLanguage.uiStrings()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = strings.chooseLanguage,
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = selectedLanguage.fontFamily
                    )
                    Text(
                        text = "12 Indian Languages • Instant Switch",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_language_sheet")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close language selector")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
            ) {
                items(StudioLanguage.entries) { lang ->
                    val isSelected = lang == selectedLanguage
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lang_option_${lang.code}")
                            .clickable { onSelectLanguage(lang) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lang.nativeName,
                                    fontFamily = lang.fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${lang.englishName} • ${lang.scriptSample}",
                                    fontFamily = lang.fontFamily,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProUnlockSheet(
    isProUnlocked: Boolean,
    upiId: String,
    merchantName: String,
    onSaveUpiDetails: (String, String) -> Unit,
    onUnlockWithPasscode: (String) -> Boolean,
    onToggleProForTesting: (Boolean) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var editableUpi by remember(upiId) { mutableStateOf(upiId) }
    var editableMerchant by remember(merchantName) { mutableStateOf(merchantName) }
    var passcodeInput by remember { mutableStateOf("") }
    var passcodeError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isProUnlocked) Icons.Default.Verified else Icons.Default.LockOpen,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isProUnlocked) "UtsavBhasha Pro Active" else "Unlock Pro • ₹199",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_pro_sheet")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close Pro unlock dialog")
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Remove watermark on all 1080×1080 & 1080×1350 exports, save shop branding, and support regional templates.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // UPI QR & Payment Details Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.QrCode2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "UPI Payment Details",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    UpiQrPlaceholderCanvas(
                        seedText = "$editableUpi|$editableMerchant",
                        modifier = Modifier.size(144.dp)
                    )

                    Text(
                        text = "Pay ₹199 to: $editableUpi",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = editableUpi,
                        onValueChange = { editableUpi = it },
                        label = { Text("Editable UPI ID") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upi_id_input")
                    )

                    OutlinedTextField(
                        value = editableMerchant,
                        onValueChange = { editableMerchant = it },
                        label = { Text("Merchant / Studio Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upi_merchant_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onSaveUpiDetails(editableUpi, editableMerchant)
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("UPI ID", editableUpi))
                                onShowMessage("UPI ID copied & saved: $editableUpi")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_upi_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy UPI")
                        }

                        Button(
                            onClick = {
                                onSaveUpiDetails(editableUpi, editableMerchant)
                                val upiUri = Uri.parse(
                                    "upi://pay?pa=${Uri.encode(editableUpi.trim())}&pn=${Uri.encode(editableMerchant.trim())}&am=199&cu=INR&tn=${Uri.encode("UtsavBhasha Studio Pro")}"
                                )
                                val intent = Intent(Intent.ACTION_VIEW, upiUri)
                                try {
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    onShowMessage("No UPI app detected on this device. Use Copy UPI or passcode below.")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pay_upi_app_button")
                        ) {
                            Text("Pay via UPI")
                        }
                    }

                    Text(
                        text = "Step 2: After payment, share your UPI transaction screenshot on WhatsApp to receive your unlock passcode.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedButton(
                        onClick = {
                            val message = "Hello! I have paid ₹199 for UtsavBhasha Studio Pro via UPI ($editableUpi). Please share my Pro unlock passcode."
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, message)
                            }
                            try {
                                context.startActivity(Intent.createChooser(shareIntent, "Send Payment Confirmation"))
                            } catch (_: Exception) {
                                onShowMessage("Unable to open share sheet.")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("whatsapp_confirm_payment_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Payment Confirmation on WhatsApp")
                    }
                }
            }

            HorizontalDivider()

            // Passcode verification
            Text(
                text = "Have an Unlock Passcode?",
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = passcodeInput,
                    onValueChange = {
                        passcodeInput = it
                        passcodeError = null
                    },
                    label = { Text("Enter Passcode (e.g. UTSAVPRO)") },
                    singleLine = true,
                    isError = passcodeError != null,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pro_passcode_input")
                )
                Button(
                    onClick = {
                        val ok = onUnlockWithPasscode(passcodeInput)
                        if (ok) {
                            passcodeError = null
                            onDismiss()
                        } else {
                            passcodeError = "Invalid code. Try UTSAVPRO for demo."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("verify_passcode_button")
                ) {
                    Text("Unlock")
                }
            }
            if (passcodeError != null) {
                Text(
                    text = passcodeError.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Testing / Demo Toggle
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Test Mode: Pro Unlocked",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "Toggle watermark-free exports for testing",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isProUnlocked,
                        onCheckedChange = onToggleProForTesting,
                        modifier = Modifier.testTag("pro_test_toggle")
                    )
                }
            }
        }
    }
}

@Composable
private fun UpiQrPlaceholderCanvas(
    seedText: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val grid = 15
            val cell = size.width / grid
            val hash = seedText.hashCode()

            fun drawFinder(startX: Int, startY: Int) {
                drawRect(
                    color = Color(0xFF1F1412),
                    topLeft = Offset(startX * cell, startY * cell),
                    size = Size(cell * 4, cell * 4)
                )
                drawRect(
                    color = Color.White,
                    topLeft = Offset((startX + 0.7f) * cell, (startY + 0.7f) * cell),
                    size = Size(cell * 2.6f, cell * 2.6f)
                )
                drawRect(
                    color = Color(0xFF8E1C1A),
                    topLeft = Offset((startX + 1.3f) * cell, (startY + 1.3f) * cell),
                    size = Size(cell * 1.4f, cell * 1.4f)
                )
            }

            drawFinder(0, 0)
            drawFinder(grid - 4, 0)
            drawFinder(0, grid - 4)

            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val inTopLeft = r < 5 && c < 5
                    val inTopRight = r < 5 && c >= grid - 5
                    val inBottomLeft = r >= grid - 5 && c < 5
                    if (!inTopLeft && !inTopRight && !inBottomLeft) {
                        val bit = ((r * 31 + c * 17 + hash) and 3) == 0 || ((r + c) % 3 == 0 && (r * c + hash) % 2 == 0)
                        if (bit) {
                            drawRect(
                                color = Color(0xFF1F1412),
                                topLeft = Offset(c * cell + 1f, r * cell + 1f),
                                size = Size(cell - 2f, cell - 2f)
                            )
                        }
                    }
                }
            }
        }
    }
}
