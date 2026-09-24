package com.example.gullyscore

import android.app.Application
import androidx.compose.runtime.Composable
import com.example.gullyscore.data.local.AppDatabase
import com.example.gullyscore.data.repository.DeliveryRepository
import com.example.gullyscore.data.repository.MatchRepository
import com.example.gullyscore.data.repository.OverRepository

class GullyScoreApp(): Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val matchRepository by lazy { MatchRepository(database.matchDao()) }
    val overRepository by lazy { OverRepository(database.overDao()) }
    val deliveryRepository by lazy { DeliveryRepository(database.deliveryDao()) }
}