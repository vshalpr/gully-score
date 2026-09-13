package com.example.gullyscore.viewmodels

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MatchListViewModel: ViewModel() {
    private val _matches = MutableStateFlow(
        (1..100).map { "Match $it" }
    )

    val matches = _matches.asStateFlow()
}