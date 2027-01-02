/**
 * Testes dos dias de uma viagem: onde abre, totais, e apagar sem deixar fotos esquecidas.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import com.ipca.travelmemories.photos.ImportedPhoto
import com.ipca.travelmemories.photos.Photo
import com.ipca.travelmemories.photos.PhotoSource
import com.ipca.travelmemories.photos.PhotoStore
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TripDayTest {
    private val start = LocalDate(2027, 4, 3)
    private val second = LocalDate(2027, 4, 4)
    private val end = LocalDate(2027, 4, 6)
    private val trip = Trip("a", "Itália", listOf("Roma"), start, end, "EUR", cover = Photo("capa.jpg"))

    @Test
    fun opensTodayOnlyWhileTheTripIsUnderWay() {
        assertEquals(second, openingDay(trip, second))
        assertEquals(end, openingDay(trip, end))
        assertEquals(start, openingDay(trip, LocalDate(2027, 4, 2)))
        assertEquals(start, openingDay(trip, LocalDate(2027, 4, 7)))
    }

    @Test
    fun theCityIsKnownOnlyWhenThereIsOne() {
        assertEquals("Roma", cityOfDay(trip))
        assertNull(cityOfDay(trip.copy(cities = listOf("Roma", "Nápoles"))))
        assertNull(cityOfDay(trip.copy(cities = emptyList())))
    }

    @Test
    fun totalsKeepCurrenciesApartWithTheTripOneFirst() {
        val expenses = listOf(Money(500, "GBP"), Money(1450, "EUR"), Money(900, "JPY"), Money(3200, "EUR"))
        assertEquals(listOf(Money(4650, "EUR"), Money(500, "GBP"), Money(900, "JPY")), totals(expenses, "EUR"))
        assertEquals(emptyList(), totals(emptyList(), "EUR"))
    }

    @Test
    fun aDayWithOnlySpacesIsEmpty() {
        assertTrue(TripDay(start, text = "  ").isEmpty)
        assertFalse(TripDay(start, text = "Sol").isEmpty)
        assertFalse(TripDay(start, photos = listOf(Photo("1.jpg"))).isEmpty)
        assertFalse(TripDay(start, expenses = listOf(Money(1, "EUR"))).isEmpty)
    }

    @Test
    fun contentsCountTheCoverAndOnlyWrittenDays() {
        val days = listOf(
            TripDay(start, listOf(Photo("1.jpg"), Photo("2.jpg")), "Sol"),
            TripDay(second, expenses = listOf(Money(100, "EUR"))),
        )
        assertEquals(TripContents(3, 1, listOf(Money(100, "EUR"))), tripContents(trip, days))
        assertTrue(tripContents(trip.copy(cover = null), emptyList()).isEmpty)
    }

    @Test
    fun photosJoinTheOnesAlreadyInTheDay() {
        val store = MemoryTripStore(listOf(trip), mapOf("a" to listOf(TripDay(start, text = "Sol"))))
        store.addPhotos("a", start, listOf(Photo("1.jpg")))
        store.addPhotos("a", start, listOf(Photo("2.jpg")))
        store.addPhotos("a", end, listOf(Photo("3.jpg")))
        val days = store.days.value.getValue("a").associateBy { it.date }
        assertEquals(TripDay(start, listOf(Photo("1.jpg"), Photo("2.jpg")), "Sol"), days[start])
        assertEquals(listOf(Photo("3.jpg")), days[end]?.photos)
    }

    @Test
    fun deletingATripLeavesNothingOfItBehind() {
        val other = trip.copy(id = "b", cover = Photo("outra.jpg"))
        val store = MemoryTripStore(listOf(trip, other))
        store.addPhotos("a", start, listOf(Photo("1.jpg")))
        store.addPhotos("b", start, listOf(Photo("2.jpg")))
        val photos = Files("capa.jpg", "1.jpg", "outra.jpg", "2.jpg")

        deleteTrip("a", store, photos)
        deleteTrip("desconhecida", store, photos)

        assertEquals(listOf(other), store.trips.value)
        assertEquals(setOf("b"), store.days.value.keys)
        assertEquals(setOf("outra.jpg", "2.jpg"), photos.names)
    }

    private class Files(vararg files: String) : PhotoStore {
        val names = files.toMutableSet()
        override suspend fun import(source: PhotoSource): ImportedPhoto? = null
        override fun keep(photo: Photo) = false
        override fun delete(photo: Photo) { names -= photo.fileName }
        override fun deleteAllKept() = names.clear()
        override fun pathOf(photo: Photo) = photo.fileName.takeIf { it in names }
    }
}
