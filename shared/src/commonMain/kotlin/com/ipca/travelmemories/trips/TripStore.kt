/**
 * Onde se guardam as viagens. Por agora só em memória: perdem-se ao fechar a app.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import com.ipca.travelmemories.photos.Photo
import com.ipca.travelmemories.photos.PhotoStore
import com.ipca.travelmemories.photos.byTime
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

    /** Junta as fotos aos dias que a viagem já tem, por ordem de hora. */
    fun addPhotos(tripId: String, photos: Map<LocalDate, List<Photo>>)

    /** Muda a legenda de uma foto, pelo nome do ficheiro. */
    fun setCaption(tripId: String, fileName: String, caption: String)

    /** Passa uma foto para outro dia, onde fica pela hora dela. */
    fun movePhoto(tripId: String, fileName: String, date: LocalDate)

    /** Tira a foto da viagem e diz onde estava. O ficheiro fica, para dar para anular: ver o "PhotoRemoval". */
    fun removePhoto(tripId: String, fileName: String): RemovedPhoto?

    /** Põe a foto outra vez onde estava. Devolve falso se a viagem já não existir. */
    fun putBack(removed: RemovedPhoto): Boolean

    /** Tira a viagem e os dias dela. Os ficheiros das fotos ficam: ver [deleteTrip]. */
    fun remove(tripId: String)
}

/** Uma foto tirada da viagem e o lugar que tinha. */
data class RemovedPhoto(
    val tripId: String,
    val date: LocalDate,
    val photo: Photo,
    /** Posição no dia. Uma foto sem hora não teria outra maneira de voltar ao mesmo lugar. */
    val index: Int,
)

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

    override fun addPhotos(tripId: String, photos: Map<LocalDate, List<Photo>>) = updateDays(tripId) { days ->
        photos.entries.fold(days) { all, (date, added) -> all.withDay(date) { (it + added).byTime() } }
    }

    override fun setCaption(tripId: String, fileName: String, caption: String) = updateDays(tripId) { days ->
        days.map { day ->
            day.copy(photos = day.photos.map { if (it.fileName == fileName) it.copy(caption = caption.trim()) else it })
        }
    }

    override fun movePhoto(tripId: String, fileName: String, date: LocalDate) = updateDays(tripId) { days ->
        val from = days.firstOrNull { day -> day.photos.any { it.fileName == fileName } }
        if (from == null || from.date == date) return@updateDays days
        val photo = from.photos.first { it.fileName == fileName }
        days.without(fileName).withDay(date) { (it + photo).byTime() }
    }

    override fun removePhoto(tripId: String, fileName: String): RemovedPhoto? {
        val day = savedDays.value[tripId].orEmpty().firstOrNull { day -> day.photos.any { it.fileName == fileName } } ?: return null
        val index = day.photos.indexOfFirst { it.fileName == fileName }
        updateDays(tripId) { it.without(fileName) }
        return RemovedPhoto(tripId, day.date, day.photos[index], index)
    }

    override fun putBack(removed: RemovedPhoto): Boolean {
        if (savedTrips.value.none { it.id == removed.tripId }) return false
        updateDays(removed.tripId) { days ->
            days.withDay(removed.date) { photos ->
                // Entretanto podem ter entrado outras, e por isso ordena-se outra vez.
                val at = removed.index.coerceAtMost(photos.size)
                (photos.take(at) + removed.photo + photos.drop(at)).byTime()
            }
        }
        return true
    }

    private fun updateDays(tripId: String, change: (List<TripDay>) -> List<TripDay>) =
        savedDays.update { all -> all + (tripId to change(all[tripId].orEmpty())) }

    override fun remove(tripId: String) {
        savedTrips.update { trips -> trips.filterNot { it.id == tripId } }
        savedDays.update { it - tripId }
    }
}

/** Um dia que fica sem nada deixa de se guardar. */
private fun List<TripDay>.without(fileName: String): List<TripDay> =
    map { day -> day.copy(photos = day.photos.filterNot { it.fileName == fileName }) }.filterNot { it.isEmpty }

/** Muda as fotos de um dia, que se cria se ainda não existir. */
private fun List<TripDay>.withDay(date: LocalDate, change: (List<Photo>) -> List<Photo>): List<TripDay> {
    val day = firstOrNull { it.date == date } ?: TripDay(date)
    return filterNot { it.date == date } + day.copy(photos = change(day.photos))
}
