package com.example.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TemplateCatalog
import com.example.export.PosterBitmapRenderer
import com.example.model.BrandKitProfile
import com.example.model.PosterAspectRatio
import com.example.model.PosterBackdropStyle
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.PosterTemplate
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class DailyFeedCategory(val title: String, val emoji: String) {
    GOOD_MORNING("शुभ प्रभात", "🌅"),
    SUVICHAR("आज का सुविचार", "✨"),
    SPECIAL_DAY("आज का विशेष", "🪔")
}

data class DailyFeedItem(
    val category: DailyFeedCategory,
    val badge: String,
    val title: String,
    val message: String,
    val templateId: String,
    val defaultThemeId: String = "kumkum_gold",
    val defaultBackdrop: PosterBackdropStyle = PosterBackdropStyle.FESTIVE_BANNER
)

object DailyFeedCatalog {

    fun todayFormatted(language: StudioLanguage): String {
        val now = Date()
        val dayFormat = SimpleDateFormat("dd MMMM", Locale("hi"))
        val weekdayFormat = SimpleDateFormat("EEEE", Locale("hi"))
        val dateStr = dayFormat.format(now)
        val weekdayStr = weekdayFormat.format(now)
        return when (language) {
            StudioLanguage.HINDI -> "$dateStr • $weekdayStr"
            StudioLanguage.MARATHI -> "$dateStr • $weekdayStr"
            StudioLanguage.GUJARATI -> "$dateStr • $weekdayStr"
            else -> SimpleDateFormat("dd MMMM • EEEE", Locale.ENGLISH).format(now)
        }
    }

    fun feedItemFor(category: DailyFeedCategory, dayOfYear: Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)): DailyFeedItem = when (category) {
        DailyFeedCategory.GOOD_MORNING -> {
            val morningTemplates = listOf(
                DailyFeedItem(
                    category = DailyFeedCategory.GOOD_MORNING,
                    badge = "शुभ प्रभात • आज का दिन मंगलमय हो",
                    title = "एक नई सुबह, एक नया अवसर ✨",
                    message = "ईश्वर से प्रार्थना है कि आज का दिन आपके जीवन में सुख, शांति, समृद्धि और अपार खुशियाँ लेकर आए।",
                    templateId = "good_morning",
                    defaultThemeId = "marigold_saffron",
                    defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER
                ),
                DailyFeedItem(
                    category = DailyFeedCategory.GOOD_MORNING,
                    badge = "प्रातः वंदन • भक्ति संदेश",
                    title = "हर सुबह परमात्मा का अनमोल उपहार है 🪔",
                    message = "सदा मुस्कुराते रहिए और अपने कर्म में विश्वास रखिए। आपका हर कार्य सिद्ध हो।",
                    templateId = "mahadev_bhakti_morning",
                    defaultThemeId = "kumkum_gold",
                    defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME
                ),
                DailyFeedItem(
                    category = DailyFeedCategory.GOOD_MORNING,
                    badge = "शुभ सवेरा • मधुर विचार",
                    title = "सकारात्मक सोच से दिन की शुरुआत करें 🌞",
                    message = "उगते हुए सूर्य की किरणें आपके जीवन में नई ऊर्जा, उमंग और उत्तम स्वास्थ्य का संचार करें।",
                    templateId = "good_morning",
                    defaultThemeId = "emerald_gold",
                    defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER
                )
            )
            morningTemplates[Math.floorMod(dayOfYear, morningTemplates.size)]
        }
        DailyFeedCategory.SUVICHAR -> {
            val suvicharTemplates = listOf(
                DailyFeedItem(
                    category = DailyFeedCategory.SUVICHAR,
                    badge = "अनमोल विचार • आज की सीख",
                    title = "धैर्य और निरंतर प्रयास ही सफलता की कुंजी है 💡",
                    message = "जिस व्यक्ति में कर्म करने का साहस और फल के लिए धैर्य है, उसे कभी कोई पराजित नहीं कर सकता।",
                    templateId = "suvichar",
                    defaultThemeId = "peacock_teal",
                    defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME
                ),
                DailyFeedItem(
                    category = DailyFeedCategory.SUVICHAR,
                    badge = "प्रेरणादायक सुविचार",
                    title = "विश्वास वो शक्ति है जो असंभव को संभव बनाती है ✨",
                    message = "खुद पर भरोसा रखिए, मेहनत कभी व्यर्थ नहीं जाती। हर रात के बाद एक सुनहरी सुबह ज़रूर आती है।",
                    templateId = "suvichar",
                    defaultThemeId = "velvet_crimson",
                    defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER
                ),
                DailyFeedItem(
                    category = DailyFeedCategory.SUVICHAR,
                    badge = "व्यापार व जीवन नीति",
                    title = "सत्यता और सेवाभाव ही सबसे बड़ा धन है 🤝",
                    message = "ग्राहक का विश्वास और अपनी लगन ही किसी भी व्यवसाय को सबसे ऊँचे शिखर तक पहुँचाती है।",
                    templateId = "business_suvichar_quote",
                    defaultThemeId = "emerald_gold",
                    defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER
                )
            )
            suvicharTemplates[Math.floorMod(dayOfYear, suvicharTemplates.size)]
        }
        DailyFeedCategory.SPECIAL_DAY -> {
            val specialTemplates = listOf(
                DailyFeedItem(
                    category = DailyFeedCategory.SPECIAL_DAY,
                    badge = "आज का विशेष पर्व • शुभकामनाएँ",
                    title = "पवित्र उत्सव और मंगल बेला की बधाई 🪔",
                    message = "समस्त परिवार व स्नेहीजनों को आज के पावन दिवस की हार्दिक बधाई व अनंत शुभकामनाएँ।",
                    templateId = "diwali",
                    defaultThemeId = "kumkum_gold",
                    defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME
                ),
                DailyFeedItem(
                    category = DailyFeedCategory.SPECIAL_DAY,
                    badge = "जयंती व उत्सव नमन",
                    title = "राष्ट्र गौरव और पावन प्रेरणा दिवस 🇮🇳",
                    message = "महान विभूतियों के आदर्शों को नमन करते हुए समाज व राष्ट्र निर्माण का संकल्प लें।",
                    templateId = "republic_day",
                    defaultThemeId = "marigold_saffron",
                    defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER
                ),
                DailyFeedItem(
                    category = DailyFeedCategory.SPECIAL_DAY,
                    badge = "आज का दिन विशेष • स्मरण",
                    title = "संस्कृति और परम्परा का गौरवशाली पर्व 🎉",
                    message = "आइए आज के दिन प्रेम, सौहार्द और खुशियों को सभी के साथ साझा करें।",
                    templateId = "holi",
                    defaultThemeId = "gulal_rose",
                    defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER
                )
            )
            specialTemplates[Math.floorMod(dayOfYear, specialTemplates.size)]
        }
    }
}

@Composable
fun DailySuvicharFeedCard(
    language: StudioLanguage,
    brandKit: BrandKitProfile,
    isProUnlocked: Boolean,
    onOpenEditorWithDraft: (PosterDraft) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedCategoryIndex by remember { mutableIntStateOf(0) }
    var isSharingWhatsApp by remember { mutableStateOf(false) }

    val currentCategory = DailyFeedCategory.entries[selectedCategoryIndex]
    val todayHeader = remember(language) { DailyFeedCatalog.todayFormatted(language) }
    val feedItem = remember(currentCategory) { DailyFeedCatalog.feedItemFor(currentCategory) }

    // Pre-fill user's name, phone, shop, address and photo into the daily draft
    val effectiveDraft = remember(feedItem, brandKit, isProUnlocked) {
        PosterDraft(
            templateId = feedItem.templateId,
            category = TemplateCategory.GREETINGS,
            badge = feedItem.badge,
            title = feedItem.title,
            message = feedItem.message,
            ownerOrShopName = brandKit.brandName.ifBlank { "शुभकामना संदेश" },
            phone = brandKit.phone,
            addressOrTagline = brandKit.addressOrTagline,
            photoUri = brandKit.logoUri,
            themeId = feedItem.defaultThemeId,
            backdropStyle = feedItem.defaultBackdrop,
            aspectRatio = PosterAspectRatio.SQUARE,
            showWatermark = !isProUnlocked,
            fontStyle = PosterFontStyle.CLASSIC
        )
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_suvichar_feed_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: Today's date with glowing calendar icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "आज का विशेष व सुविचार",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = todayHeader,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Surface(
                    color = Color(0xFF15803D),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WbSunny,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Daily 1-Tap",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 3-way Segmented Buttons: शुभ प्रभात | आज का सुविचार | आज का विशेष
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                DailyFeedCategory.entries.forEachIndexed { index, cat ->
                    SegmentedButton(
                        selected = selectedCategoryIndex == index,
                        onClick = { selectedCategoryIndex = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = DailyFeedCategory.entries.size),
                        modifier = Modifier.testTag("daily_feed_tab_$index")
                    ) {
                        Text(
                            text = "${cat.emoji} ${cat.title}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Live Preview Card & Details
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Interactive Poster Thumbnail
                Box(
                    modifier = Modifier
                        .width(108.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenEditorWithDraft(effectiveDraft) }
                        .testTag("daily_feed_thumbnail")
                ) {
                    PosterPreviewCanvas(
                        draft = effectiveDraft,
                        language = language,
                        isCompactThumbnail = true
                    )
                }

                // Text summary & pre-filled branding notice
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = feedItem.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = feedItem.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = feedItem.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (brandKit.brandName.isNotBlank() || brandKit.phone.isNotBlank()) {
                        Text(
                            text = "🏷️ आपकी फ़ोटो व ब्रांडिंग स्वतः शामिल है",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF15803D),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Action Row: 1-Tap WhatsApp Share & Customize in Editor
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1-Tap WhatsApp Share
                Button(
                    onClick = {
                        if (isSharingWhatsApp) return@Button
                        isSharingWhatsApp = true
                        scope.launch {
                            val bitmap = withContext(Dispatchers.Default) {
                                PosterBitmapRenderer.renderHighResBitmapForSize(
                                    context = context,
                                    draft = effectiveDraft,
                                    language = language,
                                    targetWidth = 1080,
                                    targetHeight = 1080
                                )
                            }
                            val caption = "${effectiveDraft.title}\n\n${effectiveDraft.message}\n\n${effectiveDraft.ownerOrShopName} • ${effectiveDraft.phone}"
                            val outcome = PosterBitmapRenderer.sharePoster(
                                context = context,
                                bitmap = bitmap,
                                caption = caption,
                                title = effectiveDraft.title,
                                target = PosterBitmapRenderer.ShareTarget.WHATSAPP
                            )
                            isSharingWhatsApp = false
                            outcome.onSuccess {
                                Toast.makeText(context, "WhatsApp स्टेटस / चैट के लिए तैयार! 📲", Toast.LENGTH_SHORT).show()
                            }.onFailure { err ->
                                Toast.makeText(context, "Share error: ${err.localizedMessage}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("daily_feed_whatsapp_share_button")
                ) {
                    if (isSharingWhatsApp) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "WhatsApp Status",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                // Customize & Edit Button
                OutlinedButton(
                    onClick = { onOpenEditorWithDraft(effectiveDraft) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("daily_feed_customize_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "एडिट करें",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
