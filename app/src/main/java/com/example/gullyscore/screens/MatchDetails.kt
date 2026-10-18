package com.example.gullyscore.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gullyscore.R
import com.example.gullyscore.components.CurrentOver
import com.example.gullyscore.components.ErrorView
import com.example.gullyscore.components.InningsCompleteDialog
import com.example.gullyscore.components.MatchCompleteDialog
import com.example.gullyscore.components.MatchSummary
import com.example.gullyscore.components.OverCompleteDialog
import com.example.gullyscore.components.ScoreCard
import com.example.gullyscore.components.ScoringControls
import com.example.gullyscore.data.local.MatchStatus
import com.example.gullyscore.utils.UiState
import com.example.gullyscore.viewmodels.MatchDetailsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailsScreen(
    modifier: Modifier = Modifier,
    matchId: Long,
    refreshVersion: Int = 0,
    viewModel: MatchDetailsViewModel = viewModel(
        factory = MatchDetailsViewModel.provideFactory(matchId)
    ),
    onBackPress: () -> Unit,
    onRematchPress: (Long) -> Unit = {},
    onEditPress: (Long) -> Unit = {}
) {
    LaunchedEffect(viewModel, refreshVersion) {
        viewModel.refreshMatch()
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOverDeliveries by viewModel.currentOverDeliveries.collectAsState()
    val scoringInput by viewModel.scoringInput.collectAsState()

    val showOverCompleteDialog by viewModel.showOverCompleteDialog.collectAsStateWithLifecycle()
    val overCompleteSummary by viewModel.overCompleteSummary.collectAsStateWithLifecycle()
    val showInningsCompleteDialog by viewModel.showInningsCompleteDialog.collectAsStateWithLifecycle()
    val inningsCompleteSummary by viewModel.inningsCompleteSummary.collectAsStateWithLifecycle()
    val showMatchCompleteDialog by viewModel.showMatchCompleteDialog.collectAsStateWithLifecycle()
    val completedMatchState by viewModel.completedMatchState.collectAsStateWithLifecycle()
    val firstInningsOvers by viewModel.firstInningsOvers.collectAsStateWithLifecycle()
    val secondInningsOvers by viewModel.secondInningsOvers.collectAsStateWithLifecycle()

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
                },
                actions = {
                    IconButton(
                        onClick = { onEditPress(matchId) }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.rounded_edit),
                            contentDescription = stringResource(R.string.edit)
                        )
                    }
                }
            )
        },
    ) { innerPadding ->
        when (val state = uiState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is UiState.Success -> {
                val match = state.data

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .verticalScroll(rememberScrollState())
                        .padding(
                            top = innerPadding.calculateTopPadding(),
                            bottom = innerPadding.calculateBottomPadding(),
                            start = 8.dp,
                            end = 8.dp
                        ),
                ) {
                    ScoreCard(match)

                    if (match.status == MatchStatus.LIVE) {
                        CurrentOver(
                            currentOverDeliveries,
                            undoLatestDelivery = {
                                viewModel.undoLatestDelivery(
                                    matchId = match.id,
                                    innings = match.currentInnings
                                )
                            }
                        )
                        ScoringControls(
                            state = scoringInput,
                            onRunClick = { run -> viewModel.onRunClicked(run) },
                            onExtraClick = { extra -> viewModel.onExtraClicked(extra) },
                            onWicketClick = { viewModel.onWicketToggled() },
                            onNextBallClick = { viewModel.onNextBallClicked() }
                        )
                    } else {
                        val firstInningsData =
                            viewModel.getFirstInningsData(match, firstInningsOvers)
                        val secondInningsData =
                            viewModel.getSecondInningsData(match, secondInningsOvers)

                        MatchSummary(
                            firstInningsData = firstInningsData,
                            secondInningsData = secondInningsData
                        )
                    }
                }
            }

            is UiState.Error -> {
                ErrorView(message = state.message)
            }
        }
        if (showOverCompleteDialog) {
            OverCompleteDialog(
                overCompleteSummary = overCompleteSummary,
                dismissDialog = {
                    viewModel.dismissOverCompleteDialog()
                }
            )
        }

        if (showInningsCompleteDialog && inningsCompleteSummary != null) {
            InningsCompleteDialog(
                summary = inningsCompleteSummary!!,
                onConfirm = {
                    viewModel.dismissInningsCompleteDialog()
                },
                onDismiss = {
                    viewModel.dismissInningsCompleteDialog()
                }
            )
        }

        if (showMatchCompleteDialog && completedMatchState != null) {
            MatchCompleteDialog(
                match = completedMatchState!!,
                onRematchPress = {
                    onRematchPress(completedMatchState!!.id)
                },
                onDismiss = {
                    viewModel.dismissMatchCompleteDialog()
                }
            )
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
