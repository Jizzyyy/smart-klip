package com.kadhafi.smartklip.core.data.backup

import com.kadhafi.smartklip.core.model.Bookmark
import com.kadhafi.smartklip.core.model.MetadataStatus
import com.kadhafi.smartklip.core.model.Tag
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BookmarkBackupSerializerTest {
    private val sampleBookmarks =
        listOf(
            Bookmark(
                id = "b-1",
                url = "https://developer.android.com/compose",
                normalizedUrl = "https://developer.android.com/compose",
                domain = "developer.android.com",
                title = "Jetpack Compose & UI",
                description = "Declarative UI toolkit",
                imageUrl = null,
                faviconUrl = null,
                notes = "Read section 3",
                readerContent = null,
                estimatedReadMinutes = 5,
                isFavorite = true,
                isRead = false,
                isArchived = false,
                collectionId = null,
                metadataStatus = MetadataStatus.FETCHED,
                tags = persistentListOf(Tag("t1", "android"), Tag("t2", "compose")),
                createdAtEpochMillis = 1_700_000_000_000L,
                updatedAtEpochMillis = 1_700_000_000_000L,
            ),
        )

    @Test
    fun `JSON export and import roundtrip preserves bookmark fields and tags`() {
        val jsonText = BookmarkBackupSerializer.encodeJson(sampleBookmarks, nowEpochMillis = 1_700_000_000_000L)
        val decoded = BookmarkBackupSerializer.decodeJson(jsonText)

        assertEquals(1, decoded.size)
        assertEquals("https://developer.android.com/compose", decoded.first().url)
        assertEquals("Jetpack Compose & UI", decoded.first().title)
        assertEquals("Read section 3", decoded.first().notes)
        assertEquals(listOf("android", "compose"), decoded.first().tags)
    }

    @Test
    fun `Netscape HTML export and import preserves links, titles, and tags`() {
        val html = BookmarkBackupSerializer.encodeNetscapeHtml(sampleBookmarks)
        assertTrue(html.contains("<!DOCTYPE NETSCAPE-Bookmark-file-1>"))

        val decoded = BookmarkBackupSerializer.decodeNetscapeHtml(html)
        assertEquals(1, decoded.size)
        assertEquals("https://developer.android.com/compose", decoded.first().url)
        assertEquals("Jetpack Compose & UI", decoded.first().title)
        assertEquals(listOf("android", "compose"), decoded.first().tags)
    }
}
