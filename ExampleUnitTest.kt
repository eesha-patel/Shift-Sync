package com.lti.shiftsync.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// Global theme state
// This survives recomposition
object ThemeState {
    var isDark by mutableStateOf(true)

    fun toggle() {
        isDark = !isDark
    }
}