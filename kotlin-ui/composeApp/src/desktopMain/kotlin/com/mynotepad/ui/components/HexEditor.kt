package com.mynotepad.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mynotepad.bridge.NativeBridge

/**
 * 十六进制编辑器组件
 */
@Composable
fun HexEditor(
    filePath: String,
    modifier: Modifier = Modifier
) {
    var hexData by remember { mutableStateOf("") }
    var offset by remember { mutableIntStateOf(0) }
    val scrollState = rememberScrollState()
    val verticalScroll = rememberScrollState()
    
    LaunchedEffect(filePath) {
        try {
            val data = NativeBridge.file_read_binary(filePath)
            val sb = StringBuilder()
            val bytesPerLine = 16
            val lines = (data.size + bytesPerLine - 1) / bytesPerLine
            
            for (line in 0 until lines) {
                val lineOffset = line * bytesPerLine
                val lineData = data.copyOfRange(lineOffset, (lineOffset + bytesPerLine).coerceAtMost(data.size))
                
                // 地址
                sb.append(String.format("%08X  ", lineOffset))
                
                // 十六进制
                for (i in 0 until bytesPerLine) {
                    if (i < lineData.size) {
                        sb.append(String.format("%02X ", lineData[i].toInt() and 0xFF))
                    } else {
                        sb.append("   ")
                    }
                    if (i == 7) sb.append(" ")
                }
                
                sb.append(" |")
                
                // ASCII
                for (i in 0 until bytesPerLine) {
                    if (i < lineData.size) {
                        val b = lineData[i].toInt() and 0xFF
                        sb.append(if (b in 32..126) b.toChar() else '.')
                    } else {
                        sb.append(' ')
                    }
                }
                sb.appendLine("|")
            }
            
            hexData = sb.toString()
        } catch (e: Exception) {
            hexData = "Error loading file: ${e.message}"
        }
    }
    
    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        // 标题栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Offset", style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(80.dp))
            Text("0  1  2  3  4  5  6  7  8  9  A  B  C  D  E  F", 
                 style = MaterialTheme.typography.bodySmall, 
                 fontFamily = FontFamily.Monospace,
                 modifier = Modifier.weight(1f))
            Text("ASCII", style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(120.dp))
        }
        
        // 十六进制内容
        Box(modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState())) {
            BasicTextField(
                value = hexData,
                onValueChange = { },
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(verticalScroll)
                    .padding(8.dp),
                textStyle = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
            )
        }
        
        // 状态栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("File: $filePath", style = MaterialTheme.typography.bodySmall)
            Text("Offset: ${String.format("0x%08X", offset)}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
