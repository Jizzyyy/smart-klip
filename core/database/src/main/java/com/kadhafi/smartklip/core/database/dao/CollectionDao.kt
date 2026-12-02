package com.kadhafi.smartklip.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.kadhafi.smartklip.core.database.entity.CollectionEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data access object for visual bookmark collections.
 */
@Dao
interface CollectionDao {
    @Query("SELECT * FROM collections ORDER BY name ASC")
    fun observeAll(): Flow<List<CollectionEntity>>

    @Upsert
    suspend fun upsert(entity: CollectionEntity)

    @Query("DELETE FROM collections WHERE id = :id")
    suspend fun deleteById(id: String)
}
