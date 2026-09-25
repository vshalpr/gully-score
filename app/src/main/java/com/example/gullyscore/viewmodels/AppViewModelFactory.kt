package com.example.gullyscore.viewmodels

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.gullyscore.GullyScoreApp

object AppViewModelFactory {
    val Factory = viewModelFactory {
        initializer {
            val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GullyScoreApp)
            MatchListViewModel(
                context = application,
                repository = application.matchRepository
            )
        }
        initializer {
            val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GullyScoreApp)
            AddNewMatchFormViewModel(
                context = application,
                matchRepository = application.matchRepository,
                overRepository = application.overRepository
            )
        }
    }
}