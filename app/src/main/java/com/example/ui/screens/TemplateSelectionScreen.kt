package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.TemplateCatalog
import com.example.model.PosterDraft
import com.example.model.PosterTemplate
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory
import com.example.model.uiStrings
import com.example.ui.components.PosterPreviewCanvas

@Composable
fun TemplateSelectionScreen(
    selectedLanguage: StudioLanguage,
    selectedCategory: TemplateCategory?,
    activeTemplateId: String,
    isProUnlocked: Boolean,
    isWideScreen: Boolean,
    onSelectLanguage: (StudioLanguage) -> Unit,
    onOpenAllLanguages: () -> Unit,
    onSelectCategory: (TemplateCategory?) -> Unit,
    onSelectTemplate: (PosterTemplate) -> Unit,
    onOpenProSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = selectedLanguage.uiStrings()
    val templates = TemplateCatalog.templatesFor(selectedCategory)
    val columns = if (isWideScreen) 3 else 2

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("template_selection_grid")
    ) {
        // Hero Banner
        item(span = { GridItemSpan(columns) }) {
            TemplateSelectionHeroCard(
                language = selectedLanguage,
                isProUnlocked = isProUnlocked,
                onOpenAllLanguages = onOpenAllLanguages,
                onOpenProSheet = onOpenProSheet
            )
        }

        // Quick 12-Language Switcher Strip
        item(span = { GridItemSpan(columns) }) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.chooseLanguage,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = selectedLanguage.fontFamily
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .testTag("open_all_languages_chip")
                            .clickable { onOpenAllLanguages() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.Translate,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "12 Languages",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(StudioLanguage.entries) { lang ->
                        val active = lang == selectedLanguage
                        FilterChip(
                            selected = active,
                            onClick = { onSelectLanguage(lang) },
                            label = {
                                Text(
                                    text = lang.nativeName,
                                    fontFamily = lang.fontFamily,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("quick_lang_${lang.code}")
                        )
                    }
                }
            }
        }

        // 4 Category Filter Chips + Layout Count Header
        item(span = { GridItemSpan(columns) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { onSelectCategory(null) },
                            label = {
                                Text(
                                    text = strings.allCategories,
                                    fontFamily = selectedLanguage.fontFamily
                                )
                            },
                            modifier = Modifier.testTag("cat_all")
                        )
                    }
                    items(TemplateCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { onSelectCategory(cat) },
                            label = {
                                Text(
                                    text = cat.label(strings),
                                    fontFamily = selectedLanguage.fontFamily
                                )
                            },
                            modifier = Modifier.testTag("cat_${cat.id}")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedCategory?.label(strings) ?: strings.navTemplates,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = selectedLanguage.fontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${templates.size} layouts",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Pre-designed Greeting Card & Poster Layouts Grid
        items(templates, key = { it.id }) { template ->
            TemplateLayoutGridCard(
                template = template,
                language = selectedLanguage,
                isActive = template.id == activeTemplateId,
                onSelect = { onSelectTemplate(template) }
            )
        }
    }
}

@Composable
private fun TemplateSelectionHeroCard(
    language: StudioLanguage,
    isProUnlocked: Boolean,
    onOpenAllLanguages: () -> Unit,
    onOpenProSheet: () -> Unit
) {
    val strings = language.uiStrings()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.primary)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_festive_banner_1795856751934),
            contentDescription = "UtsavBhasha Studio festive banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xD9590D0E),
                            Color(0x997F1D1D)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFFFBBF24),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .testTag("hero_language_badge")
                        .clickable { onOpenAllLanguages() }
                ) {
                    Text(
                        text = "${language.nativeName} • ${language.englishName}",
                        fontFamily = language.fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(0xFF450A0A),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Surface(
                    color = if (isProUnlocked) Color(0xFF10B981) else Color.White.copy(alpha = 0.20f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .testTag("hero_pro_badge")
                        .clickable { onOpenProSheet() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isProUnlocked) {
                            Icon(
                                Icons.Default.Verified,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = if (isProUnlocked) strings.proUnlockedBadge else "Pro ₹199",
                            color = Color.White,
                            fontFamily = language.fontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = strings.appTitle,
                color = Color.White,
                fontFamily = language.fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp
            )
            Text(
                text = strings.tagline,
                color = Color(0xFFFDE68A),
                fontFamily = language.fontFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
private fun TemplateLayoutGridCard(
    template: PosterTemplate,
    language: StudioLanguage,
    isActive: Boolean,
    onSelect: () -> Unit
) {
    val copy = template.copyFor(language)
    val strings = language.uiStrings()
    val previewDraft = PosterDraft(
        templateId = template.id,
        category = template.category,
        badge = copy.badge,
        title = copy.title,
        message = copy.message,
        ownerOrShopName = copy.defaultName,
        phone = "",
        addressOrTagline = copy.defaultAddress,
        themeId = template.defaultThemeId,
        backdropStyle = template.defaultBackdrop,
        showWatermark = false
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 5.dp else 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("template_card_${template.id}")
            .clickable { onSelect() }
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box {
                PosterPreviewCanvas(
                    draft = previewDraft,
                    language = language,
                    isCompactThumbnail = true
                )

                Surface(
                    color = Color.Black.copy(alpha = 0.62f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = template.defaultBackdrop.label,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = template.emoji, fontSize = 15.sp)
                    Text(
                        text = copy.badge,
                        fontFamily = language.fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (isActive) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected starting template",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Button(
                onClick = onSelect,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (isActive) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("customize_btn_${template.id}")
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.customizeAction,
                    fontFamily = language.fontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    maxLines = 1
                )
            }
        }
    }
}
