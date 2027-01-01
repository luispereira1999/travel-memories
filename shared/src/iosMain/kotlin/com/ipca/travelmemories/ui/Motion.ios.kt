package com.ipca.travelmemories.ui

import androidx.compose.runtime.Composable
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

@Composable
actual fun animationsEnabled(): Boolean = !UIAccessibilityIsReduceMotionEnabled()
