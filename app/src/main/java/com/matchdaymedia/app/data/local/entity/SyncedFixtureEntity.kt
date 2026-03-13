package com.matchdaymedia.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "synced_fixtures")
data class SyncedFixtureEntity(
    @PrimaryKey val id: String,
    val date: String,
    val kickoffTime: String,
    val competition: String,
    val homeTeam: String,
    val awayTeam: String,
    val venue: String,
)

