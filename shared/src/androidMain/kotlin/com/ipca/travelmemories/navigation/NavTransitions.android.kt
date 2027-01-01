/**
 * Transições entre ecrãs no Android: desvanecer e deslizar 24 dp.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.navigation3.scene.Scene

// O valor de origem da biblioteca são 700 ms a desvanecer, que faz a app parecer lenta.
private const val OPEN_MILLIS = 300
private const val BACK_MILLIS = 220
private val SlideDistance = 24.dp

@Composable
actual fun <T : Any> appTransitionSpec(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform {
    val slide = with(LocalDensity.current) { SlideDistance.roundToPx() }
    return {
        ContentTransform(
            targetContentEnter = fadeIn(tween(OPEN_MILLIS)) +
                slideInHorizontally(tween(OPEN_MILLIS)) { slide },
            initialContentExit = fadeOut(tween(OPEN_MILLIS)),
        )
    }
}

@Composable
actual fun <T : Any> appPopTransitionSpec(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform {
    val slide = with(LocalDensity.current) { SlideDistance.roundToPx() }
    return {
        ContentTransform(
            targetContentEnter = fadeIn(tween(BACK_MILLIS)),
            initialContentExit = fadeOut(tween(BACK_MILLIS)) +
                slideOutHorizontally(tween(BACK_MILLIS)) { slide },
        )
    }
}
