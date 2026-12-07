package com.kadhafi.smartklip.feature.detail

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kadhafi.smartklip.core.designsystem.components.SmartKlipEmptyState
import com.kadhafi.smartklip.core.designsystem.components.SmartKlipPillChip
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipShapes
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipTheme
import com.kadhafi.smartklip.core.model.Bookmark
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze

private const val READER_LINE_HEIGHT_OFFSET = 8

@Immutable
private data class DetailCallbacks(
    val onBackClick: () -> Unit,
    val onToggleFavorite: () -> Unit,
    val onToggleReadStatus: () -> Unit,
    val onShareClick: () -> Unit,
    val onOpenLinkClick: () -> Unit,
    val onToggleReaderMode: () -> Unit,
    val onAdjustFontSize: (Int) -> Unit,
    val onSummarizeWithAi: () -> Unit,
    val onNotesChange: (String) -> Unit,
    val onSaveNotes: () -> Unit,
    val onDeleteClick: () -> Unit,
)

/**
 * Stateful Detail & Offline Reader route connected to [DetailViewModel].
 */
@Composable
fun DetailRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val colors = SmartKlipTheme.colors

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(colors.canvasBackground),
        contentAlignment = Alignment.TopCenter,
    ) {
        val bookmark = uiState.bookmark
        when {
            uiState.isLoading -> Unit
            bookmark == null -> {
                SmartKlipEmptyState(
                    title = "Klip not found",
                    subtitle = "This bookmark may have been deleted.",
                    modifier = Modifier.fillMaxSize(),
                )
            }
            else -> {
                DetailScreen(
                    bookmark = bookmark,
                    uiState = uiState,
                    callbacks =
                        DetailCallbacks(
                            onBackClick = onBackClick,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onToggleReadStatus = viewModel::toggleReadStatus,
                            onShareClick = { shareBookmark(context, bookmark) },
                            onOpenLinkClick = { openInCustomTabs(context, bookmark.url) },
                            onToggleReaderMode = viewModel::toggleReaderMode,
                            onAdjustFontSize = viewModel::adjustReaderFontSize,
                            onSummarizeWithAi = viewModel::summarizeWithAi,
                            onNotesChange = viewModel::onNotesChange,
                            onSaveNotes = viewModel::saveNotes,
                            onDeleteClick = { viewModel.deleteBookmark(onBackClick) },
                        ),
                )
            }
        }
    }
}

@Composable
private fun DetailScreen(
    bookmark: Bookmark,
    uiState: DetailUiState,
    callbacks: DetailCallbacks,
) {
    val hazeState = remember { HazeState() }
    val scrollState = rememberScrollState()

    Box(
        modifier =
            Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .haze(state = hazeState)
                    .verticalScroll(scrollState)
                    .navigationBarsPadding()
                    .padding(bottom = 32.dp),
        ) {
            DetailHeroSection(imageUrl = bookmark.imageUrl, title = bookmark.title)
            DetailBodyContent(
                bookmark = bookmark,
                uiState = uiState,
                callbacks = callbacks,
            )
        }

        DetailFloatingTopBar(
            hazeState = hazeState,
            isFavorite = bookmark.isFavorite,
            onBackClick = callbacks.onBackClick,
            onToggleFavorite = callbacks.onToggleFavorite,
            onShareClick = callbacks.onShareClick,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailBodyContent(
    bookmark: Bookmark,
    uiState: DetailUiState,
    callbacks: DetailCallbacks,
) {
    val colors = SmartKlipTheme.colors
    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
        Text(
            text = "${bookmark.domain} · ${bookmark.estimatedReadMinutes} min read",
            style = MaterialTheme.typography.labelLarge,
            color = colors.inkSecondary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = bookmark.title,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.inkPrimary,
        )
        bookmark.description?.let { desc ->
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = desc, style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
        }
        if (bookmark.tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                bookmark.tags.forEach { tag ->
                    SmartKlipPillChip(label = "#${tag.name}", selected = false, onClick = {})
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        DetailActionButtonsRow(
            hasReaderContent = !bookmark.readerContent.isNullOrBlank(),
            uiState = uiState,
            isRead = bookmark.isRead,
            callbacks = callbacks,
        )
        if (uiState.isReaderMode && !bookmark.readerContent.isNullOrBlank()) {
            OfflineReaderCard(
                content = bookmark.readerContent.orEmpty(),
                fontSizeSp = uiState.readerFontSizeSp,
                onAdjustFontSize = callbacks.onAdjustFontSize,
            )
        }
        PersonalNotesSection(
            notesDraft = uiState.notesDraft,
            onNotesChange = callbacks.onNotesChange,
            onSaveNotes = callbacks.onSaveNotes,
            onDeleteClick = callbacks.onDeleteClick,
        )
    }
}

@Composable
private fun DetailActionButtonsRow(
    hasReaderContent: Boolean,
    uiState: DetailUiState,
    isRead: Boolean,
    callbacks: DetailCallbacks,
) {
    val colors = SmartKlipTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = callbacks.onOpenLinkClick,
            shape = SmartKlipShapes.Pill,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = colors.accentPillBg,
                    contentColor = colors.accentPillInk,
                ),
            modifier = Modifier.fillMaxWidth().height(50.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Text(text = "Open Link", modifier = Modifier.padding(start = 8.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (hasReaderContent) {
                SmartKlipPillChip(
                    label = if (uiState.isReaderMode) "Hide Reader" else "Clean Reader",
                    selected = uiState.isReaderMode,
                    onClick = callbacks.onToggleReaderMode,
                    modifier = Modifier.weight(1f),
                )
            }
            SmartKlipPillChip(
                label = if (isRead) "Read ✓" else "Mark Read",
                selected = isRead,
                onClick = callbacks.onToggleReadStatus,
                modifier = Modifier.weight(1f),
            )
            if (uiState.hasGeminiKey && hasReaderContent) {
                SmartKlipPillChip(
                    label = if (uiState.isSummarizing) "Thinking..." else "AI Summary",
                    selected = false,
                    onClick = callbacks.onSummarizeWithAi,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun OfflineReaderCard(
    content: String,
    fontSizeSp: Int,
    onAdjustFontSize: (Int) -> Unit,
) {
    val colors = SmartKlipTheme.colors
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 18.dp)
                .clip(SmartKlipShapes.Card)
                .background(colors.cardSurface)
                .padding(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = null,
                    tint = colors.inkPrimary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Offline Reader",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            Row {
                TextButton(onClick = { onAdjustFontSize(-2) }) { Text("A-") }
                TextButton(onClick = { onAdjustFontSize(2) }) { Text("A+") }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = content,
            style =
                MaterialTheme.typography.bodyMedium.copy(
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp + READER_LINE_HEIGHT_OFFSET).sp,
                ),
            color = colors.inkPrimary,
        )
    }
}

@Composable
private fun PersonalNotesSection(
    notesDraft: String,
    onNotesChange: (String) -> Unit,
    onSaveNotes: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val colors = SmartKlipTheme.colors
    Spacer(modifier = Modifier.height(24.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = "Personal Notes", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
        TextButton(onClick = onSaveNotes) {
            Icon(imageVector = Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(text = "Save", modifier = Modifier.padding(start = 4.dp))
        }
    }
    OutlinedTextField(
        value = notesDraft,
        onValueChange = onNotesChange,
        placeholder = { Text("Add highlights or personal thoughts...") },
        minLines = 3,
        shape = SmartKlipShapes.CardInnerMedia,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(20.dp))
    TextButton(onClick = onDeleteClick) {
        Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = null,
            tint = colors.inkSecondary,
            modifier = Modifier.size(18.dp),
        )
        Text(text = "Delete Klip", color = colors.inkSecondary, modifier = Modifier.padding(start = 6.dp))
    }
}

private fun openInCustomTabs(
    context: Context,
    url: String,
) {
    runCatching {
        CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(url))
    }
}

private fun shareBookmark(
    context: Context,
    bookmark: Bookmark,
) {
    val intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, bookmark.title)
            putExtra(Intent.EXTRA_TEXT, "${bookmark.title}\n${bookmark.url}")
        }
    context.startActivity(Intent.createChooser(intent, "Share Klip"))
}
