package com.example.gullyscore.viewmodels

import com.example.gullyscore.data.local.Innings
import com.example.gullyscore.data.local.MatchEntity
import com.example.gullyscore.data.local.MatchResultType
import com.example.gullyscore.data.local.MatchStatus
import com.example.gullyscore.data.local.Team
import com.example.gullyscore.data.local.TossDecision
import com.example.gullyscore.utils.getBattingTeam
import com.example.gullyscore.utils.getTarget
import com.example.gullyscore.utils.getTeamRuns
import org.junit.Assert.*
import org.junit.Test

class MatchEditingTest {
    private val state = NewMatchFormState(hostTeamName = "New Host", visitorTeamName = "New Visitor")
    private val liveMatch = MatchEntity(
        id = 42,
        hostTeamName = "Host",
        visitorTeamName = "Visitor",
        playersPerTeam = 6,
        overs = 6,
        allowLastPlayerToBat = true,
        extraRunsForWidesAndNoBalls = true,
        tossWinner = "Host",
        tossDecision = TossDecision.BAT_FIRST,
        hostBallsPlayed = 8,
        hostWickets = 3
    )

    @Test
    fun duplicateTeamNamesAreRejectedForNewMatchesAndEdits() {
        for (visitorName in listOf("Host", " Host ", "host")) {
            val duplicate = state.copy(hostTeamName = "Host", visitorTeamName = visitorName)
            for (errors in listOf(duplicate.validationErrors(), duplicate.validationErrors(liveMatch))) {
                assertNotNull(errors.hostTeamName)
                assertNotNull(errors.visitorTeamName)
            }
        }
        assertEquals(NewMatchFormErrors(), state.validationErrors(liveMatch))
        val blankErrors = state.copy(hostTeamName = "", visitorTeamName = " ").validationErrors()
        assertEquals(com.example.gullyscore.R.string.host_team_validation_message, blankErrors.hostTeamName)
        assertEquals(com.example.gullyscore.R.string.visitor_team_validation_message, blankErrors.visitorTeamName)
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateNamesCannotBeAppliedToAnExistingMatch() {
        state.copy(hostTeamName = "Visitor", visitorTeamName = "Visitor").applyTo(liveMatch)
    }

    @Test
    fun completedWicketWinsRecalculateMarginsForBothWinners() {
        for (winner in Team.entries) {
            val completed = liveMatch.copy(
                status = MatchStatus.COMPLETED,
                currentInnings = Innings.SECOND,
                winner = winner,
                resultType = MatchResultType.WON_BY_WICKETS,
                resultMargin = 4,
                hostWickets = if (winner == Team.HOST) 2 else 3,
                visitorWickets = if (winner == Team.VISITOR) 2 else 3
            )
            for (playerCount in listOf(4, 6, 8)) {
                for (lastPlayerBats in listOf(true, false)) {
                    val edited = state.copy(
                        playersPerTeam = playerCount.toString(),
                        allowLastPlayerToBat = lastPlayerBats
                    ).applyTo(completed)
                    assertEquals(playerCount - (if (lastPlayerBats) 0 else 1) - 2, edited.resultMargin)
                    assertEquals(winner, edited.winner)
                    assertEquals(MatchResultType.WON_BY_WICKETS, edited.resultType)
                    assertEquals(MatchStatus.COMPLETED, edited.status)
                    assertEquals(completed.hostWickets, edited.hostWickets)
                    assertEquals(completed.visitorWickets, edited.visitorWickets)
                }
            }
        }
    }

    @Test
    fun otherResultMarginsAndUnchangedWicketLimitsArePreserved() {
        for (resultType in listOf(MatchResultType.WON_BY_RUNS, MatchResultType.TIE, MatchResultType.NO_RESULT, null)) {
            val completed = liveMatch.copy(
                status = MatchStatus.COMPLETED,
                resultType = resultType,
                resultMargin = if (resultType == MatchResultType.WON_BY_RUNS) 7 else null
            )
            val edited = state.copy(playersPerTeam = "8", allowLastPlayerToBat = false).applyTo(completed)
            assertEquals(completed.resultMargin, edited.resultMargin)
            assertEquals(completed.resultType, edited.resultType)
        }
        val completed = liveMatch.copy(
            status = MatchStatus.COMPLETED,
            winner = Team.HOST,
            resultType = MatchResultType.WON_BY_WICKETS,
            resultMargin = 3
        )
        assertEquals(completed.resultMargin, state.applyTo(completed).resultMargin)
        assertEquals(completed.resultMargin, state.copy(playersPerTeam = "7", allowLastPlayerToBat = false).applyTo(completed).resultMargin)
        assertNull(state.copy(playersPerTeam = "8").applyTo(liveMatch).resultMargin)
    }

    @Test
    fun saveRequiresTheRequestedMatchToBeLoaded() {
        assertFalse(state.canEditMatch(42))
        val loaded = state.copy(loadedMatchId = 42)
        assertTrue(loaded.canEditMatch(42))
        assertFalse(loaded.canEditMatch(43))
        assertFalse(loaded.canEditMatch(null))
        assertFalse(loaded.copy(loadedMatchId = null).canEditMatch(42))
    }

    @Test
    fun oversCannotEndTheActiveInningsOrDiscardRecordedBalls() {
        assertNotNull(state.copy(overs = "1").validationErrors(liveMatch).overs)
        assertNotNull(state.copy(overs = "2").validationErrors(liveMatch.copy(hostBallsPlayed = 12)).overs)
        assertEquals(NewMatchFormErrors(), state.copy(overs = "2").validationErrors(liveMatch))
        val secondInnings = liveMatch.copy(currentInnings = Innings.SECOND, hostBallsPlayed = 18, visitorBallsPlayed = 8)
        assertNotNull(state.copy(overs = "2").validationErrors(secondInnings).overs)
        assertEquals(NewMatchFormErrors(), state.copy(overs = "3").validationErrors(secondInnings))
        assertNotNull(state.copy(overs = "3").validationErrors(secondInnings.copy(visitorBallsPlayed = 18)).overs)
    }

    @Test
    fun playerAndLastPlayerLimitsMustLeaveWicketsInTheActiveInnings() {
        assertNotNull(state.copy(playersPerTeam = "2").validationErrors(liveMatch).playersPerTeam)
        assertNotNull(state.copy(playersPerTeam = "3").validationErrors(liveMatch).playersPerTeam)
        assertEquals(NewMatchFormErrors(), state.copy(playersPerTeam = "4").validationErrors(liveMatch))
        assertNotNull(state.copy(playersPerTeam = "4", allowLastPlayerToBat = false).validationErrors(liveMatch).playersPerTeam)
        assertNotNull(state.copy(allowLastPlayerToBat = false).validationErrors(liveMatch.copy(hostWickets = 5)).playersPerTeam)
        val secondInnings = liveMatch.copy(currentInnings = Innings.SECOND, hostWickets = 5, visitorWickets = 2)
        assertNotNull(state.copy(playersPerTeam = "4").validationErrors(secondInnings).playersPerTeam)
        assertEquals(NewMatchFormErrors(), state.copy(playersPerTeam = "5").validationErrors(secondInnings))
        assertNotNull(state.copy(playersPerTeam = "5").validationErrors(secondInnings.copy(visitorWickets = 5)).playersPerTeam)
    }

    @Test
    fun completedMatchesCanKeepTheirExactFinalLimits() {
        val completed = liveMatch.copy(status = MatchStatus.COMPLETED, hostBallsPlayed = 12, hostWickets = 3)
        assertEquals(NewMatchFormErrors(), state.copy(overs = "2", playersPerTeam = "3").validationErrors(completed))
        assertNotNull(state.copy(overs = "1").validationErrors(completed).overs)
        assertNotNull(state.copy(playersPerTeam = "2").validationErrors(completed).playersPerTeam)
        assertEquals(NewMatchFormErrors(), state.validationErrors(completed))
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidProgressLimitsCannotBeApplied() {
        state.copy(overs = "1").applyTo(liveMatch)
    }

    @Test
    fun invalidNumericInputIsRejected() {
        for (input in listOf("", "abc", "2147483648", "0", "100")) {
            assertNotNull(state.copy(playersPerTeam = input).validationErrors().playersPerTeam)
            assertNotNull(state.copy(overs = input).validationErrors().overs)
        }
        assertNotNull(state.copy(playersPerTeam = "1").validationErrors().playersPerTeam)
        assertEquals(NewMatchFormErrors(), state.copy(playersPerTeam = "2", overs = "1").validationErrors())
        assertEquals(NewMatchFormErrors(), state.copy(playersPerTeam = "99", overs = "99").validationErrors())
    }

    @Test
    fun blankTeamNamesAreRejected() {
        assertNotNull(state.copy(hostTeamName = " ").validationErrors().hostTeamName)
        assertNotNull(state.copy(visitorTeamName = "").validationErrors().visitorTeamName)
    }

    @Test
    fun renamingTeamsPreservesBattingOrderScoresAndTarget() {
        for (winner in Team.entries) {
            for (decision in TossDecision.entries) {
                for (innings in Innings.entries) {
                    val original = MatchEntity(
                        id = 42,
                        hostTeamName = "Host",
                        visitorTeamName = "Visitor",
                        playersPerTeam = 6,
                        overs = 6,
                        allowLastPlayerToBat = true,
                        extraRunsForWidesAndNoBalls = true,
                        tossWinner = if (winner == Team.HOST) "Host" else "Visitor",
                        tossDecision = decision,
                        currentInnings = innings,
                        hostRuns = 20,
                        visitorRuns = 10,
                        hostBallsPlayed = 12,
                        visitorBallsPlayed = 6,
                        hostWickets = 2,
                        visitorWickets = 1
                    )
                    // Include swapped names to ensure identity comes from the old match.
                    for (form in listOf(state, state.copy(hostTeamName = "Visitor", visitorTeamName = "Host"))) {
                        val updated = form.applyTo(original)
                        val hostWasBatting = getBattingTeam(original) == original.hostTeamName
                        assertEquals(
                            if (hostWasBatting) form.hostTeamName else form.visitorTeamName,
                            getBattingTeam(updated)
                        )
                        assertEquals(getTeamRuns(original, getBattingTeam(original)), getTeamRuns(updated, getBattingTeam(updated)))
                        assertEquals(getTarget(original), getTarget(updated))
                        assertEquals(original.id, updated.id)
                        assertEquals(original.hostBallsPlayed, updated.hostBallsPlayed)
                        assertEquals(original.visitorWickets, updated.visitorWickets)
                    }
                }
            }
        }
    }
}
