package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.model.FinishingOption
import com.example.model.PosterDraft
import com.example.model.PressSheetSize
import com.example.model.PrintJobSpec
import com.example.model.PrintMediaPreset
import com.example.model.PrintOperatorProMath
import com.example.model.StudioCanvasLayer
import com.example.model.StudioLanguage
import com.example.print.ProPrintEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.roundToInt

/**
 * 5× Pro Print Operator Production Workbench:
 * 1. Press Preflight & DPI Quality Auditor (score 0..100%)
 * 2. N-Up Press Sheet Imposition & Gang-Run PDF Exporter (A4 / A3 / 12×18 / 13×19 / 18×24)
 * 3. Commercial Job Costing, Finishing, GST & Commission Profit Quote Calculator + Ticket Share
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OperatorProStudioSuite(
    draft: PosterDraft,
    language: StudioLanguage,
    printSpec: PrintJobSpec,
    aiBackgroundUri: String?,
    layers: List<StudioCanvasLayer>,
    commissionPercent: Int,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableIntStateOf(0) }

    // Shared production state across Gang Sheet & Quote Calculator
    var selectedSheet by remember { mutableStateOf(PressSheetSize.SHEET_12X18) }
    var gapMm by remember { mutableFloatStateOf(3f) }
    var quantity by remember { mutableIntStateOf(100) }
    var selectedMedia by remember { mutableStateOf(PrintMediaPreset.ART_CARD_300) }
    var selectedFinishing by remember { mutableStateOf(FinishingOption.NONE) }
    var customRateInr by remember(selectedMedia) { mutableFloatStateOf(selectedMedia.defaultRateInr) }
    var wastagePercent by remember { mutableIntStateOf(5) }
    var gstPercent by remember { mutableIntStateOf(12) }
    var isExportingGangPdf by remember { mutableStateOf(false) }

    val preflight = remember(draft, printSpec) {
        PrintOperatorProMath.runPreflightAudit(draft, printSpec)
    }
    val imposition = remember(printSpec.widthInches, printSpec.heightInches, selectedSheet, gapMm, printSpec.bleedMm, quantity) {
        PrintOperatorProMath.calculateImposition(
            jobWidthInches = printSpec.widthInches,
            jobHeightInches = printSpec.heightInches,
            sheet = selectedSheet,
            gapMm = gapMm,
            bleedMm = printSpec.bleedMm,
            quantity = quantity
        )
    }
    val quote = remember(selectedMedia, selectedFinishing, preflight.areaSqFt, quantity, customRateInr, wastagePercent, gstPercent, commissionPercent) {
        PrintOperatorProMath.calculateQuote(
            media = selectedMedia,
            finishing = selectedFinishing,
            areaSqFt = preflight.areaSqFt,
            quantity = quantity,
            customRateInr = customRateInr,
            wastagePercent = wastagePercent,
            gstPercent = gstPercent,
            commissionPercent = commissionPercent
        )
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("operator_pro_studio_suite")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pro Print Press Suite (5× एडवांस वर्कबेंच)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Preflight ऑडिट • N-Up गैंग शीट PDF • कमर्शियल कोट व जॉब टिकट",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (preflight.scorePercent >= 80) Color(0xFFECFDF5) else Color(0xFFFFFBEB)
                ) {
                    Text(
                        text = "${preflight.scorePercent}% Ready",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (preflight.scorePercent >= 80) Color(0xFF065F46) else Color(0xFF92400E),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            TabRow(selectedTabIndex = activeTab) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Preflight", maxLines = 1) },
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("op_suite_tab_preflight")
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Gang Sheet", maxLines = 1) },
                    icon = { Icon(Icons.Default.GridView, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("op_suite_tab_gang")
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    text = { Text("Quote/Bill", maxLines = 1) },
                    icon = { Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("op_suite_tab_quote")
                )
            }

            when (activeTab) {
                0 -> {
                    LinearProgressIndicator(
                        progress = { preflight.scorePercent / 100f },
                        color = if (preflight.scorePercent >= 80) Color(0xFF15803D) else Color(0xFFD97706),
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SuiteStatChip("लक्षित आउटपुट", "${preflight.targetWidthPx}×${preflight.targetHeightPx} px", Modifier.weight(1f))
                        SuiteStatChip("कुल एरिया", "${String.format(Locale.US, "%.2f", preflight.areaSqFt)} sq.ft", Modifier.weight(1f))
                    }
                    preflight.checks.forEach { check ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (check.passed) Color(0xFFECFDF5) else Color(0xFFFFFBEB),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (check.passed) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (check.passed) Color(0xFF15803D) else Color(0xFFD97706),
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(check.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(check.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                1 -> {
                    Text("प्रेस शीट साइज़ चुनें (Auto Portrait/90° Best Fit):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PressSheetSize.entries.forEach { sheet ->
                            FilterChip(
                                selected = selectedSheet == sheet,
                                onClick = { selectedSheet = sheet },
                                label = { Text(sheet.label, maxLines = 1) },
                                modifier = Modifier.testTag("gang_sheet_${sheet.id}")
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("मात्रा (Quantity): $quantity", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { quantity = (quantity - 25).coerceAtLeast(1) }) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease qty")
                        }
                        IconButton(onClick = { quantity = (quantity + 25).coerceAtMost(50000) }) {
                            Icon(Icons.Default.Add, contentDescription = "Increase qty")
                        }
                        IconButton(onClick = { gapMm = (gapMm + 1f).coerceAtMost(10f) }) {
                            Text("${gapMm.roundToInt()}mm", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SuiteStatChip("प्रति शीट", "${imposition.copiesPerSheet}-Up (${imposition.columns}×${imposition.rows})", Modifier.weight(1f))
                        SuiteStatChip("कुल शीट", "${imposition.totalSheetsNeeded}", Modifier.weight(1f))
                        SuiteStatChip("वेस्ट %", "${imposition.wastePercent}%${if (imposition.rotated90) " • 90°" else ""}", Modifier.weight(1f))
                    }

                    // Live visual sheet imposition grid preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio((selectedSheet.widthInches / selectedSheet.heightInches).coerceIn(0.65f, 1.5f))
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
                            val visRows = imposition.rows.coerceAtMost(8)
                            val visCols = imposition.columns.coerceAtMost(8)
                            repeat(visRows) {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    repeat(visCols) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                                .background(
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                                    RoundedCornerShape(3.dp)
                                                )
                                                .border(0.75.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(3.dp))
                                                .padding(2.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (imposition.rotated90) "90°" else "Up",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    isExportingGangPdf = true
                                    val res = withContext(Dispatchers.IO) {
                                        runCatching {
                                            ProPrintEngine.exportGangSheetPdf(
                                                context = context,
                                                draft = draft,
                                                language = language,
                                                spec = printSpec,
                                                imposition = imposition,
                                                gapMm = gapMm,
                                                aiBackgroundUri = aiBackgroundUri,
                                                layers = layers
                                            )
                                        }
                                    }
                                    isExportingGangPdf = false
                                    res.fold(
                                        onSuccess = { file ->
                                            ProPrintEngine.launchDirectPrintJob(context, file, "${draft.title.ifBlank { "GangSheet" }}_${imposition.copiesPerSheet}up")
                                                .onFailure { onShowMessage(it.localizedMessage ?: "प्रिंटर उपलब्ध नहीं है।") }
                                        },
                                        onFailure = { onShowMessage("Gang Sheet PDF त्रुटि: ${it.localizedMessage}") }
                                    )
                                }
                            },
                            enabled = !isExportingGangPdf,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("export_gang_sheet_print_button")
                        ) {
                            if (isExportingGangPdf) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            else Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("शीट प्रिंट", maxLines = 1)
                        }

                        FilledTonalButton(
                            onClick = {
                                scope.launch {
                                    isExportingGangPdf = true
                                    val res = withContext(Dispatchers.IO) {
                                        runCatching {
                                            ProPrintEngine.exportGangSheetPdf(
                                                context = context,
                                                draft = draft,
                                                language = language,
                                                spec = printSpec,
                                                imposition = imposition,
                                                gapMm = gapMm,
                                                aiBackgroundUri = aiBackgroundUri,
                                                layers = layers
                                            )
                                        }
                                    }
                                    isExportingGangPdf = false
                                    res.fold(
                                        onSuccess = { file -> ProPrintEngine.shareRipReadyPdf(context, file, printSpec, "${draft.title} (${imposition.copiesPerSheet}-Up Gang Sheet)") },
                                        onFailure = { onShowMessage("Gang Sheet शेयर त्रुटि: ${it.localizedMessage}") }
                                    )
                                }
                            },
                            enabled = !isExportingGangPdf,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("export_gang_sheet_share_button")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("शीट शेयर", maxLines = 1)
                        }
                    }
                }

                else -> {
                    Text("मीडिया चुनें:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PrintMediaPreset.entries.forEach { media ->
                            FilterChip(
                                selected = selectedMedia == media,
                                onClick = { selectedMedia = media },
                                label = { Text(media.labelHindi, maxLines = 1) }
                            )
                        }
                    }
                    Text("फिनिशिंग विकल्प:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FinishingOption.entries.forEach { fin ->
                            FilterChip(
                                selected = selectedFinishing == fin,
                                onClick = { selectedFinishing = fin },
                                label = { Text(fin.labelHindi, maxLines = 1) }
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "दर: ₹${String.format(Locale.US, "%.1f", customRateInr)}${if (selectedMedia.isPerSqFt) "/sq.ft" else "/pc"} • Qty: $quantity",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { customRateInr = (customRateInr - 1f).coerceAtLeast(0.5f) }) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease rate")
                        }
                        IconButton(onClick = { customRateInr = (customRateInr + 1f).coerceAtMost(2000f) }) {
                            Icon(Icons.Default.Add, contentDescription = "Increase rate")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0, 5, 12, 18).forEach { gst ->
                            FilterChip(
                                selected = gstPercent == gst,
                                onClick = { gstPercent = gst },
                                label = { Text("GST $gst%") }
                            )
                        }
                        FilterChip(
                            selected = wastagePercent > 0,
                            onClick = { wastagePercent = if (wastagePercent >= 10) 0 else wastagePercent + 5 },
                            label = { Text("Waste $wastagePercent%") }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFECFDF5),
                        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                "ग्राहक कोटेशन: ₹${quote.customerQuoteInr} (₹${String.format(Locale.US, "%.2f", quote.perPieceQuoteInr)}/पीस)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF065F46)
                            )
                            Text(
                                "मटेरियल ₹${quote.baseMaterialInr} + फिनिशिंग ₹${quote.finishingInr} + वेस्ट ₹${quote.wastageInr} + GST ₹${quote.gstInr}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF047857)
                            )
                            Text(
                                "प्लेटफ़ॉर्म शुल्क (${quote.commissionPercent}%): ₹${quote.platformFeeInr} • शॉप नेट प्राप्ति: ₹${quote.shopNetInr}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val slip = buildString {
                                appendLine("प्रिंट जॉब टिकट / कोटेशन (UtsavBhasha Studio)")
                                appendLine("डिज़ाइन: ${draft.title.ifBlank { "Custom Print" }}")
                                appendLine("साइज़: ${printSpec.sizeLabel} • ${printSpec.dpiPreset.label} • Bleed ${printSpec.bleedMm.roundToInt()}mm")
                                appendLine("मीडिया: ${selectedMedia.labelHindi} | फिनिशिंग: ${selectedFinishing.labelHindi}")
                                appendLine("मात्रा: $quantity | शीट प्लान: ${imposition.copiesPerSheet}-Up (${imposition.totalSheetsNeeded} × ${imposition.sheet.label})")
                                appendLine("कुल कोटेशन: ₹${quote.customerQuoteInr} (₹${String.format(Locale.US, "%.2f", quote.perPieceQuoteInr)}/pc)")
                                append("GST ($gstPercent%): ₹${quote.gstInr} • वेस्ट: $wastagePercent%")
                            }
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, slip)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(shareIntent, "जॉब टिकट / कोटेशन भेजें"))
                            }.onFailure {
                                onShowMessage("शेयर ऐप उपलब्ध नहीं है।")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("share_operator_job_ticket_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ग्राहक कोट / जॉब टिकट शेयर करें", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SuiteStatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}
