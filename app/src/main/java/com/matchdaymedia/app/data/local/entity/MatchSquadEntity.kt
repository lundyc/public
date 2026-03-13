package com.matchdaymedia.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "match_squad",
    foreignKeys = [
        ForeignKey(
            entity = MatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["matchId"]),
        Index(value = ["playerId"]),
    ],
)
data class MatchSquadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val matchId: Long,
    val playerId: Long,
    val isStarting: Boolean,
    val benchOrder: Int?,
)

