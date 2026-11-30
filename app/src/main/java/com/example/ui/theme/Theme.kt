package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.example.i18n.LanguageManager
import com.example.i18n.LocalLanguageManager
import com.example.model.StudioLanguage

private val LightColorScheme = lightColorScheme(
    primary = KumkumPrimary,
    onPrimary = OnKumkumPrimary,
    primaryContainer = KumkumContainer,
    onPrimaryContainer = OnKumkumContainer,
    secondary = MarigoldSecondary,
    onSecondary = OnMarigoldSecondary,
    secondaryContainer = MarigoldContainer,
    onSecondaryContainer = OnMarigoldContainer,
    tertiary = PeacockTertiary,
    onTertiary = OnPeacockTertiary,
    tertiaryContainer = PeacockContainer,
    onTertiaryContainer = OnPeacockContainer,
    background = IvoryBackground,
    onBackground = EspressoOnBackground,
    surface = WarmPaperSurface,
    onSurface = EspressoOnBackground,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = WarmMutedText,
    outline = WarmOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkKumkumPrimary,
    onPrimary = DarkOnKumkumPrimary,
    primaryContainer = DarkKumkumContainer,
    onPrimaryContainer = DarkOnKumkumContainer,
    secondary = DarkMarigoldSecondary,
    onSecondary = DarkOnMarigoldSecondary,
    secondaryContainer = DarkMarigoldContainer,
    onSecondaryContainer = DarkOnMarigoldContainer,
    tertiary = DarkPeacockTertiary,
    onTertiary = DarkOnPeacockTertiary,
    tertiaryContainer = DarkPeacockContainer,
    onTertiaryContainer = DarkOnPeacockContainer,
    background = DarkStudioBackground,
    onBackground = DarkStudioOnBackground,
    surface = DarkStudioSurface,
    onSurface = DarkStudioOnBackground,
    surfaceVariant = DarkStudioSurfaceVariant,
    onSurfaceVariant = DarkStudioMutedText,
    outline = DarkStudioOutline
)

@Composable
fun UtsavBhashaTheme(
    language: StudioLanguage = StudioLanguage.HINDI,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val typography = LanguageManager.typographyFor(language)

    CompositionLocalProvider(LocalLanguageManager provides LanguageManager) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
