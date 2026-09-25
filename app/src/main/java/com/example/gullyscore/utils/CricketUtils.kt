package com.example.gullyscore.utils

import com.example.gullyscore.data.local.Innings
import com.example.gullyscore.data.local.MatchEntity
import com.example.gullyscore.data.local.TossDecision

const val NOT_AVAILABLE = "N/A"

fun getBattingTeam(match: MatchEntity?): String {
    if (match == null) {
        return NOT_AVAILABLE
    }

    val tossLoser = if (match.tossWinner == match.hostTeamName) {
        match.visitorTeamName
    } else {
        match.hostTeamName
    }

    return if (match.currentInnings == Innings.FIRST) {
        if (match.tossDecision == TossDecision.BAT_FIRST) {
            match.tossWinner
        } else {
            tossLoser
        }
    } else {
        if (match.tossDecision == TossDecision.BOWL_FIRST) {
            match.tossWinner
        } else {
            tossLoser
        }
    }
}

fun getTarget(match: MatchEntity?): Int? {
    if (match == null || match.currentInnings == Innings.FIRST) {
        return null
    }

    val battingTeam = getBattingTeam(match)

    return when (battingTeam) {
        match.hostTeamName -> {
            match.visitorRuns + 1
        }

        match.visitorTeamName -> {
            match.hostRuns + 1
        }

        else -> {
            null
        }
    }
}

fun getRunsNeeded(match: MatchEntity?): Int? {
    if (match == null || match.currentInnings == Innings.FIRST) {
        return null
    }

    val target = getTarget(match) ?: 0

    val battingTeam = getBattingTeam(match)

    return when (battingTeam) {
        match.hostTeamName -> {
            target - match.hostRuns
        }

        match.visitorTeamName -> {
            target - match.visitorRuns
        }

        else -> {
            null
        }
    }
}

fun getBattingTeamScore(match: MatchEntity?): String {
    if (match == null) {
        return NOT_AVAILABLE
    }

    val battingTeam = getBattingTeam(match)

    return when (battingTeam) {
        match.hostTeamName -> {
            formatTeamScore(match.hostRuns, match.hostWickets)
        }

        match.visitorTeamName -> {
            formatTeamScore(match.visitorRuns, match.visitorWickets)
        }

        else -> {
            NOT_AVAILABLE
        }
    }
}

fun getBattingTeamFormattedBallsPlayed(match: MatchEntity?): String {
    if (match == null) {
        return NOT_AVAILABLE
    }

    val battingTeam = getBattingTeam(match)

    return when (battingTeam) {
        match.hostTeamName -> {
            match.hostBallsPlayed.toFormattedOvers()
        }

        match.visitorTeamName -> {
            match.visitorBallsPlayed.toFormattedOvers()
        }

        else -> {
            NOT_AVAILABLE
        }
    }
}

fun calculateRunRate(runs: Int, balls: Int): Double {
    if (balls == 0) return 0.0

    val runsPerBall: Double = runs.toDouble() / balls
    return runsPerBall * 6
}

fun getCurrentRunRate(match: MatchEntity?): Double {
    if (match == null) {
        return 0.0
    }

    val battingTeam = getBattingTeam(match)

    return when (battingTeam) {
        match.hostTeamName -> {
            calculateRunRate(match.hostRuns, match.hostBallsPlayed)
        }

        match.visitorTeamName -> {
            calculateRunRate(match.visitorRuns, match.visitorBallsPlayed)
        }

        else -> {
            0.0
        }
    }
}

fun getRequiredRunRate(match: MatchEntity?): Double {
    if (match == null) {
        return 0.0
    }

    val battingTeam = getBattingTeam(match)

    val runsNeeded = getRunsNeeded(match) ?: 0
    val remainingBalls = getRemainingBalls(match) ?: 0

    return when (battingTeam) {
        match.hostTeamName -> {
            calculateRunRate(runsNeeded, remainingBalls)
        }

        match.visitorTeamName -> {
            calculateRunRate(runsNeeded, remainingBalls)
        }

        else -> {
            0.0
        }
    }
}

fun getRemainingBalls(match: MatchEntity?): Int? {
    if (match == null || match.currentInnings == Innings.FIRST) {
        return null
    }

    val totalBalls = match.overs * 6

    val battingTeam = getBattingTeam(match)

    return when (battingTeam) {
        match.hostTeamName -> {
            totalBalls - match.hostBallsPlayed
        }

        match.visitorTeamName -> {
            totalBalls - match.visitorBallsPlayed
        }

        else -> {
            null
        }
    }
}

fun getFirstInningsTeamName(match: MatchEntity?): String {
    if (match == null) return NOT_AVAILABLE
    val tossLoser = if (match.tossWinner == match.hostTeamName) {
        match.visitorTeamName
    } else {
        match.hostTeamName
    }

    return if (match.tossDecision == TossDecision.BAT_FIRST) {
        match.tossWinner
    } else {
        tossLoser
    }
}

fun getSecondInningsTeamName(match: MatchEntity?): String {
    if (match == null) return NOT_AVAILABLE
    val firstInningsTeam = getFirstInningsTeamName(match)
    return if (firstInningsTeam == match.hostTeamName) {
        match.visitorTeamName
    } else {
        match.hostTeamName
    }
}

fun getTeamRuns(match: MatchEntity?, teamName: String): Int {
    if (match == null) return 0
    return if (teamName == match.hostTeamName) match.hostRuns else match.visitorRuns
}

fun getTeamWickets(match: MatchEntity?, teamName: String): Int {
    if (match == null) return 0
    return if (teamName == match.hostTeamName) match.hostWickets else match.visitorWickets
}

fun getTeamBallsPlayed(match: MatchEntity?, teamName: String): Int {
    if (match == null) return 0
    return if (teamName == match.hostTeamName) match.hostBallsPlayed else match.visitorBallsPlayed
}