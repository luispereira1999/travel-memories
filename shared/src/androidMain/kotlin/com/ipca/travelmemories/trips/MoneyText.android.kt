/**
 * Escreve um valor com a moeda no Android.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Currency

internal actual fun moneyText(money: Money): String {
    val currency = Currency.getInstance(money.currency)
    val decimals = currencyDecimals(money.currency)
    return NumberFormat.getCurrencyInstance().apply {
        this.currency = currency
        // Ao mudar a moeda, as casas decimais continuam a ser as da língua: o iene ficava com cêntimos.
        minimumFractionDigits = decimals
        maximumFractionDigits = decimals
    }.format(BigDecimal.valueOf(money.units, decimals))
}

internal actual fun currencyDecimals(code: String): Int = Currency.getInstance(code).defaultFractionDigits.coerceAtLeast(0)

internal actual fun decimalSeparator(): Char = DecimalFormatSymbols.getInstance().decimalSeparator
