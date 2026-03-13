package com.matchdaymedia.app.data.fixtures

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FixtureDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(fixtures: List<FixtureEntity>)

    @Query("DELETE FROM FixtureEntity")
    suspend fun clearAll()

    @Query("SELECT * FROM FixtureEntity ORDER BY date")
    fun getFixtures(): Flow<List<FixtureEntity>>
}

