package com.kadhafi.smartklip.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.kadhafi.smartklip.core.database.entity.BookmarkWithTags

/**
 * Dedicated DAO for full-library backup export and home-screen widget queries.
 */
@Dao
interface BookmarkBackupDao {
    @Transaction
    @Query("SELECT * FROM bookmarks ORDER BY created_at DESC")
    suspend fun getAllWithTags(): List<BookmarkWithTags>

    @Transaction
    @Query(
        "SELECT * FROM bookmarks WHERE is_archived = 0 " +
            "ORDER BY is_favorite DESC, created_at DESC LIMIT :limit",
    )
    suspend fun getRecentActive(limit: Int): List<BookmarkWithTags>
}
