package com.matchdaymedia.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.matchdaymedia.app.data.local.entity.SyncedFixtureEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncedFixtureDao {
    @Query("SELECT * FROM synced_fixtures ORDER BY date ASC, kickoffTime ASC")
    fun observeFixtures(): Flow<List<SyncedFixtureEntity>>

    @Query("DELETE FROM synced_fixtures")
    suspend fun clear()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(fixtures: List<SyncedFixtureEntity>)
}

