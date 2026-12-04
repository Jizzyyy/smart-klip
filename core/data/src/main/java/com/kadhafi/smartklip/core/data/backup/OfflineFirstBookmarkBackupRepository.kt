package com.kadhafi.smartklip.core.data.backup

import com.kadhafi.smartklip.core.database.dao.BookmarkBackupDao
import com.kadhafi.smartklip.core.database.entity.toDomain
import com.kadhafi.smartklip.core.domain.BackupFormat
import com.kadhafi.smartklip.core.domain.BackupImportSummary
import com.kadhafi.smartklip.core.domain.BookmarkBackupRepository
import com.kadhafi.smartklip.core.domain.SaveBookmarkRequest
import com.kadhafi.smartklip.core.domain.SaveBookmarkResult
import com.kadhafi.smartklip.core.domain.SaveBookmarkUseCase
import javax.inject.Inject

/**
 * Offline-first [BookmarkBackupRepository] supporting JSON and Netscape HTML portability.
 */
class OfflineFirstBookmarkBackupRepository
    @Inject
    constructor(
        private val backupDao: BookmarkBackupDao,
        private val saveBookmarkUseCase: SaveBookmarkUseCase,
    ) : BookmarkBackupRepository {
        override suspend fun exportBookmarks(format: BackupFormat): String {
            val bookmarks = backupDao.getAllWithTags().map { it.toDomain() }
            return when (format) {
                BackupFormat.JSON -> BookmarkBackupSerializer.encodeJson(bookmarks)
                BackupFormat.NETSCAPE_HTML -> BookmarkBackupSerializer.encodeNetscapeHtml(bookmarks)
            }
        }

        override suspend fun importBookmarks(
            rawContent: String,
            format: BackupFormat,
        ): BackupImportSummary {
            val items =
                when (format) {
                    BackupFormat.JSON -> BookmarkBackupSerializer.decodeJson(rawContent)
                    BackupFormat.NETSCAPE_HTML -> BookmarkBackupSerializer.decodeNetscapeHtml(rawContent)
                }

            var imported = 0
            var duplicates = 0
            var invalid = 0

            items.forEach { item ->
                val result =
                    saveBookmarkUseCase(
                        SaveBookmarkRequest(
                            rawInput = item.url,
                            customTitle = item.title,
                            notes = item.notes,
                            manualTags = item.tags,
                            nowEpochMillis =
                                item.createdAtEpochMillis.takeIf { it > 0L } ?: System.currentTimeMillis(),
                        ),
                    )
                when (result) {
                    is SaveBookmarkResult.Saved -> imported++
                    is SaveBookmarkResult.AlreadyExists -> duplicates++
                    SaveBookmarkResult.InvalidUrl -> invalid++
                }
            }

            return BackupImportSummary(
                importedCount = imported,
                skippedDuplicates = duplicates,
                invalidCount = invalid,
            )
        }
    }
