package com.mynotepad.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mynotepad.editor.TextEditorState

@Composable
fun StatusBar(editorState: TextEditorState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // 左侧信息
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("行 ${editorState.currentLine}, 列 ${editorState.currentColumn}", style = MaterialTheme.typography.bodySmall)
            Text("共 ${editorState.totalLines} 行", style = MaterialTheme.typography.bodySmall)
            Text("${editorState.totalWords} 词", style = MaterialTheme.typography.bodySmall)
            Text("${editorState.totalChars} 字符", style = MaterialTheme.typography.bodySmall)
        }

        // 右侧信息
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (editorState.useRust) {
                Text("⚡ Rust", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            Text(editorState.encoding, style = MaterialTheme.typography.bodySmall)
            Text(editorState.language, style = MaterialTheme.typography.bodySmall)
            if (editorState.isModified) {
                Text("已修改", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
