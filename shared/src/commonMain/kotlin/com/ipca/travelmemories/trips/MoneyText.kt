/**
 * Escreve um valor com a moeda, à maneira da língua da app.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

/** "46,50 €" em português, "€46.50" em inglês. */
internal expect fun moneyText(money: Money): String
