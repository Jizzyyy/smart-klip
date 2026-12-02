package com.kadhafi.smartklip.core.database.dao

import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteQuery
import com.kadhafi.smartklip.core.model.BookmarkFilter
import com.kadhafi.smartklip.core.model.BookmarkSortOrder

/**
 * Builds parameterized SQL queries for [BookmarkDao.pagingSource] with safe FTS4 sanitization.
 */
object BookmarkQueryBuilder {
    private val nonWordRegex = Regex("[^\\p{L}\\p{N}]+")

    fun buildPagingQuery(filter: BookmarkFilter): SupportSQLiteQuery {
        val args = mutableListOf<Any>()
        val conditions = mutableListOf<String>()
        val ftsQuery = sanitizeFtsQuery(filter.query)

        if (ftsQuery != null) {
            args.add(ftsQuery)
            conditions.add("bookmarks_fts MATCH ?")
        }
        appendFilterConditions(filter = filter, conditions = conditions, args = args)

        val joinClause =
            if (ftsQuery != null) {
                "INNER JOIN bookmarks_fts ON bookmarks.rowid = bookmarks_fts.rowid"
            } else {
                ""
            }
        val whereClause =
            if (conditions.isNotEmpty()) "WHERE ${conditions.joinToString(" AND ")}" else ""
        val orderByClause = buildOrderByClause(filter.sortOrder)

        val sql =
            listOf("SELECT bookmarks.* FROM bookmarks", joinClause, whereClause, orderByClause)
                .filter { it.isNotEmpty() }
                .joinToString(" ")

        return SimpleSQLiteQuery(sql, args.toTypedArray())
    }

    private fun appendFilterConditions(
        filter: BookmarkFilter,
        conditions: MutableList<String>,
        args: MutableList<Any>,
    ) {
        if (!filter.includeArchived) conditions.add("bookmarks.is_archived = 0")
        if (filter.onlyFavorites) conditions.add("bookmarks.is_favorite = 1")
        if (filter.onlyUnread) conditions.add("bookmarks.is_read = 0")
        filter.collectionId?.let {
            conditions.add("bookmarks.collection_id = ?")
            args.add(it)
        }
        filter.tagId?.let {
            conditions.add(
                "EXISTS (SELECT 1 FROM bookmark_tag_cross_ref AS ref " +
                    "WHERE ref.bookmark_id = bookmarks.id AND ref.tag_id = ?)",
            )
            args.add(it)
        }
    }

    private fun buildOrderByClause(sortOrder: BookmarkSortOrder): String =
        when (sortOrder) {
            BookmarkSortOrder.NEWEST_FIRST -> "ORDER BY bookmarks.created_at DESC"
            BookmarkSortOrder.OLDEST_FIRST -> "ORDER BY bookmarks.created_at ASC"
            BookmarkSortOrder.UNREAD_FIRST -> "ORDER BY bookmarks.is_read ASC, bookmarks.created_at DESC"
        }

    /**
     * Converts free-form user input into safe FTS4 prefix tokens (e.g., "jetpack compose" -> "jetpack* compose*").
     * Returns null when the input contains no searchable alphanumeric tokens.
     */
    internal fun sanitizeFtsQuery(rawQuery: String): String? {
        val tokens =
            rawQuery
                .trim()
                .split(nonWordRegex)
                .filter { it.isNotBlank() }
        return if (tokens.isEmpty()) null else tokens.joinToString(separator = " ") { "$it*" }
    }
}
