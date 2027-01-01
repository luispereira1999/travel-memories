package com.ipca.travelmemories.ui

import androidx.compose.runtime.Composable

/**
 * Se o sistema tem as animações ligadas. Com movimento reduzido, o que pulsa ou se repete sozinho
 * fica parado, como pede o docs/design.md. Lê-se uma vez: mudar esta opção reinicia a app.
 */
@Composable
expect fun animationsEnabled(): Boolean
