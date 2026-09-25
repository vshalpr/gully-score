package com.example.gullyscore.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gullyscore.R
import com.example.gullyscore.data.local.MatchEntity
import com.example.gullyscore.data.repository.MatchRepository
import com.example.gullyscore.utils.UiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MatchListViewModel(
    private val context: Context,
    private val repository: MatchRepository
) : ViewModel() {
    val uiState: StateFlow<UiState<List<MatchEntity>>> =
        repository.getAllMatches()
            .map<List<MatchEntity>, UiState<List<MatchEntity>>> { matches -> UiState.Success(matches) }
            .onStart { emit(UiState.Loading) }
            .catch { exception ->
                emit(
                    UiState.Error(
                        message = exception.message ?: context.getString(R.string.error_failed_to_load_matches)
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = UiState.Loading
            )

    fun deleteMatch(matchId: Long) {
        viewModelScope.launch {
            repository.deleteMatch(matchId)
        }
    }
}