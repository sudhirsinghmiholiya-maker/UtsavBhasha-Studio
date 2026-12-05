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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiScenario
import com.example.ai.AiTone
import com.example.ai.GeneratedPosterBundle
import com.example.ai.IndianQuickPreset
import com.example.ai.IndianQuickPresets
import com.example.model.StudioLanguage
import com.example.model.uiStrings
import com.example.ui.AiUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiGeneratorPanel(
    language: StudioLanguage,
    aiTopic: String,
    aiTone: AiTone,
    aiScenario: AiScenario?,
    selectedQuickPresetId: String?,
    generatedBundle: GeneratedPosterBundle?,
    appliedToPoster: Boolean,
    aiUiState: AiUiState,
    hasCustomApiKey: Boolean,
    useFirebaseCloudAi: Boolean,
    onUpdateTopic: (String) -> Unit,
    onSelectScenario: (AiScenario) -> Unit,
    onSelectQuickPreset: (IndianQuickPreset) -> Unit,
    onSelectTone: (AiTone) -> Unit,
    onGenerate: () -> Unit,
    onMoreIdeas: () -> Unit,
    onUseOnPoster: () -> Unit,
    onCaptionCopied: () -> Unit,
    onOpenAiSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = language.uiStrings()
    val clipboardManager = LocalClipboardManager.current

    val activeModeLabel = when {
        hasCustomApiKey -> "Gemini Key"
        useFirebaseCloudAi -> "Cloud AI"
        else -> "Built-in AI"
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header + AI Settings Trigger
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Column {
                        Text(
                            text = "AI Poster & Caption Generator",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${language.nativeName} • $activeModeLabel",
                            fontFamily = language.fontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedButton(
                    onClick = onOpenAiSettings,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("ai_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "AI Settings",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Settings", maxLines = 1)
                }
            }

            // Quick-Pick Scenario Chips (1-tap test & generate)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Quick Pick Scenario (1-Tap)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AiScenario.entries.forEach { scenario ->
                        FilterChip(
                            selected = aiScenario == scenario,
                            onClick = { onSelectScenario(scenario) },
                            label = { Text(scenario.label) },
                            modifier = Modifier.testTag("ai_scenario_${scenario.id}")
                        )
                    }
                }

                val activeScenario = aiScenario ?: AiScenario.FESTIVAL_WISH
                val readyPresets = remember(activeScenario) {
                    IndianQuickPresets.presetsFor(activeScenario)
                }
                Text(
                    text = "Ready-to-Use ${activeScenario.label} (${readyPresets.size}) • ${language.nativeName}",
                    fontFamily = language.fontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_presets_row")
                ) {
                    items(readyPresets, key = { it.id }) { preset ->
                        val localized = preset.copyFor(language)
                        FilterChip(
                            selected = selectedQuickPresetId == preset.id,
                            onClick = { onSelectQuickPreset(preset) },
                            label = {
                                Text(
                                    text = "${preset.emoji} ${localized.chipLabel}",
                                    fontFamily = language.fontFamily,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("quick_preset_${preset.id}")
                        )
                    }
                }
            }

            // Topic / Idea Input
            OutlinedTextField(
                value = aiTopic,
                onValueChange = onUpdateTopic,
                label = {
                    Text(
                        text = strings.aiTopicHint,
                        fontFamily = language.fontFamily
                    )
                },
                placeholder = {
                    Text(
                        text = "e.g., Diwali 25% discount, Birthday wish, Shop opening",
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_topic_input")
            )

            // Tone Selector
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Tone",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AiTone.entries.forEach { tone ->
                        FilterChip(
                            selected = aiTone == tone,
                            onClick = { onSelectTone(tone) },
                            label = { Text(tone.label) },
                            modifier = Modifier.testTag("ai_tone_${tone.id}")
                        )
                    }
                }
            }

            // Generate + More Ideas Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onGenerate,
                    enabled = aiUiState !is AiUiState.Loading,
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("ai_generate_button")
                ) {
                    if (aiUiState is AiUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Generate with AI", maxLines = 1)
                }

                OutlinedButton(
                    onClick = onMoreIdeas,
                    enabled = aiUiState !is AiUiState.Loading,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ai_more_ideas_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "More Ideas",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "More Ideas", maxLines = 1)
                }
            }

            if (aiUiState is AiUiState.Error) {
                Text(
                    text = aiUiState.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Generated Headline + Subline + WhatsApp Caption Result Card
            if (generatedBundle != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (generatedBundle.usedFallback) {
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_output_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (generatedBundle.usedFallback) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.tertiaryContainer
                            }
                        ) {
                            Text(
                                text = generatedBundle.sourceLabel,
                                fontFamily = language.fontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (generatedBundle.usedFallback) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Poster Headline",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = generatedBundle.headline,
                                fontFamily = language.fontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("ai_generated_headline")
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Supporting Sub-line",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = generatedBundle.subline,
                                fontFamily = language.fontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.testTag("ai_generated_subline")
                            )
                        }

                        // 1-Click "Use on Poster" Action
                        Button(
                            onClick = onUseOnPoster,
                            colors = if (appliedToPoster) {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                )
                            } else {
                                ButtonDefaults.buttonColors()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("use_on_poster_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (appliedToPoster) "Applied to Poster ✓" else "Use on Poster",
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        HorizontalDivider()

                        // Ready-to-paste WhatsApp Caption
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "WhatsApp Caption",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            TextButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(generatedBundle.whatsappCaption))
                                    onCaptionCopied()
                                },
                                modifier = Modifier.testTag("copy_caption_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy Caption",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy Caption")
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = generatedBundle.whatsappCaption,
                                fontFamily = language.fontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .testTag("ai_generated_caption")
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiSettingsDialog(
    initialApiKey: String,
    initialModelName: String,
    initialUseFirebaseCloudAi: Boolean,
    onSave: (apiKey: String, modelName: String, useFirebaseCloudAi: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var apiKey by remember(initialApiKey) { mutableStateOf(initialApiKey) }
    var modelName by remember(initialModelName) { mutableStateOf(initialModelName.ifBlank { "gemini-3.8-flash" }) }
    var useFirebaseCloudAi by remember(initialUseFirebaseCloudAi) { mutableStateOf(initialUseFirebaseCloudAi) }
    var showKey by remember { mutableStateOf(false) }

    val modelPresets = listOf("gemini-3.8-flash", "gemini-3.5-flash-lite")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "AI Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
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
                    text = "Built-in Smart AI works offline at zero cost. Optionally add your Gemini API key or enable Firebase Cloud AI for custom generative lines.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Firebase Cloud AI (Keyless)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Uses built-in App Check when no custom key is entered",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = useFirebaseCloudAi,
                        onCheckedChange = { useFirebaseCloudAi = it },
                        modifier = Modifier.testTag("ai_settings_firebase_switch")
                    )
                }

                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("Optional Gemini API Key") },
                    placeholder = { Text("Paste AIza... key (optional)") },
                    singleLine = true,
                    visualTransformation = if (showKey) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(
                                imageVector = if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showKey) "Hide API key" else "Show API key"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gemini_api_key_input")
                )

                if (apiKey.isNotBlank()) {
                    TextButton(
                        onClick = { apiKey = "" },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Clear Key")
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Gemini Model",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        modelPresets.forEach { preset ->
                            FilterChip(
                                selected = modelName.trim() == preset,
                                onClick = { modelName = preset },
                                label = { Text(preset) },
                                modifier = Modifier.testTag("model_preset_$preset")
                            )
                        }
                    }
                    OutlinedTextField(
                        value = modelName,
                        onValueChange = { modelName = it },
                        label = { Text("Model ID") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gemini_model_input")
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Automatic Fallback: If no key is saved, or if offline/quota fails, the app seamlessly uses the Built-in Smart AI Engine with no crash.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(apiKey, modelName, useFirebaseCloudAi) },
                modifier = Modifier.testTag("ai_settings_save_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("ai_settings_cancel_button")
            ) {
                Text("Cancel")
            }
        }
    )
}
