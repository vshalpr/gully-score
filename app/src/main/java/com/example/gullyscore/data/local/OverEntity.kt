package com.example.gullyscore.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "overs",
    foreignKeys = [
        ForeignKey(
            entity = MatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("matchId")]
)
data class OverEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val matchId: Long,
    val innings: Innings,
    val overNumber: Int,
)