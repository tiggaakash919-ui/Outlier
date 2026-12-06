package com.outlierradar.app.ui.onboarding

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.outlierradar.app.R
import com.outlierradar.app.data.repository.KeyRepository
import com.outlierradar.app.data.repository.KeyValidationResult
import com.outlierradar.app.ui.components.RadarCard
import com.outlierradar.app.ui.components.RadarStatusPill
import com.outlierradar.app.ui.theme.RadarRadius
import com.outlierradar.app.ui.theme.RadarSpacing
import com.outlierradar.app.ui.theme.radarColors
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
  keyRepository: KeyRepository,
  onConnected: () -> Unit,
  initialErrorMessage: String? = null,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val coroutineScope = rememberCoroutineScope()
  val radar = MaterialTheme.radarColors

  var apiKeyInput by remember { mutableStateOf("") }
  var isPasswordVisible by remember { mutableStateOf(false) }
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf(initialErrorMessage) }
  var isGuideExpanded by remember { mutableStateOf(false) }

  fun executeValidation() {
    val trimmed = apiKeyInput.trim()
    val formatError = keyRepository.validateFormat(trimmed)
    if (formatError != null) {
      errorMessage = formatError
      return
    }

    isLoading = true
    errorMessage = null

    coroutineScope.launch {
      when (val result = keyRepository.testAndSaveKey(trimmed)) {
        is KeyValidationResult.Success -> {
          isLoading = false
          Toast.makeText(context, "Key connected", Toast.LENGTH_SHORT).show()
          onConnected()
        }
        is KeyValidationResult.QuotaExceededSaved -> {
          isLoading = false
          Toast.makeText(context, "Key saved, daily quota resets soon.", Toast.LENGTH_LONG).show()
          onConnected()
        }
        is KeyValidationResult.LimitReached -> {
          isLoading = false
          errorMessage = "Maximum 5 API keys allowed"
        }
        is KeyValidationResult.Error -> {
          isLoading = false
          errorMessage = result.userMessage
        }
      }
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .statusBarsPadding()
      .imePadding()
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = RadarSpacing.lg, vertical = RadarSpacing.xl),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Spacer(modifier = Modifier.height(RadarSpacing.md))

      Box(
        modifier = Modifier
          .size(104.dp)
          .clip(RoundedCornerShape(RadarRadius.lg))
          .background(MaterialTheme.colorScheme.surface)
          .border(1.dp, radar.borderSubtle, RoundedCornerShape(RadarRadius.lg))
          .padding(RadarSpacing.md),
        contentAlignment = Alignment.Center
      ) {
        Image(
          painter = painterResource(id = R.drawable.satellite_dish),
          contentDescription = "Outlier Radar Satellite Dish",
          modifier = Modifier
            .fillMaxSize()
            .testTag("onboarding_satellite_icon"),
          contentScale = ContentScale.Fit
        )
      }

      Spacer(modifier = Modifier.height(RadarSpacing.lg))

      Text(
        text = "Outlier Radar",
        style = MaterialTheme.typography.displayMedium,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(RadarSpacing.xxs))

      Text(
        text = "YouTube Shorts Creator Intelligence",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(RadarSpacing.sm))

      Text(
        text = "Connect your YouTube Data API v3 key to uncover high-multiplier Shorts from emerging channels.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = RadarSpacing.xs)
      )

      Spacer(modifier = Modifier.height(RadarSpacing.xl))

      RadarCard {
        Column(modifier = Modifier.padding(RadarSpacing.md)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Connect YouTube API",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface
            )
            RadarStatusPill(
              text = "On-device Keystore",
              contentColor = radar.positive,
              containerColor = radar.positiveContainer,
              icon = Icons.Default.Lock
            )
          }

          Spacer(modifier = Modifier.height(RadarSpacing.sm))

          OutlinedTextField(
            value = apiKeyInput,
            onValueChange = {
              apiKeyInput = it.trim()
              if (errorMessage != null) errorMessage = null
            },
            label = { Text("YouTube API Key") },
            placeholder = { Text("AIzaSy...") },
            singleLine = true,
            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Password,
              imeAction = ImeAction.Done,
              autoCorrectEnabled = false
            ),
            keyboardActions = KeyboardActions(
              onDone = { executeValidation() }
            ),
            isError = errorMessage != null,
            trailingIcon = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 4.dp)
              ) {
                IconButton(
                  onClick = {
                    val clipText = clipboardManager.getText()?.text
                    if (!clipText.isNullOrBlank()) {
                      apiKeyInput = clipText.trim()
                      if (errorMessage != null) errorMessage = null
                    }
                  },
                  modifier = Modifier.testTag("paste_key_button")
                ) {
                  Icon(
                    imageVector = Icons.Default.ContentPaste,
                    contentDescription = "Paste from clipboard",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }

                IconButton(
                  onClick = { isPasswordVisible = !isPasswordVisible },
                  modifier = Modifier.testTag("toggle_password_visibility")
                ) {
                  Icon(
                    imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (isPasswordVisible) "Hide key" else "Show key",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            },
            shape = RoundedCornerShape(RadarRadius.sm),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
              unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = radar.borderSubtle
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("api_key_input_field")
          )

          if (errorMessage != null) {
            Spacer(modifier = Modifier.height(RadarSpacing.xs))
            Text(
              text = errorMessage ?: "",
              style = MaterialTheme.typography.bodySmall,
              color = radar.danger,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("api_key_error_text")
            )
          }

          Spacer(modifier = Modifier.height(RadarSpacing.md))

          Button(
            onClick = { executeValidation() },
            enabled = !isLoading,
            shape = RoundedCornerShape(RadarRadius.sm),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("save_and_start_button")
          ) {
            if (isLoading) {
              CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.5.dp
              )
            } else {
              Text(
                text = "Save & Start",
                style = MaterialTheme.typography.labelLarge
              )
            }
          }

          Spacer(modifier = Modifier.height(RadarSpacing.sm))

          Text(
            text = "Encrypted locally with Android Keystore. Never sent to third-party servers.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
          )
        }
      }

      Spacer(modifier = Modifier.height(RadarSpacing.md))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
          .clip(RoundedCornerShape(RadarRadius.sm))
          .clickable {
            val intent = Intent(
              Intent.ACTION_VIEW,
              Uri.parse("https://console.cloud.google.com/apis/library/youtube.googleapis.com")
            )
            context.startActivity(intent)
          }
          .padding(horizontal = RadarSpacing.sm, vertical = RadarSpacing.xs)
          .testTag("get_free_key_link")
      ) {
        Text(
          text = "Get a free API key in Google Cloud Console",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
          imageVector = Icons.Default.OpenInNew,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(16.dp)
        )
      }

      Spacer(modifier = Modifier.height(RadarSpacing.sm))

      RadarCard(
        modifier = Modifier.testTag("how_to_create_key_card")
      ) {
        Column(modifier = Modifier.padding(RadarSpacing.md)) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { isGuideExpanded = !isGuideExpanded },
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.HelpOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(RadarSpacing.xs))
            Text(
              text = "How to create a key (2 min)",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
              imageVector = if (isGuideExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
              contentDescription = if (isGuideExpanded) "Collapse" else "Expand",
              tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          AnimatedVisibility(visible = isGuideExpanded) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = RadarSpacing.sm),
              verticalArrangement = Arrangement.spacedBy(RadarSpacing.xs)
            ) {
              HorizontalDivider(color = radar.borderSubtle)
              Spacer(modifier = Modifier.height(RadarSpacing.xxs))
              val steps = listOf(
                "1. Open Google Cloud Console and create or select a project.",
                "2. Search for \"YouTube Data API v3\" and click Enable.",
                "3. Go to APIs & Services → Credentials → Create Credentials → API key.",
                "4. Restrict the key to \"YouTube Data API v3\" only, then save.",
                "5. Copy the key and paste it into the field above."
              )

              steps.forEach { step ->
                Text(
                  text = step,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(RadarSpacing.xl))
    }
  }
}
