package com.matchdaymedia.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "result_overrides",
    foreignKeys = [
        ForeignKey(
            entity = MatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["matchId"], unique = true),
    ],
)
data class ResultOverrideEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val matchId: Long,
    val homeScoreOverride: Int,
    val awayScoreOverride: Int,
    val overrideStatus: String?,
    val note: String?,
    val updatedAt: Long,
)

