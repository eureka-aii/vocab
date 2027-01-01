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
data class ArcadeExtendedColors(
  val inkBorder: Color,
  val shadowLip: Color,
  val correctContainer: Color,
  val correctContent: Color,
  val wrongContainer: Color,
  val wrongContent: Color,
  val streakAccent: Color,
  val sparkYellow: Color,
  val satBadge: Color,
  val greBadge: Color,
  val ieltsBadge: Color,
  val isDark: Boolean,
)

val LocalArcadeColors = staticCompositionLocalOf {
  ArcadeExtendedColors(
    inkBorder = ArcadeInk,
    shadowLip = ArcadeInk,
    correctContainer = MintTintLight,
    correctContent = MintPopDeep,
    wrongContainer = BerryTintLight,
    wrongContent = HotBerryDeep,
    streakAccent = SunnyTangerine,
    sparkYellow = LemonSpark,
    satBadge = TrackSatColor,
    greBadge = TrackGreColor,
    ieltsBadge = TrackIeltsColor,
    isDark = false,
  )
}

private val LightColorScheme = lightColorScheme(
  primary = ElectricCobalt,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFE1E6FF),
  onPrimaryContainer = ElectricCobaltDeep,
  secondary = SunnyTangerine,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFFFEAD6),
  onSecondaryContainer = SunnyTangerineDeep,
  tertiary = MintPop,
  onTertiary = Color.White,
  tertiaryContainer = MintTintLight,
  onTertiaryContainer = MintPopDeep,
  error = HotBerry,
  onError = Color.White,
  errorContainer = BerryTintLight,
  onErrorContainer = HotBerryDeep,
  background = ArcadeCream,
  onBackground = ArcadeInk,
  surface = ArcadeSurfaceLight,
  onSurface = ArcadeInk,
  surfaceVariant = ArcadeSurfaceTintLight,
  onSurfaceVariant = ArcadeInkMuted,
  outline = ArcadeInk,
  outlineVariant = Color(0xFFDFD6C3),
)

private val DarkColorScheme = darkColorScheme(
  primary = Color(0xFF6B82FF),
  onPrimary = Color(0xFF0A0F3B),
  primaryContainer = Color(0xFF23307A),
  onPrimaryContainer = Color(0xFFE0E5FF),
  secondary = SunnyTangerine,
  onSecondary = Color(0xFF2C1200),
  secondaryContainer = Color(0xFF4D2505),
  onSecondaryContainer = Color(0xFFFFD8B5),
  tertiary = Color(0xFF27E073),
  onTertiary = Color(0xFF002E11),
  tertiaryContainer = MintTintDark,
  onTertiaryContainer = Color(0xFF9DF7BC),
  error = Color(0xFFFF5A84),
  onError = Color(0xFF3A0012),
  errorContainer = BerryTintDark,
  onErrorContainer = Color(0xFFFFCAD7),
  background = ArcadeIndigoDark,
  onBackground = ArcadeTextDark,
  surface = ArcadeCardDark,
  onSurface = ArcadeTextDark,
  surfaceVariant = ArcadeCardElevDark,
  onSurfaceVariant = ArcadeTextMutedDark,
  outline = Color(0xFF46427A),
  outlineVariant = Color(0xFF2E2A5C),
)

private val LexiRushShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

object LexiRushThemeTokens {
  val arcade: ArcadeExtendedColors
    @Composable get() = LocalArcadeColors.current
}

@Composable
fun LexiRushTheme(
  darkTheme: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val extendedColors = if (darkTheme) {
    ArcadeExtendedColors(
      inkBorder = Color(0xFF4A4785),
      shadowLip = ArcadeBorderDark,
      correctContainer = MintTintDark,
      correctContent = Color(0xFF69F0AE),
      wrongContainer = BerryTintDark,
      wrongContent = Color(0xFFFF80A0),
      streakAccent = SunnyTangerine,
      sparkYellow = LemonSpark,
      satBadge = Color(0xFF29B6F6),
      greBadge = Color(0xFF9D7AFF),
      ieltsBadge = Color(0xFF26D9BB),
      isDark = true,
    )
  } else {
    ArcadeExtendedColors(
      inkBorder = ArcadeInk,
      shadowLip = ArcadeInk,
      correctContainer = MintTintLight,
      correctContent = MintPopDeep,
      wrongContainer = BerryTintLight,
      wrongContent = HotBerryDeep,
      streakAccent = SunnyTangerine,
      sparkYellow = LemonSpark,
      satBadge = TrackSatColor,
      greBadge = TrackGreColor,
      ieltsBadge = TrackIeltsColor,
      isDark = false,
    )
  }

  CompositionLocalProvider(LocalArcadeColors provides extendedColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = LexiRushTypography,
      shapes = LexiRushShapes,
      content = content,
    )
  }
}
