package com.kadhafi.smartklip.feature.detail

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.paging.PagingData
import app.cash.turbine.test
import com.kadhafi.smartklip.core.datastore.UserPreferencesDataSource
import com.kadhafi.smartklip.core.domain.ArticleSummarizer
import com.kadhafi.smartklip.core.domain.BookmarkRepository
import com.kadhafi.smartklip.core.model.Bookmark
import com.kadhafi.smartklip.core.model.BookmarkFilter
import com.kadhafi.smartklip.core.model.MetadataStatus
import com.kadhafi.smartklip.core.model.Tag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `reader mode font size clamps and saveNotes updates repository`() =
        runTest {
            val repo = FakeDetailBookmarkRepository()
            val prefs =
                UserPreferencesDataSource(
                    PreferenceDataStoreFactory.create(
                        scope = backgroundScope,
                        produceFile = { tempFolder.newFile("detail.preferences_pb") },
                    ),
                )
            val savedState = SavedStateHandle(mapOf(DetailViewModel.BOOKMARK_ID_ARG to "b-1"))
            val viewModel = DetailViewModel(savedState, repo, prefs, FakeSummarizer())

            viewModel.uiState.test {
                awaitItem()
                val loaded = awaitItem()
                assertEquals("Sample Klip", loaded.bookmark?.title)

                viewModel.toggleReaderMode()
                assertTrue(awaitItem().isReaderMode)

                viewModel.adjustReaderFontSize(10)
                assertEquals(22, awaitItem().readerFontSizeSp)

                viewModel.onNotesChange("  Key insight  ")
                awaitItem()
                viewModel.saveNotes()
                advanceUntilIdle()
                assertEquals("Key insight", repo.lastNotes)
            }
        }
}

private class FakeDetailBookmarkRepository : BookmarkRepository {
    var lastNotes: String? = null
    private val bookmarkFlow =
        MutableStateFlow<Bookmark?>(
            Bookmark(
                id = "b-1",
                url = "https://example.com",
                normalizedUrl = "https://example.com",
                domain = "example.com",
                title = "Sample Klip",
                description = "Desc",
                imageUrl = null,
                faviconUrl = null,
                notes = null,
                readerContent = "Clean article content",
                estimatedReadMinutes = 3,
                isFavorite = false,
                isRead = false,
                isArchived = false,
                collectionId = null,
                metadataStatus = MetadataStatus.FETCHED,
                createdAtEpochMillis = 1L,
                updatedAtEpochMillis = 1L,
            ),
        )

    override fun observePagedBookmarks(filter: BookmarkFilter): Flow<PagingData<Bookmark>> = emptyFlow()

    override fun observeBookmarkById(id: String): Flow<Bookmark?> = bookmarkFlow

    override fun observeTags(): Flow<List<Tag>> = emptyFlow()

    override suspend fun findByNormalizedUrl(normalizedUrl: String): Bookmark? = null

    override suspend fun saveBookmark(
        bookmark: Bookmark,
        tagNames: List<String>,
    ) = Unit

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
    ) {
        lastNotes = notes
    }

    override suspend fun deleteBookmark(id: String) = Unit
}

private class FakeSummarizer : ArticleSummarizer {
    override suspend fun summarize(
        apiKey: String,
        title: String,
        content: String,
    ): String = "- Summary point"
}
