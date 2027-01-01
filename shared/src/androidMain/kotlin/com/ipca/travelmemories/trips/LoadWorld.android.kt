/**
 * Lê no Android os países e as moedas.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.trips

import android.content.res.Resources
import java.util.Currency
import java.util.Locale

internal actual fun loadWorld(): World {
    val language = Locale.getDefault()
    val countries = Locale.getISOCountries().map { code ->
        val region = regionOf(code)
        Country(
            code = code,
            names = listOf(region.getDisplayCountry(language), region.getDisplayCountry(Locale.ENGLISH)).distinct(),
            currency = currencyOf(region),
        )
    }
    val phoneCurrency = phoneCurrency()
    val codes = (countries.mapNotNull { it.currency } + phoneCurrency).distinct()
    return World(
        countries = countries,
        currencies = codes.map { code ->
            CurrencyOption(code, Currency.getInstance(code).getDisplayName(language).startingUpper())
        },
        phoneCurrency = phoneCurrency,
    )
}

private fun regionOf(code: String): Locale = Locale.Builder().setRegion(code).build()

private fun currencyOf(region: Locale): String? =
    // Falha em regiões que o sistema não conhece e vem vazio nas que não têm moeda.
    runCatching { Currency.getInstance(region)?.currencyCode }.getOrNull()

/** Pelas definições do telemóvel, e não da app: escolher a língua da app não diz em que país se vive. */
private fun phoneCurrency(): String {
    val locales = Resources.getSystem().configuration.locales
    return (0 until locales.size()).firstNotNullOfOrNull { index ->
        locales[index].country.takeIf { it.length == 2 }?.let { currencyOf(regionOf(it)) }
    } ?: FALLBACK_CURRENCY
}
