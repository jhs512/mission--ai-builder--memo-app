package com.memo.app.ui.editor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.memo.app.ui.model.EditorMode
import com.memo.app.ui.model.Panel
import com.memo.app.ui.model.SplitDirection

@Composable
fun PanelEditor(
    panel: Panel,
    content: String,
    mode: EditorMode,
    onToggleEdit: () -> Unit,
    onTabSelect: (tabId: String) -> Unit,
    onTabClose: (tabId: String) -> Unit,
    onTabReorder: (fromIndex: Int, toIndex: Int) -> Unit,
    onContentChange: (String) -> Unit,
    onSave: (String) -> Unit,
    onSplit: (SplitDirection) -> Unit,
    onCloseSplit: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        TabBar(
            tabs = panel.tabs,
            activeTabId = panel.activeTabId,
            onTabSelect = onTabSelect,
            onTabClose = onTabClose,
            onTabReorder = onTabReorder,
            onSplit = onSplit,
            onCloseSplit = onCloseSplit,
        )
        HorizontalDivider()
        EditorPane(
            filePath = panel.activeTab?.filePath,
            content = content,
            mode = mode,
            onToggleEdit = onToggleEdit,
            onContentChange = onContentChange,
            onSave = onSave,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
