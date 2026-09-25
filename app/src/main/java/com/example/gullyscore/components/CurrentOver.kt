package com.example.gullyscore.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.gullyscore.R
import com.example.gullyscore.data.extensions.totalRuns
import com.example.gullyscore.data.local.DeliveryEntity

@Composable
fun CurrentOver(
    overDeliveries: List<DeliveryEntity>?,
    undoLatestDelivery: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val totalOverRuns = overDeliveries?.sumOf { it.totalRuns } ?: 0

    val legalDeliveryCount = overDeliveries
        ?.count { delivery ->
            !delivery.isWide && !delivery.isNoBall
        } ?: 0

    val emptyDeliveryCount = (6 - legalDeliveryCount).coerceAtLeast(0)

    val deliveriesToDisplay = buildList {
        addAll(overDeliveries.orEmpty())

        repeat(emptyDeliveryCount) {
            add(null)
        }
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(corner = CornerSize(16.dp)),
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(top = 2.dp, bottom = 16.dp, start = 16.dp, end = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.current_over),
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = stringResource(
                            R.string.over_runs_count,
                            totalOverRuns,
                            stringResource(if (totalOverRuns == 1) R.string.run else R.string.runs)
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                        undoLatestDelivery()
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.rounded_undo),
                        contentDescription = stringResource(R.string.undo),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.undo))
                }
            }

            LazyRow(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(deliveriesToDisplay) { delivery ->
                    Delivery(delivery)
                }
            }
        }
    }
}