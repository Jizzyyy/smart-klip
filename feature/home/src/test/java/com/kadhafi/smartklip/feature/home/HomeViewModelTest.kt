package com.kadhafi.smartklip.feature.home

import androidx.paging.PagingData
import app.cash.turbine.test
import com.kadhafi.smartklip.core.domain.BookmarkRepository
import com.kadhafi.smartklip.core.model.Bookmark
import com.kadhafi.smartklip.core.model.BookmarkFilter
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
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
    fun `uiState updates query, quickFilter, tags, and archive actions`() =
        runTest {
            val repo = FakeHomeBookmarkRepository()
            val viewModel = HomeViewModel(repo)

            viewModel.uiState.test {
                assertEquals(HomeUiState(), awaitItem())

                viewModel.onQueryChange("compose")
                assertEquals("compose", awaitItem().query)

                viewModel.onQuickFilterSelected(HomeQuickFilter.FAVORITES)
                assertEquals(HomeQuickFilter.FAVORITES, awaitItem().quickFilter)

                viewModel.setArchived("id-1", archived = true)
                advanceUntilIdle()
                assertEquals(true, repo.archivedState["id-1"])

                viewModel.setArchived("id-1", archived = false)
                advanceUntilIdle()
                assertEquals(false, repo.archivedState["id-1"])
            }
        }
}

private class FakeHomeBookmarkRepository : BookmarkRepository {
    val archivedState = mutableMapOf<String, Boolean>()
    private val tagsFlow = MutableStateFlow(listOf(Tag(id = "t1", name = "compose")))

    override fun observePagedBookmarks(filter: BookmarkFilter): Flow<PagingData<Bookmark>> = emptyFlow()

    override fun observeBookmarkById(id: String): Flow<Bookmark?> = emptyFlow()

    override fun observeTags(): Flow<List<Tag>> = tagsFlow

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
    ) {
        archivedState[id] = isArchived
    }

    override suspend fun updateNotes(
        id: String,
        notes: String?,
    ) = Unit

    override suspend fun deleteBookmark(id: String) = Unit
}
