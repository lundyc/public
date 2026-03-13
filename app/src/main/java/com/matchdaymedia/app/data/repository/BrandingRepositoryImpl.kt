package com.matchdaymedia.app.data.repository

import com.matchdaymedia.app.data.local.preferences.BrandingDataStore
import com.matchdaymedia.app.domain.model.BrandingConfig
import com.matchdaymedia.app.domain.repository.BrandingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BrandingRepositoryImpl @Inject constructor(
    private val dataStore: BrandingDataStore,
) : BrandingRepository {
    override fun observeBranding(): Flow<BrandingConfig> = dataStore.brandingFlow

    override suspend fun updateBranding(config: BrandingConfig) {
        dataStore.update(config)
    }
}

