package com.kadhafi.smartklip.feature.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kadhafi.smartklip.core.datastore.ThemeMode
import com.kadhafi.smartklip.core.datastore.UserPreferences
import com.kadhafi.smartklip.core.designsystem.components.SmartKlipPillChip
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipShapes
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipTheme
import com.kadhafi.smartklip.core.domain.BackupFormat

@Immutable
private data class SettingsCallbacks(
    val onThemeModeChange: (ThemeMode) -> Unit,
    val onReduceGlassChange: (Boolean) -> Unit,
    val onStripTrackingChange: (Boolean) -> Unit,
    val onSaveGeminiKey: (String?) -> Unit,
    val onSyncNow: () -> Unit,
    val onExportJson: () -> Unit,
    val onExportHtml: () -> Unit,
    val onImportJson: () -> Unit,
    val onImportHtml: () -> Unit,
)

/**
 * Stateful Settings route connected to [SettingsViewModel] and SAF launchers.
 */
@Composable
fun SettingsRoute(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resolver = context.contentResolver

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message -> snackbarHostState.showSnackbar(message) }
    }

    val exportJsonLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
            uri?.let { viewModel.exportBackup(resolver, it, BackupFormat.JSON) }
        }
    val exportHtmlLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/html")) { uri: Uri? ->
            uri?.let { viewModel.exportBackup(resolver, it, BackupFormat.NETSCAPE_HTML) }
        }
    val importJsonLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            uri?.let { viewModel.importBackup(resolver, it, BackupFormat.JSON) }
        }
    val importHtmlLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            uri?.let { viewModel.importBackup(resolver, it, BackupFormat.NETSCAPE_HTML) }
        }

    SettingsScreen(
        uiState = uiState,
        callbacks =
            SettingsCallbacks(
                onThemeModeChange = viewModel::setThemeMode,
                onReduceGlassChange = viewModel::setReduceGlassEffect,
                onStripTrackingChange = viewModel::setStripTrackingParams,
                onSaveGeminiKey = viewModel::setGeminiApiKey,
                onSyncNow = viewModel::syncNow,
                onExportJson = { exportJsonLauncher.launch("smart-klip-backup.json") },
                onExportHtml = { exportHtmlLauncher.launch("smart-klip-bookmarks.html") },
                onImportJson = { importJsonLauncher.launch(arrayOf("application/json")) },
                onImportHtml = { importHtmlLauncher.launch(arrayOf("text/html")) },
            ),
        modifier = modifier,
    )
}

@Composable
private fun SettingsScreen(
    uiState: UserPreferences,
    callbacks: SettingsCallbacks,
    modifier: Modifier = Modifier,
) {
    val colors = SmartKlipTheme.colors
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(text = "Settings", style = MaterialTheme.typography.displaySmall, color = colors.inkPrimary)

        SettingsSectionCard(title = "Appearance") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    SmartKlipPillChip(
                        label = mode.label,
                        selected = uiState.themeMode == mode,
                        onClick = { callbacks.onThemeModeChange(mode) },
                    )
                }
            }
        }

        SettingsSectionCard(title = "Performance & Privacy") {
            SettingsToggleRow(
                title = "Reduce Glass Blur",
                subtitle = "Use lightweight frosted surfaces to save battery",
                checked = uiState.reduceGlassEffect,
                onCheckedChange = callbacks.onReduceGlassChange,
            )
            Spacer(modifier = Modifier.height(12.dp))
            SettingsToggleRow(
                title = "Clean Tracking URLs",
                subtitle = "Strip utm_*, fbclid, and gclid parameters automatically",
                checked = uiState.stripTrackingParams,
                onCheckedChange = callbacks.onStripTrackingChange,
            )
        }

        AiAndSyncSectionCard(uiState = uiState, callbacks = callbacks)
        BackupPortabilityCard(callbacks = callbacks)
    }
}

@Composable
private fun AiAndSyncSectionCard(
    uiState: UserPreferences,
    callbacks: SettingsCallbacks,
) {
    val colors = SmartKlipTheme.colors
    var apiKeyDraft by rememberSaveable(uiState.geminiApiKey) { mutableStateOf(uiState.geminiApiKey.orEmpty()) }

    SettingsSectionCard(title = "AI & Cloud Sync") {
        OutlinedTextField(
            value = apiKeyDraft,
            onValueChange = { apiKeyDraft = it },
            label = { Text("Gemini API Key (Optional BYOK)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            shape = SmartKlipShapes.CardInnerMedia,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            if (!uiState.geminiApiKey.isNullOrBlank()) {
                TextButton(onClick = { callbacks.onSaveGeminiKey(null) }) { Text("Clear") }
            }
            TextButton(onClick = { callbacks.onSaveGeminiKey(apiKeyDraft) }) { Text("Save Key") }
        }
        SettingsActionRow(
            icon = Icons.Rounded.CloudSync,
            label =
                if (uiState.lastSyncedEpochMillis != null) {
                    "Sync Now (Incremental)"
                } else {
                    "Sync Now (Local Ready)"
                },
            onClick = callbacks.onSyncNow,
        )
        Text(
            text = "Pluggable CloudSyncProvider ready for Supabase or Firebase.",
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkSecondary,
        )
    }
}

@Composable
private fun BackupPortabilityCard(callbacks: SettingsCallbacks) {
    SettingsSectionCard(title = "Backup & Portability") {
        SettingsActionRow(
            icon = Icons.Rounded.Upload,
            label = "Export JSON Backup",
            onClick = callbacks.onExportJson,
        )
        SettingsActionRow(
            icon = Icons.Rounded.Upload,
            label = "Export Netscape HTML (Browser Compatible)",
            onClick = callbacks.onExportHtml,
        )
        SettingsActionRow(
            icon = Icons.Rounded.Download,
            label = "Import JSON Backup",
            onClick = callbacks.onImportJson,
        )
        SettingsActionRow(
            icon = Icons.Rounded.Download,
            label = "Import Netscape HTML",
            onClick = callbacks.onImportHtml,
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val colors = SmartKlipTheme.colors
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(SmartKlipShapes.Card)
                .background(colors.cardSurface, SmartKlipShapes.Card)
                .border(0.5.dp, colors.hairlineBorder, SmartKlipShapes.Card)
                .padding(16.dp),
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = SmartKlipTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = colors.inkSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val colors = SmartKlipTheme.colors
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(SmartKlipShapes.Pill)
                .clickable(onClick = onClick)
                .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = colors.inkPrimary)
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
    }
}
