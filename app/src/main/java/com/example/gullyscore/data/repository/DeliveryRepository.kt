package com.example.gullyscore.data.repository

import com.example.gullyscore.data.local.DeliveryDao
import com.example.gullyscore.data.local.DeliveryEntity
import com.example.gullyscore.data.local.Innings

class DeliveryRepository(
    private val deliveryDao: DeliveryDao
) {
    suspend fun insertDelivery(delivery: DeliveryEntity): Long {
        return deliveryDao.insertDelivery(delivery)
    }

    suspend fun getLatestDelivery(matchId: Long, innings: Innings): DeliveryEntity? {
        return deliveryDao.getLatestDelivery(matchId, innings)
    }

    suspend fun getAllDeliveriesOfOver(overId: Long): List<DeliveryEntity>? {
        return deliveryDao.getAllDeliveriesOfOver(overId)
    }

    suspend fun undoLatestDelivery(matchId: Long, innings: Innings) {
        deliveryDao.getLatestDelivery(matchId, innings)
            ?.let { deliveryDao.deleteDelivery(it) }
    }
}