/**
 * Testes do aspeto escolhido: fica guardado e, sem nenhum, a app segue o telemóvel.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.settings

import kotlin.test.Test
import kotlin.test.assertEquals

class AppearanceTest {
    private class FakeSaved(var name: String? = null) : SavedAppearance {
        override fun read() = name
        override fun write(appearance: Appearance) {
            name = appearance.name
        }
    }

    @Test
    fun startsLikeThePhone() {
        assertEquals(Appearance.Automatic, AppearanceSetting(FakeSaved()).current)
        assertEquals(Appearance.Automatic, AppearanceSetting(FakeSaved("Sépia")).current)
    }

    @Test
    fun theChoiceIsStillThereNextTime() {
        val saved = FakeSaved()
        AppearanceSetting(saved).choose(Appearance.Dark)
        assertEquals(Appearance.Dark, AppearanceSetting(saved).current)
    }
}
