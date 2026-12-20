package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import coil.compose.AsyncImage
import com.example.R
import com.example.ai.AiScenario
import com.example.ai.IndianQuickPreset
import com.example.ai.IndianQuickPresets
import com.example.data.TemplateCatalog
import com.example.data.UpcomingFestivalCalendar
import com.example.model.ActiveSubscriptionState
import com.example.model.BrandKitProfile
import com.example.model.GalleryFilterCategory
import com.example.model.PosterAspectRatio
import com.example.model.PosterDraft
import com.example.model.PosterTemplate
import com.example.model.SavedPosterDraft
import com.example.model.ShopBusinessType
import com.example.model.StudioLanguage
import com.example.model.uiStrings
import com.example.ui.components.DailySuvicharFeedCard
import com.example.ui.components.PosterPreviewCanvas

@Composable
fun TemplateSelectionScreen(
    selectedLanguage: StudioLanguage,
    selectedGalleryFilter: GalleryFilterCategory,
    searchQuery: String,
    activeTemplateId: String,
    isProUnlocked: Boolean,
    activeSubscription: ActiveSubscriptionState = ActiveSubscriptionState(),
    isWideScreen: Boolean,
    brandKit: BrandKitProfile,
    savedDrafts: List<SavedPosterDraft>,
    selectedShopType: ShopBusinessType?,
    isSignedIn: Boolean = false,
    accountEmail: String = "",
    accountDisplayName: String = "",
    announcementBannerText: String = "",
    onSignInClick: () -> Unit = {},
    onOpenAccountDialog: () -> Unit = {},
    onSelectLanguage: (StudioLanguage) -> Unit,
    onOpenAllLanguages: () -> Unit,
    onSelectGalleryFilter: (GalleryFilterCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onResetFilters: () -> Unit,
    onSelectTemplate: (PosterTemplate) -> Unit,
    onOpenTemplateById: (String) -> Unit,
    onSelectShopType: (ShopBusinessType) -> Unit,
    onSelectQuickPreset: (IndianQuickPreset) -> Unit,
    onOpenBrandKitSheet: () -> Unit,
    onOpenBulkCreate: () -> Unit,
    onOpenWeeklyAutoPack: () -> Unit = onOpenBulkCreate,
    onSelectSavedDraft: (SavedPosterDraft) -> Unit,
    onDeleteSavedDraft: (String) -> Unit,
    onOpenProSheet: () -> Unit,
    onOpenDraftInEditor: (PosterDraft) -> Unit = {},
    onShareReferralForPro: () -> Unit = {},
    onTestTwoDayFestivalAlert: () -> Unit = {},
    inlineAdSlot: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = selectedLanguage.uiStrings()
    val templates = remember(searchQuery, selectedGalleryFilter, selectedLanguage) {
        TemplateCatalog.searchAndFilter(searchQuery, selectedGalleryFilter, selectedLanguage)
    }
    val templateOfDay = remember { TemplateCatalog.templateOfTheDay() }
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
        if (inlineAdSlot != null) {
            item(key = "inline_ad_slot", span = { GridItemSpan(columns) }) {
                inlineAdSlot()
            }
        }
        if (announcementBannerText.isNotBlank()) {
            item(span = { GridItemSpan(columns) }) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_announcement_notice_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = announcementBannerText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }

        // 1. Hero Banner
        item(span = { GridItemSpan(columns) }) {
            TemplateSelectionHeroCard(
                language = selectedLanguage,
                isProUnlocked = isProUnlocked,
                onOpenAllLanguages = onOpenAllLanguages,
                onOpenProSheet = onOpenProSheet
            )
        }

        // 1b. Live Account Status Banner (Unmistakable Login/Guest Feedback)
        item(span = { GridItemSpan(columns) }) {
            AccountStatusBannerCard(
                isSignedIn = isSignedIn,
                accountEmail = accountEmail,
                accountDisplayName = accountDisplayName,
                onSignInClick = onSignInClick,
                onOpenAccountDialog = onOpenAccountDialog
            )
        }

        // 1c. Daily Auto "Suvichar & Today's Special" Feed Card (1-Tap WhatsApp Status)
        item(span = { GridItemSpan(columns) }) {
            DailySuvicharFeedCard(
                language = selectedLanguage,
                brandKit = brandKit,
                isProUnlocked = isProUnlocked,
                onOpenEditorWithDraft = onOpenDraftInEditor
            )
        }

        // 1d. Viral Referral Growth Card ("Share with 1 Friend -> 3 Days Free Watermark-Free HD")
        item(span = { GridItemSpan(columns) }) {
            ViralReferralProCard(
                activeSubscription = activeSubscription,
                onShareReferralForPro = onShareReferralForPro
            )
        }

        // 2. Template of the Day Spotlight Card
        item(span = { GridItemSpan(columns) }) {
            TemplateOfTheDayCard(
                template = templateOfDay,
                language = selectedLanguage,
                onSelect = { onSelectTemplate(templateOfDay) }
            )
        }

        // 3. Brand Kit ("My Signature Style Card") Summary Card
        item(span = { GridItemSpan(columns) }) {
            BrandKitHomeCard(
                brandKit = brandKit,
                hasMultiShopAccess = activeSubscription.hasMultiBrandSwitcherAccess(),
                onOpenBrandKitSheet = onOpenBrandKitSheet
            )
        }

        // 3b. Bulk Create ("एक साथ कई पोस्टर") + Weekly 5-Poster Auto-Pack Card
        item(span = { GridItemSpan(columns) }) {
            BulkCreateEntryCard(
                language = selectedLanguage,
                hasBulkCreateAccess = activeSubscription.hasBulkCreateAccess(),
                onOpenBulkCreate = onOpenBulkCreate,
                onOpenWeeklyAutoPack = onOpenWeeklyAutoPack
            )
        }

        // 3c. Upcoming Festivals & Life Occasions Calendar Strip
        item(span = { GridItemSpan(columns) }) {
            UpcomingOccasionsSpotlightStrip(
                language = selectedLanguage,
                onOpenTemplateById = onOpenTemplateById,
                onTestTwoDayFestivalAlert = onTestTwoDayFestivalAlert
            )
        }

        // 3d. Instant 1-Tap Business & Festival Presets Strip
        item(span = { GridItemSpan(columns) }) {
            InstantQuickPresetsStrip(
                language = selectedLanguage,
                onSelectQuickPreset = onSelectQuickPreset
            )
        }

        // 3e. 1-Tap Shop Business Category Launcher
        item(span = { GridItemSpan(columns) }) {
            ShopTypeQuickStrip(
                language = selectedLanguage,
                selectedShopType = selectedShopType,
                onSelectShopType = onSelectShopType
            )
        }

        // 4. My Creations / Saved Drafts History Carousel
        if (savedDrafts.isNotEmpty()) {
            item(span = { GridItemSpan(columns) }) {
                SavedDraftsSection(
                    savedDrafts = savedDrafts,
                    onSelectSavedDraft = onSelectSavedDraft,
                    onDeleteSavedDraft = onDeleteSavedDraft
                )
            }
        }

        // 5. Quick 12-Language Switcher Strip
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
                                text = "${StudioLanguage.entries.size} Languages",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text(
                    text = "🇮🇳 भारतीय भाषाएँ (Indian Languages)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StudioLanguage.indianLanguages) { lang ->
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

                Text(
                    text = "🌍 International Languages",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StudioLanguage.internationalLanguages) { lang ->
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
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            modifier = Modifier.testTag("quick_lang_${lang.code}")
                        )
                    }
                }
            }
        }

        // 6. Search Bar + CraftoArt Category Filter Chips
        item(span = { GridItemSpan(columns) }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search festivals, quotes, banners, offers...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.testTag("clear_search_button")
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("template_search_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GalleryFilterCategory.entries) { filter ->
                        val active = selectedGalleryFilter == filter
                        FilterChip(
                            selected = active,
                            onClick = { onSelectGalleryFilter(filter) },
                            label = {
                                Text(
                                    text = if (filter == GalleryFilterCategory.ALL) strings.allCategories else filter.label,
                                    fontFamily = if (filter == GalleryFilterCategory.ALL) {
                                        selectedLanguage.fontFamily
                                    } else {
                                        MaterialTheme.typography.labelLarge.fontFamily
                                    },
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier.testTag("gallery_filter_${filter.id}")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedGalleryFilter == GalleryFilterCategory.ALL) {
                            strings.navTemplates
                        } else {
                            selectedGalleryFilter.label
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = selectedLanguage.fontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${templates.size} designs • ${TemplateCatalog.allTemplates.size} total",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 7. Empty Search State or Template Cards Grid
        if (templates.isEmpty()) {
            item(span = { GridItemSpan(columns) }) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "No matching templates found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Try another keyword or reset your category filter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onResetFilters,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reset_filters_button")
                        ) {
                            Text("Reset Filters")
                        }
                    }
                }
            }
        } else {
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
}

@Composable
private fun TemplateOfTheDayCard(
    template: PosterTemplate,
    language: StudioLanguage,
    onSelect: () -> Unit
) {
    val copy = template.copyFor(language)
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
        aspectRatio = PosterAspectRatio.SQUARE,
        showWatermark = false
    )

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.width(102.dp)) {
                PosterPreviewCanvas(
                    draft = previewDraft,
                    language = language,
                    isCompactThumbnail = true
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiary,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Template of the Day",
                            color = MaterialTheme.colorScheme.onTertiary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "${template.emoji} ${copy.title}",
                    fontFamily = language.fontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = copy.message,
                    fontFamily = language.fontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Button(
                    onClick = onSelect,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("template_of_day_button")
                ) {
                    Text(
                        text = "Try Today's Design",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun BrandKitHomeCard(
    brandKit: BrandKitProfile,
    hasMultiShopAccess: Boolean,
    onOpenBrandKitSheet: () -> Unit
) {
    val primaryColor = Color(brandKit.primaryColorArgb.toInt())
    val secondaryColor = Color(brandKit.secondaryColorArgb.toInt())

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!brandKit.logoUri.isNullOrBlank()) {
                AsyncImage(
                    model = brandKit.logoUri,
                    contentDescription = "Brand Kit logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(2.dp, secondaryColor, CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(primaryColor, secondaryColor))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "My Signature Style Card",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (brandKit.isConfigured) {
                        "${brandKit.brandName.ifBlank { "Brand Kit Ready" }} • " +
                            if (hasMultiShopAccess) "4-Shop Switcher ✓" else "1 प्रोफ़ाइल फ्री (Standard ₹159+ में 4)"
                    } else {
                        "1 दुकान प्रोफ़ाइल फ्री • Standard (₹159+) में 4 दुकानें सेव"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedButton(
                onClick = onOpenBrandKitSheet,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("open_brand_kit_home_button")
            ) {
                Text(
                    text = if (brandKit.isConfigured) "Edit Kit" else "Setup Kit",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun BulkCreateEntryCard(
    language: StudioLanguage,
    hasBulkCreateAccess: Boolean,
    onOpenBulkCreate: () -> Unit,
    onOpenWeeklyAutoPack: () -> Unit = onOpenBulkCreate
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenBulkCreate() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.secondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Collections,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (hasBulkCreateAccess) {
                            "Bulk Create (एक साथ कई पोस्टर) ✓"
                        } else {
                            "Bulk Create • Pro Ultimate / ₹99 Trial"
                        },
                        fontFamily = language.fontFamily,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Select 3–10 festivals, auto-apply Brand Kit & export all together",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onOpenBulkCreate,
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_bulk_create_button")
                ) {
                    Text(if (hasBulkCreateAccess) "Create 3–10" else "Try Bulk", fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = onOpenWeeklyAutoPack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_weekly_autopack_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "🗓️ 1-Tap \"इस हफ्ते के 5 पोस्टर\" Auto-Pack बनाएं",
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun InstantQuickPresetsStrip(
    language: StudioLanguage,
    onSelectQuickPreset: (IndianQuickPreset) -> Unit
) {
    val featuredPresets = remember {
        IndianQuickPresets.presetsFor(AiScenario.SHOP_OFFER) +
            IndianQuickPresets.presetsFor(AiScenario.EVENT_INVITE).take(2) +
            IndianQuickPresets.presetsFor(AiScenario.FESTIVAL_WISH).take(4)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "1-टैप रेडी पोस्टर • तुरंत एडिट करें",
                    fontFamily = language.fontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Instant",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(featuredPresets, key = { it.id }) { preset ->
                val copy = preset.copyFor(language)
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .testTag("home_quick_preset_${preset.id}")
                        .clickable { onSelectQuickPreset(preset) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = preset.emoji, fontSize = 18.sp)
                        Column {
                            Text(
                                text = copy.chipLabel,
                                fontFamily = language.fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1
                            )
                            Text(
                                text = copy.badge,
                                fontFamily = language.fontFamily,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingOccasionsSpotlightStrip(
    language: StudioLanguage,
    onOpenTemplateById: (String) -> Unit,
    onTestTwoDayFestivalAlert: () -> Unit = {}
) {
    val occasions = remember(language) {
        UpcomingFestivalCalendar.occasionsFor(language)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "आने वाले त्योहार व शुभ अवसर",
                fontFamily = language.fontFamily,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .clickable { onTestTwoDayFestivalAlert() }
                    .testTag("two_day_festival_alert_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = "2 दिन पहले त्योहार अलर्ट टेस्ट करें",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "⏰ 2-दिन अलर्ट",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(occasions, key = { it.id }) { item ->
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .testTag("occasion_chip_${item.id}")
                        .clickable { onOpenTemplateById(item.templateId) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = item.emoji, fontSize = 18.sp)
                        Column {
                            Text(
                                text = item.title,
                                fontFamily = language.fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                maxLines = 1
                            )
                            Text(
                                text = item.tag,
                                fontFamily = language.fontFamily,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopTypeQuickStrip(
    language: StudioLanguage,
    selectedShopType: ShopBusinessType?,
    onSelectShopType: (ShopBusinessType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "अपने व्यापार के हिसाब से पोस्टर चुनें",
                fontFamily = language.fontFamily,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Shop-Wise",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ShopBusinessType.entries, key = { it.id }) { shopType ->
                val isSelected = selectedShopType == shopType
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectShopType(shopType) },
                    label = {
                        val useGlobalLabel = language in setOf(
                            StudioLanguage.ENGLISH,
                            StudioLanguage.SPANISH,
                            StudioLanguage.ARABIC,
                            StudioLanguage.FRENCH,
                            StudioLanguage.PORTUGUESE,
                            StudioLanguage.INDONESIAN
                        )
                        Text(
                            text = "${shopType.emoji} ${if (useGlobalLabel) shopType.label else shopType.hindiLabel}",
                            fontFamily = language.fontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    modifier = Modifier.testTag("shop_type_chip_${shopType.id}")
                )
            }
        }
    }
}

@Composable
private fun SavedDraftsSection(
    savedDrafts: List<SavedPosterDraft>,
    onSelectSavedDraft: (SavedPosterDraft) -> Unit,
    onDeleteSavedDraft: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "My Creations / Saved Drafts",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "${savedDrafts.size} saved",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(savedDrafts, key = { it.draftId }) { saved ->
                val lang = StudioLanguage.fromCode(saved.languageCode)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .width(154.dp)
                        .testTag("saved_draft_card_${saved.draftId}")
                        .clickable { onSelectSavedDraft(saved) }
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PosterPreviewCanvas(
                            draft = saved.draft.copy(aspectRatio = PosterAspectRatio.SQUARE),
                            language = lang,
                            isCompactThumbnail = true
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = saved.savedTitle,
                                    fontFamily = lang.fontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = saved.draft.resolvedDimensionsLabel(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp
                                )
                            }
                            IconButton(
                                onClick = { onDeleteSavedDraft(saved.draftId) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("delete_draft_btn_${saved.draftId}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete saved draft",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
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
                            text = if (isProUnlocked) strings.proUnlockedBadge else "5-Day Trial ₹99",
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
        aspectRatio = PosterAspectRatio.SQUARE,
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

                if (template.defaultAspectRatio != PosterAspectRatio.SQUARE) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = template.defaultAspectRatio.label.substringBefore(" "),
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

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

@Composable
fun AccountStatusBannerCard(
    isSignedIn: Boolean,
    accountEmail: String,
    accountDisplayName: String,
    onSignInClick: () -> Unit,
    onOpenAccountDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isSignedIn) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)),
            modifier = modifier
                .fillMaxWidth()
                .clickable { onOpenAccountDialog() }
                .testTag("account_status_banner_signed_in")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF10B981),
                    modifier = Modifier.size(26.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🟢 क्लाउड खाता सक्रिय: ${accountDisplayName.ifBlank { accountEmail.ifBlank { "Google User" } }}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF065F46),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Google बैकअप चालू ✓ सभी 83 टेम्पलेट, प्लान व ब्रांडिंग सुरक्षित हैं",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF047857)
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFF059669),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    } else {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.6f)),
            modifier = modifier
                .fillMaxWidth()
                .clickable { onSignInClick() }
                .testTag("account_status_banner_guest")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF59E0B),
                    modifier = Modifier.size(26.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "अभी गेस्ट मोड में हैं • लॉगिन / रजिस्टर करें",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF92400E)
                    )
                    Text(
                        text = "फोन बदलने पर आपके प्लान और बनाए गए पोस्टर सुरक्षित रहेंगे",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFB45309)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF991B1B)
                ) {
                    Text(
                        text = "लॉगिन करें",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ViralReferralProCard(
    activeSubscription: ActiveSubscriptionState,
    onShareReferralForPro: () -> Unit
) {
    val isReferralActive = activeSubscription.isReferralProActive()
    val daysRemaining = if (isReferralActive) {
        val diff = (activeSubscription.referralBonusExpiryMillis - System.currentTimeMillis()).coerceAtLeast(0L)
        ((diff / (24L * 60L * 60L * 1000L)) + 1).toInt()
    } else {
        0
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isReferralActive) Color(0xFFECFDF5) else Color(0xFFFFFBEB)
        ),
        border = BorderStroke(
            1.2.dp,
            if (isReferralActive) Color(0xFF10B981) else Color(0xFFF59E0B)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("viral_referral_pro_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isReferralActive) Color(0xFF15803D) else Color(0xFFD97706)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CardGiftcard,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isReferralActive) {
                        "🎁 Pro ट्रायल सक्रिय! ($daysRemaining दिन शेष)"
                    } else {
                        "🎁 1 दोस्त को शेयर करें • 3 दिन मुफ्त Pro"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isReferralActive) Color(0xFF065F46) else Color(0xFF92400E)
                )
                Text(
                    text = if (isReferralActive) {
                        "बिना वॉटरमार्क HD पोस्टर व विज्ञापन-मुक्त अनुभव सक्रिय है (${activeSubscription.referralSharesCount} शेयर)"
                    } else {
                        "1 दोस्त को ऐप भेजें और तुरंत 3 दिन बिना वॉटरमार्क HD पोस्टर बनाएं"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isReferralActive) Color(0xFF047857) else Color(0xFFB45309)
                )
            }
            Button(
                onClick = onShareReferralForPro,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isReferralActive) Color(0xFF15803D) else Color(0xFFD97706)
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("viral_referral_share_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isReferralActive) "+3 दिन" else "शेयर करें",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

