package com.example.gullyscore.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route: NavKey {
    @Serializable
    data object MatchList: Route

    @Serializable
    data class MatchDetails(val match: String): Route

    @Serializable
    data object AddNewMatchForm: Route
}