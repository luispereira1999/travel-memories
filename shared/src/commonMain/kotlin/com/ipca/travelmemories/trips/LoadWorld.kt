/**
 * Pede ao sistema os países e as moedas.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.trips

/**
 * Lê os países e as moedas na língua da app. São uns centos de nomes: chamar fora do fio do ecrã.
 */
internal expect fun loadWorld(): World

internal const val FALLBACK_CURRENCY = "EUR"

/** O sistema dá alguns nomes em minúsculas ("iene japonês"), e na app começam uma linha. */
internal fun String.startingUpper(): String = replaceFirstChar { it.uppercase() }
