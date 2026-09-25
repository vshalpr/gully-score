package com.example.gullyscore.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OverDao {

    @Insert
    suspend fun insertOver(over: OverEntity): Long

    @Delete
    suspend fun deleteOver(over: OverEntity)

    @Query("""
        SELECT * FROM overs
        WHERE matchId = :matchId
            AND innings = :innings
        ORDER BY overNumber ASC
    """)
    fun getAllOversOfMatch(matchId: Long, innings: Innings): Flow<List<OverEntity>>

    @Query("""
       SELECT * FROM overs
        WHERE matchId = :matchId
            AND innings = :innings
        ORDER BY overNumber DESC
        LIMIT 1
    """)
    suspend fun getCurrentOver(matchId: Long, innings: Innings): OverEntity?

    @androidx.room.Transaction
    @Query("""
        SELECT * FROM overs
        WHERE matchId = :matchId
            AND innings = :innings
        ORDER BY overNumber ASC
    """)
    fun getOversWithDeliveries(matchId: Long, innings: Innings): Flow<List<OverWithDeliveries>>
}