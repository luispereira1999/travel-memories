/**
 * Testes de remover com "Anular": a cópia de uma foto só se apaga quando já não dá para voltar atrás.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import com.ipca.travelmemories.photos.FakePhotoStore
import com.ipca.travelmemories.photos.Photo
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
class RemovalTest {
    private val dispatcher = StandardTestDispatcher()
    private val day = LocalDate(2027, 4, 3)
    private val first = Photo("1.jpg")
    private val second = Photo("2.jpg")
    private val files = FakePhotoStore().apply { kept += listOf("1.jpg", "2.jpg") }
    private val store = MemoryTripStore(
        trips = listOf(Trip("a", "Itália", emptyList(), day, day, "EUR")),
        days = mapOf("a" to listOf(TripDay(day, listOf(first, second)))),
    )
    private val removal = Removal(store, files)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun shown() = store.days.value.getValue("a").flatMap { it.photos }

    @Test
    fun theCopyGoesOnlyAfterTheWait() = runTest(dispatcher) {
        removal.removePhoto("a", "1.jpg")
        assertEquals(listOf(second), shown())
        advanceTimeBy(UNDO_MILLIS - 1)
        assertEquals(setOf("1.jpg", "2.jpg"), files.kept)
        advanceTimeBy(2)
        assertEquals(setOf("2.jpg"), files.kept)
        assertNull(removal.pending)
    }

    @Test
    fun undoKeepsTheCopyForGood() = runTest(dispatcher) {
        removal.removePhoto("a", "1.jpg")
        removal.undo()
        advanceTimeBy(UNDO_MILLIS * 2)
        assertEquals(listOf(first, second), shown())
        assertEquals(setOf("1.jpg", "2.jpg"), files.kept)
    }

    @Test
    fun removingAnotherEndsTheFirstWait() = runTest(dispatcher) {
        removal.removePhoto("a", "1.jpg")
        removal.removePhoto("a", "2.jpg")
        assertEquals(setOf("2.jpg"), files.kept)
        removal.undo()
        assertEquals(listOf(second), shown())
    }

    @Test
    fun undoAfterTheTripIsGoneDeletesTheCopy() = runTest(dispatcher) {
        removal.removePhoto("a", "1.jpg")
        store.remove("a")
        removal.undo()
        assertEquals(setOf("2.jpg"), files.kept)
    }

    @Test
    fun aRemovedExpenseComesBackToItsPlace() = runTest(dispatcher) {
        val expenses = listOf("x", "y", "z").map { Expense(it, Money(100, "EUR"), ExpenseCategory.Food) }
        expenses.forEach { store.addExpense("a", day, it) }
        removal.removeExpense("a", "y")
        assertEquals(listOf("x", "z"), store.days.value.getValue("a").single().expenses.map { it.id })
        removal.undo()
        assertEquals(expenses, store.days.value.getValue("a").single().expenses)
        assertNull(removal.pending)
    }

    @Test
    fun removingAnExpenseEndsTheWaitOfAPhoto() = runTest(dispatcher) {
        store.addExpense("a", day, Expense("x", Money(100, "EUR"), ExpenseCategory.Food))
        removal.removePhoto("a", "1.jpg")
        removal.removeExpense("a", "x")
        assertEquals(setOf("2.jpg"), files.kept)
        advanceTimeBy(UNDO_MILLIS + 1)
        assertNull(removal.pending)
        assertEquals(setOf("2.jpg"), files.kept)
    }

    @Test
    fun removingATextEndsTheWaitOfAPhoto() = runTest(dispatcher) {
        store.saveText("a", day, day, "Sol")
        removal.removePhoto("a", "1.jpg")
        removal.removeText("a", day)
        assertEquals(setOf("2.jpg"), files.kept)
        removal.undo()
        assertEquals("Sol", store.days.value.getValue("a").single().text)
        assertNull(removal.pending)
    }
}
