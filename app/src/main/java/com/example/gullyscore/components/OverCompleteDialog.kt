package com.example.gullyscore.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.gullyscore.R
import com.example.gullyscore.utils.formatTeamScore
import com.example.gullyscore.viewmodels.OverCompleteState

@Composable
fun OverCompleteDialog(
    overCompleteSummary: OverCompleteState?,
    dismissDialog: () -> Unit
) {
    Dialog(
        onDismissRequest = {
            dismissDialog()
        }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(24.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.rounded_check_circle),
                    contentDescription = stringResource(R.string.over_completed),
                    modifier = Modifier.size(36.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.over_completed),
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(Modifier.height(16.dp))

                if (overCompleteSummary != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MatchStateColumn(
                            label = stringResource(R.string.score),
                            value = formatTeamScore(
                                runs = overCompleteSummary.totalRuns,
                                wickets = overCompleteSummary.totalWickets
                            )
                        )

                        Spacer(Modifier.width(24.dp))

                        MatchStateColumn(
                            label = stringResource(R.string.overs),
                            value = overCompleteSummary.completedOverNumber.toString()
                        )

                    }
                } else {
                    Text(stringResource(R.string.end_of_over))
                }

                Spacer(Modifier.height(24.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(
                        onClick = {
                            dismissDialog()
                        }
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                }
            }
        }
    }
}

@Composable
fun MatchStateColumn(
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = label,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}