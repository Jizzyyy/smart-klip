package com.kadhafi.smartklip.core.domain

import com.kadhafi.smartklip.core.model.Bookmark
import com.kadhafi.smartklip.core.model.MetadataStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class BookmarkConflictResolverTest {
    @Test
    fun `resolve picks whichever bookmark has newer updatedAtEpochMillis`() {
        val local = sampleBookmark(title = "Local Older", updatedAt = 1_000L)
        val remote = sampleBookmark(title = "Remote Newer", updatedAt = 2_000L)

        assertEquals("Remote Newer", BookmarkConflictResolver.resolve(local, remote).title)
        assertEquals("Remote Newer", BookmarkConflictResolver.resolve(remote, local).title)
    }

    private fun sampleBookmark(
        title: String,
        updatedAt: Long,
    ): Bookmark =
        Bookmark(
            id = "b-1",
            url = "https://example.com",
            normalizedUrl = "https://example.com",
            domain = "example.com",
            title = title,
            description = null,
            imageUrl = null,
            faviconUrl = null,
            notes = null,
            readerContent = null,
            estimatedReadMinutes = 1,
            isFavorite = false,
            isRead = false,
            isArchived = false,
            collectionId = null,
            metadataStatus = MetadataStatus.FETCHED,
            createdAtEpochMillis = 500L,
            updatedAtEpochMillis = updatedAt,
        )
}
