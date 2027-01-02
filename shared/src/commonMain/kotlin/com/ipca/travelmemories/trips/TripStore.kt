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

    /** Tira a foto da viagem e diz onde estava. O ficheiro fica, para dar para anular: ver o "Removal". */
    fun removePhoto(tripId: String, fileName: String): RemovedPhoto?

    /** Junta uma despesa no fim do dia. */
    fun addExpense(tripId: String, date: LocalDate, expense: Expense)

    /** Muda uma despesa, pelo "id". Fica no lugar que tinha ou, se mudou de dia, no fim do novo. */
    fun updateExpense(tripId: String, date: LocalDate, expense: Expense)

    /** Tira a despesa da viagem e diz onde estava, para dar para anular. */
    fun removeExpense(tripId: String, expenseId: String): RemovedExpense?

    /** Põe outra vez onde estava o que se removeu. Devolve falso se a viagem já não existir. */
    fun putBack(removed: Removed): Boolean

    /** Tira a viagem e os dias dela. Os ficheiros das fotos ficam: ver [deleteTrip]. */
    fun remove(tripId: String)
}

/** O que se tirou de um dia e o lugar que tinha. */
sealed interface Removed {
    val tripId: String
    val date: LocalDate

    /** Posição no dia. Uma despesa ou uma foto sem hora não teriam outra maneira de voltar ao mesmo lugar. */
    val index: Int
}

data class RemovedPhoto(
    override val tripId: String,
    override val date: LocalDate,
    val photo: Photo,
    override val index: Int,
) : Removed

data class RemovedExpense(
    override val tripId: String,
    override val date: LocalDate,
    val expense: Expense,
    override val index: Int,
) : Removed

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
        photos.entries.fold(days) { all, (date, added) -> all.withPhotos(date) { (it + added).byTime() } }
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
        days.without(fileName).withPhotos(date) { (it + photo).byTime() }
    }

    override fun removePhoto(tripId: String, fileName: String): RemovedPhoto? {
        val day = savedDays.value[tripId].orEmpty().firstOrNull { day -> day.photos.any { it.fileName == fileName } } ?: return null
        val index = day.photos.indexOfFirst { it.fileName == fileName }
        updateDays(tripId) { it.without(fileName) }
        return RemovedPhoto(tripId, day.date, day.photos[index], index)
    }

    override fun addExpense(tripId: String, date: LocalDate, expense: Expense) = updateDays(tripId) { days ->
        days.withExpenses(date) { it + expense }
    }

    override fun updateExpense(tripId: String, date: LocalDate, expense: Expense) = updateDays(tripId) { days ->
        val from = days.firstOrNull { day -> day.expenses.any { it.id == expense.id } }
        when (from?.date) {
            null -> days
            date -> days.withExpenses(date) { all -> all.map { if (it.id == expense.id) expense else it } }
            else -> days.withoutExpense(expense.id).withExpenses(date) { it + expense }
        }
    }

    override fun removeExpense(tripId: String, expenseId: String): RemovedExpense? {
        val day = savedDays.value[tripId].orEmpty().firstOrNull { day -> day.expenses.any { it.id == expenseId } } ?: return null
        val index = day.expenses.indexOfFirst { it.id == expenseId }
        updateDays(tripId) { it.withoutExpense(expenseId) }
        return RemovedExpense(tripId, day.date, day.expenses[index], index)
    }

    override fun putBack(removed: Removed): Boolean {
        if (savedTrips.value.none { it.id == removed.tripId }) return false
        updateDays(removed.tripId) { days ->
            when (removed) {
                // Entretanto podem ter entrado outras, e por isso ordena-se outra vez.
                is RemovedPhoto -> days.withPhotos(removed.date) { it.insert(removed.index, removed.photo).byTime() }
                is RemovedExpense -> days.withExpenses(removed.date) { it.insert(removed.index, removed.expense) }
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

private fun List<TripDay>.withoutExpense(id: String): List<TripDay> =
    map { day -> day.copy(expenses = day.expenses.filterNot { it.id == id }) }.filterNot { it.isEmpty }

private fun List<TripDay>.withPhotos(date: LocalDate, change: (List<Photo>) -> List<Photo>): List<TripDay> =
    withDay(date) { it.copy(photos = change(it.photos)) }

private fun List<TripDay>.withExpenses(date: LocalDate, change: (List<Expense>) -> List<Expense>): List<TripDay> =
    withDay(date) { it.copy(expenses = change(it.expenses)) }

/** Muda um dia, que se cria se ainda não existir. */
private fun List<TripDay>.withDay(date: LocalDate, change: (TripDay) -> TripDay): List<TripDay> {
    val day = firstOrNull { it.date == date } ?: TripDay(date)
    return filterNot { it.date == date } + change(day)
}

private fun <T> List<T>.insert(index: Int, item: T): List<T> {
    val at = index.coerceAtMost(size)
    return take(at) + item + drop(at)
}
