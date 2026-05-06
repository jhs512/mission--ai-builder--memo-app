package com.memo.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.memo.app.ui.App

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "MyMemoApp",
    ) {
        App()
    }
}
