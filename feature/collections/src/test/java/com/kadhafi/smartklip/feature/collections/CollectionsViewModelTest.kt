package com.kadhafi.smartklip.feature.collections

import androidx.paging.PagingData
import app.cash.turbine.test
import com.kadhafi.smartklip.core.domain.BookmarkRepository
import com.kadhafi.smartklip.core.domain.CollectionRepository
import com.kadhafi.smartklip.core.model.Bookmark
import com.kadhafi.smartklip.core.model.BookmarkFilter
import com.kadhafi.smartklip.core.model.CollectionFolder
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
class CollectionsViewModelTest {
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
    fun `createCollection and deleteCollection update repository state`() =
        runTest {
            val collectionRepo = FakeCollectionsRepo()
            val viewModel = CollectionsViewModel(collectionRepo, FakeTagsBookmarkRepo())

            viewModel.uiState.test {
                assertEquals(CollectionsUiState(), awaitItem())

                viewModel.createCollection("  Design Inspiration  ")
                advanceUntilIdle()
                val afterCreate = awaitItem()
                assertEquals(1, afterCreate.collections.size)
                assertEquals("Design Inspiration", afterCreate.collections.first().name)

                val createdId = afterCreate.collections.first().id
                viewModel.deleteCollection(createdId)
                advanceUntilIdle()
                assertEquals(0, awaitItem().collections.size)
            }
        }
}

private class FakeCollectionsRepo : CollectionRepository {
    private val items = MutableStateFlow<List<CollectionFolder>>(emptyList())

    override fun observeCollections(): Flow<List<CollectionFolder>> = items

    override suspend fun upsertCollection(collection: CollectionFolder) {
        items.value = items.value + collection
    }

    override suspend fun deleteCollection(id: String) {
        items.value = items.value.filterNot { it.id == id }
    }
}

private class FakeTagsBookmarkRepo : BookmarkRepository {
    override fun observePagedBookmarks(filter: BookmarkFilter): Flow<PagingData<Bookmark>> = emptyFlow()

    override fun observeBookmarkById(id: String): Flow<Bookmark?> = emptyFlow()

    override fun observeTags(): Flow<List<Tag>> = MutableStateFlow(emptyList())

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
    ) = Unit

    override suspend fun deleteBookmark(id: String) = Unit
}
