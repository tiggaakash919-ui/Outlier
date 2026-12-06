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
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.outlierradar.app.domain.AiAnalysis
import com.outlierradar.app.domain.AiUiState
import com.outlierradar.app.domain.OutlierCalculator
import com.outlierradar.app.domain.OutlierVideo
import com.outlierradar.app.ui.theme.RadarRadius
import com.outlierradar.app.ui.theme.RadarSpacing
import com.outlierradar.app.ui.theme.radarColors
import com.outlierradar.app.ui.theme.tabular

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiBottomSheet(
  video: OutlierVideo,
  aiUiState: AiUiState,
  aiLanguage: String,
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

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    modifier = Modifier.testTag("ai_modal_bottom_sheet")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = RadarSpacing.lg, vertical = RadarSpacing.xs)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(RoundedCornerShape(RadarRadius.sm))
              .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(RadarSpacing.sm))
          Column {
            Text(
              text = "AI Growth Breakdown",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "$aiLanguage · ${OutlierCalculator.formatMultiplier(video.outlierMultiplier)}x outlier",
              style = MaterialTheme.typography.bodySmall.tabular(),
              color = MaterialTheme.colorScheme.secondary
            )
          }
        }

        OutlinedButton(
          onClick = onRegenerate,
          enabled = aiUiState !is AiUiState.Loading,
          shape = RoundedCornerShape(RadarRadius.sm),
          modifier = Modifier.testTag("ai_regenerate_button")
        ) {
          Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Regenerate",
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("Refresh", style = MaterialTheme.typography.labelMedium)
        }
      }

      Spacer(modifier = Modifier.height(RadarSpacing.sm))

      RadarCard(
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
      ) {
        Column(modifier = Modifier.padding(RadarSpacing.sm)) {
          Text(
            text = video.title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "${video.channelTitle} (~${OutlierCalculator.formatCompactNumber(video.subscriberCount)} subs) · ${OutlierCalculator.formatCompactNumber(video.views)} views vs ${OutlierCalculator.formatCompactNumber(video.channelMedianViews)} median",
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Spacer(modifier = Modifier.height(RadarSpacing.md))

      when (aiUiState) {
        is AiUiState.Idle, is AiUiState.Loading -> {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = RadarSpacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            CircularProgressIndicator(
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(36.dp),
              strokeWidth = 3.dp
            )
            Spacer(modifier = Modifier.height(RadarSpacing.sm))
            Text(
              text = "Analyzing outlier signals...",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        is AiUiState.Error -> {
          RadarCard(
            containerColor = radar.dangerContainer,
            borderColor = radar.danger.copy(alpha = 0.35f),
            modifier = Modifier.testTag("ai_error_card")
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(RadarSpacing.md),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = radar.danger,
                modifier = Modifier.size(28.dp)
              )
              Spacer(modifier = Modifier.height(RadarSpacing.xs))
              Text(
                text = "Analysis failed",
                style = MaterialTheme.typography.titleMedium,
                color = radar.danger
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = aiUiState.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Spacer(modifier = Modifier.height(RadarSpacing.sm))
              Button(
                onClick = onRegenerate,
                colors = ButtonDefaults.buttonColors(
                  containerColor = radar.danger,
                  contentColor = Color.White
                ),
                shape = RoundedCornerShape(RadarRadius.sm)
              ) {
                Text("Try again")
              }
            }
          }
        }

        is AiUiState.Success -> {
          val analysis: AiAnalysis = aiUiState.analysis

          if (aiUiState.isCached) {
            RadarStatusPill(
              text = "Loaded from cache (0 tokens)",
              contentColor = radar.positive,
              containerColor = radar.positiveContainer
            )
            Spacer(modifier = Modifier.height(RadarSpacing.sm))
          }

          if (analysis.thumbnailAnalysis.isNotBlank()) {
            AiSectionHeader(title = "Thumbnail Analysis", color = MaterialTheme.colorScheme.secondary)
            AiCopyableItemCard(
              text = analysis.thumbnailAnalysis,
              rawCopyText = analysis.thumbnailAnalysis,
              label = "Thumbnail Analysis",
              onCopy = ::copyText
            )
            Spacer(modifier = Modifier.height(RadarSpacing.sm))
          }

          AiSectionHeader(title = "Why It Went Viral", color = radar.positive)
          analysis.whyViral.forEachIndexed { idx, point ->
            AiCopyableItemCard(
              text = "${idx + 1}. $point",
              rawCopyText = point,
              label = "Viral reason #${idx + 1}",
              onCopy = ::copyText
            )
          }

          if (analysis.targetAudience.isNotBlank()) {
            Spacer(modifier = Modifier.height(RadarSpacing.sm))
            AiSectionHeader(title = "Target Audience", color = MaterialTheme.colorScheme.primary)
            AiCopyableItemCard(
              text = analysis.targetAudience,
              rawCopyText = analysis.targetAudience,
              label = "Target Audience",
              onCopy = ::copyText
            )
          }

          if (analysis.replicabilityScore > 0 || analysis.replicabilityReason.isNotBlank()) {
            Spacer(modifier = Modifier.height(RadarSpacing.sm))
            AiSectionHeader(title = "Replicability", color = radar.warning)
            val repText = buildString {
              if (analysis.replicabilityScore > 0) append("Score: ${analysis.replicabilityScore}/10")
              if (analysis.replicabilityReason.isNotBlank()) {
                if (isNotEmpty()) append(" — ")
                append(analysis.replicabilityReason)
              }
            }.ifBlank { "N/A" }
            AiCopyableItemCard(
              text = repText,
              rawCopyText = repText,
              label = "Replicability",
              onCopy = ::copyText
            )
          }

          Spacer(modifier = Modifier.height(RadarSpacing.sm))

          AiSectionHeader(title = "Hook Ideas", color = MaterialTheme.colorScheme.secondary)
          analysis.hookIdeas.forEachIndexed { idx, hook ->
            AiCopyableItemCard(
              text = "\"$hook\"",
              rawCopyText = hook,
              label = "Hook #${idx + 1}",
              onCopy = ::copyText
            )
          }

          Spacer(modifier = Modifier.height(RadarSpacing.sm))

          AiSectionHeader(title = "Title Ideas (≤60 chars)", color = radar.warning)
          analysis.titleIdeas.forEachIndexed { idx, title ->
            AiCopyableItemCard(
              text = title,
              rawCopyText = title,
              label = "Title #${idx + 1}",
              onCopy = ::copyText
            )
          }

          Spacer(modifier = Modifier.height(RadarSpacing.sm))

          AiSectionHeader(title = "Script Outline", color = MaterialTheme.colorScheme.primary)
          val outline = analysis.scriptOutline
          if (outline.hook0to3s.isNotBlank() || outline.body.isNotBlank() || outline.payoffLoop.isNotBlank()) {
            if (outline.hook0to3s.isNotBlank()) {
              AiCopyableItemCard("Hook (0-3s): ${outline.hook0to3s}", outline.hook0to3s, "Hook 0-3s", ::copyText)
            }
            if (outline.body.isNotBlank()) {
              AiCopyableItemCard("Body: ${outline.body}", outline.body, "Body", ::copyText)
            }
            if (outline.payoffLoop.isNotBlank()) {
              AiCopyableItemCard("Payoff/Loop: ${outline.payoffLoop}", outline.payoffLoop, "Payoff/Loop", ::copyText)
            }
          }
          if (analysis.contentIdea.isNotBlank()) {
            AiCopyableItemCard(
              text = "Idea: ${analysis.contentIdea}",
              rawCopyText = analysis.contentIdea,
              label = "Content Idea",
              onCopy = ::copyText
            )
          }

          if (analysis.bestPostingTip.isNotBlank()) {
            Spacer(modifier = Modifier.height(RadarSpacing.sm))
            AiSectionHeader(title = "Best Posting Tip", color = radar.positive)
            AiCopyableItemCard(
              text = analysis.bestPostingTip,
              rawCopyText = analysis.bestPostingTip,
              label = "Best Posting Tip",
              onCopy = ::copyText
            )
          }

          Spacer(modifier = Modifier.height(RadarSpacing.md))

          val fullReport = buildString {
            appendLine("Outlier Breakdown: ${video.title}")
            appendLine("Channel: ${video.channelTitle} (${OutlierCalculator.formatMultiplier(video.outlierMultiplier)}x Outlier)")
            if (analysis.thumbnailAnalysis.isNotBlank()) {
              appendLine("\nThumbnail Analysis:")
              appendLine(analysis.thumbnailAnalysis)
            }
            if (analysis.whyViral.isNotEmpty()) {
              appendLine("\nWhy Viral:")
              analysis.whyViral.forEach { appendLine("- $it") }
            }
            if (analysis.targetAudience.isNotBlank()) {
              appendLine("\nTarget Audience:")
              appendLine(analysis.targetAudience)
            }
            if (analysis.replicabilityScore > 0 || analysis.replicabilityReason.isNotBlank()) {
              appendLine("\nReplicability:")
              if (analysis.replicabilityScore > 0) appendLine("Score: ${analysis.replicabilityScore}/10")
              if (analysis.replicabilityReason.isNotBlank()) appendLine("Reason: ${analysis.replicabilityReason}")
            }
            if (analysis.hookIdeas.isNotEmpty()) {
              appendLine("\nHook Ideas:")
              analysis.hookIdeas.forEach { appendLine("- $it") }
            }
            if (analysis.titleIdeas.isNotEmpty()) {
              appendLine("\nTitle Ideas:")
              analysis.titleIdeas.forEach { appendLine("- $it") }
            }
            appendLine("\nScript Outline:")
            if (outline.hook0to3s.isNotBlank()) appendLine("Hook (0-3s): ${outline.hook0to3s}")
            if (outline.body.isNotBlank()) appendLine("Body: ${outline.body}")
            if (outline.payoffLoop.isNotBlank()) appendLine("Payoff/Loop: ${outline.payoffLoop}")
            if (analysis.contentIdea.isNotBlank()) {
              appendLine("\nContent Idea:")
              appendLine(analysis.contentIdea)
            }
            if (analysis.bestPostingTip.isNotBlank()) {
              appendLine("\nBest Posting Tip:")
              appendLine(analysis.bestPostingTip)
            }
          }.trim()

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)
          ) {
            OutlinedButton(
              onClick = { copyText("Full AI Breakdown", fullReport) },
              shape = RoundedCornerShape(RadarRadius.sm),
              modifier = Modifier.weight(1f)
            ) {
              Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Copy all", style = MaterialTheme.typography.labelMedium)
            }

            OutlinedButton(
              onClick = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                  type = "text/plain"
                  putExtra(Intent.EXTRA_SUBJECT, "Outlier Breakdown: ${video.title}")
                  putExtra(Intent.EXTRA_TEXT, fullReport)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share AI Breakdown"))
              },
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
private fun AiSectionHeader(title: String, color: Color) {
  Text(
    text = title,
    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
    color = color,
    modifier = Modifier.padding(vertical = 6.dp)
  )
}

@Composable
private fun AiCopyableItemCard(
  text: String,
  rawCopyText: String,
  label: String,
  onCopy: (String, String) -> Unit
) {
  val radar = MaterialTheme.radarColors
  Card(
    shape = RoundedCornerShape(RadarRadius.sm),
    border = BorderStroke(1.dp, radar.borderSubtle.copy(alpha = 0.6f)),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 3.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = RadarSpacing.sm, top = RadarSpacing.xs, bottom = RadarSpacing.xs, end = 4.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f)
      )
      IconButton(
        onClick = { onCopy(label, rawCopyText) },
        modifier = Modifier.size(48.dp)
      ) {
        Icon(
          imageVector = Icons.Default.ContentCopy,
          contentDescription = "Copy $label",
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(18.dp)
        )
      }
    }
  }
}
