/**
 * Testes do texto do diário: nada do que se escreve se perde ao guardar, mudar de dia, remover ou anular.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.trips

import com.ipca.travelmemories.photos.Photo
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DiaryTextTest {
    private val first = LocalDate(2027, 4, 3)
    private val second = LocalDate(2027, 4, 4)
    private val trip = Trip("a", "Itália", emptyList(), first, second, "EUR")

    private fun store(vararg days: TripDay) = MemoryTripStore(listOf(trip), mapOf("a" to days.toList()))
    private fun TripStore.texts() = days.value.getValue("a").associate { it.date to it.text }

    @Test
    fun aNewTextIsADraftOnlyWhenSomethingIsWritten() {
        assertFalse(TextDraft(" ", second).differsFrom("", first))
        assertTrue(TextDraft("Sol", first).differsFrom("", first))
    }

    @Test
    fun anEditedTextIsADraftWhenTheTextOrTheDayChanges() {
        assertFalse(TextDraft("Sol ", first).differsFrom("Sol", first))
        assertTrue(TextDraft("Sol", second).differsFrom("Sol", first))
        assertTrue(TextDraft("", first).differsFrom("Sol", first))
    }

    @Test
    fun savingKeepsTheRestOfTheDayAndEndsTheDraft() {
        val store = store(TripDay(first, listOf(Photo("1.jpg")), "Sol"))
        store.keepTextDraft("a", first, TextDraft("Chuva", first))
        store.saveText("a", first, first, " Chuva ")
        assertEquals(listOf(TripDay(first, listOf(Photo("1.jpg")), "Chuva")), store.days.value["a"])
        assertNull(store.textDraft("a", first))
    }

    @Test
    fun aTextMovedToADayWithTextGoesBelowIt() {
        val store = store(TripDay(first, text = "Sol"), TripDay(second, text = "Chuva"))
        store.saveText("a", first, second, "Sol")
        assertEquals(mapOf(second to "Chuva\n\nSol"), store.texts())
    }

    @Test
    fun aMovedTextAlsoJoinsTheDraftOfTheOtherDay() {
        val store = store(TripDay(second, text = "Chuva"))
        store.keepTextDraft("a", second, TextDraft("Muita chuva", second))
        store.saveText("a", first, second, "Sol")
        assertEquals("Muita chuva\n\nSol", store.textDraft("a", second)?.text)
    }

    @Test
    fun undoBringsBackTheTextAndItsDraft() {
        val store = store(TripDay(first, text = "Sol"))
        val draft = TextDraft("Muito sol", second)
        store.keepTextDraft("a", first, draft)
        val removed = checkNotNull(store.removeText("a", first))
        assertTrue(store.texts().isEmpty())
        assertNull(store.textDraft("a", first))
        assertTrue(store.putBack(removed))
        assertEquals(mapOf(first to "Sol"), store.texts())
        assertEquals(draft, store.textDraft("a", first))
    }

    @Test
    fun undoKeepsWhatWasWrittenInTheMeantime() {
        val store = store(TripDay(first, text = "Sol"))
        val removed = checkNotNull(store.removeText("a", first))
        store.saveText("a", first, first, "Chuva")
        store.keepTextDraft("a", first, TextDraft("Muita chuva", first))
        store.putBack(removed)
        assertEquals(mapOf(first to "Sol\n\nChuva"), store.texts())
        assertEquals("Sol\n\nMuita chuva", store.textDraft("a", first)?.text)
    }

    @Test
    fun aDayWithoutTextHasNothingToRemove() {
        assertNull(store(TripDay(first, listOf(Photo("1.jpg")))).removeText("a", first))
    }

    @Test
    fun deletingTheTripForgetsTheDrafts() {
        val store = store()
        store.keepTextDraft("a", first, TextDraft("Sol", first))
        store.remove("a")
        assertNull(store.textDraft("a", first))
    }
}
