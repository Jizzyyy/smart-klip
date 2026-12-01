package com.kadhafi.smartklip.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowWidthSizeClass
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipShapes
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * Top-level navigation destinations for Smart Klip.
 */
enum class SmartKlipDestination(
    val label: String,
    val icon: ImageVector,
) {
    Bookmarks(label = "Bookmarks", icon = Icons.Rounded.Bookmarks),
    Collections(label = "Collections", icon = Icons.Rounded.FolderCopy),
    Settings(label = "Settings", icon = Icons.Rounded.Settings),
}

/**
 * Adaptive navigation shell:
 * - Compact (<600dp): Floating Glass Bottom Pill Bar + circular Quick Add button.
 * - Medium / Expanded (>=600dp): Side NavigationRail + centered responsive content container.
 */
@Composable
fun SmartKlipAdaptiveScaffold(
    selectedDestination: SmartKlipDestination,
    onSelectDestination: (SmartKlipDestination) -> Unit,
    onQuickAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(hazeState: HazeState) -> Unit,
) {
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val isCompact = windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.COMPACT
    val colors = SmartKlipTheme.colors
    val hazeState = rememberHazeState()

    if (isCompact) {
        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(colors.canvasBackground),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .hazeSource(state = hazeState),
            ) {
                content(hazeState)
            }

            Row(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SmartKlipGlassSurface(
                    hazeState = hazeState,
                    shape = SmartKlipShapes.Pill,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SmartKlipDestination.entries.forEach { destination ->
                            val isSelected = destination == selectedDestination
                            Box(
                                modifier =
                                    Modifier
                                        .clip(SmartKlipShapes.Pill)
                                        .background(
                                            if (isSelected) colors.accentPillBg else Color.Transparent,
                                            SmartKlipShapes.Pill,
                                        )
                                        .clickable(role = Role.Tab) { onSelectDestination(destination) }
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label,
                                    tint = if (isSelected) colors.accentPillInk else colors.inkPrimary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                FloatingActionButton(
                    onClick = onQuickAddClick,
                    shape = SmartKlipShapes.Pill,
                    containerColor = colors.accentPillBg,
                    contentColor = colors.accentPillInk,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                    modifier = Modifier.size(54.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Quick Klip",
                    )
                }
            }
        }
    } else {
        Row(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(colors.canvasBackground)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            NavigationRail(
                containerColor = colors.canvasBackground,
                header = {
                    FloatingActionButton(
                        onClick = onQuickAddClick,
                        shape = SmartKlipShapes.Pill,
                        containerColor = colors.accentPillBg,
                        contentColor = colors.accentPillInk,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp),
                        modifier = Modifier.padding(top = 12.dp, bottom = 12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Quick Klip",
                        )
                    }
                },
                modifier = Modifier.fillMaxHeight(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SmartKlipDestination.entries.forEach { destination ->
                        NavigationRailItem(
                            selected = destination == selectedDestination,
                            onClick = { onSelectDestination(destination) },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label,
                                )
                            },
                            label = {
                                Text(
                                    text = destination.label,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            colors =
                                NavigationRailItemDefaults.colors(
                                    selectedIconColor = colors.accentPillInk,
                                    selectedTextColor = colors.inkPrimary,
                                    indicatorColor = colors.accentPillBg,
                                    unselectedIconColor = colors.inkSecondary,
                                    unselectedTextColor = colors.inkSecondary,
                                ),
                        )
                    }
                }
            }

            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .hazeSource(state = hazeState),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxHeight()
                            .widthIn(max = 1100.dp)
                            .fillMaxWidth(),
                ) {
                    content(hazeState)
                }
            }
        }
    }
}

@PreviewScreenSizes
@Composable
private fun SmartKlipAdaptiveScaffoldPreview() {
    SmartKlipTheme {
        SmartKlipAdaptiveScaffold(
            selectedDestination = SmartKlipDestination.Bookmarks,
            onSelectDestination = {},
            onQuickAddClick = {},
        ) {
            Text(
                text = "Adaptive Content",
                modifier = Modifier.padding(24.dp),
            )
        }
    }
}
