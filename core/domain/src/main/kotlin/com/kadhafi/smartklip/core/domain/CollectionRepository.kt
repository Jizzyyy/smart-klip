package com.kadhafi.smartklip.core.domain

import com.kadhafi.smartklip.core.model.CollectionFolder
import kotlinx.coroutines.flow.Flow

/**
 * Repository contract for visual bookmark collection folders.
 */
interface CollectionRepository {
    fun observeCollections(): Flow<List<CollectionFolder>>

    suspend fun upsertCollection(collection: CollectionFolder)

    suspend fun deleteCollection(id: String)
}
