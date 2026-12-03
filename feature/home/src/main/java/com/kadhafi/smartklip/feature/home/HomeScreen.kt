package com.kadhafi.smartklip.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import androidx.window.core.layout.WindowWidthSizeClass
import com.kadhafi.smartklip.core.designsystem.components.BookmarkCardModel
import com.kadhafi.smartklip.core.designsystem.components.BookmarkCardShimmer
import com.kadhafi.smartklip.core.designsystem.components.BookmarkStaggeredCard
import com.kadhafi.smartklip.core.designsystem.components.SmartKlipEmptyState
import com.kadhafi.smartklip.core.designsystem.components.SmartKlipPillChip
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipShapes
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipTheme
import com.kadhafi.smartklip.core.model.Bookmark
import com.kadhafi.smartklip.core.model.BookmarkSortOrder
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch

private const val SHIMMER_PLACEHOLDER_COUNT = 4

@Immutable
private data class HomeCallbacks(
    val onQueryChange: (String) -> Unit,
    val onQuickFilterSelected: (HomeQuickFilter) -> Unit,
    val onTagSelected: (String) -> Unit,
    val onClearCollectionFilter: () -> Unit,
    val onSortOrderChange: (BookmarkSortOrder) -> Unit,
    val onToggleLayout: () -> Unit,
    val onBookmarkClick: (Bookmark) -> Unit,
    val onBookmarkLongClick: (Bookmark) -> Unit,
)

@Immutable
private data class ActionSheetCallbacks(
    val onDismiss: () -> Unit,
    val onToggleFavorite: () -> Unit,
    val onToggleRead: () -> Unit,
    val onArchive: () -> Unit,
    val onDelete: () -> Unit,
)

/**
 * Stateful Home feed route connected to [HomeViewModel].
 */
@Composable
fun HomeRoute(
    snackbarHostState: SnackbarHostState,
    onBookmarkClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pagedBookmarks = viewModel.pagedBookmarks.collectAsLazyPagingItems()
    val scope = rememberCoroutineScope()
    var actionTarget by remember { mutableStateOf<Bookmark?>(null) }

    HomeScreen(
        uiState = uiState,
        pagedBookmarks = pagedBookmarks,
        callbacks =
            HomeCallbacks(
                onQueryChange = viewModel::onQueryChange,
                onQuickFilterSelected = viewModel::onQuickFilterSelected,
                onTagSelected = viewModel::onTagSelected,
                onClearCollectionFilter = { viewModel.onCollectionFilterChange(null) },
                onSortOrderChange = viewModel::onSortOrderChange,
                onToggleLayout = viewModel::onToggleLayout,
                onBookmarkClick = { bookmark -> onBookmarkClick(bookmark.id) },
                onBookmarkLongClick = { bookmark -> actionTarget = bookmark },
            ),
        modifier = modifier,
    )

    actionTarget?.let { target ->
        BookmarkQuickActionSheet(
            bookmark = target,
            callbacks =
                ActionSheetCallbacks(
                    onDismiss = { actionTarget = null },
                    onToggleFavorite = {
                        viewModel.toggleFavorite(target)
                        actionTarget = null
                    },
                    onToggleRead = {
                        viewModel.toggleReadStatus(target)
                        actionTarget = null
                    },
                    onArchive = {
                        viewModel.setArchived(target.id, archived = true)
                        actionTarget = null
                        scope.launch {
                            val result =
                                snackbarHostState.showSnackbar(
                                    message = "Archived \"${target.title}\"",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short,
                                )
                            if (result == SnackbarResult.ActionPerformed) {
                                viewModel.setArchived(target.id, archived = false)
                            }
                        }
                    },
                    onDelete = {
                        viewModel.deleteBookmark(target.id)
                        actionTarget = null
                    },
                ),
        )
    }
}

@Composable
private fun HomeScreen(
    uiState: HomeUiState,
    pagedBookmarks: LazyPagingItems<Bookmark>,
    callbacks: HomeCallbacks,
    modifier: Modifier = Modifier,
) {
    val windowWidthClass = currentWindowAdaptiveInfo().windowSizeClass.windowWidthSizeClass
    val columnCount =
        if (!uiState.isGridLayout) {
            1
        } else {
            when (windowWidthClass) {
                WindowWidthSizeClass.COMPACT -> 2
                WindowWidthSizeClass.MEDIUM -> 3
                else -> 4
            }
        }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .statusBarsPadding(),
    ) {
        HomeTopHeader(uiState = uiState, callbacks = callbacks)
        HomeSearchBar(
            query = uiState.query,
            onQueryChange = callbacks.onQueryChange,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )
        HomeFilterChipRow(
            uiState = uiState,
            onQuickFilterSelected = callbacks.onQuickFilterSelected,
            onTagSelected = callbacks.onTagSelected,
        )
        HomePagedFeed(
            columnCount = columnCount,
            pagedBookmarks = pagedBookmarks,
            onBookmarkClick = callbacks.onBookmarkClick,
            onBookmarkLongClick = callbacks.onBookmarkLongClick,
        )
    }
}

@Composable
private fun HomeTopHeader(
    uiState: HomeUiState,
    callbacks: HomeCallbacks,
) {
    val colors = SmartKlipTheme.colors
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 12.dp, top = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = "Smart Klip",
                style = MaterialTheme.typography.displaySmall,
                color = colors.inkPrimary,
            )
            if (uiState.selectedCollectionId != null) {
                Text(
                    text = "Filtered by collection · Tap to clear",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary,
                    modifier = Modifier.clickable(onClick = callbacks.onClearCollectionFilter),
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = callbacks.onToggleLayout) {
                Icon(
                    imageVector = if (uiState.isGridLayout) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                    contentDescription = "Toggle layout",
                    tint = colors.inkPrimary,
                )
            }
            Box {
                IconButton(onClick = { sortMenuExpanded = true }) {
                    Icon(imageVector = Icons.Rounded.Sort, contentDescription = "Sort", tint = colors.inkPrimary)
                }
                SortDropdownMenu(
                    expanded = sortMenuExpanded,
                    currentOrder = uiState.sortOrder,
                    onDismiss = { sortMenuExpanded = false },
                    onSelectOrder = { order ->
                        callbacks.onSortOrderChange(order)
                        sortMenuExpanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun SortDropdownMenu(
    expanded: Boolean,
    currentOrder: BookmarkSortOrder,
    onDismiss: () -> Unit,
    onSelectOrder: (BookmarkSortOrder) -> Unit,
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        BookmarkSortOrder.entries.forEach { option ->
            val label =
                when (option) {
                    BookmarkSortOrder.NEWEST_FIRST -> "Newest First"
                    BookmarkSortOrder.OLDEST_FIRST -> "Oldest First"
                    BookmarkSortOrder.UNREAD_FIRST -> "Unread First"
                }
            DropdownMenuItem(
                text = { Text(text = if (option == currentOrder) "✓ $label" else label) },
                onClick = { onSelectOrder(option) },
            )
        }
    }
}

@Composable
private fun HomeSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SmartKlipTheme.colors
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(SmartKlipShapes.Pill)
                .background(colors.cardSurface)
                .border(0.5.dp, colors.hairlineBorder, SmartKlipShapes.Pill)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = colors.inkSecondary,
            modifier = Modifier.size(18.dp),
        )
        Box(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
            if (query.isEmpty()) {
                Text(
                    text = "Search titles, domains, or notes...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.inkPrimary),
                cursorBrush = SolidColor(colors.inkPrimary),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Clear search",
                tint = colors.inkSecondary,
                modifier = Modifier.size(18.dp).clickable { onQueryChange("") },
            )
        }
    }
}

@Composable
private fun HomeFilterChipRow(
    uiState: HomeUiState,
    onQuickFilterSelected: (HomeQuickFilter) -> Unit,
    onTagSelected: (String) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(HomeQuickFilter.entries, key = { it.name }) { filter ->
            SmartKlipPillChip(
                label = filter.label,
                selected = uiState.selectedTagId == null && uiState.quickFilter == filter,
                onClick = { onQuickFilterSelected(filter) },
            )
        }
        items(uiState.tags, key = { it.id }) { tag ->
            SmartKlipPillChip(
                label = "#${tag.name}",
                selected = uiState.selectedTagId == tag.id,
                onClick = { onTagSelected(tag.id) },
            )
        }
    }
}

@Composable
private fun HomePagedFeed(
    columnCount: Int,
    pagedBookmarks: LazyPagingItems<Bookmark>,
    onBookmarkClick: (Bookmark) -> Unit,
    onBookmarkLongClick: (Bookmark) -> Unit,
) {
    val refreshState = pagedBookmarks.loadState.refresh
    when {
        refreshState is LoadState.Loading && pagedBookmarks.itemCount == 0 -> {
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(columnCount),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalItemSpacing = 12.dp,
                modifier = Modifier.fillMaxSize(),
            ) {
                items(SHIMMER_PLACEHOLDER_COUNT) { BookmarkCardShimmer() }
            }
        }
        pagedBookmarks.itemCount == 0 -> {
            SmartKlipEmptyState(
                title = "No klips yet",
                subtitle = "Tap + below or share any link from Chrome, YouTube, or X to save it offline.",
                modifier = Modifier.fillMaxSize(),
            )
        }
        else -> {
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(columnCount),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalItemSpacing = 12.dp,
                modifier = Modifier.fillMaxSize(),
            ) {
                items(
                    count = pagedBookmarks.itemCount,
                    key = pagedBookmarks.itemKey { it.id },
                    contentType = { "bookmark_card" },
                ) { index ->
                    val bookmark = pagedBookmarks[index]
                    if (bookmark != null) {
                        BookmarkStaggeredCard(
                            item = bookmark.toCardModel(),
                            onClick = { onBookmarkClick(bookmark) },
                            onLongClick = { onBookmarkLongClick(bookmark) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookmarkQuickActionSheet(
    bookmark: Bookmark,
    callbacks: ActionSheetCallbacks,
) {
    val colors = SmartKlipTheme.colors
    ModalBottomSheet(
        onDismissRequest = callbacks.onDismiss,
        shape = SmartKlipShapes.Sheet,
        containerColor = colors.cardSurface,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                text = bookmark.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary,
                maxLines = 2,
            )
            Spacer(modifier = Modifier.height(16.dp))
            ActionSheetRow(
                icon = if (bookmark.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                label = if (bookmark.isFavorite) "Remove from Favorites" else "Add to Favorites",
                onClick = callbacks.onToggleFavorite,
            )
            ActionSheetRow(
                icon = Icons.Rounded.DoneAll,
                label = if (bookmark.isRead) "Mark as Unread" else "Mark as Read",
                onClick = callbacks.onToggleRead,
            )
            ActionSheetRow(icon = Icons.Rounded.Archive, label = "Archive Klip", onClick = callbacks.onArchive)
            ActionSheetRow(
                icon = Icons.Rounded.DeleteOutline,
                label = "Delete Permanently",
                onClick = callbacks.onDelete,
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ActionSheetRow(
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
                .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = colors.inkPrimary)
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
    }
}

private fun Bookmark.toCardModel(): BookmarkCardModel =
    BookmarkCardModel(
        id = id,
        title = title,
        domain = domain,
        readTimeLabel = "$estimatedReadMinutes min",
        tags = tags.map { it.name }.toImmutableList(),
        isFavorite = isFavorite,
        isRead = isRead,
        imageUrl = imageUrl,
    )
