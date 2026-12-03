package com.kadhafi.smartklip.core.designsystem.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipShapes
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

private const val DEFAULT_MEDIA_ASPECT_RATIO = 1.35f
private val DefaultPlaceholderTint = Color(0xFFE7E2D8)

/**
 * Lightweight immutable UI state for rendering a bookmark card without triggering unnecessary recompositions.
 */
@Immutable
data class BookmarkCardModel(
    val id: String,
    val title: String,
    val domain: String,
    val readTimeLabel: String,
    val tags: ImmutableList<String>,
    val isFavorite: Boolean,
    val isRead: Boolean = false,
    val imageUrl: String? = null,
    val mediaAspectRatio: Float = DEFAULT_MEDIA_ASPECT_RATIO,
    val placeholderTint: Color = DefaultPlaceholderTint,
)

/**
 * Warm Minimalism bookmark card using pure tonal separation (zero real-time blur on list items).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BookmarkStaggeredCard(
    item: BookmarkCardModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
) {
    val colors = SmartKlipTheme.colors

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(SmartKlipShapes.Card)
                .background(colors.cardSurface, SmartKlipShapes.Card)
                .border(width = 0.5.dp, color = colors.hairlineBorder, shape = SmartKlipShapes.Card)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .padding(10.dp),
    ) {
        CardMediaThumbnail(item = item)
        Spacer(modifier = Modifier.height(10.dp))
        CardMetaHeader(
            domain = item.domain,
            readTimeLabel = item.readTimeLabel,
            isRead = item.isRead,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium,
            color = if (item.isRead) colors.inkSecondary else colors.inkPrimary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        if (item.tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            CardTagRow(tags = item.tags)
        }
    }
}

@Composable
private fun CardMediaThumbnail(item: BookmarkCardModel) {
    val colors = SmartKlipTheme.colors
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .aspectRatio(item.mediaAspectRatio)
                .clip(SmartKlipShapes.CardInnerMedia)
                .background(
                    Brush.linearGradient(
                        colors = listOf(item.placeholderTint, colors.cardSurfaceAlt),
                    ),
                ),
        contentAlignment = Alignment.Center,
    ) {
        if (!item.imageUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = item.imageUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { ThumbnailPlaceholderIcon() },
                error = { ThumbnailPlaceholderIcon() },
            )
        } else {
            ThumbnailPlaceholderIcon()
        }

        if (item.isFavorite) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(26.dp)
                        .clip(SmartKlipShapes.Pill)
                        .background(colors.glassTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = null,
                    tint = colors.inkPrimary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun ThumbnailPlaceholderIcon() {
    val colors = SmartKlipTheme.colors
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Icon(
            imageVector = Icons.Rounded.Link,
            contentDescription = null,
            tint = colors.inkSecondary.copy(alpha = 0.5f),
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
private fun CardMetaHeader(
    domain: String,
    readTimeLabel: String,
    isRead: Boolean,
) {
    val colors = SmartKlipTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = domain,
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        Text(
            text = if (isRead) "Read · $readTimeLabel" else readTimeLabel,
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkSecondary,
            maxLines = 1,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CardTagRow(tags: ImmutableList<String>) {
    val colors = SmartKlipTheme.colors
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        tags.take(2).forEach { tag ->
            Box(
                modifier =
                    Modifier
                        .clip(SmartKlipShapes.Pill)
                        .background(colors.inactivePillBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "#$tag",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inactivePillInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@PreviewLightDark
@PreviewFontScale
@Composable
private fun BookmarkStaggeredCardPreview() {
    SmartKlipTheme {
        BookmarkStaggeredCard(
            item =
                BookmarkCardModel(
                    id = "1",
                    title = "Designing Quiet Luxury Interfaces in Jetpack Compose",
                    domain = "android.dev",
                    readTimeLabel = "4 min",
                    tags = persistentListOf("compose", "design"),
                    isFavorite = true,
                ),
            onClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
