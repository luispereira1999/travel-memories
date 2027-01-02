/**
 * Testes de remover uma foto: a cópia só se apaga quando já não dá para anular.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.photos

import com.ipca.travelmemories.trips.MemoryTripStore
import com.ipca.travelmemories.trips.Trip
import com.ipca.travelmemories.trips.TripDay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class PhotoRemovalTest {
    private val dispatcher = StandardTestDispatcher()
    private val day = LocalDate(2027, 4, 3)
    private val first = Photo("1.jpg")
    private val second = Photo("2.jpg")
    private val files = FakePhotoStore().apply { kept += listOf("1.jpg", "2.jpg") }
    private val store = MemoryTripStore(
        trips = listOf(Trip("a", "Itália", emptyList(), day, day, "EUR")),
        days = mapOf("a" to listOf(TripDay(day, listOf(first, second)))),
    )
    private val removal = PhotoRemoval(store, files)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun shown() = store.days.value.getValue("a").flatMap { it.photos }

    @Test
    fun theCopyGoesOnlyAfterTheWait() = runTest(dispatcher) {
        removal.remove("a", "1.jpg")
        assertEquals(listOf(second), shown())
        advanceTimeBy(UNDO_MILLIS - 1)
        assertEquals(setOf("1.jpg", "2.jpg"), files.kept)
        advanceTimeBy(2)
        assertEquals(setOf("2.jpg"), files.kept)
        assertNull(removal.pending)
    }

    @Test
    fun undoKeepsTheCopyForGood() = runTest(dispatcher) {
        removal.remove("a", "1.jpg")
        removal.undo()
        advanceTimeBy(UNDO_MILLIS * 2)
        assertEquals(listOf(first, second), shown())
        assertEquals(setOf("1.jpg", "2.jpg"), files.kept)
    }

    @Test
    fun removingAnotherEndsTheFirstWait() = runTest(dispatcher) {
        removal.remove("a", "1.jpg")
        removal.remove("a", "2.jpg")
        assertEquals(setOf("2.jpg"), files.kept)
        removal.undo()
        assertEquals(listOf(second), shown())
    }

    @Test
    fun undoAfterTheTripIsGoneDeletesTheCopy() = runTest(dispatcher) {
        removal.remove("a", "1.jpg")
        store.remove("a")
        removal.undo()
        assertEquals(setOf("2.jpg"), files.kept)
    }
}
