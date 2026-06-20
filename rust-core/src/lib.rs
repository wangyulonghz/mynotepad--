use std::sync::Mutex;
use std::ffi::{CStr, CString};
use std::os::raw::c_char;
use std::ptr;
use std::fs;

pub struct EditorState {
    content: String,
    modified: bool,
    undo_stack: Vec<String>,
    redo_stack: Vec<String>,
}

static mut STATE: Option<Mutex<EditorState>> = None;

unsafe fn cstr_to_string(ptr: *const c_char) -> String {
    if ptr.is_null() { return String::new(); }
    CStr::from_ptr(ptr).to_str().unwrap_or("").to_string()
}

unsafe fn string_to_cstr(s: &str) -> *mut c_char {
    CString::new(s).unwrap().into_raw()
}

// ===== JNI函数 - 使用正确的命名约定 =====

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_editor_1init(_: *mut u8, _: *mut u8) {
    unsafe {
        STATE = Some(Mutex::new(EditorState {
            content: String::new(),
            modified: false,
            undo_stack: Vec::new(),
            redo_stack: Vec::new(),
        }));
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_editor_1cleanup(_: *mut u8, _: *mut u8) {
    unsafe { STATE = None; }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_editor_1get_1content(_: *mut u8, _: *mut u8) -> *mut c_char {
    unsafe {
        if let Some(state) = &STATE {
            let s = state.lock().unwrap();
            string_to_cstr(&s.content)
        } else { ptr::null_mut() }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_editor_1set_1content(_: *mut u8, _: *mut u8, content: *const c_char) {
    unsafe {
        if let Some(state) = &STATE {
            let mut s = state.lock().unwrap();
            let new_content = cstr_to_string(content);
            let old = s.content.clone();
            s.undo_stack.push(old);
            s.redo_stack.clear();
            s.content = new_content;
            s.modified = true;
        }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_editor_1insert_1text(_: *mut u8, _: *mut u8, position: i32, text: *const c_char) -> i32 {
    unsafe {
        if let Some(state) = &STATE {
            let mut s = state.lock().unwrap();
            let pos = position as usize;
            let text_str = cstr_to_string(text);
            if pos > s.content.len() { return -1; }
            let old = s.content.clone();
            s.undo_stack.push(old);
            s.redo_stack.clear();
            s.content.insert_str(pos, &text_str);
            s.modified = true;
            0
        } else { -1 }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_editor_1delete_1text(_: *mut u8, _: *mut u8, start: i32, end: i32) -> i32 {
    unsafe {
        if let Some(state) = &STATE {
            let mut s = state.lock().unwrap();
            let (start, end) = (start as usize, end as usize);
            if start > end || end > s.content.len() { return -1; }
            let old = s.content.clone();
            s.undo_stack.push(old);
            s.redo_stack.clear();
            s.content.drain(start..end);
            s.modified = true;
            0
        } else { -1 }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_editor_1get_1length(_: *mut u8, _: *mut u8) -> i32 {
    unsafe {
        if let Some(state) = &STATE {
            state.lock().unwrap().content.len() as i32
        } else { 0 }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_editor_1undo(_: *mut u8, _: *mut u8) -> *mut c_char {
    unsafe {
        if let Some(state) = &STATE {
            let mut s = state.lock().unwrap();
            if let Some(prev) = s.undo_stack.pop() {
                let old = s.content.clone();
                s.redo_stack.push(old);
                s.content = prev;
                s.modified = true;
                string_to_cstr(&s.content)
            } else { ptr::null_mut() }
        } else { ptr::null_mut() }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_editor_1redo(_: *mut u8, _: *mut u8) -> *mut c_char {
    unsafe {
        if let Some(state) = &STATE {
            let mut s = state.lock().unwrap();
            if let Some(next) = s.redo_stack.pop() {
                let old = s.content.clone();
                s.undo_stack.push(old);
                s.content = next;
                s.modified = true;
                string_to_cstr(&s.content)
            } else { ptr::null_mut() }
        } else { ptr::null_mut() }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_editor_1is_1modified(_: *mut u8, _: *mut u8) -> bool {
    unsafe {
        if let Some(state) = &STATE {
            state.lock().unwrap().modified
        } else { false }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_editor_1set_1modified(_: *mut u8, _: *mut u8, modified: bool) {
    unsafe {
        if let Some(state) = &STATE {
            state.lock().unwrap().modified = modified;
        }
    }
}

// ===== 搜索 =====

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_editor_1find(_: *mut u8, _: *mut u8, pattern: *const c_char, case_sensitive: bool, whole_word: bool, use_regex: bool, max_results: i32) -> *mut i32 {
    unsafe {
        if let Some(state) = &STATE {
            let s = state.lock().unwrap();
            let pattern_str = cstr_to_string(pattern);
            let content = &s.content;
            let mut results: Vec<i32> = Vec::new();
            
            if use_regex {
                let re = if case_sensitive { regex::Regex::new(&pattern_str) }
                else { regex::RegexBuilder::new(&pattern_str).case_insensitive(true).build() };
                if let Ok(re) = re {
                    for mat in re.find_iter(content) {
                        let start = mat.start();
                        let line = content[..start].lines().count() as i32;
                        let last_nl = content[..start].rfind('\n').map(|p| p as i32 + 1).unwrap_or(0);
                        results.extend_from_slice(&[line, start as i32 - last_nl + 1, mat.len() as i32]);
                        if results.len() / 3 >= max_results as usize { break; }
                    }
                }
            } else {
                let search = if case_sensitive { pattern_str.clone() } else { pattern_str.to_lowercase() };
                let haystack = if case_sensitive { content.clone() } else { content.to_lowercase() };
                let pat_len = pattern_str.len() as i32;
                let mut start = 0;
                while let Some(pos) = haystack[start..].find(&search) {
                    let abs = start + pos;
                    if whole_word {
                        let before_ok = abs == 0 || !content.as_bytes()[abs-1].is_ascii_alphanumeric();
                        let after_ok = abs + pattern_str.len() >= content.len() || !content.as_bytes()[abs + pattern_str.len()].is_ascii_alphanumeric();
                        if !before_ok || !after_ok { start = abs + 1; continue; }
                    }
                    let line = content[..abs].lines().count() as i32;
                    let last_nl = content[..abs].rfind('\n').map(|p| p as i32 + 1).unwrap_or(0);
                    results.extend_from_slice(&[line, abs as i32 - last_nl + 1, pat_len]);
                    if results.len() / 3 >= max_results as usize { break; }
                    start = abs + 1;
                }
            }
            
            let len = results.len() as i32;
            let ptr = results.as_mut_ptr();
            std::mem::forget(results);
            ptr
        } else { ptr::null_mut() }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_editor_1replace_1all(_: *mut u8, _: *mut u8, pattern: *const c_char, replacement: *const c_char, case_sensitive: bool, _whole_word: bool, use_regex: bool) -> i32 {
    unsafe {
        if let Some(state) = &STATE {
            let mut s = state.lock().unwrap();
            let pattern_str = cstr_to_string(pattern);
            let replacement_str = cstr_to_string(replacement);
            let old_content = s.content.clone();
            let mut count = 0;
            
            if use_regex {
                let re = if case_sensitive { regex::Regex::new(&pattern_str) }
                else { regex::RegexBuilder::new(&pattern_str).case_insensitive(true).build() };
                if let Ok(re) = re {
                    count = re.find_iter(&s.content).count() as i32;
                    s.content = re.replace_all(&s.content, &replacement_str).to_string();
                }
            } else {
                let search = if case_sensitive { pattern_str.clone() } else { pattern_str.to_lowercase() };
                let haystack = if case_sensitive { s.content.clone() } else { s.content.to_lowercase() };
                let mut new_content = String::new();
                let mut last_end = 0;
                for mat in haystack.match_indices(&search) {
                    new_content.push_str(&s.content[last_end..mat.0]);
                    new_content.push_str(&replacement_str);
                    last_end = mat.0 + pattern_str.len();
                    count += 1;
                }
                new_content.push_str(&s.content[last_end..]);
                s.content = new_content;
            }
            
            if count > 0 { s.undo_stack.push(old_content); s.redo_stack.clear(); s.modified = true; }
            count
        } else { 0 }
    }
}

// ===== 文件操作 =====

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_file_1read(_: *mut u8, _: *mut u8, path: *const c_char) -> *mut c_char {
    unsafe {
        let path_str = cstr_to_string(path);
        match fs::read_to_string(&path_str) {
            Ok(content) => string_to_cstr(&content),
            Err(_) => ptr::null_mut(),
        }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_file_1write(_: *mut u8, _: *mut u8, path: *const c_char, content: *const c_char) -> bool {
    unsafe {
        let path_str = cstr_to_string(path);
        let content_str = cstr_to_string(content);
        fs::write(&path_str, &content_str).is_ok()
    }
}

// ===== 行操作 =====

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_line_1sort(_: *mut u8, _: *mut u8, reverse: bool) -> *mut c_char {
    unsafe {
        if let Some(state) = &STATE {
            let mut s = state.lock().unwrap();
            let old = s.content.clone();
            let mut lines: Vec<&str> = s.content.lines().collect();
            if reverse { lines.sort_by(|a, b| b.cmp(a)); } else { lines.sort(); }
            s.content = lines.join("\n");
            s.undo_stack.push(old);
            s.redo_stack.clear();
            s.modified = true;
            string_to_cstr(&s.content)
        } else { ptr::null_mut() }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_line_1remove_1duplicates(_: *mut u8, _: *mut u8) -> *mut c_char {
    unsafe {
        if let Some(state) = &STATE {
            let mut s = state.lock().unwrap();
            let old = s.content.clone();
            let mut seen = std::collections::HashSet::new();
            let lines: Vec<&str> = s.content.lines().filter(|l| seen.insert(*l)).collect();
            s.content = lines.join("\n");
            s.undo_stack.push(old);
            s.redo_stack.clear();
            s.modified = true;
            string_to_cstr(&s.content)
        } else { ptr::null_mut() }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_line_1reverse(_: *mut u8, _: *mut u8) -> *mut c_char {
    unsafe {
        if let Some(state) = &STATE {
            let mut s = state.lock().unwrap();
            let old = s.content.clone();
            let mut lines: Vec<&str> = s.content.lines().collect();
            lines.reverse();
            s.content = lines.join("\n");
            s.undo_stack.push(old);
            s.redo_stack.clear();
            s.modified = true;
            string_to_cstr(&s.content)
        } else { ptr::null_mut() }
    }
}

// ===== 大小写 =====

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_text_1to_1uppercase(_: *mut u8, _: *mut u8) -> *mut c_char {
    unsafe {
        if let Some(state) = &STATE {
            let mut s = state.lock().unwrap();
            let old = s.content.clone();
            s.content = s.content.to_uppercase();
            s.undo_stack.push(old);
            s.redo_stack.clear();
            s.modified = true;
            string_to_cstr(&s.content)
        } else { ptr::null_mut() }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_text_1to_1lowercase(_: *mut u8, _: *mut u8) -> *mut c_char {
    unsafe {
        if let Some(state) = &STATE {
            let mut s = state.lock().unwrap();
            let old = s.content.clone();
            s.content = s.content.to_lowercase();
            s.undo_stack.push(old);
            s.redo_stack.clear();
            s.modified = true;
            string_to_cstr(&s.content)
        } else { ptr::null_mut() }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_text_1capitalize(_: *mut u8, _: *mut u8) -> *mut c_char {
    unsafe {
        if let Some(state) = &STATE {
            let mut s = state.lock().unwrap();
            let old = s.content.clone();
            s.content = s.content.lines().map(|line| {
                let mut chars = line.chars();
                match chars.next() {
                    None => String::new(),
                    Some(f) => f.to_uppercase().to_string() + chars.as_str(),
                }
            }).collect::<Vec<_>>().join("\n");
            s.undo_stack.push(old);
            s.redo_stack.clear();
            s.modified = true;
            string_to_cstr(&s.content)
        } else { ptr::null_mut() }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_text_1invert_1case(_: *mut u8, _: *mut u8) -> *mut c_char {
    unsafe {
        if let Some(state) = &STATE {
            let mut s = state.lock().unwrap();
            let old = s.content.clone();
            s.content = s.content.chars().map(|c| {
                if c.is_uppercase() { c.to_lowercase().next().unwrap_or(c) }
                else { c.to_uppercase().next().unwrap_or(c) }
            }).collect();
            s.undo_stack.push(old);
            s.redo_stack.clear();
            s.modified = true;
            string_to_cstr(&s.content)
        } else { ptr::null_mut() }
    }
}

// ===== 格式化 =====

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_format_1json(_: *mut u8, _: *mut u8, content: *const c_char) -> *mut c_char {
    unsafe {
        let content_str = cstr_to_string(content);
        match serde_json::from_str::<serde_json::Value>(&content_str) {
            Ok(val) => string_to_cstr(&serde_json::to_string_pretty(&val).unwrap_or(content_str)),
            Err(_) => string_to_cstr(&content_str),
        }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_format_1xml(_: *mut u8, _: *mut u8, content: *const c_char) -> *mut c_char {
    unsafe {
        let content_str = cstr_to_string(content);
        let mut result = String::new();
        let mut indent = 0;
        for ch in content_str.chars() {
            match ch {
                '<' => {
                    if !result.is_empty() && !result.ends_with('\n') { result.push('\n'); result.push_str(&"  ".repeat(indent)); }
                    result.push(ch);
                }
                '>' => {
                    result.push(ch);
                    if result.ends_with("/>") || result.ends_with("</") {} else if !result.ends_with("</") { indent += 1; }
                    result.push('\n'); result.push_str(&"  ".repeat(indent));
                }
                _ => result.push(ch),
            }
        }
        string_to_cstr(&result.trim())
    }
}

// ===== 统计 =====

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_stats_1get_1lines(_: *mut u8, _: *mut u8) -> i32 {
    unsafe {
        if let Some(state) = &STATE { state.lock().unwrap().content.lines().count() as i32 } else { 0 }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_stats_1get_1words(_: *mut u8, _: *mut u8) -> i32 {
    unsafe {
        if let Some(state) = &STATE { state.lock().unwrap().content.split_whitespace().count() as i32 } else { 0 }
    }
}

#[no_mangle]
pub extern "C" fn Java_com_mynotepad_bridge_NativeBridge_stats_1get_1chars(_: *mut u8, _: *mut u8) -> i32 {
    unsafe {
        if let Some(state) = &STATE { state.lock().unwrap().content.len() as i32 } else { 0 }
    }
}
