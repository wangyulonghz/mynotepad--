package com.mynotepad.rust

/**
 * JNI Bridge to Rust core library
 * Provides高性能文本编辑和搜索功能
 */
object RustBridge {
    init {
        try {
            System.loadLibrary("mynotepad_core")
        } catch (e: UnsatisfiedLinkError) {
            println("Warning: Could not load Rust library: ${e.message}")
        }
    }

    // Native methods
    private external fun editor_init()
    private external fun editor_get_content(): String?
    private external fun editor_set_content(content: String)
    private external fun editor_insert(position: Int, text: String): Int
    private external fun editor_delete(start: Int, end: Int): Int
    private external fun editor_get_length(): Int
    private external fun editor_undo(): String?
    private external fun editor_redo(): String?
    private external fun editor_is_modified(): Boolean
    private external fun editor_set_modified(modified: Boolean)
    private external fun editor_find(
        pattern: String,
        caseSensitive: Boolean,
        wholeWord: Boolean,
        useRegex: Boolean,
        maxResults: Int
    ): Array<SearchResult>?
    private external fun editor_replace(
        pattern: String,
        replacement: String,
        caseSensitive: Boolean,
        wholeWord: Boolean,
        useRegex: Boolean
    ): Int
    private external fun editor_cleanup()

    // Initialize the Rust editor
    fun init() {
        try {
            editor_init()
        } catch (e: Exception) {
            println("Warning: Could not initialize Rust editor: ${e.message}")
        }
    }

    // Get content from Rust editor
    fun getContent(): String {
        return try {
            editor_get_content() ?: ""
        } catch (e: Exception) {
            println("Warning: Could not get content: ${e.message}")
            ""
        }
    }

    // Set content in Rust editor
    fun setContent(content: String) {
        try {
            editor_set_content(content)
        } catch (e: Exception) {
            println("Warning: Could not set content: ${e.message}")
        }
    }

    // Insert text at position
    fun insert(position: Int, text: String): Boolean {
        return try {
            editor_insert(position, text) == 0
        } catch (e: Exception) {
            println("Warning: Could not insert text: ${e.message}")
            false
        }
    }

    // Delete text from start to end
    fun delete(start: Int, end: Int): Boolean {
        return try {
            editor_delete(start, end) == 0
        } catch (e: Exception) {
            println("Warning: Could not delete text: ${e.message}")
            false
        }
    }

    // Get content length
    fun getLength(): Int {
        return try {
            editor_get_length()
        } catch (e: Exception) {
            println("Warning: Could not get length: ${e.message}")
            0
        }
    }

    // Undo last operation
    fun undo(): String? {
        return try {
            editor_undo()
        } catch (e: Exception) {
            println("Warning: Could not undo: ${e.message}")
            null
        }
    }

    // Redo last undone operation
    fun redo(): String? {
        return try {
            editor_redo()
        } catch (e: Exception) {
            println("Warning: Could not redo: ${e.message}")
            null
        }
    }

    // Check if content is modified
    fun isModified(): Boolean {
        return try {
            editor_is_modified()
        } catch (e: Exception) {
            println("Warning: Could not check modified: ${e.message}")
            false
        }
    }

    // Set modified flag
    fun setModified(modified: Boolean) {
        try {
            editor_set_modified(modified)
        } catch (e: Exception) {
            println("Warning: Could not set modified: ${e.message}")
        }
    }

    // High-performance search using Rust
    fun find(
        pattern: String,
        caseSensitive: Boolean = false,
        wholeWord: Boolean = false,
        useRegex: Boolean = false,
        maxResults: Int = 1000
    ): List<SearchResult> {
        return try {
            editor_find(pattern, caseSensitive, wholeWord, useRegex, maxResults)?.toList() ?: emptyList()
        } catch (e: Exception) {
            println("Warning: Could not find: ${e.message}")
            emptyList()
        }
    }

    // High-performance replace using Rust
    fun replace(
        pattern: String,
        replacement: String,
        caseSensitive: Boolean = false,
        wholeWord: Boolean = false,
        useRegex: Boolean = false
    ): Boolean {
        return try {
            editor_replace(pattern, replacement, caseSensitive, wholeWord, useRegex) == 0
        } catch (e: Exception) {
            println("Warning: Could not replace: ${e.message}")
            false
        }
    }

    // Cleanup Rust resources
    fun cleanup() {
        try {
            editor_cleanup()
        } catch (e: Exception) {
            println("Warning: Could not cleanup: ${e.message}")
        }
    }
}

/**
 * Search result from Rust
 */
data class SearchResult(
    val line: Int,
    val column: Int,
    val length: Int
)
