package com.outlierradar.app.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.outlierradar.app.domain.TrendIdea
import com.outlierradar.app.domain.TrendReport
import com.outlierradar.app.domain.TrendReportUiState
import com.outlierradar.app.ui.theme.RadarRadius
import com.outlierradar.app.ui.theme.RadarSpacing
import com.outlierradar.app.ui.theme.radarColors
import com.outlierradar.app.ui.theme.tabular

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrendReportSheet(
  uiState: TrendReportUiState,
  selectedCount: Int,
  onRegenerate: () -> Unit,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val radar = MaterialTheme.radarColors

  fun copyText(label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "Copied $label", Toast.LENGTH_SHORT).show()
  }

  fun shareText(subject: String, text: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, subject)
      putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share as text"))
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = RadarSpacing.lg, vertical = RadarSpacing.xs)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(RadarRadius.sm))
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
          )
        }
        Spacer(modifier = Modifier.width(RadarSpacing.sm))
        Column {
          Text(
            "Trend Report",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            "$selectedCount selected outliers · patterns + 5 concepts",
            style = MaterialTheme.typography.bodySmall.tabular(),
            color = MaterialTheme.colorScheme.secondary
          )
        }
      }

      Spacer(modifier = Modifier.height(RadarSpacing.md))

      when (uiState) {
        is TrendReportUiState.Idle, is TrendReportUiState.Loading -> {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = RadarSpacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(RadarSpacing.sm))
            Text(
              "Synthesizing common viral patterns...",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        is TrendReportUiState.Error -> {
          RadarCard(
            containerColor = radar.dangerContainer,
            borderColor = radar.danger.copy(alpha = 0.35f)
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(RadarSpacing.md),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = radar.danger)
              Spacer(modifier = Modifier.height(RadarSpacing.xs))
              Text("Trend report failed", style = MaterialTheme.typography.titleMedium, color = radar.danger)
              Spacer(modifier = Modifier.height(4.dp))
              Text(uiState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Spacer(modifier = Modifier.height(RadarSpacing.sm))
              Button(
                onClick = onRegenerate,
                shape = RoundedCornerShape(RadarRadius.sm),
                colors = ButtonDefaults.buttonColors(containerColor = radar.danger, contentColor = Color.White)
              ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Try again")
              }
            }
          }
        }

        is TrendReportUiState.Success -> {
          val report = uiState.report
          if (uiState.isCached) {
            RadarStatusPill(
              text = "Loaded from cache",
              contentColor = radar.positive,
              containerColor = radar.positiveContainer
            )
            Spacer(modifier = Modifier.height(RadarSpacing.sm))
          }

          Section("Title Formulas", report.patterns.titleFormulas)
          Section("Topics", report.patterns.topics)
          Section("Hook Styles", report.patterns.hookStyles)
          Section("Durations", report.patterns.durations)

          Spacer(modifier = Modifier.height(RadarSpacing.xs))
          Text(
            "5 Ready-to-shoot Ideas",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
          )
          Spacer(modifier = Modifier.height(RadarSpacing.xs))
          report.ideas.forEachIndexed { idx, idea ->
            IdeaCard(idx + 1, idea)
          }

          val fullText = buildTrendReportText(report)
          Spacer(modifier = Modifier.height(RadarSpacing.md))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
            OutlinedButton(
              onClick = { copyText("Trend Report", fullText) },
              shape = RoundedCornerShape(RadarRadius.sm),
              modifier = Modifier.weight(1f)
            ) {
              Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Copy all", style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
              onClick = { shareText("Trend Report", fullText) },
              shape = RoundedCornerShape(RadarRadius.sm),
              modifier = Modifier.weight(1f)
            ) {
              Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Share", style = MaterialTheme.typography.labelMedium)
            }
            Button(
              onClick = onDismiss,
              shape = RoundedCornerShape(RadarRadius.sm),
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
              ),
              modifier = Modifier.weight(1f)
            ) {
              Text("Done", style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(RadarSpacing.xl))
    }
  }
}

@Composable
private fun Section(title: String, items: List<String>) {
  if (items.isEmpty()) return
  val radar = MaterialTheme.radarColors
  Text(
    title,
    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
    color = MaterialTheme.colorScheme.secondary
  )
  Spacer(modifier = Modifier.height(4.dp))
  items.forEach { item ->
    Card(
      shape = RoundedCornerShape(RadarRadius.sm),
      border = BorderStroke(1.dp, radar.borderSubtle.copy(alpha = 0.6f)),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
      elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 3.dp)
    ) {
      Text(
        item,
        modifier = Modifier.padding(RadarSpacing.sm),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
    }
  }
  Spacer(modifier = Modifier.height(RadarSpacing.xs))
}

@Composable
private fun IdeaCard(index: Int, idea: TrendIdea) {
  val radar = MaterialTheme.radarColors
  Card(
    shape = RoundedCornerShape(RadarRadius.sm),
    border = BorderStroke(1.dp, radar.borderSubtle.copy(alpha = 0.7f)),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp)
  ) {
    Column(modifier = Modifier.padding(RadarSpacing.sm), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        "$index. ${idea.title}",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface
      )
      if (idea.hook.isNotBlank()) {
        Text("Hook: ${idea.hook}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
      }
      if (idea.concept.isNotBlank()) {
        Text("Concept: ${idea.concept}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
      }
      if (idea.whyItCanWork.isNotBlank()) {
        Text("Why it works: ${idea.whyItCanWork}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

fun buildTrendReportText(report: TrendReport): String = buildString {
  appendLine("Trend Report (common patterns + 5 ready-to-shoot ideas)")
  fun section(name: String, items: List<String>) {
    if (items.isEmpty()) return@section
    appendLine("\n$name:")
    items.forEach { appendLine("- $it") }
  }
  section("Title Formulas", report.patterns.titleFormulas)
  section("Topics", report.patterns.topics)
  section("Hook Styles", report.patterns.hookStyles)
  section("Durations", report.patterns.durations)
  if (report.ideas.isNotEmpty()) {
    appendLine("\n5 Ready-to-shoot Ideas:")
    report.ideas.forEachIndexed { i, idea ->
      appendLine("\n${i + 1}. ${idea.title}")
      if (idea.hook.isNotBlank()) appendLine("Hook: ${idea.hook}")
      if (idea.concept.isNotBlank()) appendLine("Concept: ${idea.concept}")
      if (idea.whyItCanWork.isNotBlank()) appendLine("Why it can work: ${idea.whyItCanWork}")
    }
  }
}.trim()
