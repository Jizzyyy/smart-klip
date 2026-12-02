package com.kadhafi.smartklip.core.database.entity

import androidx.room.Entity
import androidx.room.Fts4

/**
 * Virtual FTS4 table backed by [BookmarkEntity] for sub-10ms offline full-text search.
 */
@Fts4(contentEntity = BookmarkEntity::class)
@Entity(tableName = "bookmarks_fts")
data class BookmarkFtsEntity(
    val title: String,
    val description: String?,
    val domain: String,
    val url: String,
    val notes: String?,
)
