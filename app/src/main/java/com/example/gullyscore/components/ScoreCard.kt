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
import com.example.gullyscore.screens.MetadataRow

@Composable
fun ScoreCard(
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
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(corner = CornerSize(16.dp)),
        modifier = Modifier
            .fillMaxWidth()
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
}