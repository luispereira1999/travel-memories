package com.ipca.travelmemories.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.runtime.Composable
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.defaultPopTransitionSpec
import androidx.navigation3.ui.defaultTransitionSpec

// O iOS fica com o deslizar de 500 ms da biblioteca, que é o movimento do sistema.

@Composable
actual fun <T : Any> appTransitionSpec(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform =
    defaultTransitionSpec()

@Composable
actual fun <T : Any> appPopTransitionSpec(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform =
    defaultPopTransitionSpec()
