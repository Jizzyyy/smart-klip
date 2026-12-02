package com.kadhafi.smartklip.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.kadhafi.smartklip.core.database.entity.BookmarkTagCrossRef
import com.kadhafi.smartklip.core.database.entity.TagEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data access object for tags and many-to-many bookmark-tag associations.
 */
@Dao
interface TagDao {
    @Query("SELECT * FROM tags ORDER BY name ASC")
    fun observeAll(): Flow<List<TagEntity>>

    @Upsert
    suspend fun upsertAll(tags: List<TagEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCrossRefs(refs: List<BookmarkTagCrossRef>)

    @Query("DELETE FROM bookmark_tag_cross_ref WHERE bookmark_id = :bookmarkId")
    suspend fun clearTagsForBookmark(bookmarkId: String)

    @Transaction
    suspend fun replaceBookmarkTags(
        bookmarkId: String,
        tagIds: List<String>,
    ) {
        clearTagsForBookmark(bookmarkId)
        if (tagIds.isNotEmpty()) {
            insertCrossRefs(tagIds.map { tagId -> BookmarkTagCrossRef(bookmarkId, tagId) })
        }
    }
}
