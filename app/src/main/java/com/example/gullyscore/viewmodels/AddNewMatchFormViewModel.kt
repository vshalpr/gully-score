package com.example.gullyscore.viewmodels

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gullyscore.R
import com.example.gullyscore.data.local.Innings
import com.example.gullyscore.data.local.MatchEntity
import com.example.gullyscore.data.local.MatchResultType
import com.example.gullyscore.data.local.MatchStatus
import com.example.gullyscore.data.local.OverEntity
import com.example.gullyscore.data.local.Team
import com.example.gullyscore.data.repository.MatchRepository
import com.example.gullyscore.data.repository.OverRepository
import kotlinx.coroutines.launch

data class NewMatchFormState(
    val hostTeamName: String = "",
    val visitorTeamName: String = "",
    val playersPerTeam: String = "6",
    val overs: String = "6",
    val allowLastPlayerToBat: Boolean = true,
    val extraRunsForWidesAndNoBalls: Boolean = true,

    val isRematch: Boolean = false,
    val previousWinnerName: String? = null,
)

data class NewMatchFormErrors(
    val hostTeamName: Int? = null,
    val visitorTeamName: Int? = null,
    val playersPerTeam: Int? = null,
    val overs: Int? = null,
)

class AddNewMatchFormViewModel(
    private val context: Context,
    private val matchRepository: MatchRepository,
    private val overRepository: OverRepository
) : ViewModel() {
    var formState by mutableStateOf(
        NewMatchFormState(
            hostTeamName = context.getString(R.string.default_host_team_name),
            visitorTeamName = context.getString(R.string.default_visitor_team_name)
        )
    )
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

    fun prepareRematch(id: Long) {
        viewModelScope.launch {
            val match = matchRepository.getMatchById(id)

            match?.let {
                val winner = if (it.status != MatchStatus.COMPLETED) {
                    null
                } else if (it.winner == Team.HOST) {
                    it.hostTeamName
                } else {
                    it.visitorTeamName
                }
                formState = formState.copy(
                    hostTeamName = it.hostTeamName,
                    visitorTeamName = match.visitorTeamName,
                    playersPerTeam = match.playersPerTeam.toString(),
                    overs = match.overs.toString(),
                    allowLastPlayerToBat = match.allowLastPlayerToBat,
                    extraRunsForWidesAndNoBalls = match.extraRunsForWidesAndNoBalls,

                    isRematch = true,
                    previousWinnerName = if (it.resultType == MatchResultType.TIE || it.resultType == MatchResultType.NO_RESULT) {
                        null
                    } else {
                        winner
                    }
                )
            }
        }
    }

    fun addMatch(
        match: MatchEntity,
        onSuccess: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val matchId = matchRepository.insertMatch(match)

            overRepository.insertOver(
                OverEntity(
                    matchId = matchId,
                    innings = Innings.FIRST,
                    overNumber = 1
                )
            )

            onSuccess(matchId)
        }
    }
}