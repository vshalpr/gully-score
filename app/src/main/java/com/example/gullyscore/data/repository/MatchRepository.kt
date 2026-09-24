package com.example.gullyscore.data.repository

import com.example.gullyscore.data.local.MatchDao
import com.example.gullyscore.data.local.MatchEntity

class MatchRepository (
    private val matchDao: MatchDao
) {
    fun getAllMatches() = matchDao.getAllMatches()

    suspend fun updateMatch(match: MatchEntity) {
        matchDao.updateMatch(match)
    }

    suspend fun insertMatch(match: MatchEntity): Long {
        return matchDao.insertMatch(match)
    }

    suspend fun getMatchById(id: Long): MatchEntity? {
        return matchDao.getMatchById(id)
    }

    suspend fun deleteMatch(id: Long) {
        matchDao.deleteMatch(id)
    }
}