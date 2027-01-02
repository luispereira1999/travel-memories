/**
 * Testes do formulário de uma despesa: o valor escrito, o que falta preencher e o que se perde ao sair.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExpenseDraftTest {
    private val day = LocalDate(2027, 4, 3)
    private val empty = ExpenseDraft("", "EUR", null, "", day)
    private val full = empty.copy(amount = "14,50", category = ExpenseCategory.Food, description = " Pizza ")

    @Test
    fun theAmountAcceptsCommaAndDot() {
        assertEquals(1450, unitsOf("14,50", 2))
        assertEquals(1450, unitsOf("14.5", 2))
        assertEquals(1400, unitsOf("14,", 2))
        assertEquals(50, unitsOf(",5", 2))
        assertEquals(14, unitsOf("14,00", 0))
        assertEquals(14505, unitsOf("14,505", 3))
        assertNull(unitsOf("14,50", 0))
        assertNull(unitsOf("14,505", 2))
    }

    @Test
    fun aSavedAmountIsWrittenAsItWasTyped() {
        assertEquals("14,50", amountOf(1450, 2, ','))
        assertEquals("0.05", amountOf(5, 2, '.'))
        assertEquals("4650", amountOf(4650, 0, ','))
    }

    @Test
    fun onlyWhatFitsTheCurrencyStaysInTheField() {
        assertEquals("14,5", typedAmount("14.5", 2, ','))
        assertEquals("14,50", typedAmount("14,50 €", 2, ','))
        assertNull(typedAmount("14,505", 2, ','))
        assertNull(typedAmount("1.234,56", 2, ','))
        assertNull(typedAmount("14,", 0, ','))
        assertNull(typedAmount("1234567890", 2, ','))
    }

    @Test
    fun theIssuesSayWhatIsMissing() {
        assertEquals(listOf(ExpenseIssue.AmountEmpty, ExpenseIssue.CategoryEmpty), empty.issues(2))
        assertEquals(listOf(ExpenseIssue.AmountEmpty), full.copy(amount = "0,00").issues(2))
        assertEquals(listOf(ExpenseIssue.AmountTooPrecise), full.copy(currency = "JPY").issues(0))
        assertNull(empty.toExpense("x", 2))
        assertNull(full.toExpense("x", 0))
        assertEquals(Expense("x", Money(1450, "EUR"), ExpenseCategory.Food, "Pizza"), full.toExpense("x", 2))
    }

    @Test
    fun onlyRealChangesAreLostWhenLeaving() {
        assertFalse(empty.copy(description = "  ").differsFrom(empty))
        assertTrue(empty.copy(amount = "1").differsFrom(empty))
        assertTrue(full.copy(date = LocalDate(2027, 4, 4)).differsFrom(full))
    }

    @Test
    fun anEditedExpenseKeepsItsPlaceUnlessTheDayChanges() {
        val next = LocalDate(2027, 4, 4)
        val store = MemoryTripStore(listOf(Trip("a", "Itália", emptyList(), day, next, "EUR")))
        val expenses = listOf("x", "y", "z").map { Expense(it, Money(100, "EUR"), ExpenseCategory.Food) }
        expenses.forEach { store.addExpense("a", day, it) }
        fun ids() = store.days.value.getValue("a").associate { it.date to it.expenses.map(Expense::id) }

        store.updateExpense("a", day, expenses[1].copy(description = "Café"))
        assertEquals(mapOf(day to listOf("x", "y", "z")), ids())
        assertEquals("Café", store.days.value.getValue("a").single().expenses[1].description)
        store.updateExpense("a", next, expenses[0])
        assertEquals(mapOf(day to listOf("y", "z"), next to listOf("x")), ids())
        store.updateExpense("a", day, Expense("?", Money(1, "EUR"), ExpenseCategory.Food))
        assertEquals(mapOf(day to listOf("y", "z"), next to listOf("x")), ids())
    }
}
