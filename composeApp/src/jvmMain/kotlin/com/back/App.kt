package com.back

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.back.ui.screens.MainScreen
import com.back.ui.theme.AppTheme
import com.back.viewmodel.MemoViewModel

@Composable
fun App() {
    val vm = remember { MemoViewModel() }
    AppTheme(isDark = vm.isDarkMode) {
        MainScreen(vm = vm)
    }
}
