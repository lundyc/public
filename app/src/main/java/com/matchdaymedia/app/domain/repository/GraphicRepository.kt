package com.matchdaymedia.app.domain.repository

import com.matchdaymedia.app.domain.model.Graphic
import kotlinx.coroutines.flow.Flow

interface GraphicRepository {
    fun observeGraphics(matchId: Long): Flow<List<Graphic>>
    fun observeRecentGraphics(limit: Int = 20): Flow<List<Graphic>>
    suspend fun addGraphic(graphic: Graphic): Long
    suspend fun markExported(graphicId: Long, path: String, exportedAt: Long)
}
