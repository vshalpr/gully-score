package com.example.gullyscore.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gullyscore.R
import com.example.gullyscore.components.TossBottomSheet
import com.example.gullyscore.data.local.MatchEntity
import com.example.gullyscore.data.local.TossDecision
import com.example.gullyscore.viewmodels.AddNewMatchFormViewModel
import com.example.gullyscore.viewmodels.AppViewModelFactory
import com.example.gullyscore.viewmodels.canEditMatch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNewMatchFormScreen(
    modifier: Modifier = Modifier,
    matchId: Long? = null,
    isEdit: Boolean = false,
    viewModel: AddNewMatchFormViewModel = viewModel(factory = AppViewModelFactory.Factory),
    onBackPress: () -> Unit,
    navigateToMatchDetails: (matchId: Long) -> Unit,
) {
    val state = viewModel.formState
    val errors = viewModel.errors
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    val tossSheetState = rememberModalBottomSheetState()
    var showTossBottomSheet by remember { mutableStateOf(false) }

    LaunchedEffect(matchId) {
        if (matchId != null) {
            viewModel.prepareRematch(matchId)
        }
    }

    fun addMatch(tossWinner: String, tossDecision: TossDecision) {
        viewModel.addMatch(
            MatchEntity(
                hostTeamName = state.hostTeamName,
                visitorTeamName = state.visitorTeamName,
                playersPerTeam = state.playersPerTeam.toInt(),
                overs = state.overs.toInt(),
                allowLastPlayerToBat = state.allowLastPlayerToBat,
                extraRunsForWidesAndNoBalls = state.extraRunsForWidesAndNoBalls,
                tossWinner = tossWinner,
                tossDecision = tossDecision
            )
        ) { id ->
            navigateToMatchDetails(id)
        }
    }

    fun editMatch() {
        if (matchId == null) {
            Toast.makeText(context, R.string.match_not_completed, Toast.LENGTH_SHORT)
                .show()
            return
        }

        viewModel.updateMatch(
            matchId = matchId
        ) {
            navigateToMatchDetails(matchId)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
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
                    if (isEdit) {
                        Text(stringResource(R.string.edit_match))
                    } else {
                        Text(stringResource(R.string.new_match))
                    }
                }
            )
        },
        bottomBar = {
            if (isEdit) {
                Button(
                    enabled = state.canEditMatch(matchId),
                    onClick = {
                        editMatch()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .padding(horizontal = 16.dp)
                        .navigationBarsPadding(),
                ) {
                    Text(
                        text = stringResource(R.string.save)
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .navigationBarsPadding(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (state.isRematch && state.previousWinnerName != null) {
                        OutlinedButton(
                            onClick = {
                                if (!viewModel.validate()) {
                                    return@OutlinedButton
                                }
                                showTossBottomSheet = true
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            TossButtonContent()
                        }
                    } else {
                        Button(
                            onClick = {
                                if (!viewModel.validate()) {
                                    return@Button
                                }
                                showTossBottomSheet = true
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            TossButtonContent()
                        }
                    }

                    if (state.isRematch && state.previousWinnerName != null) {
                        Button(
                            onClick = {
                                if (viewModel.validate()) {
                                    addMatch(state.previousWinnerName, TossDecision.BAT_FIRST)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                painterResource(id = R.drawable.rounded_trophy),
                                contentDescription = stringResource(R.string.winner_bats_content_description),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.winner_bats),
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(8.dp)
        ) {
            if (isEdit && !state.canEditMatch(matchId)) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    val loadError = viewModel.matchLoadError
                    if (loadError != null) {
                        Text(stringResource(loadError), color = MaterialTheme.colorScheme.error)
                    } else {
                        CircularProgressIndicator()
                    }
                }
                return@Column
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(corner = CornerSize(16.dp)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painterResource(id = R.drawable.rounded_groups),
                            contentDescription = stringResource(R.string.teams_content_description),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.teams),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.hostTeamName,
                            onValueChange = viewModel::updateHostTeamName,
                            label = {
                                Text(stringResource(R.string.host))
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Next) }
                            ),
                            isError = errors.hostTeamName != null,
                            supportingText = {
                                errors.hostTeamName?.let { error ->
                                    Text(
                                        stringResource(error),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )

                        Box(
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    shape = CircleShape
                                )
                                .height(22.dp)
                                .width(22.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                stringResource(R.string.versus),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 22.sp
                            )
                        }

                        OutlinedTextField(
                            value = state.visitorTeamName,
                            onValueChange = viewModel::updateVisitorTeamName,
                            label = {
                                Text(stringResource(R.string.visitor))
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Next) }
                            ),
                            isError = errors.visitorTeamName != null,
                            supportingText = {
                                errors.visitorTeamName?.let { error ->
                                    Text(
                                        stringResource(error),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(corner = CornerSize(16.dp)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painterResource(id = R.drawable.rounded_timer),
                            contentDescription = stringResource(R.string.format_and_overs_content_description),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.format_and_overs),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = state.playersPerTeam,
                            onValueChange = viewModel::updatePlayersPerTeam,
                            label = {
                                Text(stringResource(R.string.players_count))
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Next) }
                            ),
                            isError = errors.playersPerTeam != null,
                            supportingText = {
                                errors.playersPerTeam?.let { error ->
                                    Text(
                                        stringResource(error),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = state.overs,
                            onValueChange = viewModel::updateOversCount,
                            label = {
                                Text(stringResource(R.string.overs_count))
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            isError = errors.overs != null,
                            supportingText = {
                                errors.overs?.let { error ->
                                    Text(
                                        stringResource(error),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(corner = CornerSize(16.dp)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Icon(
                            painterResource(id = R.drawable.rounded_rule),
                            contentDescription = stringResource(R.string.toss_content_description),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.conditions),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    ListItem(
                        headlineContent = {
                            Text(
                                text = stringResource(R.string.allow_last_player_to_bat)
                            )
                        },
                        trailingContent = {
                            Checkbox(
                                checked = state.allowLastPlayerToBat,
                                onCheckedChange = null
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .toggleable(
                                value = state.allowLastPlayerToBat,
                                onValueChange = viewModel::setAllowLastPlayerToBat
                            )
                    )

                    ListItem(
                        headlineContent = {
                            Text(
                                text = stringResource(R.string.add_extra_runs_for_wide_no_ball)
                            )
                        },
                        trailingContent = {
                            Checkbox(
                                checked = state.extraRunsForWidesAndNoBalls,
                                onCheckedChange = null
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .toggleable(
                                value = state.extraRunsForWidesAndNoBalls,
                                onValueChange = viewModel::setExtraRunsForWidesAndNoBalls
                            )
                    )
                }
            }

            if (showTossBottomSheet) {
                TossBottomSheet(
                    hostTeamName = state.hostTeamName,
                    visitorTeamName = state.visitorTeamName,
                    sheetState = tossSheetState,
                    onDismissRequest = {
                        showTossBottomSheet = false
                    },
                    addMatch = { tossWinner, tossDecision ->
                        addMatch(tossWinner, tossDecision)
                    }
                )
            }
        }
    }
}

@Composable
private fun TossButtonContent() {
    Icon(
        painterResource(id = R.drawable.rounded_toll),
        contentDescription = stringResource(
            R.string.toss_content_description
        ),
        modifier = Modifier.size(20.dp)
    )

    Spacer(modifier = Modifier.width(8.dp))

    Text(
        text = stringResource(R.string.toss)
    )
}
