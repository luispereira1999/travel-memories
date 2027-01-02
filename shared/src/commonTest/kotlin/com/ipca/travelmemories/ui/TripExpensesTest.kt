/**
 * Testes do lugar de uma despesa na lista do separador "Despesas".
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui

import com.ipca.travelmemories.trips.Expense
import com.ipca.travelmemories.trips.ExpenseCategory
import com.ipca.travelmemories.trips.Money
import com.ipca.travelmemories.trips.TripDay
import com.ipca.travelmemories.ui.screens.placeOf
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TripExpensesTest {
    private fun day(number: Int, vararg ids: String) = TripDay(
        date = LocalDate(2027, 4, number),
        expenses = ids.map { Expense(it, Money(100, "EUR"), ExpenseCategory.Food) },
    )

    @Test
    fun thePlaceCountsTheHeaderTheTotalAndTheDayTitles() {
        val days = listOf(day(4, "a", "b"), day(3, "c"))
        assertEquals(3, placeOf(days, "a"))
        assertEquals(4, placeOf(days, "b"))
        assertEquals(6, placeOf(days, "c"))
        assertNull(placeOf(days, "x"))
    }
}
