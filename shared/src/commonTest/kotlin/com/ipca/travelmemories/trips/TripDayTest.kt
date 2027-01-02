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
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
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
    fun afterAddingPhotosTheDayChangesOnlyIfItGotNone() {
        assertEquals(second, dayAfterAdding(second, setOf(end, second)))
        assertEquals(second, dayAfterAdding(start, setOf(end, second)))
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
        store.addPhotos("a", mapOf(start to listOf(Photo("1.jpg"))))
        store.addPhotos("a", mapOf(start to listOf(Photo("2.jpg")), end to listOf(Photo("3.jpg"))))
        val days = store.days.value.getValue("a").associateBy { it.date }
        assertEquals(TripDay(start, listOf(Photo("1.jpg"), Photo("2.jpg")), "Sol"), days[start])
        assertEquals(listOf(Photo("3.jpg")), days[end]?.photos)
    }

    @Test
    fun photosOfADayFollowTheClockWithTheOnesWithoutATimeLast() {
        val store = MemoryTripStore(listOf(trip))
        val noon = Photo("meio-dia.jpg", LocalDateTime(2027, 4, 3, 12, 0))
        val morning = Photo("manhã.jpg", LocalDateTime(2027, 4, 3, 8, 30))
        store.addPhotos("a", mapOf(start to listOf(Photo("sem hora.jpg"), noon)))
        store.addPhotos("a", mapOf(start to listOf(morning)))
        assertEquals(listOf("manhã.jpg", "meio-dia.jpg", "sem hora.jpg"), store.days.value.getValue("a").single().photos.map { it.fileName })
    }

    @Test
    fun tripPhotosGoFromTheNewestDayToTheOldest() {
        val days = listOf(TripDay(start, listOf(Photo("1.jpg"), Photo("2.jpg"))), TripDay(end, listOf(Photo("3.jpg"))))
        assertEquals(listOf("3.jpg", "1.jpg", "2.jpg"), photosInOrder(days).map { it.photo.fileName })
    }

    @Test
    fun theTimeShowsOnlyInTheDayThePhotoWasTaken() {
        val photo = Photo("1.jpg", LocalDateTime(2027, 4, 3, 8, 42))
        assertEquals(LocalTime(8, 42), TripPhoto(photo, start).time)
        assertNull(TripPhoto(photo, second).time)
        assertNull(TripPhoto(Photo("2.jpg"), start).time)
    }

    @Test
    fun theCaptionIsSavedWithoutSpacesAround() {
        val store = MemoryTripStore(listOf(trip), mapOf("a" to listOf(TripDay(start, listOf(Photo("1.jpg"), Photo("2.jpg"))))))
        store.setCaption("a", "1.jpg", " Coliseu ")
        assertEquals(listOf("Coliseu", ""), store.days.value.getValue("a").single().photos.map { it.caption })
    }

    @Test
    fun aMovedPhotoTakesItsPlaceByTimeAndEmptyDaysGoAway() {
        val morning = Photo("manhã.jpg", LocalDateTime(2027, 4, 3, 8, 30))
        val noon = Photo("meio-dia.jpg", LocalDateTime(2027, 4, 3, 12, 0))
        val store = MemoryTripStore(listOf(trip), mapOf("a" to listOf(TripDay(start, listOf(noon)), TripDay(end, listOf(morning)))))
        store.movePhoto("a", "manhã.jpg", start)
        assertEquals(listOf(TripDay(start, listOf(morning, noon))), store.days.value.getValue("a"))
        store.movePhoto("a", "manhã.jpg", start)
        store.movePhoto("a", "desconhecida.jpg", end)
        assertEquals(listOf(TripDay(start, listOf(morning, noon))), store.days.value.getValue("a"))
    }

    @Test
    fun aRemovedPhotoGoesBackToTheSamePlace() {
        val photos = listOf(Photo("1.jpg"), Photo("2.jpg"), Photo("3.jpg"))
        val store = MemoryTripStore(listOf(trip), mapOf("a" to listOf(TripDay(start, photos))))
        val removed = checkNotNull(store.removePhoto("a", "2.jpg"))
        assertEquals(listOf(photos[0], photos[2]), store.days.value.getValue("a").single().photos)
        assertTrue(store.putBack(removed))
        assertEquals(photos, store.days.value.getValue("a").single().photos)
        assertNull(store.removePhoto("a", "desconhecida.jpg"))
    }

    @Test
    fun aPhotoDoesNotGoBackToADeletedTrip() {
        val store = MemoryTripStore(listOf(trip), mapOf("a" to listOf(TripDay(start, listOf(Photo("1.jpg"))))))
        val removed = checkNotNull(store.removePhoto("a", "1.jpg"))
        store.remove("a")
        assertFalse(store.putBack(removed))
        assertTrue(store.days.value.isEmpty())
    }

    @Test
    fun deletingATripLeavesNothingOfItBehind() {
        val other = trip.copy(id = "b", cover = Photo("outra.jpg"))
        val store = MemoryTripStore(listOf(trip, other))
        store.addPhotos("a", mapOf(start to listOf(Photo("1.jpg"))))
        store.addPhotos("b", mapOf(start to listOf(Photo("2.jpg"))))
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
