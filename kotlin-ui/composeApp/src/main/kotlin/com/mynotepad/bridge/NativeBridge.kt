package com.mynotepad.bridge

import java.io.File
import java.io.FileOutputStream

/**
 * JNI桥接层 - 连接Kotlin和Rust核心库
 */
object NativeBridge {
    private var loaded = false
    
    init {
        try {
            // 从resources提取动态库
            val libName = "libmynotepad_core.dylib"
            val inputStream = javaClass.classLoader.getResourceAsStream(libName)
            
            if (inputStream != null) {
                val tempFile = File.createTempFile("libmynotepad_core", ".dylib")
                tempFile.deleteOnExit()
                
                FileOutputStream(tempFile).use { output ->
                    inputStream.copyTo(output)
                }
                
                System.load(tempFile.absolutePath)
                loaded = true
                println("[Rust] Library loaded from: ${tempFile.absolutePath}")
            } else {
                println("[Rust] Library not found in resources, trying system load")
                System.loadLibrary("mynotepad_core")
                loaded = true
            }
        } catch (e: UnsatisfiedLinkError) {
            println("[Rust] Warning: Could not load library: ${e.message}")
        } catch (e: Exception) {
            println("[Rust] Warning: Error loading library: ${e.message}")
        }
    }
    
    fun isLoaded(): Boolean = loaded
    
    // ===== 编辑器核心 =====
    external fun editor_init()
    external fun editor_cleanup()
    external fun editor_get_content(): String
    external fun editor_set_content(content: String)
    external fun editor_insert_text(position: Int, text: String): Int
    external fun editor_delete_text(start: Int, end: Int): Int
    external fun editor_get_length(): Int
    external fun editor_undo(): String?
    external fun editor_redo(): String?
    external fun editor_is_modified(): Boolean
    external fun editor_set_modified(modified: Boolean)
    
    // ===== 搜索 =====
    external fun editor_find(pattern: String, caseSensitive: Boolean, wholeWord: Boolean, useRegex: Boolean, maxResults: Int): IntArray
    external fun editor_replace_all(pattern: String, replacement: String, caseSensitive: Boolean, wholeWord: Boolean, useRegex: Boolean): Int
    
    // ===== 文件操作 =====
    external fun file_read(path: String): String
    external fun file_read_binary(path: String): ByteArray
    external fun file_write(path: String, content: String): Boolean
    external fun file_exists(path: String): Boolean
    external fun file_get_size(path: String): Long
    
    // ===== 编码 =====
    external fun encoding_detect_simple(content: String): String
    external fun encoding_convert(content: String, from: String, to: String): String
    
    // ===== 十六进制 =====
    external fun hex_get_line(offset: Int, data: ByteArray): String
    
    // ===== 行操作 =====
    external fun line_sort(reverse: Boolean): String
    external fun line_remove_duplicates(): String
    external fun line_reverse(): String
    external fun line_sort_by_length(reverse: Boolean): String
    external fun line_join_lines(separator: String): String
    external fun line_indent(indent: String): String
    external fun line_unindent(indent: String): String
    
    // ===== 大小写 =====
    external fun text_to_uppercase(): String
    external fun text_to_lowercase(): String
    external fun text_capitalize(): String
    external fun text_invert_case(): String
    
    // ===== 格式化 =====
    external fun format_json(content: String): String
    external fun format_xml(content: String): String
    
    // ===== 文件比较 =====
    external fun diff_files(file1: String, file2: String): String
    
    // ===== 目录搜索 =====
    external fun search_in_directory(dir: String, pattern: String, recursive: Boolean, caseSensitive: Boolean): String
    
    // ===== 统计 =====
    external fun stats_get_lines(): Int
    external fun stats_get_words(): Int
    external fun stats_get_chars(): Int
    external fun stats_get_bytes(): Long
}

data class FindResult(val line: Int, val column: Int, val length: Int) {
    companion object {
        fun fromIntArray(arr: IntArray): List<FindResult> {
            val results = mutableListOf<FindResult>()
            var i = 0
            while (i + 2 < arr.size) {
                results.add(FindResult(arr[i], arr[i + 1], arr[i + 2]))
                i += 3
            }
            return results
        }
    }
}
