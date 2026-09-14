package com.example.gullyscore.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TossDecision {
    BAT_FIRST, BOWL_FIRST
}

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val hostTeamName: String,
    val visitorTeamName: String,

    val playersPerTeam: Int,
    val overs: Int,

    val allowLastPlayerToBat: Boolean,
    val extraRunsForWidesAndNoBalls: Boolean,

    val tossWinner: String,
    val tossDecision: TossDecision,

    val createdAt: Long = System.currentTimeMillis()
)