/**
 * O que se guarda em cada dia de uma viagem: fotos, texto e despesas.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import com.ipca.travelmemories.photos.Photo
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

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
    val expenses: List<Money> = emptyList(),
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

/** Um total por moeda, sem converter. A da viagem vem primeiro e as outras pela ordem em que aparecem. */
fun totals(expenses: List<Money>, tripCurrency: String): List<Money> =
    expenses
        .groupBy { it.currency }
        .map { (currency, amounts) -> Money(amounts.sumOf { it.units }, currency) }
        .sortedByDescending { it.currency == tripCurrency }

/** O dia em que a viagem abre: hoje, se ela estiver a decorrer. Senão, o primeiro. */
fun openingDay(trip: Trip, today: LocalDate): LocalDate =
    if (today in trip.start..trip.end) today else trip.start

/** O que a viagem mostra ao voltar a ela: um dia e, se for o caso, uma foto dele, pelo nome do ficheiro. */
data class TripFocus(val date: LocalDate, val fileName: String? = null)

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
