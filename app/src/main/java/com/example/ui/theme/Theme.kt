package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
data class PeakColors(
    val isDark: Boolean,
    val navy: Color,
    val ice: Color,
    val card: Color,
    val elevatedCard: Color,
    val muted: Color,
    val border: Color,
    val ok: Color,
    val okBg: Color,
    val warn: Color,
    val warnBg: Color,
    val bad: Color,
    val badBg: Color,
    val onNavy: Color
)

private val LightPeakColors = PeakColors(
    isDark = false,
    navy = ExecutiveNavy,
    ice = ElectricIceBlue,
    card = SoftIceSurface,
    elevatedCard = PureWhite,
    muted = MutedLight,
    border = BorderLight,
    ok = EmeraldOkLight,
    okBg = EmeraldOkLight.copy(alpha = 0.14f),
    warn = AmberWarnLight,
    warnBg = AmberWarnLight.copy(alpha = 0.14f),
    bad = CrimsonBadLight,
    badBg = CrimsonBadLight.copy(alpha = 0.14f),
    onNavy = PureWhite
)

private val DarkPeakColors = PeakColors(
    isDark = true,
    navy = ElectricIceBlue,
    ice = ElectricIceBlue,
    card = SlateCardDark,
    elevatedCard = ElevatedSlateDark,
    muted = MutedDark,
    border = BorderDark,
    ok = EmeraldOkDark,
    okBg = EmeraldOkDark.copy(alpha = 0.16f),
    warn = AmberWarnDark,
    warnBg = AmberWarnDark.copy(alpha = 0.16f),
    bad = CrimsonBadDark,
    badBg = CrimsonBadDark.copy(alpha = 0.16f),
    onNavy = Color(0xFF06202F)
)

val LocalPeakColors = staticCompositionLocalOf { LightPeakColors }

private val LightColorScheme = lightColorScheme(
    primary = ExecutiveNavy,
    onPrimary = PureWhite,
    primaryContainer = ElectricIceBlue.copy(alpha = 0.22f),
    onPrimaryContainer = ExecutiveNavy,
    secondary = ElectricIceBlue,
    onSecondary = InkLight,
    secondaryContainer = SoftIceSurface,
    onSecondaryContainer = InkLight,
    background = PureWhite,
    onBackground = InkLight,
    surface = PureWhite,
    onSurface = InkLight,
    surfaceVariant = SoftIceSurface,
    onSurfaceVariant = MutedLight,
    outline = BorderLight,
    error = CrimsonBadLight,
    onError = PureWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = ElectricIceBlue,
    onPrimary = Color(0xFF06202F),
    primaryContainer = ElevatedSlateDark,
    onPrimaryContainer = ElectricIceBlue,
    secondary = ElectricIceBlue,
    onSecondary = Color(0xFF06202F),
    secondaryContainer = SlateCardDark,
    onSecondaryContainer = InkDark,
    background = DeepMidnightNavy,
    onBackground = InkDark,
    surface = DeepMidnightNavy,
    onSurface = InkDark,
    surfaceVariant = SlateCardDark,
    onSurfaceVariant = MutedDark,
    outline = BorderDark,
    error = CrimsonBadDark,
    onError = Color(0xFF280807)
)

private val PeakShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp)
)

@Composable
fun PeakFactoryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val peakColors = if (darkTheme) DarkPeakColors else LightPeakColors

    CompositionLocalProvider(LocalPeakColors provides peakColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PeakTypography,
            shapes = PeakShapes,
            content = content
        )
    }
}
