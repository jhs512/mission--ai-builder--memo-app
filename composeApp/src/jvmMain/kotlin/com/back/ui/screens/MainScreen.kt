package com.back.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.back.ui.components.MemoEditor
import com.back.ui.components.Sidebar
import com.back.viewmodel.MemoViewModel

@Composable
fun MainScreen(vm: MemoViewModel) {
    val colors = MaterialTheme.colorScheme
    var sidebarVisible by remember { mutableStateOf(true) }

    Row(modifier = Modifier.fillMaxSize().background(colors.background)) {

        // 사이드바 (접기/펼치기)
        AnimatedVisibility(
            visible = sidebarVisible,
            enter = expandHorizontally(expandFrom = Alignment.Start),
            exit = shrinkHorizontally(shrinkTowards = Alignment.Start)
        ) {
            Row {
                Sidebar(
                    vm = vm,
                    onCollapse = { sidebarVisible = false },
                    modifier = Modifier.width(240.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(colors.outline.copy(alpha = 0.4f))
                )
            }
        }

        // 접힌 상태일 때 좌측 토글 스트립
        if (!sidebarVisible) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(22.dp)
                    .background(colors.surfaceVariant)
                    .clickable { sidebarVisible = true },
                contentAlignment = Alignment.Center
            ) {
                Text("›", fontSize = 16.sp, color = colors.onSurfaceVariant)
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(colors.outline.copy(alpha = 0.4f))
            )
        }

        MemoEditor(vm = vm, modifier = Modifier.weight(1f))
    }
}
