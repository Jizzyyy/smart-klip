package com.kadhafi.smartklip.core.domain

import com.kadhafi.smartklip.core.model.Bookmark

/**
 * Result summary of an incremental cloud synchronization pass.
 */
data class CloudSyncSummary(
    val pushedCount: Int,
    val pulledCount: Int,
    val syncedAtEpochMillis: Long,
)

/**
 * Pluggable backend transport for cross-device bookmark sync (e.g., Supabase, Firebase, or custom REST).
 */
interface CloudSyncProvider {
    suspend fun pushUpdated(bookmarks: List<Bookmark>): Int

    suspend fun pullSince(sinceEpochMillis: Long): List<Bookmark>
}

/**
 * Coordinates immediate and background incremental cloud synchronization.
 */
interface CloudSyncCoordinator {
    suspend fun syncNow(): CloudSyncSummary

    fun scheduleBackgroundSync()
}

/**
 * Resolves sync conflicts deterministically using last-write-wins on [Bookmark.updatedAtEpochMillis].
 */
object BookmarkConflictResolver {
    fun resolve(
        local: Bookmark,
        remote: Bookmark,
    ): Bookmark = if (remote.updatedAtEpochMillis > local.updatedAtEpochMillis) remote else local
}
