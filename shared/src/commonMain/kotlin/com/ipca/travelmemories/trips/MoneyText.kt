/**
 * Escreve um valor com a moeda, à maneira da língua da app, e diz as casas decimais de cada uma.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

/** "46,50 €" em português, "€46.50" em inglês. */
internal expect fun moneyText(money: Money): String

/** 2 no euro, 0 no iene. */
internal expect fun currencyDecimals(code: String): Int

/** A vírgula em português, o ponto em inglês. */
internal expect fun decimalSeparator(): Char
