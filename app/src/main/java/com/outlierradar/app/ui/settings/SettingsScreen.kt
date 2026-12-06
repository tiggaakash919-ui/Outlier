package com.outlierradar.app.ui.settings

import android.widget.Toast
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.outlierradar.app.data.local.SettingsStore
import com.outlierradar.app.data.repository.KeyRepository
import com.outlierradar.app.data.repository.KeyValidationResult
import com.outlierradar.app.domain.ApiKeyUi
import com.outlierradar.app.domain.QuotaStatus
import com.outlierradar.app.ui.components.RadarCard
import com.outlierradar.app.ui.components.RadarScreenHeader
import com.outlierradar.app.ui.components.RadarStatusPill
import com.outlierradar.app.ui.theme.LocalAppStrings
import com.outlierradar.app.ui.theme.RadarRadius
import com.outlierradar.app.ui.theme.RadarSpacing
import com.outlierradar.app.ui.theme.radarColors
import com.outlierradar.app.ui.theme.tabular
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  maskedKey: String?,
  apiKeys: List<ApiKeyUi> = emptyList(),
  quotaStatus: QuotaStatus,
  geminiModel: String,
  aiProvider: String = "COARENA",
  coarenaModel: String = "gemini-3-8-flash",
  coarenaKeyMasked: String? = null,
  aiLanguage: String,
  uiLanguage: String,
  themeMode: String,
  keyRepository: KeyRepository,
  onModelChange: (String) -> Unit,
  onAiProviderChange: (String) -> Unit = {},
  onCoarenaModelChange: (String) -> Unit = {},
  onCoarenaKeySave: (String) -> Unit = {},
  onTestCoarenaKey: suspend (String?) -> String? = { null },
  onAiLanguageChange: (String) -> Unit,
  onUiLanguageChange: (String) -> Unit,
  onThemeModeChange: (String) -> Unit,
  onClearCache: () -> Unit,
  onClearAllData: () -> Unit,
  onKeysChanged: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val appStrings = LocalAppStrings.current
  val radar = MaterialTheme.radarColors
  val coroutineScope = rememberCoroutineScope()

  var isTestingKey by remember { mutableStateOf(false) }
  var keyStatusText by remember { mutableStateOf("Connected") }
  var isKeyValid by remember { mutableStateOf(true) }

  var keyDialogMode by remember { mutableStateOf<KeyDialogMode?>(null) }
  var removeKeyIndex by remember { mutableStateOf<Int?>(null) }
  var showClearDataDialog by remember { mutableStateOf(false) }

  var newKeyInput by remember { mutableStateOf("") }
  var newKeyError by remember { mutableStateOf<String?>(null) }
  var isSavingNewKey by remember { mutableStateOf(false) }

  val activeKeyIndex = apiKeys.firstOrNull { it.isActive }?.index ?: 0

  var modelInput by remember { mutableStateOf(geminiModel) }
  LaunchedEffect(geminiModel) {
    if (modelInput != geminiModel) modelInput = geminiModel
  }

  var coarenaModelInput by remember { mutableStateOf(coarenaModel) }
  LaunchedEffect(coarenaModel) {
    if (coarenaModelInput != coarenaModel) coarenaModelInput = coarenaModel
  }

  var coarenaKeyInput by remember { mutableStateOf("") }
  var isTestingCoarena by remember { mutableStateOf(false) }
  var coarenaStatus by remember { mutableStateOf<String?>(null) }
  val isCoarena = !aiProvider.equals("FIREBASE", ignoreCase = true)

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .verticalScroll(rememberScrollState())
      .padding(horizontal = RadarSpacing.md, vertical = RadarSpacing.sm),
    verticalArrangement = Arrangement.spacedBy(RadarSpacing.md)
  ) {
    RadarScreenHeader(
      title = appStrings.settingsTitle,
      subtitle = "API keys, AI engine & display preferences"
    )

    // SECTION 1: YouTube API Key & Quota
    RadarCard(
      modifier = Modifier.testTag("settings_api_key_card")
    ) {
      Column(modifier = Modifier.padding(RadarSpacing.md)) {
        SettingsSectionTitle(
          icon = Icons.Default.Key,
          title = "YouTube API Key",
          subtitle = "Encrypted via Android Keystore"
        )

        Spacer(modifier = Modifier.height(RadarSpacing.sm))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadarRadius.sm))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .padding(horizontal = RadarSpacing.sm, vertical = RadarSpacing.sm),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = maskedKey ?: "No key saved",
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            color = MaterialTheme.colorScheme.onSurface
          )
          RadarStatusPill(
            text = keyStatusText,
            contentColor = if (isKeyValid) radar.positive else radar.danger,
            containerColor = if (isKeyValid) radar.positiveContainer else radar.dangerContainer,
            icon = if (isKeyValid) Icons.Default.CheckCircle else Icons.Default.Info
          )
        }

        Spacer(modifier = Modifier.height(RadarSpacing.sm))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)
        ) {
          OutlinedButton(
            onClick = {
              isTestingKey = true
              coroutineScope.launch {
                when (val res = keyRepository.testActiveKey()) {
                  is KeyValidationResult.Success -> {
                    isTestingKey = false
                    isKeyValid = true
                    keyStatusText = "Connected"
                    Toast.makeText(context, "Key connected (1 unit used)", Toast.LENGTH_SHORT).show()
                  }
                  is KeyValidationResult.QuotaExceededSaved -> {
                    isTestingKey = false
                    isKeyValid = true
                    keyStatusText = "Quota full"
                    Toast.makeText(context, "Key valid, daily quota reached.", Toast.LENGTH_SHORT).show()
                  }
                  is KeyValidationResult.LimitReached -> {
                    isTestingKey = false
                    Toast.makeText(context, "Maximum keys reached", Toast.LENGTH_SHORT).show()
                  }
                  is KeyValidationResult.Error -> {
                    isTestingKey = false
                    isKeyValid = false
                    keyStatusText = "Invalid"
                    Toast.makeText(context, res.userMessage, Toast.LENGTH_SHORT).show()
                  }
                }
              }
            },
            enabled = !isTestingKey,
            shape = RoundedCornerShape(RadarRadius.sm),
            modifier = Modifier
              .weight(1f)
              .testTag("test_key_button")
          ) {
            if (isTestingKey) {
              CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            } else {
              Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Test", style = MaterialTheme.typography.labelMedium)
            }
          }

          OutlinedButton(
            onClick = {
              newKeyInput = ""
              newKeyError = null
              keyDialogMode = KeyDialogMode.REPLACE_ACTIVE
            },
            shape = RoundedCornerShape(RadarRadius.sm),
            modifier = Modifier
              .weight(1f)
              .testTag("change_key_button")
          ) {
            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Change", style = MaterialTheme.typography.labelMedium)
          }

          Button(
            onClick = { removeKeyIndex = activeKeyIndex },
            shape = RoundedCornerShape(RadarRadius.sm),
            colors = ButtonDefaults.buttonColors(
              containerColor = radar.dangerContainer,
              contentColor = radar.danger
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("remove_key_button")
          ) {
            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Remove", style = MaterialTheme.typography.labelMedium)
          }
        }

        if (apiKeys.isNotEmpty()) {
          Spacer(modifier = Modifier.height(RadarSpacing.md))
          HorizontalDivider(color = radar.borderSubtle)
          Spacer(modifier = Modifier.height(RadarSpacing.sm))

          Text(
            "Saved Keys (${apiKeys.size}/${SettingsStore.MAX_API_KEYS})",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(RadarSpacing.xs))

          apiKeys.forEach { savedKey ->
            val usage = quotaStatus.keyUsages.firstOrNull { it.index == savedKey.index }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Key ${savedKey.index + 1}${if (savedKey.isActive) " · Active" else ""}",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (savedKey.isActive) radar.positive else MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = savedKey.masked,
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (usage != null) {
                  Text(
                    text = "${usage.mainUnits}/${quotaStatus.mainLimit} units · ${usage.searchCalls}/${quotaStatus.searchLimit} searches" +
                      if (usage.isExhausted) " · Exhausted" else "",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = if (usage.isExhausted) radar.danger else MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
              if (!savedKey.isActive) {
                TextButton(
                  onClick = {
                    coroutineScope.launch {
                      keyRepository.setActiveKey(savedKey.index)
                      onKeysChanged()
                    }
                  }
                ) {
                  Text("Use", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
              }
              IconButton(onClick = { removeKeyIndex = savedKey.index }) {
                Icon(
                  Icons.Default.Delete,
                  contentDescription = "Remove key ${savedKey.index + 1}",
                  tint = radar.danger,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }

        if (apiKeys.size < SettingsStore.MAX_API_KEYS) {
          Spacer(modifier = Modifier.height(RadarSpacing.xs))
          OutlinedButton(
            onClick = {
              newKeyInput = ""
              newKeyError = null
              keyDialogMode = KeyDialogMode.ADD
            },
            shape = RoundedCornerShape(RadarRadius.sm),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("add_key_button")
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add another key", style = MaterialTheme.typography.labelLarge)
          }
        }

        Spacer(modifier = Modifier.height(RadarSpacing.md))
        HorizontalDivider(color = radar.borderSubtle)
        Spacer(modifier = Modifier.height(RadarSpacing.sm))

        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            "Quota Usage · Resets ${quotaStatus.resetTimeLocal}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
        Spacer(modifier = Modifier.height(RadarSpacing.xs))

        QuotaProgressBar(
          label = "Search calls (search.list)",
          used = quotaStatus.searchCalls,
          limit = quotaStatus.searchLimit
        )
        Spacer(modifier = Modifier.height(RadarSpacing.xs))
        QuotaProgressBar(
          label = "Main units (videos / channels / playlists)",
          used = quotaStatus.mainUnits,
          limit = quotaStatus.mainLimit
        )
      }
    }

    // SECTION 2: AI Configuration
    RadarCard {
      Column(modifier = Modifier.padding(RadarSpacing.md)) {
        SettingsSectionTitle(
          icon = Icons.Default.AutoAwesome,
          title = "AI Analysis Engine",
          subtitle = if (isCoarena) "Coarena API (OpenAI-compatible)" else "Firebase AI Logic (Gemini)"
        )
        Spacer(modifier = Modifier.height(RadarSpacing.sm))

        Row(horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
          FilterChip(
            selected = isCoarena,
            onClick = { onAiProviderChange("COARENA") },
            label = { Text("Coarena Free", style = MaterialTheme.typography.labelMedium) }
          )
          FilterChip(
            selected = !isCoarena,
            onClick = { onAiProviderChange("FIREBASE") },
            label = { Text("Firebase Gemini", style = MaterialTheme.typography.labelMedium) }
          )
        }

        Spacer(modifier = Modifier.height(RadarSpacing.sm))

        if (isCoarena) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(RadarRadius.sm))
              .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
              .padding(horizontal = RadarSpacing.sm, vertical = RadarSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = coarenaKeyMasked ?: "No Coarena key saved",
              style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
              color = MaterialTheme.colorScheme.onSurface
            )
            RadarStatusPill(
              text = if (coarenaKeyMasked != null) "Ready" else "Setup needed",
              contentColor = if (coarenaKeyMasked != null) radar.positive else radar.danger,
              containerColor = if (coarenaKeyMasked != null) radar.positiveContainer else radar.dangerContainer
            )
          }

          Spacer(modifier = Modifier.height(RadarSpacing.sm))

          OutlinedTextField(
            value = coarenaKeyInput,
            onValueChange = {
              coarenaKeyInput = it
              coarenaStatus = null
            },
            label = { Text("Coarena API Key (coa_...)") },
            placeholder = { Text("Paste key, then tap Save") },
            singleLine = true,
            shape = RoundedCornerShape(RadarRadius.sm),
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("coarena_key_input")
          )

          Spacer(modifier = Modifier.height(RadarSpacing.xs))

          Row(horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
            Button(
              onClick = {
                onCoarenaKeySave(coarenaKeyInput)
                coarenaKeyInput = ""
                coarenaStatus = "Key saved"
                Toast.makeText(context, "Coarena key saved (encrypted)", Toast.LENGTH_SHORT).show()
              },
              enabled = coarenaKeyInput.isNotBlank(),
              shape = RoundedCornerShape(RadarRadius.sm),
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
              )
            ) {
              Text("Save key", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
              onClick = {
                isTestingCoarena = true
                coarenaStatus = null
                coroutineScope.launch {
                  val err = onTestCoarenaKey(coarenaKeyInput.takeIf { it.isNotBlank() })
                  isTestingCoarena = false
                  coarenaStatus = if (err == null) "Coarena connected" else err
                  Toast.makeText(context, coarenaStatus, Toast.LENGTH_LONG).show()
                }
              },
              enabled = !isTestingCoarena,
              shape = RoundedCornerShape(RadarRadius.sm)
            ) {
              if (isTestingCoarena) {
                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(6.dp))
              }
              Text("Test", style = MaterialTheme.typography.labelLarge)
            }
          }

          coarenaStatus?.let {
            Spacer(modifier = Modifier.height(6.dp))
            val ok = it.contains("connected", ignoreCase = true) ||
              it.contains("ready", ignoreCase = true) ||
              it.contains("saved", ignoreCase = true)
            Text(
              it,
              style = MaterialTheme.typography.bodySmall,
              color = if (ok) radar.positive else radar.danger
            )
          }

          Spacer(modifier = Modifier.height(RadarSpacing.sm))

          OutlinedTextField(
            value = coarenaModelInput,
            onValueChange = {
              coarenaModelInput = it
              onCoarenaModelChange(it)
            },
            label = { Text("Coarena Model ID") },
            singleLine = true,
            shape = RoundedCornerShape(RadarRadius.sm),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("coarena_model_input")
          )
        } else {
          OutlinedTextField(
            value = modelInput,
            onValueChange = {
              modelInput = it
              onModelChange(it)
            },
            label = { Text("Gemini Model Name") },
            singleLine = true,
            shape = RoundedCornerShape(RadarRadius.sm),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("gemini_model_input")
          )
        }

        Spacer(modifier = Modifier.height(RadarSpacing.sm))
        Text("AI Response Language", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
          listOf("Hinglish", "Hindi (Devanagari)", "English").forEach { lang ->
            val selected = when (lang) {
              "Hindi (Devanagari)" -> aiLanguage.equals("Hindi", true) ||
                aiLanguage.equals("Hindi (Devanagari)", true) ||
                aiLanguage.equals("Devanagari", true)
              else -> aiLanguage.equals(lang, ignoreCase = true)
            }
            FilterChip(
              selected = selected,
              onClick = { onAiLanguageChange(lang) },
              label = { Text(lang, style = MaterialTheme.typography.labelMedium) }
            )
          }
        }
      }
    }

    // SECTION 3: Appearance & Language
    RadarCard {
      Column(modifier = Modifier.padding(RadarSpacing.md)) {
        SettingsSectionTitle(
          icon = Icons.Default.Palette,
          title = "Appearance & Language",
          subtitle = "Interface copy and theme preference"
        )
        Spacer(modifier = Modifier.height(RadarSpacing.sm))

        Text("UI Language", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
          listOf("Hinglish", "English").forEach { lang ->
            FilterChip(
              selected = uiLanguage.equals(lang, ignoreCase = true),
              onClick = { onUiLanguageChange(lang) },
              label = { Text(lang, style = MaterialTheme.typography.labelMedium) },
              modifier = Modifier.testTag("ui_lang_$lang")
            )
          }
        }

        Spacer(modifier = Modifier.height(RadarSpacing.sm))

        Text("Theme Mode", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
          listOf("Dark", "Light", "System").forEach { theme ->
            FilterChip(
              selected = themeMode.equals(theme, ignoreCase = true),
              onClick = { onThemeModeChange(theme.uppercase()) },
              label = { Text(theme, style = MaterialTheme.typography.labelMedium) },
              modifier = Modifier.testTag("theme_mode_$theme")
            )
          }
        }
      }
    }

    // SECTION 4: Data Management
    RadarCard {
      Column(modifier = Modifier.padding(RadarSpacing.md)) {
        SettingsSectionTitle(
          icon = Icons.Default.Storage,
          title = "Data & Cache",
          subtitle = "Manage cached searches or reset local storage"
        )
        Spacer(modifier = Modifier.height(RadarSpacing.sm))

        Row(horizontalArrangement = Arrangement.spacedBy(RadarSpacing.xs)) {
          OutlinedButton(
            onClick = {
              onClearCache()
              Toast.makeText(context, "Search, channel & AI caches cleared", Toast.LENGTH_SHORT).show()
            },
            shape = RoundedCornerShape(RadarRadius.sm),
            modifier = Modifier
              .weight(1f)
              .testTag("clear_cache_button")
          ) {
            Text("Clear cache", style = MaterialTheme.typography.labelLarge)
          }

          Button(
            onClick = { showClearDataDialog = true },
            shape = RoundedCornerShape(RadarRadius.sm),
            colors = ButtonDefaults.buttonColors(
              containerColor = radar.danger,
              contentColor = Color.White
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("clear_all_data_button")
          ) {
            Text("Clear all data", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }

    // SECTION 5: Help & About
    RadarCard(
      containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
      Column(modifier = Modifier.padding(RadarSpacing.md)) {
        Text(
          "Help & Notes",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(RadarSpacing.xs))
        Text(
          text = appStrings.settingsHelpText,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(RadarSpacing.sm))
        Text(
          text = "Outlier Radar",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary
        )
      }
    }

    Spacer(modifier = Modifier.height(RadarSpacing.xl))
  }

  // Add / Change Key Dialog
  val dialogMode = keyDialogMode
  if (dialogMode != null) {
    val isAddMode = dialogMode == KeyDialogMode.ADD
    AlertDialog(
      onDismissRequest = { if (!isSavingNewKey) keyDialogMode = null },
      title = { Text(if (isAddMode) "Add YouTube API Key" else "Change YouTube API Key", style = MaterialTheme.typography.titleLarge) },
      text = {
        Column {
          OutlinedTextField(
            value = newKeyInput,
            onValueChange = {
              newKeyInput = it.trim()
              newKeyError = null
            },
            label = { Text("New YouTube API Key") },
            isError = newKeyError != null,
            singleLine = true,
            shape = RoundedCornerShape(RadarRadius.sm),
            modifier = Modifier.fillMaxWidth()
          )
          if (newKeyError != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(newKeyError ?: "", color = radar.danger, style = MaterialTheme.typography.bodySmall)
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val formatErr = keyRepository.validateFormat(newKeyInput)
            if (formatErr != null) {
              newKeyError = formatErr
              return@Button
            }
            isSavingNewKey = true
            coroutineScope.launch {
              val result = if (isAddMode) keyRepository.addKey(newKeyInput) else keyRepository.replaceActiveKey(newKeyInput)
              when (result) {
                is KeyValidationResult.Success -> {
                  isSavingNewKey = false
                  keyDialogMode = null
                  isKeyValid = true
                  keyStatusText = "Connected"
                  onKeysChanged()
                  Toast.makeText(context, if (isAddMode) "Key added and verified" else "Key updated and verified", Toast.LENGTH_SHORT).show()
                }
                is KeyValidationResult.QuotaExceededSaved -> {
                  isSavingNewKey = false
                  keyDialogMode = null
                  isKeyValid = true
                  keyStatusText = "Quota full"
                  onKeysChanged()
                  Toast.makeText(context, "Key saved (quota reset pending)", Toast.LENGTH_SHORT).show()
                }
                is KeyValidationResult.LimitReached -> {
                  isSavingNewKey = false
                  newKeyError = "Maximum ${SettingsStore.MAX_API_KEYS} keys allowed"
                }
                is KeyValidationResult.Error -> {
                  isSavingNewKey = false
                  newKeyError = result.userMessage
                }
              }
            }
          },
          enabled = !isSavingNewKey
        ) {
          if (isSavingNewKey) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.onPrimary)
          } else {
            Text(if (isAddMode) "Add & Verify" else "Save & Verify")
          }
        }
      },
      dismissButton = {
        TextButton(onClick = { keyDialogMode = null }, enabled = !isSavingNewKey) {
          Text("Cancel")
        }
      }
    )
  }

  val indexToRemove = removeKeyIndex
  if (indexToRemove != null) {
    AlertDialog(
      onDismissRequest = { removeKeyIndex = null },
      title = { Text("Remove API Key?", style = MaterialTheme.typography.titleLarge) },
      text = {
        Text(
          "Key ${indexToRemove + 1} will be deleted from this device. " +
            if (apiKeys.size <= 1) {
              "This is your last key, so the app will return to setup."
            } else {
              "Remaining keys will continue handling requests."
            },
          style = MaterialTheme.typography.bodyMedium
        )
      },
      confirmButton = {
        Button(
          onClick = {
            removeKeyIndex = null
            coroutineScope.launch {
              keyRepository.removeKeyAt(indexToRemove)
              Toast.makeText(context, "Key removed", Toast.LENGTH_SHORT).show()
              onKeysChanged()
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = radar.danger, contentColor = Color.White)
        ) {
          Text("Remove")
        }
      },
      dismissButton = {
        TextButton(onClick = { removeKeyIndex = null }) {
          Text("Cancel")
        }
      }
    )
  }

  if (showClearDataDialog) {
    AlertDialog(
      onDismissRequest = { showClearDataDialog = false },
      title = { Text("Clear All Data?", style = MaterialTheme.typography.titleLarge) },
      text = {
        Text(
          "Saved outliers, cached searches, and app preferences will be permanently deleted.",
          style = MaterialTheme.typography.bodyMedium
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showClearDataDialog = false
            onClearAllData()
            Toast.makeText(context, "All data cleared", Toast.LENGTH_SHORT).show()
          },
          colors = ButtonDefaults.buttonColors(containerColor = radar.danger, contentColor = Color.White)
        ) {
          Text("Clear all")
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearDataDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }
}

@Composable
private fun SettingsSectionTitle(
  icon: ImageVector,
  title: String,
  subtitle: String
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier
        .size(36.dp)
        .clip(RoundedCornerShape(RadarRadius.sm))
        .background(MaterialTheme.colorScheme.primaryContainer),
      contentAlignment = Alignment.Center
    ) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
    }
    Spacer(modifier = Modifier.width(RadarSpacing.sm))
    Column {
      Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
private fun QuotaProgressBar(
  label: String,
  used: Int,
  limit: Int
) {
  val radar = MaterialTheme.radarColors
  val progress = if (limit > 0) (used.toFloat() / limit.toFloat()).coerceIn(0f, 1f) else 0f
  val barColor = when {
    progress >= 0.9f -> radar.danger
    progress >= 0.7f -> radar.warning
    else -> MaterialTheme.colorScheme.primary
  }
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text("$used / $limit", style = MaterialTheme.typography.labelSmall.tabular(), color = MaterialTheme.colorScheme.onSurface)
    }
    LinearProgressIndicator(
      progress = { progress },
      color = barColor,
      trackColor = MaterialTheme.colorScheme.surfaceVariant,
      strokeCap = StrokeCap.Round,
      modifier = Modifier
        .fillMaxWidth()
        .height(6.dp)
        .clip(RoundedCornerShape(3.dp))
    )
  }
}

private enum class KeyDialogMode { ADD, REPLACE_ACTIVE }
