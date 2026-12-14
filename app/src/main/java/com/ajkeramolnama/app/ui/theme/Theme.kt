package com.ajkeramolnama.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalIsDarkTheme = staticCompositionLocalOf { false }

private val LightColorScheme = lightColorScheme(
    primary = RoyalGreen,
    onPrimary = Color.White,
    primaryContainer = MintSurfaceVariant,
    onPrimaryContainer = RoyalGreen,
    secondary = TurquoisePrimary,
    onSecondary = Color.White,
    secondaryContainer = SoftGold,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = PurplePrimary,
    onTertiary = Color.White,
    tertiaryContainer = PurpleSoft,
    onTertiaryContainer = PurpleDeep,
    background = CreamWhiteBg,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFFD5E6DD),
    outlineVariant = Color(0xFFEBE6D8)
)

private val DarkColorScheme = darkColorScheme(
    primary = SoftMintAccent,
    onPrimary = Color(0xFF042519),
    primaryContainer = DeepIslamicGreen,
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = TurquoiseBright,
    onSecondary = Color(0xFF042A27),
    secondaryContainer = Color(0xFF3E2908),
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = PurpleBright,
    onTertiary = Color(0xFF210A47),
    tertiaryContainer = Color(0xFF2E175B),
    onTertiaryContainer = Color(0xFFEDE9FE),
    background = DarkPineBg,
    onBackground = DarkMintText,
    surface = DarkPineCard,
    onSurface = DarkMintText,
    surfaceVariant = DarkPineSurface,
    onSurfaceVariant = DarkMintSecondary,
    outline = Color(0xFF244739),
    outlineVariant = Color(0xFF1C382D)
)

@Composable
fun AjkerAmolNamaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = AmolTypography,
            content = content
        )
    }
}
