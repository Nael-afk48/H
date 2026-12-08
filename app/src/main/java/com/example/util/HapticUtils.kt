package com.example.util

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView

@Immutable
class HavenHaptics(
    private val enabled: Boolean,
    private val view: View?,
    private val composeHaptics: HapticFeedback?
) {
    fun tap() {
        if (!enabled) return
        val performed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            view?.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP) == true
        } else {
            view?.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY) == true
        }
        if (!performed) {
            composeHaptics?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    fun tick() {
        if (!enabled) return
        val performed = view?.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) == true
        if (!performed) {
            composeHaptics?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    fun confirm() {
        if (!enabled) return
        val performed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            view?.performHapticFeedback(HapticFeedbackConstants.CONFIRM) == true
        } else {
            view?.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY) == true
        }
        if (!performed) {
            composeHaptics?.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    fun toggle(active: Boolean) {
        if (!enabled) return
        if (active) confirm() else tick()
    }

    fun warning() {
        if (!enabled) return
        val performed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            view?.performHapticFeedback(HapticFeedbackConstants.REJECT) == true
        } else {
            view?.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS) == true
        }
        if (!performed) {
            composeHaptics?.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
}

val LocalHavenHaptics = compositionLocalOf {
    HavenHaptics(enabled = true, view = null, composeHaptics = null)
}

@Composable
fun rememberHavenHaptics(enabled: Boolean): HavenHaptics {
    val view = LocalView.current
    val composeHaptics = LocalHapticFeedback.current
    return remember(enabled, view, composeHaptics) {
        HavenHaptics(enabled = enabled, view = view, composeHaptics = composeHaptics)
    }
}
