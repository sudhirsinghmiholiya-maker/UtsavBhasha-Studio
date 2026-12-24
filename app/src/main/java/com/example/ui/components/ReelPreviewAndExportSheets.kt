package com.example.ui.components

import android.text.format.Formatter
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.export.PosterBitmapRenderer.ShareTarget
import com.example.export.PosterVideoExporter
import com.example.export.ReelExportDestination
import com.example.export.VideoExportOutcome
import com.example.media.LiveVoiceSpeaker
import com.example.media.ReelAudioPreviewPlayer
import com.example.model.PosterAnimationStyle
import com.example.model.PosterDraft
import com.example.model.ReelMusicTrack
import com.example.model.StudioLanguage
import com.example.model.VoiceOverMode
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun VoiceWaveformBar(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 18,
    activeColor: Color = MaterialTheme.colorScheme.primary
) {
    val transition = rememberInfiniteTransition(label = "voice_wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "voice_wave_phase"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(26.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(barCount) { idx ->
            val frac = if (isActive) {
                (0.28f + 0.72f * abs(sin(phase + idx * 0.55f))).coerceIn(0.2f, 1f)
            } else {
                0.2f + ((idx * 17) % 5) * 0.04f
            }
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height((22f * frac).dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isActive) activeColor else activeColor.copy(alpha = 0.28f))
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReelVideoPreviewDialog(
    draft: PosterDraft,
    language: StudioLanguage,
    onDismiss: () -> Unit,
    onOpenExportSheet: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val hasVoice = draft.voiceOverMode != VoiceOverMode.NONE
    val hasMusic = draft.reelMusicTrack != ReelMusicTrack.NONE
    val hasAnyAudio = hasVoice || hasMusic
    val spokenScript = if (draft.voiceOverMode == VoiceOverMode.AI_SPOKEN_GREETING) {
        draft.voiceOverScript.ifBlank { draft.defaultVoiceOverScript() }
    } else ""

    var voiceOnlyMode by remember { mutableStateOf(hasVoice && !hasMusic) }
    var isPreparing by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var isLiveSpeaking by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var totalSec by remember { mutableFloatStateOf(5f) }
    var statusText by remember { mutableStateOf("तैयार — प्रीव्यू चलाने के लिए Play दबाएँ") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val previewDraft = remember(draft) {
        if (draft.animationStyle == PosterAnimationStyle.NONE) {
            draft.copy(animationStyle = PosterAnimationStyle.FESTIVE_PARTICLES_SPARKLE)
        } else {
            draft
        }
    }

    val stopAll: () -> Unit = {
        ReelAudioPreviewPlayer.stop()
        LiveVoiceSpeaker.stop()
        isPlaying = false
        isLiveSpeaking = false
        isPreparing = false
    }

    val startPreview: (Boolean) -> Unit = { voiceOnly ->
        stopAll()
        if (!hasAnyAudio) {
            statusText = "सिर्फ़ एनीमेशन प्रीव्यू चल रहा है (ऑडियो नहीं चुना गया)"
            errorText = null
        } else {
            isPreparing = true
            errorText = null
            elapsedSec = 0f
            statusText = if (hasVoice) "आवाज़ जनरेट व तैयार हो रही है..." else "संगीत तैयार हो रहा है..."
            scope.launch {
                ReelAudioPreviewPlayer.playPreview(
                    context = context,
                    draft = previewDraft,
                    language = language,
                    voiceOnly = voiceOnly,
                    onPrepared = { resolved ->
                        isPreparing = false
                        totalSec = resolved.durationSeconds.coerceAtLeast(1f)
                        statusText = resolved.statusMessage
                        if (resolved.voiceError != null && !resolved.hasVoice) {
                            errorText = resolved.voiceError
                        }
                        if (resolved.mixedPcm != null && resolved.mixedPcm.isNotEmpty()) {
                            isPlaying = true
                        }
                    },
                    onProgress = { elapsed, total ->
                        elapsedSec = elapsed
                        totalSec = total
                    },
                    onError = { err ->
                        errorText = err
                        isPlaying = false
                        isPreparing = false
                    },
                    onComplete = {
                        isPlaying = false
                        isPreparing = false
                    }
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        if (hasAnyAudio) {
            startPreview(voiceOnlyMode)
        }
    }

    DisposableEffect(Unit) {
        onDispose { stopAll() }
    }

    Dialog(
        onDismissRequest = {
            stopAll()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .testTag("reel_video_preview_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "वीडियो व आवाज़ प्रीव्यू",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${previewDraft.animationStyle.label} • ${String.format(Locale.US, "%.1f", totalSec)}s",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            stopAll()
                            onDismiss()
                        },
                        modifier = Modifier.testTag("close_reel_preview_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close preview")
                    }
                }

                // Live animated poster preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    PosterPreviewCanvas(
                        draft = previewDraft,
                        language = language,
                        isCompactThumbnail = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Spoken script subtitle box so user sees exact words being spoken
                if (spokenScript.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "बोला जाने वाला संदेश (${language.nativeName}):",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "“$spokenScript”",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Audio status + animated waveform + progress bar
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            if (isPreparing) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", elapsedSec)}s / ${String.format(Locale.US, "%.1f", totalSec)}s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        VoiceWaveformBar(isActive = isPlaying || isLiveSpeaking || isPreparing)
                        LinearProgressIndicator(
                            progress = {
                                if (totalSec > 0f) (elapsedSec / totalSec).coerceIn(0f, 1f) else 0f
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Clear error notice + live TTS fallback if synthesizeToFile failed
                AnimatedVisibility(visible = errorText != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = errorText.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            if (spokenScript.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        stopAll()
                                        isLiveSpeaking = true
                                        statusText = "लाइव स्पीकर से आवाज़ चल रही है..."
                                        LiveVoiceSpeaker.speak(
                                            context = context,
                                            text = spokenScript,
                                            language = language,
                                            onFinished = {
                                                isLiveSpeaking = false
                                                statusText = "लाइव आवाज़ पूरी हुई ✓"
                                            },
                                            onError = { msg ->
                                                isLiveSpeaking = false
                                                onShowMessage(msg)
                                            }
                                        )
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Speak Live (सीधे सुनें)")
                                }
                            }
                        }
                    }
                }

                // Mix mode filter chips when both voice & music exist
                if (hasVoice && hasMusic) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !voiceOnlyMode,
                            onClick = {
                                voiceOnlyMode = false
                                startPreview(false)
                            },
                            label = { Text("संगीत + आवाज़") },
                            modifier = Modifier.testTag("preview_mode_full_mix")
                        )
                        FilterChip(
                            selected = voiceOnlyMode,
                            onClick = {
                                voiceOnlyMode = true
                                startPreview(true)
                            },
                            label = { Text("सिर्फ़ आवाज़") },
                            modifier = Modifier.testTag("preview_mode_voice_only")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (isPlaying || isLiveSpeaking || isPreparing) {
                                stopAll()
                                statusText = "प्रीव्यू रुका हुआ है"
                            } else {
                                startPreview(voiceOnlyMode)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("preview_dialog_play_stop_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying || isLiveSpeaking || isPreparing) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPlaying || isLiveSpeaking || isPreparing) "रोकें" else "फिर से चलाएँ")
                    }

                    Button(
                        onClick = {
                            stopAll()
                            onDismiss()
                            onOpenExportSheet()
                        },
                        modifier = Modifier
                            .weight(1.1f)
                            .height(48.dp)
                            .testTag("preview_dialog_export_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export / शेयर")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExportVideoDestinationDialog(
    isExporting: Boolean,
    hasAudio: Boolean,
    hasVoice: Boolean,
    onDismiss: () -> Unit,
    onSaveToGallery: () -> Unit,
    onPickCustomFolder: () -> Unit,
    onDirectShare: (ShareTarget) -> Unit
) {
    Dialog(
        onDismissRequest = { if (!isExporting) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("export_video_destination_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "वीडियो कहाँ सेव / शेयर करें?",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when {
                                hasVoice -> "MP4 वीडियो + पूरी आवाज़ व संगीत"
                                hasAudio -> "MP4 वीडियो + संगीत"
                                else -> "एनिमेटेड MP4 वीडियो"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        enabled = !isExporting,
                        modifier = Modifier.testTag("close_export_dest_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close export options")
                    }
                }

                DestinationOptionRow(
                    icon = Icons.Default.VideoLibrary,
                    title = ReelExportDestination.GALLERY.title,
                    subtitle = ReelExportDestination.GALLERY.subtitle,
                    enabled = !isExporting,
                    testTag = "export_dest_gallery",
                    onClick = {
                        onDismiss()
                        onSaveToGallery()
                    }
                )

                DestinationOptionRow(
                    icon = Icons.Default.FolderOpen,
                    title = ReelExportDestination.CUSTOM_FOLDER.title,
                    subtitle = ReelExportDestination.CUSTOM_FOLDER.subtitle,
                    enabled = !isExporting,
                    testTag = "export_dest_custom_folder",
                    onClick = {
                        onDismiss()
                        onPickCustomFolder()
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Text(
                    text = "या बिना गैलरी में सेव किए सीधे शेयर करें:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            onDismiss()
                            onDirectShare(ShareTarget.WHATSAPP)
                        },
                        enabled = !isExporting,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("export_direct_share_whatsapp")
                    ) {
                        Text("WhatsApp")
                    }
                    FilledTonalButton(
                        onClick = {
                            onDismiss()
                            onDirectShare(ShareTarget.INSTAGRAM)
                        },
                        enabled = !isExporting,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("export_direct_share_instagram")
                    ) {
                        Text("Instagram")
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onDirectShare(ShareTarget.SYSTEM_CHOOSER)
                        },
                        enabled = !isExporting,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("export_direct_share_other")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("अन्य ऐप्स")
                    }
                }
            }
        }
    }
}

@Composable
private fun DestinationOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.36f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExportVideoCompleteDialog(
    outcome: VideoExportOutcome,
    onDismiss: () -> Unit,
    onShare: (ShareTarget) -> Unit,
    onSaveCopyToFolder: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val sizeText = remember(outcome.fileSizeBytes) {
        Formatter.formatShortFileSize(context, outcome.fileSizeBytes)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("export_video_complete_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF15803D),
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MP4 वीडियो तैयार है!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${outcome.widthPx}×${outcome.heightPx} • ${outcome.durationSeconds}s • $sizeText",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (outcome.savedToGallery) "सेव लोकेशन:" else "स्टेटस:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = outcome.galleryPath,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = when {
                                outcome.hasVoice -> "ऑडियो: आवाज़ व संगीत शामिल ✓"
                                outcome.hasAudio -> "ऑडियो: संगीत शामिल ✓"
                                else -> "ऑडियो: केवल वीडियो"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = {
                        PosterVideoExporter.openVideoPreview(context, outcome.shareCacheFile)
                            .onFailure {
                                onShowMessage("वीडियो प्लेयर नहीं मिला: ${it.localizedMessage.orEmpty()}")
                            }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("export_complete_play_video_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("एक्सपोर्ट किया वीडियो चलाकर देखें")
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { onShare(ShareTarget.WHATSAPP) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("export_complete_share_whatsapp")
                    ) {
                        Text("WhatsApp")
                    }
                    FilledTonalButton(
                        onClick = { onShare(ShareTarget.INSTAGRAM) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("export_complete_share_instagram")
                    ) {
                        Text("Instagram")
                    }
                    OutlinedButton(
                        onClick = { onShare(ShareTarget.SYSTEM_CHOOSER) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("export_complete_share_other")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("अन्य शेयर")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onSaveCopyToFolder,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("किसी अन्य फ़ोल्डर में सेव करें")
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("बंद करें")
                    }
                }
            }
        }
    }
}
