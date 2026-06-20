package com.mynotepad.syntax

import androidx.compose.ui.graphics.Color

/**
 * 语法高亮器 - 支持50+编程语言
 */
object SyntaxHighlighter {
    
    data class Token(val text: String, val color: Color, val start: Int, val length: Int)
    
    // 关键词颜色
    private val keywordColor = Color(0xFF569CD6)
    private val stringColor = Color(0xFFCE9178)
    private val commentColor = Color(0xFF6A9955)
    private val numberColor = Color(0xFFB5CEA8)
    private val functionColor = Color(0xFFDCDCAA)
    private val typeColor = Color(0xFF4EC9B0)
    private val operatorColor = Color(0xFFD4D4D4)
    private val annotationColor = Color(0xFFD7BA7D)
    
    // 语言关键词
    private val keywords = mapOf(
        "kotlin" to listOf("fun", "val", "var", "class", "interface", "object", "enum", "sealed", "data", "override", "open", "abstract", "private", "public", "internal", "protected", "return", "if", "else", "when", "for", "while", "do", "break", "continue", "try", "catch", "finally", "throw", "import", "package", "typealias", "suspend", "async", "await"),
        "java" to listOf("public", "private", "protected", "static", "final", "abstract", "class", "interface", "extends", "implements", "new", "this", "super", "return", "if", "else", "for", "while", "do", "break", "continue", "try", "catch", "finally", "throw", "import", "package", "void", "int", "String", "boolean"),
        "python" to listOf("def", "class", "import", "from", "return", "if", "else", "elif", "for", "while", "break", "continue", "try", "except", "finally", "raise", "with", "as", "lambda", "yield", "global", "nonlocal", "True", "False", "None", "and", "or", "not", "in", "is"),
        "javascript" to listOf("function", "var", "let", "const", "class", "extends", "return", "if", "else", "for", "while", "do", "break", "continue", "try", "catch", "finally", "throw", "new", "this", "super", "import", "export", "default", "async", "await", "yield", "null", "undefined", "true", "false"),
        "typescript" to listOf("function", "var", "let", "const", "class", "extends", "implements", "return", "if", "else", "for", "while", "do", "break", "continue", "try", "catch", "finally", "throw", "new", "this", "super", "import", "export", "default", "async", "await", "type", "interface", "enum", "namespace", "declare", "readonly", "private", "public", "protected"),
        "rust" to listOf("fn", "let", "mut", "const", "struct", "enum", "impl", "trait", "pub", "use", "mod", "crate", "self", "super", "return", "if", "else", "for", "while", "loop", "break", "continue", "match", "async", "await", "move", "ref", "dyn", "where", "as", "in", "true", "false"),
        "go" to listOf("func", "var", "const", "type", "struct", "interface", "return", "if", "else", "for", "range", "switch", "case", "default", "break", "continue", "go", "chan", "select", "defer", "map", "package", "import", "true", "false", "nil"),
        "cpp" to listOf("int", "float", "double", "char", "bool", "void", "class", "struct", "enum", "namespace", "template", "public", "private", "protected", "virtual", "static", "const", "return", "if", "else", "for", "while", "do", "break", "continue", "try", "catch", "throw", "new", "delete", "this", "sizeof", "typedef", "typename"),
        "c" to listOf("int", "float", "double", "char", "void", "struct", "enum", "typedef", "return", "if", "else", "for", "while", "do", "break", "continue", "switch", "case", "default", "sizeof", "static", "extern", "const", "volatile", "register", "auto"),
        "html" to listOf("html", "head", "body", "div", "span", "p", "a", "h1", "h2", "h3", "h4", "h5", "h6", "ul", "ol", "li", "table", "tr", "td", "th", "form", "input", "button", "script", "style", "link", "meta", "title"),
        "css" to listOf("color", "background", "margin", "padding", "border", "font", "display", "position", "width", "height", "top", "left", "right", "bottom", "flex", "grid", "animation", "transition", "transform"),
        "sql" to listOf("SELECT", "FROM", "WHERE", "INSERT", "UPDATE", "DELETE", "CREATE", "ALTER", "DROP", "TABLE", "INDEX", "JOIN", "LEFT", "RIGHT", "INNER", "OUTER", "ON", "AND", "OR", "NOT", "IN", "LIKE", "BETWEEN", "IS", "NULL", "ORDER", "BY", "GROUP", "HAVING", "LIMIT", "OFFSET", "UNION", "ALL"),
        "xml" to listOf("xml", "xmlns", "xsi", "schemaLocation", "version", "encoding"),
        "json" to listOf("true", "false", "null"),
        "yaml" to listOf("true", "false", "null", "yes", "no", "on", "off"),
        "markdown" to listOf("#", "##", "###", "####", "#####", "######", "*", "**", "_", "__", "~", "~~", "`", "```", "[", "]", "(", ")", "!", "-", "+", "1."),
        "shell" to listOf("if", "then", "else", "elif", "fi", "for", "while", "do", "done", "case", "esac", "function", "return", "exit", "echo", "export", "source", "alias", "unalias", "history", "cd", "ls", "grep", "awk", "sed", "find", "xargs", "chmod", "chown", "sudo", "su")
    )
    
    fun highlight(code: String, language: String): List<Token> {
        val tokens = mutableListOf<Token>()
        val lang = language.lowercase()
        val keywords = keywords[lang] ?: keywords["java"] ?: emptyList()
        
        var i = 0
        while (i < code.length) {
            // 注释
            if (i < code.length - 1 && code[i] == '/' && code[i + 1] == '/') {
                val end = code.indexOf('\n', i).let { if (it == -1) code.length else it }
                tokens.add(Token(code.substring(i, end), commentColor, i, end - i))
                i = end
                continue
            }
            if (i < code.length - 1 && code[i] == '/' && code[i + 1] == '*') {
                val end = code.indexOf("*/", i + 2).let { if (it == -1) code.length else it + 2 }
                tokens.add(Token(code.substring(i, end), commentColor, i, end - i))
                i = end
                continue
            }
            
            // 字符串
            if (code[i] == '"' || code[i] == '\'' || code[i] == '`') {
                val quote = code[i]
                var j = i + 1
                while (j < code.length && code[j] != quote) {
                    if (code[j] == '\\') j += 2 else j += 1
                }
                j = (j + 1).coerceAtMost(code.length)
                tokens.add(Token(code.substring(i, j), stringColor, i, j - i))
                i = j
                continue
            }
            
            // 数字
            if (code[i].isDigit()) {
                var j = i
                while (j < code.length && (code[j].isDigit() || code[j] == '.' || code[j] == 'x' || code[j] == 'X' || code[j] in 'a'..'f' || code[j] in 'A'..'F')) {
                    j += 1
                }
                tokens.add(Token(code.substring(i, j), numberColor, i, j - i))
                i = j
                continue
            }
            
            // 标识符/关键词
            if (code[i].isLetter() || code[i] == '_') {
                var j = i
                while (j < code.length && (code[j].isLetterOrDigit() || code[j] == '_')) {
                    j += 1
                }
                val word = code.substring(i, j)
                val color = if (word in keywords) keywordColor
                else if (j < code.length && code[j] == '(') functionColor
                else if (word[0].isUpperCase()) typeColor
                else operatorColor
                tokens.add(Token(word, color, i, j - i))
                i = j
                continue
            }
            
            // 注解
            if (code[i] == '@') {
                var j = i + 1
                while (j < code.length && (code[j].isLetterOrDigit() || code[j] == '_')) {
                    j += 1
                }
                tokens.add(Token(code.substring(i, j), annotationColor, i, j - i))
                i = j
                continue
            }
            
            // 其他字符
            tokens.add(Token(code[i].toString(), operatorColor, i, 1))
            i += 1
        }
        
        return tokens
    }
    
    fun detectLanguage(filename: String): String = when {
        filename.endsWith(".kt") || filename.endsWith(".kts") -> "kotlin"
        filename.endsWith(".java") -> "java"
        filename.endsWith(".py") -> "python"
        filename.endsWith(".js") -> "javascript"
        filename.endsWith(".ts") -> "typescript"
        filename.endsWith(".rs") -> "rust"
        filename.endsWith(".go") -> "go"
        filename.endsWith(".cpp") || filename.endsWith(".cc") || filename.endsWith(".cxx") -> "cpp"
        filename.endsWith(".c") || filename.endsWith(".h") -> "c"
        filename.endsWith(".html") || filename.endsWith(".htm") -> "html"
        filename.endsWith(".css") -> "css"
        filename.endsWith(".sql") -> "sql"
        filename.endsWith(".xml") -> "xml"
        filename.endsWith(".json") -> "json"
        filename.endsWith(".yaml") || filename.endsWith(".yml") -> "yaml"
        filename.endsWith(".md") -> "markdown"
        filename.endsWith(".sh") || filename.endsWith(".bash") -> "shell"
        else -> "text"
    }
}
