package com.mynotepad.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mynotepad.editor.TextEditorState

@Composable
fun FindReplaceBar(
    editorState: TextEditorState,
    onClose: () -> Unit
) {
    var findText by remember { mutableStateOf("") }
    var replaceText by remember { mutableStateOf("") }
    var caseSensitive by remember { mutableStateOf(false) }
    var wholeWord by remember { mutableStateOf(false) }
    var useRegex by remember { mutableStateOf(false) }
    var showReplace by remember { mutableStateOf(false) }
    var matchCount by remember { mutableIntStateOf(0) }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // 查找行
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = findText,
                    onValueChange = {
                        findText = it
                        editorState.find(it, caseSensitive, wholeWord, useRegex)
                        matchCount = editorState.searchResults.size
                    },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("查找...") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall
                )

                Text("${matchCount}个结果", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                IconButton(onClick = {
                    editorState.find(findText, caseSensitive, wholeWord, useRegex)
                    matchCount = editorState.searchResults.size
                }, modifier = Modifier.size(32.dp)) {
                    Text("↓", style = MaterialTheme.typography.bodyMedium)
                }

                IconButton(onClick = { showReplace = !showReplace }, modifier = Modifier.size(32.dp)) {
                    Text("替换", style = MaterialTheme.typography.bodySmall)
                }

                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "关闭", modifier = Modifier.size(18.dp))
                }
            }

            // 选项
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = caseSensitive, onCheckedChange = {
                        caseSensitive = it
                        editorState.find(findText, caseSensitive, wholeWord, useRegex)
                        matchCount = editorState.searchResults.size
                    })
                    Text("区分大小写", style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = wholeWord, onCheckedChange = {
                        wholeWord = it
                        editorState.find(findText, caseSensitive, wholeWord, useRegex)
                        matchCount = editorState.searchResults.size
                    })
                    Text("全字匹配", style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = useRegex, onCheckedChange = {
                        useRegex = it
                        editorState.find(findText, caseSensitive, wholeWord, useRegex)
                        matchCount = editorState.searchResults.size
                    })
                    Text("正则", style = MaterialTheme.typography.bodySmall)
                }
            }

            // 替换行
            if (showReplace) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = replaceText,
                        onValueChange = { replaceText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("替换为...") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall
                    )
                    Button(onClick = {
                        if (editorState.replace(findText, replaceText, caseSensitive, wholeWord, useRegex)) {
                            matchCount = editorState.searchResults.size
                        }
                    }, modifier = Modifier.height(32.dp)) {
                        Text("替换", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(onClick = {
                        val count = editorState.replaceAll(findText, replaceText, caseSensitive, wholeWord, useRegex)
                        matchCount = 0
                    }, modifier = Modifier.height(32.dp)) {
                        Text("全部替换", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
