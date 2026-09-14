package com.example.gullyscore.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gullyscore.viewmodels.MatchDetailsViewModel

@Composable
fun MatchDetailsScreen(
    matchId: Long,
    viewModel: MatchDetailsViewModel = viewModel {
        MatchDetailsViewModel(matchId)
    },
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(matchId.toString())
    }
}