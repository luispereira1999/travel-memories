/**
 * Testes de quando uma foto se corta e de quando se vê inteira.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui

import androidx.compose.ui.geometry.Size
import com.ipca.travelmemories.ui.components.MostlyWholePhoto
import kotlin.test.Test
import kotlin.test.assertEquals

class PhotoScaleTest {
    private val frame = Size(412f, 600f)

    private fun widthOf(photo: Size) = photo.width * MostlyWholePhoto(frame).computeScaleFactor(photo, frame).scaleX
    private fun heightOf(photo: Size) = photo.height * MostlyWholePhoto(frame).computeScaleFactor(photo, frame).scaleY

    @Test
    fun anUprightPhotoFillsTheFrame() {
        assertEquals(600f, heightOf(Size(1536f, 2048f)), 0.1f)
        assertEquals(412f, widthOf(Size(1152f, 2048f)), 0.1f)
    }

    @Test
    fun whileGrowingFromTheGridItKeepsTheFinalChoice() {
        val tile = Size(180f, 80f)
        assertEquals(180f / 1536f, MostlyWholePhoto(frame).computeScaleFactor(Size(1536f, 2048f), tile).scaleX, 0.001f)
    }

    @Test
    fun aPhotoThatWouldLoseTooMuchShowsWhole() {
        assertEquals(412f, widthOf(Size(2048f, 1536f)), 0.1f)
        assertEquals(412f, widthOf(Size(2048f, 2048f)), 0.1f)
        assertEquals(600f, heightOf(Size(922f, 2048f)), 0.1f)
    }
}
