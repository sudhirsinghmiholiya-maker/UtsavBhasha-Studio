package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AudienceFreeMode

private val FreeGreenAccent = Color(0xFF15803D)
private val FreeGreenContainer = Color(0xFFECFDF5)
private val FreeGreenBorder = Color(0xFF10B981)
private val FreeGreenDarkText = Color(0xFF065F46)
private val FreeGreenSubText = Color(0xFF047857)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminAudienceModeControlCard(
    currentMode: AudienceFreeMode,
    isMaintenanceActive: Boolean = false,
    onSelectMode: (AudienceFreeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val anyFree = currentMode != AudienceFreeMode.BOTH_PAID
    val customerFree = currentMode.customerFree
    val operatorFree = currentMode.operatorFree

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (anyFree) FreeGreenContainer else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        ),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (anyFree) FreeGreenBorder else MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_audience_mode_control_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (anyFree) Icons.Default.LockOpen else Icons.Default.Tune,
                    contentDescription = null,
                    tint = if (anyFree) FreeGreenAccent else MaterialTheme.colorScheme.secondary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Customer व Printer फ्री/पेड मोड कंट्रोल",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (anyFree) FreeGreenDarkText else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "दोनों यूज़र्स के लिए अलग-अलग या एक साथ तुरंत LIVE फ्री/पेड करें।",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (anyFree) FreeGreenSubText else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 1. Four quick 1-tap preset buttons
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AudienceFreeMode.entries.forEach { mode ->
                    val isSelected = currentMode == mode
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectMode(mode) },
                        label = {
                            Text(
                                text = mode.shortLabel,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (mode == AudienceFreeMode.BOTH_PAID) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                FreeGreenAccent
                            },
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("admin_audience_mode_${mode.id}_chip")
                    )
                }
            }

            HorizontalDivider(
                color = (if (anyFree) FreeGreenBorder else MaterialTheme.colorScheme.outline).copy(alpha = 0.25f)
            )

            // 2. Two independent switches (Customer & Print Operator)
            RoleModeToggleRow(
                icon = Icons.Default.Person,
                title = "Customer / ग्राहक मोड",
                subtitle = if (customerFree) {
                    "FREE चालू ✓ — सभी ग्राहकों को Pro, AI और Ad-Free"
                } else {
                    "PAID लागू — ग्राहकों के अपने प्लान के हिसाब से"
                },
                checked = customerFree,
                onCheckedChange = { enabled ->
                    onSelectMode(AudienceFreeMode.fromFlags(customerFree = enabled, operatorFree = operatorFree))
                },
                testTag = "admin_customer_free_toggle"
            )

            RoleModeToggleRow(
                icon = Icons.Default.Print,
                title = "Printer / ऑपरेटर मोड",
                subtitle = if (operatorFree) {
                    "FREE चालू ✓ — सभी प्रिंटर्स को 5× Pro Studio फ्री"
                } else {
                    "PAID लागू — ऑर्डर लेना फ्री, स्टूडियो पर पेड प्लान"
                },
                checked = operatorFree,
                onCheckedChange = { enabled ->
                    onSelectMode(AudienceFreeMode.fromFlags(customerFree = customerFree, operatorFree = enabled))
                },
                testTag = "admin_operator_studio_free_toggle"
            )

            // 3. Active mode explanation banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "सक्रिय स्थिति: ${currentMode.shortLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (anyFree) FreeGreenDarkText else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = currentMode.descriptionHindi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isMaintenanceActive) {
                        Text(
                            text = "नोट: Maintenance बैनर भी अभी चालू है — ऊपर दिए गए फ्री/पेड नियम उसी के साथ लागू रहेंगे।",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleModeToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = BorderStroke(
            width = 1.dp,
            color = if (checked) FreeGreenBorder.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) FreeGreenAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (checked) FreeGreenAccent else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (checked) "FREE" else "PAID",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (checked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (checked) FreeGreenSubText else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}
