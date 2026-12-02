package com.kadhafi.smartklip.core.database.entity

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.kadhafi.smartklip.core.model.Bookmark
import kotlinx.collections.immutable.toImmutableList

/**
 * Room relation combining a bookmark row with its attached tags.
 */
data class BookmarkWithTags(
    @Embedded
    val bookmark: BookmarkEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy =
            Junction(
                value = BookmarkTagCrossRef::class,
                parentColumn = "bookmark_id",
                entityColumn = "tag_id",
            ),
    )
    val tags: List<TagEntity>,
)

fun BookmarkWithTags.toDomain(): Bookmark =
    Bookmark(
        id = bookmark.id,
        url = bookmark.url,
        normalizedUrl = bookmark.normalizedUrl,
        domain = bookmark.domain,
        title = bookmark.title,
        description = bookmark.description,
        imageUrl = bookmark.imageUrl,
        faviconUrl = bookmark.faviconUrl,
        notes = bookmark.notes,
        readerContent = bookmark.readerContent,
        estimatedReadMinutes = bookmark.estimatedReadMinutes,
        isFavorite = bookmark.isFavorite,
        isRead = bookmark.isRead,
        isArchived = bookmark.isArchived,
        collectionId = bookmark.collectionId,
        metadataStatus = bookmark.metadataStatus,
        tags = tags.map { it.toDomain() }.toImmutableList(),
        createdAtEpochMillis = bookmark.createdAtEpochMillis,
        updatedAtEpochMillis = bookmark.updatedAtEpochMillis,
    )

fun Bookmark.toEntity(): BookmarkEntity =
    BookmarkEntity(
        id = id,
        url = url,
        normalizedUrl = normalizedUrl,
        domain = domain,
        title = title,
        description = description,
        imageUrl = imageUrl,
        faviconUrl = faviconUrl,
        notes = notes,
        readerContent = readerContent,
        estimatedReadMinutes = estimatedReadMinutes,
        isFavorite = isFavorite,
        isRead = isRead,
        isArchived = isArchived,
        collectionId = collectionId,
        metadataStatus = metadataStatus,
        createdAtEpochMillis = createdAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis,
    )
