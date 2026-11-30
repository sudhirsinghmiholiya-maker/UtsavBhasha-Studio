package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.PhotoCropMode
import com.example.model.PhotoShapeMode
import com.example.model.PosterBackdropStyle
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.PosterThemes
import com.example.model.StudioLanguage
import com.example.model.uiStrings
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PosterPreviewCanvas(
    draft: PosterDraft,
    language: StudioLanguage,
    modifier: Modifier = Modifier,
    isCompactThumbnail: Boolean = false
) {
    val theme = PosterThemes.findById(draft.themeId)
    val fontFamily = if (draft.fontStyle == PosterFontStyle.CLASSIC) {
        language.classicFontFamily
    } else {
        language.fontFamily
    }
    val shapeRadius = if (isCompactThumbnail) 16.dp else 20.dp

    Surface(
        modifier = modifier
            .widthIn(max = 460.dp)
            .fillMaxWidth()
            .aspectRatio(draft.aspectRatio.ratio),
        shape = RoundedCornerShape(shapeRadius),
        shadowElevation = if (isCompactThumbnail) 4.dp else 10.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(theme.gradientStart, theme.gradientEnd)
                    )
                )
        ) {
            val scale = maxWidth.value / 360f

            // Backdrop decoration
            when (draft.backdropStyle) {
                PosterBackdropStyle.FESTIVE_BANNER -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.32f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_festive_banner_1795856751934),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(0.55f)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, theme.gradientStart)
                                    )
                                )
                        )
                    }
                }

                PosterBackdropStyle.MANDALA_FRAME -> {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height * 0.42f
                        val baseR = size.minDimension * 0.17f
                        listOf(1f, 1.45f, 1.9f, 2.38f).forEach { mult ->
                            drawCircle(
                                color = theme.accentColor.copy(alpha = 0.16f),
                                radius = baseR * mult,
                                center = Offset(cx, cy),
                                style = Stroke(width = 2.5f)
                            )
                        }
                        val count = 16
                        for (i in 0 until count) {
                            val angle = (2.0 * Math.PI * i) / count
                            val px = cx + (baseR * 1.45f * cos(angle)).toFloat()
                            val py = cy + (baseR * 1.45f * sin(angle)).toFloat()
                            drawCircle(
                                color = theme.accentColor.copy(alpha = 0.13f),
                                radius = baseR * 0.32f,
                                center = Offset(px, py),
                                style = Stroke(width = 2f)
                            )
                        }
                    }
                }

                PosterBackdropStyle.MINIMAL_BORDER -> Unit
            }

            // Ornamental border canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val outerInset = 11.dp.toPx() * scale.coerceAtLeast(0.5f)
                val innerInset = 16.dp.toPx() * scale.coerceAtLeast(0.5f)
                drawRoundRect(
                    color = theme.accentColor.copy(alpha = 0.72f),
                    topLeft = Offset(outerInset, outerInset),
                    size = androidx.compose.ui.geometry.Size(
                        size.width - outerInset * 2,
                        size.height - outerInset * 2
                    ),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    style = Stroke(width = (2.dp * scale.coerceAtLeast(0.5f)).toPx())
                )
                drawRoundRect(
                    color = theme.accentColor.copy(alpha = 0.34f),
                    topLeft = Offset(innerInset, innerInset),
                    size = androidx.compose.ui.geometry.Size(
                        size.width - innerInset * 2,
                        size.height - innerInset * 2
                    ),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    style = Stroke(width = (1.dp * scale.coerceAtLeast(0.5f)).toPx())
                )
            }

            // Main Poster Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = (22 * scale).dp, vertical = (22 * scale).dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.height((4 * scale).dp))

                    if (draft.badge.isNotBlank()) {
                        Surface(
                            color = theme.accentColor,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = draft.badge,
                                color = theme.footerBg,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = (11.5f * scale).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(
                                    horizontal = (14 * scale).dp,
                                    vertical = (4 * scale).dp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height((10 * scale).dp))
                    }

                    if (!draft.photoUri.isNullOrBlank()) {
                        val photoShape = if (draft.photoShapeMode == PhotoShapeMode.CIRCLE) {
                            CircleShape
                        } else {
                            RoundedCornerShape((12 * scale).dp)
                        }
                        val photoSize = (if (draft.aspectRatio.heightPx > draft.aspectRatio.widthPx) 78f else 68f) * scale
                        Box(
                            modifier = Modifier
                                .size(photoSize.dp)
                                .clip(photoShape)
                                .background(Color.White.copy(alpha = 0.92f))
                                .border((2 * scale).dp, theme.accentColor, photoShape),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = draft.photoUri,
                                contentDescription = "Uploaded photo or shop logo",
                                contentScale = if (draft.photoCropMode == PhotoCropMode.FIT_INSIDE) {
                                    ContentScale.Fit
                                } else {
                                    ContentScale.Crop
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height((10 * scale).dp))
                    } else {
                        Spacer(modifier = Modifier.height((10 * scale).dp))
                    }

                    val titleSizeSp = if (draft.photoUri.isNullOrBlank()) 21f * scale else 18f * scale
                    Text(
                        text = draft.title,
                        color = theme.titleColor,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = titleSizeSp.sp,
                        lineHeight = (titleSizeSp * 1.25f).sp,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height((8 * scale).dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.32f)
                            .height((1.5f * scale).dp)
                            .background(theme.accentColor.copy(alpha = 0.7f))
                    )
                    Spacer(modifier = Modifier.height((8 * scale).dp))

                    Text(
                        text = draft.message,
                        color = theme.bodyColor,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = (12.5f * scale).sp,
                        lineHeight = (18f * scale).sp,
                        textAlign = TextAlign.Center,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Bottom Footer + Optional Watermark
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = theme.footerBg.copy(alpha = 0.94f),
                        shape = RoundedCornerShape((10 * scale).dp),
                        border = BorderStroke(1.dp, theme.accentColor.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(
                                horizontal = (10 * scale).dp,
                                vertical = (8 * scale).dp
                            )
                        ) {
                            Text(
                                text = draft.ownerOrShopName.ifBlank { "UtsavBhasha Studio" },
                                color = theme.footerTextColor,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = (13f * scale).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            val contactItems = listOfNotNull(
                                draft.phone.takeIf { it.isNotBlank() }?.let { "📞 $it" },
                                draft.addressOrTagline.takeIf { it.isNotBlank() }?.let { "📍 $it" }
                            )
                            if (contactItems.isNotEmpty()) {
                                Spacer(modifier = Modifier.height((2 * scale).dp))
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = contactItems.joinToString("  •  "),
                                        color = theme.accentColor,
                                        fontFamily = fontFamily,
                                        fontSize = (9.5f * scale).sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    if (draft.showWatermark && !isCompactThumbnail) {
                        Spacer(modifier = Modifier.height((4 * scale).dp))
                        Surface(
                            color = Color.Black.copy(alpha = 0.68f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = language.uiStrings().watermarkText,
                                color = Color.White,
                                fontSize = (8.5f * scale).sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
