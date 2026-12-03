package com.kadhafi.smartklip.feature.quicksave

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kadhafi.smartklip.core.designsystem.components.SmartKlipPillChip
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipShapes
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipTheme

/**
 * Reusable Glass-styled Quick Save bottom sheet used both in-app and in ShareReceiverActivity.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickSaveSheet(
    onDismiss: () -> Unit,
    onSaved: (alreadyExisted: Boolean) -> Unit,
    initialSharedText: String? = null,
    viewModel: QuickSaveViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current
    val colors = SmartKlipTheme.colors

    LaunchedEffect(initialSharedText) {
        if (!initialSharedText.isNullOrBlank()) {
            viewModel.prefillSharedText(initialSharedText)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                QuickSaveEvent.Saved -> onSaved(false)
                QuickSaveEvent.AlreadyExists -> onSaved(true)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            viewModel.resetForm()
            onDismiss()
        },
        shape = SmartKlipShapes.Sheet,
        containerColor = colors.cardSurface,
    ) {
        QuickSaveFormContent(
            uiState = uiState,
            onPasteClick = {
                clipboard.getText()?.text?.let(viewModel::prefillSharedText)
            },
            onUrlChange = viewModel::onUrlChange,
            onTitleChange = viewModel::onTitleChange,
            onTagsChange = viewModel::onTagsChange,
            onNotesChange = viewModel::onNotesChange,
            onSelectCollection = viewModel::onSelectCollection,
            onSaveClick = viewModel::save,
        )
    }
}

@Composable
private fun QuickSaveFormContent(
    uiState: QuickSaveUiState,
    onPasteClick: () -> Unit,
    onUrlChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onTagsChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onSelectCollection: (String?) -> Unit,
    onSaveClick: () -> Unit,
) {
    val colors = SmartKlipTheme.colors

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Quick Klip",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary,
            )
            TextButton(onClick = onPasteClick) {
                Text(text = "Paste URL", color = colors.inkPrimary)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = uiState.urlInput,
            onValueChange = onUrlChange,
            label = { Text("Link URL") },
            placeholder = { Text("https://...") },
            singleLine = true,
            isError = uiState.errorMessage != null,
            supportingText = uiState.errorMessage?.let { msg -> { Text(msg) } },
            shape = SmartKlipShapes.CardInnerMedia,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = uiState.titleInput,
            onValueChange = onTitleChange,
            label = { Text("Title (optional — auto-fetched if empty)") },
            singleLine = true,
            shape = SmartKlipShapes.CardInnerMedia,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = uiState.tagsInput,
            onValueChange = onTagsChange,
            label = { Text("Tags (comma separated)") },
            placeholder = { Text("compose, design") },
            singleLine = true,
            shape = SmartKlipShapes.CardInnerMedia,
            modifier = Modifier.fillMaxWidth(),
        )

        if (uiState.collections.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(uiState.collections, key = { it.id }) { collection ->
                    SmartKlipPillChip(
                        label = collection.name,
                        selected = uiState.selectedCollectionId == collection.id,
                        onClick = { onSelectCollection(collection.id) },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = uiState.notesInput,
            onValueChange = onNotesChange,
            label = { Text("Quick note (optional)") },
            maxLines = 3,
            shape = SmartKlipShapes.CardInnerMedia,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onSaveClick,
            enabled = !uiState.isSaving && uiState.urlInput.isNotBlank(),
            shape = SmartKlipShapes.Pill,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = colors.accentPillBg,
                    contentColor = colors.accentPillInk,
                ),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(50.dp),
        ) {
            Text(
                text = if (uiState.isSaving) "Saving..." else "Save Klip",
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}
