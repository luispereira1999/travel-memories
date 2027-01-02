/**
 * Testes dos valores escritos com a moeda, que no Android dependem do sistema.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class MoneyTextTest {
    private val original = Locale.getDefault()

    @BeforeTest
    fun inEnglish() = Locale.setDefault(Locale.UK)

    @AfterTest
    fun restore() = Locale.setDefault(original)

    @Test
    fun eachCurrencyHasItsOwnDecimals() {
        assertEquals("€46.50", moneyText(Money(4650, "EUR")))
        assertEquals("4650", moneyText(Money(4650, "JPY")).filter(Char::isDigit))
    }
}
