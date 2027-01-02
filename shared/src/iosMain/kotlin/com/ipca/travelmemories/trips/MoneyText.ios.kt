/**
 * Escreve um valor com a moeda no iOS.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import platform.Foundation.NSDecimalNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle
import kotlin.math.absoluteValue

internal actual fun moneyText(money: Money): String {
    val formatter = formatterOf(money.currency)
    val amount = NSDecimalNumber(
        mantissa = money.units.absoluteValue.toULong(),
        exponent = (-formatter.maximumFractionDigits.toInt()).toShort(),
        isNegative = money.units < 0,
    )
    return formatter.stringFromNumber(amount) ?: "${amount.stringValue} ${money.currency}"
}

private fun formatterOf(code: String) = NSNumberFormatter().apply {
    numberStyle = NSNumberFormatterCurrencyStyle
    currencyCode = code
}

internal actual fun currencyDecimals(code: String): Int = formatterOf(code).maximumFractionDigits.toInt()

internal actual fun decimalSeparator(): Char = NSNumberFormatter().decimalSeparator.firstOrNull() ?: '.'
