/**
 * Testes do contraste das cores, no claro e no escuro.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertTrue

/** Garante o contraste mínimo do design: 4,5:1 no texto e 3:1 nas bordas dos campos. */
class ContrastTest {

    @Test
    fun lightThemeIsReadable() = check(LightColors, LightGradient, LightExpenseColors, LightStateColors)

    @Test
    fun darkThemeIsReadable() = check(DarkColors, DarkGradient, DarkExpenseColors, DarkStateColors)

    /** O pior caso: uma foto toda branca, no topo do texto, onde o véu é mais fraco. */
    @Test
    fun textOnAWhitePhotoIsReadable() {
        val photo = PhotoVeil.copy(alpha = VEIL_AT_TEXT).compositeOver(Color.White)
        assertContrast("branco/foto branca com véu", Color.White to photo, 4.5f)
    }

    private fun check(
        colors: ColorScheme,
        gradient: AppGradient,
        expenses: ExpenseColors,
        states: AppStateColors,
    ) = with(colors) {
        val text = mapOf(
            "onBackground/background" to (onBackground to background),
            "onSurfaceVariant/background" to (onSurfaceVariant to background),
            "onSurface/surfaceContainer" to (onSurface to surfaceContainer),
            "onSurfaceVariant/surfaceContainer" to (onSurfaceVariant to surfaceContainer),
            "onSurface/surfaceContainerLowest" to (onSurface to surfaceContainerLowest),
            "primary/background" to (primary to background),
            "onPrimary/primary" to (onPrimary to primary),
            "onPrimaryContainer/primaryContainer" to (onPrimaryContainer to primaryContainer),
            "onSecondary/secondary" to (onSecondary to secondary),
            "onSecondaryContainer/secondaryContainer" to (onSecondaryContainer to secondaryContainer),
            "onTertiary/tertiary" to (onTertiary to tertiary),
            "onTertiaryContainer/tertiaryContainer" to (onTertiaryContainer to tertiaryContainer),
            "error/background" to (error to background),
            "onError/error" to (onError to error),
            "onErrorContainer/errorContainer" to (onErrorContainer to errorContainer),
            "inverseOnSurface/inverseSurface" to (inverseOnSurface to inverseSurface),
            "onGradient/gradient start" to (gradient.onGradient to gradient.start),
            "onGradient/gradient end" to (gradient.onGradient to gradient.end),
            "onOfflineContainer/offlineContainer" to (states.onOfflineContainer to states.offlineContainer),
            // Enquanto não há foto, a entrada mostra o primaryContainer nesse lugar.
            "onHero/primaryContainer" to (states.onHero to primaryContainer),
        )
        val borders = mapOf(
            "outline/background" to (outline to background),
            "outline/surfaceContainerLowest" to (outline to surfaceContainerLowest),
        )
        // Os ícones das despesas são desenhos, não texto: o mínimo é 3:1.
        val icons = mapOf(
            "onGroup/alojamento" to (expenses.onGroup to expenses.accommodation),
            "onGroup/alimentação" to (expenses.onGroup to expenses.food),
            "onGroup/transporte" to (expenses.onGroup to expenses.transport),
            "onGroup/atividades" to (expenses.onGroup to expenses.activities),
            "onGroup/outras" to (expenses.onGroup to expenses.other),
        )
        text.forEach { (name, pair) -> assertContrast(name, pair, 4.5f) }
        borders.forEach { (name, pair) -> assertContrast(name, pair, 3f) }
        icons.forEach { (name, pair) -> assertContrast(name, pair, 3f) }
    }

    private fun assertContrast(name: String, pair: Pair<Color, Color>, minimum: Float) {
        val (a, b) = pair.first.luminance() to pair.second.luminance()
        val ratio = (max(a, b) + 0.05f) / (min(a, b) + 0.05f)
        assertTrue(ratio >= minimum, "$name: $ratio, mínimo $minimum")
    }
}
