package com.chiu.finance.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.patrykandpatrick.vico.compose.common.ProvideVicoTheme
import com.patrykandpatrick.vico.compose.m3.common.rememberM3VicoTheme

/** Semantic colours that are not part of the Material colour scheme. */
data class ChiuColors(
  val negative: Color,
  val warning: Color,
  val chartPalette: List<Color>,
)

val LocalChiuColors =
  staticCompositionLocalOf {
    ChiuColors(
      negative = NegativeLight,
      warning = WarningLight,
      chartPalette = CategoricalLight,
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
    secondaryContainer = EmeraldContainerLight,
    onSecondaryContainer = Color(0xFF123A33),
    tertiary = WarningLight,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF3E3C8),
    onTertiaryContainer = Color(0xFF3D2A00),
    background = PaperLight,
    onBackground = InkLight,
    surface = SurfaceLight,
    onSurface = InkLight,
    surfaceVariant = PaperLight,
    onSurfaceVariant = MutedInkLight,
    surfaceDim = Color(0xFFE8E4DC),
    surfaceBright = Color(0xFFFBFAF7),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAF8F3),
    surfaceContainer = Color(0xFFF2EFE8),
    surfaceContainerHigh = Color(0xFFECE8E1),
    surfaceContainerHighest = Color(0xFFE6E1D9),
    outline = BorderLight,
    outlineVariant = BorderLight,
    inverseSurface = Color(0xFF2D3133),
    inverseOnSurface = Color(0xFFEFF1F4),
    inversePrimary = Color(0xFF87CFF9),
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
    secondaryContainer = EmeraldContainerDark,
    onSecondaryContainer = Color(0xFFB9EDE0),
    tertiary = WarningDark,
    onTertiary = PaperDark,
    tertiaryContainer = Color(0xFF3A2C10),
    onTertiaryContainer = Color(0xFFF3E3C8),
    background = PaperDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = MutedInkDark,
    surfaceDim = Color(0xFF0B0F11),
    surfaceBright = Color(0xFF363A3C),
    surfaceContainerLowest = Color(0xFF0B0F11),
    surfaceContainerLow = Color(0xFF12161B),
    surfaceContainer = Color(0xFF1A1F26),
    surfaceContainerHigh = Color(0xFF222831),
    surfaceContainerHighest = Color(0xFF2A313A),
    outline = BorderDark,
    outlineVariant = BorderDark,
    inverseSurface = Color(0xFFE0E3E6),
    inverseOnSurface = Color(0xFF2D3133),
    inversePrimary = Color(0xFF00668A),
    scrim = Color(0xFF000000),
    error = NegativeDark,
    onError = PaperDark,
    errorContainer = Color(0xFF3A1713),
    onErrorContainer = NegativeDark,
  )

@Composable
fun ChiuTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = if (darkTheme) DarkColors else LightColors,
    typography = Typography,
  ) {
    CompositionLocalProvider(
      LocalChiuColors provides
        ChiuColors(
          negative = if (darkTheme) NegativeDark else NegativeLight,
          warning = if (darkTheme) WarningDark else WarningLight,
          chartPalette = if (darkTheme) CategoricalDark else CategoricalLight,
        )
    ) {
      ProvideVicoTheme(rememberM3VicoTheme()) { content() }
    }
  }
}
