/**
 * Testes da barra dos totais: as partes enchem a largura toda e nenhuma fica pequena demais para se ver.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui

import com.ipca.travelmemories.ui.screens.barWidths
import kotlin.test.Test
import kotlin.test.assertEquals

class BarWidthsTest {
    private fun widths(vararg shares: Float) = barWidths(shares.toList(), shares.map { 6f }, 100f)

    @Test
    fun partsFollowTheirShare() {
        assertEquals(listOf(100f), widths(1f))
        assertEquals(listOf(75f, 25f), widths(0.75f, 0.25f))
        assertEquals(emptyList(), widths())
    }

    @Test
    fun aTinyPartStaysVisibleAndTheOthersShareTheRest() {
        assertEquals(listOf(47f, 47f, 6f), widths(0.4995f, 0.4995f, 0.001f))
    }

    @Test
    fun aPartThatIsAppearingStartsWithNoWidth() {
        assertEquals(listOf(100f, 0f), barWidths(listOf(1f, 0f), listOf(6f, 0f), 100f))
    }
}
