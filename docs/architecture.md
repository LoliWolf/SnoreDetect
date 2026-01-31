# 系统架构文档 (Architecture)

## 1. 架构概览

本项目采用 **MVVM (Model-View-ViewModel)** 架构，结合 Android Jetpack 组件。核心原则是关注点分离（Separation of Concerns）和单一数据源（Single Source of Truth）。

### 分层结构

1.  **UI Layer (Presentation)**
    *   **Components**: Jetpack Compose (Activities, Screens, Composables).
    *   **State Holder**: `ViewModel` (持有 UI State，处理用户交互).
    *   **Responsibility**: 渲染界面，不包含业务逻辑。

2.  **Domain/Service Layer**
    *   **Components**: `SnoreService`, `RuleScorer`, `AudioSource`.
    *   **Responsibility**: 核心业务逻辑执行。`SnoreService` 是连接音频采集、检测算法和数据存储的枢纽。

3.  **Data Layer**
    *   **Components**: Room Database (`SnoreDatabase`, `Dao`), `Repo`, `SettingsStore`.
    *   **Responsibility**: 数据持久化和配置管理。

## 2. 关键模块详解

### 2.1 音频模块 (`com.example.snoredetector.audio`)
*   **`AudioSource`**: 封装 `AudioRecord` API，提供 PCM 数据流。
*   **`PcmRingBuffer`**: 环形缓冲区，用于缓存音频数据以便进行分析和回溯录制。
*   **`WavWriter`**: 工具类，用于将 PCM 数据保存为 WAV 文件。

### 2.2 检测模块 (`com.example.snoredetector.detect`)
*   **`FeatureExtractor`**: 从音频帧中提取特征（如 RMS, ZCR）。
*   **`RuleScorer`**: 基于规则的评分器。比较当前帧能量与背景底噪，计算信噪比，结合过零率判断是否为鼾声。
*   **`TfliteClassifier`**: (预留/可选) TensorFlow Lite 模型加载器，用于机器学习分类。

### 2.3 服务模块 (`com.example.snoredetector.service`)
*   **`SnoreService`**: 前台服务 (Foreground Service)。
    *   生命周期独立于 UI。
    *   持有 `WakeLock` 确保 CPU 休眠时仍能录音。
    *   协调 `AudioSource` 读取数据，送入 `Scorer` 分析，结果存入 `Repo`。

### 2.4 数据模块 (`com.example.snoredetector.data`)
*   **`SnoreDatabase`**: Room 数据库实例。
*   **`Entities`**: `Session` (一次睡眠记录), `SnoreEvent` (单个鼾声事件)。
*   **`SettingsStore`**: 基于 DataStore Preferences 存储用户设置（如灵敏度阈值）。

## 3. 数据流 (Data Flow)

1.  **音频输入**: Mic -> `AudioSource` -> PCM Byte Array.
2.  **处理**: PCM -> `SnoreService` -> `FeatureExtractor` -> `RuleScorer` -> Score (Float).
3.  **判定**: If Score > Threshold -> Trigger Event.
4.  **存储**: Event -> `Repo` -> `SnoreDatabase`.
5.  **展示**: `SnoreDatabase` -> `Flow<List<Event>>` -> `ViewModel` -> `Compose UI`.

## 4. 依赖注入

目前采用手动依赖注入（Manual DI），通过 `AppGraph` 单例管理全局依赖（如 Database, Repo, Settings）。
