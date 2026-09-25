package com.example.gullyscore.data.repository

import com.example.gullyscore.data.local.Innings
import com.example.gullyscore.data.local.OverDao
import com.example.gullyscore.data.local.OverEntity
import com.example.gullyscore.data.local.OverWithDeliveries
import kotlinx.coroutines.flow.Flow

class OverRepository(
    private val overDao: OverDao
) {
    suspend fun insertOver(over: OverEntity): Long {
        return overDao.insertOver(over)
    }

    suspend fun deleteOver(over: OverEntity) {
        overDao.deleteOver(over)
    }

    suspend fun getAllOversOfMatch(matchId: Long, innings: Innings): Flow<List<OverEntity>> {
        return overDao.getAllOversOfMatch(matchId, innings)
    }

    suspend fun getCurrentOver(matchId: Long, innings: Innings): OverEntity? {
        return overDao.getCurrentOver(matchId, innings)
    }

    fun getOversWithDeliveries(matchId: Long, innings: Innings): Flow<List<OverWithDeliveries>> {
        return overDao.getOversWithDeliveries(matchId, innings)
    }
}