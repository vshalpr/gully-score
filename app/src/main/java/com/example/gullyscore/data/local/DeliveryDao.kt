package com.example.gullyscore.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface DeliveryDao {

    @Insert
    suspend fun insertDelivery(deliver: DeliveryEntity): Long

    @Query("""
        SELECT deliveries.*
        FROM deliveries
        INNER JOIN overs ON deliveries.overId = overs.id
        WHERE overs.matchId = :matchId
            AND overs.innings = :innings
        ORDER BY overs.overNumber DESC, deliveries.deliveryNumber DESC
        LIMIT 1
    """)
    suspend fun getLatestDelivery(
        matchId: Long,
        innings: Innings
    ): DeliveryEntity?

    @Query("""
        SELECT * FROM deliveries
        WHERE deliveries.overId = :overId
        ORDER BY deliveries.deliveryNumber ASC
    """)
    suspend fun getAllDeliveriesOfOver(overId: Long): List<DeliveryEntity>?

    @Delete
    suspend fun deleteDelivery(delivery: DeliveryEntity)
}