package com.example.gullyscore.viewmodels

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.gullyscore.GullyScoreApp
import com.example.gullyscore.data.local.DeliveryEntity
import com.example.gullyscore.data.local.Innings
import com.example.gullyscore.data.local.MatchEntity
import com.example.gullyscore.data.local.MatchResultType
import com.example.gullyscore.data.local.MatchStatus
import com.example.gullyscore.data.local.OverEntity
import com.example.gullyscore.data.local.Team
import com.example.gullyscore.data.local.TossDecision
import com.example.gullyscore.data.local.OverWithDeliveries
import com.example.gullyscore.data.repository.DeliveryRepository
import com.example.gullyscore.data.repository.MatchRepository
import com.example.gullyscore.data.repository.OverRepository
import com.example.gullyscore.utils.UiState
import com.example.gullyscore.utils.formatTeamScore
import com.example.gullyscore.utils.toFormattedOvers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class ExtraType {
    WD, NB, LB, B
}

data class MatchScoringInputState(
    val selectedRun: Int? = null,
    val selectedExtra: ExtraType? = null,
    val isWicket: Boolean = false
)

data class InningsData(
    val innings: Innings,
    val teamName: String,
    val runs: Int,
    val wickets: Int,
    val ballsPlayed: Int,
    val oversWithDeliveries: List<OverWithDeliveries> = emptyList()
)

class MatchDetailsViewModel(
    private val context: Context,
    private val matchId: Long,
    private val matchRepository: MatchRepository,
    private val overRepository: OverRepository,
    private val deliveryRepository: DeliveryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<MatchEntity>>(UiState.Loading)
    val uiState: StateFlow<UiState<MatchEntity>> = _uiState.asStateFlow()

    private val _matchDetails = MutableStateFlow<MatchEntity?>(null)

    private val _currentOver = MutableStateFlow<OverEntity?>(null)

    private val _currentOverDeliveries = MutableStateFlow<List<DeliveryEntity>?>(null)
    val currentOverDeliveries = _currentOverDeliveries.asStateFlow()

    val firstInningsOvers: StateFlow<List<OverWithDeliveries>> =
        overRepository.getOversWithDeliveries(matchId, Innings.FIRST)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val secondInningsOvers: StateFlow<List<OverWithDeliveries>> =
        overRepository.getOversWithDeliveries(matchId, Innings.SECOND)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    private val _scoringInput = MutableStateFlow(MatchScoringInputState())
    val scoringInput = _scoringInput.asStateFlow()

    private val scoringMutex = Mutex()

    init {
        loadMatchAndOverData()
    }

    private fun loadMatchAndOverData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val match = matchRepository.getMatchById(matchId)
                if (match != null) {
                    _matchDetails.value = match
                    _uiState.value = UiState.Success(match)

                    // Get the current over for the active innings
                    var currentOver = overRepository.getCurrentOver(matchId, match.currentInnings)

                    if (match.status == MatchStatus.LIVE) {
                        if (currentOver == null) {
                            val newOver = OverEntity(
                                matchId = match.id,
                                innings = match.currentInnings,
                                overNumber = 1
                            )
                            overRepository.insertOver(newOver)
                            currentOver = overRepository.getCurrentOver(match.id, match.currentInnings)
                        } else {
                            val deliveries = deliveryRepository.getAllDeliveriesOfOver(currentOver.id) ?: emptyList()
                            val legalDeliveriesCount = deliveries.count { !it.isWide && !it.isNoBall }

                            val battingTeam = getBattingTeam(match)
                            val ballsPlayed = if (battingTeam == match.hostTeamName) match.hostBallsPlayed else match.visitorBallsPlayed
                            val wicketsLost = if (battingTeam == match.hostTeamName) match.hostWickets else match.visitorWickets
                            val maxWickets = if (match.allowLastPlayerToBat) match.playersPerTeam else (match.playersPerTeam - 1)

                            val targetRuns = getTarget(match)
                            val runsScored = if (battingTeam == match.hostTeamName) match.hostRuns else match.visitorRuns
                            val isTargetChased = match.currentInnings == Innings.SECOND && targetRuns != null && runsScored >= targetRuns

                            val isInningsCompleted = wicketsLost >= maxWickets || ballsPlayed >= (match.overs * 6) || isTargetChased

                            if (legalDeliveriesCount >= 6 && !isInningsCompleted) {
                                val newOver = OverEntity(
                                    matchId = match.id,
                                    innings = match.currentInnings,
                                    overNumber = currentOver.overNumber + 1
                                )
                                overRepository.insertOver(newOver)
                                currentOver = overRepository.getCurrentOver(match.id, match.currentInnings)
                            }
                        }
                    }

                    _currentOver.value = currentOver

                    // Get the current over's deliveries
                    if (currentOver != null) {
                        val deliveries = deliveryRepository.getAllDeliveriesOfOver(currentOver.id)
                        _currentOverDeliveries.value = deliveries
                    }
                } else {
                    _uiState.value = UiState.Error("Match not found")
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Failed to load match details")
            }
        }
    }

    fun onRunClicked(run: Int) {
        _scoringInput.update { it.copy(selectedRun = if (it.selectedRun == run) null else run) }
    }

    fun onExtraClicked(extra: ExtraType) {
        _scoringInput.update { it.copy(selectedExtra = if (it.selectedExtra == extra) null else extra) }
    }

    fun onWicketToggled() {
        _scoringInput.update { it.copy(isWicket = !it.isWicket) }
    }

    fun onNextBallClicked() {
        viewModelScope.launch {
            scoringMutex.withLock {
                val matchDetails = _matchDetails.value
                val currentOver = _currentOver.value
                val scoringInput = _scoringInput.value

                if (matchDetails == null || currentOver == null) {
                    Toast.makeText(context, "Current match or over not found", Toast.LENGTH_SHORT).show()
                    return@withLock
                }

                // A queued second tap must not become an unintended dot ball
                // after the first submission resets the input.
                if (
                    scoringInput.selectedRun == null &&
                    scoringInput.selectedExtra == null &&
                    !scoringInput.isWicket
                ) {
                    return@withLock
                }

                // 1. Extra flags
                val isWide = scoringInput.selectedExtra == ExtraType.WD
                val isNoBall = scoringInput.selectedExtra == ExtraType.NB
                val isBye = scoringInput.selectedExtra == ExtraType.B
                val isLegBye = scoringInput.selectedExtra == ExtraType.LB

                // Standard penalty run (1 if configured, 0 otherwise)
                val penaltyRun = if (matchDetails.extraRunsForWidesAndNoBalls) 1 else 0

                // 2. Calculate runs per category correctly
                val selectedRun = scoringInput.selectedRun ?: 0

                val batRuns = when {
                    isNoBall -> selectedRun
                    isWide || isBye || isLegBye -> 0
                    else -> selectedRun
                }

                val wideRuns = if (isWide) selectedRun + penaltyRun else 0
                val noBallRuns = if (isNoBall) penaltyRun else 0
                val byeRuns = if (isBye) selectedRun else 0
                val legByeRuns = if (isLegBye) selectedRun else 0

            val latestDelivery = deliveryRepository.getLatestDelivery(matchDetails.id, matchDetails.currentInnings)
            val calculateDeliveryNumber = if (latestDelivery != null && latestDelivery.overId == currentOver.id) {
                latestDelivery.deliveryNumber + 1
            } else {
                1
            }

            // 3. Insert Delivery with explicit extra flags
            deliveryRepository.insertDelivery(
                DeliveryEntity(
                    overId = currentOver.id,
                    deliveryNumber = calculateDeliveryNumber,
                    batRuns = batRuns,
                    wideRuns = wideRuns,
                    noBallRuns = noBallRuns,
                    byeRuns = byeRuns,
                    legByeRuns = legByeRuns,
                    isWide = isWide,
                    isNoBall = isNoBall,
                    isBye = isBye,
                    isLegBye = isLegBye,
                    isWicket = scoringInput.isWicket
                )
            )

            // 4. Calculate total runs on this ball
            val totalRunsThisBall = batRuns + wideRuns + noBallRuns + byeRuns + legByeRuns

            val isLegalDelivery = !isWide && !isNoBall
            val isWicket = scoringInput.isWicket

            // 5. Update the match score
            val battingTeam = getBattingTeam(matchDetails)
            val updatedMatch = if (battingTeam == matchDetails.hostTeamName) {
                matchDetails.copy(
                    hostRuns = matchDetails.hostRuns + totalRunsThisBall,
                    hostWickets = matchDetails.hostWickets + (if (isWicket) 1 else 0),
                    hostBallsPlayed = matchDetails.hostBallsPlayed + (if (isLegalDelivery) 1 else 0)
                )
            } else {
                matchDetails.copy(
                    visitorRuns = matchDetails.visitorRuns + totalRunsThisBall,
                    visitorWickets = matchDetails.visitorWickets + (if (isWicket) 1 else 0),
                    visitorBallsPlayed = matchDetails.visitorBallsPlayed + (if (isLegalDelivery) 1 else 0)
                )
            }

            // Save update match to database and update UI state
            matchRepository.updateMatch(updatedMatch)
            _matchDetails.value = updatedMatch
            _uiState.value = UiState.Success(updatedMatch)

            // 6. Manage overs and innings completion
            val ballsPlayedByBattingTeam = if (battingTeam == matchDetails.hostTeamName) {
                updatedMatch.hostBallsPlayed
            } else {
                updatedMatch.visitorBallsPlayed
            }

            val wicketsLostByBattingTeam = if (battingTeam == updatedMatch.hostTeamName) {
                updatedMatch.hostWickets
            } else {
                updatedMatch.visitorWickets
            }

            // Determine if the innings is complete
            val maxWickets = if (updatedMatch.allowLastPlayerToBat) updatedMatch.playersPerTeam else (updatedMatch.playersPerTeam - 1)
            val isAllOut = wicketsLostByBattingTeam >= maxWickets
            val isMaxOversReached = ballsPlayedByBattingTeam >= (updatedMatch.overs * 6)

            // Check if chasing team chased down the target
            val targetRuns = getTarget(updatedMatch)
            val runsScoredByBattingTeam = if (battingTeam == updatedMatch.hostTeamName) updatedMatch.hostRuns else updatedMatch.visitorRuns
            val isTargetChased = updatedMatch.currentInnings == Innings.SECOND && targetRuns != null && runsScoredByBattingTeam >= targetRuns

            val isInningsCompleted = isAllOut || isMaxOversReached || isTargetChased

            var finalMatchState = updatedMatch

            if (isInningsCompleted) {
                if (finalMatchState.currentInnings == Innings.FIRST) {
                    // Rotate to second innings
                    finalMatchState = finalMatchState.copy(currentInnings = Innings.SECOND)

                    matchRepository.updateMatch(finalMatchState)
                    _matchDetails.value = finalMatchState
                    _uiState.value = UiState.Success(finalMatchState)

                    // Create first over of the second innings
                    val newOver = OverEntity(
                        matchId = finalMatchState.id,
                        innings = Innings.SECOND,
                        overNumber = 1
                    )
                    overRepository.insertOver(newOver)
                    _currentOver.value = overRepository.getCurrentOver(finalMatchState.id, Innings.SECOND)
                } else {
                    // Second innings completed, finish the match!
                    val hostScore = finalMatchState.hostRuns
                    val visitorScore = finalMatchState.visitorRuns

                    val winnerTeam: Team?
                    val matchResultType: MatchResultType?
                    val margin: Int?

                    if (hostScore > visitorScore) {
                        winnerTeam = Team.HOST
                        if (battingTeam == finalMatchState.hostTeamName) {
                            matchResultType = MatchResultType.WON_BY_WICKETS
                            margin = maxWickets - finalMatchState.hostWickets
                        } else {
                            matchResultType = MatchResultType.WON_BY_RUNS
                            margin = hostScore - visitorScore
                        }
                    } else if (visitorScore > hostScore) {
                        winnerTeam = Team.VISITOR
                        if (battingTeam == finalMatchState.visitorTeamName) {
                            matchResultType = MatchResultType.WON_BY_WICKETS
                            margin = maxWickets - finalMatchState.visitorWickets
                        } else {
                            matchResultType = MatchResultType.WON_BY_RUNS
                            margin = visitorScore - hostScore
                        }
                    } else {
                        winnerTeam = null
                        matchResultType = MatchResultType.TIE
                        margin = null
                    }

                    finalMatchState = finalMatchState.copy(
                        status = MatchStatus.COMPLETED,
                        winner = winnerTeam,
                        resultType = matchResultType,
                        resultMargin = margin
                    )

                    matchRepository.updateMatch(finalMatchState)
                    _matchDetails.value = finalMatchState
                    _uiState.value = UiState.Success(finalMatchState)
                }
            } else {
                // If exactly 6 balls (or a multiple of 6) have been bowled, and the match isn't over...
                if (isLegalDelivery && ballsPlayedByBattingTeam > 0 && ballsPlayedByBattingTeam % 6 == 0) {
                    val newOver = OverEntity(
                        matchId = updatedMatch.id,
                        innings = updatedMatch.currentInnings,
                        overNumber = currentOver.overNumber + 1
                    )
                    overRepository.insertOver(newOver)

                    // Fetch and set the newly created over as current over
                    _currentOver.value =
                        overRepository.getCurrentOver(updatedMatch.id, updatedMatch.currentInnings)
                }
            }

            _currentOver.value?.let { activeOver ->
                _currentOverDeliveries.value =
                    deliveryRepository.getAllDeliveriesOfOver(activeOver.id)
            }

            // 7. Reset the scoring input state
            _scoringInput.value = MatchScoringInputState()
            }
        }
    }

    fun getBattingTeam(match: MatchEntity?): String {
        if (match == null) {
            return "N/A"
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

    fun getBattingTeamScore(match: MatchEntity?): String {
        if (match == null) {
            return "N/A"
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
                "N/A"
            }
        }
    }

    fun getBattingTeamFormattedBallsPlayed(match: MatchEntity?): String {
        if (match == null) {
            return "N/A"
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
                "N/A"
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
        if (match == null) return "N/A"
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
        if (match == null) return "N/A"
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

    fun getFirstInningsData(match: MatchEntity, overs: List<OverWithDeliveries>): InningsData {
        val teamName = getFirstInningsTeamName(match)
        return InningsData(
            innings = Innings.FIRST,
            teamName = teamName,
            runs = getTeamRuns(match, teamName),
            wickets = getTeamWickets(match, teamName),
            ballsPlayed = getTeamBallsPlayed(match, teamName),
            oversWithDeliveries = overs
        )
    }

    fun getSecondInningsData(match: MatchEntity, overs: List<OverWithDeliveries>): InningsData {
        val teamName = getSecondInningsTeamName(match)
        return InningsData(
            innings = Innings.SECOND,
            teamName = teamName,
            runs = getTeamRuns(match, teamName),
            wickets = getTeamWickets(match, teamName),
            ballsPlayed = getTeamBallsPlayed(match, teamName),
            oversWithDeliveries = overs
        )
    }

    companion object {
        fun provideFactory(matchId: Long): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>,
                    extras: CreationExtras
                ): T {
                    val application =
                        checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as GullyScoreApp

                    return MatchDetailsViewModel(
                        context = application,
                        matchId = matchId,
                        matchRepository = application.matchRepository,
                        overRepository = application.overRepository,
                        deliveryRepository = application.deliveryRepository,
                    ) as T
                }
            }
    }
}

data class MatchDetailsState(
    val matchId: Long
)
