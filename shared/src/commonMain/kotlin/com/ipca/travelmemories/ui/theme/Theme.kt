/**
 * Tema da app: cores, cantos, letras e movimento.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.LocalAutofillHighlightBrush
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(40.dp),
)

/** Se a app está no escuro, que pode não ser o mesmo que o telemóvel: ver o "Appearance". */
val LocalDarkTheme = staticCompositionLocalOf { false }

@Composable
fun AppTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalAppGradient provides if (darkTheme) DarkGradient else LightGradient,
        LocalExpenseColors provides if (darkTheme) DarkExpenseColors else LightExpenseColors,
        LocalAppStateColors provides if (darkTheme) DarkStateColors else LightStateColors,
        // De origem, um campo preenchido pelo telemóvel fica com um retângulo amarelo por cima do nome e
        // dos cantos. O texto que aparece já mostra que foi preenchido.
        LocalAutofillHighlightBrush provides SolidColor(Color.Transparent),
    ) {
        MaterialExpressiveTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            motionScheme = MotionScheme.expressive(),
            shapes = AppShapes,
            typography = appTypography(),
            content = content,
        )
    }
}
