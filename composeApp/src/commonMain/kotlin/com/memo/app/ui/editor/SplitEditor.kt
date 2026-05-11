package com.memo.app.ui.editor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.memo.app.ui.model.EditorMode
import com.memo.app.ui.model.Panel
import com.memo.app.ui.model.SplitDirection

@Composable
fun SplitEditor(
    primaryPanel: Panel,
    secondaryPanel: Panel?,
    splitDirection: SplitDirection,
    primaryContent: String,
    secondaryContent: String,
    onPrimary: PanelCallbacks,
    onSecondary: PanelCallbacks,
    onSplit: (SplitDirection) -> Unit,
    onCloseSplit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (secondaryPanel == null) {
        PanelEditor(
            panel = primaryPanel,
            content = primaryContent,
            mode = onPrimary.mode,
            onToggleEdit = onPrimary.onToggleEdit,
            onTabSelect = onPrimary.onTabSelect,
            onTabClose = onPrimary.onTabClose,
            onTabReorder = onPrimary.onTabReorder,
            onContentChange = onPrimary.onContentChange,
            onSave = onPrimary.onSave,
            onSplit = onSplit,
            modifier = modifier,
        )
        return
    }

    when (splitDirection) {
        SplitDirection.HORIZONTAL -> Row(modifier = modifier) {
            PanelEditor(
                panel = primaryPanel,
                content = primaryContent,
                mode = onPrimary.mode,
                onToggleEdit = onPrimary.onToggleEdit,
                onTabSelect = onPrimary.onTabSelect,
                onTabClose = onPrimary.onTabClose,
                onTabReorder = onPrimary.onTabReorder,
                onContentChange = onPrimary.onContentChange,
                onSave = onPrimary.onSave,
                onSplit = onSplit,
                onCloseSplit = onCloseSplit,
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
            VerticalDivider()
            PanelEditor(
                panel = secondaryPanel,
                content = secondaryContent,
                mode = onSecondary.mode,
                onToggleEdit = onSecondary.onToggleEdit,
                onTabSelect = onSecondary.onTabSelect,
                onTabClose = onSecondary.onTabClose,
                onTabReorder = onSecondary.onTabReorder,
                onContentChange = onSecondary.onContentChange,
                onSave = onSecondary.onSave,
                onSplit = onSplit,
                onCloseSplit = onCloseSplit,
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
        }
        SplitDirection.VERTICAL -> Column(modifier = modifier) {
            PanelEditor(
                panel = primaryPanel,
                content = primaryContent,
                mode = onPrimary.mode,
                onToggleEdit = onPrimary.onToggleEdit,
                onTabSelect = onPrimary.onTabSelect,
                onTabClose = onPrimary.onTabClose,
                onTabReorder = onPrimary.onTabReorder,
                onContentChange = onPrimary.onContentChange,
                onSave = onPrimary.onSave,
                onSplit = onSplit,
                onCloseSplit = onCloseSplit,
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
            HorizontalDivider()
            PanelEditor(
                panel = secondaryPanel,
                content = secondaryContent,
                mode = onSecondary.mode,
                onToggleEdit = onSecondary.onToggleEdit,
                onTabSelect = onSecondary.onTabSelect,
                onTabClose = onSecondary.onTabClose,
                onTabReorder = onSecondary.onTabReorder,
                onContentChange = onSecondary.onContentChange,
                onSave = onSecondary.onSave,
                onSplit = onSplit,
                onCloseSplit = onCloseSplit,
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
        }
    }
}

data class PanelCallbacks(
    val onTabSelect: (String) -> Unit,
    val onTabClose: (String) -> Unit,
    val onTabReorder: (Int, Int) -> Unit,
    val onContentChange: (String) -> Unit,
    val onSave: (String) -> Unit,
    val mode: EditorMode = EditorMode.PREVIEW,
    val onToggleEdit: () -> Unit = {},
)
