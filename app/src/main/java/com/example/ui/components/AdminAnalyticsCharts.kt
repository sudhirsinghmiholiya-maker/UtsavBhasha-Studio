package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AdminLiveAnalyticsState
import com.example.model.CompetitorBenchmarkRow
import com.example.model.CompetitorSuperiorityCatalog
import com.example.model.IndianLanguageSuperiorityMetric
import com.example.model.OverallSuperioritySummary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OverallSuperiorityCard(
    summary: OverallSuperioritySummary,
    modifier: Modifier = Modifier
) {
    val leadVsBest = (summary.utsavAvg - maxOf(summary.craftoAvg, summary.adBanaoAvg, summary.canvaAvg))
        .coerceAtLeast(0)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_overall_superiority_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFB45309),
                    modifier = Modifier.size(24.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "UtsavBhasha Studio • 12 Indian Languages Index",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${summary.totalLanguagesCompared} भारतीय भाषाओं में सभी प्रमुख प्रतिस्पर्धियों से +$leadVsBest पॉइंट आगे",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricBadgeChip(label = "UtsavBhasha Avg", value = "${summary.utsavAvg}/100", highlight = true)
                MetricBadgeChip(label = "Templates / Lang", value = "${summary.templatesPerLanguage}", highlight = false)
                MetricBadgeChip(label = "Lead vs #2", value = "+$leadVsBest pts", highlight = true)
            }

            ComparativeScoreBarRow(
                label = "UtsavBhasha Studio",
                score = summary.utsavAvg,
                barColor = Color(0xFF15803D),
                isWinner = true
            )
            ComparativeScoreBarRow(
                label = "Crafto",
                score = summary.craftoAvg,
                barColor = Color(0xFF64748B)
            )
            ComparativeScoreBarRow(
                label = "AdBanao",
                score = summary.adBanaoAvg,
                barColor = Color(0xFF0284C7)
            )
            ComparativeScoreBarRow(
                label = "Canva (Regional)",
                score = summary.canvaAvg,
                barColor = Color(0xFF7C3AED)
            )
        }
    }
}

@Composable
fun TwelveLanguageComparativeSection(
    metrics: List<IndianLanguageSuperiorityMetric>,
    liveAnalytics: AdminLiveAnalyticsState,
    modifier: Modifier = Modifier
) {
    var selectedLangCode by remember { mutableStateOf<String?>(null) }

    val filteredMetrics = remember(metrics, selectedLangCode) {
        if (selectedLangCode == null) metrics else metrics.filter { it.language.code == selectedLangCode }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Translate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column {
                Text(
                    text = "12 Indian Languages Superiority Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "भाषा चुनें या सभी 12 भाषाओं में टेम्पलेट, स्क्रिप्ट और लाइव यूज़र देखें",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
            modifier = Modifier.testTag("admin_12_language_filter_row")
        ) {
            item {
                FilterChip(
                    selected = selectedLangCode == null,
                    onClick = { selectedLangCode = null },
                    label = { Text("All 12") },
                    modifier = Modifier.testTag("admin_lang_chip_all")
                )
            }
            items(metrics, key = { it.language.code }) { metric ->
                val userCount = liveAnalytics.languageUserCounts[metric.language.code] ?: 0
                FilterChip(
                    selected = selectedLangCode == metric.language.code,
                    onClick = {
                        selectedLangCode = if (selectedLangCode == metric.language.code) null else metric.language.code
                    },
                    label = {
                        Text(
                            text = if (userCount > 0) "${metric.language.nativeName} ($userCount)" else metric.language.nativeName,
                            fontFamily = metric.language.fontFamily
                        )
                    },
                    modifier = Modifier.testTag("admin_lang_chip_${metric.language.code}")
                )
            }
        }

        filteredMetrics.forEach { metric ->
            val liveUsersForLang = liveAnalytics.languageUserCounts[metric.language.code] ?: 0
            LanguageSuperiorityDetailCard(
                metric = metric,
                liveUsersCount = liveUsersForLang
            )
        }
    }
}

@Composable
private fun LanguageSuperiorityDetailCard(
    metric: IndianLanguageSuperiorityMetric,
    liveUsersCount: Int
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_lang_card_${metric.language.code}")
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
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${metric.language.nativeName} (${metric.language.englishName})",
                            fontFamily = metric.language.fontFamily,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = Color(0xFFDCFCE7),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "+${metric.superiorityLeadPoints}% आगे",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF166534),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${metric.scriptName} • ${metric.regionFocus}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${metric.templatesCount}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Templates",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            ComparativeScoreBarRow(
                label = "UtsavBhasha",
                score = metric.utsavScore,
                barColor = Color(0xFF15803D),
                isWinner = true
            )
            ComparativeScoreBarRow(
                label = "Crafto",
                score = metric.craftoScore,
                barColor = Color(0xFF64748B)
            )
            ComparativeScoreBarRow(
                label = "AdBanao",
                score = metric.adBanaoScore,
                barColor = Color(0xFF0284C7)
            )
            ComparativeScoreBarRow(
                label = "Canva",
                score = metric.canvaScore,
                barColor = Color(0xFF7C3AED)
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = metric.keyAdvantage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "$liveUsersCount Users",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CompetitorFeatureMatrixCard(
    rows: List<CompetitorBenchmarkRow> = CompetitorSuperiorityCatalog.featureMatrix,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_competitor_matrix_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Competitor Feature Superiority Matrix",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "UtsavBhasha Studio बनाम Crafto, AdBanao, Canva और Brands.live",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            rows.forEachIndexed { idx, row ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = row.pillar,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = Color(0xFFDCFCE7),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = row.winnerBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF166534),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MatrixCell(title = "UtsavBhasha", value = row.utsavBhashaValue, winner = true, modifier = Modifier.weight(1.1f))
                        MatrixCell(title = "Crafto / AdBanao", value = "${row.craftoValue} | ${row.adBanaoValue}", winner = false, modifier = Modifier.weight(1f))
                        MatrixCell(title = "Canva / Brands", value = "${row.canvaValue} | ${row.brandsLiveValue}", winner = false, modifier = Modifier.weight(1f))
                    }
                }
                if (idx < rows.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                }
            }
        }
    }
}

@Composable
private fun MatrixCell(
    title: String,
    value: String,
    winner: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (winner) Color(0xFFECFDF5) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (winner) Color(0xFF065F46) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (winner) FontWeight.Bold else FontWeight.Normal,
                color = if (winner) Color(0xFF14532D) else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ComparativeScoreBarRow(
    label: String,
    score: Int,
    barColor: Color,
    isWinner: Boolean = false
) {
    val fraction = (score / 100f).coerceIn(0.05f, 1f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isWinner) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (isWinner) barColor else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(110.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(barColor)
            )
        }
        Text(
            text = "$score%",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isWinner) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (isWinner) barColor else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(34.dp)
        )
    }
}

@Composable
private fun MetricBadgeChip(
    label: String,
    value: String,
    highlight: Boolean
) {
    Surface(
        color = if (highlight) Color(0xFFDCFCE7) else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            1.dp,
            if (highlight) Color(0xFF16A34A).copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "$label:",
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) Color(0xFF166534) else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (highlight) Color(0xFF14532D) else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
