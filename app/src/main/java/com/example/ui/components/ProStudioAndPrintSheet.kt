package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BackSideCardDraft
import com.example.model.CardSide
import com.example.model.LayerKind
import com.example.model.PosterDraft
import com.example.model.PrintDpiPreset
import com.example.model.PrintJobSpec
import com.example.model.PrintSizeStandard
import com.example.model.StudioCanvasLayer
import com.example.model.StudioGuideSettings
import com.example.model.StudioLanguage
import com.example.print.ProPrintEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val CMYK_SAFE_BG_SWATCHES = listOf(
    0xCC991B1BL, // Deep Crimson
    0xCC1E3A8AL, // Royal Press Blue
    0xCCD97706L, // Marigold Amber
    0xCC065F46L, // Forest Emerald
    0xCC111827L, // Rich Press Black
    0xCC6B21A8L, // Royal Purple
    0xFFFFFFFFL  // Crisp White
)

private val CMYK_SAFE_TEXT_SWATCHES = listOf(
    0xFFFFFFFFL,
    0xFFFEF08AL,
    0xFF111827L,
    0xFFFDE68AL,
    0xFF991B1BL,
    0xFF1E3A8AL
)

/**
 * Interactive drag/pinch-resize/rotate overlay for StudioCanvasLayer vector shapes
 * plus CorelDraw-style Grid, Center Crosshair, Bleed/Safe-Zone guides & CMYK Soft-Proof tint.
 */
@Composable
fun InteractiveCanvasLayerOverlay(
    layers: List<StudioCanvasLayer>,
    activeSide: CardSide,
    selectedLayerId: String?,
    onSelectLayer: (String?) -> Unit,
    onTransformLayer: (id: String, dxNorm: Float, dyNorm: Float, scaleFactor: Float, rotateDelta: Float) -> Unit,
    guides: StudioGuideSettings = StudioGuideSettings(),
    printSizeLabel: String = "",
    modifier: Modifier = Modifier
) {
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    val visibleLayers = layers.filter { it.isVisible && it.side == activeSide }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { boxSize = it }
    ) {
        // Optional subtle CMYK Soft-Proof preview filter (shows slightly warmer matte print gamut)
        if (guides.cmykSoftProof) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x164A3E2A))
            )
        }

        // CorelDraw-style Grid / Center Crosshair / Safe-Zone guides
        if (guides.showGrid || guides.showCenterGuides || guides.showBleedSafeZone) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (guides.showGrid) {
                    val cols = 6
                    val rows = 8
                    val lineColor = Color.White.copy(alpha = 0.22f)
                    for (i in 1 until cols) {
                        val x = size.width * i / cols
                        drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    }
                    for (j in 1 until rows) {
                        val y = size.height * j / rows
                        drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    }
                }
                if (guides.showCenterGuides) {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    val c = Color(0xFFFBBF24).copy(alpha = 0.55f)
                    drawLine(c, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), strokeWidth = 1.5f, pathEffect = dash)
                    drawLine(c, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 1.5f, pathEffect = dash)
                }
                if (guides.showBleedSafeZone) {
                    val pad = size.minDimension * 0.045f
                    drawRect(
                        color = Color(0xFF38BDF8).copy(alpha = 0.65f),
                        topLeft = Offset(pad, pad),
                        size = androidx.compose.ui.geometry.Size(size.width - pad * 2f, size.height - pad * 2f),
                        style = Stroke(width = 1.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
                    )
                }
            }
        }

        // Physical Print Ruler Dimension Chip
        if (guides.showRulerLabels && printSizeLabel.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color.Black.copy(alpha = 0.62f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
            ) {
                Text(
                    text = printSizeLabel,
                    color = Color(0xFFFBBF24),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        visibleLayers.forEach { layer ->
            val isSelected = layer.id == selectedLayerId
            val pxW = boxSize.width.coerceAtLeast(1)
            val pxH = boxSize.height.coerceAtLeast(1)
            val offX = (layer.offsetX * pxW).roundToInt()
            val offY = (layer.offsetY * pxH).roundToInt()

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset { IntOffset(offX, offY) }
                    .scale(layer.scale.coerceIn(0.4f, 3.0f))
                    .rotate(layer.rotationDeg)
                    .alpha(layer.opacity.coerceIn(0.15f, 1f))
                    .pointerInput(layer.id, layer.isLocked, pxW, pxH) {
                        detectTransformGestures { _, pan, zoom, rotation ->
                            if (!layer.isLocked) {
                                onSelectLayer(layer.id)
                                onTransformLayer(
                                    layer.id,
                                    pan.x / pxW.toFloat(),
                                    pan.y / pxH.toFloat(),
                                    zoom,
                                    rotation
                                )
                            }
                        }
                    }
                    .clickable { onSelectLayer(layer.id) }
                    .then(
                        if (isSelected) {
                            Modifier.border(1.5.dp, Color(0xFFFBBF24), RoundedCornerShape(10.dp))
                        } else {
                            Modifier
                        }
                    )
            ) {
                when (layer.kind) {
                    LayerKind.DIVIDER -> {
                        Box(
                            modifier = Modifier
                                .width(150.dp)
                                .height(6.dp)
                                .background(Color(layer.bgColorArgb), RoundedCornerShape(50))
                        )
                    }
                    LayerKind.RIBBON -> {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val notch = size.height * 0.28f
                                val p = Path().apply {
                                    moveTo(-16f, 0f)
                                    lineTo(size.width + 16f, 0f)
                                    lineTo(size.width + 16f - notch, size.height / 2f)
                                    lineTo(size.width + 16f, size.height)
                                    lineTo(-16f, size.height)
                                    lineTo(-16f + notch, size.height / 2f)
                                    close()
                                }
                                drawPath(p, color = Color(layer.bgColorArgb))
                                if (layer.strokeWidthDp > 0.2f) {
                                    drawPath(p, color = Color(layer.strokeColorArgb), style = Stroke(width = layer.strokeWidthDp * 2f))
                                }
                            }
                            Text(layer.text, color = Color(layer.textColorArgb), fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                    }
                    LayerKind.CIRCLE_SEAL -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(76.dp)
                                .background(Color(layer.bgColorArgb), CircleShape)
                                .border(
                                    width = if (layer.strokeWidthDp > 0.2f) layer.strokeWidthDp.dp else 1.5.dp,
                                    color = Color(if (layer.strokeWidthDp > 0.2f) layer.strokeColorArgb else layer.textColorArgb),
                                    shape = CircleShape
                                )
                                .padding(6.dp)
                        ) {
                            Text(layer.text, color = Color(layer.textColorArgb), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, lineHeight = 12.sp)
                        }
                    }
                    LayerKind.STARBURST -> {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(84.dp)) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val outerR = size.minDimension / 2f
                                val innerR = outerR * 0.78f
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val pts = 16
                                val path = Path()
                                for (i in 0 until pts * 2) {
                                    val r = if (i % 2 == 0) outerR else innerR
                                    val a = Math.PI * i / pts
                                    val x = cx + (cos(a) * r).toFloat()
                                    val y = cy + (sin(a) * r).toFloat()
                                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                path.close()
                                drawPath(path, Color(layer.bgColorArgb))
                                if (layer.strokeWidthDp > 0.2f) {
                                    drawPath(path, Color(layer.strokeColorArgb), style = Stroke(width = layer.strokeWidthDp * 2f))
                                }
                            }
                            Text(layer.text, color = Color(layer.textColorArgb), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, modifier = Modifier.padding(10.dp), lineHeight = 12.sp)
                        }
                    }
                    LayerKind.BADGE -> {
                        Box(
                            modifier = Modifier
                                .background(Color(layer.bgColorArgb), RoundedCornerShape(50))
                                .then(if (layer.strokeWidthDp > 0.2f) Modifier.border(layer.strokeWidthDp.dp, Color(layer.strokeColorArgb), RoundedCornerShape(50)) else Modifier)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(layer.text, color = Color(layer.textColorArgb), fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                    }
                    LayerKind.SHAPE -> {
                        Box(
                            modifier = Modifier
                                .background(Color(layer.bgColorArgb), RoundedCornerShape(10.dp))
                                .then(if (layer.strokeWidthDp > 0.2f) Modifier.border(layer.strokeWidthDp.dp, Color(layer.strokeColorArgb), RoundedCornerShape(10.dp)) else Modifier)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(layer.text, color = Color(layer.textColorArgb), fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                    }
                    LayerKind.TEXT -> {
                        Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)) {
                            Text(layer.text, color = Color(layer.textColorArgb), fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full CorelDraw/Photoshop-class Studio & Print Engine Card.
 * Role-aware: Print Operators (or Admin) get full unlocked High-DPI RIP PDF & Direct Printing;
 * Customers keep full design/AI tools and can order physical prints or upgrade to Print Partner.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProStudioAndPrintCard(
    draft: PosterDraft,
    language: StudioLanguage,
    activeSide: CardSide,
    backDraft: BackSideCardDraft,
    layers: List<StudioCanvasLayer>,
    selectedLayerId: String?,
    canUndo: Boolean,
    canRedo: Boolean,
    aiBackgroundUri: String?,
    printSpec: PrintJobSpec,
    guides: StudioGuideSettings,
    isPrintOperatorUnlocked: Boolean,
    onChangeActiveSide: (CardSide) -> Unit,
    onUpdateBackDraft: (BackSideCardDraft) -> Unit,
    onAddLayer: (LayerKind, String) -> Unit,
    onSelectLayer: (String?) -> Unit,
    onUpdateLayer: (StudioCanvasLayer) -> Unit,
    onDuplicateLayer: (String) -> Unit,
    onMoveLayerOrder: (String, Boolean) -> Unit,
    onApplyAiLayers: (List<StudioCanvasLayer>) -> Unit,
    onDeleteLayer: (String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSetAiBackgroundUri: (String?) -> Unit,
    onUpdatePrintSpec: (PrintJobSpec) -> Unit,
    onUpdateGuides: (StudioGuideSettings) -> Unit,
    onOpenPrintMarketplace: () -> Unit,
    onShowMessage: (String) -> Unit,
    isPaidForAi: Boolean = false,
    isVerifiedAdmin: Boolean = false,
    quotaConfig: com.example.model.AiQuotaControlConfig = com.example.model.AiQuotaControlConfig.DEFAULT,
    operatorCommissionPercent: Int = com.example.model.PrintCommissionPolicy.DEFAULT_COMMISSION_PERCENT,
    onWatchRewardedAdForBonus: () -> Unit = {},
    onOpenUpgradeSheet: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var newLayerText by remember { mutableStateOf("स्पेशल ऑफ़र ★") }
    var isExportingPdf by remember { mutableStateOf(false) }

    val selectedLayer = layers.firstOrNull { it.id == selectedLayerId }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Pro Vector Layer Studio + Guides + Front/Back Card Flipper
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pro_layer_editor_card")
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
                    Icon(Icons.Default.Layers, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("प्रो वेक्टर लेयर स्टूडियो (Corel / PS मोड)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("लेयर क्रम, रिबन/सील/स्टार शेप, स्ट्रोक, पारदर्शिता, ग्रिड व CMYK प्रूफ़", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onUndo, enabled = canUndo, modifier = Modifier.testTag("layer_undo_btn")) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                    }
                    IconButton(onClick = onRedo, enabled = canRedo, modifier = Modifier.testTag("layer_redo_btn")) {
                        Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                    }
                }

                // Guides & CMYK soft-proof toggle chips
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.GridOn, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("गाइड्स:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(
                        selected = guides.showGrid,
                        onClick = { onUpdateGuides(guides.copy(showGrid = !guides.showGrid)) },
                        label = { Text("Grid") }
                    )
                    FilterChip(
                        selected = guides.showCenterGuides,
                        onClick = { onUpdateGuides(guides.copy(showCenterGuides = !guides.showCenterGuides)) },
                        label = { Text("Center Snap") }
                    )
                    FilterChip(
                        selected = guides.showBleedSafeZone,
                        onClick = { onUpdateGuides(guides.copy(showBleedSafeZone = !guides.showBleedSafeZone)) },
                        label = { Text("Safe Zone") }
                    )
                    FilterChip(
                        selected = guides.cmykSoftProof,
                        onClick = { onUpdateGuides(guides.copy(cmykSoftProof = !guides.cmykSoftProof)) },
                        label = { Text("CMYK प्रूफ़") }
                    )
                }

                // Front / Back Flipper
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
                    CardSide.entries.forEach { side ->
                        FilterChip(
                            selected = activeSide == side,
                            onClick = { onChangeActiveSide(side) },
                            label = { Text(side.label) },
                            modifier = Modifier.testTag("card_side_${side.id}_chip")
                        )
                    }
                }

                if (activeSide == CardSide.BACK) {
                    OutlinedTextField(
                        value = backDraft.headline,
                        onValueChange = { onUpdateBackDraft(backDraft.copy(enabled = true, headline = it.take(80))) },
                        label = { Text("पीछे का हेडिंग (Back Side Heading)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = backDraft.servicesLine,
                        onValueChange = { onUpdateBackDraft(backDraft.copy(enabled = true, servicesLine = it.take(180))) },
                        label = { Text("सेवाएँ / उत्पाद विवरण") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = backDraft.timingLine,
                        onValueChange = { onUpdateBackDraft(backDraft.copy(enabled = true, timingLine = it.take(80))) },
                        label = { Text("समय / पता / नोट") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Add Vector Layer / Shape Element
                OutlinedTextField(
                    value = newLayerText,
                    onValueChange = { newLayerText = it.take(60) },
                    label = { Text("नया लेयर / शेप टेक्स्ट") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_layer_text_input")
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LayerKind.entries.forEach { kind ->
                        OutlinedButton(
                            onClick = {
                                val text = if (kind == LayerKind.DIVIDER) "Divider" else newLayerText.trim()
                                if (text.isNotBlank()) onAddLayer(kind, text)
                            },
                            modifier = Modifier.testTag("add_layer_${kind.id}_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(kind.label, maxLines = 1)
                        }
                    }
                }

                // Selected Layer Inspector (Z-Order, Duplicate, Lock, Visibility, Opacity, Scale, Rotate, Stroke, Colors)
                if (selectedLayer != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${selectedLayer.kind.label}: ${selectedLayer.text.take(18)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onMoveLayerOrder(selectedLayer.id, true) }) {
                                    Icon(Icons.Default.ArrowUpward, contentDescription = "Bring forward")
                                }
                                IconButton(onClick = { onMoveLayerOrder(selectedLayer.id, false) }) {
                                    Icon(Icons.Default.ArrowDownward, contentDescription = "Send backward")
                                }
                                IconButton(onClick = { onDuplicateLayer(selectedLayer.id) }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate layer")
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = selectedLayer.text,
                                    onValueChange = { onUpdateLayer(selectedLayer.copy(text = it.take(60))) },
                                    label = { Text("टेक्स्ट एडिट") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onUpdateLayer(selectedLayer.copy(isLocked = !selectedLayer.isLocked)) }) {
                                    Icon(if (selectedLayer.isLocked) Icons.Default.Lock else Icons.Default.LockOpen, contentDescription = "Lock/Unlock")
                                }
                                IconButton(onClick = { onUpdateLayer(selectedLayer.copy(isVisible = !selectedLayer.isVisible)) }) {
                                    Icon(if (selectedLayer.isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = "Show/Hide")
                                }
                                IconButton(onClick = { onDeleteLayer(selectedLayer.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                }
                            }

                            Text("साइज़ (${(selectedLayer.scale * 100).roundToInt()}%) • रोटेट (${selectedLayer.rotationDeg.roundToInt()}°)", style = MaterialTheme.typography.labelSmall)
                            Slider(value = selectedLayer.scale, onValueChange = { onUpdateLayer(selectedLayer.copy(scale = it)) }, valueRange = 0.5f..2.6f, enabled = !selectedLayer.isLocked)
                            Slider(value = selectedLayer.rotationDeg, onValueChange = { onUpdateLayer(selectedLayer.copy(rotationDeg = it)) }, valueRange = -180f..180f, enabled = !selectedLayer.isLocked)

                            Text("पारदर्शिता / Opacity (${(selectedLayer.opacity * 100).roundToInt()}%) • आउटलाइन (${selectedLayer.strokeWidthDp.roundToInt()}dp)", style = MaterialTheme.typography.labelSmall)
                            Slider(value = selectedLayer.opacity, onValueChange = { onUpdateLayer(selectedLayer.copy(opacity = it)) }, valueRange = 0.15f..1f, enabled = !selectedLayer.isLocked)
                            Slider(value = selectedLayer.strokeWidthDp, onValueChange = { onUpdateLayer(selectedLayer.copy(strokeWidthDp = it)) }, valueRange = 0f..5f, enabled = !selectedLayer.isLocked)

                            // CMYK-Safe Background & Text Color Swatches
                            Text("बैकग्राउंड कलर (CMYK-Safe)", style = MaterialTheme.typography.labelSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CMYK_SAFE_BG_SWATCHES.forEach { argb ->
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(Color(argb), CircleShape)
                                            .border(
                                                width = if (selectedLayer.bgColorArgb == argb) 2.5.dp else 1.dp,
                                                color = if (selectedLayer.bgColorArgb == argb) Color(0xFFFBBF24) else Color.Gray,
                                                shape = CircleShape
                                            )
                                            .clickable { onUpdateLayer(selectedLayer.copy(bgColorArgb = argb)) }
                                    )
                                }
                            }
                            Text("टेक्स्ट कलर", style = MaterialTheme.typography.labelSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CMYK_SAFE_TEXT_SWATCHES.forEach { argb ->
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(Color(argb), CircleShape)
                                            .border(
                                                width = if (selectedLayer.textColorArgb == argb) 2.5.dp else 1.dp,
                                                color = if (selectedLayer.textColorArgb == argb) Color(0xFFFBBF24) else Color.Gray,
                                                shape = CircleShape
                                            )
                                            .clickable { onUpdateLayer(selectedLayer.copy(textColorArgb = argb)) }
                                    )
                                }
                            }
                        }
                    }
                } else if (layers.any { it.side == activeSide }) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        layers.filter { it.side == activeSide }.forEach { lyr ->
                            FilterChip(selected = false, onClick = { onSelectLayer(lyr.id) }, label = { Text("${lyr.kind.label}: ${lyr.text.take(12)}") })
                        }
                    }
                }
            }
        }

        // 2. Advanced AI Pro Studio Panel (Director + Copy Rewriter + Pre-Press Critic + Style Presets BG)
        AiProStudioPanel(
            draft = draft,
            language = language,
            activeSide = activeSide,
            printSpec = printSpec,
            layers = layers,
            selectedLayer = selectedLayer,
            aiBackgroundUri = aiBackgroundUri,
            onApplyAiLayers = onApplyAiLayers,
            onReplaceSelectedLayerText = { newText ->
                if (selectedLayer != null) {
                    onUpdateLayer(selectedLayer.copy(text = newText.take(60)))
                }
            },
            onSetAiBackgroundUri = onSetAiBackgroundUri,
            onShowMessage = onShowMessage,
            isPaidOrOperatorUnlocked = isPaidForAi || isPrintOperatorUnlocked,
            isVerifiedAdmin = isVerifiedAdmin,
            quotaConfig = quotaConfig,
            onWatchRewardedAdForBonus = onWatchRewardedAdForBonus,
            onOpenUpgradeSheet = onOpenUpgradeSheet
        )

        // 3. Role-Gated Pro Print Engine (Unlocked for Print Operator/Partner & Admin; Customer orders via Print Hub)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.42f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pro_print_studio_card")
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        if (isPrintOperatorUnlocked) Icons.Default.Print else Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isPrintOperatorUnlocked) "प्रो प्रिंटिंग इंजन और डायरेक्ट प्रिंट" else "पार्टनर प्रिंटिंग इंजन (Print Operator Only)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPrintOperatorUnlocked) {
                                "High-DPI PDF (Bleed + Crop Marks), Wi-Fi/USB डायरेक्ट प्रिंट व Flex RIP शेयर"
                            } else {
                                "ग्राहक केवल डिज़ाइन व शेयर करें या सीधे प्रिंट ऑर्डर करें। खुद प्रिंट निकालने के लिए Print Operator प्लान चुनें।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (isPrintOperatorUnlocked) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PrintSizeStandard.entries.forEach { preset ->
                            FilterChip(
                                selected = printSpec.sizeLabel == preset.label,
                                onClick = {
                                    onUpdatePrintSpec(
                                        printSpec.copy(
                                            sizeLabel = preset.label,
                                            widthInches = preset.widthInches,
                                            heightInches = preset.heightInches
                                        )
                                    )
                                },
                                label = { Text(preset.label, maxLines = 1) },
                                modifier = Modifier.testTag("print_size_${preset.id}")
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrintDpiPreset.entries.forEach { dpi ->
                            FilterChip(
                                selected = printSpec.dpiPreset == dpi,
                                onClick = { onUpdatePrintSpec(printSpec.copy(dpiPreset = dpi)) },
                                label = { Text(dpi.label) }
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Bleed मार्जिन: ${printSpec.bleedMm.roundToInt()} mm", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onUpdatePrintSpec(printSpec.copy(bleedMm = (printSpec.bleedMm - 1f).coerceAtLeast(0f))) }) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease bleed")
                        }
                        Text("${printSpec.bleedMm.roundToInt()}mm", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { onUpdatePrintSpec(printSpec.copy(bleedMm = (printSpec.bleedMm + 1f).coerceAtMost(10f))) }) {
                            Icon(Icons.Default.Add, contentDescription = "Increase bleed")
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Crop / कटिंग मार्क्स और जॉब स्लग", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Switch(
                            checked = printSpec.includeCropMarks,
                            onCheckedChange = { onUpdatePrintSpec(printSpec.copy(includeCropMarks = it, includeRegistrationMarks = it)) }
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("2-पेज आगे-पीछे (Front + Back PDF)", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Switch(
                            checked = printSpec.includeBackSide,
                            onCheckedChange = { onUpdatePrintSpec(printSpec.copy(includeBackSide = it)) }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    isExportingPdf = true
                                    val res = withContext(Dispatchers.IO) {
                                        runCatching {
                                            ProPrintEngine.exportPrintReadyPdf(context, draft, language, printSpec, aiBackgroundUri, layers, backDraft)
                                        }
                                    }
                                    isExportingPdf = false
                                    res.fold(
                                        onSuccess = { file ->
                                            ProPrintEngine.launchDirectPrintJob(context, file, draft.title.ifBlank { "UtsavBhasha Print" })
                                                .onFailure { onShowMessage(it.localizedMessage ?: "प्रिंटर खुल नहीं सका।") }
                                        },
                                        onFailure = { onShowMessage("PDF त्रुटि: ${it.localizedMessage ?: "असफल"}") }
                                    )
                                }
                            },
                            enabled = !isExportingPdf,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("direct_print_button")
                        ) {
                            if (isExportingPdf) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            else Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("डायरेक्ट प्रिंट", maxLines = 1)
                        }

                        FilledTonalButton(
                            onClick = {
                                scope.launch {
                                    isExportingPdf = true
                                    val res = withContext(Dispatchers.IO) {
                                        runCatching {
                                            ProPrintEngine.exportPrintReadyPdf(context, draft, language, printSpec, aiBackgroundUri, layers, backDraft)
                                        }
                                    }
                                    isExportingPdf = false
                                    res.fold(
                                        onSuccess = { file -> ProPrintEngine.shareRipReadyPdf(context, file, printSpec, draft.title) },
                                        onFailure = { onShowMessage("RIP PDF त्रुटि: ${it.localizedMessage ?: "असफल"}") }
                                    )
                                }
                            },
                            enabled = !isExportingPdf,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("export_rip_pdf_button")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("RIP PDF शेयर", maxLines = 1)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    OperatorProStudioSuite(
                        draft = draft,
                        language = language,
                        printSpec = printSpec,
                        aiBackgroundUri = aiBackgroundUri,
                        layers = layers,
                        commissionPercent = operatorCommissionPercent,
                        onShowMessage = onShowMessage
                    )
                } else {
                    Button(
                        onClick = onOpenPrintMarketplace,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("unlock_operator_plan_button")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Print Operator प्लान खोलें (₹100/माह से)")
                    }
                }

                OutlinedButton(
                    onClick = onOpenPrintMarketplace,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("order_physical_print_marketplace_button")
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("फ्लेक्स / प्रेस / 3D प्रिंटर से फिजिकल प्रिंट ऑर्डर करें", fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}
