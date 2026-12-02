package com.kadhafi.smartklip.core.data

import com.kadhafi.smartklip.core.database.dao.CollectionDao
import com.kadhafi.smartklip.core.database.entity.toDomain
import com.kadhafi.smartklip.core.database.entity.toEntity
import com.kadhafi.smartklip.core.domain.CollectionRepository
import com.kadhafi.smartklip.core.model.CollectionFolder
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Offline-first [CollectionRepository] backed by Room.
 */
class OfflineFirstCollectionRepository
    @Inject
    constructor(
        private val collectionDao: CollectionDao,
    ) : CollectionRepository {
        override fun observeCollections(): Flow<List<CollectionFolder>> =
            collectionDao.observeAll().map { entities -> entities.map { it.toDomain() } }

        override suspend fun upsertCollection(collection: CollectionFolder) {
            collectionDao.upsert(collection.toEntity())
        }

        override suspend fun deleteCollection(id: String) {
            collectionDao.deleteById(id)
        }
    }
