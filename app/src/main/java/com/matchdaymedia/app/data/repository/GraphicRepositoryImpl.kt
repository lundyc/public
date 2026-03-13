package com.matchdaymedia.app.data.repository

import com.matchdaymedia.app.data.local.MatchdayDatabase
import com.matchdaymedia.app.data.local.toDomain
import com.matchdaymedia.app.data.local.toEntity
import com.matchdaymedia.app.domain.model.Graphic
import com.matchdaymedia.app.domain.repository.GraphicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GraphicRepositoryImpl @Inject constructor(
    private val database: MatchdayDatabase,
) : GraphicRepository {
    override fun observeGraphics(matchId: Long): Flow<List<Graphic>> {
        return database.graphicDao().observeByMatch(matchId).map { rows -> rows.map { it.toDomain() } }
    }

    override fun observeRecentGraphics(limit: Int): Flow<List<Graphic>> {
        return database.graphicDao().observeRecent(limit).map { rows -> rows.map { it.toDomain() } }
    }

    override suspend fun addGraphic(graphic: Graphic): Long {
        return database.graphicDao().insert(graphic.toEntity())
    }

    override suspend fun markExported(graphicId: Long, path: String, exportedAt: Long) {
        database.graphicDao().markExported(graphicId, path, exportedAt)
    }
}
