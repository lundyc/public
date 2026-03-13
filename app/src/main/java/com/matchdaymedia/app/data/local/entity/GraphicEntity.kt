package com.matchdaymedia.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "graphics",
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
        Index(value = ["graphicType"]),
    ],
)
data class GraphicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val matchId: Long,
    val graphicType: String,
    val aspectRatio: String,
    val filePath: String?,
    val createdAt: Long,
    val exportedAt: Long?,
)

