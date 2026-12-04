package com.kadhafi.smartklip.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "smart_klip_prefs",
)

/**
 * Supported theme appearance modes.
 */
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

/**
 * Persisted user preferences for Smart Klip.
 */
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val reduceGlassEffect: Boolean = false,
    val stripTrackingParams: Boolean = true,
)

/**
 * Asynchronous, ANR-free preference store backed by Jetpack DataStore.
 */
@Singleton
class UserPreferencesDataSource
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
    ) {
        val preferences: Flow<UserPreferences> =
            dataStore.data.map { prefs ->
                val themeRaw = prefs[KEY_THEME_MODE] ?: ThemeMode.SYSTEM.name
                val themeMode =
                    runCatching { ThemeMode.valueOf(themeRaw) }.getOrDefault(ThemeMode.SYSTEM)
                UserPreferences(
                    themeMode = themeMode,
                    reduceGlassEffect = prefs[KEY_REDUCE_GLASS] ?: false,
                    stripTrackingParams = prefs[KEY_STRIP_TRACKING] ?: true,
                )
            }

        suspend fun setThemeMode(mode: ThemeMode) {
            dataStore.edit { prefs -> prefs[KEY_THEME_MODE] = mode.name }
        }

        suspend fun setReduceGlassEffect(enabled: Boolean) {
            dataStore.edit { prefs -> prefs[KEY_REDUCE_GLASS] = enabled }
        }

        suspend fun setStripTrackingParams(enabled: Boolean) {
            dataStore.edit { prefs -> prefs[KEY_STRIP_TRACKING] = enabled }
        }

        private companion object {
            val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
            val KEY_REDUCE_GLASS = booleanPreferencesKey("reduce_glass_effect")
            val KEY_STRIP_TRACKING = booleanPreferencesKey("strip_tracking_params")
        }
    }

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {
    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.userPrefsDataStore
}
