package com.kadhafi.smartklip.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.kadhafi.smartklip.core.model.CollectionFolder

/**
 * Room entity representing a visual collection folder.
 */
@Entity(
    tableName = "collections",
    indices = [Index(value = ["name"], unique = true)],
)
data class CollectionEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    @ColumnInfo(name = "icon_name")
    val iconName: String,
    @ColumnInfo(name = "is_private")
    val isPrivate: Boolean,
    @ColumnInfo(name = "created_at")
    val createdAtEpochMillis: Long,
)

fun CollectionEntity.toDomain(): CollectionFolder =
    CollectionFolder(
        id = id,
        name = name,
        iconName = iconName,
        isPrivate = isPrivate,
        createdAtEpochMillis = createdAtEpochMillis,
    )

fun CollectionFolder.toEntity(): CollectionEntity =
    CollectionEntity(
        id = id,
        name = name,
        iconName = iconName,
        isPrivate = isPrivate,
        createdAtEpochMillis = createdAtEpochMillis,
    )
