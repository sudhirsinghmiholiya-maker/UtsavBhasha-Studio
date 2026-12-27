package com.example.ui.components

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
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppRolloutAudienceMode
import com.example.model.PlanFeatureFlag
import com.example.model.PlanFeatureMatrix
import com.example.model.SubscriptionPlanTier

private val RolloutAccentGreen = Color(0xFF15803D)
private val RolloutAccentBlue = Color(0xFF1D4ED8)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminLiveRolloutCard(
    currentMode: AppRolloutAudienceMode,
    onSelectMode: (AppRolloutAudienceMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        ),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_live_rollout_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RocketLaunch,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Live Rollout कंट्रोल (ऐप किसके लिए LIVE हो)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "चाहें तो पहले केवल Customer के लिए चालू करें, या दोनों के लिए एक साथ लाइव करें।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppRolloutAudienceMode.entries.forEach { mode ->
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
                            selectedContainerColor = when (mode) {
                                AppRolloutAudienceMode.BOTH_LIVE -> RolloutAccentGreen
                                AppRolloutAudienceMode.CUSTOMER_ONLY -> RolloutAccentBlue
                                AppRolloutAudienceMode.PRINTER_ONLY -> MaterialTheme.colorScheme.tertiary
                            },
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("admin_rollout_${mode.id}_chip")
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "अभी सक्रिय: ${currentMode.shortLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentMode.descriptionHindi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "नोट: Admin को टेस्टिंग के लिए हमेशा दोनों रोल दिखते रहेंगे।",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPlanFeatureMatrixCard(
    savedMatrix: PlanFeatureMatrix,
    isSaving: Boolean,
    onSaveMatrix: (PlanFeatureMatrix) -> Unit,
    modifier: Modifier = Modifier
) {
    var draftMatrix by remember(savedMatrix) { mutableStateOf(savedMatrix) }
    var selectedTier by remember { mutableStateOf(SubscriptionPlanTier.STARTER) }
    val hasChanges = draftMatrix != savedMatrix

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f)
        ),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_plan_feature_matrix_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "हर प्लान का Feature कंट्रोल (Feature Matrix)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "किसी भी प्लान में कोई भी फीचर ON/OFF करें। अभी सभी प्लान पुराने तय सेटअप पर हैं।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = { draftMatrix = PlanFeatureMatrix.DEFAULT },
                    enabled = !draftMatrix.isDefault() && !isSaving,
                    modifier = Modifier.testTag("admin_matrix_reset_default_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = "Reset Defaults",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("डिफ़ॉल्ट")
                }
            }

            // Tier selector chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SubscriptionPlanTier.entries.forEach { tier ->
                    val count = draftMatrix.enabledCount(tier)
                    val tierShort = when (tier) {
                        SubscriptionPlanTier.FREE -> "Free"
                        SubscriptionPlanTier.TRIAL_297 -> "Trial"
                        SubscriptionPlanTier.STARTER -> "Starter"
                        SubscriptionPlanTier.STANDARD -> "Standard"
                        SubscriptionPlanTier.PRO_BUNDLE -> "Pro"
                    }
                    FilterChip(
                        selected = selectedTier == tier,
                        onClick = { selectedTier = tier },
                        label = { Text("$tierShort ($count/8)", fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier.testTag("admin_matrix_tier_${tier.id}_chip")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            // 8 toggleable features for the selected plan
            PlanFeatureFlag.entries.forEach { feature ->
                val enabled = draftMatrix.isFeatureEnabled(selectedTier, feature)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (enabled) {
                            RolloutAccentGreen.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = feature.labelHindi,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (enabled) RolloutAccentGreen else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = if (enabled) "ON" else "OFF",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = feature.detailHindi,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = enabled,
                            onCheckedChange = { next ->
                                draftMatrix = draftMatrix.withFeatureEnabled(selectedTier, feature, next)
                            },
                            modifier = Modifier.testTag("admin_matrix_${selectedTier.id}_${feature.shortCode}_toggle")
                        )
                    }
                }
            }

            Button(
                onClick = { onSaveMatrix(draftMatrix) },
                enabled = !isSaving && hasChanges,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_matrix_save_button")
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (hasChanges) {
                        "प्लान फीचर सेटिंग्स लाइव सेव करें"
                    } else {
                        "सभी प्लान फीचर सेव हैं ✓"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
