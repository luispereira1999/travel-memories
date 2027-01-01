/**
 * Uma viagem e o lugar dela na lista: a decorrer, próxima ou anterior.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.trips

import com.ipca.travelmemories.photos.Photo
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

data class Trip(
    val id: String,
    val destination: String,
    val cities: List<String>,
    val start: LocalDate,
    val end: LocalDate,
    /** Código da moeda, por exemplo "EUR". */
    val currency: String,
    /** Foto de capa. Sem ela, a capa é o gradiente. */
    val cover: Photo? = null,
) {
    /** Dias da viagem, a contar com o primeiro e o último. */
    val days: Int get() = tripDays(start, end)
}

fun tripDays(start: LocalDate, end: LocalDate): Int = start.daysUntil(end) + 1

/** As viagens arrumadas para o ecrã "As tuas viagens". */
data class TripsOverview(
    /** A que está a decorrer. Sem nenhuma a decorrer, a próxima. */
    val highlight: Trip?,
    /** As outras que ainda não acabaram, da mais perto para a mais longe. */
    val upcoming: List<Trip>,
    /** As que já acabaram, da mais recente para a mais antiga. */
    val past: List<Trip>,
)

fun tripsOverview(trips: List<Trip>, today: LocalDate): TripsOverview {
    val (past, current) = trips.partition { it.end < today }
    val ordered = current.sortedWith(compareBy({ it.start }, { it.end }))
    // Com duas a decorrer, a que começou há menos tempo é a que a pessoa está a viver agora.
    val highlight = ordered.lastOrNull { it.start <= today } ?: ordered.firstOrNull()
    return TripsOverview(
        highlight = highlight,
        upcoming = ordered - listOfNotNull(highlight).toSet(),
        past = past.sortedWith(compareByDescending<Trip> { it.end }.thenByDescending { it.start }),
    )
}
