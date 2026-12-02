package com.kadhafi.smartklip.core.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kadhafi.smartklip.core.database.dao.BookmarkDao
import com.kadhafi.smartklip.core.database.dao.BookmarkMetadataUpdate
import com.kadhafi.smartklip.core.model.MetadataStatus
import com.kadhafi.smartklip.core.network.HtmlMetadataExtractor
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

private const val MAX_RETRY_ATTEMPTS = 3

/**
 * Background worker that fetches OpenGraph metadata and clean reader text for a saved bookmark.
 */
@HiltWorker
class MetadataFetchWorker
    @AssistedInject
    constructor(
        @Assisted appContext: Context,
        @Assisted workerParams: WorkerParameters,
        private val bookmarkDao: BookmarkDao,
        private val extractor: HtmlMetadataExtractor,
    ) : CoroutineWorker(appContext, workerParams) {
        override suspend fun doWork(): Result {
            val bookmarkId = inputData.getString(KEY_BOOKMARK_ID)
            val url = inputData.getString(KEY_BOOKMARK_URL)
            val result =
                if (bookmarkId == null || url == null) {
                    Result.failure()
                } else {
                    fetchAndPersist(bookmarkId = bookmarkId, url = url)
                }
            return result
        }

        private suspend fun fetchAndPersist(
            bookmarkId: String,
            url: String,
        ): Result {
            val extracted = extractor.fetchAndExtract(url)
            return when {
                extracted != null -> {
                    bookmarkDao.updateMetadata(
                        BookmarkMetadataUpdate(
                            id = bookmarkId,
                            title = extracted.title,
                            description = extracted.description,
                            imageUrl = extracted.imageUrl,
                            faviconUrl = extracted.faviconUrl,
                            readerContent = extracted.readerContent,
                            estimatedReadMinutes = extracted.estimatedReadMinutes,
                            metadataStatus = MetadataStatus.FETCHED,
                            updatedAtEpochMillis = System.currentTimeMillis(),
                        ),
                    )
                    Result.success()
                }
                runAttemptCount < MAX_RETRY_ATTEMPTS -> Result.retry()
                else -> {
                    markFailed(bookmarkId = bookmarkId, fallbackTitle = url)
                    Result.failure()
                }
            }
        }

        private suspend fun markFailed(
            bookmarkId: String,
            fallbackTitle: String,
        ) {
            bookmarkDao.updateMetadata(
                BookmarkMetadataUpdate(
                    id = bookmarkId,
                    title = fallbackTitle,
                    description = null,
                    imageUrl = null,
                    faviconUrl = null,
                    readerContent = null,
                    estimatedReadMinutes = 1,
                    metadataStatus = MetadataStatus.FAILED,
                    updatedAtEpochMillis = System.currentTimeMillis(),
                ),
            )
        }

        companion object {
            const val KEY_BOOKMARK_ID = "bookmark_id"
            const val KEY_BOOKMARK_URL = "bookmark_url"
        }
    }
