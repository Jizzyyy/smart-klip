package com.kadhafi.smartklip.feature.collections

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowWidthSizeClass
import com.kadhafi.smartklip.core.designsystem.components.SmartKlipEmptyState
import com.kadhafi.smartklip.core.designsystem.components.SmartKlipPillChip
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipShapes
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipTheme
import com.kadhafi.smartklip.core.model.CollectionFolder
import com.kadhafi.smartklip.core.model.Tag

@Immutable
private data class CollectionsCallbacks(
    val onNewCollectionClick: () -> Unit,
    val onCollectionClick: (String) -> Unit,
    val onDeleteCollection: (String) -> Unit,
    val onTagClick: (String) -> Unit,
)

/**
 * Stateful Collections route connected to [CollectionsViewModel].
 */
@Composable
fun CollectionsRoute(
    onCollectionClick: (String) -> Unit,
    onTagClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CollectionsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    CollectionsScreen(
        uiState = uiState,
        callbacks =
            CollectionsCallbacks(
                onNewCollectionClick = { showCreateDialog = true },
                onCollectionClick = { folderId ->
                    val folder = uiState.collections.firstOrNull { it.id == folderId }
                    if (folder?.isPrivate == true) {
                        authenticatePrivateCollection(
                            context = context,
                            collectionName = folder.name,
                            onAuthenticated = { onCollectionClick(folderId) },
                        )
                    } else {
                        onCollectionClick(folderId)
                    }
                },
                onDeleteCollection = viewModel::deleteCollection,
                onTagClick = onTagClick,
            ),
        modifier = modifier,
    )

    if (showCreateDialog) {
        CreateCollectionDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, isPrivate ->
                viewModel.createCollection(name = name, isPrivate = isPrivate)
                showCreateDialog = false
            },
        )
    }
}

@Composable
private fun CollectionsScreen(
    uiState: CollectionsUiState,
    callbacks: CollectionsCallbacks,
    modifier: Modifier = Modifier,
) {
    val windowWidthClass = currentWindowAdaptiveInfo().windowSizeClass.windowWidthSizeClass
    val columnCount =
        when (windowWidthClass) {
            WindowWidthSizeClass.COMPACT -> 2
            WindowWidthSizeClass.MEDIUM -> 3
            else -> 4
        }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .statusBarsPadding(),
    ) {
        CollectionsHeader(onNewCollectionClick = callbacks.onNewCollectionClick)

        if (uiState.collections.isEmpty() && uiState.tags.isEmpty()) {
            SmartKlipEmptyState(
                title = "Organize your klips",
                subtitle = "Create a visual collection folder or save a link to auto-generate tags.",
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columnCount),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(uiState.collections, key = { it.id }) { folder ->
                    CollectionFolderCard(
                        folder = folder,
                        onClick = { callbacks.onCollectionClick(folder.id) },
                        onDeleteClick = { callbacks.onDeleteCollection(folder.id) },
                    )
                }

                if (uiState.tags.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        TagBrowserSection(tags = uiState.tags, onTagClick = callbacks.onTagClick)
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionsHeader(onNewCollectionClick: () -> Unit) {
    val colors = SmartKlipTheme.colors
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Collections",
            style = MaterialTheme.typography.displaySmall,
            color = colors.inkPrimary,
        )
        Button(
            onClick = onNewCollectionClick,
            shape = SmartKlipShapes.Pill,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = colors.accentPillBg,
                    contentColor = colors.accentPillInk,
                ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(text = "New", modifier = Modifier.padding(start = 4.dp))
        }
    }
}

@Composable
private fun CollectionFolderCard(
    folder: CollectionFolder,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val colors = SmartKlipTheme.colors
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(SmartKlipShapes.Card)
                .background(colors.cardSurface, SmartKlipShapes.Card)
                .border(0.5.dp, colors.hairlineBorder, SmartKlipShapes.Card)
                .clickable(onClick = onClick)
                .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(SmartKlipShapes.Pill)
                        .background(colors.cardSurfaceAlt),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (folder.isPrivate) Icons.Rounded.Lock else Icons.Rounded.Folder,
                    contentDescription = null,
                    tint = colors.inkPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete collection",
                    tint = colors.inkSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = folder.name,
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagBrowserSection(
    tags: List<Tag>,
    onTagClick: (String) -> Unit,
) {
    val colors = SmartKlipTheme.colors
    Column(modifier = Modifier.padding(top = 12.dp, start = 4.dp, end = 4.dp)) {
        Text(
            text = "Tags",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.inkPrimary,
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            tags.forEach { tag ->
                SmartKlipPillChip(
                    label = "#${tag.name}",
                    selected = false,
                    onClick = { onTagClick(tag.id) },
                )
            }
        }
    }
}

@Composable
private fun CreateCollectionDialog(
    onDismiss: () -> Unit,
    onCreate: (String, Boolean) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var isPrivate by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Collection") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Collection name") },
                    singleLine = true,
                    shape = SmartKlipShapes.CardInnerMedia,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "Lock with Biometrics", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreate(name, isPrivate) }, enabled = name.isNotBlank()) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
