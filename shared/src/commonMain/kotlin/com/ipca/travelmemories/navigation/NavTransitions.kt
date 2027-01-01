/**
 * Transições de abrir e voltar, diferentes em cada sistema. Os tempos estão no docs/design.md.
 * O gesto de voltar do sistema fica com o tratamento da biblioteca, que acompanha o dedo.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.runtime.Composable
import androidx.navigation3.scene.Scene

/** Ao abrir um ecrã. */
@Composable
expect fun <T : Any> appTransitionSpec(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform

/** Ao voltar atrás pelo botão ou pela seta do ecrã. */
@Composable
expect fun <T : Any> appPopTransitionSpec(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform
