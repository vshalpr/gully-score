package com.example.gullyscore

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.gullyscore.navigation.NavigationRoot

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GullyScoreApp() {
    MaterialTheme {
        Scaffold { innerPadding ->
            NavigationRoot(
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}