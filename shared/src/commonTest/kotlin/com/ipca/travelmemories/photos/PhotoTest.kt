/**
 * Testes das regras das fotos e da capa enquanto se preenche uma viagem.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.photos

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDateTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PhotoRulesTest {
    @Test
    fun copiesShrinkToTheLimitAndSmallOnesStay() {
        val scale = photoScale(4000, 3000)
        assertEquals(2048, photoSide(4000, scale))
        assertEquals(1536, photoSide(3000, scale))
        assertEquals(1f, photoScale(800, 600))
        assertEquals(1, photoSide(2, photoScale(20_000, 2)))
    }

    @Test
    fun hugePhotosAreReadInPiecesButNeverBelowTheLimit() {
        listOf(800, 2048, 4000, 4096, 9000, 16_320).forEach { side ->
            val read = side / photoSampleSize(side, side / 2)
            assertTrue(read >= minOf(side, PHOTO_MAX_SIDE), "$side lida a $read")
            assertTrue(read < PHOTO_MAX_SIDE * 2, "$side lida a $read")
        }
    }

    @Test
    fun cameraDatesAreReadAndTheEmptyOnesIgnored() {
        assertEquals(LocalDateTime(2026, 10, 13, 9, 41, 5), parseExifDate("2026:10:13 09:41:05"))
        listOf(null, "", "0000:00:00 00:00:00", "    :  :     :  :  ", "ontem").forEach { assertNull(parseExifDate(it)) }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class CoverModelTest {
    /** Guarda só os nomes. Cada foto fica pronta quando o teste disser. */
    private class FakeStore : PhotoStore {
        val drafts = mutableSetOf<String>()
        val kept = mutableSetOf<String>()
        val pending = mutableMapOf<String, CompletableDeferred<Boolean>>()
        var inGallery = true

        override suspend fun import(source: PhotoSource): ImportedPhoto? {
            val works = pending.getOrPut(source.uri) { CompletableDeferred() }.await()
            if (!works) return null
            drafts += source.uri
            return ImportedPhoto(Photo(source.uri), inGallery)
        }

        override fun keep(photo: Photo) = drafts.remove(photo.fileName).also { if (it) kept += photo.fileName }
        override fun delete(photo: Photo) {
            drafts -= photo.fileName
            kept -= photo.fileName
        }
        override fun deleteAllKept() = kept.clear()
        override fun pathOf(photo: Photo) = photo.fileName.takeIf { it in drafts || it in kept }

        fun finish(name: String, works: Boolean = true) =
            pending.getOrPut(name) { CompletableDeferred() }.complete(works)
    }

    private val store = FakeStore()
    private val model = CoverModel(store, restored = null)
    private fun choose(name: String) = model.choose(PhotoSource(name, fromCamera = false))

    /** Sai do ecrã, como a navegação faz. */
    private fun leave() {
        androidx.lifecycle.ViewModelStore().apply { put("capa", model) }.clear()
    }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun anotherPhotoReplacesTheFirstAndDeletesItsCopy() {
        choose("a")
        assertTrue(model.preparing)
        store.finish("a")
        assertEquals("a", model.photo?.fileName)
        choose("b")
        assertEquals("a", model.photo?.fileName)
        store.finish("b")
        assertEquals("b", model.photo?.fileName)
        assertEquals(setOf("b"), store.drafts)
    }

    @Test
    fun aPhotoThatFailsKeepsTheOneBefore() {
        choose("a")
        store.finish("a")
        choose("b")
        store.finish("b", works = false)
        assertEquals("a", model.photo?.fileName)
        assertEquals(CoverNotice.PhotoUnusable, model.notice)
        assertFalse(model.preparing)
    }

    @Test
    fun theLastChoiceWinsEvenIfAnEarlierOneFinishesLater() {
        choose("lenta")
        choose("rápida")
        store.finish("rápida")
        store.finish("lenta")
        assertEquals("rápida", model.photo?.fileName)
        assertEquals(setOf("rápida"), store.drafts)
    }

    @Test
    fun removingWhilePreparingLeavesNothingBehind() {
        choose("a")
        model.remove()
        store.finish("a")
        assertNull(model.photo)
        assertFalse(model.preparing)
        assertTrue(store.drafts.isEmpty())
    }

    @Test
    fun leavingDeletesTheCopyEvenIfItFinishesAfterwards() {
        choose("a")
        store.finish("a")
        choose("b")
        leave()
        store.finish("b")
        assertTrue(store.drafts.isEmpty())
    }

    @Test
    fun aKeptCoverSurvivesLeaving() {
        choose("a")
        store.finish("a")
        assertTrue(model.keep())
        leave()
        assertEquals(setOf("a"), store.kept)
    }

    @Test
    fun aCopyTheSystemDeletedIsNotKeptInSilence() {
        choose("a")
        store.finish("a")
        store.drafts.clear()
        assertFalse(model.keep())
        assertEquals(CoverNotice.PhotoUnusable, model.notice)
        assertNull(CoverModel(store, restored = Photo("a")).photo)
    }

    @Test
    fun aCameraPhotoThatMissedTheGallerySaysSo() {
        store.inGallery = false
        choose("a")
        store.finish("a")
        assertEquals("a", model.photo?.fileName)
        assertEquals(CoverNotice.NotInGallery, model.notice)
    }

    @Test
    fun withoutAPhotoTheTripIsCreatedAllTheSame() = assertTrue(model.keep())
}
