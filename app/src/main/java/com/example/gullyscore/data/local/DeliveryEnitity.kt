package com.example.gullyscore.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "deliveries",
    foreignKeys = [
        ForeignKey(
            entity = OverEntity::class,
            parentColumns = ["id"],
            childColumns = ["overId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("overId")],
)
data class DeliveryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val overId: Long,
    val deliveryNumber: Int = 1,

    // Runs
    val batRuns: Int = 0,
    val wideRuns: Int = 0,
    val noBallRuns: Int = 0,
    val byeRuns: Int = 0,
    val legByeRuns: Int = 0,

    // Extra Flags
    val isWide: Boolean = false,
    val isNoBall: Boolean = false,
    val isBye: Boolean = false,
    val isLegBye: Boolean = false,

    // Wicket
    val isWicket: Boolean = false,
)
