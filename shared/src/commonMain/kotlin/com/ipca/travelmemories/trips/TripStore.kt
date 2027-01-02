/**
 * Onde se guardam as viagens. Por agora só em memória: perdem-se ao fechar a app.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import com.ipca.travelmemories.photos.Photo
import com.ipca.travelmemories.photos.PhotoStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

/** Tudo se guarda logo no telemóvel, com ou sem internet. */
interface TripStore {
    val trips: StateFlow<List<Trip>>

    /** Os dias que têm alguma coisa, pelo "id" da viagem. */
    val days: StateFlow<Map<String, List<TripDay>>>

    fun add(trip: Trip)

    fun addPhotos(tripId: String, date: LocalDate, photos: List<Photo>)

    /** Tira a viagem e os dias dela. Os ficheiros das fotos ficam: ver [deleteTrip]. */
    fun remove(tripId: String)
}

/** Apaga a viagem com tudo o que é dela, para não ficarem fotos esquecidas no telemóvel. */
fun deleteTrip(tripId: String, store: TripStore, photos: PhotoStore) {
    val trip = store.trips.value.firstOrNull { it.id == tripId } ?: return
    val copies = tripPhotos(trip, store.days.value[tripId].orEmpty())
    store.remove(tripId)
    copies.forEach(photos::delete)
}

/** Provisório: sai quando houver Firestore. */
class MemoryTripStore(
    trips: List<Trip> = emptyList(),
    days: Map<String, List<TripDay>> = emptyMap(),
) : TripStore {
    private val savedTrips = MutableStateFlow(trips)
    private val savedDays = MutableStateFlow(days)
    override val trips = savedTrips.asStateFlow()
    override val days = savedDays.asStateFlow()

    override fun add(trip: Trip) = savedTrips.update { it + trip }

    override fun addPhotos(tripId: String, date: LocalDate, photos: List<Photo>) = savedDays.update { all ->
        val (sameDay, others) = all[tripId].orEmpty().partition { it.date == date }
        val day = sameDay.firstOrNull() ?: TripDay(date)
        all + (tripId to others + day.copy(photos = day.photos + photos))
    }

    override fun remove(tripId: String) {
        savedTrips.update { trips -> trips.filterNot { it.id == tripId } }
        savedDays.update { it - tripId }
    }
}
