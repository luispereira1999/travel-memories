/**
 * Testes de mudar as datas e a capa de uma viagem: nada do que está nos dias se perde.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import com.ipca.travelmemories.photos.FakePhotoStore
import com.ipca.travelmemories.photos.Photo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class EditTripTest {
    private fun day(day: Int, month: Int = 10) = LocalDate(2026, month, day)
    private fun expense(id: String) = Expense(id, Money(100, "EUR"), ExpenseCategory.Food)

    /** De 10 a 18 de outubro. */
    private val trip = Trip("a", "Itália", emptyList(), day(10), day(18), "EUR", Photo("capa.jpg"))
    private val store = MemoryTripStore(
        trips = listOf(trip),
        days = mapOf(
            "a" to listOf(
                TripDay(day(12), text = "Doze", expenses = listOf(expense("hotel"))),
                TripDay(day(16), text = "Dezasseis", expenses = listOf(expense("x"))),
                TripDay(day(18), listOf(Photo("1.jpg")), "Dezoito", listOf(expense("z"))),
                TripDay(day(17), text = "Dezassete", expenses = listOf(expense("y"))),
            ),
        ),
    )
    private val files = FakePhotoStore().apply { kept += listOf("capa.jpg", "nova.jpg", "1.jpg") }

    private fun days() = store.days.value.getValue("a").associateBy { it.date }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun longerDatesMoveNothing() {
        val before = days()
        store.update(trip.copy(start = day(8), end = day(20)))
        assertEquals(before, days())
    }

    @Test
    fun aShorterTripGathersTheRestInTheNearestDay() {
        store.update(trip.copy(end = day(16)))
        assertEquals(setOf(day(12), day(16)), days().keys)
        val last = days().getValue(day(16))
        assertEquals("Dezasseis\n\nDezassete\n\nDezoito", last.text)
        assertEquals(listOf("x", "y", "z"), last.expenses.map { it.id })
        assertEquals(listOf("1.jpg"), last.photos.map { it.fileName })
    }

    @Test
    fun aPostponedTripKeepsTheDayNumbers() {
        store.update(trip.copy(start = day(1, 12), end = day(8, 12)))
        assertEquals(setOf(day(3, 12), day(7, 12), day(8, 12)), days().keys)
        assertEquals(listOf("hotel"), days().getValue(day(3, 12)).expenses.map { it.id })
        // O nono dia já não existe.
        assertEquals("Dezassete\n\nDezoito", days().getValue(day(8, 12)).text)
    }

    @Test
    fun aPhotoWithoutItsDayGoesToTheDayItWasTaken() {
        store.addPhotos("a", mapOf(day(18) to listOf(Photo("2.jpg", LocalDateTime(2026, 10, 11, 9, 0)))))
        store.update(trip.copy(end = day(16)))
        assertEquals(listOf("2.jpg"), days().getValue(day(11)).photos.map { it.fileName })
    }

    @Test
    fun aDraftFollowsItsDayAndDoesNotEraseTheOtherText() {
        store.keepTextDraft("a", day(18), TextDraft("Dezoito, melhor", day(18)))
        store.update(trip.copy(end = day(16)))
        assertNull(store.textDraft("a", day(18)))
        val expected = "Dezasseis\n\nDezassete\n\nDezoito, melhor"
        assertEquals(TextDraft(expected, day(16)), store.textDraft("a", day(16)))
    }

    @Test
    fun aDraftGoingToADayThatIsGoneChangesTarget() {
        store.keepTextDraft("a", day(14), TextDraft("Novo", day(18)))
        store.update(trip.copy(end = day(16)))
        assertEquals(TextDraft("Novo", day(16)), store.textDraft("a", day(14)))
    }

    @Test
    fun undoFollowsTheNewDates() {
        val removal = Removal(store, files)
        removal.removeExpense("a", "hotel")
        val later = trip.copy(start = day(1, 12), end = day(9, 12))
        updateTrip(later, store, files)
        removal.tripChanged(trip, later)
        removal.undo()
        assertEquals(listOf("hotel"), days().getValue(day(3, 12)).expenses.map { it.id })
    }

    @Test
    fun onlyTheCoverThatLeavesIsDeleted() {
        updateTrip(trip.copy(destination = "Roma"), store, files)
        assertEquals(setOf("capa.jpg", "nova.jpg", "1.jpg"), files.kept)
        updateTrip(trip.copy(cover = Photo("nova.jpg")), store, files)
        assertEquals(setOf("nova.jpg", "1.jpg"), files.kept)
        updateTrip(trip.copy(cover = null), store, files)
        assertEquals(setOf("1.jpg"), files.kept)
    }

    @Test
    fun whatIsLeftOutIsCountedWithDrafts() {
        store.keepTextDraft("a", day(14), TextDraft("Novo", day(14)))
        fun left(end: Int) = contentsLeftOut(trip, trip.copy(end = day(end)), days().values.toList(), store.draftDays("a"))
        assertEquals(TripContents(0, 0, emptyList()), left(18))
        assertEquals(TripContents(1, 2, listOf(Money(200, "EUR"))), left(16))
        assertEquals(4, left(13).diaryDays)
    }
}
