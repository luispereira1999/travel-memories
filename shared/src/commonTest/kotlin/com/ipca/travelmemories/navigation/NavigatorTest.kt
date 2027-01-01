/**
 * Testes de abrir, trocar e fechar ecrãs.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigatorTest {
    private val stack = mutableListOf<NavKey>(AppRoute.Trips)
    private val navigator = Navigator(stack)

    @Test
    fun openAddsTheScreenOnTop() {
        navigator.open(AppRoute.Trip("a"))
        assertEquals(listOf<NavKey>(AppRoute.Trips, AppRoute.Trip("a")), stack)
    }

    @Test
    fun openingTheSameScreenTwiceAddsItOnce() {
        navigator.open(AppRoute.NewTrip)
        navigator.open(AppRoute.NewTrip)
        assertEquals(listOf<NavKey>(AppRoute.Trips, AppRoute.NewTrip), stack)
    }

    @Test
    fun differentTripsAreDifferentScreens() {
        navigator.open(AppRoute.Trip("a"))
        navigator.open(AppRoute.Trip("b"))
        assertEquals(3, stack.size)
    }

    @Test
    fun backReturnsToThePreviousScreen() {
        navigator.open(AppRoute.Profile)
        navigator.back()
        assertEquals(listOf<NavKey>(AppRoute.Trips), stack)
    }

    @Test
    fun backOnTheFirstScreenKeepsIt() {
        navigator.back()
        assertEquals(listOf<NavKey>(AppRoute.Trips), stack)
    }

    @Test
    fun afterCreatingATripBackSkipsTheForm() {
        navigator.open(AppRoute.NewTrip)
        navigator.replaceCurrent(AppRoute.Trip("a"))
        navigator.back()
        assertEquals(listOf<NavKey>(AppRoute.Trips), stack)
    }

    @Test
    fun backToClosesTheScreensAbove() {
        navigator.restartAt(AppRoute.Welcome)
        navigator.open(AppRoute.SignIn)
        navigator.open(AppRoute.Recover("a@b.pt"))
        navigator.open(AppRoute.RecoverSent("a@b.pt"))
        navigator.backTo(AppRoute.SignIn)
        assertEquals(listOf<NavKey>(AppRoute.Welcome, AppRoute.SignIn), stack)
    }

    @Test
    fun backToAMissingScreenKeepsTheStack() {
        navigator.open(AppRoute.Profile)
        navigator.backTo(AppRoute.SignIn)
        assertEquals(listOf<NavKey>(AppRoute.Trips, AppRoute.Profile), stack)
    }

    @Test
    fun restartLeavesNoWayBack() {
        navigator.open(AppRoute.Profile)
        navigator.restartAt(AppRoute.Welcome)
        assertEquals(listOf<NavKey>(AppRoute.Welcome), stack)
    }
}
