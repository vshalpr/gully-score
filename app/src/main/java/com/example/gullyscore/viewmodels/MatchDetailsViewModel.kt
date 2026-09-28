package com.example.gullyscore.viewmodels

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.gullyscore.GullyScoreApp
import com.example.gullyscore.R
import com.example.gullyscore.data.extensions.totalRuns
import com.example.gullyscore.data.local.DeliveryEntity
import com.example.gullyscore.data.local.Innings
import com.example.gullyscore.data.local.MatchEntity
import com.example.gullyscore.data.local.MatchResultType
import com.example.gullyscore.data.local.MatchStatus
import com.example.gullyscore.data.local.OverEntity
import com.example.gullyscore.data.local.OverWithDeliveries
import com.example.gullyscore.data.local.Team
import com.example.gullyscore.data.repository.DeliveryRepository
import com.example.gullyscore.data.repository.MatchRepository
import com.example.gullyscore.data.repository.OverRepository
import com.example.gullyscore.utils.UiState
import com.example.gullyscore.utils.getBattingTeam
import com.example.gullyscore.utils.getFirstInningsTeamName
import com.example.gullyscore.utils.getSecondInningsTeamName
import com.example.gullyscore.utils.getTarget
import com.example.gullyscore.utils.getTeamBallsPlayed
import com.example.gullyscore.utils.getTeamRuns
import com.example.gullyscore.utils.getTeamWickets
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

data class OverCompleteState(
    val completedOverNumber: Int,
    val totalRuns: Int,
    val totalWickets: Int
)

data class InningsCompleteState(
    val teamName: String,
    val runs: Int,
    val wickets: Int,
    val targetRuns: Int,
    val chasingTeamName: String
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

    private val _showOverCompleteDialog = MutableStateFlow(false)
    val showOverCompleteDialog: StateFlow<Boolean> = _showOverCompleteDialog.asStateFlow()

    private val _overCompleteSummary = MutableStateFlow<OverCompleteState?>(null)
    val overCompleteSummary: StateFlow<OverCompleteState?> = _overCompleteSummary.asStateFlow()

    private val _showInningsCompleteDialog = MutableStateFlow(false)
    val showInningsCompleteDialog: StateFlow<Boolean> = _showInningsCompleteDialog.asStateFlow()

    private val _inningsCompleteSummary = MutableStateFlow<InningsCompleteState?>(null)
    val inningsCompleteSummary: StateFlow<InningsCompleteState?> = _inningsCompleteSummary.asStateFlow()

    private val _showMatchCompleteDialog = MutableStateFlow(false)
    val showMatchCompleteDialog: StateFlow<Boolean> = _showMatchCompleteDialog.asStateFlow()

    private val _completedMatchState = MutableStateFlow<MatchEntity?>(null)
    val completedMatchState: StateFlow<MatchEntity?> = _completedMatchState.asStateFlow()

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
                            currentOver =
                                overRepository.getCurrentOver(match.id, match.currentInnings)
                        } else {
                            val deliveries =
                                deliveryRepository.getAllDeliveriesOfOver(currentOver.id)
                                    ?: emptyList()
                            val legalDeliveriesCount =
                                deliveries.count { !it.isWide && !it.isNoBall }

                            val battingTeam = getBattingTeam(match)
                            val ballsPlayed =
                                if (battingTeam == match.hostTeamName) match.hostBallsPlayed else match.visitorBallsPlayed
                            val wicketsLost =
                                if (battingTeam == match.hostTeamName) match.hostWickets else match.visitorWickets
                            val maxWickets =
                                if (match.allowLastPlayerToBat) match.playersPerTeam else (match.playersPerTeam - 1)

                            val targetRuns = getTarget(match)
                            val runsScored =
                                if (battingTeam == match.hostTeamName) match.hostRuns else match.visitorRuns
                            val isTargetChased =
                                match.currentInnings == Innings.SECOND && targetRuns != null && runsScored >= targetRuns

                            val isInningsCompleted =
                                wicketsLost >= maxWickets || ballsPlayed >= (match.overs * 6) || isTargetChased

                            if (legalDeliveriesCount >= 6 && !isInningsCompleted) {
                                val newOver = OverEntity(
                                    matchId = match.id,
                                    innings = match.currentInnings,
                                    overNumber = currentOver.overNumber + 1
                                )
                                overRepository.insertOver(newOver)
                                currentOver =
                                    overRepository.getCurrentOver(match.id, match.currentInnings)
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
                    _uiState.value =
                        UiState.Error(context.getString(R.string.error_match_not_found))
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error(
                    e.message ?: context.getString(R.string.error_failed_to_load_match_details)
                )
            }
        }
    }

    fun dismissOverCompleteDialog() {
        _showOverCompleteDialog.value = false
    }

    fun dismissInningsCompleteDialog() {
        _showInningsCompleteDialog.value = false
    }

    fun dismissMatchCompleteDialog() {
        _showMatchCompleteDialog.value = false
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

    fun undoLatestDelivery(matchId: Long, innings: Innings) {
        viewModelScope.launch {
            scoringMutex.withLock {
                val matchDetails = _matchDetails.value ?: return@withLock
                if (matchDetails.status == MatchStatus.COMPLETED) return@withLock

                var targetInnings = innings
                var latestDelivery = deliveryRepository.getLatestDelivery(matchId, targetInnings)

                if (latestDelivery == null && targetInnings == Innings.SECOND) {
                    targetInnings = Innings.FIRST
                    latestDelivery = deliveryRepository.getLatestDelivery(matchId, targetInnings)
                }

                if (latestDelivery == null) return@withLock

                deliveryRepository.undoLatestDelivery(matchId, targetInnings)

                val totalRunsToSubtract = latestDelivery.totalRuns
                val isLegalDelivery = !latestDelivery.isWide && !latestDelivery.isNoBall
                val isWicket = latestDelivery.isWicket

                val battingTeam = getBattingTeam(matchDetails.copy(currentInnings = targetInnings))

                val updatedMatch = if (battingTeam == matchDetails.hostTeamName) {
                    matchDetails.copy(
                        currentInnings = targetInnings,
                        hostRuns = (matchDetails.hostRuns - totalRunsToSubtract).coerceAtLeast(0),
                        hostWickets = (matchDetails.hostWickets - (if (isWicket) 1 else 0)).coerceAtLeast(
                            0
                        ),
                        hostBallsPlayed = (matchDetails.hostBallsPlayed - (if (isLegalDelivery) 1 else 0)).coerceAtLeast(
                            0
                        ),
                        status = MatchStatus.LIVE,
                        winner = null,
                        resultType = null,
                        resultMargin = null
                    )
                } else {
                    matchDetails.copy(
                        currentInnings = targetInnings,
                        visitorRuns = (matchDetails.visitorRuns - totalRunsToSubtract).coerceAtLeast(
                            0
                        ),
                        visitorWickets = (matchDetails.visitorWickets - (if (isWicket) 1 else 0)).coerceAtLeast(
                            0
                        ),
                        visitorBallsPlayed = (matchDetails.visitorBallsPlayed - (if (isLegalDelivery) 1 else 0)).coerceAtLeast(
                            0
                        ),
                        status = MatchStatus.LIVE,
                        winner = null,
                        resultType = null,
                        resultMargin = null
                    )
                }

                matchRepository.updateMatch(updatedMatch)
                _matchDetails.value = updatedMatch
                _uiState.value = UiState.Success(updatedMatch)

                if (updatedMatch.currentInnings == Innings.FIRST) {
                    val secondInningsOver =
                        overRepository.getCurrentOver(updatedMatch.id, Innings.SECOND)
                    if (secondInningsOver != null) {
                        val deliveriesInSecondInningsOver =
                            deliveryRepository.getAllDeliveriesOfOver(secondInningsOver.id)
                                ?: emptyList()
                        if (deliveriesInSecondInningsOver.isEmpty()) {
                            overRepository.deleteOver(secondInningsOver)
                        }
                    }
                }

                var activeOver =
                    overRepository.getCurrentOver(updatedMatch.id, updatedMatch.currentInnings)
                if (activeOver != null && activeOver.overNumber > 1) {
                    val deliveriesInActiveOver =
                        deliveryRepository.getAllDeliveriesOfOver(activeOver.id) ?: emptyList()
                    val battingTeamAfterUndo = getBattingTeam(updatedMatch)
                    val ballsPlayedAfterUndo =
                        if (battingTeamAfterUndo == updatedMatch.hostTeamName) {
                            updatedMatch.hostBallsPlayed
                        } else {
                            updatedMatch.visitorBallsPlayed
                        }

                    // Keep the empty over when undo removes its first delivery. The
                    // previous over is still complete, so the next delivery belongs
                    // in this over even though the total legal-ball count is on a
                    // six-ball boundary.
                    if (deliveriesInActiveOver.isEmpty() && ballsPlayedAfterUndo % 6 != 0) {
                        overRepository.deleteOver(activeOver)
                        activeOver = overRepository.getCurrentOver(
                            updatedMatch.id,
                            updatedMatch.currentInnings
                        )
                    }
                }

                _currentOver.value = activeOver
                _currentOverDeliveries.value = activeOver?.let {
                    deliveryRepository.getAllDeliveriesOfOver(it.id)
                } ?: emptyList()
            }
        }
    }

    fun onNextBallClicked() {
        viewModelScope.launch {
            scoringMutex.withLock {
                val matchDetails = _matchDetails.value
                val currentOver = _currentOver.value
                val scoringInput = _scoringInput.value

                if (matchDetails == null || currentOver == null) {
                    Toast.makeText(
                        context,
                        context.getString(R.string.error_match_or_over_not_found),
                        Toast.LENGTH_SHORT
                    )
                        .show()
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

                val latestDelivery = deliveryRepository.getLatestDelivery(
                    matchDetails.id,
                    matchDetails.currentInnings
                )
                val calculateDeliveryNumber =
                    if (latestDelivery != null && latestDelivery.overId == currentOver.id) {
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
                val maxWickets =
                    if (updatedMatch.allowLastPlayerToBat) updatedMatch.playersPerTeam else (updatedMatch.playersPerTeam - 1)
                val isAllOut = wicketsLostByBattingTeam >= maxWickets
                val isMaxOversReached = ballsPlayedByBattingTeam >= (updatedMatch.overs * 6)

                // Check if chasing team chased down the target
                val targetRuns = getTarget(updatedMatch)
                val runsScoredByBattingTeam =
                    if (battingTeam == updatedMatch.hostTeamName) updatedMatch.hostRuns else updatedMatch.visitorRuns
                val isTargetChased =
                    updatedMatch.currentInnings == Innings.SECOND && targetRuns != null && runsScoredByBattingTeam >= targetRuns

                val isInningsCompleted = isAllOut || isMaxOversReached || isTargetChased

                var finalMatchState = updatedMatch

                if (isInningsCompleted) {
                    if (finalMatchState.currentInnings == Innings.FIRST) {
                        val firstInningsRuns = if (battingTeam == matchDetails.hostTeamName) {
                            updatedMatch.hostRuns
                        } else {
                            updatedMatch.visitorRuns
                        }
                        val firstInningsWickets = if (battingTeam == matchDetails.hostTeamName) {
                            updatedMatch.hostWickets
                        } else {
                            updatedMatch.visitorWickets
                        }
                        val chasingTeam = if (battingTeam == matchDetails.hostTeamName) {
                            matchDetails.visitorTeamName
                        } else {
                            matchDetails.hostTeamName
                        }

                        _inningsCompleteSummary.value = InningsCompleteState(
                            teamName = battingTeam,
                            runs = firstInningsRuns,
                            wickets = firstInningsWickets,
                            targetRuns = firstInningsRuns + 1,
                            chasingTeamName = chasingTeam
                        )
                        _showInningsCompleteDialog.value = true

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
                        _currentOver.value =
                            overRepository.getCurrentOver(finalMatchState.id, Innings.SECOND)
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

                        val completedMatch = finalMatchState.copy(
                            status = MatchStatus.COMPLETED,
                            winner = winnerTeam,
                            resultType = matchResultType,
                            resultMargin = margin
                        )

                        matchRepository.updateMatch(completedMatch)
                        _matchDetails.value = completedMatch
                        _uiState.value = UiState.Success(completedMatch)

                        _completedMatchState.value = completedMatch
                        _showMatchCompleteDialog.value = true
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
                            overRepository.getCurrentOver(
                                updatedMatch.id,
                                updatedMatch.currentInnings
                            )

                        // Save the summary of the game
                        _overCompleteSummary.value = OverCompleteState(
                            completedOverNumber = currentOver.overNumber,
                            totalRuns = if (battingTeam == matchDetails.hostTeamName) {
                                finalMatchState.hostRuns
                            } else {
                                finalMatchState.visitorRuns
                            },
                            totalWickets = if (battingTeam == matchDetails.hostTeamName) {
                                finalMatchState.hostWickets
                            } else {
                                finalMatchState.visitorWickets
                            },
                        )

                        // Trigger the over completion dialog
                        _showOverCompleteDialog.value = true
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
