package com.kadhafi.smartklip.core.domain

/**
 * Supported portable bookmark backup formats.
 */
enum class BackupFormat {
    JSON,
    NETSCAPE_HTML,
}

/**
 * Summary returned after importing a bookmark backup file.
 */
data class BackupImportSummary(
    val importedCount: Int,
    val skippedDuplicates: Int,
    val invalidCount: Int,
)

/**
 * Exports and imports bookmark libraries in portable formats.
 */
interface BookmarkBackupRepository {
    suspend fun exportBookmarks(format: BackupFormat): String

    suspend fun importBookmarks(
        rawContent: String,
        format: BackupFormat,
    ): BackupImportSummary
}
