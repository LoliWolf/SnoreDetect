# 开发工作流 (Workflows)

## 1. 环境配置

*   **JDK**: 推荐 JDK 17 或 21。如果使用 JDK 23，必须配置 JVM 参数以允许 Kapt 访问内部 API (见 `lessons_learned.md`)。
*   **Android Studio**: Ladybug (2024.x) 或更高版本。
*   **Android SDK**: Target SDK 34, Min SDK 26 (Android 8.0)。

## 2. 构建与运行

### 命令行构建
```bash
# 构建 Debug APK
./gradlew assembleDebug

# 构建 Release APK
./gradlew assembleRelease
```

### 常见任务
*   **添加新页面**:
    1. 在 `ui/screens` 创建 Composable。
    2. 在 `ui/Nav.kt` 添加路由定义。
    3. 在 `MainActivity.kt` 或 `NavHost` 中配置导航目标。
*   **修改数据库**:
    1. 修改 `Entities.kt` 中的数据类。
    2. 更新 `SnoreDatabase` 版本号。
    3. 提供 Migration 策略或（在开发期）允许破坏性迁移。

## 3. 调试指南

*   **日志过滤**: 使用 Logcat 过滤 tag `SnoreDetector` 或 `SnoreService`。
*   **数据库查看**: 使用 Android Studio 的 **App Inspection** 工具实时查看 Room 数据库内容。
*   **音频调试**: `WavWriter` 类可用于将中间处理的 PCM 数据转存为 WAV 文件，导出到电脑用 Audacity 分析。

## 4. 发布流程

1.  更新 `build.gradle` 中的 `versionCode` 和 `versionName`。
2.  配置 `signingConfigs` (Release Keystore)。
3.  运行 `./gradlew bundleRelease` 生成 AAB 文件用于 Play Store 发布。
