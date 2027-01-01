/**
 * Movimento reduzido: diz aos ecrãs se podem animar.
 *
 * @author Luís Pereira
 * @updatedAt 01-01-2027
 */
package com.ipca.travelmemories.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect

/**
 * Se o sistema tem as animações ligadas. Com movimento reduzido, o que pulsa ou se repete sozinho
 * fica parado, como pede o docs/design.md. Volta a ler-se ao regressar à app, porque é fora dela, nas
 * definições do telemóvel, que esta opção muda.
 */
@Composable
fun animationsEnabled(): Boolean {
    val readSetting = rememberAnimationsSetting()
    var enabled by remember(readSetting) { mutableStateOf(readSetting()) }
    LifecycleResumeEffect(readSetting) {
        enabled = readSetting()
        onPauseOrDispose {}
    }
    return enabled
}

/** Como se lê a opção em cada sistema. */
@Composable
internal expect fun rememberAnimationsSetting(): () -> Boolean
