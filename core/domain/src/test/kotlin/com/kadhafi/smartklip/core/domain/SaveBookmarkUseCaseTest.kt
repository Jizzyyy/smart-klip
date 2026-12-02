package com.kadhafi.smartklip.core.domain

import androidx.paging.PagingData
import com.kadhafi.smartklip.core.model.Bookmark
import com.kadhafi.smartklip.core.model.BookmarkFilter
import com.kadhafi.smartklip.core.model.MetadataStatus
import com.kadhafi.smartklip.core.model.Tag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveBookmarkUseCaseTest {
    @Test
    fun `invoke saves normalized bookmark with merged auto-tags and prevents duplicates`() =
        runTest {
            val fakeRepo = FakeBookmarkRepository()
            val useCase = SaveBookmarkUseCase(fakeRepo, AutoTagRulesEngine())

            val firstResult =
                useCase(
                    SaveBookmarkRequest(
                        rawInput = "https://github.com/chrisbanes/haze?utm_source=feed",
                        manualTags = listOf("Compose", "dev"),
                        nowEpochMillis = 1_000L,
                    ),
                )

            assertTrue(firstResult is SaveBookmarkResult.Saved)
            val saved = (firstResult as SaveBookmarkResult.Saved).bookmark
            assertEquals("https://github.com/chrisbanes/haze", saved.normalizedUrl)
            assertEquals(MetadataStatus.PENDING, saved.metadataStatus)
            assertEquals(listOf("compose", "dev"), fakeRepo.lastSavedTags)

            val duplicateResult =
                useCase(
                    SaveBookmarkRequest(rawInput = "https://github.com/chrisbanes/haze?fbclid=xyz"),
                )
            assertTrue(duplicateResult is SaveBookmarkResult.AlreadyExists)
        }

    @Test
    fun `invoke returns InvalidUrl for malformed input`() =
        runTest {
            val useCase = SaveBookmarkUseCase(FakeBookmarkRepository(), AutoTagRulesEngine())
            assertEquals(SaveBookmarkResult.InvalidUrl, useCase(SaveBookmarkRequest("not a url")))
        }
}

private class FakeBookmarkRepository : BookmarkRepository {
    private val stored = mutableMapOf<String, Bookmark>()
    var lastSavedTags: List<String> = emptyList()
        private set

    override fun observePagedBookmarks(filter: BookmarkFilter): Flow<PagingData<Bookmark>> = emptyFlow()

    override fun observeBookmarkById(id: String): Flow<Bookmark?> = emptyFlow()

    override fun observeTags(): Flow<List<Tag>> = emptyFlow()

    override suspend fun findByNormalizedUrl(normalizedUrl: String): Bookmark? = stored[normalizedUrl]

    override suspend fun saveBookmark(
        bookmark: Bookmark,
        tagNames: List<String>,
    ) {
        stored[bookmark.normalizedUrl] = bookmark
        lastSavedTags = tagNames
    }

    override suspend fun setFavorite(
        id: String,
        isFavorite: Boolean,
    ) = Unit

    override suspend fun setReadStatus(
        id: String,
        isRead: Boolean,
    ) = Unit

    override suspend fun setArchived(
        id: String,
        isArchived: Boolean,
    ) = Unit

    override suspend fun updateNotes(
        id: String,
        notes: String?,
    ) = Unit

    override suspend fun deleteBookmark(id: String) = Unit
}
