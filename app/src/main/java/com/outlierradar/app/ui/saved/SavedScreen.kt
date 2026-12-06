package com.outlierradar.app.ui.saved

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.outlierradar.app.data.repository.SavedRepository
import com.outlierradar.app.domain.OutlierCalculator
import com.outlierradar.app.domain.OutlierVideo
import com.outlierradar.app.ui.components.OutlierCard
import com.outlierradar.app.ui.components.RadarEmptyState
import com.outlierradar.app.ui.components.RadarMetricTile
import com.outlierradar.app.ui.components.RadarScreenHeader
import com.outlierradar.app.ui.theme.LocalAppStrings
import com.outlierradar.app.ui.theme.RadarRadius
import com.outlierradar.app.ui.theme.RadarSpacing
import com.outlierradar.app.ui.theme.radarColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private enum class SavedSort(val label: String) {
  SAVED_NEWEST("Saved newest"),
  SAVED_OLDEST("Saved oldest"),
  SCORE("Score"),
  MULTIPLIER("Multiplier"),
  VIEWS("Views"),
  NEWEST_UPLOAD("Newest upload"),
  LOWEST_SUBS("Lowest subs")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SavedScreen(
  savedList: List<OutlierVideo>,
  themeMode: String = "DARK",
  onThemeModeChange: (String) -> Unit = {},
  onRemove: (String) -> Unit,
  onUpdateFolder: (String, String) -> Unit = { _, _ -> },
  onUpdateTags: (String, List<String>) -> Unit = { _, _ -> },
  onAiClick: (OutlierVideo) -> Unit,
  onCardClick: (OutlierVideo) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val appStrings = LocalAppStrings.current
  val radar = MaterialTheme.radarColors
  val coroutineScope = rememberCoroutineScope()

  var searchQuery by remember { mutableStateOf("") }
  var selectedFolder by remember { mutableStateOf("All") }
  var selectedSort by remember { mutableStateOf(SavedSort.SAVED_NEWEST) }
  var folderEditFor by remember { mutableStateOf<OutlierVideo?>(null) }
  var tagEditFor by remember { mutableStateOf<OutlierVideo?>(null) }

  val presetFolders = listOf("Ideas to shoot", "Done")
  val availableFolders = remember(savedList) {
    (presetFolders + savedList.map { it.savedFolder.ifBlank { "Ideas to shoot" } })
      .filter { it.isNotBlank() }
      .distinct()
  }

  val filteredList = remember(savedList, searchQuery, selectedFolder, selectedSort) {
    val q = searchQuery.trim()
    var list = savedList
    if (selectedFolder != "All") {
      list = list.filter { it.savedFolder.equals(selectedFolder, ignoreCase = true) }
    }
    if (q.isNotBlank()) {
      list = list.filter { v ->
        v.title.contains(q, true) ||
          v.channelTitle.contains(q, true) ||
          v.tags.any { it.contains(q, true) } ||
          v.savedFolder.contains(q, true) ||
          v.savedUserTags.any { it.contains(q, true) }
      }
    }
    when (selectedSort) {
      SavedSort.SAVED_NEWEST -> list.sortedByDescending { it.savedAt }
      SavedSort.SAVED_OLDEST -> list.sortedBy { it.savedAt }
      SavedSort.SCORE -> list.sortedByDescending { OutlierCalculator.calculateOutlierScore(it) }
      SavedSort.MULTIPLIER -> list.sortedByDescending { it.outlierMultiplier }
      SavedSort.VIEWS -> list.sortedByDescending { it.views }
      SavedSort.NEWEST_UPLOAD -> list.sortedByDescending { it.publishedAt }
      SavedSort.LOWEST_SUBS -> list.sortedBy { it.subscriberCount }
    }
  }

  val createDocumentLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("text/csv")
  ) { uri: Uri? ->
    if (uri != null) {
      coroutineScope.launch {
        try {
          val csvBytes = withContext(Dispatchers.Default) {
            SavedRepository.generateSavedCsvBytesWithBom(filteredList)
          }
          withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
              out.write(csvBytes)
              out.flush()
            }
          }
          Toast.makeText(context, "CSV exported successfully", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
          Toast.makeText(context, "CSV export failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
      }
    }
  }

  fun shareCsvViaFileProvider() {
    if (filteredList.isEmpty()) {
      Toast.makeText(context, "No saved items to share", Toast.LENGTH_SHORT).show()
      return
    }
    coroutineScope.launch {
      try {
        val csvBytes = withContext(Dispatchers.Default) {
          SavedRepository.generateSavedCsvBytesWithBom(filteredList)
        }
        val fileUri = withContext(Dispatchers.IO) {
          val exportDir = File(context.cacheDir, "exports")
          if (!exportDir.exists()) exportDir.mkdirs()
          val csvFile = File(exportDir, "outlier_radar_saved.csv")
          csvFile.writeBytes(csvBytes)
          FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", csvFile)
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
          type = "text/csv"
          putExtra(Intent.EXTRA_STREAM, fileUri)
          putExtra(Intent.EXTRA_SUBJECT, "Outlier Radar - Saved Shorts CSV")
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Saved Outliers CSV"))
      } catch (e: Exception) {
        Toast.makeText(context, "Share failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
      }
    }
  }

  PullToRefreshBox(
    isRefreshing = false,
    onRefresh = { },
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
          title = appStrings.savedTitle,
          subtitle = "${filteredList.size} of ${savedList.size} saved",
          trailing = {
            IconButton(
              onClick = {
                if (filteredList.isEmpty()) Toast.makeText(context, "No saved outliers to export", Toast.LENGTH_SHORT).show()
                else createDocumentLauncher.launch("outlier_radar_saved.csv")
              },
              modifier = Modifier.testTag("export_csv_button")
            ) {
              Icon(
                Icons.Default.FileDownload,
                contentDescription = "Export CSV",
                tint = MaterialTheme.colorScheme.primary
              )
            }
            IconButton(
              onClick = { shareCsvViaFileProvider() },
              modifier = Modifier.testTag("share_csv_button")
            ) {
              Icon(
                Icons.Default.Share,
                contentDescription = "Share CSV",
                tint = MaterialTheme.colorScheme.secondary
              )
            }
            IconButton(onClick = { onThemeModeChange(if (themeMode.equals("LIGHT", true)) "DARK" else "LIGHT") }) {
              Icon(
                if (themeMode.equals("LIGHT", true)) Icons.Default.DarkMode else Icons.Default.LightMode,
                contentDescription = "Toggle theme",
                tint = MaterialTheme.colorScheme.onBackground
              )
            }
          }
        )

        if (savedList.isNotEmpty()) {
          Spacer(modifier = Modifier.height(RadarSpacing.sm))
          val avgMultiplier = filteredList.map { it.outlierMultiplier }.average().takeIf { !it.isNaN() } ?: 0.0
          val maxViews = filteredList.maxOfOrNull { it.views } ?: 0L
          val minSubs = filteredList.minOfOrNull { it.subscriberCount } ?: 0L

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)
          ) {
            RadarMetricTile(
              label = "Avg multiplier",
              value = "${OutlierCalculator.formatMultiplier(avgMultiplier)}x",
              valueColor = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f)
            )
            RadarMetricTile(
              label = "Peak views",
              value = OutlierCalculator.formatCompactNumber(maxViews),
              valueColor = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.weight(1f)
            )
            RadarMetricTile(
              label = "Smallest sub",
              value = "~${OutlierCalculator.formatCompactNumber(minSubs)}",
              valueColor = radar.positive,
              modifier = Modifier.weight(1f)
            )
          }

          Spacer(modifier = Modifier.height(RadarSpacing.sm))

          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(appStrings.savedSearchHint) },
            singleLine = true,
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear search")
                }
              }
            },
            shape = RoundedCornerShape(RadarRadius.sm),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surface,
              unfocusedContainerColor = MaterialTheme.colorScheme.surface,
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = radar.borderSubtle
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("search_saved_input")
          )

          Spacer(modifier = Modifier.height(RadarSpacing.xs))

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)
          ) {
            (listOf("All") + availableFolders).distinct().forEach { folder ->
              FilterChip(
                selected = selectedFolder.equals(folder, ignoreCase = true),
                onClick = { selectedFolder = folder },
                label = { Text(folder, style = MaterialTheme.typography.labelMedium) },
                leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(14.dp)) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
              )
            }
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)
          ) {
            SavedSort.entries.forEach { opt ->
              FilterChip(
                selected = selectedSort == opt,
                onClick = { selectedSort = opt },
                label = { Text(opt.label, style = MaterialTheme.typography.labelMedium) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
              )
            }
          }
        }
      }

      if (savedList.isEmpty()) {
        item {
          RadarEmptyState(
            icon = Icons.Default.BookmarkBorder,
            title = appStrings.savedEmptyTitle,
            subtitle = appStrings.savedEmptySubtitle,
            modifier = Modifier.padding(vertical = RadarSpacing.lg)
          )
        }
      } else if (filteredList.isEmpty()) {
        item {
          RadarEmptyState(
            icon = Icons.Default.SearchOff,
            title = "No matches in this folder or query",
            subtitle = "Try clearing the search input or switching to All folders.",
            primaryActionLabel = "Reset filters",
            onPrimaryAction = {
              searchQuery = ""
              selectedFolder = "All"
            }
          )
        }
      } else {
        items(items = filteredList, key = { it.videoId }) { video ->
          val dismissState = rememberSwipeToDismissBoxState()
          LaunchedEffect(dismissState.currentValue) {
            if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart || dismissState.currentValue == SwipeToDismissBoxValue.StartToEnd) {
              onRemove(video.videoId)
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SwipeToDismissBox(
              state = dismissState,
              modifier = Modifier.animateItem(),
              backgroundContent = {
                val bgColor by animateColorAsState(
                  targetValue = if (dismissState.targetValue == SwipeToDismissBoxValue.Settled) {
                    MaterialTheme.colorScheme.surfaceVariant
                  } else {
                    radar.danger
                  },
                  label = "swipe_bg"
                )
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(RadarRadius.md))
                    .background(bgColor)
                    .padding(horizontal = RadarSpacing.xl),
                  contentAlignment = Alignment.CenterEnd
                ) {
                  Icon(
                    Icons.Default.Delete,
                    contentDescription = "Remove saved item",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                  )
                }
              }
            ) {
              OutlierCard(
                video = video,
                onOpenClick = { vid ->
                  val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/shorts/$vid"))
                  try { context.startActivity(intent) } catch (_: Exception) {
                    Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
                  }
                },
                onSaveToggle = { onRemove(video.videoId) },
                onCopyClick = { label, content ->
                  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                  clipboard.setPrimaryClip(ClipData.newPlainText(label, content))
                  Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
                },
                onAiClick = onAiClick,
                onCardClick = onCardClick
              )
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RadarSpacing.xxs),
              horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs),
              verticalAlignment = Alignment.CenterVertically
            ) {
              FilterChip(
                selected = false,
                onClick = { folderEditFor = video },
                leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(14.dp)) },
                label = { Text(video.savedFolder.ifBlank { "Ideas to shoot" }, style = MaterialTheme.typography.labelSmall) }
              )
              FilterChip(
                selected = false,
                onClick = { tagEditFor = video },
                leadingIcon = { Icon(Icons.Default.Label, contentDescription = null, modifier = Modifier.size(14.dp)) },
                label = {
                  val tagsText = if (video.savedUserTags.isEmpty()) "Add tags" else video.savedUserTags.joinToString(", ").take(24)
                  Text(tagsText, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
              )
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(RadarSpacing.xl)) }
    }
  }

  val folderTarget = folderEditFor
  if (folderTarget != null) {
    FolderPickerDialog(
      current = folderTarget.savedFolder.ifBlank { "Ideas to shoot" },
      existing = availableFolders,
      onDismiss = { folderEditFor = null },
      onSelect = { folder ->
        onUpdateFolder(folderTarget.videoId, folder)
        folderEditFor = null
      }
    )
  }

  val tagTarget = tagEditFor
  if (tagTarget != null) {
    TagEditorDialog(
      current = tagTarget.savedUserTags,
      onDismiss = { tagEditFor = null },
      onSave = { tags ->
        onUpdateTags(tagTarget.videoId, tags)
        tagEditFor = null
      }
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FolderPickerDialog(
  current: String,
  existing: List<String>,
  onDismiss: () -> Unit,
  onSelect: (String) -> Unit
) {
  var custom by remember(current) { mutableStateOf("") }
  val options = (listOf("Ideas to shoot", "Done") + existing).distinct()
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Move to Folder", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
        androidx.compose.foundation.layout.FlowRow(
          horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          options.forEach { folder ->
            FilterChip(
              selected = folder.equals(current, true),
              onClick = { onSelect(folder) },
              label = { Text(folder, style = MaterialTheme.typography.labelMedium) }
            )
          }
        }
        OutlinedTextField(
          value = custom,
          onValueChange = { custom = it },
          label = { Text("New folder name") },
          singleLine = true,
          shape = RoundedCornerShape(RadarRadius.sm)
        )
      }
    },
    confirmButton = {
      TextButton(
        onClick = { if (custom.trim().isNotBlank()) onSelect(custom.trim()) },
        enabled = custom.trim().isNotBlank()
      ) {
        Text("Create & Set")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
  )
}

@Composable
private fun TagEditorDialog(
  current: List<String>,
  onDismiss: () -> Unit,
  onSave: (List<String>) -> Unit
) {
  var input by remember(current) { mutableStateOf(current.joinToString(", ")) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Saved Tags", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column {
        Text(
          "Separate tags with commas (e.g. hook, tutorial, remake)",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(RadarSpacing.xs))
        OutlinedTextField(
          value = input,
          onValueChange = { input = it },
          label = { Text("Tags") },
          singleLine = false,
          shape = RoundedCornerShape(RadarRadius.sm)
        )
      }
    },
    confirmButton = {
      TextButton(onClick = {
        val tags = input.split(",").map { it.trim() }.filter { it.isNotBlank() }.distinct()
        onSave(tags)
      }) { Text("Save") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
  )
}
