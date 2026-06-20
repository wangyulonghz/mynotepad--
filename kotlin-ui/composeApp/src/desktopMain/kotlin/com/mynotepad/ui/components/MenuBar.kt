package com.mynotepad.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mynotepad.editor.TextEditorState

@Composable
fun MenuBar(
    editorState: TextEditorState,
    onNewFile: () -> Unit,
    onOpen: () -> Unit,
    onSave: () -> Unit,
    onSaveAs: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onFind: () -> Unit,
    onThemeToggle: () -> Unit,
    onToggleLineNumbers: () -> Unit
) {
    var showFile by remember { mutableStateOf(false) }
    var showEdit by remember { mutableStateOf(false) }
    var showView by remember { mutableStateOf(false) }
    var showFormat by remember { mutableStateOf(false) }
    var showLineOps by remember { mutableStateOf(false) }

    Row(modifier = Modifier.fillMaxWidth().height(32.dp).padding(horizontal = 4.dp)) {
        // File菜单
        Box {
            TextButton(onClick = { showFile = !showFile }, modifier = Modifier.height(28.dp)) {
                Text("文件")
            }
            DropdownMenu(expanded = showFile, onDismissRequest = { showFile = false }) {
                DropdownMenuItem(text = { Text("新建 Ctrl+N") }, onClick = { onNewFile(); showFile = false }, leadingIcon = { Icon(Icons.Default.Add, null) })
                DropdownMenuItem(text = { Text("打开 Ctrl+O") }, onClick = { onOpen(); showFile = false }, leadingIcon = { Icon(Icons.Default.FolderOpen, null) })
                HorizontalDivider()
                DropdownMenuItem(text = { Text("保存 Ctrl+S") }, onClick = { onSave(); showFile = false }, leadingIcon = { Icon(Icons.Default.Save, null) })
                DropdownMenuItem(text = { Text("另存为 Ctrl+Shift+S") }, onClick = { onSaveAs(); showFile = false }, leadingIcon = { Icon(Icons.Default.SaveAs, null) })
            }
        }

        // Edit菜单
        Box {
            TextButton(onClick = { showEdit = !showEdit }, modifier = Modifier.height(28.dp)) {
                Text("编辑")
            }
            DropdownMenu(expanded = showEdit, onDismissRequest = { showEdit = false }) {
                DropdownMenuItem(text = { Text("撤销 Ctrl+Z") }, onClick = { onUndo(); showEdit = false }, leadingIcon = { Icon(Icons.Default.Undo, null) })
                DropdownMenuItem(text = { Text("重做 Ctrl+Y") }, onClick = { onRedo(); showEdit = false }, leadingIcon = { Icon(Icons.Default.Redo, null) })
                HorizontalDivider()
                DropdownMenuItem(text = { Text("查找 Ctrl+F") }, onClick = { onFind(); showEdit = false }, leadingIcon = { Icon(Icons.Default.FindReplace, null) })
            }
        }

        // Format菜单
        Box {
            TextButton(onClick = { showFormat = !showFormat }, modifier = Modifier.height(28.dp)) {
                Text("格式")
            }
            DropdownMenu(expanded = showFormat, onDismissRequest = { showFormat = false }) {
                DropdownMenuItem(text = { Text("转大写") }, onClick = { editorState.toUpperCase(); showFormat = false })
                DropdownMenuItem(text = { Text("转小写") }, onClick = { editorState.toLowerCase(); showFormat = false })
                DropdownMenuItem(text = { Text("首字母大写") }, onClick = { editorState.capitalize(); showFormat = false })
                DropdownMenuItem(text = { Text("大小写反转") }, onClick = { editorState.invertCase(); showFormat = false })
            }
        }

        // Line菜单
        Box {
            TextButton(onClick = { showLineOps = !showLineOps }, modifier = Modifier.height(28.dp)) {
                Text("行操作")
            }
            DropdownMenu(expanded = showLineOps, onDismissRequest = { showLineOps = false }) {
                DropdownMenuItem(text = { Text("排序(升序)") }, onClick = { editorState.sortLines(false); showLineOps = false })
                DropdownMenuItem(text = { Text("排序(降序)") }, onClick = { editorState.sortLines(true); showLineOps = false })
                DropdownMenuItem(text = { Text("去除重复行") }, onClick = { editorState.removeDuplicateLines(); showLineOps = false })
                DropdownMenuItem(text = { Text("反转行序") }, onClick = { editorState.reverseLines(); showLineOps = false })
            }
        }

        // View菜单
        Box {
            TextButton(onClick = { showView = !showView }, modifier = Modifier.height(28.dp)) {
                Text("视图")
            }
            DropdownMenu(expanded = showView, onDismissRequest = { showView = false }) {
                DropdownMenuItem(text = { Text("切换主题") }, onClick = { onThemeToggle(); showView = false }, leadingIcon = { Icon(Icons.Default.DarkMode, null) })
                DropdownMenuItem(text = { Text("行号") }, onClick = { onToggleLineNumbers(); showView = false }, leadingIcon = { Icon(Icons.Default.Numbers, null) })
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Rust状态指示
        if (editorState.useRust) {
            Text(
                "⚡ Rust加速",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 8.dp, top = 6.dp)
            )
        }
    }
}
