package com.outlierradar.app.ui.home

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.outlierradar.app.domain.DiscoveryHelpers
import com.outlierradar.app.domain.DiscoveryMode
import com.outlierradar.app.domain.FilterOptions
import com.outlierradar.app.domain.OutlierCalculator
import com.outlierradar.app.domain.PresetType
import com.outlierradar.app.domain.Presets
import com.outlierradar.app.domain.QuotaStatus
import com.outlierradar.app.domain.SearchHistoryEntry
import com.outlierradar.app.ui.components.QuotaBadge
import com.outlierradar.app.ui.components.RadarBanner
import com.outlierradar.app.ui.components.RadarBannerTone
import com.outlierradar.app.ui.components.RadarCard
import com.outlierradar.app.ui.components.RadarMetricTile
import com.outlierradar.app.ui.components.RadarScreenHeader
import com.outlierradar.app.ui.components.RadarSectionLabel
import com.outlierradar.app.ui.components.RadarStatusPill
import com.outlierradar.app.ui.theme.LocalAppStrings
import com.outlierradar.app.ui.theme.RadarRadius
import com.outlierradar.app.ui.theme.RadarSpacing
import com.outlierradar.app.ui.theme.radarColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  filters: FilterOptions,
  quotaStatus: QuotaStatus,
  isSearching: Boolean,
  progressMessage: String?,
  recentSearches: List<String>,
  searchHistory: List<SearchHistoryEntry> = emptyList(),
  expandedKeywords: List<String> = emptyList(),
  isExpandingKeywords: Boolean = false,
  themeMode: String = "DARK",
  onThemeModeChange: (String) -> Unit = {},
  onExpandKeywords: () -> Unit = {},
  onFiltersChange: (FilterOptions) -> Unit,
  onSearchClick: () -> Unit,
  onHistoryRerun: (SearchHistoryEntry) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val appStrings = LocalAppStrings.current
  val radar = MaterialTheme.radarColors

  var showAdvancedFilters by remember { mutableStateOf(false) }
  var searchInput by remember { mutableStateOf(filters.keyword) }
  var multiInput by remember { mutableStateOf(filters.multiKeywords) }
  var channelInput by remember { mutableStateOf(filters.channelInput) }

  LaunchedEffect(filters.keyword) {
    if (searchInput.trim() != filters.keyword) {
      searchInput = filters.keyword
    }
  }
  LaunchedEffect(filters.multiKeywords) {
    if (multiInput != filters.multiKeywords) multiInput = filters.multiKeywords
  }
  LaunchedEffect(filters.channelInput) {
    if (channelInput != filters.channelInput) channelInput = filters.channelInput
  }

  val nicheSuggestions = listOf("Tech", "Finance", "Motivation", "Facts", "Comedy", "Gaming", "Cooking")
  val isQuotaBlocked = !quotaStatus.hasUsableKey
  val multiKeywordCount = DiscoveryHelpers.parseKeywordList(filters.multiKeywords).size
  val canSearch = when (filters.mode) {
    DiscoveryMode.KEYWORD, DiscoveryMode.AUTO_EXPAND -> filters.keyword.isNotBlank()
    DiscoveryMode.MULTI_KEYWORD -> multiKeywordCount > 0
    DiscoveryMode.CHANNEL_SCAN -> filters.channelInput.isNotBlank()
    DiscoveryMode.SIMILAR_TO_OUTLIER -> filters.similarSeedTitle.isNotBlank()
  }

  val activePreset = remember(filters) {
    when {
      filters.maxSubs == 1_000L && filters.maxMedianViews == 2_000L && filters.minMultiplier == 100 -> PresetType.TINY_GEMS
      filters.maxSubs == 10_000L && filters.maxMedianViews == 5_000L && filters.minMultiplier == 50 -> PresetType.BALANCED
      filters.maxSubs == 100_000L && filters.minMultiplier == 20 -> PresetType.LOOSE
      else -> null
    }
  }

  val searchTextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = radar.borderSubtle
  )

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .verticalScroll(rememberScrollState())
      .padding(horizontal = RadarSpacing.md, vertical = RadarSpacing.sm),
    verticalArrangement = Arrangement.spacedBy(RadarSpacing.md)
  ) {
    // 1. Header
    RadarScreenHeader(
      title = "Outlier Radar",
      subtitle = "YouTube Shorts discovery",
      trailing = {
        IconButton(onClick = {
          onThemeModeChange(if (themeMode.equals("LIGHT", true)) "DARK" else "LIGHT")
        }) {
          Icon(
            imageVector = if (themeMode.equals("LIGHT", true)) Icons.Default.DarkMode else Icons.Default.LightMode,
            contentDescription = "Toggle theme",
            tint = MaterialTheme.colorScheme.onBackground
          )
        }
        QuotaBadge(quotaStatus = quotaStatus)
      }
    )

    // Quota Exceeded Banner
    if (isQuotaBlocked) {
      RadarBanner(
        message = "Daily API quota reached across ${quotaStatus.keyCount} key(s). Resets at ${quotaStatus.resetTimeLocal}.",
        tone = RadarBannerTone.DANGER,
        icon = Icons.Default.Warning,
        modifier = Modifier.testTag("quota_exceeded_banner")
      )
    }

    // 2. Discovery Overview Strip (real telemetry only)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)
    ) {
      RadarMetricTile(
        label = "Search calls",
        value = "${quotaStatus.searchCalls}/${quotaStatus.searchLimit}",
        valueColor = if (isQuotaBlocked) radar.danger else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f)
      )
      RadarMetricTile(
        label = "Main units",
        value = "${quotaStatus.mainUnits}/${quotaStatus.mainLimit}",
        modifier = Modifier.weight(1f)
      )
      RadarMetricTile(
        label = "Target",
        value = "${filters.minMultiplier}x+",
        subtitle = "≤${OutlierCalculator.formatCompactNumber(filters.maxSubs)} subs",
        valueColor = MaterialTheme.colorScheme.primary,
        modifier = Modifier.weight(1f)
      )
    }

    // 3. Primary Search & Mode Workspace
    RadarCard {
      Column(
        modifier = Modifier.padding(RadarSpacing.md),
        verticalArrangement = Arrangement.spacedBy(RadarSpacing.sm)
      ) {
        RadarSectionLabel(
          text = "Discovery Mode",
          trailing = filters.mode.label
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)
        ) {
          DiscoveryMode.entries.forEach { mode ->
            FilterChip(
              selected = filters.mode == mode,
              onClick = {
                onFiltersChange(
                  filters.copy(
                    mode = mode,
                    similarSeedVideoId = if (mode == DiscoveryMode.SIMILAR_TO_OUTLIER) filters.similarSeedVideoId else "",
                    similarSeedTitle = if (mode == DiscoveryMode.SIMILAR_TO_OUTLIER) filters.similarSeedTitle else "",
                    similarSeedTags = if (mode == DiscoveryMode.SIMILAR_TO_OUTLIER) filters.similarSeedTags else emptyList()
                  )
                )
              },
              label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
              ),
              modifier = Modifier.testTag("chip_mode_${mode.name}")
            )
          }
        }

        Text(
          text = filters.mode.hint,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        when (filters.mode) {
          DiscoveryMode.KEYWORD, DiscoveryMode.AUTO_EXPAND -> {
            OutlinedTextField(
              value = searchInput,
              onValueChange = {
                searchInput = it
                onFiltersChange(filters.copy(keyword = it))
              },
              label = {
                Text(
                  if (filters.mode == DiscoveryMode.AUTO_EXPAND) {
                    "Seed keyword (expands into 6 niches)"
                  } else {
                    appStrings.searchFieldLabel
                  }
                )
              },
              placeholder = { Text("Keywords...") },
              singleLine = true,
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.Search,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary
                )
              },
              trailingIcon = {
                if (searchInput.isNotEmpty()) {
                  IconButton(onClick = {
                    searchInput = ""
                    onFiltersChange(filters.copy(keyword = ""))
                  }) {
                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                  }
                }
              },
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
              keyboardActions = KeyboardActions(
                onSearch = {
                  if (canSearch && !isSearching && !isQuotaBlocked) {
                    onSearchClick()
                  }
                }
              ),
              shape = RoundedCornerShape(RadarRadius.sm),
              colors = searchTextFieldColors,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("home_search_input")
            )

            if (filters.mode == DiscoveryMode.AUTO_EXPAND) {
              OutlinedButton(
                onClick = onExpandKeywords,
                enabled = filters.keyword.isNotBlank() && !isExpandingKeywords,
                shape = RoundedCornerShape(RadarRadius.sm),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("auto_expand_button")
              ) {
                if (isExpandingKeywords) {
                  CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp
                  )
                } else {
                  Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                  )
                }
                Spacer(modifier = Modifier.width(RadarSpacing.xs))
                Text(
                  text = if (isExpandingKeywords) "Generating niche keywords..." else "Generate 6 niche keywords",
                  style = MaterialTheme.typography.labelLarge
                )
              }
            }
          }

          DiscoveryMode.MULTI_KEYWORD -> {
            OutlinedTextField(
              value = multiInput,
              onValueChange = {
                multiInput = it
                onFiltersChange(filters.copy(multiKeywords = it))
              },
              label = { Text("Keywords (comma-separated, max 5)") },
              placeholder = { Text("minecraft, cooking, facts") },
              supportingText = { Text("$multiKeywordCount/5 keywords") },
              singleLine = true,
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.Search,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary
                )
              },
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
              keyboardActions = KeyboardActions(
                onSearch = {
                  if (canSearch && !isSearching && !isQuotaBlocked) onSearchClick()
                }
              ),
              shape = RoundedCornerShape(RadarRadius.sm),
              colors = searchTextFieldColors,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("home_multi_keyword_input")
            )
          }

          DiscoveryMode.CHANNEL_SCAN -> {
            OutlinedTextField(
              value = channelInput,
              onValueChange = {
                channelInput = it
                onFiltersChange(filters.copy(channelInput = it))
              },
              label = { Text("Channel URL / @handle / UC ID") },
              placeholder = { Text("https://youtube.com/@MrBeast") },
              supportingText = { Text("Scans Shorts directly via playlist without search quota.") },
              singleLine = true,
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.Search,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary
                )
              },
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
              keyboardActions = KeyboardActions(
                onSearch = {
                  if (canSearch && !isSearching && !isQuotaBlocked) onSearchClick()
                }
              ),
              shape = RoundedCornerShape(RadarRadius.sm),
              colors = searchTextFieldColors,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("home_channel_input")
            )
          }

          DiscoveryMode.SIMILAR_TO_OUTLIER -> {
            RadarCard(
              containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
              borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
              modifier = Modifier.testTag("similar_mode_banner")
            ) {
              Column(modifier = Modifier.padding(RadarSpacing.sm)) {
                Text(
                  text = "Seed: " + filters.similarSeedTitle.ifBlank { "No Short selected yet" },
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = if (filters.similarSeedTitle.isBlank()) {
                    "Use Find Similar on any video card in Results to seed a discovery search."
                  } else {
                    "Searches using top tags and title keywords from this Short."
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }

        // Niche chips
        if (filters.mode != DiscoveryMode.CHANNEL_SCAN) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)
          ) {
            nicheSuggestions.forEach { niche ->
              FilterChip(
                selected = filters.keyword.equals(niche, ignoreCase = true),
                onClick = {
                  searchInput = niche
                  onFiltersChange(filters.copy(keyword = niche))
                },
                label = { Text(niche, style = MaterialTheme.typography.labelMedium) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.testTag("chip_niche_$niche")
              )
            }
          }
        }

        // Micro-niche ideas
        val microNiches = remember(filters.keyword, expandedKeywords) {
          if (expandedKeywords.isNotEmpty()) expandedKeywords
          else OutlierCalculator.getMicroNichesFor(filters.keyword)
        }
        Text(
          text = if (expandedKeywords.isNotEmpty()) "Expanded Micro-Niches" else "Small-Channel Micro-Niche Ideas",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.secondary
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          microNiches.forEach { subNiche ->
            SuggestionChip(
              onClick = {
                searchInput = subNiche
                val looseWithSubNiche = Presets.applyPreset(PresetType.LOOSE, filters)
                  .copy(keyword = subNiche, mode = DiscoveryMode.KEYWORD)
                onFiltersChange(looseWithSubNiche)
                if (!isQuotaBlocked && !isSearching) {
                  onSearchClick()
                }
              },
              label = { Text(subNiche, style = MaterialTheme.typography.labelSmall) }
            )
          }
        }

        // Primary CTA
        Button(
          onClick = onSearchClick,
          enabled = canSearch && !isSearching && !isQuotaBlocked,
          shape = RoundedCornerShape(RadarRadius.sm),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
          ),
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("find_outliers_button")
        ) {
          if (isSearching) {
            CircularProgressIndicator(
              color = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(20.dp),
              strokeWidth = 2.5.dp
            )
            Spacer(modifier = Modifier.width(RadarSpacing.xs))
            Text("Searching...", style = MaterialTheme.typography.labelLarge)
          } else {
            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(RadarSpacing.xs))
            Text(
              text = when (filters.mode) {
                DiscoveryMode.MULTI_KEYWORD -> "Merge $multiKeywordCount Keywords"
                DiscoveryMode.AUTO_EXPAND -> "Auto-Expand & Find Outliers"
                DiscoveryMode.CHANNEL_SCAN -> "Scan Channel Shorts"
                DiscoveryMode.SIMILAR_TO_OUTLIER -> "Find Similar Shorts"
                DiscoveryMode.KEYWORD -> appStrings.findOutliersBtn
              },
              style = MaterialTheme.typography.labelLarge
            )
          }
        }

        if (progressMessage != null) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(RadarRadius.sm))
              .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f))
              .padding(horizontal = RadarSpacing.sm, vertical = RadarSpacing.xs),
            verticalAlignment = Alignment.CenterVertically
          ) {
            CircularProgressIndicator(
              color = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(RadarSpacing.xs))
            Text(
              text = progressMessage,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer
            )
          }
        }
      }
    }

    // 4. Strategy Presets
    RadarSectionLabel(
      text = appStrings.presetStrategies,
      trailing = activePreset?.name?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "Custom"
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)
    ) {
      PresetCard(
        title = "Tiny Gems",
        subtitle = "≤1K subs · 100x",
        selected = activePreset == PresetType.TINY_GEMS,
        onClick = { onFiltersChange(Presets.applyPreset(PresetType.TINY_GEMS, filters)) },
        modifier = Modifier.weight(1f)
      )
      PresetCard(
        title = "Balanced",
        subtitle = "≤10K subs · 50x",
        selected = activePreset == PresetType.BALANCED,
        onClick = { onFiltersChange(Presets.applyPreset(PresetType.BALANCED, filters)) },
        modifier = Modifier.weight(1f)
      )
      PresetCard(
        title = "Loose",
        subtitle = "≤100K subs · 20x",
        selected = activePreset == PresetType.LOOSE,
        onClick = { onFiltersChange(Presets.applyPreset(PresetType.LOOSE, filters)) },
        modifier = Modifier.weight(1f)
      )
    }

    // 5. Advanced Filters Expandable Card
    RadarCard(
      modifier = Modifier.testTag("advanced_filters_card")
    ) {
      Column(modifier = Modifier.padding(RadarSpacing.md)) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { showAdvancedFilters = !showAdvancedFilters },
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.Tune,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(RadarSpacing.xs))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = appStrings.advancedFilters,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "≤${OutlierCalculator.formatCompactNumber(filters.maxSubs)} subs · ${filters.minMultiplier}x · ${filters.recency}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Icon(
            imageVector = if (showAdvancedFilters) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (showAdvancedFilters) "Collapse filters" else "Expand filters",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        AnimatedVisibility(visible = showAdvancedFilters) {
          Column(
            modifier = Modifier.padding(top = RadarSpacing.md),
            verticalArrangement = Arrangement.spacedBy(RadarSpacing.sm)
          ) {
            HorizontalDivider(color = radar.borderSubtle)

            Column {
              Text(
                text = "Channel Subscribers: ${OutlierCalculator.formatCompactNumber(filters.minSubs)} - ${OutlierCalculator.formatCompactNumber(filters.maxSubs)}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
              )
              RangeSlider(
                value = (filters.minSubs.toFloat() / 1000f)..(filters.maxSubs.toFloat() / 1000f),
                onValueChange = { range ->
                  onFiltersChange(
                    filters.copy(
                      minSubs = (range.start * 1000).toLong(),
                      maxSubs = (range.endInclusive * 1000).toLong()
                    )
                  )
                },
                valueRange = 0f..100f,
                steps = 19,
                colors = SliderDefaults.colors(
                  thumbColor = MaterialTheme.colorScheme.primary,
                  activeTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("slider_subscribers")
              )
            }

            FilterChipGroup(
              label = "Min Viral Views: ${OutlierCalculator.formatCompactNumber(filters.minViralViews)}",
              items = listOf(100_000L to "100K", 500_000L to "500K", 1_000_000L to "1M", 5_000_000L to "5M"),
              selectedValue = filters.minViralViews,
              onSelect = { onFiltersChange(filters.copy(minViralViews = it)) }
            )

            FilterChipGroup(
              label = "Max Channel Median Views: ${OutlierCalculator.formatCompactNumber(filters.maxMedianViews)}",
              items = listOf(1_000L to "1K", 2_000L to "2K", 5_000L to "5K", 10_000L to "10K", 20_000L to "20K", 25_000L to "25K"),
              selectedValue = filters.maxMedianViews,
              onSelect = { onFiltersChange(filters.copy(maxMedianViews = it)) }
            )

            FilterChipGroup(
              label = "Min Outlier Multiplier: ${filters.minMultiplier}x",
              items = listOf(20 to "20x", 50 to "50x", 100 to "100x", 500 to "500x"),
              selectedValue = filters.minMultiplier,
              onSelect = { onFiltersChange(filters.copy(minMultiplier = it)) }
            )

            FilterChipGroup(
              label = "Sample Shorts per Channel: ${filters.samplePerChannel}",
              items = listOf(20 to "20 Shorts", 50 to "50 Shorts"),
              selectedValue = filters.samplePerChannel,
              onSelect = { onFiltersChange(filters.copy(samplePerChannel = it)) }
            )

            FilterChipGroup(
              label = "Baseline Age (skip fresh Shorts): ${filters.minBaselineAgeHours}h",
              items = listOf(24 to "24h", 72 to "72h", 168 to "7d"),
              selectedValue = filters.minBaselineAgeHours,
              onSelect = { onFiltersChange(filters.copy(minBaselineAgeHours = it)) }
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "Uploaded Within (Recency)",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
              )
              FlowRow(horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
                listOf("7d", "30d", "90d", "6mo", "1y", "any").forEach { rec ->
                  ElevatedFilterChip(
                    selected = filters.recency.equals(rec, ignoreCase = true),
                    onClick = { onFiltersChange(filters.copy(recency = rec)) },
                    label = { Text(rec.uppercase(), style = MaterialTheme.typography.labelMedium) }
                  )
                }
              }
            }

            OutlinedTextField(
              value = filters.excludeKeywords,
              onValueChange = { onFiltersChange(filters.copy(excludeKeywords = it)) },
              label = { Text("Exclude keywords (comma-separated)") },
              placeholder = { Text("song, edit, status") },
              singleLine = true,
              shape = RoundedCornerShape(RadarRadius.sm),
              colors = searchTextFieldColors,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("exclude_keywords_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              FilterChipGroup(
                label = "Min Likes Ratio (likes / views)",
                items = listOf(0.0 to "Off", 0.01 to "1%", 0.02 to "2%", 0.05 to "5%"),
                selectedValue = filters.minLikesRatio,
                onSelect = { onFiltersChange(filters.copy(minLikesRatio = it)) }
              )
              if (filters.minLikesRatio > 0.0) {
                Text(
                  text = "Shorts with hidden likes will be skipped.",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            FilterChipGroup(
              label = "Max Viral Short Age",
              items = listOf(0 to "Any", 7 to "7d", 30 to "30d", 90 to "90d"),
              selectedValue = filters.maxViralAgeDays,
              onSelect = { onFiltersChange(filters.copy(maxViralAgeDays = it)) }
            )

            FilterChipGroup(
              label = "Replicable (small channel max subs)",
              items = listOf(0L to "Off", 10_000L to "10K", 25_000L to "25K", 50_000L to "50K", 100_000L to "100K"),
              selectedValue = filters.smallChannelMaxSubs,
              onSelect = { onFiltersChange(filters.copy(smallChannelMaxSubs = it)) }
            )

            FilterChipGroup(
              label = "Viral Short Published Within",
              items = listOf(0 to "Any", 7 to "7d", 30 to "30d", 60 to "60d", 90 to "90d"),
              selectedValue = filters.publishedWithinDays,
              onSelect = { onFiltersChange(filters.copy(publishedWithinDays = it)) }
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(RadarSpacing.sm)
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Region", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  listOf("IN", "US", "Any").forEach { reg ->
                    FilterChip(
                      selected = filters.regionCode.equals(reg, ignoreCase = true),
                      onClick = { onFiltersChange(filters.copy(regionCode = reg)) },
                      label = { Text(reg, style = MaterialTheme.typography.labelSmall) }
                    )
                  }
                }
              }

              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Language", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  listOf("Hindi", "English", "Any").forEach { lang ->
                    FilterChip(
                      selected = filters.language.equals(lang, ignoreCase = true),
                      onClick = { onFiltersChange(filters.copy(language = lang)) },
                      label = { Text(lang.take(4), style = MaterialTheme.typography.labelSmall) }
                    )
                  }
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(RadarSpacing.sm)
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Max Duration", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  listOf(60L to "60s", 180L to "180s").forEach { (dur, l) ->
                    FilterChip(
                      selected = filters.maxDurationSeconds == dur,
                      onClick = { onFiltersChange(filters.copy(maxDurationSeconds = dur)) },
                      label = { Text(l, style = MaterialTheme.typography.labelSmall) }
                    )
                  }
                }
              }

              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Pages / Search", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  listOf(1, 2, 3).forEach { pg ->
                    FilterChip(
                      selected = filters.pagesPerSearch == pg,
                      onClick = { onFiltersChange(filters.copy(pagesPerSearch = pg)) },
                      label = { Text("$pg", style = MaterialTheme.typography.labelSmall) }
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // 6. Recent Searches (single clean grouped card with dividers)
    val historyItems = if (searchHistory.isNotEmpty()) searchHistory.take(20) else emptyList()
    if (historyItems.isNotEmpty()) {
      RadarSectionLabel(
        text = appStrings.recentSearches,
        trailing = "${historyItems.size} saved"
      )
      val df = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
      RadarCard {
        Column {
          historyItems.forEachIndexed { index, entry ->
            val summary = buildString {
              append(entry.mode.label)
              append(" · ≥${OutlierCalculator.formatCompactNumber(entry.filters.minViralViews)}")
              append(" · ${entry.filters.minMultiplier}x")
              append(" · ${entry.filters.recency}")
            }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !isQuotaBlocked) { onHistoryRerun(entry) }
                .padding(horizontal = RadarSpacing.md, vertical = RadarSpacing.sm),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(RadarSpacing.sm))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = entry.displayLabel,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "$summary · ${df.format(Date(entry.timestamp))}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
              Spacer(modifier = Modifier.width(RadarSpacing.xs))
              RadarStatusPill(
                text = "Run",
                contentColor = if (isQuotaBlocked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                containerColor = if (isQuotaBlocked) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer,
                icon = Icons.Default.PlayArrow
              )
            }
            if (index < historyItems.lastIndex) {
              HorizontalDivider(
                color = radar.borderSubtle.copy(alpha = 0.5f),
                modifier = Modifier.padding(horizontal = RadarSpacing.md)
              )
            }
          }
        }
      }
    } else if (recentSearches.isNotEmpty()) {
      RadarSectionLabel(text = appStrings.recentSearches)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
        recentSearches.forEach { query ->
          SuggestionChip(
            onClick = {
              onFiltersChange(
                filters.copy(
                  mode = DiscoveryMode.KEYWORD,
                  keyword = query,
                  similarSeedVideoId = "",
                  similarSeedTitle = "",
                  similarSeedTags = emptyList()
                )
              )
              if (!isQuotaBlocked) onSearchClick()
            },
            label = { Text(query, style = MaterialTheme.typography.labelMedium) },
            icon = {
              Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                modifier = Modifier.size(14.dp)
              )
            }
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(RadarSpacing.lg))
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> FilterChipGroup(
  label: String,
  items: List<Pair<T, String>>,
  selectedValue: T,
  onSelect: (T) -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
      color = MaterialTheme.colorScheme.onSurface
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
      items.forEach { (value, text) ->
        ElevatedFilterChip(
          selected = selectedValue == value,
          onClick = { onSelect(value) },
          label = { Text(text, style = MaterialTheme.typography.labelMedium) }
        )
      }
    }
  }
}

@Composable
private fun PresetCard(
  title: String,
  subtitle: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val radar = MaterialTheme.radarColors
  Card(
    modifier = modifier
      .clip(RoundedCornerShape(RadarRadius.sm))
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(RadarRadius.sm),
    border = BorderStroke(
      width = if (selected) 1.5.dp else 1.dp,
      color = if (selected) MaterialTheme.colorScheme.primary else radar.borderSubtle
    ),
    colors = CardDefaults.cardColors(
      containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
      } else {
        MaterialTheme.colorScheme.surface
      }
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = RadarSpacing.xs, vertical = RadarSpacing.sm),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Spacer(modifier = Modifier.height(2.dp))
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
