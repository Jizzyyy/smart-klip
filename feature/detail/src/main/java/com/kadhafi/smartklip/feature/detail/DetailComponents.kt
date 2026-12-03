package com.kadhafi.smartklip.feature.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.kadhafi.smartklip.core.designsystem.components.SmartKlipGlassSurface
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipShapes
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipTheme
import dev.chrisbanes.haze.HazeState

@Composable
internal fun DetailHeroSection(
    imageUrl: String?,
    title: String,
) {
    val colors = SmartKlipTheme.colors
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(250.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(colors.cardSurfaceAlt, colors.canvasBackground),
                    ),
                ),
    ) {
        if (!imageUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent),
                        ),
                    ),
        )
    }
}

@Composable
internal fun DetailFloatingTopBar(
    hazeState: HazeState,
    isFavorite: Boolean,
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShareClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassCircleIconButton(
            hazeState = hazeState,
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            onClick = onBackClick,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassCircleIconButton(
                hazeState = hazeState,
                icon = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                contentDescription = "Favorite",
                onClick = onToggleFavorite,
            )
            GlassCircleIconButton(
                hazeState = hazeState,
                icon = Icons.Rounded.Share,
                contentDescription = "Share link",
                onClick = onShareClick,
            )
        }
    }
}

@Composable
private fun GlassCircleIconButton(
    hazeState: HazeState,
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val colors = SmartKlipTheme.colors
    SmartKlipGlassSurface(
        hazeState = hazeState,
        shape = SmartKlipShapes.Pill,
        modifier =
            Modifier
                .size(44.dp)
                .clickable(onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = colors.inkPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
