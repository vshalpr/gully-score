package com.example.gullyscore.viewmodels

import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gullyscore.R
import com.example.gullyscore.data.local.MatchEntity
import com.example.gullyscore.data.repository.MatchRepository
import kotlinx.coroutines.launch

data class NewMatchFormState(
    val hostTeamName: String = "Team A",
    val visitorTeamName: String = "Team B",
    val playersPerTeam: String = "11",
    val overs: String = "6",
    val allowLastPlayerToBat: Boolean = true,
    val extraRunsForWidesAndNoBalls: Boolean = true,
)

data class NewMatchFormErrors(
    val hostTeamName: Int? = null,
    val visitorTeamName: Int? = null,
    val playersPerTeam: Int? = null,
    val overs: Int? = null,
)

class AddNewMatchFormViewModel(
    private val matchRepository: MatchRepository
) : ViewModel() {
    var formState by mutableStateOf(NewMatchFormState())
        private set

    var errors by mutableStateOf(NewMatchFormErrors())
        private set

    fun updateHostTeamName(value: String) {
        formState = formState.copy(
            hostTeamName = value
        )
    }

    fun updateVisitorTeamName(value: String) {
        formState = formState.copy(
            visitorTeamName = value
        )
    }

    fun updatePlayersPerTeam(value: String) {
        formState = formState.copy(
            playersPerTeam = value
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

    fun setExtraRunsForWidesAndNoBalls(value: Boolean) {
        formState = formState.copy(
            extraRunsForWidesAndNoBalls = value
        )
    }

    fun validate(): Boolean {
        val playerCount = formState.playersPerTeam.toIntOrNull()
        val overs = formState.overs.toIntOrNull()

        val newErrors = NewMatchFormErrors(
            hostTeamName = if (formState.hostTeamName.isBlank()) {
                R.string.host_team_validation_message
            } else {
                null
            },

            visitorTeamName = if (formState.visitorTeamName.isBlank()) {
                R.string.visitor_team_validation_message
            } else {
                null
            },

            playersPerTeam = if (playerCount !in 2..99) {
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

    fun addMatch(
        match: MatchEntity,
        onSuccess: (Long) -> Unit
        ) {
        viewModelScope.launch {
            val matchId = matchRepository.insertMatch(match)
            onSuccess(matchId)
        }
    }
}