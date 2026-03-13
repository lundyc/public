package com.matchdaymedia.app.domain.repository

import com.matchdaymedia.app.domain.model.BrandingConfig
import kotlinx.coroutines.flow.Flow

interface BrandingRepository {
    fun observeBranding(): Flow<BrandingConfig>
    suspend fun updateBranding(config: BrandingConfig)
}

