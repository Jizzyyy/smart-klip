package com.kadhafi.smartklip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kadhafi.smartklip.core.datastore.UserPreferences
import com.kadhafi.smartklip.core.datastore.UserPreferencesDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

private const val STOP_TIMEOUT_MS = 5_000L

/**
 * Exposes persisted [UserPreferences] to root activities for live theme and glass updates.
 */
@HiltViewModel
class MainViewModel
    @Inject
    constructor(
        preferencesDataSource: UserPreferencesDataSource,
    ) : ViewModel() {
        val preferences: StateFlow<UserPreferences> =
            preferencesDataSource.preferences.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UserPreferences(),
            )
    }
