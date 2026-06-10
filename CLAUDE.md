# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

Legado (开源阅读) 是一个 Android 电子书阅读器，主要使用 Kotlin 开发，包含 Vue 3 Web 前端。Application ID: `shutiao.reader`

## 常用命令

### Android 构建
```bash
# 构建 Debug APK
./gradlew assembleAppDebug

# 构建 Release APK
./gradlew assembleAppRelease

# 清理构建
./gradlew clean

# 安装到设备
./gradlew installAppDebug
```

### Web 前端构建
```bash
cd modules/web
pnpm install
pnpm build
# 构建产物会自动复制到 app/src/main/assets/web/vue/
```

## 架构概览

### 模块结构
- **`:app`** - 主应用模块
- **`:modules:rhino`** - Mozilla Rhino JS 引擎封装
- **`modules/web`** - Vue 3 + TypeScript Web 管理界面 (单独用 pnpm 构建)

### 核心架构模式
- **MVVM**: ViewModel + LiveData/Flow (`base/` 目录)
- **Room 数据库**: KSP 代码生成，schema 版本 83
- **协程**: 全项目使用 Kotlin Coroutines
- **ViewBinding**: UI 绑定 (无 DataBinding)
- **EventBus**: 跨组件通信

### 关键目录 (`app/src/main/java/io/legado/app/`)

| 目录 | 职责 |
|------|------|
| `model/analyzeRule/` | 规则解析引擎 (JSoup/XPath/JsonPath/Regex/JS) |
| `model/webBook/` | 在线书籍抓取 |
| `model/fileBook/` | 本地文件解析 (EPUB/MOBI/PDF/CBZ) |
| `data/` | Room 数据库、DAO、实体类 |
| `ui/` | Activity/Fragment/ViewModel |
| `service/` | Android 服务 (音频、TTS、缓存、导出) |
| `web/` | 内嵌 NanoHTTPD Web 服务器 |
| `api/` | Content Provider 和 REST API |
| `lib/` | 第三方库封装 (Cronet/WebDAV/EPUB等) |
| `help/` | 工具类和辅助函数 |
| `utils/` | Kotlin 扩展函数 |

### 重要文件

| 文件 | 说明 |
|------|------|
| `gradle/libs.versions.toml` | 依赖版本目录 |
| `app/build.gradle` | 构建配置 (签名、ABI splits、build types) |
| `data/AppDatabase.kt` | Room 数据库定义 |
| `model/ReadBook.kt` | 核心阅读状态管理 |
| `model/analyzeRule/AnalyzeRule.kt` | 规则解析引擎 |
| `web/HttpServer.kt` | 内嵌 Web 服务器 |

## 构建配置

- **minSdk 26**, targetSdk/compileSdk 36
- **JVM toolchain**: Java 17
- **ABI splits**: armeabi-v7a, arm64-v8a, x86, x86_64, universal
- **Build types**: debug (`.debug`), release (`.release`, R8 full mode)
- **版本号**: `versionName = "3." + yy.MMddHH`, `versionCode = 10000 + git commit count`

## 数据库迁移

Room schema 版本 83。v1-79 使用破坏性迁移，v80+ 有显式迁移定义在 `data/DatabaseMigrations.kt`。

## Web API

应用内嵌 Web 服务器提供 REST API (HTTP:1122, WebSocket:1235)，详见 `api.md`。

## CI/CD

- **test.yml**: Push/PR 触发，构建并发布 beta 版本
- **release.yml**: 每月 1/15 日定时发布正式版
- **web.yml**: Web 前端变更时自动构建
