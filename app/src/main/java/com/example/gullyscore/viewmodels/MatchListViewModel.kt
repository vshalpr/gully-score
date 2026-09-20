package com.example.gullyscore.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gullyscore.data.local.MatchEntity
import com.example.gullyscore.data.repository.MatchRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface MatchListUiState {
    object Loading : MatchListUiState
    data class Success(val matches: List<MatchEntity>) : MatchListUiState
    data class Error(val message: String) : MatchListUiState
}

class MatchListViewModel(
    private val repository: MatchRepository
) : ViewModel() {
    val uiState: StateFlow<MatchListUiState> =
        repository.getAllMatches()
            .map<List<MatchEntity>, MatchListUiState> { matches -> MatchListUiState.Success(matches) }
            .onStart { emit(MatchListUiState.Loading) }
            .catch { exception ->
                emit(
                    MatchListUiState.Error(
                        message = exception.message ?: "Failed to load matches"
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = MatchListUiState.Loading
            )

    fun deleteMatch(matchId: Long) {
        viewModelScope.launch {
            repository.deleteMatch(matchId)
        }
    }
}