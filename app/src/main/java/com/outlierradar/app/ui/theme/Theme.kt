package com.outlierradar.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
  primary = CobaltDark,
  onPrimary = Color(0xFF0A1438),
  primaryContainer = CobaltDarkContainer,
  onPrimaryContainer = CobaltDarkOnContainer,
  secondary = TealDark,
  onSecondary = Color(0xFF042F2E),
  secondaryContainer = TealDarkContainer,
  onSecondaryContainer = TealDarkOnContainer,
  tertiary = WarningDark,
  onTertiary = Color(0xFF2B1A00),
  background = DarkBackground,
  onBackground = DarkOnBackground,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  error = DangerDark,
  onError = Color.White,
  errorContainer = DangerDark.copy(alpha = 0.16f),
  onErrorContainer = DangerDark,
  outline = BorderDark,
  surfaceTint = CobaltDark
)

private val LightColorScheme = lightColorScheme(
  primary = CobaltLight,
  onPrimary = Color.White,
  primaryContainer = CobaltLightContainer,
  onPrimaryContainer = CobaltLightOnContainer,
  secondary = TealLight,
  onSecondary = Color.White,
  secondaryContainer = TealLightContainer,
  onSecondaryContainer = TealLightOnContainer,
  tertiary = WarningLight,
  onTertiary = Color.White,
  background = LightBackground,
  onBackground = LightOnBackground,
  surface = LightSurface,
  onSurface = LightOnSurface,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  error = DangerLight,
  onError = Color.White,
  errorContainer = DangerLight.copy(alpha = 0.10f),
  onErrorContainer = DangerLight,
  outline = BorderLight,
  surfaceTint = CobaltLight
)

val RadarShapes = Shapes(
  extraSmall = RoundedCornerShape(RadarRadius.xs),
  small = RoundedCornerShape(RadarRadius.sm),
  medium = RoundedCornerShape(RadarRadius.md),
  large = RoundedCornerShape(RadarRadius.lg),
  extraLarge = RoundedCornerShape(RadarRadius.pill)
)

val LocalRadarColors = staticCompositionLocalOf { DarkRadarColors }

val MaterialTheme.radarColors: RadarColors
  @Composable
  @ReadOnlyComposable
  get() = LocalRadarColors.current

@Composable
fun OutlierRadarTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val radarColors = if (darkTheme) DarkRadarColors else LightRadarColors

  CompositionLocalProvider(LocalRadarColors provides radarColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      shapes = RadarShapes,
      typography = Typography,
      content = content
    )
  }
}
