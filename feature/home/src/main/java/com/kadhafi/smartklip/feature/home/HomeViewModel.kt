package com.kadhafi.smartklip.feature.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.kadhafi.smartklip.core.domain.BookmarkRepository
import com.kadhafi.smartklip.core.model.Bookmark
import com.kadhafi.smartklip.core.model.BookmarkFilter
import com.kadhafi.smartklip.core.model.BookmarkSortOrder
import com.kadhafi.smartklip.core.model.Tag
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val SEARCH_DEBOUNCE_MS = 250L
private const val STOP_TIMEOUT_MS = 5_000L

/**
 * Primary pill filter selections in the Home feed.
 */
enum class HomeQuickFilter(val label: String) {
    ALL("All"),
    UNREAD("Unread"),
    FAVORITES("Favorites"),
}

/**
 * Immutable UI state for the Home bookmark feed.
 */
@Immutable
data class HomeUiState(
    val query: String = "",
    val quickFilter: HomeQuickFilter = HomeQuickFilter.ALL,
    val selectedTagId: String? = null,
    val selectedCollectionId: String? = null,
    val sortOrder: BookmarkSortOrder = BookmarkSortOrder.NEWEST_FIRST,
    val isGridLayout: Boolean = true,
    val tags: ImmutableList<Tag> = persistentListOf(),
)

/**
 * Drives the paged, FTS4-searchable bookmark feed and quick card actions.
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val repository: BookmarkRepository,
    ) : ViewModel() {
        private val filterState = MutableStateFlow(HomeUiState())

        val uiState: StateFlow<HomeUiState> =
            combine(
                filterState,
                repository.observeTags(),
            ) { state, tags ->
                state.copy(tags = tags.toImmutableList())
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = HomeUiState(),
            )

        val pagedBookmarks: Flow<PagingData<Bookmark>> =
            filterState
                .map { state ->
                    BookmarkFilter(
                        query = state.query,
                        collectionId = state.selectedCollectionId,
                        tagId = state.selectedTagId,
                        onlyFavorites = state.quickFilter == HomeQuickFilter.FAVORITES,
                        onlyUnread = state.quickFilter == HomeQuickFilter.UNREAD,
                        includeArchived = false,
                        sortOrder = state.sortOrder,
                    )
                }
                .distinctUntilChanged()
                .debounce(SEARCH_DEBOUNCE_MS)
                .flatMapLatest { filter -> repository.observePagedBookmarks(filter) }
                .cachedIn(viewModelScope)

        fun onQueryChange(newQuery: String) {
            filterState.update { it.copy(query = newQuery) }
        }

        fun onQuickFilterSelected(filter: HomeQuickFilter) {
            filterState.update { it.copy(quickFilter = filter, selectedTagId = null) }
        }

        fun onTagSelected(tagId: String?) {
            filterState.update {
                val nextTagId = if (it.selectedTagId == tagId) null else tagId
                it.copy(selectedTagId = nextTagId, quickFilter = HomeQuickFilter.ALL)
            }
        }

        fun onCollectionFilterChange(collectionId: String?) {
            filterState.update { it.copy(selectedCollectionId = collectionId) }
        }

        fun onSortOrderChange(sortOrder: BookmarkSortOrder) {
            filterState.update { it.copy(sortOrder = sortOrder) }
        }

        fun onToggleLayout() {
            filterState.update { it.copy(isGridLayout = !it.isGridLayout) }
        }

        fun toggleFavorite(bookmark: Bookmark) {
            viewModelScope.launch {
                repository.setFavorite(id = bookmark.id, isFavorite = !bookmark.isFavorite)
            }
        }

        fun toggleReadStatus(bookmark: Bookmark) {
            viewModelScope.launch {
                repository.setReadStatus(id = bookmark.id, isRead = !bookmark.isRead)
            }
        }

        fun archiveBookmark(id: String) {
            viewModelScope.launch {
                repository.setArchived(id = id, isArchived = true)
            }
        }

        fun restoreFromArchive(id: String) {
            viewModelScope.launch {
                repository.setArchived(id = id, isArchived = false)
            }
        }

        fun deleteBookmark(id: String) {
            viewModelScope.launch {
                repository.deleteBookmark(id)
            }
        }
    }
