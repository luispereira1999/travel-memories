/**
 * Países e moedas: reconhecer o destino, sugerir a moeda e procurar na lista.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import kotlinx.datetime.LocalDate

class Country(
    /** Código de duas letras, por exemplo "JP". */
    val code: String,
    /** O nome na língua da app e em inglês, porque há quem escreva assim. */
    val names: List<String>,
    /** Código da moeda. Falta em sítios sem moeda própria, como a Antártida. */
    val currency: String?,
)

class CurrencyOption(val code: String, val name: String)

/** O que o sistema sabe de países e moedas, na língua da app. */
class World(
    private val countries: List<Country>,
    private val currencies: List<CurrencyOption>,
    /** Moeda da região do telemóvel. */
    val phoneCurrency: String,
) {
    private val countryByName = buildMap {
        countries.forEach { country -> country.names.forEach { put(it.searchKey(), country) } }
        // Nomes que toda a gente usa e que não são o nome oficial do país.
        OTHER_NAMES.forEach { (name, code) ->
            countries.firstOrNull { it.code == code }?.let { put(name, it) }
        }
    }

    fun countryNamed(text: String): Country? = countryByName[text.searchKey()]

    fun currencyName(code: String): String = currencies.firstOrNull { it.code == code }?.name ?: code

    /**
     * As moedas para escolher: primeiro a sugerida, depois a do telemóvel, as mais usadas em viagem e as
     * outras por ordem alfabética. Procura-se pelo nome, pelo código ou por um país que a use.
     */
    fun currencies(suggested: String, query: String = ""): List<CurrencyOption> {
        val first = (listOf(suggested, phoneCurrency) + COMMON_CURRENCIES).distinct()
        val ordered = currencies.sortedWith(
            compareBy({ first.indexOf(it.code).takeIf { place -> place >= 0 } ?: first.size }, { it.name.searchKey() }),
        )
        val key = query.searchKey()
        if (key.isEmpty()) return ordered
        val ofCountries = countryByName.filterKeys { key in it }.values.mapNotNull { it.currency }.toSet()
        return ordered.filter { key in it.name.searchKey() || key in it.code.lowercase() || it.code in ofCountries }
    }
}

private val COMMON_CURRENCIES = listOf("EUR", "USD", "GBP", "BRL", "CHF", "JPY", "NOK", "PLN")

private val OTHER_NAMES = mapOf(
    "eua" to "US",
    "usa" to "US",
    "america" to "US",
    "inglaterra" to "GB",
    "england" to "GB",
    "escocia" to "GB",
    "scotland" to "GB",
    "pais de gales" to "GB",
    "wales" to "GB",
    "holanda" to "NL",
    "holland" to "NL",
    "republica checa" to "CZ",
    "czech republic" to "CZ",
    "turquia" to "TR",
    "turkey" to "TR",
)

/**
 * Em quantos países já se esteve. Só contam as viagens que começaram e os destinos que são um país: de "Açores" ou
 * "Roma", a app não sabe qual é.
 */
fun countriesVisited(trips: List<Trip>, world: World, today: LocalDate): Int =
    trips.filter { it.start <= today }.mapNotNull { world.countryNamed(it.destination)?.code }.distinct().size

/** Sinal da moeda, para o desenho ao lado do nome. As que não estão aqui mostram o código. */
fun currencySign(code: String): String = CURRENCY_SIGNS[code] ?: code

private val CURRENCY_SIGNS = mapOf(
    "EUR" to "€", "USD" to "$", "GBP" to "£", "JPY" to "¥", "CNY" to "¥", "BRL" to "R$", "CHF" to "Fr",
    "NOK" to "kr", "SEK" to "kr", "DKK" to "kr", "ISK" to "kr", "PLN" to "zł", "CZK" to "Kč", "HUF" to "Ft",
    "CAD" to "$", "AUD" to "$", "NZD" to "$", "MXN" to "$", "ARS" to "$", "CLP" to "$", "COP" to "$",
    "INR" to "₹", "KRW" to "₩", "TRY" to "₺", "UAH" to "₴", "ILS" to "₪", "VND" to "₫", "PHP" to "₱",
)

/** Texto pronto a comparar: minúsculas, sem acentos e sem espaços a mais. */
internal fun String.searchKey(): String = buildString {
    for (char in this@searchKey.trim().lowercase()) {
        when {
            char.isWhitespace() || char == '-' -> if (lastOrNull() != ' ') append(' ')
            else -> append(WITHOUT_ACCENT[char] ?: char)
        }
    }
}

private val WITHOUT_ACCENT: Map<Char, Char> = buildMap {
    fun letters(accented: String, plain: Char) = accented.forEach { put(it, plain) }
    letters("áàâãäåā", 'a')
    letters("éèêëē", 'e')
    letters("íìîïī", 'i')
    letters("óòôõöøō", 'o')
    letters("úùûüū", 'u')
    letters("ç", 'c')
    letters("ñ", 'n')
    letters("’", '\'')
}
