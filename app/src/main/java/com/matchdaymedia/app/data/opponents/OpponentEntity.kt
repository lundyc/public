package com.matchdaymedia.app.data.opponents

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "opponents",
    indices = [Index(value = ["name"], unique = true)],
)
data class OpponentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
)

