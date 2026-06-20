# mynotepad--

一个高性能的现代文本编辑器，模仿 [notepad--](https://github.com/cxasm/notepad--) 的功能。

## 技术栈

- **核心逻辑**: Rust (高性能文件处理、文本操作、十六进制编辑)
- **UI 界面**: Kotlin Multiplatform Desktop (Compose)
- **绑定层**: UniFFI (自动生成 Kotlin/Rust 绑定)

## 项目结构

```
mynotepad--/
├── rust-core/              # Rust 核心库
│   ├── src/
│   │   ├── lib.rs          # UniFFI 绑定入口
│   │   ├── editor/         # 编辑器模块 (文本/十六进制)
│   │   ├── file/           # 文件管理模块
│   │   ├── search/         # 搜索模块
│   │   └── utils/          # 工具模块
│   ├── Cargo.toml
│   └── build.rs
├── kotlin-ui/              # Kotlin UI 项目
│   ├── composeApp/
│   │   └── src/desktopMain/kotlin/com/mynotepad/
│   │       ├── Main.kt
│   │       └── ui/MainScreen.kt
│   ├── build.gradle.kts
│   └── settings.gradle.kts
└── README.md
```

## 功能

- 多标签页编辑
- 语法高亮 (50+ 语言)
- 查找替换 (正则支持)
- 十六进制编辑器
- 编码支持 (UTF-8, UTF-16, GBK 等)
- 撤销/重做
- 深色/浅色主题
- 文件监视

## 开发

### 前提条件

- Rust 工具链
- JDK 17+
- Android Studio (Kotlin Multiplatform 插件)

### 构建 Rust 核心库

```bash
cd rust-core
cargo build --release
```

### 运行应用

```bash
cd kotlin-ui
./gradlew run
```

## 许可证

MIT License
