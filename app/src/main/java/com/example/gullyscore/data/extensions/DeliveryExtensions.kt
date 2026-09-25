package com.example.gullyscore.data.extensions

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.gullyscore.data.local.DeliveryEntity

enum class DeliveryType {
    WICKET,
    FOUR,
    SIX,
    EXTRA,
    RUN,
    DOT
}

fun DeliveryEntity?.displayText(): String {
    val delivery = this ?: return ""

    return buildList {
        if (delivery.isWicket) {
            add("W")
        }

        if (delivery.isWide) {
            add(if (delivery.wideRuns > 1) "${delivery.wideRuns}Wd" else "Wd")
        }

        if (delivery.isNoBall) {
            add(if (delivery.batRuns > 0) "${delivery.batRuns}Nb" else "Nb")
        }

        if (delivery.isLegBye) {
            add(if (delivery.legByeRuns > 0) "Lb${delivery.legByeRuns}" else "Lb")
        }

        if (delivery.isBye) {
            add(if (delivery.byeRuns > 0) "B${delivery.byeRuns}" else "B")
        }

        if (
            !delivery.isWide &&
            !delivery.isNoBall &&
            !delivery.isBye &&
            !delivery.isLegBye &&
            delivery.batRuns > 0
        ) {
            add(delivery.batRuns.toString())
        }

        // Dot ball
        if (
            !delivery.isWicket &&
            !delivery.isWide &&
            !delivery.isNoBall &&
            !delivery.isBye &&
            !delivery.isLegBye &&
            delivery.batRuns == 0
        ) {
            add("0")
        }
    }.joinToString(" + ")
}

fun DeliveryEntity?.type(): DeliveryType {
    if (this == null) return DeliveryType.DOT

    if (isWicket) {
        return DeliveryType.WICKET
    }

    if (isWide || isNoBall || isBye || isLegBye) {
        return DeliveryType.EXTRA
    }

    return when (batRuns) {
        4 -> DeliveryType.FOUR
        6 -> DeliveryType.SIX
        0 -> DeliveryType.DOT
        else -> DeliveryType.RUN
    }
}

val DeliveryEntity.totalRuns: Int
    get() = batRuns + wideRuns + noBallRuns + byeRuns + legByeRuns

@Composable
fun DeliveryEntity?.backgroundColor(): Color {
    return when (type()) {
        DeliveryType.WICKET ->
            MaterialTheme.colorScheme.errorContainer

        DeliveryType.FOUR,
        DeliveryType.SIX ->
            MaterialTheme.colorScheme.primaryContainer

        DeliveryType.EXTRA ->
            MaterialTheme.colorScheme.tertiaryContainer

        DeliveryType.RUN,
        DeliveryType.DOT ->
            MaterialTheme.colorScheme.surfaceContainerHighest

    }
}

@Composable
fun DeliveryEntity?.foregroundColor(): Color {
    return when (type()) {
        DeliveryType.WICKET ->
            MaterialTheme.colorScheme.onErrorContainer

        DeliveryType.FOUR,
        DeliveryType.SIX ->
            MaterialTheme.colorScheme.onPrimaryContainer

        DeliveryType.EXTRA ->
            MaterialTheme.colorScheme.onTertiaryContainer

        DeliveryType.RUN,
        DeliveryType.DOT ->
            MaterialTheme.colorScheme.onSurface

    }
}