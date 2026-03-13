package com.matchdaymedia.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matchdaymedia.app.data.local.seed.DatabaseSeeder
import com.matchdaymedia.app.util.work.SyncScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class RootViewModel @Inject constructor(
    private val databaseSeeder: DatabaseSeeder,
    private val syncScheduler: SyncScheduler,
) : ViewModel() {

    init {
        viewModelScope.launch {
            databaseSeeder.ensureSeeded()
            syncScheduler.schedulePeriodicSync()
        }
    }
}

