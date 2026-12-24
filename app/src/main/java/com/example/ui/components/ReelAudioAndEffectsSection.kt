package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.media.LiveVoiceSpeaker
import com.example.media.MicVoiceRecorder
import com.example.media.ReelAudioPreviewPlayer
import com.example.model.ParticleDensity
import com.example.model.PosterAnimationStyle
import com.example.model.PosterDraft
import com.example.model.ReelMusicCategory
import com.example.model.ReelMusicTrack
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory
import com.example.model.VoiceOverMode
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FestivalEffectsAndAnimationCard(
    draft: PosterDraft,
    onUpdateAnimationStyle: (PosterAnimationStyle) -> Unit,
    onUpdateParticleDensity: (ParticleDensity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isFestival = draft.category == TemplateCategory.FESTIVALS
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (draft.animationStyle == PosterAnimationStyle.FESTIVE_PARTICLES_SPARKLE) {
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.36f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (draft.animationStyle == PosterAnimationStyle.FESTIVE_PARTICLES_SPARKLE) {
                MaterialTheme.colorScheme.tertiary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("festival_effects_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "✨ Festival Particles & Sparkle Effects",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isFestival) {
                                "त्योहार पोस्टर पर चमकते गोल्डन कण व स्पार्कल जोड़ें"
                            } else {
                                "लाइव एनीमेशन और MP4 वीडियो इफ़ेक्ट चुनें"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "NEW",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PosterAnimationStyle.entries.forEach { style ->
                    val label = if (style == PosterAnimationStyle.FESTIVE_PARTICLES_SPARKLE) {
                        "${style.emoji} ${style.label} ✨"
                    } else {
                        "${style.emoji} ${style.label}"
                    }
                    FilterChip(
                        selected = draft.animationStyle == style,
                        onClick = { onUpdateAnimationStyle(style) },
                        label = {
                            Text(
                                text = label,
                                fontWeight = if (draft.animationStyle == style) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        },
                        modifier = Modifier.testTag("editor_anim_style_${style.id}")
                    )
                }
            }

            if (draft.animationStyle != PosterAnimationStyle.NONE) {
                Text(
                    text = "Sparkle & Particle Density (चमक की मात्रा)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ParticleDensity.entries.forEach { density ->
                        FilterChip(
                            selected = draft.particleDensity == density,
                            onClick = { onUpdateParticleDensity(density) },
                            label = {
                                Text(
                                    text = "${density.emoji} ${density.label}",
                                    fontSize = 12.sp
                                )
                            },
                            modifier = Modifier.testTag("particle_density_${density.id}")
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReelMusicAndVoiceOverCard(
    draft: PosterDraft,
    language: StudioLanguage,
    isExportingVideo: Boolean,
    onSelectMusicTrack: (ReelMusicTrack) -> Unit,
    onPickCustomMusic: (uri: String, displayName: String) -> Unit,
    onUpdateMusicVolume: (Float) -> Unit,
    onSelectVoiceOverMode: (VoiceOverMode) -> Unit,
    onUpdateVoiceOverScript: (String) -> Unit,
    onSaveVoiceOverAudio: (uri: String, displayName: String, isMic: Boolean) -> Unit,
    onShowMessage: (String) -> Unit,
    onExportVideoWithAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedCategoryFilter by remember { mutableStateOf<ReelMusicCategory?>(null) }
    var isPreviewPlaying by remember { mutableStateOf(false) }
    var isVoiceGenerating by remember { mutableStateOf(false) }
    var isLiveSpeaking by remember { mutableStateOf(false) }
    var voiceStatusText by remember { mutableStateOf<String?>(null) }
    var voiceErrorText by remember { mutableStateOf<String?>(null) }
    var voiceElapsedSec by remember { mutableFloatStateOf(0f) }
    var voiceTotalSec by remember { mutableFloatStateOf(0f) }
    var showFullReelPreview by remember { mutableStateOf(false) }
    var isMicRecording by remember { mutableStateOf(false) }
    var micProgressSec by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        onDispose {
            ReelAudioPreviewPlayer.stop()
            LiveVoiceSpeaker.stop()
            MicVoiceRecorder.stopRecording()
        }
    }

    val customMusicLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val displayName = resolveAudioDisplayName(context, uri, "Custom Music")
            onPickCustomMusic(uri.toString(), displayName)
            onShowMessage("🎵 संगीत जुड़ा: $displayName")
        }
    }

    val customVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val displayName = resolveAudioDisplayName(context, uri, "Voice Clip")
            onSaveVoiceOverAudio(uri.toString(), displayName, false)
            onShowMessage("📁 वॉइस-ओवर जुड़ा: $displayName")
        }
    }

    val beginMicCapture = {
        val started = MicVoiceRecorder.startRecording(
            context = context,
            onProgressSec = { sec -> micProgressSec = sec },
            onFinished = { file ->
                isMicRecording = false
                if (file != null && file.exists()) {
                    onSaveVoiceOverAudio(Uri.fromFile(file).toString(), "My Voice (${micProgressSec.roundToInt().coerceAtLeast(1)}s)", true)
                    onShowMessage("🎙️ आपकी आवाज़ वीडियो के लिए रिकॉर्ड हो गई!")
                } else {
                    onShowMessage("रिकॉर्डिंग सेव नहीं हो सकी — कृपया पुनः प्रयास करें।")
                }
            }
        )
        if (started) {
            isMicRecording = true
            micProgressSec = 0f
        } else {
            onShowMessage("माइक्रोफ़ोन शुरू नहीं हो सका।")
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            beginMicCapture()
        } else {
            onShowMessage("माइक रिकॉर्डिंग के लिए Microphone अनुमति आवश्यक है।")
        }
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("reel_audio_voiceover_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "🎵 Music & Voice-Over (वीडियो ग्रीटिंग ऑडियो)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "भक्ति (Devotional), उत्सव संगीत या अपनी आवाज़ MP4 वीडियो में जोड़ें",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Music Category Filter Row
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedCategoryFilter == null,
                    onClick = { selectedCategoryFilter = null },
                    label = { Text("All Tracks", fontSize = 12.sp) },
                    modifier = Modifier.testTag("music_cat_all")
                )
                FilterChip(
                    selected = selectedCategoryFilter == ReelMusicCategory.DEVOTIONAL,
                    onClick = { selectedCategoryFilter = ReelMusicCategory.DEVOTIONAL },
                    label = { Text("🪔 Devotional (भक्ति)", fontSize = 12.sp) },
                    modifier = Modifier.testTag("music_cat_devotional")
                )
                FilterChip(
                    selected = selectedCategoryFilter == ReelMusicCategory.CELEBRATORY,
                    onClick = { selectedCategoryFilter = ReelMusicCategory.CELEBRATORY },
                    label = { Text("🎉 Celebratory (उत्सव)", fontSize = 12.sp) },
                    modifier = Modifier.testTag("music_cat_celebratory")
                )
            }

            // Tracks list filtered by category
            val visibleTracks = remember(selectedCategoryFilter) {
                when (selectedCategoryFilter) {
                    ReelMusicCategory.DEVOTIONAL -> listOf(ReelMusicTrack.NONE) + ReelMusicTrack.devotionalTracks
                    ReelMusicCategory.CELEBRATORY -> listOf(ReelMusicTrack.NONE) + ReelMusicTrack.celebratoryTracks
                    else -> ReelMusicTrack.entries
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                visibleTracks.forEach { track ->
                    val selected = draft.reelMusicTrack == track
                    FilterChip(
                        selected = selected,
                        onClick = {
                            if (track == ReelMusicTrack.CUSTOM_AUDIO) {
                                customMusicLauncher.launch(arrayOf("audio/*"))
                            } else {
                                onSelectMusicTrack(track)
                            }
                        },
                        label = {
                            val labelText = if (track == ReelMusicTrack.CUSTOM_AUDIO && !draft.customMusicName.isNullOrBlank()) {
                                "${track.emoji} ${draft.customMusicName.take(16)}"
                            } else {
                                "${track.emoji} ${track.label}"
                            }
                            Text(
                                text = labelText,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.testTag("music_track_${track.id}")
                    )
                }
            }

            if (draft.reelMusicTrack != ReelMusicTrack.NONE) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${draft.reelMusicTrack.emoji} ${draft.reelMusicTrack.label} • ${draft.reelMusicTrack.subtitle}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${(draft.musicVolume * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = draft.musicVolume,
                            onValueChange = onUpdateMusicVolume,
                            valueRange = 0.15f..1.0f,
                            modifier = Modifier.testTag("music_volume_slider")
                        )
                    }
                }
            }

            // Voice-Over Mode Selector
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RecordVoiceOver,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Voice-Over Narration (आवाज़ व बधाई संदेश)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VoiceOverMode.entries.forEach { mode ->
                    val selected = draft.voiceOverMode == mode
                    FilterChip(
                        selected = selected,
                        onClick = {
                            when (mode) {
                                VoiceOverMode.CUSTOM_VOICE_FILE -> customVoiceLauncher.launch(arrayOf("audio/*"))
                                VoiceOverMode.AI_SPOKEN_GREETING -> {
                                    onSelectVoiceOverMode(mode)
                                    if (draft.voiceOverScript.isBlank()) {
                                        onUpdateVoiceOverScript(draft.defaultVoiceOverScript())
                                    }
                                }
                                else -> onSelectVoiceOverMode(mode)
                            }
                        },
                        label = {
                            Text(
                                text = "${mode.emoji} ${mode.label}",
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        modifier = Modifier.testTag("voiceover_mode_${mode.id}")
                    )
                }
            }

            // Voice-Over Controls per selected mode
            when (draft.voiceOverMode) {
                VoiceOverMode.AI_SPOKEN_GREETING -> {
                    val activeScript = draft.voiceOverScript.ifBlank { draft.defaultVoiceOverScript() }
                    OutlinedTextField(
                        value = activeScript,
                        onValueChange = {
                            onUpdateVoiceOverScript(it)
                            voiceErrorText = null
                        },
                        label = { Text("Spoken Greeting Script (${language.nativeName})") },
                        placeholder = { Text(draft.defaultVoiceOverScript()) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voiceover_script_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "वीडियो लंबाई आवाज़ के हिसाब से 5–15 सेकंड तक अपने-आप सेट होगी",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                onUpdateVoiceOverScript(draft.defaultVoiceOverScript())
                                voiceStatusText = null
                                voiceErrorText = null
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reset_voice_script_button")
                        ) {
                            Text("Sync Poster Text", fontSize = 12.sp)
                        }
                    }

                    // Dedicated Generate & Listen box so user can hear & see generated voice
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        if (isPreviewPlaying || isVoiceGenerating || isLiveSpeaking) {
                                            ReelAudioPreviewPlayer.stop()
                                            LiveVoiceSpeaker.stop()
                                            isPreviewPlaying = false
                                            isVoiceGenerating = false
                                            isLiveSpeaking = false
                                            voiceStatusText = "रुका हुआ है"
                                        } else {
                                            isVoiceGenerating = true
                                            voiceErrorText = null
                                            voiceElapsedSec = 0f
                                            voiceStatusText = "${language.nativeName} आवाज़ बन रही है..."
                                            scope.launch {
                                                ReelAudioPreviewPlayer.playPreview(
                                                    context = context,
                                                    draft = draft,
                                                    language = language,
                                                    voiceOnly = true,
                                                    onPrepared = { resolved ->
                                                        isVoiceGenerating = false
                                                        voiceTotalSec = resolved.durationSeconds
                                                        voiceStatusText = resolved.statusMessage
                                                        if (resolved.voiceError != null && !resolved.hasVoice) {
                                                            voiceErrorText = resolved.voiceError
                                                        } else if (resolved.hasVoice) {
                                                            isPreviewPlaying = true
                                                        }
                                                    },
                                                    onProgress = { elapsed, total ->
                                                        voiceElapsedSec = elapsed
                                                        voiceTotalSec = total
                                                    },
                                                    onError = { err ->
                                                        voiceErrorText = err
                                                        isPreviewPlaying = false
                                                        isVoiceGenerating = false
                                                    },
                                                    onComplete = {
                                                        isPreviewPlaying = false
                                                        isVoiceGenerating = false
                                                    }
                                                )
                                            }
                                        }
                                    },
                                    enabled = !isMicRecording,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("generate_listen_voice_button")
                                ) {
                                    if (isVoiceGenerating) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isPreviewPlaying || isLiveSpeaking) Icons.Default.Stop else Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            isVoiceGenerating -> "आवाज़ बन रही..."
                                            isPreviewPlaying || isLiveSpeaking -> "रोकें"
                                            else -> "आवाज़ बनाएँ व सुनें"
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        ReelAudioPreviewPlayer.stop()
                                        isPreviewPlaying = false
                                        isVoiceGenerating = false
                                        if (isLiveSpeaking) {
                                            LiveVoiceSpeaker.stop()
                                            isLiveSpeaking = false
                                        } else {
                                            isLiveSpeaking = true
                                            voiceErrorText = null
                                            voiceStatusText = "लाइव स्पीकर से सुनाई जा रही है..."
                                            LiveVoiceSpeaker.speak(
                                                context = context,
                                                text = activeScript,
                                                language = language,
                                                onFinished = {
                                                    isLiveSpeaking = false
                                                    voiceStatusText = "लाइव सुनना पूरा हुआ ✓"
                                                },
                                                onError = { err ->
                                                    isLiveSpeaking = false
                                                    voiceErrorText = err
                                                }
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("speak_live_voice_button")
                                ) {
                                    Icon(
                                        imageVector = if (isLiveSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                                        contentDescription = "Speak live",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isLiveSpeaking) "रोकें" else "Live")
                                }
                            }

                            VoiceWaveformBar(isActive = isPreviewPlaying || isLiveSpeaking || isVoiceGenerating)

                            if (voiceTotalSec > 0f) {
                                LinearProgressIndicator(
                                    progress = { (voiceElapsedSec / voiceTotalSec).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            val infoText = voiceErrorText ?: voiceStatusText
                            if (!infoText.isNullOrBlank()) {
                                Text(
                                    text = infoText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (voiceErrorText != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                VoiceOverMode.MIC_RECORDING -> {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        if (isMicRecording) {
                                            MicVoiceRecorder.stopRecording()
                                        } else if (MicVoiceRecorder.hasMicPermission(context)) {
                                            beginMicCapture()
                                        } else {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    colors = if (isMicRecording) {
                                        ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error,
                                            contentColor = Color.White
                                        )
                                    } else {
                                        ButtonDefaults.buttonColors()
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("mic_record_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = if (isMicRecording) Icons.Default.Stop else Icons.Default.Mic,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isMicRecording) "Stop (${micProgressSec.roundToInt()}s / 5s)" else "Record Voice (5s)"
                                    )
                                }

                                if (!draft.voiceOverName.isNullOrBlank()) {
                                    Text(
                                        text = "✓ ${draft.voiceOverName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                            if (isMicRecording) {
                                LinearProgressIndicator(
                                    progress = { (micProgressSec / 5f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                VoiceOverMode.CUSTOM_VOICE_FILE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { customVoiceLauncher.launch(arrayOf("audio/*")) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("pick_custom_voice_button")
                        ) {
                            Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = draft.voiceOverName?.take(22) ?: "Choose Voice Audio"
                            )
                        }
                    }
                }

                VoiceOverMode.NONE -> Unit
            }

            // Full Live Reel Preview (Video + Audio + Spoken Script) + Export/Share Destination Chooser
            val hasAnyAudio = draft.reelMusicTrack != ReelMusicTrack.NONE || draft.voiceOverMode != VoiceOverMode.NONE
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        ReelAudioPreviewPlayer.stop()
                        LiveVoiceSpeaker.stop()
                        isPreviewPlaying = false
                        isLiveSpeaking = false
                        isVoiceGenerating = false
                        showFullReelPreview = true
                    },
                    enabled = !isMicRecording,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("preview_reel_audio_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasAnyAudio) "वीडियो + आवाज़ प्रीव्यू देखें" else "वीडियो एनीमेशन प्रीव्यू देखें",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = {
                        ReelAudioPreviewPlayer.stop()
                        LiveVoiceSpeaker.stop()
                        isPreviewPlaying = false
                        isLiveSpeaking = false
                        onExportVideoWithAudio()
                    },
                    enabled = !isExportingVideo && !isMicRecording,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("export_video_with_audio_button")
                ) {
                    if (isExportingVideo) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            imageVector = if (hasAnyAudio) Icons.Default.GraphicEq else Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isExportingVideo) "MP4 तैयार हो रहा है..." else "Export / Share Video (कहाँ सेव करें चुनें)",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    if (showFullReelPreview) {
        ReelVideoPreviewDialog(
            draft = draft,
            language = language,
            onDismiss = { showFullReelPreview = false },
            onOpenExportSheet = onExportVideoWithAudio,
            onShowMessage = onShowMessage
        )
    }
}

private fun resolveAudioDisplayName(context: Context, uri: Uri, fallback: String): String {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) c.getString(idx)?.takeIf { it.isNotBlank() } else null
            } else null
        }
    }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() } ?: fallback
}
