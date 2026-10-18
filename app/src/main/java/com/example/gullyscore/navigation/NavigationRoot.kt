package com.example.gullyscore.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.example.gullyscore.screens.AddNewMatchFormScreen
import com.example.gullyscore.screens.MatchDetailsScreen
import com.example.gullyscore.screens.MatchListScreen
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Composable
fun NavigationRoot(modifier: Modifier = Modifier) {
    val matchRefreshVersions = remember { mutableStateMapOf<Long, Int>() }
    val backStack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(Route.MatchList::class, Route.MatchList.serializer())
                    subclass(Route.MatchDetails::class, Route.MatchDetails.serializer())
                    subclass(Route.AddNewMatchForm::class, Route.AddNewMatchForm.serializer())
                }
            }
        },
        Route.MatchList
    )
    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = { key ->
            when (key) {
                is Route.MatchList -> {
                    NavEntry(key) {
                        MatchListScreen(
                            onMatchPress = {
                                backStack.add(Route.MatchDetails(it))
                            },
                            onFABPress = {
                                backStack.add(Route.AddNewMatchForm(matchId = null))
                            },
                            onRematchPress = {
                                backStack.add(Route.AddNewMatchForm(it))
                            }
                        )
                    }
                }

                is Route.MatchDetails -> {
                    NavEntry(key) {
                        MatchDetailsScreen(
                            matchId = key.matchId,
                            refreshVersion = matchRefreshVersions[key.matchId] ?: 0,
                            onBackPress = {
                                backStack.removeLastOrNull()
                            },
                            onRematchPress = { rematchMatchId ->
                                backStack.add(Route.AddNewMatchForm(rematchMatchId))
                            },
                            onEditPress = {
                                backStack.add(Route.AddNewMatchForm(matchId = it, isEdit = true))
                            }
                        )
                    }
                }

                is Route.AddNewMatchForm -> {
                    NavEntry(key) {
                        AddNewMatchFormScreen(
                            matchId = key.matchId,
                            isEdit = key.isEdit,
                            onBackPress = {
                                backStack.removeLastOrNull()
                            },
                            navigateToMatchDetails = { matchId ->
                                if (key.isEdit) {
                                    matchRefreshVersions[matchId] =
                                        (matchRefreshVersions[matchId] ?: 0) + 1
                                }
                                backStack.completeMatchForm(matchId, key.isEdit)
                            }
                        )
                    }
                }

                else -> error("Unknown NavKey: $key")
            }
        },
        transitionSpec = {
            // Slide in from right when navigating forward
            slideInHorizontally(initialOffsetX = { it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { -it })
        },
        popTransitionSpec = {
            // Slide in from left when navigating back
            slideInHorizontally(initialOffsetX = { -it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { it })
        },
        predictivePopTransitionSpec = {
            // Slide in from left when navigating back
            slideInHorizontally(initialOffsetX = { -it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { it })
        },
    )
}

internal fun MutableList<NavKey>.completeMatchForm(matchId: Long, isEdit: Boolean) {
    removeLastOrNull()
    val details = Route.MatchDetails(matchId)
    if (!isEdit || lastOrNull() != details) {
        add(details)
    }
}
