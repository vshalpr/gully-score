package com.example.gullyscore.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gullyscore.R
import com.example.gullyscore.data.local.Innings
import com.example.gullyscore.data.local.MatchEntity
import com.example.gullyscore.data.local.MatchStatus
import com.example.gullyscore.data.local.Team
import com.example.gullyscore.screens.MetadataRow
import com.example.gullyscore.utils.formatTeamScore
import com.example.gullyscore.utils.getBattingTeam
import com.example.gullyscore.utils.getBattingTeamFormattedBallsPlayed
import com.example.gullyscore.utils.getBattingTeamScore
import com.example.gullyscore.utils.getCurrentRunRate
import com.example.gullyscore.utils.getRemainingBalls
import com.example.gullyscore.utils.getRequiredRunRate
import com.example.gullyscore.utils.getRunsNeeded
import com.example.gullyscore.utils.getTarget
import com.example.gullyscore.utils.toFormattedOvers

@Composable
fun ScoreCard(
    match: MatchEntity
) {
    val battingTeamScore = getBattingTeamScore(match)
    val formattedBallsPlayed = getBattingTeamFormattedBallsPlayed(match)
    val currentRunRate = getCurrentRunRate(match)
    val ballsRemaining = getRemainingBalls(match)
    val requiredRunRate = getRequiredRunRate(match)
    val battingTeam = getBattingTeam(match)
    val target = getTarget(match)
    val runsNeeded = getRunsNeeded(match)

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(corner = CornerSize(16.dp)),
        modifier = Modifier
            .fillMaxWidth()
    ) {
        if (match.status == MatchStatus.LIVE) {
            LiveMatch(
                match,
                battingTeam,
                battingTeamScore,
                formattedBallsPlayed,
                currentRunRate,
                target,
                runsNeeded,
                ballsRemaining,
                requiredRunRate,
            )
        } else {
            CompletedMatch(
                match
            )
        }
    }
}

@Composable
fun LiveMatch(
    match: MatchEntity?,
    battingTeam: String,
    battingTeamScore: String,
    formattedBallsPlayed: String,
    currentRunRate: Double,
    target: Int?,
    runsNeeded: Int?,
    ballsRemaining: Int?,
    requiredRunRate: Double
) {
    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        if (
            match?.currentInnings == Innings.SECOND &&
            runsNeeded != null &&
            ballsRemaining != null &&
            match.status == MatchStatus.LIVE
        ) {
            Text(
                text = stringResource(
                    R.string.runs_needed_in_balls,
                    battingTeam,
                    runsNeeded,
                    ballsRemaining
                ),
                style = MaterialTheme.typography.titleSmall,
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = battingTeam,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = battingTeamScore,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "($formattedBallsPlayed)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MetadataRow(
                label = stringResource(R.string.crr),
                value = "%.2f".format(currentRunRate)
            )

            if (
                match?.currentInnings == Innings.SECOND &&
                target != null
            ) {
                MetadataRow(
                    label = stringResource(R.string.tar),
                    value = target.toString()
                )
            }

            if (match?.currentInnings == Innings.SECOND) {
                MetadataRow(
                    label = stringResource(R.string.req),
                    value = "%.2f".format(requiredRunRate)
                )
            }
        }
    }
}

@Composable
fun CompletedMatch(
    match: MatchEntity
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        MatchResultText(
            match = match,
            textColor = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(4.dp))

        TeamScore(
            teamName = match.hostTeamName,
            teamRuns = match.hostRuns,
            teamWickets = match.hostWickets,
            teamBallsPlayed = match.hostBallsPlayed,
            isWinner = match.winner == Team.HOST
        )

        TeamScore(
            teamName = match.visitorTeamName,
            teamRuns = match.visitorRuns,
            teamWickets = match.visitorWickets,
            teamBallsPlayed = match.visitorBallsPlayed,
            isWinner = match.winner == Team.VISITOR
        )
    }
}

@Composable
fun TeamScore(
    teamName: String,
    teamRuns: Int,
    teamWickets: Int,
    teamBallsPlayed: Int,
    isWinner: Boolean
) {
    val formattedTeamScore = formatTeamScore(teamRuns, teamWickets)
    Text(
        text = "$teamName  $formattedTeamScore (${teamBallsPlayed.toFormattedOvers()})",
        color = if (isWinner) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.secondary
        },
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Medium
    )
}