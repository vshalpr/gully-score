package com.example.gullyscore.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import com.example.gullyscore.components.TossBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gullyscore.R
import com.example.gullyscore.viewmodels.AddNewMatchFormViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNewMatchFormScreen(
    viewModel: AddNewMatchFormViewModel = viewModel(),
    onBackPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state = viewModel.formState
    val errors = viewModel.errors

    val tossSheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    var showTossBottomSheet by remember { mutableStateOf(false) }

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
                    Text(stringResource(R.string.new_match))
                }
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    viewModel.addNewMatch()
                    showTossBottomSheet = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
            ) {
                Icon(
                    painterResource(id = R.drawable.rounded_toll),
                    contentDescription = stringResource(R.string.toss_content_description),
                    tint = MaterialTheme.colorScheme.onPrimary
                )

                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.toss),
                )
            }
        }
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = modifier
                .background(MaterialTheme.colorScheme.surface)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp),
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
                        value = state.teamA,
                        onValueChange = viewModel::updateTeamA,
                        label = {
                            Text(stringResource(R.string.host))
                        },
                        maxLines = 1,
                        isError = errors.teamA != null,
                        supportingText = {
                            errors.teamA?.let { error ->
                                Text(stringResource(error), color = MaterialTheme.colorScheme.error)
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
                        value = state.teamB,
                        onValueChange = viewModel::updateTeamB,
                        label = {
                            Text(stringResource(R.string.visitor))
                        },
                        maxLines = 1,
                        isError = errors.teamB != null,
                        supportingText = {
                            errors.teamB?.let { error ->
                                Text(stringResource(error), color = MaterialTheme.colorScheme.error)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider()

            Column(
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp),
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
                        value = state.playerCountPerTeam,
                        onValueChange = viewModel::updatePlayersCount,
                        label = {
                            Text(stringResource(R.string.players_count))
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        maxLines = 1,
                        isError = errors.playerCountPerTeam != null,
                        supportingText = {
                            errors.playerCountPerTeam?.let { error ->
                                Text(stringResource(error), color = MaterialTheme.colorScheme.error)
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
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        maxLines = 1,
                        isError = errors.overs != null,
                        supportingText = {
                            errors.overs?.let { error ->
                                Text(stringResource(error), color = MaterialTheme.colorScheme.error)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 16.dp)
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
                    modifier = Modifier
                        .toggleable(
                            value = state.allowLastPlayerToBat,
                            onValueChange = viewModel::setAllowLastPlayerToBat
                        )
                        .height(48.dp)
                )

                ListItem(
                    headlineContent = {
                        Text(
                            text = stringResource(R.string.add_extra_runs_for_wide_no_ball)
                        )
                    },
                    trailingContent = {
                        Checkbox(
                            checked = state.extraRunsForWideNoBall,
                            onCheckedChange = null
                        )
                    },
                    modifier = Modifier
                        .toggleable(
                            value = state.extraRunsForWideNoBall,
                            onValueChange = viewModel::setExtraRunsForWideNoBall
                        )
                        .height(48.dp)
                )
            }

            if (showTossBottomSheet) {
                TossBottomSheet(
                    teamA = state.teamA,
                    teamB = state.teamB,
                    sheetState = tossSheetState,
                    onDismissRequest = {
                        showTossBottomSheet = false
                    },
                    onHideClick = {
                        scope.launch { tossSheetState.hide() }.invokeOnCompletion {
                            if (!tossSheetState.isVisible) {
                                showTossBottomSheet = false
                            }
                        }
                    }
                )
            }
        }
    }
}