package com.example.gullyscore.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TossDecision {
    BAT_FIRST,
    BOWL_FIRST
}

enum class MatchStatus {
    LIVE,
    COMPLETED
}

enum class Team {
    HOST,
    VISITOR,
}

enum class Innings {
    FIRST,
    SECOND
}

enum class MatchResultType {
    WON_BY_RUNS,
    WON_BY_WICKETS,
    TIE,
    NO_RESULT
}

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Teams
    val hostTeamName: String,
    val visitorTeamName: String,

    // Match configuration
    val playersPerTeam: Int,
    val overs: Int,

    val allowLastPlayerToBat: Boolean,
    val extraRunsForWidesAndNoBalls: Boolean,

    // Toss
    val tossWinner: String,
    val tossDecision: TossDecision,

    // Match status
    val status: MatchStatus = MatchStatus.LIVE,
    val currentInnings: Innings = Innings.FIRST,

    // Host team score
    val hostRuns: Int = 0,
    val hostBallsPlayed: Int = 0,
    val hostWickets: Int = 0,

    // Visitor team score
    val visitorRuns: Int = 0,
    val visitorBallsPlayed: Int = 0,
    val visitorWickets: Int = 0,

    // Match result
    val winner: Team? = null,
    val resultMargin: Int? = null,
    val resultType: MatchResultType? = null,

    // Metadata
    val createdAt: Long = System.currentTimeMillis()
)