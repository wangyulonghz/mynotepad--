package com.mynotepad.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mynotepad.bridge.NativeBridge
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

/**
 * 文件比较组件 (Diff)
 */
@Composable
fun FileDiffViewer(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var file1 by remember { mutableStateOf("") }
    var file2 by remember { mutableStateOf("") }
    var diffResult by remember { mutableStateOf("") }
    var isComparing by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    
    Card(
        modifier = modifier.fillMaxWidth().fillMaxHeight().padding(8.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // 标题栏
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("文件比较", style = MaterialTheme.typography.titleSmall)
                IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "关闭", modifier = Modifier.size(18.dp))
                }
            }
            
            // 文件选择
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = file1,
                    onValueChange = { file1 = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("文件 1") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall
                )
                Button(onClick = {
                    val chooser = JFileChooser()
                    chooser.fileFilter = FileNameExtensionFilter("Text files", "txt", "kt", "java", "py", "js", "ts", "xml", "json", "md")
                    if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                        file1 = chooser.selectedFile.absolutePath
                    }
                }) { Text("选择") }
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = file2,
                    onValueChange = { file2 = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("文件 2") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall
                )
                Button(onClick = {
                    val chooser = JFileChooser()
                    chooser.fileFilter = FileNameExtensionFilter("Text files", "txt", "kt", "java", "py", "js", "ts", "xml", "json", "md")
                    if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                        file2 = chooser.selectedFile.absolutePath
                    }
                }) { Text("选择") }
            }
            
            // 比较按钮
            Button(
                onClick = {
                    if (file1.isNotEmpty() && file2.isNotEmpty()) {
                        isComparing = true
                        Thread {
                            diffResult = NativeBridge.diff_files(file1, file2)
                            isComparing = false
                        }.start()
                    }
                },
                enabled = !isComparing && file1.isNotEmpty() && file2.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("比较文件")
            }
            
            // 结果
            if (isComparing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else if (diffResult.isNotEmpty()) {
                Box(modifier = Modifier.weight(1f).verticalScroll(scrollState)) {
                    Text(
                        text = diffResult,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
