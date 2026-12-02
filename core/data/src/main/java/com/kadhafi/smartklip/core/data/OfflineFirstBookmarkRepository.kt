package com.kadhafi.smartklip.core.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.kadhafi.smartklip.core.database.dao.BookmarkDao
import com.kadhafi.smartklip.core.database.dao.BookmarkQueryBuilder
import com.kadhafi.smartklip.core.database.dao.TagDao
import com.kadhafi.smartklip.core.database.entity.TagEntity
import com.kadhafi.smartklip.core.database.entity.toDomain
import com.kadhafi.smartklip.core.database.entity.toEntity
import com.kadhafi.smartklip.core.domain.BookmarkRepository
import com.kadhafi.smartklip.core.model.Bookmark
import com.kadhafi.smartklip.core.model.BookmarkFilter
import com.kadhafi.smartklip.core.model.Tag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

private const val PAGE_SIZE = 25
private const val PREFETCH_DISTANCE = 10
private const val MAX_CACHED_ITEMS = 150

/**
 * Offline-first [BookmarkRepository] backed by Room, Paging 3, and background WorkManager sync.
 */
class OfflineFirstBookmarkRepository
    @Inject
    constructor(
        private val bookmarkDao: BookmarkDao,
        private val tagDao: TagDao,
        private val metadataSyncScheduler: MetadataSyncScheduler,
    ) : BookmarkRepository {
        override fun observePagedBookmarks(filter: BookmarkFilter): Flow<PagingData<Bookmark>> {
            val query = BookmarkQueryBuilder.buildPagingQuery(filter)
            return Pager(
                config =
                    PagingConfig(
                        pageSize = PAGE_SIZE,
                        prefetchDistance = PREFETCH_DISTANCE,
                        maxSize = MAX_CACHED_ITEMS,
                        enablePlaceholders = false,
                    ),
                pagingSourceFactory = { bookmarkDao.pagingSource(query) },
            ).flow.map { pagingData ->
                pagingData.map { it.toDomain() }
            }
        }

        override fun observeBookmarkById(id: String): Flow<Bookmark?> {
            return bookmarkDao.observeById(id).map { entity -> entity?.toDomain() }
        }

        override fun observeTags(): Flow<List<Tag>> {
            return tagDao.observeAll().map { entities -> entities.map { entity -> entity.toDomain() } }
        }

        override suspend fun findByNormalizedUrl(normalizedUrl: String): Bookmark? =
            bookmarkDao.getByNormalizedUrl(normalizedUrl)?.let { entity ->
                bookmarkDao.observeById(entity.id).first()?.toDomain()
            }

        override suspend fun saveBookmark(
            bookmark: Bookmark,
            tagNames: List<String>,
        ) {
            bookmarkDao.upsert(bookmark.toEntity())

            val existingTagsByName = tagDao.observeAll().first().associateBy { it.name.lowercase(Locale.ROOT) }
            val normalizedNames =
                tagNames
                    .map { it.trim().lowercase(Locale.ROOT) }
                    .filter { it.isNotBlank() }
                    .distinct()

            val resolvedTags =
                normalizedNames.map { name ->
                    existingTagsByName[name] ?: TagEntity(id = UUID.randomUUID().toString(), name = name)
                }

            val missingTags = resolvedTags.filter { it.name !in existingTagsByName }
            if (missingTags.isNotEmpty()) {
                tagDao.upsertAll(missingTags)
            }
            tagDao.replaceBookmarkTags(
                bookmarkId = bookmark.id,
                tagIds = resolvedTags.map { it.id },
            )

            metadataSyncScheduler.scheduleMetadataFetch(bookmarkId = bookmark.id, url = bookmark.url)
        }

        override suspend fun setFavorite(
            id: String,
            isFavorite: Boolean,
        ) {
            bookmarkDao.updateFavorite(
                id = id,
                isFavorite = isFavorite,
                updatedAt = System.currentTimeMillis(),
            )
        }

        override suspend fun setReadStatus(
            id: String,
            isRead: Boolean,
        ) {
            bookmarkDao.updateReadStatus(
                id = id,
                isRead = isRead,
                updatedAt = System.currentTimeMillis(),
            )
        }

        override suspend fun setArchived(
            id: String,
            isArchived: Boolean,
        ) {
            bookmarkDao.updateArchived(
                id = id,
                isArchived = isArchived,
                updatedAt = System.currentTimeMillis(),
            )
        }

        override suspend fun updateNotes(
            id: String,
            notes: String?,
        ) {
            bookmarkDao.updateNotes(
                id = id,
                notes = notes,
                updatedAt = System.currentTimeMillis(),
            )
        }

        override suspend fun deleteBookmark(id: String) {
            bookmarkDao.deleteById(id)
        }
    }
