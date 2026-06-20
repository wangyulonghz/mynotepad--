package com.mynotepad.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mynotepad.bridge.NativeBridge

/**
 * 目录搜索组件 - 在多个文件中搜索
 */
@Composable
fun DirectorySearch(
    defaultDirectory: String = "",
    onFileClick: (String, Int) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var directory by remember { mutableStateOf(defaultDirectory) }
    var pattern by remember { mutableStateOf("") }
    var caseSensitive by remember { mutableStateOf(false) }
    var recursive by remember { mutableStateOf(true) }
    var results by remember { mutableStateOf(emptyList<SearchResultItem>()) }
    var isSearching by remember { mutableStateOf(false) }
    
    Card(
        modifier = modifier.fillMaxWidth().padding(8.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // 标题栏
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("在文件中查找", style = MaterialTheme.typography.titleSmall)
                IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "关闭", modifier = Modifier.size(18.dp))
                }
            }
            
            // 目录输入
            OutlinedTextField(
                value = directory,
                onValueChange = { directory = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("目录路径") },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodySmall
            )
            
            // 搜索输入
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pattern,
                    onValueChange = { pattern = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("搜索内容") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall
                )
                
                Button(
                    onClick = {
                        if (directory.isNotEmpty() && pattern.isNotEmpty()) {
                            isSearching = true
                            results = emptyList()
                            Thread {
                                val result = NativeBridge.search_in_directory(directory, pattern, recursive, caseSensitive)
                                results = result.lines().filter { it.isNotBlank() }.map { line ->
                                    val parts = line.split(":", limit = 3)
                                    if (parts.size >= 3) {
                                        SearchResultItem(parts[0], parts[1].toIntOrNull() ?: 0, parts[2])
                                    } else {
                                        SearchResultItem(line, 0, "")
                                    }
                                }
                                isSearching = false
                            }.start()
                        }
                    },
                    enabled = !isSearching && directory.isNotEmpty() && pattern.isNotEmpty()
                ) {
                    Icon(Icons.Default.Search, contentDescription = "搜索", modifier = Modifier.size(18.dp))
                }
            }
            
            // 选项
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = caseSensitive, onCheckedChange = { caseSensitive = it })
                    Text("区分大小写", style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = recursive, onCheckedChange = { recursive = it })
                    Text("递归搜索", style = MaterialTheme.typography.bodySmall)
                }
            }
            
            // 结果
            if (isSearching) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text("搜索中...", style = MaterialTheme.typography.bodySmall)
            } else if (results.isNotEmpty()) {
                Text("找到 ${results.size} 个结果", style = MaterialTheme.typography.bodySmall)
                LazyColumn(
                    modifier = Modifier.heightIn(max = 300.dp).fillMaxWidth()
                ) {
                    items(results) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onFileClick(item.file, item.line) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.file.substringAfterLast("/").substringAfterLast("\\"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.width(150.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = ":${item.line}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(50.dp)
                            )
                            Text(
                                text = item.content.trim(),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else if (pattern.isNotEmpty() && !isSearching) {
                Text("未找到结果", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

data class SearchResultItem(val file: String, val line: Int, val content: String)
