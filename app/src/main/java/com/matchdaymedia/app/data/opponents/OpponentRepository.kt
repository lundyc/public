package com.matchdaymedia.app.data.opponents

import androidx.room.withTransaction
import com.matchdaymedia.app.data.local.MatchdayDatabase
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface OpponentRepository {
    fun observeOpponents(): Flow<List<String>>
    suspend fun replaceOpponents(names: List<String>)
}

@Singleton
class OpponentRepositoryImpl @Inject constructor(
    private val database: MatchdayDatabase,
) : OpponentRepository {
    override fun observeOpponents(): Flow<List<String>> {
        return database.opponentDao().observeOpponents().map { rows -> rows.map { it.name } }
    }

    override suspend fun replaceOpponents(names: List<String>) {
        val distinct = names.map { it.trim() }.filter { it.isNotBlank() }.distinct().sorted()
        database.withTransaction {
            database.opponentDao().clearAll()
            database.opponentDao().insertAll(distinct.map { name -> OpponentEntity(name = name) })
        }
    }
}

