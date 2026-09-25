package com.example.gullyscore.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.example.gullyscore.R
import com.example.gullyscore.data.local.MatchEntity
import com.example.gullyscore.data.local.MatchResultType
import com.example.gullyscore.data.local.Team

@Composable
fun MatchResultText(
    match: MatchEntity,
    textStyle: TextStyle = LocalTextStyle.current,
    textColor: Color = Color.Unspecified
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
                Team.HOST -> match.hostTeamName
                Team.VISITOR -> match.visitorTeamName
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
        style = textStyle,
        color = textColor
    )
}