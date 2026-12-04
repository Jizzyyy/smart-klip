package com.kadhafi.smartklip.core.data.backup

import com.kadhafi.smartklip.core.model.Bookmark
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.jsoup.Jsoup

private const val MILLIS_PER_SECOND = 1_000L

/**
 * Portable JSON archive wrapper for Smart Klip backups.
 */
@Serializable
data class BackupArchive(
    val version: Int = 1,
    val exportedAtEpochMillis: Long,
    val bookmarks: List<BackupBookmarkItem>,
)

/**
 * Serializable representation of a single bookmark in JSON or Netscape HTML backups.
 */
@Serializable
data class BackupBookmarkItem(
    val url: String,
    val title: String,
    val description: String? = null,
    val notes: String? = null,
    val tags: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val isRead: Boolean = false,
    val createdAtEpochMillis: Long = 0L,
)

/**
 * Encodes and decodes bookmark libraries in JSON and Netscape Bookmark HTML formats.
 */
object BookmarkBackupSerializer {
    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
        }

    fun encodeJson(
        bookmarks: List<Bookmark>,
        nowEpochMillis: Long = System.currentTimeMillis(),
    ): String {
        val archive =
            BackupArchive(
                exportedAtEpochMillis = nowEpochMillis,
                bookmarks =
                    bookmarks.map { bookmark ->
                        BackupBookmarkItem(
                            url = bookmark.url,
                            title = bookmark.title,
                            description = bookmark.description,
                            notes = bookmark.notes,
                            tags = bookmark.tags.map { it.name },
                            isFavorite = bookmark.isFavorite,
                            isRead = bookmark.isRead,
                            createdAtEpochMillis = bookmark.createdAtEpochMillis,
                        )
                    },
            )
        return json.encodeToString(archive)
    }

    fun decodeJson(raw: String): List<BackupBookmarkItem> =
        runCatching { json.decodeFromString<BackupArchive>(raw).bookmarks }.getOrDefault(emptyList())

    fun encodeNetscapeHtml(bookmarks: List<Bookmark>): String =
        buildString {
            appendLine("<!DOCTYPE NETSCAPE-Bookmark-file-1>")
            appendLine("<META HTTP-EQUIV=\"Content-Type\" CONTENT=\"text/html; charset=UTF-8\">")
            appendLine("<TITLE>Smart Klip Bookmarks</TITLE>")
            appendLine("<H1>Smart Klip Bookmarks</H1>")
            appendLine("<DL><p>")
            bookmarks.forEach { bookmark ->
                val addDate = bookmark.createdAtEpochMillis / MILLIS_PER_SECOND
                val tagsAttr = bookmark.tags.joinToString(",") { it.name }
                append("    <DT><A HREF=\"")
                append(escapeHtml(bookmark.url))
                append("\" ADD_DATE=\"$addDate\"")
                if (tagsAttr.isNotEmpty()) {
                    append(" TAGS=\"")
                    append(escapeHtml(tagsAttr))
                    append('"')
                }
                append('>')
                append(escapeHtml(bookmark.title))
                appendLine("</A>")
                bookmark.notes?.takeIf { it.isNotBlank() }?.let { note ->
                    append("    <DD>")
                    appendLine(escapeHtml(note))
                }
            }
            appendLine("</DL><p>")
        }

    fun decodeNetscapeHtml(raw: String): List<BackupBookmarkItem> {
        val doc = Jsoup.parse(raw)
        return doc.select("a[href]").mapNotNull { anchor ->
            val href = anchor.attr("href").trim()
            if (href.isEmpty()) {
                null
            } else {
                val addDateSeconds = anchor.attr("ADD_DATE").toLongOrNull() ?: 0L
                val tags =
                    anchor.attr("TAGS")
                        .split(',')
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                BackupBookmarkItem(
                    url = href,
                    title = anchor.text().trim().ifEmpty { href },
                    tags = tags,
                    createdAtEpochMillis = addDateSeconds * MILLIS_PER_SECOND,
                )
            }
        }
    }

    private fun escapeHtml(raw: String): String =
        raw
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
}
