package com.kadhafi.smartklip.feature.settings

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kadhafi.smartklip.core.datastore.ThemeMode
import com.kadhafi.smartklip.core.datastore.UserPreferences
import com.kadhafi.smartklip.core.datastore.UserPreferencesDataSource
import com.kadhafi.smartklip.core.domain.BackupFormat
import com.kadhafi.smartklip.core.domain.BookmarkBackupRepository
import com.kadhafi.smartklip.core.domain.CloudSyncCoordinator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val STOP_TIMEOUT_MS = 5_000L

/**
 * Manages persisted user preferences, BYOK Gemini key, Cloud Sync, and SAF backup export/import.
 */
@HiltViewModel
class SettingsViewModel
    @Inject
    constructor(
        private val preferencesDataSource: UserPreferencesDataSource,
        private val backupRepository: BookmarkBackupRepository,
        private val cloudSyncCoordinator: CloudSyncCoordinator,
    ) : ViewModel() {
        private val messageChannel = Channel<String>(Channel.BUFFERED)
        val messages: Flow<String> = messageChannel.receiveAsFlow()

        val uiState: StateFlow<UserPreferences> =
            preferencesDataSource.preferences.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UserPreferences(),
            )

        fun setThemeMode(mode: ThemeMode) {
            viewModelScope.launch { preferencesDataSource.setThemeMode(mode) }
        }

        fun setReduceGlassEffect(enabled: Boolean) {
            viewModelScope.launch { preferencesDataSource.setReduceGlassEffect(enabled) }
        }

        fun setStripTrackingParams(enabled: Boolean) {
            viewModelScope.launch { preferencesDataSource.setStripTrackingParams(enabled) }
        }

        fun setGeminiApiKey(apiKey: String?) {
            viewModelScope.launch {
                preferencesDataSource.setGeminiApiKey(apiKey)
                val msg = if (apiKey.isNullOrBlank()) "Gemini API key cleared" else "Gemini API key saved"
                messageChannel.send(msg)
            }
        }

        fun syncNow() {
            viewModelScope.launch {
                val summary = runCatching { cloudSyncCoordinator.syncNow() }.getOrNull()
                val msg =
                    if (summary != null) {
                        "Synced: ${summary.pushedCount} pushed, ${summary.pulledCount} pulled"
                    } else {
                        "Cloud sync failed"
                    }
                messageChannel.send(msg)
            }
        }

        fun exportBackup(
            contentResolver: ContentResolver,
            uri: Uri,
            format: BackupFormat,
        ) {
            viewModelScope.launch {
                val success =
                    runCatching {
                        val content = backupRepository.exportBookmarks(format)
                        withContext(Dispatchers.IO) {
                            contentResolver.openOutputStream(uri)?.use { stream ->
                                stream.write(content.toByteArray(Charsets.UTF_8))
                            }
                        }
                    }.isSuccess
                messageChannel.send(
                    if (success) "Backup exported successfully" else "Failed to export backup",
                )
            }
        }

        fun importBackup(
            contentResolver: ContentResolver,
            uri: Uri,
            format: BackupFormat,
        ) {
            viewModelScope.launch {
                val summary =
                    runCatching {
                        val raw =
                            withContext(Dispatchers.IO) {
                                contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                            }.orEmpty()
                        backupRepository.importBookmarks(rawContent = raw, format = format)
                    }.getOrNull()

                val msg =
                    if (summary != null) {
                        "Imported ${summary.importedCount} klips (${summary.skippedDuplicates} duplicates skipped)"
                    } else {
                        "Failed to import backup"
                    }
                messageChannel.send(msg)
            }
        }
    }
