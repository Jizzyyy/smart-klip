package com.kadhafi.smartklip.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.kadhafi.smartklip.core.model.Tag

/**
 * Room entity representing a reusable bookmark tag.
 */
@Entity(
    tableName = "tags",
    indices = [Index(value = ["name"], unique = true)],
)
data class TagEntity(
    @PrimaryKey
    val id: String,
    val name: String,
)

fun TagEntity.toDomain(): Tag = Tag(id = id, name = name)

fun Tag.toEntity(): TagEntity = TagEntity(id = id, name = name)

/**
 * Many-to-many join table between bookmarks and tags with cascading deletes.
 */
@Entity(
    tableName = "bookmark_tag_cross_ref",
    primaryKeys = ["bookmark_id", "tag_id"],
    foreignKeys = [
        ForeignKey(
            entity = BookmarkEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookmark_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tag_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["tag_id"])],
)
data class BookmarkTagCrossRef(
    @ColumnInfo(name = "bookmark_id")
    val bookmarkId: String,
    @ColumnInfo(name = "tag_id")
    val tagId: String,
)
