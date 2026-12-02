package com.kadhafi.smartklip.core.domain

import com.kadhafi.smartklip.core.model.Bookmark
import com.kadhafi.smartklip.core.model.MetadataStatus
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

/**
 * Input payload for saving a bookmark from manual entry or Android Share Sheet.
 */
data class SaveBookmarkRequest(
    val rawInput: String,
    val customTitle: String? = null,
    val notes: String? = null,
    val collectionId: String? = null,
    val manualTags: List<String> = emptyList(),
    val stripTrackingParams: Boolean = true,
    val nowEpochMillis: Long = System.currentTimeMillis(),
)

/**
 * Outcome of attempting to save a new bookmark.
 */
sealed interface SaveBookmarkResult {
    data class Saved(val bookmark: Bookmark) : SaveBookmarkResult

    data class AlreadyExists(val existing: Bookmark) : SaveBookmarkResult

    data object InvalidUrl : SaveBookmarkResult
}

/**
 * Validates, deduplicates, auto-tags, and persists a bookmark immediately with [MetadataStatus.PENDING].
 */
class SaveBookmarkUseCase
    @Inject
    constructor(
        private val repository: BookmarkRepository,
        private val autoTagRulesEngine: AutoTagRulesEngine,
    ) {
        suspend operator fun invoke(request: SaveBookmarkRequest): SaveBookmarkResult {
            val normalized =
                UrlSanitizer.normalize(
                    rawInput = request.rawInput,
                    stripTrackingParams = request.stripTrackingParams,
                ) ?: return SaveBookmarkResult.InvalidUrl

            val existing = repository.findByNormalizedUrl(normalized.normalizedUrl)
            return if (existing != null) {
                SaveBookmarkResult.AlreadyExists(existing)
            } else {
                val mergedTags =
                    (request.manualTags + autoTagRulesEngine.suggestTags(normalized.domain))
                        .map { it.trim().lowercase(Locale.ROOT) }
                        .filter { it.isNotBlank() }
                        .distinct()

                val bookmark = buildPendingBookmark(normalized = normalized, request = request)
                repository.saveBookmark(bookmark = bookmark, tagNames = mergedTags)
                SaveBookmarkResult.Saved(bookmark)
            }
        }

        private fun buildPendingBookmark(
            normalized: NormalizedUrl,
            request: SaveBookmarkRequest,
        ): Bookmark =
            Bookmark(
                id = UUID.randomUUID().toString(),
                url = normalized.originalUrl,
                normalizedUrl = normalized.normalizedUrl,
                domain = normalized.domain,
                title = request.customTitle?.trim()?.takeIf { it.isNotEmpty() } ?: normalized.domain,
                description = null,
                imageUrl = null,
                faviconUrl = null,
                notes = request.notes?.trim()?.takeIf { it.isNotEmpty() },
                readerContent = null,
                estimatedReadMinutes = 1,
                isFavorite = false,
                isRead = false,
                isArchived = false,
                collectionId = request.collectionId,
                metadataStatus = MetadataStatus.PENDING,
                createdAtEpochMillis = request.nowEpochMillis,
                updatedAtEpochMillis = request.nowEpochMillis,
            )
    }
