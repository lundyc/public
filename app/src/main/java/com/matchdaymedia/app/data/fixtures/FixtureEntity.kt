package com.matchdaymedia.app.data.fixtures

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "FixtureEntity")
data class FixtureEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val date: String,
    val homeTeam: String,
    val awayTeam: String,
    val venue: String,
    val kickoff: String,
    val competition: String,
)

