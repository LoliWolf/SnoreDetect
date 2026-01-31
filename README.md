# SnoreDetector (鼾声检测器)

SnoreDetector 是一个 Android 应用程序，用于在睡眠期间检测和记录鼾声。它使用本地规则算法（Rule-based Algorithm）分析音频信号，保护用户隐私，无需上传数据到云端。

## 核心功能

*   **实时检测**：使用前台服务持续监听麦克风输入。
*   **本地分析**：基于 RMS（均方根）比率和底噪校准的算法检测鼾声。
*   **数据记录**：使用 Room 数据库存储睡眠会话和鼾声事件。
*   **可视化**：通过 Jetpack Compose 构建的图表展示鼾声统计。
*   **音频回放**：支持回放检测到的鼾声片段。

## 技术栈

*   **语言**: Kotlin
*   **UI 框架**: Jetpack Compose (Material3)
*   **架构**: MVVM (Model-View-ViewModel)
*   **数据库**: Room
*   **异步处理**: Kotlin Coroutines & Flow
*   **构建工具**: Gradle 8.5 (Android SDK 34)

## 快速开始

1.  **克隆仓库**:
    ```bash
    git clone https://github.com/LoliWolf/SnoreDetect.git
    ```
2.  **打开项目**: 使用 Android Studio (推荐 Ladybug 或更高版本) 打开项目根目录。
3.  **构建**:
    ```bash
    ./gradlew assembleDebug
    ```
4.  **运行**: 连接 Android 设备或模拟器，运行 `app` 模块。

## 隐私声明

本项目所有音频处理均在本地设备完成，不会收集或上传任何用户音频数据。

## 许可证

[MIT License](LICENSE) (如有)
