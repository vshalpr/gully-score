package com.example.gullyscore.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gullyscore.R
import com.example.gullyscore.components.EmptyMatchList
import com.example.gullyscore.components.ErrorView
import com.example.gullyscore.components.MatchRow
import com.example.gullyscore.utils.UiState
import com.example.gullyscore.viewmodels.AppViewModelFactory
import com.example.gullyscore.viewmodels.MatchListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchListScreen(
    modifier: Modifier = Modifier,
    viewModel: MatchListViewModel = viewModel(factory = AppViewModelFactory.Factory),
    onMatchPress: (Long) -> Unit,
    onFABPress: () -> Unit,
    onRematchPress: (Long) -> Unit,
) {
    val listState = rememberLazyListState()
    val isExpanded by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
        }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    fun deleteMatch(matchId: Long) {
        viewModel.deleteMatch(matchId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.Medium
                    )
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                expanded = isExpanded,
                onClick = { onFABPress() },
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.rounded_add),
                        contentDescription = stringResource(R.string.create_new_match_content_description),
                        modifier = Modifier.size(28.dp)
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.new_match),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                }
            )
        }
    ) { innerPadding ->
        when (val state = uiState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Success -> {
                val matches = state.data
                if (matches.isEmpty()) {
                    EmptyMatchList()
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = modifier
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .padding(
                                top = innerPadding.calculateTopPadding(),
                                bottom = innerPadding.calculateBottomPadding(),
                                start = 8.dp,
                                end = 8.dp
                            ),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        itemsIndexed(
                            items = matches,
                            key = { _, match ->
                                match.id
                            }
                        ) { index, match ->
                            MatchRow(
                                match = match,
                                isFirst = index == 0,
                                isLast = index == matches.lastIndex,
                                onMatchPress = { onMatchPress(match.id) },
                                onRematchPress = { onRematchPress(match.id) },
                                onMatchDeletePress = { deleteMatch(match.id) }
                            )
                        }
                    }
                }
            }
            is UiState.Error -> {
                ErrorView(message = state.message)
            }
        }
    }
}