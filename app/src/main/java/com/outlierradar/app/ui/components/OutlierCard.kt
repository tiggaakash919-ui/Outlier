package com.outlierradar.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.outlierradar.app.domain.BadgeTier
import com.outlierradar.app.domain.DurationParser
import com.outlierradar.app.domain.OutlierCalculator
import com.outlierradar.app.domain.OutlierVideo
import com.outlierradar.app.domain.ShortStatus
import com.outlierradar.app.ui.theme.RadarRadius
import com.outlierradar.app.ui.theme.RadarSpacing
import com.outlierradar.app.ui.theme.radarColors
import com.outlierradar.app.ui.theme.tabular
import java.util.Locale
import kotlin.math.max

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OutlierCard(
  video: OutlierVideo,
  onOpenClick: (String) -> Unit,
  onSaveToggle: (OutlierVideo) -> Unit,
  onCopyClick: (String, String) -> Unit,
  onAiClick: (OutlierVideo) -> Unit,
  onFindSimilar: ((OutlierVideo) -> Unit)? = null,
  onCardClick: ((OutlierVideo) -> Unit)? = null,
  velocityLabel: String? = null,
  onVerifyVisible: ((String) -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  var showCopyMenu by remember { mutableStateOf(false) }
  val radar = MaterialTheme.radarColors

  LaunchedEffect(video.videoId, video.shortStatus) {
    if (video.shortStatus == ShortStatus.UNVERIFIED) {
      onVerifyVisible?.invoke(video.videoId)
    }
  }

  val score = remember(video) { OutlierCalculator.calculateOutlierScore(video) }
  val videoAge = remember(video.publishedAt) { OutlierCalculator.formatVideoAge(video.publishedAt) }
  val rawVelocity = velocityLabel ?: OutlierCalculator.fallbackVelocityLabel(video)
  val cleanVelocity = remember(rawVelocity) {
    rawVelocity.replace("⚡", "").replace("🔥", "").trim()
  }

  val (tierColor, tierContainer) = when (OutlierCalculator.getBadgeTier(video.outlierMultiplier)) {
    BadgeTier.MEGA -> radar.positive to radar.positiveContainer
    BadgeTier.HIGH -> radar.warning to radar.warningContainer
    BadgeTier.LOW -> radar.neutral to radar.neutralContainer
  }

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("outlier_card_${video.videoId}")
      .clip(RoundedCornerShape(RadarRadius.md))
      .clickable { onCardClick?.invoke(video) ?: onOpenClick(video.videoId) },
    shape = RoundedCornerShape(RadarRadius.md),
    border = BorderStroke(1.dp, radar.borderSubtle),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
  ) {
    Column(modifier = Modifier.padding(RadarSpacing.md)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(RadarSpacing.sm)
      ) {
        // Clean vertical Shorts thumbnail (unobstructed center, bottom-end duration)
        Box(
          modifier = Modifier
            .width(96.dp)
            .aspectRatio(9f / 14f)
            .clip(RoundedCornerShape(RadarRadius.sm))
            .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
          AsyncImage(
            model = video.thumbnailUrl,
            contentDescription = "Short thumbnail",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
          )

          if (video.shortStatus == ShortStatus.CONFIRMED_SHORT) {
            Box(
              modifier = Modifier
                .align(Alignment.TopStart)
                .padding(6.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = 0.72f))
                .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
              Text(
                text = "SHORT",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
              )
            }
          }

          Box(
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(6.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(Color.Black.copy(alpha = 0.78f))
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Text(
              text = DurationParser.formatSeconds(video.durationSeconds),
              style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.SemiBold),
              color = Color.White
            )
          }
        }

        Column(modifier = Modifier.weight(1f)) {
          // Top signal bar: Multiplier + Velocity + Score Ring
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.weight(1f)
            ) {
              RadarStatusPill(
                text = "${OutlierCalculator.formatMultiplier(video.outlierMultiplier)}x",
                contentColor = tierColor,
                containerColor = tierContainer
              )
              if (cleanVelocity.isNotBlank()) {
                RadarStatusPill(
                  text = cleanVelocity,
                  contentColor = MaterialTheme.colorScheme.secondary,
                  containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                  icon = Icons.Default.Bolt
                )
              }
            }
            Spacer(modifier = Modifier.width(6.dp))
            OutlierScoreRing(
              score = score,
              sizeDp = 40,
              modifier = Modifier.testTag("outlier_score_${video.videoId}")
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          Text(
            text = video.title,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
          )

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = "${video.channelTitle} · ${OutlierCalculator.formatSubscribers(video.subscriberCount, video.hiddenSubscriberCount)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )

          Spacer(modifier = Modifier.height(6.dp))

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Text(
              text = "${OutlierCalculator.formatCompactNumber(video.views)} views",
              style = MaterialTheme.typography.labelLarge.tabular(),
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "· ${OutlierCalculator.formatCompactNumber(video.channelMedianViews)} med",
              style = MaterialTheme.typography.bodySmall.tabular(),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          Spacer(modifier = Modifier.height(2.dp))

          Text(
            text = "$videoAge · ${String.format(Locale.US, "%.0f", video.viewsPerHour)} v/h",
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      Spacer(modifier = Modifier.height(RadarSpacing.sm))

      ViewsVsMedianBar(
        views = video.views,
        median = video.channelMedianViews,
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(modifier = Modifier.height(RadarSpacing.sm))

      // Lightweight, aligned metadata pills (no bulky SuggestionChip walls)
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        when (video.shortStatus) {
          ShortStatus.CONFIRMED_SHORT -> {
            RadarStatusPill(
              text = "Verified Short",
              contentColor = radar.positive,
              containerColor = radar.positiveContainer,
              icon = Icons.Default.CheckCircle
            )
          }
          ShortStatus.NOT_A_SHORT -> {
            RadarStatusPill(
              text = "Not a Short",
              contentColor = radar.danger,
              containerColor = radar.dangerContainer,
              icon = Icons.Default.Warning
            )
          }
          ShortStatus.UNVERIFIED -> {
            RadarStatusPill(
              text = "Unverified",
              contentColor = radar.neutral,
              containerColor = radar.neutralContainer,
              icon = Icons.Default.HelpOutline
            )
          }
        }

        if (video.viewsPerSub > 0) {
          RadarStatusPill(
            text = String.format(Locale.US, "%.1fx subs", video.viewsPerSub),
            contentColor = MaterialTheme.colorScheme.secondary,
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
          )
        }

        if (video.rpmEstimate > 0) {
          RadarStatusPill(
            text = String.format(Locale.US, "$%.1f RPM", video.rpmEstimate),
            contentColor = radar.warning,
            containerColor = radar.warningContainer
          )
        }

        if (video.facelessPotential) {
          RadarStatusPill(
            text = "Faceless",
            contentColor = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
          )
        }

        if (video.isOneHitWonder) {
          RadarStatusPill(
            text = "One-off spike",
            contentColor = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
          )
        }

        if (video.matchedKeyword.isNotBlank()) {
          RadarStatusPill(
            text = video.matchedKeyword,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            containerColor = MaterialTheme.colorScheme.surfaceVariant
          )
        }

        if (video.isPossibleReupload) {
          RadarStatusPill(
            text = "Possible re-upload",
            contentColor = radar.warning,
            containerColor = radar.warningContainer,
            modifier = Modifier.testTag("reupload_flag_${video.videoId}")
          )
        }

        if (video.likes > 0) {
          val engRate = OutlierCalculator.calculateEngagementRate(video.views, video.likes)
          val likesText = if (engRate != null) {
            "${OutlierCalculator.formatCompactNumber(video.likes)} ($engRate)"
          } else {
            OutlierCalculator.formatCompactNumber(video.likes)
          }
          RadarStatusPill(
            text = likesText,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            icon = Icons.Default.ThumbUp
          )
        }
      }

      Spacer(modifier = Modifier.height(RadarSpacing.sm))
      HorizontalDivider(color = radar.borderSubtle.copy(alpha = 0.6f))
      Spacer(modifier = Modifier.height(RadarSpacing.xs))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        FilledTonalButton(
          onClick = { onOpenClick(video.videoId) },
          shape = RoundedCornerShape(RadarRadius.sm),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
          modifier = Modifier.testTag("open_short_${video.videoId}")
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Watch", style = MaterialTheme.typography.labelLarge)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xxs)) {
          FilledTonalIconButton(
            onClick = { onSaveToggle(video) },
            shape = RoundedCornerShape(RadarRadius.sm),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
              containerColor = if (video.isSaved) radar.dangerContainer else MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.size(42.dp).testTag("save_short_${video.videoId}")
          ) {
            Icon(
              imageVector = if (video.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
              contentDescription = "Save outlier",
              tint = if (video.isSaved) radar.danger else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp)
            )
          }

          Box {
            FilledTonalIconButton(
              onClick = { showCopyMenu = true },
              shape = RoundedCornerShape(RadarRadius.sm),
              colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
              ),
              modifier = Modifier.size(42.dp).testTag("copy_button_${video.videoId}")
            ) {
              Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Copy details",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
              )
            }
            DropdownMenu(expanded = showCopyMenu, onDismissRequest = { showCopyMenu = false }) {
              DropdownMenuItem(text = { Text("Copy Title") }, onClick = { showCopyMenu = false; onCopyClick("Title", video.title) })
              DropdownMenuItem(text = { Text("Copy Link") }, onClick = { showCopyMenu = false; onCopyClick("Link", "https://www.youtube.com/shorts/${video.videoId}") })
              DropdownMenuItem(text = { Text("Copy Tags") }, onClick = { showCopyMenu = false; onCopyClick("Tags", video.tags.joinToString(", ")) })
              DropdownMenuItem(text = { Text("Copy Description") }, onClick = { showCopyMenu = false; onCopyClick("Description", video.description) })
              DropdownMenuItem(text = { Text("Copy Channel URL") }, onClick = { showCopyMenu = false; onCopyClick("Channel URL", "https://www.youtube.com/channel/${video.channelId}/shorts") })
            }
          }

          if (onFindSimilar != null) {
            FilledTonalIconButton(
              onClick = { onFindSimilar.invoke(video) },
              shape = RoundedCornerShape(RadarRadius.sm),
              colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
              ),
              modifier = Modifier.size(42.dp).testTag("find_similar_${video.videoId}")
            ) {
              Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Find similar Shorts",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
              )
            }
          }

          FilledTonalIconButton(
            onClick = { onAiClick(video) },
            shape = RoundedCornerShape(RadarRadius.sm),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.size(42.dp).testTag("ai_breakdown_${video.videoId}")
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = "AI Analysis",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
fun OutlierScoreRing(
  score: Int,
  modifier: Modifier = Modifier,
  sizeDp: Int = 44
) {
  val clamped = score.coerceIn(0, 100)
  val radar = MaterialTheme.radarColors
  val color = when {
    clamped >= 75 -> radar.positive
    clamped >= 45 -> radar.warning
    else -> radar.danger
  }
  val track = MaterialTheme.colorScheme.surfaceVariant
  Box(
    modifier = modifier.size(sizeDp.dp),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.matchParentSize()) {
      val stroke = 4.dp.toPx()
      val diameter = minOf(size.width, size.height) - stroke
      val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
      val arcSize = Size(diameter, diameter)
      drawArc(
        color = track,
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = stroke, cap = StrokeCap.Round)
      )
      drawArc(
        color = color,
        startAngle = -90f,
        sweepAngle = 360f * (clamped / 100f),
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = stroke, cap = StrokeCap.Round)
      )
    }
    Text(
      text = clamped.toString(),
      style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
      color = color
    )
  }
}

@Composable
fun ViewsVsMedianBar(
  views: Long,
  median: Long,
  modifier: Modifier = Modifier
) {
  val radar = MaterialTheme.radarColors
  val safeMedian = max(1L, median)
  val maxVal = max(views.toFloat(), safeMedian.toFloat() * 1.2f).coerceAtLeast(1f)
  val viewsRatio = (views.toFloat() / maxVal).coerceIn(0f, 1f)
  val medianRatio = (safeMedian.toFloat() / maxVal).coerceIn(0f, 1f)
  val barTrack = MaterialTheme.colorScheme.surfaceVariant

  Column(modifier = modifier) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = "Views vs channel median",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Text(
        text = "${OutlierCalculator.formatCompactNumber(views)} / ${OutlierCalculator.formatCompactNumber(safeMedian)}",
        style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface
      )
    }
    Spacer(modifier = Modifier.height(4.dp))
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(7.dp)
        .clip(RoundedCornerShape(4.dp))
        .background(barTrack)
    ) {
      Box(
        modifier = Modifier
          .fillMaxHeight()
          .fillMaxWidth(viewsRatio)
          .clip(RoundedCornerShape(4.dp))
          .background(radar.positive)
      )
      Box(
        modifier = Modifier
          .fillMaxHeight()
          .fillMaxWidth(medianRatio)
      ) {
        Box(
          modifier = Modifier
            .align(Alignment.CenterEnd)
            .width(2.dp)
            .fillMaxHeight()
            .background(radar.warning)
        )
      }
    }
  }
}
