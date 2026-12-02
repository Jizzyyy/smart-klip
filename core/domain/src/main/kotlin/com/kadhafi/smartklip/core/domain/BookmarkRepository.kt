package com.kadhafi.smartklip.core.domain

import androidx.paging.PagingData
import com.kadhafi.smartklip.core.model.Bookmark
import com.kadhafi.smartklip.core.model.BookmarkFilter
import com.kadhafi.smartklip.core.model.Tag
import kotlinx.coroutines.flow.Flow

/**
 * Repository contract abstracting offline-first persistence and sync for bookmarks and tags.
 */
interface BookmarkRepository {
    fun observePagedBookmarks(filter: BookmarkFilter): Flow<PagingData<Bookmark>>

    fun observeBookmarkById(id: String): Flow<Bookmark?>

    fun observeTags(): Flow<List<Tag>>

    suspend fun findByNormalizedUrl(normalizedUrl: String): Bookmark?

    suspend fun saveBookmark(
        bookmark: Bookmark,
        tagNames: List<String>,
    )

    suspend fun setFavorite(
        id: String,
        isFavorite: Boolean,
    )

    suspend fun setReadStatus(
        id: String,
        isRead: Boolean,
    )

    suspend fun setArchived(
        id: String,
        isArchived: Boolean,
    )

    suspend fun updateNotes(
        id: String,
        notes: String?,
    )

    suspend fun deleteBookmark(id: String)
}
