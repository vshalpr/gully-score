package com.example.gullyscore.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gullyscore.data.extensions.backgroundColor
import com.example.gullyscore.data.extensions.displayText
import com.example.gullyscore.data.extensions.foregroundColor
import com.example.gullyscore.data.local.DeliveryEntity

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