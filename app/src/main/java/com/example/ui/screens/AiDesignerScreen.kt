package com.example.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AiDesignerQuotaPolicy
import com.example.model.DesignFormatGroup
import com.example.model.DesignSizeUnit
import com.example.model.FlexSizePresets
import com.example.model.PosterDraft
import com.example.model.StudioLanguage
import com.example.ui.AiDesignerGenState
import com.example.ui.AiDesignerState
import com.example.ui.components.PosterPreviewCanvas

private data class QuickFlexIdea(
    val label: String,
    val prompt: String,
    val presetId: String
)

private val QUICK_IDEAS = listOf(
    QuickFlexIdea(
        label = "दुकान उद्घाटन 8×4 ft",
        prompt = "भव्य शुभारंभ के लिए 8×4 फीट का शानदार फ्लेक्स बैनर बनाओ — विशेष छूट, मिठाई व मुख्य आकर्षण के साथ",
        presetId = "flex_8x4"
    ),
    QuickFlexIdea(
        label = "महा सेल 40% छूट",
        prompt = "कपड़ा / इलेक्ट्रॉनिक्स दुकान के लिए बंपर सेल 40% छूट का चमकदार फ्लेक्स बैनर व ऑफर स्टैम्प बनाओ",
        presetId = "flex_10x4"
    ),
    QuickFlexIdea(
        label = "किराना रेट कार्ड",
        prompt = "किराना और राशन दुकान के लिए 4 आइटम की रेट लिस्ट के साथ आकर्षक फ्लेक्स पोस्टर बनाओ",
        presetId = "flex_6x3"
    ),
    QuickFlexIdea(
        label = "विज़िटिंग कार्ड 3.5×2 in",
        prompt = "एक आधुनिक प्रोफेशनल विज़िटिंग कार्ड बनाओ जिसमें नाम, काम का विवरण और कॉल करने के लिए CTA हो",
        presetId = "card_visiting"
    ),
    QuickFlexIdea(
        label = "शुभ विवाह 5×7 in",
        prompt = "पारंपरिक गोल्डन-मैरून शुभ विवाह निमंत्रण कार्ड का सुंदर मैटर और हेडिंग तैयार करो",
        presetId = "card_wedding"
    ),
    QuickFlexIdea(
        label = "सोशल ऐड पोस्टर",
        prompt = "इंस्टाग्राम व व्हाट्सएप स्टेटस के लिए सीमित समय बिज़नेस ऑफर ऐड डिज़ाइन करो",
        presetId = "social_square"
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiDesignerScreen(
    uiState: AiDesignerState,
    selectedLanguage: StudioLanguage,
    isPaidPlan: Boolean,
    savedQuotaDate: String,
    savedQuotaUsed: Int,
    onSelectGroup: (DesignFormatGroup) -> Unit,
    onSelectPreset: (com.example.model.FlexSizePreset) -> Unit,
    onWidthChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onSelectUnit: (DesignSizeUnit) -> Unit,
    onPromptChange: (String) -> Unit,
    onRefinementChange: (String) -> Unit,
    onApplyQuickIdea: (String, String) -> Unit,
    onGenerateClick: () -> Unit,
    onRefineClick: () -> Unit,
    onOpenInStudio: (PosterDraft) -> Unit,
    onExportHd: (PosterDraft) -> Unit,
    onOpenUpgradeSheet: () -> Unit,
    onShowToast: (String) -> Unit,
    quotaConfig: com.example.model.AiQuotaControlConfig = com.example.model.AiQuotaControlConfig.DEFAULT,
    usageSnapshot: com.example.model.AiDailyUsageSnapshot? = null,
    isRewardedAdReady: Boolean = false,
    onWatchRewardedAdForBonus: () -> Unit = {},
    onOpenOfflineTemplates: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val remaining = if (isPaidPlan) {
        Int.MAX_VALUE
    } else if (usageSnapshot != null) {
        usageSnapshot.freeTextRemaining(quotaConfig)
    } else {
        AiDesignerQuotaPolicy.remainingDesigns(false, savedQuotaDate, savedQuotaUsed)
    }
    val totalAllowedToday = usageSnapshot?.freeTextTotalAllowed(quotaConfig) ?: quotaConfig.freeDailyTextLimit
    val dims = uiState.currentDimensions()

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotBlank()) {
                val combined = if (uiState.promptInput.isBlank()) spoken else "${uiState.promptInput} $spoken"
                onPromptChange(combined)
            }
        }
    }

    val launchVoiceInput: () -> Unit = {
        runCatching {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (selectedLanguage == StudioLanguage.ENGLISH) "en-IN" else "hi-IN")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "बोलकर बताएं कौन-सा बैनर या कार्ड बनवाना है...")
            }
            voiceLauncher.launch(intent)
        }.onFailure {
            onShowToast("इस डिवाइस में वॉइस टाइपिंग उपलब्ध नहीं है — कृपया लिखकर बताएं।")
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("ai_designer_screen")
    ) {
        val isWide = maxWidth >= 820.dp

        val controlsColumn: @Composable (Modifier) -> Unit = { colMod ->
            Column(
                modifier = colMod,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header + Daily Quota Pill
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI Design Assistant",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "फ्लेक्स बैनर, ऐड, विज़िटिंग/शादी कार्ड — हर साइज़ तुरंत तैयार",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isPaidPlan) {
                                MaterialTheme.colorScheme.primary
                            } else if (remaining > 0) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                            modifier = Modifier.testTag("ai_designer_quota_badge")
                        ) {
                            Text(
                                text = if (isPaidPlan) "∞ Pro AI" else "आज: $remaining/$totalAllowedToday",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isPaidPlan) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Format Group & Print Size Picker
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Straighten,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "साइज़ चुनें (फ्लेक्स / कार्ड / कस्टम ft-in-px)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Group chips
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DesignFormatGroup.entries.forEach { group ->
                                FilterChip(
                                    selected = uiState.selectedGroup == group,
                                    onClick = { onSelectGroup(group) },
                                    label = { Text(group.hindiLabel) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("ai_size_group_${group.id}")
                                )
                            }
                        }

                        // Presets row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FlexSizePresets.byGroup(uiState.selectedGroup).forEach { preset ->
                                FilterChip(
                                    selected = uiState.selectedPresetId == preset.id,
                                    onClick = { onSelectPreset(preset) },
                                    label = {
                                        Text("${preset.label} • ${preset.subtitle}", maxLines = 1)
                                    },
                                    modifier = Modifier.testTag("ai_preset_${preset.id}")
                                )
                            }
                        }

                        // Custom Width × Height + Unit selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = uiState.widthInput,
                                onValueChange = onWidthChange,
                                label = { Text("चौड़ाई (W)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_custom_width_input")
                            )
                            Text("×", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = uiState.heightInput,
                                onValueChange = onHeightChange,
                                label = { Text("ऊँचाई (H)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_custom_height_input")
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            DesignSizeUnit.entries.forEach { unit ->
                                FilterChip(
                                    selected = uiState.selectedUnit == unit,
                                    onClick = { onSelectUnit(unit) },
                                    label = { Text(unit.labelHindi) },
                                    modifier = Modifier.testTag("ai_unit_${unit.id}")
                                )
                            }
                        }

                        if (!uiState.sizeValidationError.isNullOrBlank()) {
                            Text(
                                text = uiState.sizeValidationError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else if (dims.isValid()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            ) {
                                Text(
                                    text = "प्रिंट लेआउट: ${dims.displayBadge()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Quick Ideas Chips
                Text(
                    text = "तेज़ आइडिया चुनें:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QUICK_IDEAS.forEach { idea ->
                        SuggestionChip(
                            onClick = { onApplyQuickIdea(idea.prompt, idea.presetId) },
                            label = { Text(idea.label, maxLines = 1) },
                            modifier = Modifier.testTag("ai_quick_idea_${idea.presetId}")
                        )
                    }
                }

                // Prompt Input + Voice Mic
                OutlinedTextField(
                    value = uiState.promptInput,
                    onValueChange = onPromptChange,
                    label = { Text("ग्राहक का डिज़ाइन और मैटर बताएं") },
                    placeholder = { Text("जैसे: वर्मा फर्नीचर के लिए 10×4 ft दिवाली ऑफर बैनर, 30% छूट व मोबाइल नंबर...") },
                    minLines = 3,
                    maxLines = 5,
                    trailingIcon = {
                        IconButton(
                            onClick = launchVoiceInput,
                            modifier = Modifier.testTag("ai_designer_mic_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "बोलकर लिखें",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_designer_prompt_input")
                )

                val isLoading = uiState.genState is AiDesignerGenState.Loading
                Button(
                    onClick = onGenerateClick,
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("ai_designer_generate_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(uiState.genState.statusText)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI से डिज़ाइन और मैटर तैयार करें", fontWeight = FontWeight.Bold)
                    }
                }

                // Quota Exceeded: Rewarded Ad Unlock (+N bonus) + Offline 83+ Templates (Ad No-Fill safe) + Upgrade
                if (uiState.genState is AiDesignerGenState.QuotaExceeded) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_designer_quota_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.WorkspacePremium, contentDescription = null)
                                Text(
                                    text = "आज के फ्री AI डिज़ाइन पूरे हो गए ($totalAllowedToday/$totalAllowedToday)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (isRewardedAdReady) {
                                    "1 छोटा वीडियो विज्ञापन देखकर तुरंत +${quotaConfig.adRewardTextBonus} फ्री AI डिज़ाइन पाएँ, या Paid प्लान लें।"
                                } else {
                                    "अभी विज्ञापन उपलब्ध नहीं है (नो-फिल/नेटवर्क)। आप बिना रुके हमारे 83+ ऑफ़लाइन टेम्पलेट्स इस्तेमाल कर सकते हैं या बाद में पुनः प्रयास करें।"
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                            Button(
                                onClick = onWatchRewardedAdForBonus,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("ai_designer_watch_ad_button")
                            ) {
                                Text(
                                    text = if (isRewardedAdReady) {
                                        "वीडियो देखें (+${quotaConfig.adRewardTextBonus} AI डिज़ाइन फ्री)"
                                    } else {
                                        "विज्ञापन फिर से लोड करें (+${quotaConfig.adRewardTextBonus} फ्री)"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = onOpenOfflineTemplates,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("ai_designer_offline_templates_button")
                                ) {
                                    Text("ऑफ़लाइन टेम्पलेट्स", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onOpenUpgradeSheet,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("ai_designer_upgrade_button")
                                ) {
                                    Text("Paid प्लान", fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                // Real Error Surface + Retry
                if (uiState.genState is AiDesignerGenState.Error) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_designer_error_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = uiState.genState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onGenerateClick,
                                modifier = Modifier.testTag("ai_designer_retry_button")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "पुनः प्रयास करें")
                            }
                        }
                    }
                }
            }
        }

        val previewColumn: @Composable (Modifier) -> Unit = { colMod ->
            Column(
                modifier = colMod,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val draft = uiState.currentDraft
                val blueprint = uiState.currentBlueprint
                if (draft == null || blueprint == null) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "यहाँ आपका लाइव डिज़ाइन दिखेगा",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "ऊपर साइज़ (ft/in/px) चुनकर अपना प्रॉम्प्ट लिखें या बोलकर बताएं।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_designer_preview_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "लाइव प्रीव्यू",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${draft.customWidthPx}×${draft.customHeightPx} px",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            val previewRatio = (draft.customWidthPx.toFloat() / draft.customHeightPx.coerceAtLeast(1).toFloat())
                                .coerceIn(0.45f, 2.6f)
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                PosterPreviewCanvas(
                                    draft = draft,
                                    language = selectedLanguage,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(previewRatio)
                                )
                            }

                            if (blueprint.assistantNote.isNotBlank()) {
                                Text(
                                    text = blueprint.assistantNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            // Primary Actions: Open in Studio, HD Export, Copy Caption
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onOpenInStudio(draft) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("ai_open_in_studio_button")
                                ) {
                                    Icon(Icons.Default.Brush, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Studio में खोलें", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = { onExportHd(draft) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("ai_export_hd_button")
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("HD Export", maxLines = 1)
                                }
                            }

                            if (blueprint.whatsappCaption.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("Caption", blueprint.whatsappCaption))
                                        onShowToast("WhatsApp कैप्शन कॉपी हो गया!")
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("ai_copy_caption_button")
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("कैप्शन कॉपी करें")
                                }
                            }

                            // Multi-turn Refinement Composer
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = uiState.refinementInput,
                                    onValueChange = onRefinementChange,
                                    label = { Text("बदलाव लिखें (जैसे: रंग नीला करो / 50% छूट)") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("ai_refine_input")
                                )
                                IconButton(
                                    onClick = onRefineClick,
                                    enabled = uiState.refinementInput.isNotBlank() && uiState.genState !is AiDesignerGenState.Loading,
                                    modifier = Modifier.testTag("ai_refine_send_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "बदलाव भेजें",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // Recent Chat Notes
                if (uiState.chatHistory.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "डिज़ाइन इतिहास",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        uiState.chatHistory.takeLast(4).forEach { msg ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (msg.isUser) {
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = if (msg.isUser) "आप: ${msg.text}" else "AI: ${msg.text}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (!msg.sizeBadge.isNullOrBlank()) {
                                        Text(
                                            text = msg.sizeBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                controlsColumn(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                )
                previewColumn(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                controlsColumn(Modifier.fillMaxWidth())
                previewColumn(Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
