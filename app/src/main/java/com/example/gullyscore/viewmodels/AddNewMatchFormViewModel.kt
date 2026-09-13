package com.example.gullyscore.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.gullyscore.R

data class NewMatchFormState(
    val teamA: String = "Team A",
    val teamB: String = "Team B",
    val playerCountPerTeam: String = "11",
    val overs: String = "6",
    val allowLastPlayerToBat: Boolean = true,
    val extraRunsForWideNoBall: Boolean = true,
)

data class NewMatchFormErrors(
    val teamA: Int? = null,
    val teamB: Int? = null,
    val playerCountPerTeam: Int? = null,
    val overs: Int? = null,
)

class AddNewMatchFormViewModel: ViewModel() {
    var formState by mutableStateOf(NewMatchFormState())
        private set

    var errors by mutableStateOf(NewMatchFormErrors())
        private set

    fun updateTeamA(value: String) {
        formState = formState.copy(
            teamA = value
        )
    }

    fun updateTeamB(value: String) {
        formState = formState.copy(
            teamB = value
        )
    }

    fun updatePlayersCount(value: String) {
        formState = formState.copy(
            playerCountPerTeam = value
        )
    }

    fun updateOversCount(value: String) {
        formState = formState.copy(
            overs = value
        )
    }

    fun setAllowLastPlayerToBat(value: Boolean) {
        formState = formState.copy(
            allowLastPlayerToBat = value
        )
    }

    fun setExtraRunsForWideNoBall(value: Boolean) {
        formState = formState.copy(
            extraRunsForWideNoBall = value
        )
    }

    fun validate(): Boolean {
        val playerCount = formState.playerCountPerTeam.toIntOrNull()
        val overs = formState.overs.toIntOrNull()

        val newErrors = NewMatchFormErrors(
            teamA = if (formState.teamA.isBlank()) {
                R.string.host_team_validation_message
            } else {
                null
            },

            teamB = if (formState.teamB.isBlank()) {
                R.string.visitor_team_validation_message
            } else {
                null
            },

            playerCountPerTeam = if (playerCount !in 2..99) {
                R.string.players_count_validation_message
            } else {
                null
            },

            overs = if (overs !in 1..99) {
                R.string.overs_count_validation_message
            } else {
                null
            }
        )

        errors = newErrors

        return newErrors == NewMatchFormErrors()
    }

    fun addNewMatch() {
        if (!validate()) {
            return
        }

        println(formState.toString())
    }
}