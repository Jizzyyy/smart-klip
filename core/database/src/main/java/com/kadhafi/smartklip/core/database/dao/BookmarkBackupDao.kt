package com.kadhafi.smartklip.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.kadhafi.smartklip.core.database.entity.BookmarkWithTags

/**
 * Dedicated DAO for full-library backup export queries.
 */
@Dao
interface BookmarkBackupDao {
    @Transaction
    @Query("SELECT * FROM bookmarks ORDER BY created_at DESC")
    suspend fun getAllWithTags(): List<BookmarkWithTags>
}
