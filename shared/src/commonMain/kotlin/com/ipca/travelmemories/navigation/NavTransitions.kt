package com.ipca.travelmemories.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.runtime.Composable
import androidx.navigation3.scene.Scene

// Cada sistema tem o seu movimento, por isso estas transições mudam de plataforma. Os tempos estão
// no docs/design.md. O gesto de voltar do sistema fica com o tratamento da biblioteca: é ele que
// acompanha o dedo, e o design não lhe dá tempos próprios.

/** Ao abrir um ecrã. */
@Composable
expect fun <T : Any> appTransitionSpec(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform

/** Ao voltar atrás pelo botão ou pela seta do ecrã. */
@Composable
expect fun <T : Any> appPopTransitionSpec(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform
