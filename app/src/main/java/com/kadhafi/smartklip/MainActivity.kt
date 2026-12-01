package com.kadhafi.smartklip

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowWidthSizeClass
import com.kadhafi.smartklip.core.designsystem.components.BookmarkCardModel
import com.kadhafi.smartklip.core.designsystem.components.BookmarkStaggeredCard
import com.kadhafi.smartklip.core.designsystem.components.SmartKlipAdaptiveScaffold
import com.kadhafi.smartklip.core.designsystem.components.SmartKlipDestination
import com.kadhafi.smartklip.core.designsystem.components.SmartKlipEmptyState
import com.kadhafi.smartklip.core.designsystem.components.SmartKlipPillChip
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipShapes
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.collections.immutable.persistentListOf

private val SampleFilters = persistentListOf("All", "Favorites", "Compose", "Design")

private val SampleBookmarks =
    persistentListOf(
        BookmarkCardModel(
            id = "1",
            title = "Designing Quiet Luxury Interfaces in Jetpack Compose",
            domain = "android.dev",
            readTimeLabel = "4 min",
            tags = persistentListOf("Compose", "Design"),
            isFavorite = true,
            mediaAspectRatio = 1.25f,
            placeholderTint = Color(0xFFE7E2D8),
        ),
        BookmarkCardModel(
            id = "2",
            title = "Offline-First Architecture with Room FTS4 and Paging 3",
            domain = "kotlinlang.org",
            readTimeLabel = "7 min",
            tags = persistentListOf("Compose"),
            isFavorite = false,
            mediaAspectRatio = 1.55f,
            placeholderTint = Color(0xFFDDE3DF),
        ),
        BookmarkCardModel(
            id = "3",
            title = "Adaptive Layouts & WindowSizeClass Guide",
            domain = "developer.android.com",
            readTimeLabel = "5 min",
            tags = persistentListOf("Design"),
            isFavorite = true,
            mediaAspectRatio = 1.15f,
            placeholderTint = Color(0xFFE6DDD6),
        ),
        BookmarkCardModel(
            id = "4",
            title = "Haze: Efficient Real-Time Glassmorphism for Compose",
            domain = "github.com",
            readTimeLabel = "3 min",
            tags = persistentListOf("Compose", "Design"),
            isFavorite = false,
            mediaAspectRatio = 1.4f,
            placeholderTint = Color(0xFFDFDFEA),
        ),
    )

/**
 * Main host activity for Smart Klip with edge-to-edge rendering enabled.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var reduceGlass by rememberSaveable { mutableStateOf(false) }
            SmartKlipTheme(reduceGlassEffect = reduceGlass) {
                SmartKlipShell(
                    reduceGlass = reduceGlass,
                    onToggleReduceGlass = { reduceGlass = it },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SmartKlipShell(
    reduceGlass: Boolean,
    onToggleReduceGlass: (Boolean) -> Unit,
) {
    var selectedDestination by rememberSaveable { mutableStateOf(SmartKlipDestination.Bookmarks) }
    var selectedFilter by rememberSaveable { mutableStateOf("All") }
    var showQuickAddSheet by rememberSaveable { mutableStateOf(false) }

    SmartKlipAdaptiveScaffold(
        selectedDestination = selectedDestination,
        onSelectDestination = { selectedDestination = it },
        onQuickAddClick = { showQuickAddSheet = true },
    ) {
        when (selectedDestination) {
            SmartKlipDestination.Bookmarks -> {
                BookmarksShowcaseContent(
                    selectedFilter = selectedFilter,
                    onSelectFilter = { selectedFilter = it },
                )
            }
            SmartKlipDestination.Collections -> {
                SmartKlipEmptyState(
                    title = "Collections Coming in Phase 4",
                    subtitle = "Folder visual dengan kolase preview dan aturan auto-tag akan hadir di sini.",
                    modifier = Modifier.fillMaxSize(),
                )
            }
            SmartKlipDestination.Settings -> {
                SettingsShowcaseContent(
                    reduceGlass = reduceGlass,
                    onToggleReduceGlass = onToggleReduceGlass,
                )
            }
        }
    }

    if (showQuickAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQuickAddSheet = false },
            shape = SmartKlipShapes.Sheet,
            containerColor = SmartKlipTheme.colors.cardSurface,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
            ) {
                Text(
                    text = "Quick Klip",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SmartKlipTheme.colors.inkPrimary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Share Sheet & input URL instan akan dihubungkan ke Room + WorkManager pada Phase 2–4.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SmartKlipTheme.colors.inkSecondary,
                )
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun BookmarksShowcaseContent(
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
) {
    val windowWidthClass = currentWindowAdaptiveInfo().windowSizeClass.windowWidthSizeClass
    val columnCount =
        when (windowWidthClass) {
            WindowWidthSizeClass.COMPACT -> 2
            WindowWidthSizeClass.MEDIUM -> 3
            else -> 4
        }

    val visibleBookmarks =
        remember(selectedFilter) {
            when (selectedFilter) {
                "All" -> SampleBookmarks
                "Favorites" -> SampleBookmarks.filter { it.isFavorite }
                else -> SampleBookmarks.filter { selectedFilter in it.tags }
            }
        }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .statusBarsPadding(),
    ) {
        BookmarksHeader(count = visibleBookmarks.size)
        FilterPillRow(selectedFilter = selectedFilter, onSelectFilter = onSelectFilter)
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(columnCount),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalItemSpacing = 12.dp,
            modifier = Modifier.fillMaxSize(),
        ) {
            items(visibleBookmarks, key = { it.id }) { item ->
                BookmarkStaggeredCard(item = item, onClick = {})
            }
        }
    }
}

@Composable
private fun BookmarksHeader(count: Int) {
    val colors = SmartKlipTheme.colors
    Text(
        text = stringResource(id = R.string.app_name),
        style = MaterialTheme.typography.displaySmall,
        color = colors.inkPrimary,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp),
    )
    Text(
        text = "$count klips saved",
        style = MaterialTheme.typography.bodyMedium,
        color = colors.inkSecondary,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
    )
}

@Composable
private fun FilterPillRow(
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(SampleFilters, key = { it }) { filter ->
            SmartKlipPillChip(
                label = filter,
                selected = filter == selectedFilter,
                onClick = { onSelectFilter(filter) },
            )
        }
    }
}

@Composable
private fun SettingsShowcaseContent(
    reduceGlass: Boolean,
    onToggleReduceGlass: (Boolean) -> Unit,
) {
    val colors = SmartKlipTheme.colors
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.displaySmall,
            color = colors.inkPrimary,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Reduce Glass Blur Effect",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary,
        )
        Text(
            text = "Gunakan permukaan frosted ringan untuk menghemat baterai",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSecondary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Switch(
            checked = reduceGlass,
            onCheckedChange = onToggleReduceGlass,
        )
    }
}

@PreviewScreenSizes
@PreviewLightDark
@Composable
private fun SmartKlipShellPreview() {
    SmartKlipTheme {
        SmartKlipShell(
            reduceGlass = false,
            onToggleReduceGlass = {},
        )
    }
}
