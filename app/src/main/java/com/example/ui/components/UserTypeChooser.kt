package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.model.UserAccountRole

private val BrandMaroon = Color(0xFF991B1B)
private val BrandGoldBg = Color(0xFFFEF3C7)
private val BrandGoldAccent = Color(0xFFB45309)

@Composable
fun UserTypeSelectionCards(
    selectedRole: UserAccountRole?,
    onSelectRole: (UserAccountRole) -> Unit,
    isForAuthStep: Boolean = false,
    showCustomerOption: Boolean = true,
    showOperatorOption: Boolean = true,
    customerTestTag: String = "role_chooser_customer_card",
    operatorTestTag: String = "role_chooser_operator_card",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showCustomerOption) {
            UserTypeChoiceCard(
                icon = Icons.Default.Person,
                title = "ग्राहक / यूज़र (Customer)",
                subtitle = if (isForAuthStep) {
                    "पोस्टर, वीडियो रील व कार्ड बनाएँ और नज़दीकी प्रिंटर से छपवाएँ"
                } else {
                    "पोस्टर व रील बनाएँ, पिनकोड से नज़दीकी प्रिंटर खोजें व ऑर्डर दें"
                },
                actionHint = if (isForAuthStep) "ग्राहक के रूप में लॉगिन / रजिस्टर →" else "ग्राहक के रूप में चुनें",
                accentColor = BrandMaroon,
                accentBg = BrandMaroon.copy(alpha = 0.08f),
                isSelected = selectedRole == UserAccountRole.CUSTOMER,
                testTag = customerTestTag,
                onClick = { onSelectRole(UserAccountRole.CUSTOMER) }
            )
        }

        if (showOperatorOption) {
            UserTypeChoiceCard(
                icon = Icons.Default.Print,
                title = "प्रिंट ऑपरेटर / पार्टनर (Print Operator)",
                subtitle = if (isForAuthStep) {
                    "ऑर्डर लेना 100% फ्री (15% कमीशन)। बैनर स्टूडियो व AI टूल्स के लिए पेड प्लान"
                } else {
                    "फ्री में शॉप जोड़कर ऑर्डर पाएँ (15% कमीशन) • स्टूडियो के लिए पेड प्लान"
                },
                actionHint = if (isForAuthStep) "ऑपरेटर / पार्टनर लॉगिन / रजिस्टर →" else "प्रिंट ऑपरेटर के रूप में चुनें",
                accentColor = BrandGoldAccent,
                accentBg = BrandGoldBg.copy(alpha = 0.65f),
                isSelected = selectedRole == UserAccountRole.PRINT_OPERATOR,
                testTag = operatorTestTag,
                onClick = { onSelectRole(UserAccountRole.PRINT_OPERATOR) }
            )
        }
    }
}

@Composable
private fun UserTypeChoiceCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionHint: String,
    accentColor: Color,
    accentBg: Color,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) accentBg else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 2.2.dp else 1.2.dp,
            color = if (isSelected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        ),
        shadowElevation = if (isSelected) 3.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = actionHint,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun UserTypeSelectionDialog(
    currentRole: UserAccountRole?,
    dismissible: Boolean,
    showCustomerOption: Boolean = true,
    showOperatorOption: Boolean = true,
    onSelectRole: (UserAccountRole) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (dismissible) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = dismissible,
            dismissOnClickOutside = dismissible
        ),
        icon = {
            Icon(
                imageVector = Icons.Default.Print,
                contentDescription = null,
                tint = BrandMaroon,
                modifier = Modifier.size(34.dp)
            )
        },
        title = {
            Text(
                text = "आप किस रूप में ऐप उपयोग करना चाहते हैं?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (showCustomerOption && showOperatorOption) {
                        "कृपया अपना यूज़र टाइप चुनें — आप इसे कभी भी ऊपर अकाउंट प्रोफ़ाइल से बदल सकते हैं।"
                    } else if (showCustomerOption) {
                        "अभी ऐप केवल Customer (ग्राहक) मोड में लाइव है।"
                    } else {
                        "अभी ऐप केवल Print Operator (पार्टनर) मोड में लाइव है।"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                UserTypeSelectionCards(
                    selectedRole = currentRole,
                    onSelectRole = onSelectRole,
                    isForAuthStep = false,
                    showCustomerOption = showCustomerOption,
                    showOperatorOption = showOperatorOption,
                    customerTestTag = "dialog_role_chooser_customer",
                    operatorTestTag = "dialog_role_chooser_operator"
                )
            }
        },
        confirmButton = {
            if (dismissible) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("dialog_role_chooser_close")
                ) {
                    Text("बंद करें")
                }
            }
        }
    )
}
