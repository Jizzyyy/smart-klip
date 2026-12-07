package com.kadhafi.smartklip.core.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.kadhafi.smartklip.core.database.dao.BookmarkBackupDao
import com.kadhafi.smartklip.core.database.dao.BookmarkDao
import com.kadhafi.smartklip.core.database.entity.toDomain
import com.kadhafi.smartklip.core.database.entity.toEntity
import com.kadhafi.smartklip.core.datastore.UserPreferencesDataSource
import com.kadhafi.smartklip.core.domain.BookmarkConflictResolver
import com.kadhafi.smartklip.core.domain.CloudSyncCoordinator
import com.kadhafi.smartklip.core.domain.CloudSyncProvider
import com.kadhafi.smartklip.core.domain.CloudSyncSummary
import com.kadhafi.smartklip.core.model.Bookmark
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit
import javax.inject.Inject

private const val SYNC_BACKOFF_SECONDS = 30L

/**
 * Default offline-safe [CloudSyncProvider] ready to be swapped with a Supabase/Firebase client.
 */
class LocalOnlyCloudSyncProvider
    @Inject
    constructor() : CloudSyncProvider {
        override suspend fun pushUpdated(bookmarks: List<Bookmark>): Int = bookmarks.size

        override suspend fun pullSince(sinceEpochMillis: Long): List<Bookmark> = emptyList()
    }

/**
 * WorkManager-backed [CloudSyncCoordinator] performing incremental last-write-wins sync.
 */
class WorkManagerCloudSyncCoordinator
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val backupDao: BookmarkBackupDao,
        private val bookmarkDao: BookmarkDao,
        private val preferencesDataSource: UserPreferencesDataSource,
        private val provider: CloudSyncProvider,
    ) : CloudSyncCoordinator {
        override suspend fun syncNow(): CloudSyncSummary {
            val lastSynced = preferencesDataSource.preferences.first().lastSyncedEpochMillis ?: 0L
            val allLocal = backupDao.getAllWithTags().map { it.toDomain() }
            val dirtyLocal = allLocal.filter { it.updatedAtEpochMillis > lastSynced }

            val pushed = provider.pushUpdated(dirtyLocal)
            val remoteUpdates = provider.pullSince(lastSynced)

            val localById = allLocal.associateBy { it.id }
            remoteUpdates.forEach { remote ->
                val existing = localById[remote.id]
                val winner =
                    if (existing != null) {
                        BookmarkConflictResolver.resolve(local = existing, remote = remote)
                    } else {
                        remote
                    }
                bookmarkDao.upsert(winner.toEntity())
            }

            val now = System.currentTimeMillis()
            preferencesDataSource.setLastSyncedEpochMillis(now)
            return CloudSyncSummary(
                pushedCount = pushed,
                pulledCount = remoteUpdates.size,
                syncedAtEpochMillis = now,
            )
        }

        override fun scheduleBackgroundSync() {
            val constraints =
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()

            val request =
                OneTimeWorkRequestBuilder<CloudSyncWorker>()
                    .setConstraints(constraints)
                    .setBackoffCriteria(
                        BackoffPolicy.EXPONENTIAL,
                        SYNC_BACKOFF_SECONDS,
                        TimeUnit.SECONDS,
                    )
                    .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "sync_bookmarks_cloud",
                ExistingWorkPolicy.KEEP,
                request,
            )
        }
    }

/**
 * Background worker executing incremental cloud synchronization.
 */
@HiltWorker
class CloudSyncWorker
    @AssistedInject
    constructor(
        @Assisted appContext: Context,
        @Assisted workerParams: WorkerParameters,
        private val coordinator: CloudSyncCoordinator,
    ) : CoroutineWorker(appContext, workerParams) {
        override suspend fun doWork(): Result =
            runCatching {
                coordinator.syncNow()
                Result.success()
            }.getOrElse {
                Result.retry()
            }
    }
