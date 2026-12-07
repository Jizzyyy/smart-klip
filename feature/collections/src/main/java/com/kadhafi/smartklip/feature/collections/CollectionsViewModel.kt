package com.kadhafi.smartklip.feature.collections

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kadhafi.smartklip.core.domain.BookmarkRepository
import com.kadhafi.smartklip.core.domain.CollectionRepository
import com.kadhafi.smartklip.core.model.CollectionFolder
import com.kadhafi.smartklip.core.model.Tag
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

private const val STOP_TIMEOUT_MS = 5_000L

/**
 * Immutable UI state for the Collections & Tags browser.
 */
@Immutable
data class CollectionsUiState(
    val collections: ImmutableList<CollectionFolder> = persistentListOf(),
    val tags: ImmutableList<Tag> = persistentListOf(),
)

/**
 * Manages visual bookmark collections and tag discovery.
 */
@HiltViewModel
class CollectionsViewModel
    @Inject
    constructor(
        private val collectionRepository: CollectionRepository,
        bookmarkRepository: BookmarkRepository,
    ) : ViewModel() {
        val uiState: StateFlow<CollectionsUiState> =
            combine(
                collectionRepository.observeCollections(),
                bookmarkRepository.observeTags(),
            ) { collections, tags ->
                CollectionsUiState(
                    collections = collections.toImmutableList(),
                    tags = tags.toImmutableList(),
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = CollectionsUiState(),
            )

        fun createCollection(
            name: String,
            isPrivate: Boolean = false,
        ) {
            val trimmed = name.trim()
            if (trimmed.isEmpty()) return

            viewModelScope.launch {
                collectionRepository.upsertCollection(
                    CollectionFolder(
                        id = UUID.randomUUID().toString(),
                        name = trimmed,
                        iconName = if (isPrivate) "lock" else "folder",
                        isPrivate = isPrivate,
                        createdAtEpochMillis = System.currentTimeMillis(),
                    ),
                )
            }
        }

        fun deleteCollection(id: String) {
            viewModelScope.launch {
                collectionRepository.deleteCollection(id)
            }
        }
    }
