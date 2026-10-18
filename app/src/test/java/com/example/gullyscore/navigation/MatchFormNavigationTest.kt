package com.example.gullyscore.navigation

import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Test

class MatchFormNavigationTest {
    @Test
    fun savingEditsReturnsToTheExistingDetailsEntry() {
        val stack = mutableListOf<NavKey>(Route.MatchList, Route.MatchDetails(42), Route.AddNewMatchForm(42, isEdit = true))
        repeat(3) {
            stack.completeMatchForm(42, isEdit = true)
            assertEquals(listOf(Route.MatchList, Route.MatchDetails(42)), stack)
            stack.add(Route.AddNewMatchForm(42, isEdit = true))
        }
    }

    @Test
    fun creatingARematchOpensTheNewMatch() {
        val stack = mutableListOf<NavKey>(Route.MatchList, Route.MatchDetails(42), Route.AddNewMatchForm(42))
        stack.completeMatchForm(43, isEdit = false)
        assertEquals(listOf(Route.MatchList, Route.MatchDetails(42), Route.MatchDetails(43)), stack)
    }

    @Test
    fun creatingAMatchFromTheListOpensItsDetails() {
        val stack = mutableListOf<NavKey>(Route.MatchList, Route.AddNewMatchForm(null))
        stack.completeMatchForm(42, isEdit = false)
        assertEquals(listOf(Route.MatchList, Route.MatchDetails(42)), stack)
    }
}
