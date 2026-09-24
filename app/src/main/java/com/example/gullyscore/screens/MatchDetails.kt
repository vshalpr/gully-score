package com.example.gullyscore.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gullyscore.R
import com.example.gullyscore.components.CurrentOver
import com.example.gullyscore.components.MatchResultText
import com.example.gullyscore.components.ScoreCard
import com.example.gullyscore.components.ScoringControls
import com.example.gullyscore.data.local.MatchStatus
import com.example.gullyscore.viewmodels.MatchDetailsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailsScreen(
    matchId: Long,
    viewModel: MatchDetailsViewModel = viewModel(
        factory = MatchDetailsViewModel.provideFactory(matchId)
    ),
    onBackPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val match by viewModel.matchDetails.collectAsState()
    val currentOverDeliveries by viewModel.currentOverDeliveries.collectAsState()
    val scoringInput by viewModel.scoringInput.collectAsState()

    val currentMatch = match

    val battingTeam = viewModel.getBattingTeam(match)
    val battingTeamScore = viewModel.getBattingTeamScore(match)
    val formattedBallsPlayed = viewModel.getBattingTeamFormattedBallsPlayed(match)
    val currentRunRate = viewModel.getCurrentRunRate(match)
    val target = viewModel.getTarget(match)
    val runsNeeded = viewModel.getRunsNeeded(match)
    val ballsRemaining = viewModel.getRemainingBalls(match)
    val requiredRunRate = viewModel.getRequiredRunRate(match)

    Scaffold(
        topBar = {
            TopAppBar(
                colors = topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(onClick = { onBackPress() }) {
                        Icon(
                            painter = painterResource(R.drawable.rounded_arrow_back),
                            contentDescription = stringResource(R.string.go_back)
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.Medium
                    )
                }
            )
        },
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding(),
                    start = 8.dp,
                    end = 8.dp
                ),
        ) {
            ScoreCard(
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

            if (match?.status != null && match?.status != MatchStatus.COMPLETED) {
                CurrentOver(
                    currentOverDeliveries
                )
                ScoringControls(
                    state = scoringInput,
                    onRunClick = { run -> viewModel.onRunClicked(run) },
                    onExtraClick = { extra -> viewModel.onExtraClicked(extra) },
                    onWicketClick = { viewModel.onWicketToggled() },
                    onNextBallClick = { viewModel.onNextBallClicked() }
                )
            }

            if (currentMatch != null && currentMatch.status == MatchStatus.COMPLETED) {
                MatchResultText(currentMatch)
            }
        }
    }
}

@Composable
fun MetadataRow(
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.secondary
        )

        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall
        )
    }
}