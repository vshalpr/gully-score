package com.example.gullyscore.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.gullyscore.R
import com.example.gullyscore.data.local.MatchEntity
import com.example.gullyscore.data.local.MatchResultType
import com.example.gullyscore.data.local.MatchStatus
import com.example.gullyscore.data.local.MatchWinner
import com.example.gullyscore.data.local.TossDecision
import java.text.SimpleDateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchRow(
    match: MatchEntity,
    isFirst: Boolean,
    isLast: Boolean,
    onMatchPress: () -> Unit,
    onRematchPress: () -> Unit,
    onMatchDeletePress: () -> Unit,
) {
    var openAlertDialog by remember { mutableStateOf(false) }

    val topCorners = if (isFirst) {
        16.dp
    } else {
        4.dp
    }

    val bottomCorners = if (isLast) {
        16.dp
    } else {
        4.dp
    }

    val formattedDate = SimpleDateFormat(
        "dd MM yyyy, h:mm a",
        LocalLocale.current.platformLocale
    ).format(Date(match.createdAt))

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(
            topStart = topCorners,
            topEnd = topCorners,
            bottomStart = bottomCorners,
            bottomEnd = bottomCorners
        ),
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 12.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )

                IconButton(
                    onClick = { openAlertDialog = true }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.rounded_delete),
                        contentDescription = stringResource(R.string.delete_content_description),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (openAlertDialog) {
                    BasicAlertDialog(
                        onDismissRequest = {
                            openAlertDialog = false
                        }
                    ) {
                        Surface(
                            modifier = Modifier
                                .wrapContentWidth()
                                .wrapContentHeight(),
                            shape = MaterialTheme.shapes.large,
                            tonalElevation = AlertDialogDefaults.TonalElevation,
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                Text(
                                    text = stringResource(R.string.delete_match_dialog_title),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    text = stringResource(R.string.delete_match_dialog_text),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(24.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = {
                                            openAlertDialog = false
                                        },
                                    ) {
                                        Text(stringResource(R.string.cancel))
                                    }
                                    TextButton(
                                        onClick = {
                                            onMatchDeletePress()
                                            openAlertDialog = false
                                        },
                                    ) {
                                        Text(stringResource(R.string.confirm))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TeamScoreColumn(
                    modifier = Modifier.weight(1f),
                    teamName = match.hostTeamName,
                    runs = match.hostRuns,
                    wickets = match.hostWickets,
                    ballsPlayed = match.hostBallsPlayed,
                    alignment = Alignment.Start
                )

                Text(
                    text = stringResource(R.string.versus),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                TeamScoreColumn(
                    modifier = Modifier.weight(1f),
                    teamName = match.visitorTeamName,
                    runs = match.visitorRuns,
                    wickets = match.visitorWickets,
                    ballsPlayed = match.visitorBallsPlayed,
                    alignment = Alignment.End
                )
            }

            Spacer(Modifier.height(8.dp))

            if (match.status == MatchStatus.LIVE) {
                val tossDecision = if (match.tossDecision === TossDecision.BAT_FIRST) {
                    stringResource(R.string.bat)
                } else {
                    stringResource(R.string.bowl)
                }
                Text(
                    text = "${match.tossWinner} ${stringResource(R.string.match_row_toss_result)} $tossDecision",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                MatchResultText(
                    match = match
                )
            }

            Spacer(Modifier.height(8.dp))

            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth()
            ) {
                val compact = maxWidth < 350.dp

                if (compact) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (match.status === MatchStatus.COMPLETED) {
                            ScoreboardButton(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = onMatchPress
                            )
                        } else {
                            ResumeButton(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = onMatchPress
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        RematchButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onRematchPress
                        )
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (match.status === MatchStatus.COMPLETED) {
                            ScoreboardButton(
                                onClick = onMatchPress,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            ResumeButton(
                                onClick = onMatchPress,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        RematchButton(
                            onClick = onRematchPress,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TeamScoreColumn(
    teamName: String,
    runs: Int,
    wickets: Int,
    ballsPlayed: Int,
    alignment: Alignment.Horizontal,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = alignment
    ) {
        Text(
            text = teamName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (ballsPlayed == 0) {
            Text(
                text = stringResource(R.string.yet_to_bat),
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            Text(
                text = "$runs/$wickets ($ballsPlayed)",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun ResumeButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            painter = painterResource(R.drawable.rounded_play_circle),
            contentDescription = stringResource(R.string.resume_content_description),
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.resume))
    }
}

@Composable
fun RematchButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            painter = painterResource(R.drawable.rounded_sync),
            contentDescription = stringResource(R.string.rematch_content_description),
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.rematch))
    }
}

@Composable
fun ScoreboardButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            painter = painterResource(R.drawable.rounded_scoreboard),
            contentDescription = stringResource(R.string.scoreboard_content_description),
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.scoreboard))
    }
}

@Composable
fun MatchResultText(
    match: MatchEntity
) {
    val resultText = when {
        match.resultType == null -> {
            stringResource(R.string.match_not_completed)
        }

        match.resultType == MatchResultType.TIE -> {
            stringResource(R.string.match_tied)
        }

        match.resultType == MatchResultType.NO_RESULT -> {
            stringResource(R.string.no_result)
        }

        match.winner == null ||
                match.resultMargin == null -> {
            stringResource(R.string.match_result_unavailable)
        }

        else -> {
            val winnerName = when (match.winner) {
                MatchWinner.HOST -> match.hostTeamName
                MatchWinner.VISITOR -> match.visitorTeamName
            }

            val marginType = when (match.resultType) {
                MatchResultType.WON_BY_WICKETS ->
                    stringResource(R.string.wickets)

                MatchResultType.WON_BY_RUNS ->
                    stringResource(R.string.runs)

            }

            stringResource(
                R.string.match_won_by,
                winnerName,
                match.resultMargin,
                marginType
            )
        }
    }

    Text(
        text = resultText,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodySmall
    )
}