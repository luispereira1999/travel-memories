/**
 * Como uma foto ocupa o espaço em "Ver foto".
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.components

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.ScaleFactor

/** A parte da foto que tem de continuar à vista para se poder cortar o resto. */
private const val MIN_VISIBLE = 0.8f

/** Enche o espaço quando se perde pouco, como numa foto ao alto. Uma deitada ou muito comprida vê-se inteira. */
data class MostlyWholePhoto(
    /** O espaço final. Enquanto a foto cresce a partir da grelha, o que ocupa tem outras proporções. */
    private val frame: Size,
) : ContentScale {
    override fun computeScaleFactor(srcSize: Size, dstSize: Size): ScaleFactor {
        val visible = ContentScale.Fit.computeScaleFactor(srcSize, frame).scaleX /
            ContentScale.Crop.computeScaleFactor(srcSize, frame).scaleX
        val scale = if (visible >= MIN_VISIBLE) ContentScale.Crop else ContentScale.Fit
        return scale.computeScaleFactor(srcSize, dstSize)
    }
}
