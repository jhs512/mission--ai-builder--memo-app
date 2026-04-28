package com.back

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight // FontWeight 임포트 추가
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.*
import javax.swing.JColorChooser
import javax.swing.JOptionPane
import java.awt.GraphicsEnvironment
import androidx.compose.ui.text.ExperimentalTextApi // ExperimentalTextApi 임포트 추가

@OptIn(ExperimentalTextApi::class) // ExperimentalTextApi 사용을 옵트인
@Composable
fun ApplicationScope.MemoAppUI(
    documents: MutableList<MemoDocument>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    onCloseTab: (Int) -> Unit,
    onNewTab: () -> Unit,
    onOpenFile: () -> Unit,
    onSave: (MemoDocument) -> Unit,
    onSaveAs: (MemoDocument) -> Unit,
    onExit: () -> Unit
) {
    val activeDoc = documents.getOrNull(selectedIndex) ?: return
    val windowState = rememberWindowState(width = 1000.dp, height = 700.dp)

    var fontSize by remember { mutableStateOf(16.sp) }
    var textColor by remember { mutableStateOf(Color.Unspecified) }
    var backgroundColor by remember { mutableStateOf(Color.Transparent) }
    var tabBarBackgroundColor by remember { mutableStateOf(Color.Unspecified) } // 탭 바 배경색 추가
    var fontFamily: FontFamily by remember { mutableStateOf(FontFamily.Monospace) } // 글꼴 상태 추가 (타입 명시)

    val currentBgColor = if (backgroundColor == Color.Transparent) MaterialTheme.colorScheme.background else backgroundColor
    val currentTabBarBgColor = if (tabBarBackgroundColor == Color.Unspecified) MaterialTheme.colorScheme.surfaceVariant else tabBarBackgroundColor

    fun pickTextColor() {
        val initialColor = if (textColor == Color.Unspecified) java.awt.Color.BLACK else java.awt.Color(textColor.toArgb())
        val color = JColorChooser.showDialog(null, "Select Text Color", initialColor)
        if (color != null) textColor = Color(color.rgb)
    }

    fun pickBackgroundColor() {
        val initialColor = if (backgroundColor == Color.Transparent) java.awt.Color.WHITE else java.awt.Color(backgroundColor.toArgb())
        val color = JColorChooser.showDialog(null, "Select Background Color", initialColor)
        if (color != null) backgroundColor = Color(color.rgb)
    }

    fun pickTabBarBackgroundColor() {
        val initialColor = if (tabBarBackgroundColor == Color.Unspecified) java.awt.Color.LIGHT_GRAY else java.awt.Color(tabBarBackgroundColor.toArgb())
        val color = JColorChooser.showDialog(null, "Select Tab Bar Background Color", initialColor)
        if (color != null) tabBarBackgroundColor = Color(color.rgb)
    }

    fun pickFontFamily() {
        val ge = GraphicsEnvironment.getLocalGraphicsEnvironment()
        val fontNames = ge.availableFontFamilyNames
        val selectedFont = JOptionPane.showInputDialog(
            null,
            "Choose Font Family",
            "Font Selection",
            JOptionPane.PLAIN_MESSAGE,
            null,
            fontNames,
            fontFamily.toString() // 현재 글꼴을 기본 선택으로
        ) as String?

        selectedFont?.let {
            try {
                fontFamily = FontFamily(it)
            } catch (e: Exception) {
                e.printStackTrace()
                JOptionPane.showMessageDialog(null, "Failed to load font: $it", "Font Error", JOptionPane.ERROR_MESSAGE)
            }
        }
    }

    Window(
        onCloseRequest = onExit,
        state = windowState,
        title = if (activeDoc.textFieldValue.text != activeDoc.savedText) "${activeDoc.fileName} *" else activeDoc.fileName,
    ) {
        MenuBar {
            Menu("File") {
                Item("New Tab", shortcut = KeyShortcut(Key.N, meta = true), onClick = onNewTab)
                Item("Open File...", shortcut = KeyShortcut(Key.O, meta = true), onClick = onOpenFile)
                Item("Save", shortcut = KeyShortcut(Key.S, meta = true), onClick = { onSave(activeDoc) })
                Item("Save As...", shortcut = KeyShortcut(Key.S, meta = true, shift = true), onClick = { onSaveAs(activeDoc) })
                Item("Close Tab", shortcut = KeyShortcut(Key.W, meta = true), onClick = { onCloseTab(selectedIndex) })
            }
            Menu("Edit") {
                Item("Undo", shortcut = KeyShortcut(Key.Z, meta = true), onClick = { /* 시스템 처리 */ })
                Item("Redo", shortcut = KeyShortcut(Key.Z, meta = true, shift = true), onClick = { /* 시스템 처리 */ })
            }
            Menu("View") {
                Item("Zoom In", shortcut = KeyShortcut(Key.Equals, meta = true), onClick = { fontSize = (fontSize.value + 2).sp })
                Item("Zoom Out", shortcut = KeyShortcut(Key.Minus, meta = true), onClick = { if (fontSize.value > 4) fontSize = (fontSize.value - 2).sp })
                Item("Reset Zoom", shortcut = KeyShortcut(Key.Zero, meta = true), onClick = { fontSize = 16.sp })
            }
            Menu("Settings") {
                Item("Text Color...", onClick = { pickTextColor() })
                Item("Background Color...", onClick = { pickBackgroundColor() })
                Item("Tab Bar Background Color...", onClick = { pickTabBarBackgroundColor() }) // 탭 바 배경색 설정 추가
                Item("Font...", onClick = { pickFontFamily() }) // 글꼴 선택 추가
                Item("Reset Styles", onClick = {
                    textColor = Color.Unspecified
                    backgroundColor = Color.Transparent
                    tabBarBackgroundColor = Color.Unspecified // 탭 바 배경색 초기화 추가
                    fontSize = 16.sp
                    fontFamily = FontFamily.Monospace // 글꼴 초기화 추가
                })
                Separator()
                Item("Exit App", onClick = onExit)
            }
        }

        MaterialTheme {
            Column(modifier = Modifier.fillMaxSize().background(currentBgColor)) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(40.dp).background(currentTabBarBgColor), // 탭 바 배경색 적용
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ScrollableTabRow(
                        selectedTabIndex = selectedIndex,
                        modifier = Modifier.weight(1f),
                        edgePadding = 0.dp,
                        containerColor = Color.Transparent,
                        divider = {},
                        indicator = { tabPositions ->
                            if (selectedIndex < tabPositions.size) {
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                                    height = 2.dp,
                                    color = if (textColor != Color.Unspecified) textColor else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    ) {
                        documents.forEachIndexed { index, doc ->
                            val isSelected = selectedIndex == index
                            Tab(
                                selected = isSelected,
                                onClick = { onSelectedIndexChange(index) },
                                modifier = Modifier.height(40.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (doc.textFieldValue.text != doc.savedText) "${doc.fileName}*" else doc.fileName,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = 120.dp),
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected && textColor != Color.Unspecified) textColor else LocalContentColor.current.copy(alpha = if (isSelected) 1f else 0.6f)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close Tab",
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable { onCloseTab(index) }
                                            .padding(2.dp),
                                        tint = if (isSelected && textColor != Color.Unspecified) textColor else LocalContentColor.current.copy(alpha = if (isSelected) 1f else 0.4f)
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = onNewTab,
                        modifier = Modifier.padding(horizontal = 8.dp).size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New Tab",
                            tint = if (textColor != Color.Unspecified) textColor else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                    key(activeDoc.id) {
                        App(
                            value = activeDoc.textFieldValue,
                            onValueChange = { activeDoc.textFieldValue = it },
                            fontSize = fontSize,
                            textColor = textColor,
                            backgroundColor = Color.Transparent,
                            fontFamily = fontFamily // 글꼴 전달
                        )
                    }
                }
            }
        }
    }
}
