package com.mynotepad.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mynotepad.editor.TextEditorState
import com.mynotepad.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var isDarkTheme by remember { mutableStateOf(true) }
    var showFindReplace by remember { mutableStateOf(false) }
    var showDirSearch by remember { mutableStateOf(false) }
    var showFileDiff by remember { mutableStateOf(false) }
    var showHexEditor by remember { mutableStateOf(false) }
    var showLineNumbers by remember { mutableStateOf(true) }
    var editorState = remember { TextEditorState() }
    var hexFilePath by remember { mutableStateOf("") }

    MaterialTheme(
        colorScheme = if (isDarkTheme) darkColorScheme() else lightColorScheme()
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // 菜单栏
                MainMenuBar(
                    editorState = editorState,
                    onNewFile = { editorState.newFile() },
                    onOpen = { editorState.openFile() },
                    onSave = { editorState.saveFile() },
                    onSaveAs = { editorState.saveFileAs() },
                    onUndo = { editorState.undo() },
                    onRedo = { editorState.redo() },
                    onFind = { showFindReplace = !showFindReplace },
                    onDirSearch = { showDirSearch = !showDirSearch },
                    onFileDiff = { showFileDiff = !showFileDiff },
                    onHexView = { 
                        hexFilePath = editorState.getCurrentFilePath() ?: ""
                        if (hexFilePath.isNotEmpty()) showHexEditor = !showHexEditor
                    },
                    onFormatJson = { editorState.formatJson() },
                    onFormatXml = { editorState.formatXml() },
                    onThemeToggle = { isDarkTheme = !isDarkTheme },
                    onToggleLineNumbers = { showLineNumbers = !showLineNumbers },
                    onSortLines = { editorState.sortLines(false) },
                    onSortLinesDesc = { editorState.sortLines(true) },
                    onRemoveDuplicates = { editorState.removeDuplicateLines() },
                    onReverseLines = { editorState.reverseLines() },
                    onUpperCase = { editorState.toUpperCase() },
                    onLowerCase = { editorState.toLowerCase() },
                    onCapitalize = { editorState.capitalize() },
                    onInvertCase = { editorState.invertCase() },
                    onIndent = { editorState.indent("    ") },
                    onUnindent = { editorState.unindent("    ") }
                )

                // 标签栏
                TabBar(
                    tabs = editorState.tabs,
                    activeTabIndex = editorState.activeTabIndex,
                    onTabClick = { editorState.switchTab(it) },
                    onTabClose = { editorState.closeTab(it) },
                    onNewTab = { editorState.newFile() }
                )

                // 查找替换栏
                if (showFindReplace) {
                    FindReplaceBar(editorState = editorState, onClose = { showFindReplace = false })
                }

                // 目录搜索
                if (showDirSearch) {
                    DirectorySearch(
                        onFileClick = { path, line -> editorState.openFileAtLine(path, line) },
                        onClose = { showDirSearch = false }
                    )
                }

                // 编辑器区域
                if (showHexEditor && hexFilePath.isNotEmpty()) {
                    HexEditor(
                        filePath = hexFilePath,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    EditorArea(
                        editorState = editorState,
                        showLineNumbers = showLineNumbers,
                        modifier = Modifier.weight(1f)
                    )
                }

                // 文件比较
                if (showFileDiff) {
                    FileDiffViewer(onClose = { showFileDiff = false })
                }

                // 状态栏
                StatusBar(editorState = editorState)
            }
        }
    }
}

@Composable
fun MainMenuBar(
    editorState: TextEditorState,
    onNewFile: () -> Unit,
    onOpen: () -> Unit,
    onSave: () -> Unit,
    onSaveAs: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onFind: () -> Unit,
    onDirSearch: () -> Unit,
    onFileDiff: () -> Unit,
    onHexView: () -> Unit,
    onFormatJson: () -> Unit,
    onFormatXml: () -> Unit,
    onThemeToggle: () -> Unit,
    onToggleLineNumbers: () -> Unit,
    onSortLines: () -> Unit,
    onSortLinesDesc: () -> Unit,
    onRemoveDuplicates: () -> Unit,
    onReverseLines: () -> Unit,
    onUpperCase: () -> Unit,
    onLowerCase: () -> Unit,
    onCapitalize: () -> Unit,
    onInvertCase: () -> Unit,
    onIndent: () -> Unit,
    onUnindent: () -> Unit
) {
    var showFile by remember { mutableStateOf(false) }
    var showEdit by remember { mutableStateOf(false) }
    var showFormat by remember { mutableStateOf(false) }
    var showLineOps by remember { mutableStateOf(false) }
    var showView by remember { mutableStateOf(false) }
    var showTools by remember { mutableStateOf(false) }

    Row(modifier = Modifier.fillMaxWidth().height(32.dp).padding(horizontal = 4.dp)) {
        // 文件
        Box {
            TextButton(onClick = { showFile = !showFile }, modifier = Modifier.height(28.dp)) { Text("文件") }
            DropdownMenu(expanded = showFile, onDismissRequest = { showFile = false }) {
                DropdownMenuItem(text = { Text("新建 Ctrl+N") }, onClick = { onNewFile(); showFile = false })
                DropdownMenuItem(text = { Text("打开 Ctrl+O") }, onClick = { onOpen(); showFile = false })
                HorizontalDivider()
                DropdownMenuItem(text = { Text("保存 Ctrl+S") }, onClick = { onSave(); showFile = false })
                DropdownMenuItem(text = { Text("另存为") }, onClick = { onSaveAs(); showFile = false })
            }
        }

        // 编辑
        Box {
            TextButton(onClick = { showEdit = !showEdit }, modifier = Modifier.height(28.dp)) { Text("编辑") }
            DropdownMenu(expanded = showEdit, onDismissRequest = { showEdit = false }) {
                DropdownMenuItem(text = { Text("撤销 Ctrl+Z") }, onClick = { onUndo(); showEdit = false })
                DropdownMenuItem(text = { Text("重做 Ctrl+Y") }, onClick = { onRedo(); showEdit = false })
                HorizontalDivider()
                DropdownMenuItem(text = { Text("查找 Ctrl+F") }, onClick = { onFind(); showEdit = false })
                DropdownMenuItem(text = { Text("在文件中查找") }, onClick = { onDirSearch(); showEdit = false })
            }
        }

        // 格式
        Box {
            TextButton(onClick = { showFormat = !showFormat }, modifier = Modifier.height(28.dp)) { Text("格式") }
            DropdownMenu(expanded = showFormat, onDismissRequest = { showFormat = false }) {
                DropdownMenuItem(text = { Text("转大写") }, onClick = { onUpperCase(); showFormat = false })
                DropdownMenuItem(text = { Text("转小写") }, onClick = { onLowerCase(); showFormat = false })
                DropdownMenuItem(text = { Text("首字母大写") }, onClick = { onCapitalize(); showFormat = false })
                DropdownMenuItem(text = { Text("大小写反转") }, onClick = { onInvertCase(); showFormat = false })
                HorizontalDivider()
                DropdownMenuItem(text = { Text("增加缩进") }, onClick = { onIndent(); showFormat = false })
                DropdownMenuItem(text = { Text("减少缩进") }, onClick = { onUnindent(); showFormat = false })
                HorizontalDivider()
                DropdownMenuItem(text = { Text("格式化 JSON") }, onClick = { onFormatJson(); showFormat = false })
                DropdownMenuItem(text = { Text("格式化 XML") }, onClick = { onFormatXml(); showFormat = false })
            }
        }

        // 行操作
        Box {
            TextButton(onClick = { showLineOps = !showLineOps }, modifier = Modifier.height(28.dp)) { Text("行操作") }
            DropdownMenu(expanded = showLineOps, onDismissRequest = { showLineOps = false }) {
                DropdownMenuItem(text = { Text("排序(升序)") }, onClick = { onSortLines(); showLineOps = false })
                DropdownMenuItem(text = { Text("排序(降序)") }, onClick = { onSortLinesDesc(); showLineOps = false })
                DropdownMenuItem(text = { Text("去除重复行") }, onClick = { onRemoveDuplicates(); showLineOps = false })
                DropdownMenuItem(text = { Text("反转行序") }, onClick = { onReverseLines(); showLineOps = false })
            }
        }

        // 视图
        Box {
            TextButton(onClick = { showView = !showView }, modifier = Modifier.height(28.dp)) { Text("视图") }
            DropdownMenu(expanded = showView, onDismissRequest = { showView = false }) {
                DropdownMenuItem(text = { Text("切换主题") }, onClick = { onThemeToggle(); showView = false })
                DropdownMenuItem(text = { Text("行号") }, onClick = { onToggleLineNumbers(); showView = false })
                DropdownMenuItem(text = { Text("十六进制视图") }, onClick = { onHexView(); showView = false })
            }
        }

        // 工具
        Box {
            TextButton(onClick = { showTools = !showTools }, modifier = Modifier.height(28.dp)) { Text("工具") }
            DropdownMenu(expanded = showTools, onDismissRequest = { showTools = false }) {
                DropdownMenuItem(text = { Text("文件比较") }, onClick = { onFileDiff(); showTools = false })
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        if (editorState.useRust) {
            Text("⚡ Rust加速", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 8.dp, top = 6.dp))
        }
    }
}
