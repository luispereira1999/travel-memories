package com.ipca.travelmemories.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

@Composable
internal actual fun rememberAnimationsSetting(): () -> Boolean =
    remember { { !UIAccessibilityIsReduceMotionEnabled() } }
