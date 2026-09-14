package com.example.gullyscore

import android.app.Application
import androidx.compose.runtime.Composable
import com.example.gullyscore.data.local.AppDatabase
import com.example.gullyscore.data.repository.MatchRepository

class GullyScoreApp(): Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val matchRepository by lazy { MatchRepository(database.matchDao()) }
}