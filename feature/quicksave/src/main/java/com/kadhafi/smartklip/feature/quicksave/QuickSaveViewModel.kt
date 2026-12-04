package com.kadhafi.smartklip.feature.quicksave

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kadhafi.smartklip.core.datastore.UserPreferencesDataSource
import com.kadhafi.smartklip.core.domain.CollectionRepository
import com.kadhafi.smartklip.core.domain.SaveBookmarkRequest
import com.kadhafi.smartklip.core.domain.SaveBookmarkResult
import com.kadhafi.smartklip.core.domain.SaveBookmarkUseCase
import com.kadhafi.smartklip.core.domain.UrlSanitizer
import com.kadhafi.smartklip.core.model.CollectionFolder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val STOP_TIMEOUT_MS = 5_000L

/**
 * Immutable UI state for the Quick Save modal sheet.
 */
@Immutable
data class QuickSaveUiState(
    val urlInput: String = "",
    val titleInput: String = "",
    val tagsInput: String = "",
    val notesInput: String = "",
    val selectedCollectionId: String? = null,
    val collections: ImmutableList<CollectionFolder> = persistentListOf(),
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
)

/**
 * One-shot completion events emitted by [QuickSaveViewModel].
 */
sealed interface QuickSaveEvent {
    data object Saved : QuickSaveEvent

    data object AlreadyExists : QuickSaveEvent
}

/**
 * Coordinates Quick Save validation, collection selection, and instant persistence.
 */
@HiltViewModel
class QuickSaveViewModel
    @Inject
    constructor(
        private val saveBookmarkUseCase: SaveBookmarkUseCase,
        private val preferencesDataSource: UserPreferencesDataSource,
        collectionRepository: CollectionRepository,
    ) : ViewModel() {
        private val formState = MutableStateFlow(QuickSaveUiState())
        private val eventsChannel = Channel<QuickSaveEvent>(Channel.BUFFERED)
        val events: Flow<QuickSaveEvent> = eventsChannel.receiveAsFlow()

        val uiState: StateFlow<QuickSaveUiState> =
            combine(
                formState,
                collectionRepository.observeCollections(),
            ) { state, collections ->
                state.copy(collections = collections.toImmutableList())
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = QuickSaveUiState(),
            )

        fun prefillSharedText(rawText: String) {
            val extracted = UrlSanitizer.extractFirstHttpUrl(rawText) ?: rawText.trim()
            formState.update { it.copy(urlInput = extracted, errorMessage = null) }
        }

        fun onUrlChange(value: String) {
            formState.update { it.copy(urlInput = value, errorMessage = null) }
        }

        fun onTitleChange(value: String) {
            formState.update { it.copy(titleInput = value) }
        }

        fun onTagsChange(value: String) {
            formState.update { it.copy(tagsInput = value) }
        }

        fun onNotesChange(value: String) {
            formState.update { it.copy(notesInput = value) }
        }

        fun onSelectCollection(collectionId: String?) {
            formState.update {
                val next = if (it.selectedCollectionId == collectionId) null else collectionId
                it.copy(selectedCollectionId = next)
            }
        }

        fun resetForm() {
            formState.value = QuickSaveUiState()
        }

        fun save() {
            val snapshot = formState.value
            if (snapshot.isSaving) return

            viewModelScope.launch {
                formState.update { it.copy(isSaving = true, errorMessage = null) }
                val manualTags =
                    snapshot.tagsInput
                        .split(',')
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }

                val stripTracking = preferencesDataSource.preferences.first().stripTrackingParams
                val result =
                    saveBookmarkUseCase(
                        SaveBookmarkRequest(
                            rawInput = snapshot.urlInput,
                            customTitle = snapshot.titleInput,
                            notes = snapshot.notesInput,
                            collectionId = snapshot.selectedCollectionId,
                            manualTags = manualTags,
                            stripTrackingParams = stripTracking,
                        ),
                    )

                when (result) {
                    is SaveBookmarkResult.Saved -> {
                        formState.value = QuickSaveUiState()
                        eventsChannel.send(QuickSaveEvent.Saved)
                    }
                    is SaveBookmarkResult.AlreadyExists -> {
                        formState.value = QuickSaveUiState()
                        eventsChannel.send(QuickSaveEvent.AlreadyExists)
                    }
                    SaveBookmarkResult.InvalidUrl -> {
                        formState.update {
                            it.copy(
                                isSaving = false,
                                errorMessage = "Enter a valid http:// or https:// link.",
                            )
                        }
                    }
                }
            }
        }
    }
