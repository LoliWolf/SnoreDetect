# 经验教训 (Lessons Learned)

本文档记录在项目开发过程中遇到的坑、解决方案及最佳实践。**复利工程的核心在于不犯同样的错误。**

## 1. 环境与构建

### [Fixed] JDK 23 与 Kapt 的兼容性问题
*   **问题**: 使用 JDK 23 编译项目时，Kapt 报错 `IllegalAccessError: class com.sun.tools.javac.api.JavacTool cannot access class com.sun.tools.javac.main.JavaCompiler`。
*   **原因**: JDK 16+ 引入了强封装，Kapt 需要访问一些未导出的内部 API。
*   **解决方案**: 在 `gradle.properties` 中添加以下 JVM 参数：
    ```properties
    org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8 \
      --add-opens=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED \
      --add-opens=jdk.compiler/com.sun.tools.javac.main=ALL-UNNAMED
    kotlin.daemon.jvmargs=--add-opens=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED
    ```

## 2. Android 组件

### [Rule] 前台服务与麦克风权限
*   **规则**: 在 Android 14 (SDK 34) 及以上版本，使用前台服务访问麦克风时，必须在 Manifest 中显式声明 `foregroundServiceType="microphone"`。
*   **代码参考**: `AndroidManifest.xml` 中的 `<service>` 标签。
*   **影响**: 如果漏写，服务启动后尝试录音会抛出 `SecurityException`。

### [Rule] Jetpack Compose 依赖
*   **经验**: 确保 `androidx.compose.compiler` 版本与 Kotlin 版本严格对应。当前项目使用 Kotlin Gradle Plugin 自动管理的 Compose Compiler 版本，通常无需手动指定版本号，但在升级 Kotlin 时需注意兼容性。

## 3. Git 协作

### [Workflow] 大文件处理
*   **教训**: 不要将 `gradle/wrapper/gradle-*.zip` 或构建产物 (`build/`, `*.apk`) 提交到仓库。
*   **解决**: 确保 `.gitignore` 配置正确。如果已误提交，需使用 `git rm --cached` 移除并配合 `git commit --amend` 清理历史（如果是最近一次提交）。
