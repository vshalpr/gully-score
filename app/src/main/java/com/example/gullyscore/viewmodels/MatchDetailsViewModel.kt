package com.example.gullyscore.viewmodels

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MatchDetailsViewModel(
    private val matchId: Long
): ViewModel() {
    private val _state = MutableStateFlow(MatchDetailsState(matchId))

    val state = _state.asStateFlow()
}

data class MatchDetailsState(
    val matchId: Long
)