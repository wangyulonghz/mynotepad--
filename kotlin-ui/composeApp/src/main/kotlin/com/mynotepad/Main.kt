package com.mynotepad

import androidx.compose.ui.input.key.*
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.unit.dp
import com.mynotepad.ui.MainScreen

fun main() = application {
    val state = rememberWindowState(width = 1200.dp, height = 800.dp)

    Window(
        onCloseRequest = ::exitApplication,
        title = "mynotepad--",
        state = state
    ) {
        MainScreen()
    }
}
