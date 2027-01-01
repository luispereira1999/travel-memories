package com.ipca.travelmemories

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/** Ponto de entrada para a app iOS. */
fun MainViewController(): UIViewController = ComposeUIViewController { App() }
