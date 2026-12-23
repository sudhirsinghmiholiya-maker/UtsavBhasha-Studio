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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AdminGlobalConfigState
import com.example.model.AiQuotaControlConfig

/**
 * Live Admin Control Panel for AI cost protection & Rewarded Ad economy:
 * - Free Daily Text/Layout AI Limit (default 2)
 * - Rewarded Video Ad Bonus per watch (default +1)
 * - AI Background Image Lock for Free users (default ON)
 * - Paid/Operator Fair-Use Daily Safety Caps (default 100 text / 20 images)
 */
@Composable
fun AdminAiQuotaPanel(
    globalConfig: AdminGlobalConfigState,
    isSaving: Boolean,
    onSaveGlobalConfig: (AdminGlobalConfigState) -> Unit,
    modifier: Modifier = Modifier
) {
    val current = remember(globalConfig.extraFlagsJson) { globalConfig.parsedAiQuotaConfig() }
    var freeLimit by remember(current) { mutableIntStateOf(current.freeDailyTextLimit) }
    var adBonus by remember(current) { mutableIntStateOf(current.adRewardTextBonus) }
    var bgLocked by remember(current) { mutableStateOf(current.freeBgImageLocked) }
    var paidTextCap by remember(current) { mutableIntStateOf(current.paidDailyTextCap) }
    var paidImageCap by remember(current) { mutableIntStateOf(current.paidDailyImageCap) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_ai_quota_panel")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text("AI कोटा, Ad रिवॉर्ड व कॉस्ट कंट्रोल", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Free यूज़र: Flash-Lite | Paid/Operator: Hydrogen + Fair-Use कैप", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Free daily AI limit
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Free रोज़ की AI लिमिट:", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                IconButton(onClick = { freeLimit = (freeLimit - 1).coerceAtLeast(0) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease free daily limit")
                }
                Text("$freeLimit", fontWeight = FontWeight.ExtraBold, modifier = Modifier.testTag("admin_free_ai_limit_value"))
                IconButton(onClick = { freeLimit = (freeLimit + 1).coerceAtMost(20) }) {
                    Icon(Icons.Default.Add, contentDescription = "Increase free daily limit")
                }
            }

            // Ad reward bonus per video
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("1 Rewarded Ad पर बोनस AI कॉल:", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                IconButton(onClick = { adBonus = (adBonus - 1).coerceAtLeast(1) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease ad bonus")
                }
                Text("+$adBonus", fontWeight = FontWeight.ExtraBold, modifier = Modifier.testTag("admin_ad_reward_bonus_value"))
                IconButton(onClick = { adBonus = (adBonus + 1).coerceAtMost(5) }) {
                    Icon(Icons.Default.Add, contentDescription = "Increase ad bonus")
                }
            }

            // Free AI Background Image lock switch
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Free के लिए AI Background Image लॉक रखें",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = bgLocked,
                    onCheckedChange = { bgLocked = it },
                    modifier = Modifier.testTag("admin_free_bg_lock_switch")
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            // Paid fair-use daily text cap
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Paid Fair-Use टेक्स्ट कैप/दिन:", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                IconButton(onClick = { paidTextCap = (paidTextCap - 10).coerceAtLeast(10) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease paid text cap")
                }
                Text("$paidTextCap", fontWeight = FontWeight.Bold)
                IconButton(onClick = { paidTextCap = (paidTextCap + 10).coerceAtMost(500) }) {
                    Icon(Icons.Default.Add, contentDescription = "Increase paid text cap")
                }
            }

            // Paid fair-use daily image cap
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Paid Fair-Use इमेज कैप/दिन:", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                IconButton(onClick = { paidImageCap = (paidImageCap - 5).coerceAtLeast(1) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease paid image cap")
                }
                Text("$paidImageCap", fontWeight = FontWeight.Bold)
                IconButton(onClick = { paidImageCap = (paidImageCap + 5).coerceAtMost(100) }) {
                    Icon(Icons.Default.Add, contentDescription = "Increase paid image cap")
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFEF3C7),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "💡 बजट टिप: Google Cloud Console → Billing → Budgets में मासिक Budget Alert ज़रूर सेट रखें ताकि अप्रत्याशित बिल से पूरी सुरक्षा रहे।",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF92400E),
                    modifier = Modifier.padding(10.dp)
                )
            }

            Button(
                onClick = {
                    val updated = AiQuotaControlConfig(
                        freeDailyTextLimit = freeLimit,
                        adRewardTextBonus = adBonus,
                        freeBgImageLocked = bgLocked,
                        paidDailyTextCap = paidTextCap,
                        paidDailyImageCap = paidImageCap
                    ).sanitized()
                    onSaveGlobalConfig(globalConfig.withAiQuotaConfig(updated))
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_save_ai_quota_button")
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("AI कोटा सेटिंग्स लाइव सेव करें", fontWeight = FontWeight.Bold)
            }
        }
    }
}
