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