package com.kadhafi.smartklip.core.model

/**
 * Folder-like grouping for organizing bookmarks visually.
 */
data class CollectionFolder(
    val id: String,
    val name: String,
    val iconName: String,
    val isPrivate: Boolean,
    val createdAtEpochMillis: Long,
)

/**
 * Many-to-many label attached to bookmarks.
 */
data class Tag(
    val id: String,
    val name: String,
)
