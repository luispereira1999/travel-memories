/**
 * Transições entre ecrãs no iOS: ficam as do sistema, de 500 ms.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.runtime.Composable
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.defaultPopTransitionSpec
import androidx.navigation3.ui.defaultTransitionSpec

@Composable
actual fun <T : Any> appTransitionSpec(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform =
    defaultTransitionSpec()

@Composable
actual fun <T : Any> appPopTransitionSpec(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform =
    defaultPopTransitionSpec()
