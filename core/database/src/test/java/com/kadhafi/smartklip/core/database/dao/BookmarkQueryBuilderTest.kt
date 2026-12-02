package com.kadhafi.smartklip.core.database.dao

import com.kadhafi.smartklip.core.model.BookmarkFilter
import com.kadhafi.smartklip.core.model.BookmarkSortOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BookmarkQueryBuilderTest {
    @Test
    fun `sanitizeFtsQuery strips special characters and appends prefix wildcard`() {
        assertEquals("jetpack* compose*", BookmarkQueryBuilder.sanitizeFtsQuery("jetpack - compose!"))
        assertNull(BookmarkQueryBuilder.sanitizeFtsQuery("   --- ***  "))
    }

    @Test
    fun `buildPagingQuery includes FTS join, filters, and sort order`() {
        val filter =
            BookmarkFilter(
                query = "room fts",
                collectionId = "col-1",
                tagId = "tag-2",
                onlyFavorites = true,
                onlyUnread = true,
                includeArchived = false,
                sortOrder = BookmarkSortOrder.UNREAD_FIRST,
            )

        val query = BookmarkQueryBuilder.buildPagingQuery(filter)
        val sql = query.sql

        assertTrue(sql.contains("INNER JOIN bookmarks_fts ON bookmarks.rowid = bookmarks_fts.rowid"))
        assertTrue(sql.contains("bookmarks_fts MATCH ?"))
        assertTrue(sql.contains("bookmarks.is_archived = 0"))
        assertTrue(sql.contains("bookmarks.is_favorite = 1"))
        assertTrue(sql.contains("bookmarks.is_read = 0"))
        assertTrue(sql.contains("bookmarks.collection_id = ?"))
        assertTrue(sql.contains("EXISTS (SELECT 1 FROM bookmark_tag_cross_ref"))
        assertTrue(sql.endsWith("ORDER BY bookmarks.is_read ASC, bookmarks.created_at DESC"))
        assertEquals(3, query.argCount)
    }
}
