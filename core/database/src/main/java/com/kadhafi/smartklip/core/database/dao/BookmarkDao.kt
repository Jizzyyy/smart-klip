package com.kadhafi.smartklip.core.database.dao

import androidx.paging.PagingSource
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import androidx.sqlite.db.SupportSQLiteQuery
import com.kadhafi.smartklip.core.database.entity.BookmarkEntity
import com.kadhafi.smartklip.core.database.entity.BookmarkTagCrossRef
import com.kadhafi.smartklip.core.database.entity.BookmarkWithTags
import com.kadhafi.smartklip.core.database.entity.TagEntity
import com.kadhafi.smartklip.core.model.MetadataStatus
import kotlinx.coroutines.flow.Flow

/**
 * Partial Room update payload for background OpenGraph metadata updates.
 */
data class BookmarkMetadataUpdate(
    val id: String,
    val title: String,
    val description: String?,
    @ColumnInfo(name = "image_url")
    val imageUrl: String?,
    @ColumnInfo(name = "favicon_url")
    val faviconUrl: String?,
    @ColumnInfo(name = "reader_content")
    val readerContent: String?,
    @ColumnInfo(name = "estimated_read_minutes")
    val estimatedReadMinutes: Int,
    @ColumnInfo(name = "metadata_status")
    val metadataStatus: MetadataStatus,
    @ColumnInfo(name = "updated_at")
    val updatedAtEpochMillis: Long,
)

/**
 * Data access object for bookmarks, FTS4 search, and Paging 3 feeds.
 */
@Dao
interface BookmarkDao {
    @Transaction
    @RawQuery(observedEntities = [BookmarkEntity::class, BookmarkTagCrossRef::class, TagEntity::class])
    fun pagingSource(query: SupportSQLiteQuery): PagingSource<Int, BookmarkWithTags>

    @Transaction
    @Query("SELECT * FROM bookmarks WHERE id = :id")
    fun observeById(id: String): Flow<BookmarkWithTags?>

    @Query("SELECT * FROM bookmarks WHERE normalized_url = :normalizedUrl LIMIT 1")
    suspend fun getByNormalizedUrl(normalizedUrl: String): BookmarkEntity?

    @Upsert
    suspend fun upsert(entity: BookmarkEntity)

    @Update(entity = BookmarkEntity::class)
    suspend fun updateMetadata(patch: BookmarkMetadataUpdate)

    @Query("UPDATE bookmarks SET is_favorite = :isFavorite, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateFavorite(
        id: String,
        isFavorite: Boolean,
        updatedAt: Long,
    )

    @Query("UPDATE bookmarks SET is_read = :isRead, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateReadStatus(
        id: String,
        isRead: Boolean,
        updatedAt: Long,
    )

    @Query("UPDATE bookmarks SET is_archived = :isArchived, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateArchived(
        id: String,
        isArchived: Boolean,
        updatedAt: Long,
    )

    @Query("UPDATE bookmarks SET notes = :notes, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateNotes(
        id: String,
        notes: String?,
        updatedAt: Long,
    )

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteById(id: String)
}
