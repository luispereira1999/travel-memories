/**
 * Tema da app: cores, cantos, letras e movimento.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(40.dp),
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalAppGradient provides if (darkTheme) DarkGradient else LightGradient,
        LocalExpenseColors provides if (darkTheme) DarkExpenseColors else LightExpenseColors,
        LocalAppStateColors provides if (darkTheme) DarkStateColors else LightStateColors,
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
