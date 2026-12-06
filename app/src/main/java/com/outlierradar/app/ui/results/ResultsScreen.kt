package com.outlierradar.app.ui.results

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedFilterChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.outlierradar.app.data.repository.SavedRepository
import com.outlierradar.app.domain.ContentGapsUiState
import com.outlierradar.app.domain.DebugStats
import com.outlierradar.app.domain.DiscoveryMode
import com.outlierradar.app.domain.EmptyStageReason
import com.outlierradar.app.domain.NearMissVideo
import com.outlierradar.app.domain.OutlierCalculator
import com.outlierradar.app.domain.OutlierVideo
import com.outlierradar.app.domain.QuotaStatus
import com.outlierradar.app.domain.ShortStatus
import com.outlierradar.app.domain.SortOption
import com.outlierradar.app.domain.TrendReportUiState
import com.outlierradar.app.ui.components.DebugCard
import com.outlierradar.app.ui.components.OutlierCard
import com.outlierradar.app.ui.components.RadarBanner
import com.outlierradar.app.ui.components.RadarBannerTone
import com.outlierradar.app.ui.components.RadarCard
import com.outlierradar.app.ui.components.RadarEmptyState
import com.outlierradar.app.ui.components.RadarScreenHeader
import com.outlierradar.app.ui.components.RadarStatusPill
import com.outlierradar.app.ui.components.TrendReportSheet
import com.outlierradar.app.ui.theme.LocalAppStrings
import com.outlierradar.app.ui.theme.RadarRadius
import com.outlierradar.app.ui.theme.RadarSpacing
import com.outlierradar.app.ui.theme.radarColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Year

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
  outliers: List<OutlierVideo>,
  nearMisses: List<NearMissVideo> = emptyList(),
  keyword: String,
  debugStats: DebugStats,
  isLoading: Boolean,
  progressMessage: String?,
  nextPageToken: String?,
  quotaStatus: QuotaStatus = QuotaStatus(),
  velocityLabels: Map<String, String> = emptyMap(),
  themeMode: String = "DARK",
  onThemeModeChange: (String) -> Unit = {},
  onRefresh: () -> Unit = {},
  onLoadMore: () -> Unit,
  onTryMore: (String) -> Unit,
  onLoosenFilters: () -> Unit,
  onApplyEmptyStageFix: (EmptyStageReason) -> Unit = {},
  onSaveToggle: (OutlierVideo) -> Unit,
  onAiClick: (OutlierVideo) -> Unit,
  mode: DiscoveryMode = DiscoveryMode.KEYWORD,
  similarSeedTitle: String = "",
  onFindSimilar: ((OutlierVideo) -> Unit)? = null,
  onCardClick: (OutlierVideo) -> Unit = {},
  onVerifyShort: (String) -> Unit = {},
  trendReportUiState: TrendReportUiState = TrendReportUiState.Idle,
  contentGapsUiState: ContentGapsUiState = ContentGapsUiState.Idle,
  onGenerateContentGaps: (String) -> Unit = {},
  onResetContentGaps: () -> Unit = {},
  onGenerateTrendReport: (List<OutlierVideo>) -> Unit = {},
  onResetTrendReport: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val appStrings = LocalAppStrings.current
  val radar = MaterialTheme.radarColors
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  val trimmedKeyword = remember(keyword) { OutlierCalculator.trimKeyword(keyword) }

  var selectedSort by remember { mutableStateOf(SortOption.SCORE) }
  var showNonShorts by remember { mutableStateOf(false) }
  var showDisclaimer by remember { mutableStateOf(true) }
  var showTryMoreDialog by remember { mutableStateOf(false) }
  var trendSelectionMode by remember { mutableStateOf(false) }
  var selectedTrendIds by remember { mutableStateOf<Set<String>>(emptySet()) }

  val displayList by remember(outliers, selectedSort, showNonShorts) {
    derivedStateOf {
      var list = outliers
      if (!showNonShorts) {
        list = list.filter { it.shortStatus != ShortStatus.NOT_A_SHORT }
      }
      when (selectedSort) {
        SortOption.SCORE -> list.sortedByDescending { OutlierCalculator.calculateOutlierScore(it) }
        SortOption.MULTIPLIER -> list.sortedByDescending { it.outlierMultiplier }
        SortOption.VIEWS -> list.sortedByDescending { it.views }
        SortOption.NEWEST -> list.sortedByDescending { it.publishedAt }
        SortOption.LOWEST_SUBS -> list.sortedBy { it.subscriberCount }
        SortOption.VIEWS_PER_SUB -> list.sortedByDescending { it.viewsPerSub }
        SortOption.VPH -> list.sortedByDescending { it.viewsPerHour }
      }
    }
  }

  val createResultsCsvLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("text/csv")
  ) { uri: Uri? ->
    if (uri != null) {
      coroutineScope.launch {
        try {
          val csvBytes = withContext(Dispatchers.Default) {
            SavedRepository.generateCsvBytesWithBom(displayList, includeSavedColumns = false)
          }
          withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
              out.write(csvBytes)
              out.flush()
            }
          }
          Toast.makeText(context, "Results CSV exported", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
          Toast.makeText(context, "CSV export failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
      }
    }
  }

  fun shareResultsCsv() {
    if (displayList.isEmpty()) {
      Toast.makeText(context, "No results to share", Toast.LENGTH_SHORT).show()
      return
    }
    coroutineScope.launch {
      try {
        val csvBytes = withContext(Dispatchers.Default) {
          SavedRepository.generateCsvBytesWithBom(displayList, includeSavedColumns = false)
        }
        val fileUri = withContext(Dispatchers.IO) {
          val exportDir = File(context.cacheDir, "exports")
          if (!exportDir.exists()) exportDir.mkdirs()
          val csvFile = File(exportDir, "outlier_radar_results.csv")
          csvFile.writeBytes(csvBytes)
          FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", csvFile)
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
          type = "text/csv"
          putExtra(Intent.EXTRA_STREAM, fileUri)
          putExtra(Intent.EXTRA_SUBJECT, "Outlier Radar - Results CSV")
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Results CSV"))
      } catch (e: Exception) {
        Toast.makeText(context, "Share failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
      }
    }
  }

  fun copyToClipboard(label: String, content: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, content))
    coroutineScope.launch { snackbarHostState.showSnackbar("$label copied to clipboard") }
  }

  fun openShort(videoId: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/shorts/$videoId"))
    try {
      context.startActivity(intent)
    } catch (_: Exception) {
      Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
    }
  }

  PullToRefreshBox(
    isRefreshing = isLoading,
    onRefresh = {
      if (!isLoading && (debugStats.searchReturned > 0 || outliers.isNotEmpty() || nextPageToken != null || trimmedKeyword.isNotBlank())) {
        onRefresh()
      }
    },
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = RadarSpacing.md),
      verticalArrangement = Arrangement.spacedBy(RadarSpacing.sm)
    ) {
      item {
        Spacer(modifier = Modifier.height(RadarSpacing.xs))

        RadarScreenHeader(
          title = appStrings.formatResultsHeader(context, displayList.size, trimmedKeyword),
          titleModifier = Modifier.testTag("results_header_title"),
          trailing = {
            if (displayList.isNotEmpty()) {
              IconButton(
                onClick = { createResultsCsvLauncher.launch("outlier_radar_results.csv") },
                modifier = Modifier.testTag("export_results_csv_button")
              ) {
                Icon(
                  Icons.Default.FileDownload,
                  contentDescription = "Export CSV",
                  tint = MaterialTheme.colorScheme.primary
                )
              }
              IconButton(
                onClick = { shareResultsCsv() },
                modifier = Modifier.testTag("share_results_csv_button")
              ) {
                Icon(
                  Icons.Default.Share,
                  contentDescription = "Share CSV",
                  tint = MaterialTheme.colorScheme.secondary
                )
              }
            }
            IconButton(onClick = {
              onThemeModeChange(if (themeMode.equals("LIGHT", true)) "DARK" else "LIGHT")
            }) {
              Icon(
                imageVector = if (themeMode.equals("LIGHT", true)) Icons.Default.DarkMode else Icons.Default.LightMode,
                contentDescription = "Toggle theme",
                tint = MaterialTheme.colorScheme.onBackground
              )
            }
          }
        )

        if (mode != DiscoveryMode.KEYWORD) {
          Spacer(modifier = Modifier.height(RadarSpacing.xs))
          val bannerText = when (mode) {
            DiscoveryMode.MULTI_KEYWORD -> "Multi-keyword search · duplicate videos removed"
            DiscoveryMode.AUTO_EXPAND -> "Expanded search across related micro-niches"
            DiscoveryMode.CHANNEL_SCAN -> "Channel scan · Shorts compared against channel median"
            DiscoveryMode.SIMILAR_TO_OUTLIER -> "Similar to: ${similarSeedTitle.ifBlank { "selected Short" }}"
            DiscoveryMode.KEYWORD -> ""
          }
          RadarBanner(
            message = bannerText,
            tone = RadarBannerTone.INFO,
            icon = Icons.Default.Info,
            modifier = Modifier.testTag("results_mode_banner")
          )
        }

        if (displayList.isNotEmpty() || outliers.isNotEmpty()) {
          Spacer(modifier = Modifier.height(RadarSpacing.sm))

          // Compact horizontal sort strip so first result card stays visible above the fold
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)
          ) {
            Icon(
              Icons.Default.FilterList,
              contentDescription = "Sort options",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp)
            )
            SortOption.entries.forEach { option ->
              FilterChip(
                selected = selectedSort == option,
                onClick = { selectedSort = option },
                label = { Text(option.label, style = MaterialTheme.typography.labelMedium) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = appStrings.showNonShorts,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Switch(
              checked = showNonShorts,
              onCheckedChange = { showNonShorts = it },
              modifier = Modifier.testTag("toggle_show_non_shorts")
            )
          }

          AnimatedVisibility(visible = showDisclaimer) {
            RadarBanner(
              message = appStrings.resultsDisclaimer,
              tone = RadarBannerTone.INFO,
              icon = Icons.Default.Info,
              onDismiss = { showDisclaimer = false }
            )
          }
        }
      }

      if (isLoading) {
        item {
          RadarCard {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(RadarSpacing.md),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center
            ) {
              CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.5.dp
              )
              Spacer(modifier = Modifier.width(RadarSpacing.sm))
              Text(
                text = progressMessage ?: "Scanning Shorts for outliers...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
        items(3) { ShimmerOutlierCardPlaceholder() }
      }

      if (!isLoading && displayList.isEmpty()) {
        val detectedStage = OutlierCalculator.detectEmptyStage(debugStats)
        val detailMessage = if (
          detectedStage == EmptyStageReason.MEDIAN_STAGE &&
          debugStats.channelsMedianTooHigh == 0 &&
          debugStats.channelsWithTooFewShorts > 0
        ) {
          "Found small channels, but they had fewer than 5 Shorts (${debugStats.channelsWithTooFewShorts} channels skipped)."
        } else {
          detectedStage.message
        }
        item {
          RadarEmptyState(
            icon = Icons.Default.SearchOff,
            iconTint = radar.danger,
            title = detailMessage,
            titleModifier = Modifier.testTag("empty_state_stage_message"),
            subtitle = appStrings.resultsEmptySubtitle,
            primaryActionLabel = if (mode != DiscoveryMode.CHANNEL_SCAN) detectedStage.fixButtonLabel else null,
            onPrimaryAction = if (mode != DiscoveryMode.CHANNEL_SCAN) {
              { onApplyEmptyStageFix(detectedStage) }
            } else null,
            primaryActionModifier = Modifier.testTag("empty_stage_fix_button"),
            secondaryActionLabel = appStrings.loosenFiltersBtn,
            onSecondaryAction = onLoosenFilters,
            secondaryActionModifier = Modifier.testTag("loosen_filters_button")
          )
        }
      }

      if (displayList.isNotEmpty() && !isLoading) {
        item {
          RadarCard {
            Column(modifier = Modifier.padding(RadarSpacing.sm), verticalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    "Trend Report",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Text(
                    if (trendSelectionMode) "Select 5–20 outliers · ${selectedTrendIds.size} selected"
                    else "Select 5–20 outliers to extract common patterns + 5 concepts",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
                Spacer(modifier = Modifier.width(RadarSpacing.xs))
                if (!trendSelectionMode) {
                  OutlinedButton(
                    onClick = { trendSelectionMode = true; selectedTrendIds = emptySet() },
                    shape = RoundedCornerShape(RadarRadius.sm)
                  ) {
                    Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Select", style = MaterialTheme.typography.labelMedium)
                  }
                } else {
                  OutlinedButton(
                    onClick = { trendSelectionMode = false; selectedTrendIds = emptySet() },
                    shape = RoundedCornerShape(RadarRadius.sm)
                  ) {
                    Text("Cancel", style = MaterialTheme.typography.labelMedium)
                  }
                }
              }
              if (trendSelectionMode) {
                Row(horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
                  Button(
                    onClick = {
                      val selected = displayList.filter { selectedTrendIds.contains(it.videoId) }
                      if (selected.size in 5..20) onGenerateTrendReport(selected)
                      else coroutineScope.launch { snackbarHostState.showSnackbar("Select between 5 and 20 outliers") }
                    },
                    enabled = selectedTrendIds.size in 5..20 && trendReportUiState !is TrendReportUiState.Loading,
                    shape = RoundedCornerShape(RadarRadius.sm),
                    colors = ButtonDefaults.buttonColors(
                      containerColor = MaterialTheme.colorScheme.primary,
                      contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                  ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Generate Report")
                  }
                  OutlinedButton(
                    onClick = { selectedTrendIds = displayList.take(20).map { it.videoId }.toSet() },
                    shape = RoundedCornerShape(RadarRadius.sm)
                  ) {
                    Text("Select top 20")
                  }
                }
              }
            }
          }
        }
      }

      items(items = displayList, key = { it.videoId }) { video ->
        val isSelected = selectedTrendIds.contains(video.videoId)
        val velocityLabel = velocityLabels[video.videoId]
        if (trendSelectionMode) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable {
                selectedTrendIds = if (isSelected) selectedTrendIds - video.videoId
                else if (selectedTrendIds.size < 20) selectedTrendIds + video.videoId else selectedTrendIds
                if (!isSelected && selectedTrendIds.size >= 20) {
                  coroutineScope.launch { snackbarHostState.showSnackbar("Maximum 20 outliers allowed") }
                }
              },
            verticalAlignment = Alignment.Top
          ) {
            Checkbox(
              checked = isSelected,
              onCheckedChange = { checked ->
                selectedTrendIds = if (checked) {
                  if (selectedTrendIds.size < 20) selectedTrendIds + video.videoId else selectedTrendIds
                } else selectedTrendIds - video.videoId
              },
              modifier = Modifier.padding(top = 8.dp)
            )
            OutlierCard(
              video = video,
              onOpenClick = { openShort(it) },
              onSaveToggle = onSaveToggle,
              onCopyClick = { label, content -> copyToClipboard(label, content) },
              onAiClick = onAiClick,
              onFindSimilar = onFindSimilar,
              onCardClick = { },
              velocityLabel = velocityLabel,
              onVerifyVisible = onVerifyShort,
              modifier = Modifier
                .weight(1f)
                .animateItem()
            )
          }
        } else {
          OutlierCard(
            video = video,
            onOpenClick = { openShort(it) },
            onSaveToggle = onSaveToggle,
            onCopyClick = { label, content -> copyToClipboard(label, content) },
            onAiClick = onAiClick,
            onFindSimilar = onFindSimilar,
            onCardClick = onCardClick,
            velocityLabel = velocityLabel,
            onVerifyVisible = onVerifyShort,
            modifier = Modifier.animateItem()
          )
        }
      }

      if (!isLoading && displayList.size < 5 && nearMisses.isNotEmpty()) {
        item {
          NearMissesSection(
            nearMisses = nearMisses.take(10),
            defaultExpanded = displayList.isEmpty(),
            onOpenShort = { openShort(it) },
            onSaveNearMiss = { item ->
              val asOutlier = OutlierVideo(
                videoId = item.videoId, title = item.title, description = "", tags = emptyList(),
                thumbnailUrl = item.thumbnailUrl, channelId = item.channelId, channelTitle = item.channelTitle,
                subscriberCount = item.subscriberCount, hiddenSubscriberCount = item.hiddenSubscriberCount,
                views = item.views, channelMedianViews = item.medianViews ?: 1_000L,
                outlierMultiplier = item.multiplier ?: OutlierCalculator.calculateMultiplier(item.views, maxOf(1L, item.subscriberCount)),
                viewsPerSub = OutlierCalculator.calculateViewsPerSub(item.views, item.subscriberCount),
                likes = 0L, comments = 0L, durationSeconds = 60L, publishedAt = "", shortStatus = ShortStatus.UNVERIFIED
              )
              onSaveToggle(asOutlier)
            },
            onAiNearMiss = { item ->
              val asOutlier = OutlierVideo(
                videoId = item.videoId, title = item.title, description = "", tags = emptyList(),
                thumbnailUrl = item.thumbnailUrl, channelId = item.channelId, channelTitle = item.channelTitle,
                subscriberCount = item.subscriberCount, hiddenSubscriberCount = item.hiddenSubscriberCount,
                views = item.views, channelMedianViews = item.medianViews ?: 1_000L,
                outlierMultiplier = item.multiplier ?: OutlierCalculator.calculateMultiplier(item.views, maxOf(1L, item.subscriberCount)),
                viewsPerSub = OutlierCalculator.calculateViewsPerSub(item.views, item.subscriberCount),
                likes = 0L, comments = 0L, durationSeconds = 60L, publishedAt = "", shortStatus = ShortStatus.UNVERIFIED
              )
              onAiClick(asOutlier)
            }
          )
        }
      }

      if (!isLoading && displayList.isNotEmpty()) {
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = RadarSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)
          ) {
            if (!nextPageToken.isNullOrBlank()) {
              Button(
                onClick = onLoadMore,
                enabled = quotaStatus.hasUsableKey,
                shape = RoundedCornerShape(RadarRadius.sm),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                  .weight(1f)
                  .testTag("load_more_button")
              ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (quotaStatus.hasUsableKey) "Load more" else "Quota spent")
              }
            }
            OutlinedButton(
              onClick = { showTryMoreDialog = true },
              shape = RoundedCornerShape(RadarRadius.sm),
              modifier = Modifier
                .weight(1f)
                .testTag("try_more_button")
            ) {
              Text("Try more")
            }
          }
        }
      }

      if (!isLoading && trimmedKeyword.isNotBlank()) {
        item {
          RadarCard {
            Column(
              modifier = Modifier.padding(RadarSpacing.md),
              verticalArrangement = Arrangement.spacedBy(RadarSpacing.xs)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(RadarSpacing.xs))
                  Text("Content Gaps", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                }
                if (contentGapsUiState is ContentGapsUiState.Idle) {
                  OutlinedButton(
                    onClick = { onGenerateContentGaps(trimmedKeyword) },
                    shape = RoundedCornerShape(RadarRadius.sm)
                  ) {
                    Text("Detect gaps", style = MaterialTheme.typography.labelMedium)
                  }
                } else {
                  IconButton(onClick = { onGenerateContentGaps(trimmedKeyword) }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Regenerate", tint = MaterialTheme.colorScheme.secondary)
                  }
                }
              }
              when (contentGapsUiState) {
                is ContentGapsUiState.Idle -> {
                  Text(
                    "Identify underserved angles in the \"$trimmedKeyword\" niche.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
                is ContentGapsUiState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                  CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                  Spacer(Modifier.width(RadarSpacing.xs))
                  Text("Detecting gaps...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                is ContentGapsUiState.Error -> {
                  Text(contentGapsUiState.message, style = MaterialTheme.typography.bodySmall, color = radar.danger)
                }
                is ContentGapsUiState.Success -> {
                  val r = contentGapsUiState.report
                  if (r.summary.isNotBlank()) {
                    Text(r.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  r.gaps.forEach { g ->
                    Column(modifier = Modifier.padding(top = 6.dp)) {
                      Text("• ${g.topic} (${g.estimatedDemand})", style = MaterialTheme.typography.labelLarge)
                      if (g.whyGap.isNotBlank()) {
                        Text(g.whyGap, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                      }
                      if (g.suggestedIdea.isNotBlank()) {
                        Text("Idea: ${g.suggestedIdea}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      if (!isLoading && (debugStats.searchReturned > 0 || debugStats.pages > 0 || displayList.isEmpty())) {
        item {
          DebugCard(debugStats = debugStats, defaultExpanded = displayList.isEmpty() || debugStats.finalOutliers == 0)
        }
      }

      item { Spacer(modifier = Modifier.height(RadarSpacing.lg)) }
    }

    SnackbarHost(
      hostState = snackbarHostState,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = RadarSpacing.md)
    )

    if (trendReportUiState !is TrendReportUiState.Idle) {
      val selectedVideosForReport = displayList.filter { selectedTrendIds.contains(it.videoId) }
      TrendReportSheet(
        uiState = trendReportUiState,
        selectedCount = selectedVideosForReport.size,
        onRegenerate = { if (selectedVideosForReport.size in 5..20) onGenerateTrendReport(selectedVideosForReport) },
        onDismiss = { onResetTrendReport(); trendSelectionMode = false }
      )
    }

    if (showTryMoreDialog) {
      val currentYear = Year.now().value
      AlertDialog(
        onDismissRequest = { showTryMoreDialog = false },
        title = { Text("Try More Angles", style = MaterialTheme.typography.titleLarge) },
        text = {
          Column {
            Text(
              "Estimated cost: ~1–2 search calls + ~4–10 units. Channel cache is reused to preserve quota.",
              style = MaterialTheme.typography.bodySmall,
              color = radar.warning
            )
            Spacer(modifier = Modifier.height(RadarSpacing.sm))
            Text("Keyword Variants", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf("$trimmedKeyword shorts", "$trimmedKeyword viral", "$trimmedKeyword $currentYear").forEach { variant ->
                ElevatedFilterChip(
                  selected = false,
                  onClick = { showTryMoreDialog = false; onTryMore(variant) },
                  label = { Text(variant, style = MaterialTheme.typography.labelSmall) }
                )
              }
            }
            Spacer(modifier = Modifier.height(RadarSpacing.sm))
            Text("Time Slices", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf("Last 7d" to "7d", "8–30d ago" to "30d", "31–90d ago" to "90d", "91–180d ago" to "6mo").forEach { (label, slice) ->
                ElevatedFilterChip(
                  selected = false,
                  onClick = { showTryMoreDialog = false; onTryMore(slice) },
                  label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                )
              }
            }
          }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = { showTryMoreDialog = false }) { Text("Cancel") } }
      )
    }
  }
}

@Composable
private fun NearMissesSection(
  nearMisses: List<NearMissVideo>,
  defaultExpanded: Boolean,
  onOpenShort: (String) -> Unit,
  onSaveNearMiss: (NearMissVideo) -> Unit,
  onAiNearMiss: (NearMissVideo) -> Unit
) {
  var isExpanded by remember(defaultExpanded) { mutableStateOf(defaultExpanded) }
  val radar = MaterialTheme.radarColors

  RadarCard(
    modifier = Modifier.testTag("near_misses_card")
  ) {
    Column(modifier = Modifier.padding(RadarSpacing.md)) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { isExpanded = !isExpanded }
          .testTag("near_misses_header"),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          "Near misses (just outside filters) · ${nearMisses.size}",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.weight(1f))
        Icon(
          if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
          contentDescription = if (isExpanded) "Collapse" else "Expand",
          tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      AnimatedVisibility(visible = isExpanded) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = RadarSpacing.sm),
          verticalArrangement = Arrangement.spacedBy(RadarSpacing.xs)
        ) {
          HorizontalDivider(color = radar.borderSubtle)
          nearMisses.forEach { item ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(RadarRadius.sm))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                .clickable { onOpenShort(item.videoId) }
                .padding(RadarSpacing.sm)
                .testTag("near_miss_item_${item.videoId}"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(RadarSpacing.sm)
            ) {
              if (item.thumbnailUrl.isNotBlank()) {
                AsyncImage(
                  model = item.thumbnailUrl,
                  contentDescription = null,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .width(52.dp)
                    .height(78.dp)
                    .clip(RoundedCornerShape(RadarRadius.xs))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  item.title,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  "${item.channelTitle} · ${OutlierCalculator.formatCompactNumber(item.views)} views · ${OutlierCalculator.formatSubscribers(item.subscriberCount, item.hiddenSubscriberCount)} subs",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                  RadarStatusPill(
                    text = item.reasonChip,
                    contentColor = radar.danger,
                    containerColor = radar.dangerContainer
                  )
                  if (item.multiplier != null && item.multiplier > 0.0) {
                    RadarStatusPill(
                      text = "${OutlierCalculator.formatMultiplier(item.multiplier)}x",
                      contentColor = radar.warning,
                      containerColor = radar.warningContainer
                    )
                  }
                }
              }
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = { onAiNearMiss(item) }, modifier = Modifier.size(40.dp)) {
                  Icon(Icons.Default.AutoAwesome, contentDescription = "AI Breakdown", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { onSaveNearMiss(item) }, modifier = Modifier.size(40.dp)) {
                  Icon(Icons.Default.BookmarkBorder, contentDescription = "Save Near Miss", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ShimmerOutlierCardPlaceholder() {
  val radar = MaterialTheme.radarColors
  val transition = rememberInfiniteTransition(label = "shimmer")
  val translateAnim by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1000f,
    animationSpec = infiniteRepeatable(animation = tween(durationMillis = 1100, easing = LinearEasing), repeatMode = RepeatMode.Restart),
    label = "shimmer_translate"
  )
  val shimmerBrush = Brush.linearGradient(
    colors = listOf(
      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    ),
    start = Offset(translateAnim - 300f, translateAnim - 300f),
    end = Offset(translateAnim, translateAnim)
  )
  Card(
    shape = RoundedCornerShape(RadarRadius.md),
    border = BorderStroke(1.dp, radar.borderSubtle),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(RadarSpacing.md),
      horizontalArrangement = Arrangement.spacedBy(RadarSpacing.sm)
    ) {
      Box(
        modifier = Modifier
          .width(96.dp)
          .height(148.dp)
          .clip(RoundedCornerShape(RadarRadius.sm))
          .background(shimmerBrush)
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(modifier = Modifier.width(84.dp).height(22.dp).clip(RoundedCornerShape(RadarRadius.xs)).background(shimmerBrush))
        Box(modifier = Modifier.fillMaxWidth().height(18.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
        Box(modifier = Modifier.fillMaxWidth(0.75f).height(18.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
        Box(modifier = Modifier.fillMaxWidth(0.55f).height(14.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
      }
    }
  }
}
