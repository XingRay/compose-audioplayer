package com.github.xingray.compose.audioplayer

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "compose_audioplayer",
    ) {
        App()
    }
}