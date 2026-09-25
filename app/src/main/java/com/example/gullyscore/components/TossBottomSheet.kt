package com.example.gullyscore.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.gullyscore.R
import com.example.gullyscore.data.local.TossDecision

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TossBottomSheet(
    hostTeamName: String,
    visitorTeamName: String,
    sheetState: SheetState,
    onDismissRequest: () -> Unit,
    addMatch: (tossWinner: String, tossDecision: TossDecision) -> Unit,
) {
    var showWinner by remember { mutableStateOf(false) }
    var winner by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.toss),
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(48.dp))

            CoinTossAnimation(
                hostTeamName = hostTeamName,
                visitorTeamName = visitorTeamName,
                onTossComplete = { result ->
                    winner = result
                    showWinner = true
                }
            )

            Spacer(modifier = Modifier.height(48.dp))

            if (showWinner) {
                Text(
                    text = stringResource(R.string.toss_winner_result, winner.orEmpty()),
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                Text(
                    text = stringResource(R.string.tossing),
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                enabled = showWinner,
                onClick = {
                    winner?.let { addMatch(it, TossDecision.BAT_FIRST) }
                    onDismissRequest()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(R.drawable.rounded_sports_cricket),
                    contentDescription = stringResource(R.string.bat_first)
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.bat_first))
            }

            Button(
                enabled = showWinner,
                onClick = {
                    winner?.let { addMatch(it, TossDecision.BOWL_FIRST) }
                    onDismissRequest()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(R.drawable.rounded_sports_baseball),
                    contentDescription = stringResource(R.string.bowl_first)
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.bowl_first))
            }
        }
    }
}
