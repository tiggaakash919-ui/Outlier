package com.outlierradar.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.outlierradar.app.ui.theme.RadarRadius
import com.outlierradar.app.ui.theme.RadarSpacing
import com.outlierradar.app.ui.theme.radarColors
import com.outlierradar.app.ui.theme.tabular

/** Standard page header with title, optional subtitle, and trailing actions. */
@Composable
fun RadarScreenHeader(
  title: String,
  subtitle: String? = null,
  modifier: Modifier = Modifier,
  titleModifier: Modifier = Modifier,
  trailing: @Composable RowScope.() -> Unit = {}
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = titleModifier
      )
      if (!subtitle.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
    Spacer(modifier = Modifier.width(RadarSpacing.xs))
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xxs),
      content = trailing
    )
  }
}

/** Unified analytical card: 16dp radius, 1dp subtle hairline border, zero fake shadow. */
@Composable
fun RadarCard(
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  borderColor: Color = MaterialTheme.radarColors.borderSubtle,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit
) {
  val cardModifier = if (onClick != null) {
    modifier.fillMaxWidth().clip(RoundedCornerShape(RadarRadius.md)).clickable(onClick = onClick)
  } else {
    modifier.fillMaxWidth()
  }
  Card(
    modifier = cardModifier,
    shape = RoundedCornerShape(RadarRadius.md),
    border = BorderStroke(1.dp, borderColor),
    colors = CardDefaults.cardColors(containerColor = containerColor),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    content = content
  )
}

/** Compact, scannable status or metric pill used across cards and headers. */
@Composable
fun RadarStatusPill(
  text: String,
  contentColor: Color,
  containerColor: Color,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(RadarRadius.xs))
      .background(containerColor)
      .padding(horizontal = RadarSpacing.xs, vertical = RadarSpacing.xxs),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(13.dp)
      )
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall.tabular(),
      color = contentColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}

/** Compact KPI tile for dashboard summaries and Detail metric grids. */
@Composable
fun RadarMetricTile(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
  subtitle: String? = null
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(RadarRadius.sm))
      .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
      .border(1.dp, MaterialTheme.radarColors.borderSubtle.copy(alpha = 0.5f), RoundedCornerShape(RadarRadius.sm))
      .padding(horizontal = RadarSpacing.sm, vertical = RadarSpacing.sm),
    verticalArrangement = Arrangement.spacedBy(2.dp)
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge.tabular().copy(fontWeight = FontWeight.Bold),
      color = valueColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
    if (!subtitle.isNullOrBlank()) {
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

enum class RadarBannerTone { INFO, POSITIVE, WARNING, DANGER }

@Composable
fun RadarBanner(
  message: String,
  tone: RadarBannerTone,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  onDismiss: (() -> Unit)? = null
) {
  val radar = MaterialTheme.radarColors
  val (fg, bg) = when (tone) {
    RadarBannerTone.INFO -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    RadarBannerTone.POSITIVE -> radar.positive to radar.positiveContainer
    RadarBannerTone.WARNING -> radar.warning to radar.warningContainer
    RadarBannerTone.DANGER -> radar.danger to radar.dangerContainer
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(RadarRadius.sm))
      .background(bg)
      .border(1.dp, fg.copy(alpha = 0.28f), RoundedCornerShape(RadarRadius.sm))
      .padding(horizontal = RadarSpacing.sm, vertical = RadarSpacing.sm),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = fg,
      modifier = Modifier.size(18.dp)
    )
    Spacer(modifier = Modifier.width(RadarSpacing.xs))
    Text(
      text = message,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f)
    )
    if (onDismiss != null) {
      IconButton(
        onClick = onDismiss,
        modifier = Modifier.size(32.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Close,
          contentDescription = "Dismiss",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(16.dp)
        )
      }
    }
  }
}

@Composable
fun RadarSectionLabel(
  text: String,
  modifier: Modifier = Modifier,
  trailing: String? = null
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
      color = MaterialTheme.colorScheme.onSurface
    )
    if (!trailing.isNullOrBlank()) {
      Text(
        text = trailing,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@Composable
fun RadarEmptyState(
  icon: ImageVector,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  iconTint: Color = MaterialTheme.colorScheme.primary,
  titleModifier: Modifier = Modifier,
  primaryActionLabel: String? = null,
  onPrimaryAction: (() -> Unit)? = null,
  primaryActionModifier: Modifier = Modifier,
  secondaryActionLabel: String? = null,
  onSecondaryAction: (() -> Unit)? = null,
  secondaryActionModifier: Modifier = Modifier
) {
  RadarCard(modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(RadarSpacing.xl),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Box(
        modifier = Modifier
          .size(52.dp)
          .clip(RoundedCornerShape(RadarRadius.md))
          .background(iconTint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(26.dp)
        )
      }
      Spacer(modifier = Modifier.height(RadarSpacing.md))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = titleModifier
      )
      Spacer(modifier = Modifier.height(RadarSpacing.xxs))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
      )
      if (primaryActionLabel != null || secondaryActionLabel != null) {
        Spacer(modifier = Modifier.height(RadarSpacing.md))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)
        ) {
          if (primaryActionLabel != null && onPrimaryAction != null) {
            Button(
              onClick = onPrimaryAction,
              shape = RoundedCornerShape(RadarRadius.sm),
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
              ),
              modifier = primaryActionModifier.weight(1f)
            ) {
              Text(primaryActionLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
          }
          if (secondaryActionLabel != null && onSecondaryAction != null) {
            OutlinedButton(
              onClick = onSecondaryAction,
              shape = RoundedCornerShape(RadarRadius.sm),
              modifier = secondaryActionModifier.weight(1f)
            ) {
              Text(secondaryActionLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
          }
        }
      }
    }
  }
}
