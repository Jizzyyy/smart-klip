package com.kadhafi.smartklip.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.kadhafi.smartklip.core.model.MetadataStatus

/**
 * Room entity for a saved bookmark. Uses a unique index on [normalizedUrl] to avoid duplicates.
 */
@Entity(
    tableName = "bookmarks",
    foreignKeys = [
        ForeignKey(
            entity = CollectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["collection_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["normalized_url"], unique = true),
        Index(value = ["collection_id"]),
        Index(value = ["created_at"]),
    ],
)
data class BookmarkEntity(
    @PrimaryKey
    val id: String,
    val url: String,
    @ColumnInfo(name = "normalized_url")
    val normalizedUrl: String,
    val domain: String,
    val title: String,
    val description: String?,
    @ColumnInfo(name = "image_url")
    val imageUrl: String?,
    @ColumnInfo(name = "favicon_url")
    val faviconUrl: String?,
    val notes: String?,
    @ColumnInfo(name = "reader_content")
    val readerContent: String?,
    @ColumnInfo(name = "estimated_read_minutes")
    val estimatedReadMinutes: Int,
    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean,
    @ColumnInfo(name = "is_read")
    val isRead: Boolean,
    @ColumnInfo(name = "is_archived")
    val isArchived: Boolean,
    @ColumnInfo(name = "collection_id")
    val collectionId: String?,
    @ColumnInfo(name = "metadata_status")
    val metadataStatus: MetadataStatus,
    @ColumnInfo(name = "created_at")
    val createdAtEpochMillis: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAtEpochMillis: Long,
)
