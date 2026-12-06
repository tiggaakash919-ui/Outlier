package com.outlierradar.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.outlierradar.app.domain.QuotaStatus
import com.outlierradar.app.ui.theme.RadarRadius
import com.outlierradar.app.ui.theme.RadarSpacing
import com.outlierradar.app.ui.theme.radarColors
import com.outlierradar.app.ui.theme.tabular

@Composable
fun QuotaBadge(
  quotaStatus: QuotaStatus,
  modifier: Modifier = Modifier
) {
  val radar = MaterialTheme.radarColors
  val dotColor = when {
    !quotaStatus.hasUsableKey -> radar.danger
    quotaStatus.searchLimit > 0 && quotaStatus.searchCalls >= (quotaStatus.searchLimit * 0.8f) -> radar.warning
    else -> radar.positive
  }

  Row(
    modifier = modifier
      .testTag("quota_badge")
      .clip(RoundedCornerShape(RadarRadius.pill))
      .background(MaterialTheme.colorScheme.surface)
      .border(1.dp, radar.borderSubtle, RoundedCornerShape(RadarRadius.pill))
      .padding(horizontal = RadarSpacing.sm, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(7.dp)
        .clip(CircleShape)
        .background(dotColor)
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = quotaStatus.badgeText,
      style = MaterialTheme.typography.labelMedium.tabular(),
      color = MaterialTheme.colorScheme.onSurface
    )
  }
}
