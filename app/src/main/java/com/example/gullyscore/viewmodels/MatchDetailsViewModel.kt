package com.example.gullyscore.viewmodels

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MatchDetailsViewModel(
    private val match: String
): ViewModel() {
    private val _state = MutableStateFlow(MatchDetailsState(match))

    val state = _state.asStateFlow()
}

data class MatchDetailsState(
    val match: String
)