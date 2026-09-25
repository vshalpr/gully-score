package com.example.gullyscore.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.gullyscore.R
import com.example.gullyscore.data.local.MatchEntity
import com.example.gullyscore.utils.formatTeamScore

@Composable
fun MatchCompleteDialog(
    match: MatchEntity,
    onRematchPress: () -> Unit = {},
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = {
            onDismiss()
        }
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.rounded_trophy),
                    contentDescription = stringResource(R.string.match_completed),
                    modifier = Modifier.size(36.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.match_completed),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MatchStateColumn(
                        label = match.hostTeamName,
                        value = formatTeamScore(
                            runs = match.hostRuns,
                            wickets = match.hostWickets
                        )
                    )

                    Text(
                        text = stringResource(R.string.versus),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    MatchStateColumn(
                        label = match.visitorTeamName,
                        value = formatTeamScore(
                            runs = match.visitorRuns,
                            wickets = match.visitorWickets
                        )
                    )
                }

                Spacer(Modifier.height(16.dp))

                MatchResultText(
                    match = match,
                    textStyle = MaterialTheme.typography.bodyLarge
                )

                Spacer(Modifier.height(24.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onRematchPress()
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.rounded_sync),
                            contentDescription = stringResource(R.string.rematch_content_description),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.rematch))
                    }

                    Spacer(Modifier.width(8.dp))

                    Button(
                        onClick = { onDismiss() }
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                }
            }
        }
    }
}
