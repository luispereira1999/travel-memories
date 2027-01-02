/**
 * Testes da grelha das fotos da viagem: as filas de cada dia e para onde a lista vai ao voltar.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui

import com.ipca.travelmemories.photos.Photo
import com.ipca.travelmemories.trips.TripDay
import com.ipca.travelmemories.trips.TripFocus
import com.ipca.travelmemories.ui.components.photosPerRow
import com.ipca.travelmemories.ui.screens.TripPhotosRow
import com.ipca.travelmemories.ui.screens.rowToShow
import com.ipca.travelmemories.ui.screens.tripPhotosRows
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

class TripPhotosTest {
    private val first = LocalDate(2027, 4, 3)
    private val second = LocalDate(2027, 4, 4)

    private fun day(date: LocalDate, count: Int) = TripDay(date, List(count) { Photo("${date.day}-$it.jpg") })

    private fun sizes(rows: List<TripPhotosRow>, date: LocalDate) =
        rows.filterIsInstance<TripPhotosRow.Photos>().filter { it.date == date }.map { it.photos.size }

    @Test
    fun noPhotoIsLeftAloneInARow() {
        assertEquals(emptyList(), photosPerRow(0))
        assertEquals(listOf(1), photosPerRow(1))
        assertEquals(listOf(2), photosPerRow(2))
        assertEquals(listOf(3), photosPerRow(3))
        assertEquals(listOf(2, 2), photosPerRow(4))
        assertEquals(listOf(3, 2), photosPerRow(5))
        assertEquals(listOf(3, 3), photosPerRow(6))
        assertEquals(listOf(3, 2, 2), photosPerRow(7))
        for (count in 2..60) {
            assertEquals(count, photosPerRow(count).sum())
            assertTrue(photosPerRow(count).all { it in 2..3 })
        }
    }

    @Test
    fun onlyTheNewestDayOpensWithALargePhoto() {
        val rows = tripPhotosRows(listOf(day(first, 3), day(second, 3)))
        assertEquals(listOf(second, first), rows.filterIsInstance<TripPhotosRow.Heading>().map { it.date })
        assertEquals(listOf(1, 2), sizes(rows, second))
        assertEquals(listOf(3), sizes(rows, first))
        assertEquals(listOf(2), sizes(tripPhotosRows(listOf(day(second, 2))), second))
    }

    @Test
    fun everyPhotoAppearsOnceAndInOrder() {
        val rows = tripPhotosRows(listOf(day(first, 7), day(second, 5))).filterIsInstance<TripPhotosRow.Photos>()
        val names = rows.flatMap { row -> row.photos.map { it.photo.fileName } }
        assertEquals(List(5) { "4-$it.jpg" } + List(7) { "3-$it.jpg" }, names)
        rows.forEach { assertEquals(names[it.from], it.photos.first().photo.fileName) }
    }

    @Test
    fun daysWithoutPhotosAreLeftOut() {
        assertTrue(tripPhotosRows(listOf(TripDay(first, text = "Só texto"))).isEmpty())
    }

    // Filas: 0 título, 1 e 2 do segundo dia; 3 título, 4 e 5 do primeiro.
    private val rows = tripPhotosRows(listOf(day(first, 4), day(second, 3)))

    @Test
    fun theListMovesOnlyWhenThePhotoIsOutOfSight() {
        assertNull(rowToShow(rows, TripFocus(second, "4-1.jpg"), 0..2))
        assertEquals(5, rowToShow(rows, TripFocus(first, "3-3.jpg"), 0..2))
    }

    @Test
    fun aRemovedPhotoLeavesTheListAtItsDay() {
        assertNull(rowToShow(rows, TripFocus(second, "removida.jpg"), 0..2))
        assertEquals(4, rowToShow(rows, TripFocus(first, "removida.jpg"), 0..2))
        // Era a única do dia, que saiu com ela.
        assertNull(rowToShow(rows, TripFocus(LocalDate(2027, 4, 5), "removida.jpg"), 0..2))
    }

    @Test
    fun afterAddingPhotosTheListAlwaysShowsTheStartOfTheDay() {
        assertEquals(1, rowToShow(rows, TripFocus(second), IntRange.EMPTY))
        assertEquals(4, rowToShow(rows, TripFocus(first), 3..5))
    }
}
