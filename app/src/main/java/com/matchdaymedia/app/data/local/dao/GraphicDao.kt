package com.matchdaymedia.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.matchdaymedia.app.data.local.entity.GraphicEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GraphicDao {
    @Query("SELECT * FROM graphics WHERE matchId = :matchId ORDER BY createdAt DESC")
    fun observeByMatch(matchId: Long): Flow<List<GraphicEntity>>

    @Query("SELECT * FROM graphics ORDER BY COALESCE(exportedAt, createdAt) DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<GraphicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(graphic: GraphicEntity): Long

    @Query("UPDATE graphics SET filePath = :path, exportedAt = :exportedAt WHERE id = :graphicId")
    suspend fun markExported(graphicId: Long, path: String, exportedAt: Long)
}
