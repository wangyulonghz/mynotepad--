package com.mynotepad.editor

import androidx.compose.runtime.*
import com.mynotepad.bridge.NativeBridge
import com.mynotepad.bridge.FindResult
import java.io.File
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

data class TabInfo(val id: Int, val name: String, val file: File? = null, val isModified: Boolean = false)

class TextEditorState {
    private val _tabs = mutableStateListOf<TabInfo>()
    private var _activeTabIndex = mutableIntStateOf(0)
    private var _text = mutableStateOf("")
    private var _isModified = mutableStateOf(false)
    private var _currentLine = mutableIntStateOf(1)
    private var _currentColumn = mutableIntStateOf(1)
    private var _totalLines = mutableIntStateOf(1)
    private var _totalWords = mutableIntStateOf(0)
    private var _totalChars = mutableIntStateOf(0)
    private var _encoding = mutableStateOf("UTF-8")
    private var _lineEnding = mutableStateOf("LF")
    private var _language = mutableStateOf("Plain Text")
    private var _searchResults = mutableStateListOf<FindResult>()
    private var _useRust = mutableStateOf(NativeBridge.isLoaded())

    val tabs: List<TabInfo> get() = _tabs
    val activeTabIndex: Int get() = _activeTabIndex.intValue
    val searchResults: List<FindResult> get() = _searchResults
    val useRust: Boolean get() = _useRust.value
    
    var text: String
        get() = _text.value
        set(value) { _text.value = value; _isModified.value = true; updateStats(value); syncToRust() }
    val isModified: Boolean get() = _isModified.value
    val currentLine: Int get() = _currentLine.intValue
    val currentColumn: Int get() = _currentColumn.intValue
    val totalLines: Int get() = _totalLines.intValue
    val totalWords: Int get() = _totalWords.intValue
    val totalChars: Int get() = _totalChars.intValue
    val encoding: String get() = _encoding.value
    val lineEnding: String get() = _lineEnding.value
    val language: String get() = _language.value

    init { if (_useRust.value) NativeBridge.editor_init(); newFile() }

    private fun syncToRust() { if (_useRust.value) NativeBridge.editor_set_content(_text.value) }

    fun newFile() {
        val id = (_tabs.maxOfOrNull { it.id } ?: 0) + 1
        _tabs.add(TabInfo(id = id, name = "Untitled"))
        _activeTabIndex.intValue = _tabs.size - 1
        _text.value = ""; _isModified.value = false; _searchResults.clear(); updateStats(""); syncToRust()
    }

    fun openFile() {
        val file = chooseFile(false) ?: return
        val content = if (_useRust.value) NativeBridge.file_read(file.absolutePath) else file.readText()
        val id = (_tabs.maxOfOrNull { it.id } ?: 0) + 1
        _tabs.add(TabInfo(id = id, name = file.name, file = file))
        _activeTabIndex.intValue = _tabs.size - 1
        _text.value = content; _isModified.value = false
        _language.value = detectLanguage(file.name); _encoding.value = detectEncoding(content)
        updateStats(content); syncToRust()
    }

    fun openFileAtLine(path: String, line: Int) {
        val file = File(path)
        if (!file.exists()) return
        val content = if (_useRust.value) NativeBridge.file_read(file.absolutePath) else file.readText()
        val id = (_tabs.maxOfOrNull { it.id } ?: 0) + 1
        _tabs.add(TabInfo(id = id, name = file.name, file = file))
        _activeTabIndex.intValue = _tabs.size - 1
        _text.value = content; _isModified.value = false
        _language.value = detectLanguage(file.name); _encoding.value = detectEncoding(content)
        updateStats(content); syncToRust()
    }

    fun saveFile() {
        val tab = _tabs.getOrNull(_activeTabIndex.intValue) ?: return
        if (tab.file != null) {
            if (_useRust.value) NativeBridge.file_write(tab.file.absolutePath, _text.value) else tab.file.writeText(_text.value)
            _isModified.value = false; _tabs[_activeTabIndex.intValue] = tab.copy(isModified = false)
        } else { saveFileAs() }
    }

    fun saveFileAs() {
        val file = chooseFile(true) ?: return
        if (_useRust.value) NativeBridge.file_write(file.absolutePath, _text.value) else file.writeText(_text.value)
        val index = _activeTabIndex.intValue
        _tabs[index] = _tabs[index].copy(file = file, name = file.name, isModified = false)
        _isModified.value = false; _language.value = detectLanguage(file.name)
    }

    fun switchTab(index: Int) {
        if (index !in _tabs.indices) return
        _activeTabIndex.intValue = index
        val tab = _tabs[index]
        _text.value = if (tab.file != null && _useRust.value) NativeBridge.file_read(tab.file.absolutePath) else ""
        _isModified.value = tab.isModified; _language.value = if (tab.file != null) detectLanguage(tab.file.name) else "Plain Text"
        updateStats(_text.value); syncToRust()
    }

    fun closeTab(index: Int) {
        if (_tabs.size <= 1) return
        _tabs.removeAt(index)
        if (_activeTabIndex.intValue >= _tabs.size) _activeTabIndex.intValue = _tabs.size - 1
        switchTab(_activeTabIndex.intValue)
    }

    fun undo() { val c = if (_useRust.value) NativeBridge.editor_undo() else null; if (c != null) { _text.value = c; _isModified.value = true; updateStats(c) } }
    fun redo() { val c = if (_useRust.value) NativeBridge.editor_redo() else null; if (c != null) { _text.value = c; _isModified.value = true; updateStats(c) } }

    fun getCurrentFilePath(): String? = _tabs.getOrNull(_activeTabIndex.intValue)?.file?.absolutePath

    // 查找替换
    fun find(query: String, caseSensitive: Boolean = false, wholeWord: Boolean = false, regex: Boolean = false) {
        _searchResults.clear()
        if (query.isEmpty()) return
        if (_useRust.value) {
            val arr = NativeBridge.editor_find(query, caseSensitive, wholeWord, regex, 10000)
            _searchResults.addAll(FindResult.fromIntArray(arr))
        }
    }

    fun replace(query: String, replacement: String, caseSensitive: Boolean = false, wholeWord: Boolean = false, regex: Boolean = false): Boolean {
        if (query.isEmpty()) return false
        if (_useRust.value) {
            val count = NativeBridge.editor_replace_all(query, replacement, caseSensitive, wholeWord, regex)
            if (count > 0) { _text.value = NativeBridge.editor_get_content(); _isModified.value = true; updateStats(_text.value); return true }
        }
        return false
    }

    fun replaceAll(query: String, replacement: String, caseSensitive: Boolean = false, wholeWord: Boolean = false, regex: Boolean = false): Int {
        if (query.isEmpty()) return 0
        if (_useRust.value) {
            val count = NativeBridge.editor_replace_all(query, replacement, caseSensitive, wholeWord, regex)
            if (count > 0) { _text.value = NativeBridge.editor_get_content(); _isModified.value = true; updateStats(_text.value) }
            return count
        }
        return 0
    }

    // 行操作
    fun sortLines(reverse: Boolean = false) { if (_useRust.value) { _text.value = NativeBridge.line_sort(reverse) }; _isModified.value = true; updateStats(_text.value) }
    fun removeDuplicateLines() { if (_useRust.value) { _text.value = NativeBridge.line_remove_duplicates() }; _isModified.value = true; updateStats(_text.value) }
    fun reverseLines() { if (_useRust.value) { _text.value = NativeBridge.line_reverse() }; _isModified.value = true; updateStats(_text.value) }
    fun sortLinesByLength(reverse: Boolean = false) { if (_useRust.value) { _text.value = NativeBridge.line_sort_by_length(reverse) }; _isModified.value = true; updateStats(_text.value) }

    // 大小写
    fun toUpperCase() { if (_useRust.value) { _text.value = NativeBridge.text_to_uppercase() }; _isModified.value = true }
    fun toLowerCase() { if (_useRust.value) { _text.value = NativeBridge.text_to_lowercase() }; _isModified.value = true }
    fun capitalize() { if (_useRust.value) { _text.value = NativeBridge.text_capitalize() }; _isModified.value = true }
    fun invertCase() { if (_useRust.value) { _text.value = NativeBridge.text_invert_case() }; _isModified.value = true }

    // 缩进
    fun indent(indentStr: String) { if (_useRust.value) { _text.value = NativeBridge.line_indent(indentStr) }; _isModified.value = true; updateStats(_text.value) }
    fun unindent(indentStr: String) { if (_useRust.value) { _text.value = NativeBridge.line_unindent(indentStr) }; _isModified.value = true; updateStats(_text.value) }

    // 格式化
    fun formatJson() { if (_useRust.value) { _text.value = NativeBridge.format_json(_text.value) }; _isModified.value = true }
    fun formatXml() { if (_useRust.value) { _text.value = NativeBridge.format_xml(_text.value) }; _isModified.value = true }

    // 编辑操作
    fun insertText(position: Int, text: String) {
        if (_useRust.value) { NativeBridge.editor_insert_text(position, text); _text.value = NativeBridge.editor_get_content() }
        else { _text.value = _text.value.substring(0, position) + text + _text.value.substring(position) }
        _isModified.value = true; updateStats(_text.value)
    }

    fun deleteRange(start: Int, end: Int) {
        if (_useRust.value) { NativeBridge.editor_delete_text(start, end); _text.value = NativeBridge.editor_get_content() }
        else { _text.value = _text.value.substring(0, start) + _text.value.substring(end) }
        _isModified.value = true; updateStats(_text.value)
    }

    private fun updateStats(content: String) {
        _totalLines.intValue = content.lines().size
        _totalWords.intValue = content.split(Regex("\\s+")).filter { it.isNotEmpty() }.size
        _totalChars.intValue = content.length
    }

    private fun chooseFile(save: Boolean): File? {
        val chooser = JFileChooser()
        chooser.fileFilter = FileNameExtensionFilter("Text files", "txt", "kt", "java", "py", "js", "ts", "xml", "json", "md", "html", "css", "rs", "go", "c", "cpp", "h")
        return if (if (save) chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION else chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null
    }

    private fun detectLanguage(filename: String): String = when {
        filename.endsWith(".kt") || filename.endsWith(".kts") -> "Kotlin"
        filename.endsWith(".java") -> "Java"
        filename.endsWith(".py") -> "Python"
        filename.endsWith(".js") -> "JavaScript"
        filename.endsWith(".ts") -> "TypeScript"
        filename.endsWith(".xml") -> "XML"
        filename.endsWith(".json") -> "JSON"
        filename.endsWith(".md") -> "Markdown"
        filename.endsWith(".html") || filename.endsWith(".htm") -> "HTML"
        filename.endsWith(".css") -> "CSS"
        filename.endsWith(".rs") -> "Rust"
        filename.endsWith(".go") -> "Go"
        filename.endsWith(".c") || filename.endsWith(".cpp") || filename.endsWith(".h") -> "C/C++"
        else -> "Plain Text"
    }

    private fun detectEncoding(content: String): String = when {
        content.contains("\r\n") -> "UTF-8 (CRLF)"
        content.contains("\r") -> "UTF-8 (CR)"
        else -> "UTF-8 (LF)"
    }
}
