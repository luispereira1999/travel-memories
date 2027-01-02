/**
 * Testes das contas das despesas: totais por moeda e por grupo, média por dia e ordem da lista.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ExpenseTest {
    private val start = LocalDate(2027, 4, 3)
    private val second = LocalDate(2027, 4, 4)
    private val end = LocalDate(2027, 4, 6)
    private val trip = Trip("a", "Itália", emptyList(), start, end, "EUR")

    private fun expense(units: Long, currency: String = "EUR", category: ExpenseCategory = ExpenseCategory.Food) =
        Expense("$units $currency", Money(units, currency), category)

    private fun summary(today: LocalDate, vararg days: TripDay) = expensesSummary(trip, days.toList(), today)

    @Test
    fun totalsKeepCurrenciesApartWithTheTripOneFirst() {
        val expenses = listOf(expense(500, "GBP"), expense(1450), expense(900, "JPY"), expense(3200))
        assertEquals(listOf(Money(4650, "EUR"), Money(500, "GBP"), Money(900, "JPY")), totals(expenses, "EUR"))
        assertEquals(emptyList(), totals(emptyList(), "EUR"))
    }

    @Test
    fun withoutExpensesThereIsNoSummary() {
        assertNull(summary(second, TripDay(start, text = "Sol")))
    }

    @Test
    fun groupsFollowTheBarOrderAndKeepCurrenciesApart() {
        val day = TripDay(
            date = start,
            expenses = listOf(
                expense(100, category = ExpenseCategory.Gifts),
                expense(200, category = ExpenseCategory.Sport),
                expense(300, "GBP", ExpenseCategory.Art),
                expense(400, category = ExpenseCategory.Art),
                expense(500, "GBP", ExpenseCategory.Accommodation),
            ),
        )
        val summary = checkNotNull(summary(start, day))
        assertEquals(Money(700, "EUR"), summary.total)
        assertEquals(listOf(Money(800, "GBP")), summary.others)
        assertEquals(
            listOf(
                GroupTotal(ExpenseGroup.Accommodation, listOf(Money(500, "GBP"))),
                GroupTotal(ExpenseGroup.Activities, listOf(Money(600, "EUR"), Money(300, "GBP"))),
                GroupTotal(ExpenseGroup.Other, listOf(Money(100, "EUR"))),
            ),
            summary.groups,
        )
    }

    @Test
    fun theTotalUsesAnotherCurrencyWhenTheTripOneHasNothing() {
        val summary = checkNotNull(summary(start, TripDay(start, expenses = listOf(expense(900, "JPY")))))
        assertEquals(Money(900, "JPY"), summary.total)
        assertEquals(emptyList(), summary.others)
    }

    @Test
    fun theAverageIgnoresDaysThatHaveNotArrived() {
        val days = arrayOf(TripDay(start, expenses = listOf(expense(1001))), TripDay(end, expenses = listOf(expense(9000))))
        assertEquals(Money(10001, "EUR"), summary(second, *days)?.total)
        // 10,01 € em dois dias arredonda para cima.
        assertEquals(Money(501, "EUR"), summary(second, *days)?.average)
        // Depois da viagem contam os quatro dias dela, e não os que passaram entretanto.
        assertEquals(Money(2500, "EUR"), summary(LocalDate(2027, 5, 1), *days)?.average)
    }

    @Test
    fun thereIsNoAverageWhenItSaysNothingNew() {
        val first = TripDay(start, expenses = listOf(expense(1000)))
        assertNull(summary(LocalDate(2027, 4, 1), first)?.average)
        assertNull(summary(start, first)?.average)
        assertNull(summary(second, TripDay(end, expenses = listOf(expense(9000))))?.average)
    }

    @Test
    fun theListGoesFromTheNewestToTheOldest() {
        val days = listOf(
            TripDay(start, expenses = listOf(expense(1), expense(2))),
            TripDay(end, expenses = listOf(expense(3))),
            TripDay(second, text = "Sol"),
        )
        assertEquals(listOf("3 EUR", "2 EUR", "1 EUR"), expensesByDay(days).flatMap { it.expenses }.map { it.id })
        assertEquals(listOf(end, start), expensesByDay(days).map { it.date })
    }
}
