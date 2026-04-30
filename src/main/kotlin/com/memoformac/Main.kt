package com.memoformac

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Divider
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import java.awt.Desktop
import java.io.File
import java.net.URI
import java.nio.file.Files
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Properties
import java.util.UUID
import javax.swing.JFileChooser
import kotlinx.coroutines.delay

private const val APP_NAME = "MemoForMac"
private const val APP_VERSION = "1.0.2"
private val UPDATE_URL =
    System.getProperty("memoformac.updateUrl")
        ?: System.getenv("MEMOFORMAC_UPDATE_URL")
        ?: "https://github.com/HannaYang116/mission--ai-builder--memo-app/releases"

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = APP_NAME,
        state = rememberWindowState(width = 1120.dp, height = 760.dp),
    ) {
        MemoForMacApp()
    }
}

@Composable
private fun MemoForMacApp() {
    val settingsStore = remember { SettingsStore() }
    var settings by remember { mutableStateOf(settingsStore.load()) }
    val repository = remember(settings.storagePath) { MemoRepository(File(settings.storagePath)) }
    val memos = remember(settings.storagePath) {
        mutableStateListOf<Memo>().apply {
            addAll(repository.loadAll())
            if (isEmpty()) {
                val memo = Memo.new(title = "Welcome to MemoForMac")
                add(memo)
                repository.save(memo)
            }
        }
    }

    var selectedId by remember(settings.storagePath) { mutableStateOf(memos.firstOrNull()?.id) }
    var search by remember { mutableStateOf("") }
    var sortField by remember { mutableStateOf(SortField.Time) }
    var ascending by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var pendingDeleteMemo by remember { mutableStateOf<Memo?>(null) }
    var linkedPaneId by remember { mutableStateOf<String?>(null) }
    val poppedOutMemoIds = remember { mutableStateListOf<String>() }

    val selectedMemo = memos.firstOrNull { it.id == selectedId } ?: memos.firstOrNull()
    val linkedPaneMemo = memos.firstOrNull { it.id == linkedPaneId && it.id != selectedMemo?.id }
    val palette = settings.theme.palette
    val saveMemo: (Memo) -> Unit = { updated ->
        val withTime = updated.copy(updatedAt = Instant.now().toEpochMilli())
        val index = memos.indexOfFirst { it.id == withTime.id }
        if (index >= 0) {
            memos[index] = withTime
        }
        repository.save(withTime)
    }
    val openLinkedMemo: (Memo) -> Unit = { linked ->
        if (linked.id != selectedMemo?.id) {
            linkedPaneId = linked.id
        }
    }
    val popOutMemo: (Memo) -> Unit = { linked ->
        if (linked.id !in poppedOutMemoIds) {
            poppedOutMemoIds.add(linked.id)
        }
    }
    val deleteMemo: (Memo) -> Unit = { memo ->
        repository.delete(memo)
        memos.removeAll { it.id == memo.id }
        poppedOutMemoIds.remove(memo.id)
        if (linkedPaneId == memo.id) {
            linkedPaneId = null
        }
        if (selectedId == memo.id) {
            selectedId = memos.firstOrNull()?.id
        }
    }

    MaterialTheme(
        colors = MaterialTheme.colors.copy(
            primary = palette.primary,
            primaryVariant = palette.primaryDark,
            secondary = palette.accent,
            surface = palette.card,
            background = palette.background,
            onPrimary = Color.White,
            onSurface = palette.text,
            onBackground = palette.text,
            onSecondary = palette.text,
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = palette.background) {
            Row(Modifier.fillMaxSize()) {
                Sidebar(
                    memos = memos
                        .filter { memo ->
                            search.isBlank() ||
                                memo.title.contains(search, ignoreCase = true) ||
                                memo.content.contains(search, ignoreCase = true)
                        }
                        .sortedWith(memoComparator(sortField, ascending)),
                    selectedId = selectedMemo?.id,
                    search = search,
                    sortField = sortField,
                    ascending = ascending,
                    showSortMenu = showSortMenu,
                    palette = palette,
                    onSearchChange = { search = it },
                    onSortMenuChange = { showSortMenu = it },
                    onSortFieldChange = {
                        sortField = it
                        showSortMenu = false
                    },
                    onToggleDirection = { ascending = !ascending },
                    onSelect = { selectedId = it },
                    onNewMemo = {
                        val memo = Memo.new()
                        memos.add(0, memo)
                        repository.save(memo)
                        selectedId = memo.id
                        linkedPaneId = null
                    },
                    onChooseStorage = {
                        chooseStorageDirectory(File(settings.storagePath))?.let { chosen ->
                            settings = settings.copy(storagePath = chosen.absolutePath)
                            settingsStore.save(settings)
                        }
                    },
                    onDeleteRequest = { pendingDeleteMemo = it },
                )

                Divider(Modifier.fillMaxHeight().width(1.dp), color = palette.border)

                Row(Modifier.weight(1f).fillMaxHeight().background(palette.paper)) {
                    EditorPane(
                        memo = selectedMemo,
                        allMemos = memos,
                        palette = palette,
                        settings = settings,
                        modifier = Modifier.weight(if (linkedPaneMemo == null) 1f else 0.52f).fillMaxHeight(),
                        onSave = saveMemo,
                        onOpenLinkedMemo = openLinkedMemo,
                        onPopOutMemo = popOutMemo,
                        onFontSizeChange = {
                            settings = settings.copy(fontSize = it.coerceIn(12, 32))
                            settingsStore.save(settings)
                        },
                        onShowSettings = { showSettings = true },
                    )

                    if (linkedPaneMemo != null) {
                        Divider(Modifier.fillMaxHeight().width(1.dp), color = palette.border)
                        EditorPane(
                            memo = linkedPaneMemo,
                            allMemos = memos,
                            palette = palette,
                            settings = settings,
                            modifier = Modifier.weight(0.48f).fillMaxHeight(),
                            compact = true,
                            onSave = saveMemo,
                            onOpenLinkedMemo = openLinkedMemo,
                            onPopOutMemo = popOutMemo,
                            onFontSizeChange = {
                                settings = settings.copy(fontSize = it.coerceIn(12, 32))
                                settingsStore.save(settings)
                            },
                            onShowSettings = { showSettings = true },
                            onClose = { linkedPaneId = null },
                        )
                    }
                }
            }
        }

        if (showSettings) {
            SettingsDialog(
                settings = settings,
                palette = palette,
                onDismiss = { showSettings = false },
                onChange = {
                    settings = it
                    settingsStore.save(it)
                },
            )
        }

        pendingDeleteMemo?.let { memo ->
            DeleteMemoDialog(
                memo = memo,
                palette = palette,
                onDismiss = { pendingDeleteMemo = null },
                onConfirm = {
                    deleteMemo(memo)
                    pendingDeleteMemo = null
                },
            )
        }

        poppedOutMemoIds.toList().forEach { memoId ->
            val memo = memos.firstOrNull { it.id == memoId }
            if (memo != null) {
                Window(
                    onCloseRequest = { poppedOutMemoIds.remove(memoId) },
                    title = memo.title.ifBlank { "Untitled" },
                    state = rememberWindowState(width = 680.dp, height = 720.dp),
                ) {
                    MaterialTheme(
                        colors = MaterialTheme.colors.copy(
                            primary = palette.primary,
                            primaryVariant = palette.primaryDark,
                            secondary = palette.accent,
                            surface = palette.card,
                            background = palette.background,
                            onPrimary = Color.White,
                            onSurface = palette.text,
                            onBackground = palette.text,
                            onSecondary = palette.text,
                        )
                    ) {
                        EditorPane(
                            memo = memo,
                            allMemos = memos,
                            palette = palette,
                            settings = settings,
                            modifier = Modifier.fillMaxSize(),
                            compact = true,
                            externalWindow = true,
                            onSave = saveMemo,
                            onOpenLinkedMemo = openLinkedMemo,
                            onPopOutMemo = popOutMemo,
                            onFontSizeChange = {
                                settings = settings.copy(fontSize = it.coerceIn(12, 32))
                                settingsStore.save(settings)
                            },
                            onShowSettings = { showSettings = true },
                            onClose = { poppedOutMemoIds.remove(memoId) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Sidebar(
    memos: List<Memo>,
    selectedId: String?,
    search: String,
    sortField: SortField,
    ascending: Boolean,
    showSortMenu: Boolean,
    palette: AppPalette,
    onSearchChange: (String) -> Unit,
    onSortMenuChange: (Boolean) -> Unit,
    onSortFieldChange: (SortField) -> Unit,
    onToggleDirection: () -> Unit,
    onSelect: (String) -> Unit,
    onNewMemo: () -> Unit,
    onChooseStorage: () -> Unit,
    onDeleteRequest: (Memo) -> Unit,
) {
    Column(
        Modifier
            .width(330.dp)
            .fillMaxHeight()
            .background(palette.sidebar)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = search,
                onValueChange = onSearchChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = TextStyle(color = palette.text),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = palette.muted) },
                placeholder = { Text("Search", color = palette.placeholder) },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    textColor = palette.text,
                    cursorColor = palette.primary,
                    focusedBorderColor = palette.primary,
                    unfocusedBorderColor = palette.border,
                    focusedLabelColor = palette.primary,
                    backgroundColor = palette.card,
                ),
                shape = RoundedCornerShape(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = onChooseStorage,
                modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(palette.control),
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = "Storage Location", tint = palette.text)
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box {
                Button(
                    onClick = { onSortMenuChange(true) },
                    modifier = Modifier.height(44.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = palette.control,
                        contentColor = palette.text,
                    )
                ) {
                    Text(if (sortField == SortField.Time) "Updated" else "Title")
                }
                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { onSortMenuChange(false) },
                ) {
                    DropdownMenuItem(onClick = { onSortFieldChange(SortField.Time) }) {
                        Text("Updated", color = palette.text)
                    }
                    DropdownMenuItem(onClick = { onSortFieldChange(SortField.Name) }) {
                        Text("Title", color = palette.text)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.control)
                    .clickable(onClick = onToggleDirection),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(16.dp)) {
                    rotate(if (ascending) 180f else 0f) {
                        drawRoundRect(
                            color = palette.text,
                            topLeft = Offset(size.width * 0.12f, size.height * 0.18f),
                            size = Size(size.width * 0.76f, size.height * 0.18f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.6f, 2.6f),
                        )
                        val triangle = Path().apply {
                            moveTo(size.width * 0.16f, size.height * 0.36f)
                            quadraticTo(size.width * 0.5f, size.height * 0.92f, size.width * 0.84f, size.height * 0.36f)
                            close()
                        }
                        drawPath(triangle, palette.text)
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = onNewMemo,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(backgroundColor = palette.primary, contentColor = Color.White)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(6.dp))
                Text("New", color = Color.White)
            }
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(memos, key = { it.id }) { memo ->
                MemoListItem(
                    memo = memo,
                    selected = memo.id == selectedId,
                    palette = palette,
                    onClick = { onSelect(memo.id) },
                    onDeleteRequest = { onDeleteRequest(memo) },
                )
            }
        }
    }
}

@Composable
private fun MemoListItem(
    memo: Memo,
    selected: Boolean,
    palette: AppPalette,
    onClick: () -> Unit,
    onDeleteRequest: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) palette.selected else palette.card)
            .border(1.dp, if (selected) palette.primary else palette.border, shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = memo.title.ifBlank { "Untitled" },
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = palette.text,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = memo.content.lineSequence().firstOrNull().orEmpty(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = palette.muted,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(formatDate(memo.updatedAt), color = palette.muted, fontSize = 11.sp)
        }
        Spacer(Modifier.width(8.dp))
        IconButton(
            onClick = onDeleteRequest,
            modifier = Modifier.size(34.dp),
        ) {
            Icon(Icons.Default.Delete, contentDescription = "Delete Memo", tint = palette.muted, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun EditorPane(
    memo: Memo?,
    allMemos: List<Memo>,
    palette: AppPalette,
    settings: AppSettings,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    externalWindow: Boolean = false,
    onSave: (Memo) -> Unit,
    onOpenLinkedMemo: (Memo) -> Unit,
    onPopOutMemo: (Memo) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onShowSettings: () -> Unit,
    onClose: (() -> Unit)? = null,
) {
    Column(modifier.background(palette.paper)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                if (externalWindow) memo?.title?.ifBlank { "Untitled" } ?: APP_NAME else APP_NAME,
                color = palette.text,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 16.sp else 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.weight(1f))
            if (!compact) {
                IconButton(onClick = { onFontSizeChange(settings.fontSize - 1) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Smaller Text", tint = palette.text)
                }
                Text("${settings.fontSize}sp", color = palette.muted)
                IconButton(onClick = { onFontSizeChange(settings.fontSize + 1) }) {
                    Icon(Icons.Default.Add, contentDescription = "Larger Text", tint = palette.text)
                }
                IconButton(onClick = onShowSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = palette.text)
                }
            }
            if (onClose != null) {
                TextButton(onClick = onClose) {
                    Text("Close", color = palette.primary)
                }
            }
        }
        Divider(color = palette.border)

        if (memo == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Select New to start writing.", color = palette.muted)
            }
            return
        }

        var title by remember(memo.id) { mutableStateOf(memo.title) }
        var content by remember(memo.id) { mutableStateOf(memo.content) }
        val linkedMemos = remember(content, allMemos) { linkedMemosIn(content, allMemos, memo.id) }

        LaunchedEffect(title, content, memo.id) {
            delay(450)
            val updated = memo.copy(title = title, content = content)
            onSave(updated)
        }

        Column(Modifier.fillMaxSize().padding(28.dp)) {
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = TextStyle(
                    color = palette.text,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                ),
                cursorBrush = SolidColor(palette.primary),
                decorationBox = { inner ->
                    if (title.isBlank()) {
                        Text("Title", color = palette.placeholder, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    }
                    inner()
                }
            )
            Spacer(Modifier.height(14.dp))
            if (linkedMemos.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    linkedMemos.take(6).forEach { linked ->
                        MemoLinkChip(
                            memo = linked,
                            palette = palette,
                            onOpen = { onOpenLinkedMemo(linked) },
                            onPopOut = { onPopOutMemo(linked) },
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.editorBox)
                    .border(1.dp, palette.border, RoundedCornerShape(24.dp))
                    .padding(22.dp)
            ) {
                LinedEditor(
                    value = content,
                    onValueChange = { content = it },
                    template = settings.template,
                    fontSize = settings.fontSize,
                    palette = palette,
                    allMemos = allMemos,
                    currentMemoId = memo.id,
                    onOpenLinkedMemo = onOpenLinkedMemo,
                )
            }
        }
    }
}

@Composable
private fun MemoLinkChip(memo: Memo, palette: AppPalette, onOpen: () -> Unit, onPopOut: () -> Unit) {
    var draggedFar by remember(memo.id) { mutableStateOf(false) }
    Text(
        text = memo.title.ifBlank { "Untitled" },
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.linkBackground)
            .border(1.dp, palette.primary, RoundedCornerShape(18.dp))
            .pointerInput(memo.id) {
                var totalDrag = 0f
                detectDragGestures(
                    onDragStart = {
                        totalDrag = 0f
                        draggedFar = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        totalDrag += kotlin.math.abs(dragAmount.x) + kotlin.math.abs(dragAmount.y)
                        if (totalDrag > 180f) {
                            draggedFar = true
                        }
                    },
                    onDragEnd = {
                        if (draggedFar) {
                            onPopOut()
                        }
                    },
                )
            }
            .clickable(onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        color = palette.linkText,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun LinedEditor(
    value: String,
    onValueChange: (String) -> Unit,
    template: PaperTemplate,
    fontSize: Int,
    palette: AppPalette,
    allMemos: List<Memo>,
    currentMemoId: String,
    onOpenLinkedMemo: (Memo) -> Unit,
) {
    val lineHeight = when (template) {
        PaperTemplate.Blank -> (fontSize + 8).sp
        PaperTemplate.RegularLines -> (fontSize + 12).sp
    }
    val lineStep = when (template) {
        PaperTemplate.Blank -> 0.dp
        PaperTemplate.RegularLines -> (fontSize + 12).dp
    }
    val linkRanges = remember(value, allMemos) { linkedMemoRanges(value, allMemos, currentMemoId) }
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    Box(Modifier.fillMaxSize()) {
        if (template != PaperTemplate.Blank) {
            Canvas(Modifier.fillMaxSize()) {
                val step = lineStep.toPx()
                var y = step
                while (y < size.height) {
                    drawLine(
                        color = palette.line,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f,
                    )
                    y += step
                }
            }
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = if (template == PaperTemplate.RegularLines) 4.dp else 0.dp)
                .pointerInput(value, linkRanges) {
                    detectTapGestures { position ->
                        val layout = layoutResult ?: return@detectTapGestures
                        val offset = layout.getOffsetForPosition(position)
                        val linkedMemo = linkRanges.firstOrNull { offset in it.range }?.memo
                        if (linkedMemo != null) {
                            onOpenLinkedMemo(linkedMemo)
                        }
                    }
                },
            textStyle = TextStyle(
                color = palette.text,
                fontSize = fontSize.sp,
                lineHeight = lineHeight,
            ),
            cursorBrush = SolidColor(palette.primary),
            onTextLayout = { layoutResult = it },
            visualTransformation = LinkVisualTransformation(linkRanges, palette),
            decorationBox = { inner ->
                if (value.isBlank()) {
                    Text("Start writing. Use [[Memo title]] to link another memo.", color = palette.placeholder, fontSize = fontSize.sp)
                }
                inner()
            }
        )
    }
}

@Composable
private fun DeleteMemoDialog(
    memo: Memo,
    palette: AppPalette,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Memo?", color = palette.text) },
        text = {
            Text(
                "This will permanently delete \"${memo.title.ifBlank { "Untitled" }}\". This action cannot be undone.",
                color = palette.muted,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(backgroundColor = palette.primary, contentColor = Color.White),
            ) {
                Text("Delete", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = palette.primary)
            }
        },
        backgroundColor = palette.card,
    )
}

@Composable
private fun SettingsDialog(
    settings: AppSettings,
    palette: AppPalette,
    onDismiss: () -> Unit,
    onChange: (AppSettings) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Settings", color = palette.text) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column {
                    Text("Theme Color", color = palette.text, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeColor.entries.forEach { theme ->
                            SettingChip(
                                text = theme.label,
                                selected = settings.theme == theme,
                                palette = palette,
                                onClick = { onChange(settings.copy(theme = theme)) },
                            )
                        }
                    }
                }
                Column {
                    Text("Template", color = palette.text, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PaperTemplate.entries.forEach { template ->
                            SettingChip(
                                text = template.label,
                                selected = settings.template == template,
                                palette = palette,
                                onClick = { onChange(settings.copy(template = template)) },
                            )
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Version $APP_VERSION", color = palette.muted)
                    Button(
                        onClick = ::openUpdatePage,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(backgroundColor = palette.primary, contentColor = Color.White),
                    ) {
                        Text("Check for Updates", color = Color.White)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = palette.primary) }
        },
        backgroundColor = palette.card,
    )
}

@Composable
private fun SettingChip(text: String, selected: Boolean, palette: AppPalette, onClick: () -> Unit) {
    Text(
        text = text,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) palette.primary else palette.control)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        color = if (selected) Color.White else palette.text,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
    )
}

private data class Memo(
    val id: String,
    val title: String,
    val content: String,
    val createdAt: Long,
    val updatedAt: Long,
) {
    companion object {
        fun new(title: String = ""): Memo {
            val now = Instant.now().toEpochMilli()
            return Memo(
                id = "${now}-${UUID.randomUUID()}",
                title = title,
                content = "",
                createdAt = now,
                updatedAt = now,
            )
        }
    }
}

private data class LinkedMemoRange(
    val range: IntRange,
    val memo: Memo,
)

private class LinkVisualTransformation(
    private val links: List<LinkedMemoRange>,
    private val palette: AppPalette,
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val builder = AnnotatedString.Builder(text)
        links.forEach { link ->
            val start = link.range.first.coerceIn(0, text.length)
            val end = (link.range.last + 1).coerceIn(start, text.length)
            builder.addStyle(
                SpanStyle(
                    color = palette.linkText,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                ),
                start,
                end,
            )
        }
        return TransformedText(builder.toAnnotatedString(), OffsetMapping.Identity)
    }
}

private data class AppSettings(
    val theme: ThemeColor = ThemeColor.Blue,
    val template: PaperTemplate = PaperTemplate.RegularLines,
    val fontSize: Int = 17,
    val storagePath: String = defaultMemoDirectory().absolutePath,
)

private enum class SortField {
    Time,
    Name,
}

private enum class ThemeColor(val label: String, val palette: AppPalette) {
    Pink(
        "Pink",
        AppPalette(
            primary = Color(0xFFE64E86),
            primaryDark = Color(0xFFB72D63),
            accent = Color(0xFFFF8AB4),
            background = Color(0xFFFFF7FA),
            sidebar = Color(0xFFFFEEF5),
            paper = Color(0xFFFFFBFD),
            card = Color.White,
            selected = Color(0xFFFFDCEB),
            control = Color(0xFFFFE4EF),
            border = Color(0xFFF3B7CC),
            line = Color(0xFFF4C9D8),
            editorBox = Color(0xFFFFF7FB),
            linkBackground = Color(0xFFFFE1EE),
            linkText = Color(0xFF8F1E51),
            text = Color(0xFF3A1730),
            muted = Color(0xFF7E6470),
            placeholder = Color(0xFFB895A4),
        )
    ),
    Blue(
        "Blue",
        AppPalette(
            primary = Color(0xFF3478F6),
            primaryDark = Color(0xFF1554C0),
            accent = Color(0xFF72A5FF),
            background = Color(0xFFF5F8FF),
            sidebar = Color(0xFFEAF1FF),
            paper = Color(0xFFFCFDFF),
            card = Color.White,
            selected = Color(0xFFDDE9FF),
            control = Color(0xFFE0EAFF),
            border = Color(0xFFC5D4F2),
            line = Color(0xFFD8E2F7),
            editorBox = Color(0xFFF7FAFF),
            linkBackground = Color(0xFFDCE8FF),
            linkText = Color(0xFF173F91),
            text = Color(0xFF102348),
            muted = Color(0xFF657086),
            placeholder = Color(0xFF9AA7BD),
        )
    ),
    Yellow(
        "Yellow",
        AppPalette(
            primary = Color(0xFFE2A900),
            primaryDark = Color(0xFFAC7B00),
            accent = Color(0xFFFFCE45),
            background = Color(0xFFFFFBED),
            sidebar = Color(0xFFFFF3C8),
            paper = Color(0xFFFFFDF7),
            card = Color.White,
            selected = Color(0xFFFFE7A3),
            control = Color(0xFFFFECC0),
            border = Color(0xFFE8D28D),
            line = Color(0xFFEADFB7),
            editorBox = Color(0xFFFFFAE8),
            linkBackground = Color(0xFFFFE8A1),
            linkText = Color(0xFF735000),
            text = Color(0xFF40320A),
            muted = Color(0xFF756A4F),
            placeholder = Color(0xFFA99A71),
        )
    ),
}

private enum class PaperTemplate(val label: String) {
    Blank("Blank"),
    RegularLines("Ruled"),
}

private data class AppPalette(
    val primary: Color,
    val primaryDark: Color,
    val accent: Color,
    val background: Color,
    val sidebar: Color,
    val paper: Color,
    val card: Color,
    val selected: Color,
    val control: Color,
    val border: Color,
    val line: Color,
    val editorBox: Color,
    val linkBackground: Color,
    val linkText: Color,
    val text: Color,
    val muted: Color,
    val placeholder: Color,
)

private class MemoRepository(private val directory: File) {
    init {
        Files.createDirectories(directory.toPath())
    }

    fun loadAll(): List<Memo> = directory
        .listFiles { file -> file.isFile && file.extension == "properties" && file.name != "settings.properties" }
        .orEmpty()
        .mapNotNull(::loadMemo)
        .sortedByDescending { it.updatedAt }

    fun save(memo: Memo) {
        Files.createDirectories(directory.toPath())
        val properties = Properties().apply {
            setProperty("id", memo.id)
            setProperty("title", memo.title)
            setProperty("content", memo.content)
            setProperty("createdAt", memo.createdAt.toString())
            setProperty("updatedAt", memo.updatedAt.toString())
        }
        memoFile(memo.id).outputStream().use { properties.store(it, APP_NAME) }
    }

    fun delete(memo: Memo) {
        Files.deleteIfExists(memoFile(memo.id).toPath())
    }

    private fun loadMemo(file: File): Memo? = runCatching {
        val properties = Properties()
        file.inputStream().use(properties::load)
        Memo(
            id = properties.getProperty("id") ?: file.nameWithoutExtension,
            title = properties.getProperty("title").orEmpty(),
            content = properties.getProperty("content").orEmpty(),
            createdAt = properties.getProperty("createdAt")?.toLongOrNull() ?: file.lastModified(),
            updatedAt = properties.getProperty("updatedAt")?.toLongOrNull() ?: file.lastModified(),
        )
    }.getOrNull()

    private fun memoFile(id: String): File = File(directory, "${id.replace('/', '_')}.properties")
}

private class SettingsStore {
    private val file = File(defaultAppSupportDirectory(), "settings.properties")

    fun load(): AppSettings = runCatching {
        val properties = Properties()
        if (!file.exists()) return AppSettings()
        file.inputStream().use(properties::load)
        AppSettings(
            theme = properties.getProperty("theme")?.let(::enumValueOfOrNull) ?: ThemeColor.Blue,
            template = properties.getProperty("template")?.let(::enumValueOfOrNull) ?: PaperTemplate.RegularLines,
            fontSize = properties.getProperty("fontSize")?.toIntOrNull()?.let { it.coerceIn(12, 32) } ?: 17,
            storagePath = properties.getProperty("storagePath") ?: defaultMemoDirectory().absolutePath,
        )
    }.getOrElse { AppSettings() }

    fun save(settings: AppSettings) {
        Files.createDirectories(file.parentFile.toPath())
        val properties = Properties().apply {
            setProperty("theme", settings.theme.name)
            setProperty("template", settings.template.name)
            setProperty("fontSize", settings.fontSize.toString())
            setProperty("storagePath", settings.storagePath)
        }
        file.outputStream().use { properties.store(it, APP_NAME) }
    }
}

private inline fun <reified T : Enum<T>> enumValueOfOrNull(name: String): T? =
    enumValues<T>().firstOrNull { it.name == name }

private fun memoComparator(sortField: SortField, ascending: Boolean): Comparator<Memo> {
    val comparator = when (sortField) {
        SortField.Time -> compareBy<Memo> { it.updatedAt }
        SortField.Name -> compareBy<Memo> { it.title.lowercase().ifBlank { "untitled" } }
    }
    return if (ascending) comparator else comparator.reversed()
}

private fun chooseStorageDirectory(current: File): File? {
    val chooser = JFileChooser(current).apply {
        dialogTitle = "Choose Memo Storage Location"
        fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
        isAcceptAllFileFilterUsed = false
    }
    return if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null
}

private fun linkedMemosIn(content: String, memos: List<Memo>, currentMemoId: String): List<Memo> =
    linkedMemoRanges(content, memos, currentMemoId)
        .map { it.memo }
        .distinctBy { it.id }

private fun linkedMemoRanges(content: String, memos: List<Memo>, currentMemoId: String): List<LinkedMemoRange> {
    val byTitle = memos
        .filter { it.id != currentMemoId && it.title.isNotBlank() }
        .associateBy { it.title.trim().lowercase() }

    return memoLinkPattern.findAll(content).mapNotNull { match ->
        val title = match.groupValues[1].trim()
        val memo = byTitle[title.lowercase()] ?: return@mapNotNull null
        LinkedMemoRange(match.range, memo)
    }.toList()
}

private val memoLinkPattern = Regex("""\[\[([^\]]+)]]""")

private fun openUpdatePage() {
    runCatching {
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(URI(UPDATE_URL))
        }
    }
}

private fun formatDate(epochMillis: Long): String {
    val formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm").withZone(ZoneId.systemDefault())
    return formatter.format(Instant.ofEpochMilli(epochMillis))
}

private fun defaultAppSupportDirectory(): File {
    val home = System.getProperty("user.home")
    return File(home, "Library/Application Support/$APP_NAME")
}

private fun defaultMemoDirectory(): File = File(defaultAppSupportDirectory(), "Memos")
