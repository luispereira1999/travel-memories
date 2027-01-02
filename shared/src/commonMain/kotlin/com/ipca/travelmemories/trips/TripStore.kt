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

    /**
     * Muda uma viagem, pelo "id". O que estava em dias que ficam fora das datas novas passa para outros: ver
     * [movedDays]. O ficheiro da capa antiga fica: ver [updateTrip].
     */
    fun update(trip: Trip)

    /** Os dias que têm um rascunho do diário. */
    fun draftDays(tripId: String): Set<LocalDate>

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

    /**
     * Guarda o texto do diário que se abriu no dia [from]. Se passou para outro dia que já tem texto, fica
     * por baixo dele. O rascunho deixa de ser preciso.
     */
    fun saveText(tripId: String, from: LocalDate, to: LocalDate, text: String)

    /** Tira o texto de um dia, com o rascunho dele, e devolve-os, para dar para anular. */
    fun removeText(tripId: String, date: LocalDate): RemovedText?

    /** O que ficou por guardar no texto de um dia. */
    fun textDraft(tripId: String, day: LocalDate): TextDraft?

    /** Nulo apaga o rascunho. */
    fun keepTextDraft(tripId: String, day: LocalDate, draft: TextDraft?)

    /** Põe outra vez onde estava o que se removeu. Devolve falso se a viagem já não existir. */
    fun putBack(removed: Removed): Boolean

    /** Tira a viagem e os dias dela. Os ficheiros das fotos ficam: ver [deleteTrip]. */
    fun remove(tripId: String)

    /** Tira todas as viagens, com os dias e os rascunhos. Os ficheiros das fotos ficam: ver [deleteEverything]. */
    fun clear()
}

/** O que se tirou de um dia. */
sealed interface Removed {
    val tripId: String
    val date: LocalDate
}

data class RemovedPhoto(
    override val tripId: String,
    override val date: LocalDate,
    val photo: Photo,
    /** Posição no dia. Sem hora, a foto não teria outra maneira de voltar ao mesmo lugar. */
    val index: Int,
) : Removed

data class RemovedExpense(
    override val tripId: String,
    override val date: LocalDate,
    val expense: Expense,
    /** Posição no dia. */
    val index: Int,
) : Removed

data class RemovedText(
    override val tripId: String,
    override val date: LocalDate,
    val text: String,
    val draft: TextDraft?,
) : Removed

/** Apaga a viagem com tudo o que é dela, para não ficarem fotos esquecidas no telemóvel. */
fun deleteTrip(tripId: String, store: TripStore, photos: PhotoStore) {
    val trip = store.trips.value.firstOrNull { it.id == tripId } ?: return
    val copies = tripPhotos(trip, store.days.value[tripId].orEmpty())
    store.remove(tripId)
    copies.forEach(photos::delete)
}

/** Apaga deste telemóvel tudo o que é da conta. As fotos da galeria não se mexem. */
fun deleteEverything(store: TripStore, photos: PhotoStore) {
    store.clear()
    photos.deleteAll()
}

/** Guarda as alterações a uma viagem e só depois apaga a capa que saiu, para nunca ficar uma viagem sem o ficheiro dela. */
fun updateTrip(trip: Trip, store: TripStore, photos: PhotoStore) {
    val before = store.trips.value.firstOrNull { it.id == trip.id } ?: return
    store.update(trip)
    before.cover?.takeIf { it.fileName != trip.cover?.fileName }?.let(photos::delete)
}

/** Provisório: sai quando houver Firestore. */
class MemoryTripStore(
    trips: List<Trip> = emptyList(),
    days: Map<String, List<TripDay>> = emptyMap(),
) : TripStore {
    private val savedTrips = MutableStateFlow(trips)
    private val savedDays = MutableStateFlow(days)
    private val drafts = mutableMapOf<Pair<String, LocalDate>, TextDraft>()
    override val trips = savedTrips.asStateFlow()
    override val days = savedDays.asStateFlow()

    override fun add(trip: Trip) = savedTrips.update { it + trip }

    override fun update(trip: Trip) {
        val before = savedTrips.value.firstOrNull { it.id == trip.id } ?: return
        moveDrafts(before, trip)
        updateDays(trip.id) { movedDays(it, before, trip) }
        savedTrips.update { all -> all.map { if (it.id == trip.id) trip else it } }
    }

    override fun draftDays(tripId: String): Set<LocalDate> = drafts.keys.filter { it.first == tripId }.map { it.second }.toSet()

    /**
     * Um rascunho substitui o texto do dia ao guardar. Por isso, quando dois dias se juntam, leva também o texto
     * guardado do outro: sem isso, guardá-lo apagava-o.
     */
    private fun moveDrafts(from: Trip, to: Trip) {
        val written = savedDays.value[from.id].orEmpty().filter { it.text.isNotBlank() }.map { it.date }
        (draftDays(from.id) + written)
            // O texto do dia que fica vem primeiro, como em "movedDays".
            .sortedWith(compareBy({ it !in to.start..to.end }, { it }))
            .groupBy { movedDay(it, from, to) }
            .forEach { (target, dates) ->
                val kept = dates.associateWith { drafts.remove(from.id to it) }
                val first = kept.values.firstNotNullOfOrNull { it } ?: return@forEach
                drafts[from.id to target] = TextDraft(
                    text = dates.map { kept[it]?.text ?: textOf(from.id, it) }.reduce(::joinTexts),
                    date = if (dates.size > 1) target else movedDay(first.date, from, to),
                )
            }
    }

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

    override fun saveText(tripId: String, from: LocalDate, to: LocalDate, text: String) {
        drafts -= tripId to from
        if (from == to) {
            updateDays(tripId) { days -> days.withText(to) { text.trim() } }
            return
        }
        updateDays(tripId) { days -> days.withText(from) { "" }.withText(to) { joinTexts(it, text) } }
        // O rascunho que houver no outro dia substitui o texto dele ao guardar: sem isto, apagava o que chegou.
        drafts[tripId to to]?.let { drafts[tripId to to] = it.copy(text = joinTexts(it.text, text)) }
    }

    override fun removeText(tripId: String, date: LocalDate): RemovedText? {
        val text = textOf(tripId, date)
        if (text.isBlank()) return null
        updateDays(tripId) { days -> days.withText(date) { "" } }
        return RemovedText(tripId, date, text, drafts.remove(tripId to date))
    }

    override fun textDraft(tripId: String, day: LocalDate): TextDraft? = drafts[tripId to day]

    override fun keepTextDraft(tripId: String, day: LocalDate, draft: TextDraft?) {
        if (draft == null) drafts -= tripId to day else drafts[tripId to day] = draft
    }

    private fun textOf(tripId: String, date: LocalDate) =
        savedDays.value[tripId].orEmpty().firstOrNull { it.date == date }?.text.orEmpty()

    /** Entretanto pode ter-se escrito outro texto nesse dia, guardado ou não, e por isso juntam-se. */
    private fun putTextBack(removed: RemovedText) {
        val key = removed.tripId to removed.date
        val written = textOf(removed.tripId, removed.date)
        val draft = drafts[key]
        updateDays(removed.tripId) { days -> days.withText(removed.date) { joinTexts(removed.text, it) } }
        if (draft == null && removed.draft == null) return
        drafts[key] = TextDraft(
            text = joinTexts(removed.draft?.text ?: removed.text, draft?.text ?: written),
            date = draft?.date ?: removed.draft?.date ?: removed.date,
        )
    }

    override fun putBack(removed: Removed): Boolean {
        if (savedTrips.value.none { it.id == removed.tripId }) return false
        when (removed) {
            // Entretanto podem ter entrado outras, e por isso ordena-se outra vez.
            is RemovedPhoto -> updateDays(removed.tripId) { days ->
                days.withPhotos(removed.date) { it.insert(removed.index, removed.photo).byTime() }
            }
            is RemovedExpense -> updateDays(removed.tripId) { days ->
                days.withExpenses(removed.date) { it.insert(removed.index, removed.expense) }
            }
            is RemovedText -> putTextBack(removed)
        }
        return true
    }

    private fun updateDays(tripId: String, change: (List<TripDay>) -> List<TripDay>) =
        savedDays.update { all -> all + (tripId to change(all[tripId].orEmpty())) }

    override fun remove(tripId: String) {
        savedTrips.update { trips -> trips.filterNot { it.id == tripId } }
        savedDays.update { it - tripId }
        drafts.keys.removeAll { it.first == tripId }
    }

    override fun clear() {
        savedTrips.value = emptyList()
        savedDays.value = emptyMap()
        drafts.clear()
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

private fun List<TripDay>.withText(date: LocalDate, change: (String) -> String): List<TripDay> =
    withDay(date) { it.copy(text = change(it.text)) }.filterNot { it.isEmpty }

private fun <T> List<T>.insert(index: Int, item: T): List<T> {
    val at = index.coerceAtMost(size)
    return take(at) + item + drop(at)
}
