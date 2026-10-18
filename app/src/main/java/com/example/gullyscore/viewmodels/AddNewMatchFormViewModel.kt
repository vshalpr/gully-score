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
import com.example.gullyscore.utils.getBattingTeam
import kotlinx.coroutines.CancellationException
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
    val loadedMatchId: Long? = null,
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

    var matchLoadError by mutableStateOf<Int?>(null)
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
        val newErrors = formState.validationErrors()

        errors = newErrors

        return newErrors == NewMatchFormErrors()
    }

    fun prepareRematch(id: Long) {
        formState = formState.copy(loadedMatchId = null)
        matchLoadError = null
        viewModelScope.launch {
            try {
                val match = matchRepository.getMatchById(id)
                if (match == null) {
                    matchLoadError = R.string.error_match_not_found
                    return@launch
                }

                val winner = if (match.status != MatchStatus.COMPLETED) {
                    null
                } else if (match.winner == Team.HOST) {
                    match.hostTeamName
                } else {
                    match.visitorTeamName
                }
                formState = formState.copy(
                    hostTeamName = match.hostTeamName,
                    visitorTeamName = match.visitorTeamName,
                    playersPerTeam = match.playersPerTeam.toString(),
                    overs = match.overs.toString(),
                    allowLastPlayerToBat = match.allowLastPlayerToBat,
                    extraRunsForWidesAndNoBalls = match.extraRunsForWidesAndNoBalls,

                    isRematch = true,
                    loadedMatchId = id,
                    previousWinnerName = if (match.resultType == MatchResultType.TIE || match.resultType == MatchResultType.NO_RESULT) {
                        null
                    } else {
                        winner
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                matchLoadError = R.string.error_failed_to_load_match_details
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

    fun updateMatch(
        matchId: Long,
        onSuccess: (Long) -> Unit
    ) {
        if (!formState.canEditMatch(matchId) || !validate()) return
        val state = formState

        viewModelScope.launch {
            val match = matchRepository.getMatchById(matchId) ?: return@launch
            val editErrors = state.validationErrors(match)
            errors = editErrors
            if (editErrors != NewMatchFormErrors()) return@launch
            val updatedMatch = state.applyTo(match)

            matchRepository.updateMatch(updatedMatch)

            onSuccess(match.id)
        }
    }
}

internal fun NewMatchFormState.canEditMatch(matchId: Long?) =
    matchId != null && loadedMatchId == matchId

internal fun NewMatchFormState.validationErrors(match: MatchEntity? = null): NewMatchFormErrors {
    val sameTeamNames = hostTeamName.trim().equals(visitorTeamName.trim(), ignoreCase = true)
    val basicErrors = NewMatchFormErrors(
        hostTeamName = when {
            hostTeamName.isBlank() -> R.string.host_team_validation_message
            sameTeamNames -> R.string.team_names_must_differ
            else -> null
        },
        visitorTeamName = when {
            visitorTeamName.isBlank() -> R.string.visitor_team_validation_message
            sameTeamNames -> R.string.team_names_must_differ
            else -> null
        },
        playersPerTeam = if (playersPerTeam.toIntOrNull() !in 2..99) {
            R.string.players_count_validation_message
        } else null,
        overs = if (overs.toIntOrNull() !in 1..99) R.string.overs_count_validation_message else null
    )
    if (match == null || basicErrors != NewMatchFormErrors()) return basicErrors

    val ballsLimit = overs.toInt() * 6
    val wicketLimit = playersPerTeam.toInt() - if (allowLastPlayerToBat) 0 else 1
    val oldWicketLimit = match.playersPerTeam - if (match.allowLastPlayerToBat) 0 else 1
    val hostIsBatting = getBattingTeam(match) == match.hostTeamName
    val activeBalls = if (hostIsBatting) match.hostBallsPlayed else match.visitorBallsPlayed
    val activeWickets = if (hostIsBatting) match.hostWickets else match.visitorWickets
    val isLive = match.status == MatchStatus.LIVE

    return basicErrors.copy(
        overs = if (overs.toInt() != match.overs &&
            (ballsLimit < maxOf(match.hostBallsPlayed, match.visitorBallsPlayed) ||
                (isLive && ballsLimit <= activeBalls))
        ) R.string.overs_below_match_progress else null,
        playersPerTeam = if (wicketLimit != oldWicketLimit &&
            (wicketLimit < maxOf(match.hostWickets, match.visitorWickets) ||
                (isLive && wicketLimit <= activeWickets))
        ) R.string.players_below_match_progress else null
    )
}

internal fun NewMatchFormState.applyTo(match: MatchEntity): MatchEntity {
    require(validationErrors(match) == NewMatchFormErrors())
    val playerCount = playersPerTeam.toInt()
    val wicketLimit = playerCount - if (allowLastPlayerToBat) 0 else 1
    val oldWicketLimit = match.playersPerTeam - if (match.allowLastPlayerToBat) 0 else 1
    val resultMargin = if (match.status == MatchStatus.COMPLETED &&
        match.resultType == MatchResultType.WON_BY_WICKETS && wicketLimit != oldWicketLimit
    ) {
        when (match.winner) {
            Team.HOST -> wicketLimit - match.hostWickets
            Team.VISITOR -> wicketLimit - match.visitorWickets
            null -> match.resultMargin
        }
    } else {
        match.resultMargin
    }
    return match.copy(
        hostTeamName = hostTeamName,
        visitorTeamName = visitorTeamName,
        playersPerTeam = playerCount,
        overs = overs.toInt(),
        allowLastPlayerToBat = allowLastPlayerToBat,
        extraRunsForWidesAndNoBalls = extraRunsForWidesAndNoBalls,
        tossWinner = if (match.tossWinner == match.hostTeamName) hostTeamName else visitorTeamName,
        resultMargin = resultMargin
    )
}
