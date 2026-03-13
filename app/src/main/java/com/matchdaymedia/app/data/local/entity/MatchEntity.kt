package com.matchdaymedia.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "matches",
    indices = [
        Index(value = ["date", "homeTeam", "awayTeam"], unique = true),
    ],
)
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val date: String,
    val kickoffTime: String,
    val competition: String,
    val homeTeam: String,
    val awayTeam: String,
    val venue: String,
    val isHome: Boolean,
    val status: String,
    val homeScore: Int,
    val awayScore: Int,
    val notes: String,
    val opponentBadgeUri: String?,
    val competitionBadgeUri: String?,
    val createdAt: Long,
    val updatedAt: Long,
)

