package com.matchdaymedia.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "match_events",
    foreignKeys = [
        ForeignKey(
            entity = MatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["matchId"]),
        Index(value = ["createdAt"]),
    ],
)
data class MatchEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val matchId: Long,
    val minute: Int?,
    val type: String,
    val primaryPlayerName: String?,
    val secondaryPlayerName: String?,
    val teamSide: String,
    val homeScoreAfter: Int?,
    val awayScoreAfter: Int?,
    val notes: String,
    val createdAt: Long,
)

