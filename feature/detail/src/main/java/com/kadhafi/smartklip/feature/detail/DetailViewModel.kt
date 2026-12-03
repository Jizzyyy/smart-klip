package com.kadhafi.smartklip.feature.detail

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kadhafi.smartklip.core.domain.BookmarkRepository
import com.kadhafi.smartklip.core.model.Bookmark
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val STOP_TIMEOUT_MS = 5_000L
private const val DEFAULT_READER_FONT_SP = 16
private const val MIN_READER_FONT_SP = 14
private const val MAX_READER_FONT_SP = 22

/**
 * Immutable UI state for the Bookmark Detail & Offline Reader screen.
 */
@Immutable
data class DetailUiState(
    val bookmark: Bookmark? = null,
    val notesDraft: String = "",
    val isReaderMode: Boolean = false,
    val readerFontSizeSp: Int = DEFAULT_READER_FONT_SP,
    val isLoading: Boolean = true,
)

private data class DetailLocalState(
    val notesDraft: String? = null,
    val isReaderMode: Boolean = false,
    val readerFontSizeSp: Int = DEFAULT_READER_FONT_SP,
)

/**
 * Manages bookmark detail state, personal notes, reader mode preferences, and actions.
 */
@HiltViewModel
class DetailViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val repository: BookmarkRepository,
    ) : ViewModel() {
        private val bookmarkId: String = checkNotNull(savedStateHandle[BOOKMARK_ID_ARG])
        private val localState = MutableStateFlow(DetailLocalState())

        val uiState: StateFlow<DetailUiState> =
            combine(
                repository.observeBookmarkById(bookmarkId),
                localState,
            ) { bookmark, local ->
                DetailUiState(
                    bookmark = bookmark,
                    notesDraft = local.notesDraft ?: bookmark?.notes.orEmpty(),
                    isReaderMode = local.isReaderMode,
                    readerFontSizeSp = local.readerFontSizeSp,
                    isLoading = false,
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = DetailUiState(),
            )

        fun toggleFavorite() {
            val current = uiState.value.bookmark ?: return
            viewModelScope.launch {
                repository.setFavorite(id = current.id, isFavorite = !current.isFavorite)
            }
        }

        fun toggleReadStatus() {
            val current = uiState.value.bookmark ?: return
            viewModelScope.launch {
                repository.setReadStatus(id = current.id, isRead = !current.isRead)
            }
        }

        fun toggleReaderMode() {
            localState.update { it.copy(isReaderMode = !it.isReaderMode) }
        }

        fun adjustReaderFontSize(deltaSp: Int) {
            localState.update { state ->
                val clamped = (state.readerFontSizeSp + deltaSp).coerceIn(MIN_READER_FONT_SP, MAX_READER_FONT_SP)
                state.copy(readerFontSizeSp = clamped)
            }
        }

        fun onNotesChange(value: String) {
            localState.update { it.copy(notesDraft = value) }
        }

        fun saveNotes() {
            val current = uiState.value.bookmark ?: return
            val trimmed = uiState.value.notesDraft.trim().takeIf { it.isNotEmpty() }
            viewModelScope.launch {
                repository.updateNotes(id = current.id, notes = trimmed)
            }
        }

        fun deleteBookmark(onDeleted: () -> Unit) {
            val current = uiState.value.bookmark ?: return
            viewModelScope.launch {
                repository.deleteBookmark(current.id)
                onDeleted()
            }
        }

        companion object {
            const val BOOKMARK_ID_ARG = "bookmarkId"
        }
    }
