package com.ipca.travelmemories.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertTrue

/** Garante o contraste mínimo do design: 4,5:1 no texto e 3:1 nas bordas dos campos. */
class ContrastTest {

    @Test
    fun lightThemeIsReadable() = check(LightColors, LightGradient)

    @Test
    fun darkThemeIsReadable() = check(DarkColors, DarkGradient)

    private fun check(colors: ColorScheme, gradient: AppGradient) = with(colors) {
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
            "onSurface/gradient start" to (onSurface to gradient.start),
            "onSurface/gradient end" to (onSurface to gradient.end),
        )
        val borders = mapOf(
            "outline/background" to (outline to background),
            "outline/surfaceContainerLowest" to (outline to surfaceContainerLowest),
        )
        text.forEach { (name, pair) -> assertContrast(name, pair, 4.5f) }
        borders.forEach { (name, pair) -> assertContrast(name, pair, 3f) }
    }

    private fun assertContrast(name: String, pair: Pair<Color, Color>, minimum: Float) {
        val (a, b) = pair.first.luminance() to pair.second.luminance()
        val ratio = (max(a, b) + 0.05f) / (min(a, b) + 0.05f)
        assertTrue(ratio >= minimum, "$name: $ratio, mínimo $minimum")
    }
}
