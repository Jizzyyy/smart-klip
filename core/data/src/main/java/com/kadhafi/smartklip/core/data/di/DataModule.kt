package com.kadhafi.smartklip.core.data.di

import com.kadhafi.smartklip.core.data.MetadataSyncScheduler
import com.kadhafi.smartklip.core.data.OfflineFirstBookmarkRepository
import com.kadhafi.smartklip.core.data.OfflineFirstCollectionRepository
import com.kadhafi.smartklip.core.data.backup.OfflineFirstBookmarkBackupRepository
import com.kadhafi.smartklip.core.data.worker.WorkManagerMetadataSyncScheduler
import com.kadhafi.smartklip.core.domain.BookmarkBackupRepository
import com.kadhafi.smartklip.core.domain.BookmarkRepository
import com.kadhafi.smartklip.core.domain.CollectionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds offline-first repositories and WorkManager schedulers into Hilt's [SingletonComponent].
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    @Singleton
    abstract fun bindBookmarkRepository(impl: OfflineFirstBookmarkRepository): BookmarkRepository

    @Binds
    @Singleton
    abstract fun bindCollectionRepository(impl: OfflineFirstCollectionRepository): CollectionRepository

    @Binds
    @Singleton
    abstract fun bindMetadataSyncScheduler(impl: WorkManagerMetadataSyncScheduler): MetadataSyncScheduler

    @Binds
    @Singleton
    abstract fun bindBookmarkBackupRepository(
        impl: OfflineFirstBookmarkBackupRepository,
    ): BookmarkBackupRepository
}
