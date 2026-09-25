package com.example.gullyscore.utils

/**
 * Formats the total number of balls played into overs.
 * e.g., 14 balls becomes "2.2" (2 overs and 2 balls).
 */
fun Int.toFormattedOvers(): String {
    val overs = this / 6
    val balls = this % 6
    return "$overs.$balls"
}

/**
 * Format the team score
 * e.g., 123/4
 */
fun formatTeamScore(runs: Number, wickets: Number): String {
    return "$runs/$wickets"
}