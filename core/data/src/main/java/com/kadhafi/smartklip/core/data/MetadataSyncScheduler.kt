package com.kadhafi.smartklip.core.data

/**
 * Schedules background extraction of OpenGraph metadata for a newly saved bookmark.
 */
interface MetadataSyncScheduler {
    fun scheduleMetadataFetch(
        bookmarkId: String,
        url: String,
    )
}
