package com.kadhafi.smartklip.feature.quicksave

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.cash.turbine.test
import com.kadhafi.smartklip.core.datastore.UserPreferencesDataSource
import com.kadhafi.smartklip.core.domain.AutoTagRulesEngine
import com.kadhafi.smartklip.core.domain.BookmarkRepository
import com.kadhafi.smartklip.core.domain.CollectionRepository
import com.kadhafi.smartklip.core.domain.SaveBookmarkUseCase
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
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class QuickSaveViewModelTest {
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
    fun `prefillSharedText extracts URL and save emits Saved event`() =
        runTest {
            val prefs =
                UserPreferencesDataSource(
                    PreferenceDataStoreFactory.create(
                        scope = backgroundScope,
                        produceFile = { tempFolder.newFile("qs1.preferences_pb") },
                    ),
                )
            val viewModel =
                QuickSaveViewModel(
                    saveBookmarkUseCase = SaveBookmarkUseCase(FakeQuickSaveRepo(), AutoTagRulesEngine()),
                    preferencesDataSource = prefs,
                    collectionRepository = FakeQuickSaveCollectionRepo(),
                )

            viewModel.uiState.test {
                assertEquals("", awaitItem().urlInput)
                viewModel.prefillSharedText("Look at this: https://kotlinlang.org/docs?utm_source=x")
                assertEquals("https://kotlinlang.org/docs?utm_source=x", awaitItem().urlInput)
            }

            viewModel.events.test {
                viewModel.save()
                advanceUntilIdle()
                assertEquals(QuickSaveEvent.Saved, awaitItem())
            }
        }

    @Test
    fun `save with invalid URL exposes error message`() =
        runTest {
            val prefs =
                UserPreferencesDataSource(
                    PreferenceDataStoreFactory.create(
                        scope = backgroundScope,
                        produceFile = { tempFolder.newFile("qs2.preferences_pb") },
                    ),
                )
            val viewModel =
                QuickSaveViewModel(
                    saveBookmarkUseCase = SaveBookmarkUseCase(FakeQuickSaveRepo(), AutoTagRulesEngine()),
                    preferencesDataSource = prefs,
                    collectionRepository = FakeQuickSaveCollectionRepo(),
                )

            viewModel.uiState.test {
                assertEquals(null, awaitItem().errorMessage)
                viewModel.onUrlChange("not-a-valid-url")
                awaitItem()
                viewModel.save()
                var current = awaitItem()
                if (current.errorMessage == null) {
                    current = awaitItem()
                }
                assertNotNull(current.errorMessage)
            }
        }
}

private class FakeQuickSaveRepo : BookmarkRepository {
    override fun observePagedBookmarks(filter: BookmarkFilter) = emptyFlow<androidx.paging.PagingData<Bookmark>>()

    override fun observeBookmarkById(id: String): Flow<Bookmark?> = emptyFlow()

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
    ) = Unit

    override suspend fun deleteBookmark(id: String) = Unit
}

private class FakeQuickSaveCollectionRepo : CollectionRepository {
    override fun observeCollections(): Flow<List<CollectionFolder>> = MutableStateFlow(emptyList())

    override suspend fun upsertCollection(collection: CollectionFolder) = Unit

    override suspend fun deleteCollection(id: String) = Unit
}
