package com.example.gullyscore.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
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
            when(key) {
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
                            onBackPress = {
                                backStack.removeLastOrNull()
                            },
                            onRematchPress = { rematchMatchId ->
                                backStack.add(Route.AddNewMatchForm(rematchMatchId))
                            }
                        )
                    }
                }
                is Route.AddNewMatchForm -> {
                    NavEntry(key) {
                        AddNewMatchFormScreen(
                            matchId = key.matchId,
                            onBackPress = {
                                backStack.removeLastOrNull()
                            },
                            navigateToMatchDetails = { matchId ->
                                backStack.removeLastOrNull()
                                backStack.add(
                                    Route.MatchDetails(matchId)
                                )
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