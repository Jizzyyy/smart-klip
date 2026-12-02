package com.kadhafi.smartklip.core.model

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * Lifecycle state of background OpenGraph metadata extraction for a saved bookmark.
 */
enum class MetadataStatus {
    PENDING,
    FETCHED,
    FAILED,
}

/**
 * Supported sort orders for the bookmark feed.
 */
enum class BookmarkSortOrder {
    NEWEST_FIRST,
    OLDEST_FIRST,
    UNREAD_FIRST,
}

/**
 * Filter criteria applied to bookmark queries.
 */
data class BookmarkFilter(
    val query: String = "",
    val collectionId: String? = null,
    val tagId: String? = null,
    val onlyFavorites: Boolean = false,
    val onlyUnread: Boolean = false,
    val includeArchived: Boolean = false,
    val sortOrder: BookmarkSortOrder = BookmarkSortOrder.NEWEST_FIRST,
)

/**
 * Core domain representation of a saved bookmark.
 */
data class Bookmark(
    val id: String,
    val url: String,
    val normalizedUrl: String,
    val domain: String,
    val title: String,
    val description: String?,
    val imageUrl: String?,
    val faviconUrl: String?,
    val notes: String?,
    val readerContent: String?,
    val estimatedReadMinutes: Int,
    val isFavorite: Boolean,
    val isRead: Boolean,
    val isArchived: Boolean,
    val collectionId: String?,
    val metadataStatus: MetadataStatus,
    val tags: ImmutableList<Tag> = persistentListOf(),
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)
