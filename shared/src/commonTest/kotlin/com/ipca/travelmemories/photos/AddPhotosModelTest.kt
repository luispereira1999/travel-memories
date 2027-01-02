/**
 * Testes de "Juntar fotos": o dia de cada uma, as que falham, e sair sem deixar cópias esquecidas.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.photos

import androidx.lifecycle.ViewModelStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AddPhotosModelTest {
    private val first = LocalDate(2026, 10, 10)
    private val second = LocalDate(2026, 10, 11)
    private val last = LocalDate(2026, 10, 18)
    private val days = PhotoDays(first, last, shown = second)
    private val today = LocalDate(2026, 10, 13)

    private val store = FakePhotoStore()
    private val model = AddPhotosModel(store, days)

    private fun taken(name: String, date: LocalDate, hour: Int = 9) {
        store.dates[name] = LocalDateTime(date.year, date.month, date.day, hour, 0)
    }

    private fun choose(vararg names: String) = model.add(names.map { PhotoSource(it, fromCamera = false) }, today)
    private fun shoot(name: String, on: LocalDate = today) = model.add(listOf(PhotoSource(name, fromCamera = true)), on)
    private fun dayOf(name: String) = model.ready.single { it.source == name }.day

    /** Sai do ecrã, como a navegação faz. */
    private fun leave() = ViewModelStore().apply { put("fotos", model) }.clear()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun galleryPhotosGoToTheirDayAndTheOthersWaitForOne() {
        taken("primeiro dia", first)
        taken("último dia", last)
        taken("antes", LocalDate(2026, 10, 9))
        taken("depois", LocalDate(2026, 10, 19))
        val names = arrayOf("primeiro dia", "último dia", "antes", "depois", "sem data")
        choose(*names)
        names.forEach { store.finish(it) }
        assertEquals(first, dayOf("primeiro dia"))
        assertEquals(last, dayOf("último dia"))
        assertEquals(listOf("antes", "depois", "sem data"), model.undated.map { it.source })
    }

    @Test
    fun cameraPhotosAreFromTodayOrFromTheDayBeingSeen() {
        shoot("durante")
        shoot("depois da viagem", on = LocalDate(2027, 1, 2))
        store.finish("durante")
        store.finish("depois da viagem")
        assertEquals(today, dayOf("durante"))
        assertEquals(second, dayOf("depois da viagem"))
    }

    @Test
    fun theSamePhotoNeverEntersTwice() {
        choose("a", "a", "b")
        assertEquals(2, model.waitingCount)
        store.finish("a")
        choose("a", "b", "c")
        assertEquals(3, model.total)
    }

    @Test
    fun theOnesThatFailAreCountedAndTheOthersStay() {
        choose("a", "b", "c")
        store.finish("a", works = false)
        store.finish("b")
        store.finish("c", works = false)
        assertEquals(AddPhotosNotice.Unusable(2), model.notice)
        assertEquals(listOf("b"), model.ready.map { it.source })
        assertEquals(0, model.waitingCount)
        choose("d")
        assertNull(model.notice)
    }

    @Test
    fun nothingIsSavedWhileADayOrACopyIsMissing() {
        taken("a", first)
        choose("a", "sem data")
        store.finish("a")
        assertNull(model.save())
        store.finish("sem data")
        assertNull(model.save())
        assertTrue(store.kept.isEmpty())

        model.setDay(model.undated.map { it.photo.fileName }, last)
        assertEquals(setOf(first, last), model.save()?.keys)
        assertEquals(setOf("a", "sem data"), store.kept)
    }

    @Test
    fun captionsAndChangedDaysAreSaved() {
        taken("a", first)
        choose("a")
        store.finish("a")
        model.setDay(listOf("a"), last)
        model.setCaption("a", "  O Coliseu ")
        assertEquals("O Coliseu", model.save()?.get(last)?.single()?.caption)
    }

    @Test
    fun aCopyTheSystemDeletedIsNotSavedInSilence() {
        taken("a", first)
        taken("b", first)
        choose("a", "b")
        store.finish("a")
        store.finish("b")
        store.drafts -= "a"
        assertNull(model.save())
        assertEquals(AddPhotosNotice.Unusable(1), model.notice)
        // À segunda, guarda-se a que ficou, que já tinha passado a definitiva.
        assertEquals(listOf("b"), assertNotNull(model.save()).getValue(first).map { it.fileName })
    }

    @Test
    fun removingDeletesTheCopyAndThePhotoCanComeBack() {
        choose("a")
        store.finish("a")
        model.remove("a")
        assertTrue(model.ready.isEmpty() && store.drafts.isEmpty())
        choose("a")
        assertEquals(1, model.total)
    }

    @Test
    fun leavingDeletesEveryCopyEvenTheLateOnes() {
        choose("a")
        store.finish("a")
        shoot("b")
        leave()
        store.finish("b")
        assertTrue(store.drafts.isEmpty())
    }

    @Test
    fun savedPhotosSurviveLeaving() {
        taken("a", first)
        choose("a")
        store.finish("a")
        assertNotNull(model.save())
        leave()
        assertEquals(setOf("a"), store.kept)
    }

    @Test
    fun whatComesBackAfterTheSystemClosesTheAppIsWhatStillExists() {
        store.drafts += "a"
        val back = AddPhotosModel(store, days, listOf("a", "b").map { NewPhoto(it, Photo(it), first) }, interrupted = 2)
        assertEquals(listOf("a"), back.ready.map { it.source })
        assertEquals(AddPhotosNotice.Unusable(3), back.notice)
    }
}
