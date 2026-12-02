package com.kadhafi.smartklip.core.data.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.kadhafi.smartklip.core.data.MetadataSyncScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

private const val INITIAL_BACKOFF_SECONDS = 15L

/**
 * Enqueues deduplicated WorkManager tasks constrained on network connectivity.
 */
class WorkManagerMetadataSyncScheduler
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : MetadataSyncScheduler {
        override fun scheduleMetadataFetch(
            bookmarkId: String,
            url: String,
        ) {
            val constraints =
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()

            val request =
                OneTimeWorkRequestBuilder<MetadataFetchWorker>()
                    .setConstraints(constraints)
                    .setBackoffCriteria(
                        BackoffPolicy.EXPONENTIAL,
                        INITIAL_BACKOFF_SECONDS,
                        TimeUnit.SECONDS,
                    )
                    .setInputData(
                        workDataOf(
                            MetadataFetchWorker.KEY_BOOKMARK_ID to bookmarkId,
                            MetadataFetchWorker.KEY_BOOKMARK_URL to url,
                        ),
                    )
                    .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "fetch_meta_$bookmarkId",
                ExistingWorkPolicy.KEEP,
                request,
            )
        }
    }
