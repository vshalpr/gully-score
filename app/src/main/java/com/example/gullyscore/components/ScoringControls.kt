package com.example.gullyscore.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gullyscore.R
import com.example.gullyscore.viewmodels.ExtraType
import com.example.gullyscore.viewmodels.MatchScoringInputState

@Composable
fun ScoringControls(
    modifier: Modifier = Modifier,
    state: MatchScoringInputState,
    onRunClick: (Int) -> Unit,
    onExtraClick: (ExtraType) -> Unit,
    onWicketClick: () -> Unit,
    onNextBallClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(corner = CornerSize(16.dp)),
        modifier = modifier
            .fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf(0, 1, 2).forEach { runValue ->
                    ScoringToggle(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        onClick = { onRunClick(runValue) },
                        text = if (runValue == 0) stringResource(R.string.dot) else runValue.toString(),
                        selected = state.selectedRun == runValue
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    listOf(3, 5).forEach { runValue ->
                        ScoringToggle(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            onClick = { onRunClick(runValue) },
                            text = runValue.toString(),
                            selected = state.selectedRun == runValue
                        )
                    }
                }
                listOf(4, 6).forEach { runValue ->
                    ScoringToggle(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        onClick = { onRunClick(runValue) },
                        text = runValue.toString(),
                        selected = state.selectedRun == runValue,
                        color = if (state.selectedRun == runValue) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = if (state.selectedRun == runValue) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (state.selectedRun == runValue) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ScoringToggle(
                    modifier = Modifier
                        .weight(0.33f)
                        .height(116.dp),
                    onClick = { onWicketClick() },
                    text = stringResource(R.string.wicket_short),
                    selected = state.isWicket,
                    color = if (state.isWicket) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    contentColor = if (state.isWicket) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (state.isWicket) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .weight(0.67f)
                        .height(116.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        listOf(
                            ExtraType.WD to stringResource(R.string.wide_short),
                            ExtraType.NB to stringResource(R.string.no_ball_short)
                        ).forEach { (extraType, label) ->
                            ScoringToggle(
                                text = label,
                                selected = state.selectedExtra == extraType,
                                onClick = { onExtraClick(extraType) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp),
                                color = if (state.selectedExtra == extraType) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                contentColor = if (state.selectedExtra == extraType) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.tertiary
                                },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (state.selectedExtra == extraType) {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.tertiary
                                    }
                                )
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        listOf(
                            ExtraType.LB to stringResource(R.string.leg_bye_short),
                            ExtraType.B to stringResource(R.string.bye_short)
                        ).forEach { (extraType, label) ->
                            ScoringToggle(
                                text = label,
                                selected = state.selectedExtra == extraType,
                                onClick = { onExtraClick(extraType) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp),
                                color = if (state.selectedExtra == extraType) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                contentColor = if (state.selectedExtra == extraType) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.tertiary
                                },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (state.selectedExtra == extraType) {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.tertiary
                                    }
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                enabled = state.isWicket || state.selectedRun != null || state.selectedExtra != null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    onNextBallClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(stringResource(R.string.next_ball))
            }
        }
    }
}

@Composable
fun ScoringToggle(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = if (selected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    },
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    border: BorderStroke? = BorderStroke(
        1.dp,
        if (selected)
            MaterialTheme.colorScheme.secondaryContainer
        else
            MaterialTheme.colorScheme.outline
    )
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = color,
        border = border
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = contentColor,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
