package com.kadhafi.smartklip

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kadhafi.smartklip.core.designsystem.components.SmartKlipAdaptiveScaffold
import com.kadhafi.smartklip.core.designsystem.components.SmartKlipDestination
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipTheme
import com.kadhafi.smartklip.feature.collections.CollectionsRoute
import com.kadhafi.smartklip.feature.detail.DetailRoute
import com.kadhafi.smartklip.feature.detail.DetailViewModel
import com.kadhafi.smartklip.feature.home.HomeRoute
import com.kadhafi.smartklip.feature.home.HomeViewModel
import com.kadhafi.smartklip.feature.quicksave.QuickSaveSheet
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

private const val ROUTE_MAIN = "main"
private const val ROUTE_DETAIL_PATTERN = "detail/{${DetailViewModel.BOOKMARK_ID_ARG}}"

/**
 * Main host activity for Smart Klip with edge-to-edge rendering and adaptive navigation.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var reduceGlass by rememberSaveable { mutableStateOf(false) }
            SmartKlipTheme(reduceGlassEffect = reduceGlass) {
                SmartKlipRoot(
                    reduceGlass = reduceGlass,
                    onToggleReduceGlass = { reduceGlass = it },
                )
            }
        }
    }
}

@Composable
private fun SmartKlipRoot(
    reduceGlass: Boolean,
    onToggleReduceGlass: (Boolean) -> Unit,
) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = ROUTE_MAIN) {
        composable(ROUTE_MAIN) {
            MainScaffoldDestination(
                reduceGlass = reduceGlass,
                onToggleReduceGlass = onToggleReduceGlass,
                onOpenDetail = { bookmarkId -> navController.navigate("detail/$bookmarkId") },
            )
        }
        composable(
            route = ROUTE_DETAIL_PATTERN,
            arguments = listOf(navArgument(DetailViewModel.BOOKMARK_ID_ARG) { type = NavType.StringType }),
        ) {
            DetailRoute(onBackClick = { navController.popBackStack() })
        }
    }
}

@Immutable
private data class DestinationActions(
    val reduceGlass: Boolean,
    val onToggleReduceGlass: (Boolean) -> Unit,
    val onOpenDetail: (String) -> Unit,
    val onNavigateHome: () -> Unit,
)

@Composable
private fun MainScaffoldDestination(
    reduceGlass: Boolean,
    onToggleReduceGlass: (Boolean) -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    var selectedDestination by rememberSaveable { mutableStateOf(SmartKlipDestination.Bookmarks) }
    var showQuickAddSheet by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        SmartKlipAdaptiveScaffold(
            selectedDestination = selectedDestination,
            onSelectDestination = { selectedDestination = it },
            onQuickAddClick = { showQuickAddSheet = true },
        ) {
            DestinationContent(
                selectedDestination = selectedDestination,
                snackbarHostState = snackbarHostState,
                actions =
                    DestinationActions(
                        reduceGlass = reduceGlass,
                        onToggleReduceGlass = onToggleReduceGlass,
                        onOpenDetail = onOpenDetail,
                        onNavigateHome = { selectedDestination = SmartKlipDestination.Bookmarks },
                    ),
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 92.dp),
        )
    }

    if (showQuickAddSheet) {
        QuickSaveSheet(
            onDismiss = { showQuickAddSheet = false },
            onSaved = { alreadyExisted ->
                showQuickAddSheet = false
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (alreadyExisted) "Klip already in your library" else "Klip saved · Fetching metadata...",
                    )
                }
            },
        )
    }
}

@Composable
private fun DestinationContent(
    selectedDestination: SmartKlipDestination,
    snackbarHostState: SnackbarHostState,
    actions: DestinationActions,
    homeViewModel: HomeViewModel = hiltViewModel(),
) {
    when (selectedDestination) {
        SmartKlipDestination.Bookmarks -> {
            HomeRoute(
                snackbarHostState = snackbarHostState,
                onBookmarkClick = actions.onOpenDetail,
                viewModel = homeViewModel,
            )
        }
        SmartKlipDestination.Collections -> {
            CollectionsRoute(
                onCollectionClick = { collectionId ->
                    homeViewModel.onCollectionFilterChange(collectionId)
                    actions.onNavigateHome()
                },
                onTagClick = { tagId ->
                    homeViewModel.onTagSelected(tagId)
                    actions.onNavigateHome()
                },
            )
        }
        SmartKlipDestination.Settings -> {
            SettingsPreviewContent(
                reduceGlass = actions.reduceGlass,
                onToggleReduceGlass = actions.onToggleReduceGlass,
            )
        }
    }
}

@Composable
private fun SettingsPreviewContent(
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
