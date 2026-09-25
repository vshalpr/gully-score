package com.example.gullyscore.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.gullyscore.R
import com.example.gullyscore.data.extensions.totalRuns
import com.example.gullyscore.data.local.OverWithDeliveries
import com.example.gullyscore.viewmodels.InningsData

@Composable
fun MatchSummary(
    modifier: Modifier = Modifier,
    firstInningsData: InningsData,
    secondInningsData: InningsData? = null
) {
    val availableInnings = buildList {
        add(firstInningsData)
        if (secondInningsData != null && (secondInningsData.ballsPlayed > 0 || secondInningsData.oversWithDeliveries.isNotEmpty())) {
            add(secondInningsData)
        }
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(corner = CornerSize(16.dp)),
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (availableInnings.isNotEmpty()) {
                SecondaryTabRow(
                    selectedTabIndex = selectedTabIndex.coerceIn(0, availableInnings.lastIndex)
                ) {
                    availableInnings.forEachIndexed { index, inningsData ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = {
                                Text(
                                    text = inningsData.teamName,
                                    fontWeight = FontWeight.Medium,
                                    style = MaterialTheme.typography.titleSmall,
                                    textAlign = TextAlign.Center
                                )
                            }
                        )
                    }
                }

                val currentInningsData =
                    availableInnings.getOrNull(
                        selectedTabIndex.coerceIn(
                            0,
                            availableInnings.lastIndex
                        )
                    )

                if (currentInningsData != null) {
                    if (currentInningsData.oversWithDeliveries.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(
                                currentInningsData.oversWithDeliveries,
                                key = { it.over.id }) { overWithDeliveries ->
                                SummaryOverItem(overWithDeliveries = overWithDeliveries)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryOverItem(
    overWithDeliveries: OverWithDeliveries
) {
    val totalOverRuns = overWithDeliveries.deliveries.sumOf { it.totalRuns }

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.over_number, overWithDeliveries.over.overNumber),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = stringResource(
                    R.string.over_runs_count,
                    totalOverRuns,
                    stringResource(if (totalOverRuns == 1) R.string.run else R.string.runs)
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        LazyRow(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(overWithDeliveries.deliveries) { delivery ->
                Delivery(delivery)
            }
        }
    }
}
