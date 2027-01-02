/**
 * Escreve um valor com a moeda no Android.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency

internal actual fun moneyText(money: Money): String {
    val currency = Currency.getInstance(money.currency)
    val decimals = currency.defaultFractionDigits.coerceAtLeast(0)
    return NumberFormat.getCurrencyInstance().apply {
        this.currency = currency
        // Ao mudar a moeda, as casas decimais continuam a ser as da língua: o iene ficava com cêntimos.
        minimumFractionDigits = decimals
        maximumFractionDigits = decimals
    }.format(BigDecimal.valueOf(money.units, decimals))
}
