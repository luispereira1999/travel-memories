/**
 * O que se guarda em cada dia de uma viagem: fotos, texto e despesas.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import com.ipca.travelmemories.photos.Photo
import com.ipca.travelmemories.photos.byTime
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

/** Um valor numa moeda, na unidade mais pequena dela, para as somas darem sempre certo. */
data class Money(
    /** 4650 são 46,50 € e são também 4650 ienes, que não têm cêntimos. */
    val units: Long,
    val currency: String,
)

data class TripDay(
    val date: LocalDate,
    val photos: List<Photo> = emptyList(),
    /** O texto do diário. Vazio quando não se escreveu nada. */
    val text: String = "",
    val expenses: List<Expense> = emptyList(),
) {
    val isEmpty: Boolean get() = photos.isEmpty() && text.isBlank() && expenses.isEmpty()
}

/** Uma foto e o dia da viagem em que está, que pode não ser o da data dela. */
data class TripPhoto(val photo: Photo, val date: LocalDate) {
    /** Só quando é desse dia: numa foto mudada para outro, a hora já não diz nada. */
    val time: LocalTime? get() = photo.takenAt?.takeIf { it.date == date }?.time
}

/** As fotos da viagem toda, com os dias do mais recente para o mais antigo. */
fun photosInOrder(days: List<TripDay>): List<TripPhoto> =
    days.sortedByDescending { it.date }.flatMap { day -> day.photos.map { TripPhoto(it, day.date) } }

/** O dia em que a viagem abre: hoje, se ela estiver a decorrer. Senão, o primeiro. */
fun openingDay(trip: Trip, today: LocalDate): LocalDate =
    if (today in trip.start..trip.end) today else trip.start

/** O que a viagem mostra ao voltar a ela: um dia e, se for o caso, uma foto dele, pelo nome do ficheiro, uma despesa ou o texto. */
data class TripFocus(
    val date: LocalDate,
    val fileName: String? = null,
    val expenseId: String? = null,
    val isText: Boolean = false,
)

/** O dia a mostrar depois de juntar fotos: o que se via, se recebeu alguma, ou o primeiro que as recebeu. */
fun dayAfterAdding(shown: LocalDate, changed: Set<LocalDate>): LocalDate = if (shown in changed) shown else changed.minOrNull() ?: shown

/** A cidade de um dia. Com várias na viagem, não se sabe em qual se esteve. */
fun cityOfDay(trip: Trip): String? = trip.cities.singleOrNull()

/** O que desaparece ao apagar uma viagem. */
data class TripContents(val photos: Int, val diaryDays: Int, val spent: List<Money>) {
    val isEmpty: Boolean get() = photos == 0 && diaryDays == 0 && spent.isEmpty()
}

fun tripContents(trip: Trip, days: List<TripDay>) = TripContents(
    photos = tripPhotos(trip, days).size,
    diaryDays = days.count { it.text.isNotBlank() },
    spent = totals(days.flatMap { it.expenses }, trip.currency),
)

/** Todas as cópias que a app tem de uma viagem, com a da capa. */
fun tripPhotos(trip: Trip, days: List<TripDay>): List<Photo> = listOfNotNull(trip.cover) + days.flatMap { it.photos }

/** Se as datas novas não têm nenhum dia em comum com as antigas. */
fun isPostponed(from: Trip, to: Trip): Boolean = from.end < to.start || from.start > to.end

/**
 * Para onde vai um dia quando as datas da viagem mudam. Um que continua dentro não se mexe, e um que fica de
 * fora vai para o mais próximo. Numa viagem adiada, sem nenhum dia em comum, cada um mantém o número: o
 * hotel do dia 3 continua no dia 3.
 */
fun movedDay(date: LocalDate, from: Trip, to: Trip): LocalDate {
    if (date in to.start..to.end) return date
    val moved = if (isPostponed(from, to)) to.start.plus(from.start.daysUntil(date), DateTimeUnit.DAY) else date
    return moved.coerceIn(to.start, to.end)
}

/** Uma foto cujo dia fica de fora volta ao dia em que foi tirada, se for um dos novos. */
fun movedPhotoDay(photo: Photo, date: LocalDate, from: Trip, to: Trip): LocalDate =
    if (date in to.start..to.end) date
    else photo.takenAt?.date?.takeIf { it in to.start..to.end } ?: movedDay(date, from, to)

/** Os dias arrumados nas datas novas. Os que se juntam ficam com tudo o que os dois tinham. */
fun movedDays(days: List<TripDay>, from: Trip, to: Trip): List<TripDay> {
    val (inside, outside) = days.partition { it.date in to.start..to.end }
    return outside.sortedBy { it.date }.fold(inside) { all, day ->
        val withRest = all.withDay(movedDay(day.date, from, to)) {
            it.copy(text = joinTexts(it.text, day.text), expenses = it.expenses + day.expenses)
        }
        day.photos.groupBy { movedPhotoDay(it, day.date, from, to) }
            .entries.fold(withRest) { placed, (date, photos) ->
                placed.withDay(date) { it.copy(photos = (it.photos + photos).byTime()) }
            }
    }.filterNot { it.isEmpty }
}

/** O que está em dias que ficam fora das datas novas. Um rascunho conta como texto. A capa não é de nenhum dia. */
fun contentsLeftOut(from: Trip, to: Trip, days: List<TripDay>, draftDays: Set<LocalDate>): TripContents {
    val outside = days.filter { it.date !in to.start..to.end }
    val written = outside.filter { it.text.isNotBlank() }.map { it.date } + draftDays.filter { it !in to.start..to.end }
    return tripContents(from.copy(cover = null), outside).copy(diaryDays = written.toSet().size)
}

/** Muda um dia, que se cria se ainda não existir. */
internal fun List<TripDay>.withDay(date: LocalDate, change: (TripDay) -> TripDay): List<TripDay> {
    val day = firstOrNull { it.date == date } ?: TripDay(date)
    return filterNot { it.date == date } + change(day)
}
