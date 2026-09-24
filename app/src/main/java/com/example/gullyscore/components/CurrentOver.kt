package com.example.gullyscore.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gullyscore.R
import com.example.gullyscore.data.extensions.backgroundColor
import com.example.gullyscore.data.extensions.displayText
import com.example.gullyscore.data.extensions.foregroundColor
import com.example.gullyscore.data.extensions.totalRuns
import com.example.gullyscore.data.local.DeliveryEntity

@Composable
fun CurrentOver(
    currentOverDeliveries: List<DeliveryEntity>?
) {
    val totalOverRuns = currentOverDeliveries?.sumOf { it.totalRuns } ?: 0

    val legalDeliveryCount = currentOverDeliveries
        ?.count { delivery ->
            !delivery.isWide && !delivery.isNoBall
        } ?: 0

    val emptyDeliveryCount = (6 - legalDeliveryCount).coerceAtLeast(0)

    val deliveriesToDisplay = buildList {
        addAll(currentOverDeliveries.orEmpty())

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.current_over),
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "($totalOverRuns ${if (totalOverRuns == 1) "run" else "runs"})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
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

@Composable
fun Delivery(delivery: DeliveryEntity?) {
    Surface(
        modifier = Modifier
            .defaultMinSize(
                minWidth = 36.dp,
                minHeight = 36.dp
            ),
        shape = CircleShape,
        color = delivery.backgroundColor(),
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = delivery.displayText(),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = delivery.foregroundColor()
            )
        }
    }
}