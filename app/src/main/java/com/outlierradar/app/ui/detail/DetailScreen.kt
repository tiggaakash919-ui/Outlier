package com.outlierradar.app.ui.detail

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.outlierradar.app.data.local.TrackedVideoEntity
import com.outlierradar.app.data.local.ViewSnapshotEntity
import com.outlierradar.app.data.local.WatchedChannelEntity
import com.outlierradar.app.domain.AiAnalysis
import com.outlierradar.app.domain.AiUiState
import com.outlierradar.app.domain.BadgeTier
import com.outlierradar.app.domain.ContentPackUiState
import com.outlierradar.app.domain.OutlierCalculator
import com.outlierradar.app.domain.OutlierVideo
import com.outlierradar.app.domain.VelocityCalculator
import com.outlierradar.app.domain.VelocityState
import com.outlierradar.app.domain.VelocityTrend
import com.outlierradar.app.ui.components.OutlierScoreRing
import com.outlierradar.app.ui.components.RadarCard
import com.outlierradar.app.ui.components.RadarMetricTile
import com.outlierradar.app.ui.components.RadarSectionLabel
import com.outlierradar.app.ui.components.RadarStatusPill
import com.outlierradar.app.ui.components.ViewsVsMedianBar
import com.outlierradar.app.ui.theme.RadarRadius
import com.outlierradar.app.ui.theme.RadarSpacing
import com.outlierradar.app.ui.theme.radarColors
import com.outlierradar.app.ui.theme.tabular
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
  video: OutlierVideo?,
  snapshots: List<ViewSnapshotEntity>,
  tracked: TrackedVideoEntity?,
  watchedChannels: List<WatchedChannelEntity>,
  aiUiState: AiUiState = AiUiState.Idle,
  contentPackUiState: ContentPackUiState = ContentPackUiState.Idle,
  aiLanguage: String = "Hinglish",
  onBack: () -> Unit,
  onSaveToggle: (OutlierVideo) -> Unit,
  onWatchlistToggle: (OutlierVideo) -> Unit,
  onFollowChannel: (OutlierVideo) -> Unit,
  onUnfollowChannel: (String) -> Unit,
  onFindSimilar: (OutlierVideo) -> Unit = {},
  onAnalyzeAi: (OutlierVideo, Boolean) -> Unit = { _, _ -> },
  onGenerateContentPack: (OutlierVideo, Boolean) -> Unit = { _, _ -> },
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val radar = MaterialTheme.radarColors
  val velocity = remember(snapshots) { VelocityCalculator.compute(snapshots) }
  val isWatchlisted = tracked?.isWatchlisted == true
  val isChannelWatched = remember(video?.channelId, watchedChannels) {
    watchedChannels.any { it.channelId == video?.channelId }
  }

  var pendingFollow by remember { mutableStateOf(false) }
  val notifPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { granted ->
    val v = video
    if (pendingFollow && v != null) onFollowChannel(v)
    pendingFollow = false
    if (!granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      Toast.makeText(context, "Notification permission denied (alerts may not show)", Toast.LENGTH_SHORT).show()
    }
  }

  LaunchedEffect(video?.videoId) {
    val v = video ?: return@LaunchedEffect
    onAnalyzeAi(v, false)
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      Column {
        TopAppBar(
          title = {
            Text(
              "Outlier Analysis",
              style = MaterialTheme.typography.titleLarge,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          },
          navigationIcon = {
            IconButton(onClick = onBack) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
          },
          actions = {
            if (video != null) {
              IconButton(onClick = { onSaveToggle(video) }) {
                Icon(
                  imageVector = if (video.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                  contentDescription = if (video.isSaved) "Remove from saved" else "Save video",
                  tint = if (video.isSaved) radar.danger else MaterialTheme.colorScheme.onSurface
                )
              }
              IconButton(onClick = { openYouTubeVideo(context, video.videoId) }) {
                Icon(
                  imageVector = Icons.Default.OpenInNew,
                  contentDescription = "Open in YouTube"
                )
              }
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
          )
        )
        HorizontalDivider(color = radar.borderSubtle.copy(alpha = 0.7f))
      }
    },
    modifier = modifier
  ) { innerPadding ->
    if (video == null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center
      ) {
        Text("No video selected", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      return@Scaffold
    }

    val tierColor = when (OutlierCalculator.getBadgeTier(video.outlierMultiplier)) {
      BadgeTier.MEGA -> radar.positive
      BadgeTier.HIGH -> radar.warning
      BadgeTier.LOW -> radar.neutral
    }
    val score = remember(video) { OutlierCalculator.calculateOutlierScore(video) }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = RadarSpacing.md, vertical = RadarSpacing.md),
      verticalArrangement = Arrangement.spacedBy(RadarSpacing.md)
    ) {
      // 1. Hero Identity & Outlier Signal Card
      RadarCard {
        Column(modifier = Modifier.padding(RadarSpacing.md)) {
          AsyncImage(
            model = video.thumbnailUrl,
            contentDescription = video.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxWidth()
              .height(210.dp)
              .clip(RoundedCornerShape(RadarRadius.sm))
              .background(MaterialTheme.colorScheme.surfaceVariant)
          )
          Spacer(modifier = Modifier.height(RadarSpacing.sm))
          Text(
            video.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            "${video.channelTitle} · ${OutlierCalculator.formatSubscribers(video.subscriberCount, video.hiddenSubscriberCount)} subs",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(RadarSpacing.sm))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RadarSpacing.sm)
          ) {
            OutlierScoreRing(score = score, sizeDp = 48)
            Column(modifier = Modifier.weight(1f)) {
              Text(
                "${OutlierCalculator.formatMultiplier(video.outlierMultiplier)}x outlier",
                style = MaterialTheme.typography.titleMedium.tabular().copy(fontWeight = FontWeight.Bold),
                color = tierColor
              )
              Text(
                "${OutlierCalculator.formatCompactNumber(video.views)} views vs ${OutlierCalculator.formatCompactNumber(video.channelMedianViews)} channel median",
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                "Published ${OutlierCalculator.formatVideoAge(video.publishedAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
              )
            }
          }
          Spacer(modifier = Modifier.height(RadarSpacing.sm))
          ViewsVsMedianBar(views = video.views, median = video.channelMedianViews, modifier = Modifier.fillMaxWidth())
        }
      }

      // 2. Primary Analytics KPI Grid (2 rows x 3 columns)
      Column(verticalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
        RadarSectionLabel(text = "Performance Snapshot")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
          RadarMetricTile(
            label = "Views",
            value = OutlierCalculator.formatCompactNumber(video.views),
            modifier = Modifier.weight(1f)
          )
          RadarMetricTile(
            label = "Multiplier",
            value = "${OutlierCalculator.formatMultiplier(video.outlierMultiplier)}x",
            valueColor = tierColor,
            modifier = Modifier.weight(1f)
          )
          RadarMetricTile(
            label = "Views / Sub",
            value = String.format(Locale.US, "%.1fx", video.viewsPerSub),
            valueColor = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f)
          )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
          RadarMetricTile(
            label = "Channel Med",
            value = OutlierCalculator.formatCompactNumber(video.channelMedianViews),
            modifier = Modifier.weight(1f)
          )
          RadarMetricTile(
            label = "Likes",
            value = OutlierCalculator.formatCompactNumber(video.likes),
            modifier = Modifier.weight(1f)
          )
          RadarMetricTile(
            label = "Duration",
            value = "${video.durationSeconds}s",
            modifier = Modifier.weight(1f)
          )
        }
      }

      // 3. Quick Actions
      RadarCard {
        Column(modifier = Modifier.padding(RadarSpacing.md), verticalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
          RadarSectionLabel(text = "Actions")
          FlowRow(horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs), verticalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
            Button(
              onClick = { openYouTubeVideo(context, video.videoId) },
              shape = RoundedCornerShape(RadarRadius.sm),
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
              )
            ) {
              Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Open in YouTube")
            }
            OutlinedButton(
              onClick = { openYouTubeChannel(context, video.channelId) },
              shape = RoundedCornerShape(RadarRadius.sm)
            ) {
              Text("Open channel")
            }
            OutlinedButton(
              onClick = { onFindSimilar(video) },
              shape = RoundedCornerShape(RadarRadius.sm)
            ) {
              Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Find similar")
            }
            FilledTonalButton(
              onClick = { onSaveToggle(video) },
              shape = RoundedCornerShape(RadarRadius.sm)
            ) {
              Icon(if (video.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(if (video.isSaved) "Saved" else "Save")
            }
            FilledTonalButton(
              onClick = { onWatchlistToggle(video) },
              shape = RoundedCornerShape(RadarRadius.sm)
            ) {
              Icon(
                Icons.Default.Visibility,
                contentDescription = null,
                tint = if (isWatchlisted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp)
              )
              Spacer(Modifier.width(4.dp))
              Text(if (isWatchlisted) "Watchlisted" else "Watchlist")
            }
          }
        }
      }

      // 4. Detailed Channel & Baseline Metrics
      RadarCard {
        Column(modifier = Modifier.padding(RadarSpacing.md), verticalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
          RadarSectionLabel(text = "Baseline & Metadata")
          StatRow("Comments", OutlierCalculator.formatCompactNumber(video.comments))
          StatRow("Published", if (video.publishedAt.length >= 10) video.publishedAt.substring(0, 10) else video.publishedAt)
          StatRow("Subscribers", OutlierCalculator.formatSubscribers(video.subscriberCount, video.hiddenSubscriberCount))
          StatRow("Channel trimmed mean", OutlierCalculator.formatCompactNumber(video.channelTrimmedMeanViews))
          StatRow("Channel P90", OutlierCalculator.formatCompactNumber(video.channelP90Views))
          StatRow("Outlier score", score.toString())
          StatRow("Short verification", video.shortStatus.name.lowercase().replace('_', ' '))
          if (video.tags.isNotEmpty()) {
            HorizontalDivider(color = radar.borderSubtle.copy(alpha = 0.6f))
            Text(
              text = "Tags: ${video.tags.take(12).joinToString(", ")}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      // 5. Real Velocity & Area Line Chart
      VelocityCard(velocity = velocity, snapshots = snapshots)
      ViewsChartCard(snapshots = snapshots)

      // 6. Embedded AI Analysis
      AiAnalysisCard(
        video = video,
        aiUiState = aiUiState,
        aiLanguage = aiLanguage,
        onAnalyze = { force -> onAnalyzeAi(video, force) }
      )

      // 7. Create Content Pack
      RadarCard {
        Column(modifier = Modifier.padding(RadarSpacing.md), verticalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(RadarSpacing.xs))
              Text("Content Pack", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
            }
            IconButton(onClick = { onGenerateContentPack(video, true) }) {
              Icon(Icons.Default.Refresh, contentDescription = "Regenerate", tint = MaterialTheme.colorScheme.secondary)
            }
          }
          Text(
            "Ready-to-film adaptation concepts, hooks, titles, and shot list.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          when (contentPackUiState) {
            is ContentPackUiState.Idle -> {
              Button(
                onClick = { onGenerateContentPack(video, false) },
                shape = RoundedCornerShape(RadarRadius.sm),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary
                )
              ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Generate Content Pack")
              }
            }
            is ContentPackUiState.Loading -> {
              Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(RadarSpacing.xs))
                Text("Generating pack...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
            is ContentPackUiState.Error -> {
              Text(contentPackUiState.message, style = MaterialTheme.typography.bodySmall, color = radar.danger)
              Button(
                onClick = { onGenerateContentPack(video, true) },
                shape = RoundedCornerShape(RadarRadius.sm),
                colors = ButtonDefaults.buttonColors(containerColor = radar.danger, contentColor = Color.White)
              ) {
                Text("Try again")
              }
            }
            is ContentPackUiState.Success -> {
              val pack = contentPackUiState.pack
              if (pack.filmableConcepts.isNotEmpty()) {
                Text("Concepts", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                pack.filmableConcepts.forEachIndexed { i, c -> Text("${i + 1}. $c", style = MaterialTheme.typography.bodySmall) }
              }
              if (pack.titleIdeas.isNotEmpty()) {
                Text("Titles", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                pack.titleIdeas.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
              }
              if (pack.hookIdeas.isNotEmpty()) {
                Text("Hooks", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                pack.hookIdeas.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
              }
              if (pack.shotList.isNotEmpty()) {
                Text("Shot list", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                pack.shotList.forEachIndexed { i, s -> Text("${i + 1}. ${s.shot} — ${s.visual} / ${s.audio}", style = MaterialTheme.typography.bodySmall) }
              }
              if (pack.bRollIdeas.isNotEmpty()) {
                Text("B-roll", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                pack.bRollIdeas.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
              }
              if (pack.postingTime.isNotBlank()) {
                Text("Posting: ${pack.postingTime}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
              }
              if (pack.hashtags.isNotEmpty()) {
                Text("Tags: ${pack.hashtags.joinToString(" ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              val packText = buildString {
                appendLine("Content Pack: ${video.title}")
                if (pack.filmableConcepts.isNotEmpty()) { appendLine("\nConcepts:"); pack.filmableConcepts.forEach { appendLine("- $it") } }
                if (pack.titleIdeas.isNotEmpty()) { appendLine("\nTitles:"); pack.titleIdeas.forEach { appendLine("- $it") } }
                if (pack.hookIdeas.isNotEmpty()) { appendLine("\nHooks:"); pack.hookIdeas.forEach { appendLine("- $it") } }
                if (pack.shotList.isNotEmpty()) { appendLine("\nShot list:"); pack.shotList.forEachIndexed { i, s -> appendLine("${i + 1}. ${s.shot} — ${s.visual} / ${s.audio}") } }
                if (pack.bRollIdeas.isNotEmpty()) { appendLine("\nB-roll:"); pack.bRollIdeas.forEach { appendLine("- $it") } }
                if (pack.postingTime.isNotBlank()) appendLine("\nPosting: ${pack.postingTime}")
              }
              Row(horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
                OutlinedButton(onClick = { copyText(context, "Content Pack", packText) }, shape = RoundedCornerShape(RadarRadius.sm)) {
                  Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Copy", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(onClick = { shareText(context, "Outlier Content Pack", packText) }, shape = RoundedCornerShape(RadarRadius.sm)) {
                  Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Share", style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }
      }

      // 8. Watch Channel Card
      WatchedChannelCard(
        video = video,
        isWatched = isChannelWatched,
        onFollow = {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingFollow = true
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
          } else {
            onFollowChannel(video)
          }
        },
        onUnfollow = { onUnfollowChannel(video.channelId) }
      )
    }
  }
}

@Composable
private fun StatRow(label: String, value: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, style = MaterialTheme.typography.bodySmall.tabular().copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
  }
}

@Composable
private fun AiAnalysisCard(
  video: OutlierVideo,
  aiUiState: AiUiState,
  aiLanguage: String,
  onAnalyze: (Boolean) -> Unit
) {
  val context = LocalContext.current
  val radar = MaterialTheme.radarColors

  RadarCard {
    Column(modifier = Modifier.padding(RadarSpacing.md), verticalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(RadarSpacing.xs))
          Text("AI Breakdown", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
        }
        IconButton(onClick = { onAnalyze(true) }) {
          Icon(Icons.Default.Refresh, contentDescription = "Regenerate", tint = MaterialTheme.colorScheme.secondary)
        }
      }
      Text(
        "Language: $aiLanguage · metadata + thumbnail signals",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      when (aiUiState) {
        is AiUiState.Idle, is AiUiState.Loading -> {
          Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(RadarSpacing.xs))
            Text("Analyzing video signals...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
        is AiUiState.Error -> {
          Text(aiUiState.message, style = MaterialTheme.typography.bodySmall, color = radar.danger)
          Button(
            onClick = { onAnalyze(true) },
            shape = RoundedCornerShape(RadarRadius.sm),
            colors = ButtonDefaults.buttonColors(containerColor = radar.danger, contentColor = Color.White)
          ) {
            Text("Try again")
          }
        }
        is AiUiState.Success -> {
          val text = buildAnalysisText(video, aiUiState.analysis)
          AnalysisTextBlocks(aiUiState.analysis)
          Row(horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
            OutlinedButton(onClick = { copyText(context, "AI Analysis", text) }, shape = RoundedCornerShape(RadarRadius.sm)) {
              Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(Modifier.width(4.dp))
              Text("Copy all", style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(onClick = { shareText(context, "Outlier AI Analysis", text) }, shape = RoundedCornerShape(RadarRadius.sm)) {
              Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(Modifier.width(4.dp))
              Text("Share", style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AnalysisTextBlocks(a: AiAnalysis) {
  if (a.thumbnailAnalysis.isNotBlank()) SectionText("Thumbnail", a.thumbnailAnalysis)
  if (a.whyViral.isNotEmpty()) SectionList("Why viral", a.whyViral)
  if (a.targetAudience.isNotBlank()) SectionText("Target audience", a.targetAudience)
  if (a.replicabilityScore > 0 || a.replicabilityReason.isNotBlank()) {
    SectionText("Replicability", "Score ${a.replicabilityScore}/10${if (a.replicabilityReason.isNotBlank()) " — ${a.replicabilityReason}" else ""}")
  }
  if (a.hookIdeas.isNotEmpty()) SectionList("Hook ideas", a.hookIdeas)
  if (a.titleIdeas.isNotEmpty()) SectionList("Title ideas", a.titleIdeas)
  val outline = a.scriptOutline
  if (outline.hook0to3s.isNotBlank() || outline.body.isNotBlank() || outline.payoffLoop.isNotBlank()) {
    SectionText("Script outline", "Hook (0–3s): ${outline.hook0to3s}\nBody: ${outline.body}\nPayoff/Loop: ${outline.payoffLoop}")
  }
  if (a.contentIdea.isNotBlank()) SectionText("Content idea", a.contentIdea)
  if (a.bestPostingTip.isNotBlank()) SectionText("Best posting tip", a.bestPostingTip)
}

@Composable
private fun SectionText(title: String, body: String) {
  if (body.isBlank()) return
  Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
  Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
}

@Composable
private fun SectionList(title: String, items: List<String>) {
  if (items.isEmpty()) return
  Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
  items.forEachIndexed { i, s -> Text("${i + 1}. $s", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface) }
}

private fun buildAnalysisText(video: OutlierVideo, a: AiAnalysis): String = buildString {
  appendLine("Outlier Breakdown: ${video.title}")
  appendLine("Channel: ${video.channelTitle} (${OutlierCalculator.formatMultiplier(video.outlierMultiplier)}x)")
  if (a.thumbnailAnalysis.isNotBlank()) { appendLine("\nThumbnail Analysis:"); appendLine(a.thumbnailAnalysis) }
  if (a.whyViral.isNotEmpty()) { appendLine("\nWhy Viral:"); a.whyViral.forEach { appendLine("- $it") } }
  if (a.targetAudience.isNotBlank()) { appendLine("\nTarget Audience:"); appendLine(a.targetAudience) }
  if (a.replicabilityScore > 0 || a.replicabilityReason.isNotBlank()) {
    appendLine("\nReplicability: ${a.replicabilityScore}/10")
    if (a.replicabilityReason.isNotBlank()) appendLine(a.replicabilityReason)
  }
  if (a.hookIdeas.isNotEmpty()) { appendLine("\nHook Ideas:"); a.hookIdeas.forEach { appendLine("- $it") } }
  if (a.titleIdeas.isNotEmpty()) { appendLine("\nTitle Ideas:"); a.titleIdeas.forEach { appendLine("- $it") } }
  appendLine("\nScript Outline:")
  appendLine("Hook (0-3s): ${a.scriptOutline.hook0to3s}")
  appendLine("Body: ${a.scriptOutline.body}")
  appendLine("Payoff/Loop: ${a.scriptOutline.payoffLoop}")
  if (a.contentIdea.isNotBlank()) { appendLine("\nContent Idea:"); appendLine(a.contentIdea) }
  if (a.bestPostingTip.isNotBlank()) { appendLine("\nBest Posting Tip:"); appendLine(a.bestPostingTip) }
}.trim()

private fun copyText(context: Context, label: String, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
  Toast.makeText(context, "Copied $label", Toast.LENGTH_SHORT).show()
}

private fun shareText(context: Context, subject: String, text: String) {
  val intent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, subject)
    putExtra(Intent.EXTRA_TEXT, text)
  }
  context.startActivity(Intent.createChooser(intent, "Share as text"))
}

private fun openYouTubeVideo(context: Context, videoId: String) {
  val appUri = Uri.parse("vnd.youtube:$videoId")
  val webUri = Uri.parse("https://www.youtube.com/shorts/$videoId")
  try {
    val appIntent = Intent(Intent.ACTION_VIEW, appUri).apply { setPackage("com.google.android.youtube") }
    context.startActivity(appIntent)
  } catch (_: Exception) {
    try {
      context.startActivity(Intent(Intent.ACTION_VIEW, appUri))
    } catch (_: Exception) {
      try {
        context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
      } catch (_: Exception) {
        Toast.makeText(context, "Unable to open YouTube link", Toast.LENGTH_SHORT).show()
      }
    }
  }
}

private fun openYouTubeChannel(context: Context, channelId: String) {
  val webUri = Uri.parse("https://www.youtube.com/channel/$channelId")
  val appUri = Uri.parse("vnd.youtube://channel/$channelId")
  try {
    context.startActivity(Intent(Intent.ACTION_VIEW, appUri).apply { setPackage("com.google.android.youtube") })
  } catch (_: Exception) {
    try {
      context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
    } catch (_: Exception) {
      Toast.makeText(context, "Unable to open channel", Toast.LENGTH_SHORT).show()
    }
  }
}

@Composable
private fun VelocityCard(velocity: VelocityState, snapshots: List<ViewSnapshotEntity>) {
  val radar = MaterialTheme.radarColors
  val (fg, bg) = when (velocity.trend) {
    VelocityTrend.RISING -> radar.positive to radar.positiveContainer
    VelocityTrend.PEAKED -> radar.warning to radar.warningContainer
    VelocityTrend.SLOW -> radar.neutral to radar.neutralContainer
  }
  val cleanLabel = remember(velocity.label) { velocity.label.replace("🔥", "").replace("⚡", "").trim() }

  RadarCard {
    Column(modifier = Modifier.padding(RadarSpacing.md), verticalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Velocity & Momentum", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
        RadarStatusPill(text = cleanLabel, contentColor = fg, containerColor = bg)
      }
      Text(
        "Views gained (24h): ${OutlierCalculator.formatCompactNumber(velocity.viewsGained24h)}",
        style = MaterialTheme.typography.bodyMedium.tabular(),
        color = MaterialTheme.colorScheme.onSurface
      )
      val accelText = when {
        snapshots.size < 2 -> "Acceleration: collecting snapshot baseline"
        velocity.accelerationPerHour > 20 -> "Acceleration: rising growth rate"
        velocity.accelerationPerHour < -20 -> "Acceleration: slowing down"
        else -> "Acceleration: steady pace"
      }
      Text(accelText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(
        "Latest: ${OutlierCalculator.formatCompactNumber(velocity.latestViews)} views · ${OutlierCalculator.formatCompactNumber(velocity.latestLikes)} likes · ${OutlierCalculator.formatCompactNumber(velocity.latestComments)} comments",
        style = MaterialTheme.typography.labelSmall.tabular(),
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      if (snapshots.isEmpty()) {
        Text(
          "Snapshots are sampled every 6 hours while watchlisted or saved.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
private fun ViewsChartCard(snapshots: List<ViewSnapshotEntity>) {
  RadarCard {
    Column(modifier = Modifier.padding(RadarSpacing.md)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Views Over Time", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
        if (snapshots.size >= 2) {
          Text(
            "${snapshots.size} snapshots",
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
      Spacer(Modifier.height(RadarSpacing.sm))
      if (snapshots.size < 2) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(RadarRadius.sm))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
          contentAlignment = Alignment.Center
        ) {
          Text(
            "At least 2 snapshots are needed to plot growth.\nWatchlist or save this Short to track over time.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      } else {
        val sorted = remember(snapshots) { snapshots.sortedBy { it.timestamp } }
        val minViews = remember(sorted) { sorted.minOf { it.views } }
        val maxViews = remember(sorted) { sorted.maxOf { it.views } }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            "Min ${OutlierCalculator.formatCompactNumber(minViews)}",
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            "Peak ${OutlierCalculator.formatCompactNumber(maxViews)}",
            style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary
          )
        }
        Spacer(Modifier.height(4.dp))
        ViewsLineChart(
          snapshots = sorted,
          modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
        )
        val df = remember { SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()) }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(
            df.format(Date(sorted.first().timestamp)),
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            df.format(Date(sorted.last().timestamp)),
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}

@Composable
private fun ViewsLineChart(snapshots: List<ViewSnapshotEntity>, modifier: Modifier = Modifier) {
  val radar = MaterialTheme.radarColors
  val lineColor = radar.chartLine
  val pointColor = radar.chartPoint
  val areaTop = radar.chartAreaTop
  val areaBottom = radar.chartAreaBottom
  val gridColor = radar.borderSubtle.copy(alpha = 0.55f)

  Canvas(modifier = modifier) {
    if (snapshots.size < 2) return@Canvas
    val minT = snapshots.minOf { it.timestamp }.toFloat()
    val maxT = snapshots.maxOf { it.timestamp }.toFloat().coerceAtLeast(minT + 1f)
    val minV = snapshots.minOf { it.views }.toFloat()
    val maxV = snapshots.maxOf { it.views }.toFloat().coerceAtLeast(minV + 1f)
    val leftPad = 10f
    val rightPad = 10f
    val topPad = 12f
    val bottomPad = 12f
    val w = size.width - leftPad - rightPad
    val h = size.height - topPad - bottomPad

    fun xFor(t: Long): Float = leftPad + ((t.toFloat() - minT) / (maxT - minT)) * w
    fun yFor(v: Long): Float = topPad + h - ((v.toFloat() - minV) / (maxV - minV)) * h

    for (i in 0..3) {
      val y = topPad + (h / 3f) * i
      drawLine(color = gridColor, start = Offset(leftPad, y), end = Offset(leftPad + w, y), strokeWidth = 1.5f)
    }

    val linePath = Path()
    val areaPath = Path()
    snapshots.forEachIndexed { index, s ->
      val x = xFor(s.timestamp)
      val y = yFor(s.views)
      if (index == 0) {
        linePath.moveTo(x, y)
        areaPath.moveTo(x, topPad + h)
        areaPath.lineTo(x, y)
      } else {
        linePath.lineTo(x, y)
        areaPath.lineTo(x, y)
      }
    }
    areaPath.lineTo(xFor(snapshots.last().timestamp), topPad + h)
    areaPath.close()

    drawPath(
      path = areaPath,
      brush = Brush.verticalGradient(colors = listOf(areaTop, areaBottom), startY = topPad, endY = topPad + h)
    )
    drawPath(
      path = linePath,
      color = lineColor,
      style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    snapshots.forEach { s ->
      val pt = Offset(xFor(s.timestamp), yFor(s.views))
      drawCircle(color = pointColor, radius = 6f, center = pt)
    }
  }
}

@Composable
private fun WatchedChannelCard(
  video: OutlierVideo,
  isWatched: Boolean,
  onFollow: () -> Unit,
  onUnfollow: () -> Unit
) {
  RadarCard {
    Column(modifier = Modifier.padding(RadarSpacing.md), verticalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
      Text("Channel Alerts", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
      Text(
        "Follow this channel for daily checks. Receive a local alert whenever a new Short exceeds 10x the channel median.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      if (isWatched) {
        FilledTonalButton(onClick = onUnfollow, shape = RoundedCornerShape(RadarRadius.sm)) {
          Icon(Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Following ${video.channelTitle} (Unfollow)")
        }
      } else {
        Button(
          onClick = onFollow,
          shape = RoundedCornerShape(RadarRadius.sm),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
          )
        ) {
          Icon(Icons.Default.NotificationsNone, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Follow ${video.channelTitle}")
        }
      }
    }
  }
}
