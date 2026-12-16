package com.chiu.finance.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.chiu.finance.domain.preferences.ThemeMode
import com.chiu.finance.domain.preferences.isDark
import com.patrykandpatrick.vico.compose.common.ProvideVicoTheme
import com.patrykandpatrick.vico.compose.m3.common.rememberM3VicoTheme

/** Semantic colours that are not part of the Material colour scheme. */
data class ChiuColors(
  val negative: Color,
  val warning: Color,
  val chartPalette: List<Color>,
  val heroSurface: Color,
  val onHero: Color,
  val heroMuted: Color,
  val heroAccent: Color,
  val heroNegative: Color,
  val sage: Color,
  val sand: Color,
  val forest: Color,
  val progressTrack: Color,
  val dockActive: Color,
  val onDockActive: Color,
  val todayRing: Color,
  val infoDisc: Color,
  val onInfoDisc: Color,
  val heatLow: Color,
  val heatMid: Color,
  val heatHigh: Color,
)

val LocalChiuColors =
  staticCompositionLocalOf {
    ChiuColors(
      negative = NegativeLight,
      warning = WarningLight,
      chartPalette = CategoricalLight,
      heroSurface = ForestLight,
      onHero = OnForestLight,
      heroMuted = ForestMutedLight,
      heroAccent = HeroAccentLight,
      heroNegative = HeroNegativeLight,
      sage = SageLight,
      sand = SandLight,
      forest = ForestLight,
      progressTrack = SageLight,
      dockActive = ForestLight,
      onDockActive = OnForestLight,
      todayRing = ForestLight,
      infoDisc = InfoDiscLight,
      onInfoDisc = OnInfoDiscLight,
      heatLow = HeatLowLight,
      heatMid = HeatMidLight,
      heatHigh = HeatHighLight,
    )
  }

private val LightColors =
  lightColorScheme(
    primary = EmeraldLight,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = InkLight,
    secondary = MutedInkLight,
    onSecondary = Color.White,
    secondaryContainer = SageLight,
    onSecondaryContainer = Color(0xFF123A33),
    tertiary = WarningLight,
    onTertiary = Color.White,
    tertiaryContainer = SandLight,
    onTertiaryContainer = Color(0xFF3D2A00),
    background = PaperLight,
    onBackground = InkLight,
    surface = SurfaceLight,
    onSurface = InkLight,
    surfaceVariant = Color(0xFFEFEAE0),
    onSurfaceVariant = MutedInkLight,
    surfaceTint = Color.Transparent,
    surfaceDim = Color(0xFFE8E3D9),
    surfaceBright = Color(0xFFFBFAF7),
    surfaceContainerLowest = SurfaceLight,
    surfaceContainerLow = SurfaceLight,
    surfaceContainer = PaperLight,
    surfaceContainerHigh = Color(0xFFEFEAE0),
    surfaceContainerHighest = SurfaceLight,
    outline = OutlineLight,
    outlineVariant = BorderLight,
    inverseSurface = Color(0xFF2D3133),
    inverseOnSurface = Color(0xFFEFF1F4),
    inversePrimary = EmeraldLight,
    scrim = Color(0xFF000000),
    error = NegativeLight,
    onError = Color.White,
    errorContainer = Color(0xFFF7DDD9),
    onErrorContainer = NegativeLight,
  )

private val DarkColors =
  darkColorScheme(
    primary = EmeraldDark,
    onPrimary = Color(0xFF06251F),
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = InkDark,
    secondary = MutedInkDark,
    onSecondary = PaperDark,
    secondaryContainer = SageDark,
    onSecondaryContainer = Color(0xFFCFE2D7),
    tertiary = WarningDark,
    onTertiary = PaperDark,
    tertiaryContainer = Color(0xFF3A2C10),
    onTertiaryContainer = Color(0xFFF3E3C8),
    background = PaperDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = Color(0xFF262D36),
    onSurfaceVariant = MutedInkDark,
    surfaceTint = Color.Transparent,
    surfaceDim = Color(0xFF0B0F11),
    surfaceBright = Color(0xFF363A3C),
    surfaceContainerLowest = Color(0xFF0B0F11),
    surfaceContainerLow = Color(0xFF12161B),
    surfaceContainer = Color(0xFF171C23),
    surfaceContainerHigh = Color(0xFF222932),
    surfaceContainerHighest = Color(0xFF1D232B),
    outline = OutlineDark,
    outlineVariant = BorderDark,
    inverseSurface = Color(0xFFE0E3E6),
    inverseOnSurface = Color(0xFF2D3133),
    inversePrimary = EmeraldDark,
    scrim = Color(0xFF000000),
    error = NegativeDark,
    onError = PaperDark,
    errorContainer = Color(0xFF3A1713),
    onErrorContainer = NegativeDark,
  )

private val ChiuShapes =
  Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

internal fun chiuColors(darkTheme: Boolean): ChiuColors =
  ChiuColors(
    negative = if (darkTheme) NegativeDark else NegativeLight,
    warning = if (darkTheme) WarningDark else WarningLight,
    chartPalette = if (darkTheme) CategoricalDark else CategoricalLight,
    heroSurface = if (darkTheme) ForestDark else ForestLight,
    onHero = if (darkTheme) OnForestDark else OnForestLight,
    heroMuted = if (darkTheme) ForestMutedDark else ForestMutedLight,
    heroAccent = if (darkTheme) EmeraldDark else HeroAccentLight,
    heroNegative = if (darkTheme) NegativeDark else HeroNegativeLight,
    sage = if (darkTheme) SageDark else SageLight,
    sand = if (darkTheme) SandDark else SandLight,
    forest = if (darkTheme) ForestDark else ForestLight,
    progressTrack = if (darkTheme) Color(0xFF222932) else SageLight,
    dockActive = if (darkTheme) EmeraldContainerDark else SageLight,
    onDockActive = if (darkTheme) InkDark else InkLight,
    todayRing = if (darkTheme) EmeraldDark else ForestLight,
    infoDisc = if (darkTheme) InfoDiscDark else InfoDiscLight,
    onInfoDisc = if (darkTheme) OnInfoDiscDark else OnInfoDiscLight,
    heatLow = if (darkTheme) HeatLowDark else HeatLowLight,
    heatMid = if (darkTheme) HeatMidDark else HeatMidLight,
    heatHigh = if (darkTheme) HeatHighDark else HeatHighLight,
  )

@Composable
fun ChiuTheme(
  themeMode: ThemeMode? = null,
  content: @Composable () -> Unit,
) {
  val darkTheme = themeMode.isDark(isSystemInDarkTheme())
  MaterialTheme(
    colorScheme = if (darkTheme) DarkColors else LightColors,
    typography = Typography,
    shapes = ChiuShapes,
  ) {
    CompositionLocalProvider(LocalChiuColors provides chiuColors(darkTheme)) {
      ProvideVicoTheme(rememberM3VicoTheme()) { content() }
    }
  }
}
