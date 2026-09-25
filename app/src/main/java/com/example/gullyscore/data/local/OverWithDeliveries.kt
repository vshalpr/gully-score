package com.example.gullyscore.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class OverWithDeliveries(
    @Embedded val over: OverEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "overId"
    )
    val deliveries: List<DeliveryEntity>
)
