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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.ai.AiBackgroundImageService
import com.example.ai.AiBgStylePreset
import com.example.ai.AiCopyTone
import com.example.ai.AiPrePressAuditResult
import com.example.ai.AiProStudioPlan
import com.example.ai.AiProStudioService
import com.example.data.AiQuotaTracker
import com.example.model.AiQuotaControlConfig
import com.example.model.AiQuotaDecisionEngine
import com.example.model.AiUsageCheckResult
import com.example.model.CardSide
import com.example.model.PosterDraft
import com.example.model.PrintJobSpec
import com.example.model.StudioCanvasLayer
import com.example.model.StudioLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Advanced AI Pro Studio panel with smart model routing & quota protection:
 * - Free User: fast/economy gemini-3.5-flash-lite, daily limit + Rewarded Ad bonus (+N),
 *   and AI Background Image LOCKED (when configured by Admin).
 * - Paid / Operator User: gemini-4-hydrogen (+ failover) + AI Background Image unlocked,
 *   protected by silent daily fair-use safety caps.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiProStudioPanel(
    draft: PosterDraft,
    language: StudioLanguage,
    activeSide: CardSide,
    printSpec: PrintJobSpec,
    layers: List<StudioCanvasLayer>,
    selectedLayer: StudioCanvasLayer?,
    aiBackgroundUri: String?,
    onApplyAiLayers: (List<StudioCanvasLayer>) -> Unit,
    onReplaceSelectedLayerText: (String) -> Unit,
    onSetAiBackgroundUri: (String?) -> Unit,
    onShowMessage: (String) -> Unit,
    isPaidOrOperatorUnlocked: Boolean = false,
    isVerifiedAdmin: Boolean = false,
    quotaConfig: AiQuotaControlConfig = AiQuotaControlConfig.DEFAULT,
    onWatchRewardedAdForBonus: () -> Unit = {},
    onOpenUpgradeSheet: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val directorService = remember { AiProStudioService() }
    val bgService = remember { AiBackgroundImageService() }

    var usageSnapshot by remember { mutableStateOf(AiQuotaTracker.snapshot(context)) }
    val useEconomyModel = !isPaidOrOperatorUnlocked && !isVerifiedAdmin

    var briefInput by remember { mutableStateOf("दिवाली बम्पर सेल 40% छूट, साड़ी और लहंगा शोरूम का 8x4 फ्लेक्स बैनर") }
    var bgPrompt by remember { mutableStateOf("luxury royal maroon and gold festive Indian mandala backdrop") }
    var selectedBgStyle by remember { mutableStateOf(AiBgStylePreset.LUXURY_GOLD) }

    var isDirecting by remember { mutableStateOf(false) }
    var latestPlan by remember { mutableStateOf<AiProStudioPlan?>(null) }

    var selectedTone by remember { mutableStateOf(AiCopyTone.SALES) }
    var isRewriting by remember { mutableStateOf(false) }
    var rewriteOptions by remember { mutableStateOf<List<String>>(emptyList()) }

    var isAuditing by remember { mutableStateOf(false) }
    var auditResult by remember { mutableStateOf<AiPrePressAuditResult?>(null) }

    var isGeneratingBg by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    var needsAdUnlock by remember { mutableStateOf(false) }

    val bgAccessResult = AiQuotaDecisionEngine.checkBgImageUsage(
        isPaidOrOperator = isPaidOrOperatorUnlocked,
        isVerifiedAdmin = isVerifiedAdmin,
        config = quotaConfig,
        usage = usageSnapshot
    )

    fun checkTextQuotaOrShow(): Boolean {
        val fresh = AiQuotaTracker.snapshot(context)
        usageSnapshot = fresh
        return when (
            val check = AiQuotaDecisionEngine.checkTextUsage(
                isPaidOrOperator = isPaidOrOperatorUnlocked,
                isVerifiedAdmin = isVerifiedAdmin,
                config = quotaConfig,
                usage = fresh
            )
        ) {
            AiUsageCheckResult.Allowed -> {
                needsAdUnlock = false
                true
            }
            is AiUsageCheckResult.NeedsRewardedAdOrUpgrade -> {
                needsAdUnlock = true
                aiError = "आज के फ्री AI डिज़ाइन पूरे हो गए (${fresh.freeTextUsed}/${fresh.freeTextTotalAllowed(quotaConfig)})। 1 वीडियो विज्ञापन देखकर +${check.bonusPerAd} फ्री कॉल पाएँ या Paid प्लान लें।"
                false
            }
            is AiUsageCheckResult.FairUseCapReached -> {
                needsAdUnlock = false
                aiError = "आज की Fair-Use सुरक्षा सीमा (${check.cap} AI कॉल) पूरी हो गई है। कल सुबह रीसेट होगी।"
                false
            }
            AiUsageCheckResult.BgImageLockedForFree -> false
        }
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.36f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_pro_studio_panel")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "एडवांस AI प्रो स्टूडियो",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isPaidOrOperatorUnlocked || isVerifiedAdmin) {
                            "Pro मॉडल (Hydrogen) • बाकी इमेज: ${usageSnapshot.paidImageRemaining(quotaConfig)}/${quotaConfig.paidDailyImageCap}"
                        } else {
                            "Free मोड (Fast Lite) • आज बाकी: ${usageSnapshot.freeTextRemaining(quotaConfig)}/${usageSnapshot.freeTextTotalAllowed(quotaConfig)}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!aiError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = aiError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        if (needsAdUnlock) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        onWatchRewardedAdForBonus()
                                        usageSnapshot = AiQuotaTracker.snapshot(context)
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("विज्ञापन देखें (+${quotaConfig.adRewardTextBonus})", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onOpenUpgradeSheet,
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Paid प्लान", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // 1. AI Complete Design Director
            OutlinedTextField(
                value = briefInput,
                onValueChange = { briefInput = it.take(260) },
                label = { Text("क्लाइंट की माँग लिखें (1 लाइन में पूरा डिज़ाइन प्लान)") },
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_director_brief_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (!checkTextQuotaOrShow()) return@Button
                        scope.launch {
                            isDirecting = true
                            aiError = null
                            val res = directorService.generateFullStudioPlan(
                                brief = briefInput,
                                language = language,
                                printSpec = printSpec,
                                activeSide = activeSide,
                                preferEconomyModel = useEconomyModel
                            )
                            isDirecting = false
                            res.fold(
                                onSuccess = { plan ->
                                    if (!isVerifiedAdmin) {
                                        usageSnapshot = AiQuotaTracker.recordTextUsage(context, isPaidOrOperatorUnlocked)
                                    }
                                    latestPlan = plan
                                    selectedBgStyle = plan.bgStyle
                                    if (plan.backgroundPrompt.isNotBlank()) {
                                        bgPrompt = plan.backgroundPrompt.take(240)
                                    }
                                    if (plan.suggestedLayers.isNotEmpty()) {
                                        onApplyAiLayers(plan.suggestedLayers)
                                    }
                                    onShowMessage("AI डायरेक्टर ने ${plan.suggestedLayers.size} लेयर्स और प्रिंट सलाह तैयार की ✓")
                                },
                                onFailure = { err ->
                                    aiError = err.localizedMessage ?: "AI डायरेक्टर विफल रहा।"
                                }
                            )
                        }
                    },
                    enabled = !isDirecting,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ai_director_run_btn")
                ) {
                    if (isDirecting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("बन रहा है...")
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI पूरा लेआउट बनाएँ", maxLines = 1)
                    }
                }
                FilledTonalButton(
                    onClick = {
                        if (!checkTextQuotaOrShow()) return@FilledTonalButton
                        scope.launch {
                            isAuditing = true
                            aiError = null
                            val res = directorService.auditDesignForPrint(
                                title = draft.title,
                                message = draft.message,
                                layers = layers,
                                printSpec = printSpec,
                                hasAiBackground = !aiBackgroundUri.isNullOrBlank(),
                                preferEconomyModel = useEconomyModel
                            )
                            isAuditing = false
                            res.fold(
                                onSuccess = {
                                    if (!isVerifiedAdmin) {
                                        usageSnapshot = AiQuotaTracker.recordTextUsage(context, isPaidOrOperatorUnlocked)
                                    }
                                    auditResult = it
                                },
                                onFailure = { err -> aiError = err.localizedMessage ?: "प्रिंट जाँच विफल।" }
                            )
                        }
                    },
                    enabled = !isAuditing,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("ai_prepress_audit_btn")
                ) {
                    if (isAuditing) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("प्रिंट जाँच", maxLines = 1)
                    }
                }
            }

            latestPlan?.let { plan ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("प्रिंट सुझाव: ${plan.recommendedMaterial.ifBlank { "300 GSM Matte / Star Flex" }}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        if (plan.prePressAdvice.isNotBlank()) {
                            Text(plan.prePressAdvice, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            auditResult?.let { audit ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (audit.readinessScore >= 80) Color(0xFF15803D) else Color(0xFFD97706)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (audit.readinessScore >= 80) Color(0xFF15803D) else Color(0xFFD97706),
                                modifier = Modifier.size(18.dp)
                            )
                            Text("Pre-Press स्कोर: ${audit.readinessScore}/100", fontWeight = FontWeight.Bold)
                        }
                        if (audit.summary.isNotBlank()) Text(audit.summary, style = MaterialTheme.typography.bodySmall)
                        audit.warnings.forEach { w ->
                            Text("⚠ $w", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        }
                        audit.quickFixes.forEach { f ->
                            Text("✓ $f", style = MaterialTheme.typography.labelSmall, color = Color(0xFF15803D))
                        }
                    }
                }
            }

            // 2. AI Smart Copy Rewriter for selected layer
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(
                    text = if (selectedLayer != null) "चयनित लेयर AI रीराइट" else "हेडिंग AI रीराइट",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AiCopyTone.entries.forEach { tone ->
                    FilterChip(
                        selected = selectedTone == tone,
                        onClick = { selectedTone = tone },
                        label = { Text(tone.labelHindi, maxLines = 1) }
                    )
                }
            }
            OutlinedButton(
                onClick = {
                    if (!checkTextQuotaOrShow()) return@OutlinedButton
                    val baseText = selectedLayer?.text?.takeIf { it.isNotBlank() } ?: draft.title
                    scope.launch {
                        isRewriting = true
                        aiError = null
                        val res = directorService.rewriteCopyWithTone(baseText, selectedTone, language)
                        isRewriting = false
                        res.fold(
                            onSuccess = {
                                if (!isVerifiedAdmin) {
                                    usageSnapshot = AiQuotaTracker.recordTextUsage(context, isPaidOrOperatorUnlocked)
                                }
                                rewriteOptions = it
                            },
                            onFailure = { err -> aiError = err.localizedMessage ?: "रीराइट विफल रहा।" }
                        )
                    }
                },
                enabled = !isRewriting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(if (isRewriting) "बेहतर विकल्प बन रहे हैं..." else "AI से 3 बेहतर टेक्स्ट विकल्प पाएँ")
            }
            if (rewriteOptions.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rewriteOptions.forEach { option ->
                        FilledTonalButton(
                            onClick = {
                                onReplaceSelectedLayerText(option)
                                onShowMessage("AI टेक्स्ट लागू किया गया ✓")
                            }
                        ) {
                            Text(option, maxLines = 1)
                        }
                    }
                }
            }

            // 3. AI Background Studio — LOCKED for Free users per cost-protection policy
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    if (bgAccessResult is AiUsageCheckResult.BgImageLockedForFree) Icons.Default.Lock else Icons.Default.Wallpaper,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (bgAccessResult is AiUsageCheckResult.BgImageLockedForFree) {
                        "AI प्रिंट बैकग्राउंड (Paid / Operator Only)"
                    } else {
                        "AI प्रिंट-रेडी बैकग्राउंड (स्टाइल चुनें)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (bgAccessResult is AiUsageCheckResult.BgImageLockedForFree) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_bg_locked_for_free_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "हाई-रेज़ोल्यूशन AI बैकग्राउंड इमेज जनरेशन सिर्फ़ Paid और Print Operator प्लान में उपलब्ध है।",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = onOpenUpgradeSheet,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Paid / Operator प्लान खोलें")
                        }
                    }
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AiBgStylePreset.entries.forEach { style ->
                        FilterChip(
                            selected = selectedBgStyle == style,
                            onClick = { selectedBgStyle = style },
                            label = { Text(style.labelHindi, maxLines = 1) }
                        )
                    }
                }
                OutlinedTextField(
                    value = bgPrompt,
                    onValueChange = { bgPrompt = it.take(240) },
                    label = { Text("बैकग्राउंड विवरण") },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_bg_prompt_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val fresh = AiQuotaTracker.snapshot(context)
                            usageSnapshot = fresh
                            val imgCheck = AiQuotaDecisionEngine.checkBgImageUsage(
                                isPaidOrOperator = isPaidOrOperatorUnlocked,
                                isVerifiedAdmin = isVerifiedAdmin,
                                config = quotaConfig,
                                usage = fresh
                            )
                            if (imgCheck is AiUsageCheckResult.FairUseCapReached) {
                                aiError = "आज की AI बैकग्राउंड Fair-Use सीमा (${imgCheck.cap} इमेज) पूरी हो गई है। कल फिर से उपलब्ध होगी।"
                                return@Button
                            }
                            scope.launch {
                                isGeneratingBg = true
                                aiError = null
                                val res = withContext(Dispatchers.IO) {
                                    bgService.generateBackgroundImageUri(context, bgPrompt, selectedBgStyle)
                                }
                                isGeneratingBg = false
                                res.fold(
                                    onSuccess = { uri ->
                                        if (!isVerifiedAdmin) {
                                            usageSnapshot = AiQuotaTracker.recordImageUsage(context)
                                        }
                                        onSetAiBackgroundUri(uri)
                                        onShowMessage("AI बैकग्राउंड तैयार होकर डिज़ाइन में लग गया ✓")
                                    },
                                    onFailure = { err ->
                                        aiError = err.localizedMessage ?: "AI बैकग्राउंड नहीं बन सका।"
                                    }
                                )
                            }
                        },
                        enabled = !isGeneratingBg,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("generate_ai_bg_button")
                    ) {
                        if (isGeneratingBg) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("बन रहा है...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI बैकग्राउंड बनाएँ")
                        }
                    }
                    if (!aiBackgroundUri.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = { onSetAiBackgroundUri(null) },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("हटाएँ")
                        }
                    }
                }
            }
        }
    }
}
