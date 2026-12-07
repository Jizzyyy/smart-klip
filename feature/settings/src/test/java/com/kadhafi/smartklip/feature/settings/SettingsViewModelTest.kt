package com.kadhafi.smartklip.feature.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.cash.turbine.test
import com.kadhafi.smartklip.core.datastore.ThemeMode
import com.kadhafi.smartklip.core.datastore.UserPreferencesDataSource
import com.kadhafi.smartklip.core.domain.BackupFormat
import com.kadhafi.smartklip.core.domain.BackupImportSummary
import com.kadhafi.smartklip.core.domain.BookmarkBackupRepository
import com.kadhafi.smartklip.core.domain.CloudSyncCoordinator
import com.kadhafi.smartklip.core.domain.CloudSyncSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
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
    fun `preference toggles persist through DataStore`() =
        runTest {
            val dataStore =
                PreferenceDataStoreFactory.create(
                    scope = backgroundScope,
                    produceFile = { tempFolder.newFile("test.preferences_pb") },
                )
            val dataSource = UserPreferencesDataSource(dataStore)
            val viewModel = SettingsViewModel(dataSource, FakeBackupRepo(), FakeCloudSyncCoordinator())

            viewModel.uiState.test {
                val initial = awaitItem()
                assertEquals(ThemeMode.SYSTEM, initial.themeMode)
                assertFalse(initial.reduceGlassEffect)
                assertTrue(initial.stripTrackingParams)

                viewModel.setThemeMode(ThemeMode.DARK)
                assertEquals(ThemeMode.DARK, awaitItem().themeMode)

                viewModel.setReduceGlassEffect(true)
                assertTrue(awaitItem().reduceGlassEffect)

                viewModel.setStripTrackingParams(false)
                assertFalse(awaitItem().stripTrackingParams)
            }
        }
}

private class FakeBackupRepo : BookmarkBackupRepository {
    override suspend fun exportBookmarks(format: BackupFormat): String = ""

    override suspend fun importBookmarks(
        rawContent: String,
        format: BackupFormat,
    ): BackupImportSummary = BackupImportSummary(0, 0, 0)
}

private class FakeCloudSyncCoordinator : CloudSyncCoordinator {
    override suspend fun syncNow(): CloudSyncSummary = CloudSyncSummary(0, 0, 1_000L)

    override fun scheduleBackgroundSync() = Unit
}
