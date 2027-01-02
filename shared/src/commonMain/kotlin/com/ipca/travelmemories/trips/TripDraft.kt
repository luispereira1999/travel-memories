/**
 * Regras do formulário de "Nova viagem" e "Editar viagem". As mensagens estão no docs/design.md.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import com.ipca.travelmemories.photos.Photo
import kotlinx.datetime.LocalDate

enum class TripIssue { DestinationEmpty, DatesEmpty }

/** O que está preenchido no formulário. */
data class TripDraft(
    val destination: String = "",
    val cities: List<String> = emptyList(),
    /** Cidade escrita no campo, mas ainda por juntar. */
    val pendingCity: String = "",
    val start: LocalDate? = null,
    val end: LocalDate? = null,
    /** Só quando a pessoa escolheu uma moeda diferente da sugerida. */
    val chosenCurrency: String? = null,
    val cover: Photo? = null,
) {
    /** De cima para baixo, como no ecrã. */
    val issues: List<TripIssue>
        get() = buildList {
            if (destination.isBlank()) add(TripIssue.DestinationEmpty)
            if (start == null || end == null) add(TripIssue.DatesEmpty)
        }

    /** Sem nada preenchido, sai-se do ecrã sem perguntar. */
    val isUntouched: Boolean
        get() = destination.isBlank() && cities.isEmpty() && pendingCity.isBlank() &&
            start == null && end == null && chosenCurrency == null && cover == null

    /** Se guardar mudava alguma coisa na viagem que se está a editar. */
    fun changes(trip: Trip): Boolean = toTrip(trip.id, trip.currency) != trip

    /** A viagem pronta a guardar, ou nada se faltar alguma coisa. */
    fun toTrip(id: String, suggestedCurrency: String): Trip? {
        if (issues.isNotEmpty() || start == null || end == null) return null
        return Trip(
            id = id,
            destination = destination.trim(),
            // Quem escreveu uma cidade e carregou logo em "Criar viagem" quer a cidade na viagem.
            cities = cities.withCity(pendingCity),
            start = start,
            end = end,
            currency = chosenCurrency ?: suggestedCurrency,
            cover = cover,
        )
    }
}

/** Junta uma cidade. Ignora as vazias e as repetidas, mesmo com outros acentos ou maiúsculas. */
fun List<String>.withCity(city: String): List<String> {
    val name = city.trim()
    if (name.isEmpty() || any { it.searchKey() == name.searchKey() }) return this
    return this + name
}
