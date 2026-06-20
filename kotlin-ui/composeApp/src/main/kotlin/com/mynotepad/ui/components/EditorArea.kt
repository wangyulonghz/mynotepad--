package com.mynotepad.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mynotepad.editor.TextEditorState

@Composable
fun EditorArea(
    editorState: TextEditorState,
    showLineNumbers: Boolean = true,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Row(modifier = modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        // 行号区域
        if (showLineNumbers) {
            val lineCount = editorState.totalLines
            Column(
                modifier = Modifier
                    .width(50.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(8.dp)
                    .verticalScroll(scrollState)
            ) {
                for (i in 1..lineCount) {
                    Text(
                        text = i.toString(),
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.padding(vertical = 0.dp)
                    )
                }
            }
        }

        // 编辑器区域
        BasicTextField(
            value = editorState.text,
            onValueChange = { editorState.text = it },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(8.dp)
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                        when {
                            event.key == Key.S && event.isCtrlPressed -> {
                                if (event.isShiftPressed) editorState.saveFileAs()
                                else editorState.saveFile()
                                true
                            }
                            event.key == Key.Z && event.isCtrlPressed -> {
                                if (event.isShiftPressed) editorState.redo()
                                else editorState.undo()
                                true
                            }
                            event.key == Key.F && event.isCtrlPressed -> true
                            else -> false
                        }
                    } else false
                },
            textStyle = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.padding(4.dp)) {
                    innerTextField()
                }
            }
        )
    }
}
