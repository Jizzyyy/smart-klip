package com.kadhafi.smartklip.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.kadhafi.smartklip.core.database.dao.BookmarkBackupDao
import com.kadhafi.smartklip.core.database.dao.BookmarkDao
import com.kadhafi.smartklip.core.database.dao.CollectionDao
import com.kadhafi.smartklip.core.database.dao.TagDao
import com.kadhafi.smartklip.core.database.entity.BookmarkEntity
import com.kadhafi.smartklip.core.database.entity.BookmarkFtsEntity
import com.kadhafi.smartklip.core.database.entity.BookmarkTagCrossRef
import com.kadhafi.smartklip.core.database.entity.CollectionEntity
import com.kadhafi.smartklip.core.database.entity.TagEntity
import com.kadhafi.smartklip.core.model.MetadataStatus

/**
 * Main Room database for Smart Klip with FTS4 search and automatic schema export.
 */
@Database(
    entities = [
        BookmarkEntity::class,
        BookmarkFtsEntity::class,
        CollectionEntity::class,
        TagEntity::class,
        BookmarkTagCrossRef::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(SmartKlipConverters::class)
abstract class SmartKlipDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao

    abstract fun bookmarkBackupDao(): BookmarkBackupDao

    abstract fun collectionDao(): CollectionDao

    abstract fun tagDao(): TagDao
}

class SmartKlipConverters {
    @TypeConverter
    fun fromMetadataStatus(status: MetadataStatus): String = status.name

    @TypeConverter
    fun toMetadataStatus(raw: String): MetadataStatus = MetadataStatus.valueOf(raw)
}
