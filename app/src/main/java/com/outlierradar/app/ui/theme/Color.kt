package com.outlierradar.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// ============================================================================
// Core Brand & Neutral Palette — Precision Creator Signal Studio
// ============================================================================

// Primary brand accent: Signal Cobalt
val CobaltDark = Color(0xFF6E8BFF)
val CobaltDarkContainer = Color(0xFF1D294F)
val CobaltDarkOnContainer = Color(0xFFDCE4FF)

val CobaltLight = Color(0xFF3B5BDB)
val CobaltLightContainer = Color(0xFFE6ECFF)
val CobaltLightOnContainer = Color(0xFF1A2E7A)

// Secondary momentum accent: Signal Teal
val TealDark = Color(0xFF2DD4BF)
val TealDarkContainer = Color(0xFF123B38)
val TealDarkOnContainer = Color(0xFFC4FFF5)

val TealLight = Color(0xFF0D9488)
val TealLightContainer = Color(0xFFD6F5F0)
val TealLightOnContainer = Color(0xFF06524B)

// Dark Surfaces (90-95% neutral obsidian slate)
val DarkBackground = Color(0xFF0B0F17)
val DarkSurface = Color(0xFF131A24)
val DarkSurfaceElevated = Color(0xFF18212E)
val DarkSurfaceVariant = Color(0xFF1C2534)
val DarkOnBackground = Color(0xFFF1F5F9)
val DarkOnSurface = Color(0xFFE2E8F0)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)
val BorderDark = Color(0xFF283344)

// Light Surfaces (crisp cool paper with clear separation)
val LightBackground = Color(0xFFF5F7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceElevated = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEBF0F7)
val LightOnBackground = Color(0xFF0F172A)
val LightOnSurface = Color(0xFF1E293B)
val LightOnSurfaceVariant = Color(0xFF526075)
val BorderLight = Color(0xFFD5DEE9)

// Semantic Status Colors (Dark & Light calibrated for contrast)
val PositiveDark = Color(0xFF22C58B)
val PositiveLight = Color(0xFF0E8A5E)
val WarningDark = Color(0xFFF0A93B)
val WarningLight = Color(0xFFB76E00)
val DangerDark = Color(0xFFEF5A6F)
val DangerLight = Color(0xFFC92A3E)
val NeutralDark = Color(0xFF8B9BB0)
val NeutralLight = Color(0xFF5D6B7E)

// Backward-compatible named tokens referenced by existing domain/UI helpers
val PrimaryViolet = CobaltDark
val SecondaryCyan = TealDark
val AccentRed = DangerDark
val BadgeGreen = Color(0xFF19A982)
val BadgeYellow = Color(0xFFD99524)
val BadgeGray = Color(0xFF738094)
val LinkBlue = Color(0xFF38A7D8)
val ErrorRed = DangerLight

@Immutable
data class RadarColors(
  val positive: Color,
  val positiveContainer: Color,
  val warning: Color,
  val warningContainer: Color,
  val danger: Color,
  val dangerContainer: Color,
  val neutral: Color,
  val neutralContainer: Color,
  val borderSubtle: Color,
  val surfaceElevated: Color,
  val chartLine: Color,
  val chartPoint: Color,
  val chartAreaTop: Color,
  val chartAreaBottom: Color
)

val DarkRadarColors = RadarColors(
  positive = PositiveDark,
  positiveContainer = PositiveDark.copy(alpha = 0.14f),
  warning = WarningDark,
  warningContainer = WarningDark.copy(alpha = 0.15f),
  danger = DangerDark,
  dangerContainer = DangerDark.copy(alpha = 0.15f),
  neutral = NeutralDark,
  neutralContainer = NeutralDark.copy(alpha = 0.16f),
  borderSubtle = BorderDark.copy(alpha = 0.72f),
  surfaceElevated = DarkSurfaceElevated,
  chartLine = CobaltDark,
  chartPoint = TealDark,
  chartAreaTop = CobaltDark.copy(alpha = 0.28f),
  chartAreaBottom = CobaltDark.copy(alpha = 0.02f)
)

val LightRadarColors = RadarColors(
  positive = PositiveLight,
  positiveContainer = PositiveLight.copy(alpha = 0.11f),
  warning = WarningLight,
  warningContainer = WarningLight.copy(alpha = 0.12f),
  danger = DangerLight,
  dangerContainer = DangerLight.copy(alpha = 0.10f),
  neutral = NeutralLight,
  neutralContainer = NeutralLight.copy(alpha = 0.11f),
  borderSubtle = BorderLight.copy(alpha = 0.90f),
  surfaceElevated = LightSurfaceElevated,
  chartLine = CobaltLight,
  chartPoint = TealLight,
  chartAreaTop = CobaltLight.copy(alpha = 0.22f),
  chartAreaBottom = CobaltLight.copy(alpha = 0.02f)
)

/** App spacing scale (4dp grid). */
object RadarSpacing {
  val xxs = 4.dp
  val xs = 8.dp
  val sm = 12.dp
  val md = 16.dp
  val lg = 20.dp
  val xl = 24.dp
  val xxl = 32.dp
}

/** Unified corner radius tokens. */
object RadarRadius {
  val xs = 8.dp
  val sm = 12.dp
  val md = 16.dp
  val lg = 20.dp
  val pill = 24.dp
}
