package com.kadhafi.smartklip.core.database.di

import android.content.Context
import androidx.room.Room
import com.kadhafi.smartklip.core.database.SmartKlipDatabase
import com.kadhafi.smartklip.core.database.dao.BookmarkBackupDao
import com.kadhafi.smartklip.core.database.dao.BookmarkDao
import com.kadhafi.smartklip.core.database.dao.CollectionDao
import com.kadhafi.smartklip.core.database.dao.TagDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Provides singleton Room database and DAO instances scoped to the application lifecycle.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideSmartKlipDatabase(
        @ApplicationContext context: Context,
    ): SmartKlipDatabase =
        Room.databaseBuilder(
            context,
            SmartKlipDatabase::class.java,
            "smart_klip.db",
        ).build()

    @Provides
    fun provideBookmarkDao(database: SmartKlipDatabase): BookmarkDao = database.bookmarkDao()

    @Provides
    fun provideBookmarkBackupDao(database: SmartKlipDatabase): BookmarkBackupDao = database.bookmarkBackupDao()

    @Provides
    fun provideCollectionDao(database: SmartKlipDatabase): CollectionDao = database.collectionDao()

    @Provides
    fun provideTagDao(database: SmartKlipDatabase): TagDao = database.tagDao()
}
