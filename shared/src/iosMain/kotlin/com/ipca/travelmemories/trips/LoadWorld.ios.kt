/**
 * Lê no iOS os países e as moedas.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.trips

import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleCountryCode
import platform.Foundation.NSLocaleCurrencyCode
import platform.Foundation.ISOCountryCodes
import platform.Foundation.currentLocale
import platform.Foundation.preferredLanguages

internal actual fun loadWorld(): World {
    val language = NSLocale(localeIdentifier = NSLocale.preferredLanguages.firstOrNull() as? String ?: "pt-PT")
    val english = NSLocale(localeIdentifier = "en")
    val countries = NSLocale.ISOCountryCodes.filterIsInstance<String>().map { code ->
        Country(
            code = code,
            names = listOf(language, english)
                .mapNotNull { it.displayNameForKey(NSLocaleCountryCode, value = code) }
                .distinct(),
            currency = NSLocale(localeIdentifier = "_$code").objectForKey(NSLocaleCurrencyCode) as? String,
        )
    }
    val phoneCurrency = NSLocale.currentLocale.objectForKey(NSLocaleCurrencyCode) as? String ?: FALLBACK_CURRENCY
    val codes = (countries.mapNotNull { it.currency } + phoneCurrency).distinct()
    return World(
        countries = countries,
        currencies = codes.map { code ->
            CurrencyOption(code, (language.displayNameForKey(NSLocaleCurrencyCode, value = code) ?: code).startingUpper())
        },
        phoneCurrency = phoneCurrency,
    )
}
