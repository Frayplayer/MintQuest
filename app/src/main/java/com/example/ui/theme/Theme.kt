package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class MintQuestPalette(
    val isDark: Boolean,
    val canvas: Color,
    val card: Color,
    val cardBorder: Color,
    val mutedSurface: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val mint: Color,
    val mintDeep: Color,
    val mintContainer: Color,
    val onMintContainer: Color,
    val sky: Color,
    val skyDeep: Color,
    val skyContainer: Color,
    val onSkyContainer: Color,
    val amber: Color,
    val amberDeep: Color,
    val amberContainer: Color,
    val onAmberContainer: Color,
    val violet: Color,
    val violetDeep: Color,
    val violetContainer: Color,
    val onVioletContainer: Color,
    val coral: Color,
    val coralDeep: Color,
    val coralContainer: Color,
    val onCoralContainer: Color
)

val LightMintQuestPalette = MintQuestPalette(
    isDark = false,
    canvas = WarmCanvas,
    card = CardSurface,
    cardBorder = CardBorder,
    mutedSurface = SurfaceMuted,
    inkPrimary = InkPrimary,
    inkSecondary = InkSecondary,
    mint = MintPrimary,
    mintDeep = MintPrimaryDeep,
    mintContainer = MintPrimaryContainer,
    onMintContainer = MintOnPrimaryContainer,
    sky = SkySecondary,
    skyDeep = SkySecondaryDeep,
    skyContainer = SkySecondaryContainer,
    onSkyContainer = SkyOnSecondaryContainer,
    amber = AmberStreak,
    amberDeep = AmberStreakDeep,
    amberContainer = AmberStreakContainer,
    onAmberContainer = AmberOnStreakContainer,
    violet = VioletCrypto,
    violetDeep = VioletCryptoDeep,
    violetContainer = VioletCryptoContainer,
    onVioletContainer = VioletOnCryptoContainer,
    coral = CoralError,
    coralDeep = CoralErrorDeep,
    coralContainer = CoralErrorContainer,
    onCoralContainer = CoralOnErrorContainer
)

val DarkMintQuestPalette = MintQuestPalette(
    isDark = true,
    canvas = DarkCanvas,
    card = DarkCard,
    cardBorder = DarkBorder,
    mutedSurface = DarkSurfaceMuted,
    inkPrimary = DarkInkPrimary,
    inkSecondary = DarkInkSecondary,
    mint = Color(0xFF14B8A6),
    mintDeep = Color(0xFF0F766E),
    mintContainer = DarkMintContainer,
    onMintContainer = DarkMintOnContainer,
    sky = Color(0xFF38BDF8),
    skyDeep = Color(0xFF0369A1),
    skyContainer = DarkSkyContainer,
    onSkyContainer = DarkSkyOnContainer,
    amber = Color(0xFFFBBF24),
    amberDeep = Color(0xFFB45309),
    amberContainer = DarkAmberContainer,
    onAmberContainer = DarkAmberOnContainer,
    violet = Color(0xFFA78BFA),
    violetDeep = Color(0xFF6D28D9),
    violetContainer = DarkVioletContainer,
    onVioletContainer = DarkVioletOnContainer,
    coral = Color(0xFFF87171),
    coralDeep = Color(0xFFB91C1C),
    coralContainer = DarkCoralContainer,
    onCoralContainer = DarkCoralOnContainer
)

val LocalMintQuestPalette = staticCompositionLocalOf { LightMintQuestPalette }

val MintPalette: MintQuestPalette
    @Composable get() = LocalMintQuestPalette.current

private val MintQuestLightScheme = lightColorScheme(
    primary = MintPrimary,
    onPrimary = Color.White,
    primaryContainer = MintPrimaryContainer,
    onPrimaryContainer = MintOnPrimaryContainer,
    secondary = SkySecondary,
    onSecondary = Color.White,
    secondaryContainer = SkySecondaryContainer,
    onSecondaryContainer = SkyOnSecondaryContainer,
    tertiary = AmberStreak,
    onTertiary = InkPrimary,
    tertiaryContainer = AmberStreakContainer,
    onTertiaryContainer = AmberOnStreakContainer,
    error = CoralError,
    onError = Color.White,
    errorContainer = CoralErrorContainer,
    onErrorContainer = CoralOnErrorContainer,
    background = WarmCanvas,
    onBackground = InkPrimary,
    surface = CardSurface,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = CardBorder,
    outlineVariant = SurfaceMuted
)

private val MintQuestDarkScheme = darkColorScheme(
    primary = Color(0xFF14B8A6),
    onPrimary = Color(0xFF042F2E),
    primaryContainer = DarkMintContainer,
    onPrimaryContainer = DarkMintOnContainer,
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF082F49),
    secondaryContainer = DarkSkyContainer,
    onSecondaryContainer = DarkSkyOnContainer,
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF422006),
    tertiaryContainer = DarkAmberContainer,
    onTertiaryContainer = DarkAmberOnContainer,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = DarkCoralContainer,
    onErrorContainer = DarkCoralOnContainer,
    background = DarkCanvas,
    onBackground = DarkInkPrimary,
    surface = DarkCard,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceMuted,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkBorder,
    outlineVariant = Color(0xFF1E2B40)
)

val MintQuestShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MintQuestTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MintQuestDarkScheme else MintQuestLightScheme
    val palette = if (darkTheme) DarkMintQuestPalette else LightMintQuestPalette
    CompositionLocalProvider(LocalMintQuestPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MintQuestTypography,
            shapes = MintQuestShapes,
            content = content
        )
    }
}
