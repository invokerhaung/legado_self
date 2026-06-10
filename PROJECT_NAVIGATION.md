# Legado 项目导航

本文档帮助快速熟悉 legado (开源阅读) 项目的代码结构和各类的职责。

## 目录

- [项目架构总览](#项目架构总览)
- [模块结构](#模块结构)
- [数据层 (data/)](#数据层)
- [模型层 (model/)](#模型层)
- [UI 层 (ui/)](#ui-层)
- [服务层 (service/)](#服务层)
- [帮助层 (help/)](#帮助层)
- [工具层 (utils/)](#工具层)
- [基础层 (base/)](#基础层)
- [常量层 (constant/)](#常量层)
- [API 层 (api/)](#api-层)
- [Web 层 (web/)](#web-层)
- [库层 (lib/)](#库层)
- [导航流程](#导航流程)

---

## 项目架构总览

```
┌─────────────────────────────────────────────────────────┐
│                    UI 层 (ui/)                           │
│  Activity / Fragment / ViewModel / Adapter / Widget      │
├─────────────────────────────────────────────────────────┤
│                  模型层 (model/)                          │
│  ReadBook / AudioPlay / AnalyzeRule / WebBook / FileBook │
├─────────────────────────────────────────────────────────┤
│                  服务层 (service/)                         │
│  AudioPlay / ReadAloud / Cache / Export / WebService     │
├─────────────────────────────────────────────────────────┤
│                  数据层 (data/)                           │
│  Room Database / DAO / Entity                            │
├─────────────────────────────────────────────────────────┤
│              帮助层 (help/) + 工具层 (utils/)              │
│  Config / HTTP / Glide / Crypto / Extensions             │
├─────────────────────────────────────────────────────────┤
│          基础层 (base/) + 常量层 (constant/)               │
│  BaseActivity / BaseViewModel / AppConst / PreferKey     │
├─────────────────────────────────────────────────────────┤
│     库层 (lib/) + API 层 (api/) + Web 层 (web/)          │
│  Cronet / EPUB / MOBI / WebDAV / NanoHTTPD              │
└─────────────────────────────────────────────────────────┘
```

**架构模式**: MVVM (ViewModel + LiveData/Flow) + Room + Coroutines + ViewBinding + EventBus

---

## 模块结构

| 模块 | 说明 |
|------|------|
| `:app` | 主应用模块 |
| `:modules:rhino` | Mozilla Rhino JS 引擎封装，提供 `javax.script.*` 接口 |
| `modules/web` | Vue 3 + TypeScript Web 管理界面 (pnpm 单独构建) |

---

## 数据层

> 路径: `app/src/main/java/io/legado/app/data/`

### 顶层文件

| 文件 | 说明 |
|------|------|
| `AppDatabase.kt` | Room 数据库定义 (v84)，声明 16 张表和 1 个视图，暴露所有 DAO |
| `DatabaseMigrations.kt` | 手动迁移 (v80→81, v81→82, v82→83)，破坏性迁移用于 v1-79 |
| `DaoUtils.kt` | DAO 工具函数，逗号分隔的分组字符串去重排序 |

### DAO 接口 (`dao/`)

| DAO | 表 | 说明 |
|-----|-----|------|
| `BookDao` | `books` | 书籍 CRUD，按分组/关键词/URL 查询 |
| `BookChapterDao` | `chapters` | 章节列表、索引查询、字数更新 |
| `BookGroupDao` | `book_groups` | 书架分组管理，位掩码 ID 分配 |
| `BookSourceDao` | `book_sources` | 书源管理 (最复杂)，支持启用/探索/登录状态过滤 |
| `BookmarkDao` | `bookmarks` | 书签 CRUD，按书名+作者查询 |
| `CacheDao` | `caches` | 通用 KV 缓存，支持过期时间 |
| `CookieDao` | `cookies` | 按 URL 存储 HTTP Cookie |
| `DictRuleDao` | `dictRules` | 字典规则管理 |
| `HttpTTSDao` | `httpTTS` | 在线 TTS 引擎配置 |
| `KeyboardAssistsDao` | `keyboardAssists` | 键盘辅助条目 |
| `ReadRecordDao` | `readRecord` | 按会话记录阅读时间 |
| `ReplaceRuleDao` | `replace_rules` | 净化替换规则，支持作用域匹配 |
| `RuleSubDao` | `ruleSubs` | 规则订阅源管理 |
| `SearchKeywordDao` | `search_keywords` | 搜索历史，按频率/时间排序 |
| `ServerDao` | `servers` | 远程服务器配置 (WebDAV) |
| `TxtTocRuleDao` | `txtTocRules` | TXT 目录正则检测规则 |

### 实体类 (`entities/`)

| 实体 | 表 | 说明 |
|------|-----|------|
| `Book` | `books` | 核心实体，书架上的书，含元数据、阅读进度、分组、阅读配置 |
| `BookChapter` | `chapters` | 单个章节，复合主键 (bookUrl + url) |
| `BookGroup` | `book_groups` | 书架分组，位掩码 ID (用户组正数，内置组负数) |
| `BookSource` | `book_sources` | 书源/网站配置，含 5 个嵌入式规则对象 (JSON) |
| `BookSourcePart` | 视图 | 轻量级书源投影，不含规则 JSON |
| `Bookmark` | `bookmarks` | 用户书签 |
| `Cache` | `caches` | KV 缓存 |
| `Cookie` | `cookies` | HTTP Cookie |
| `DictRule` | `dictRules` | 字典规则 |
| `HttpTTS` | `httpTTS` | 在线 TTS 配置 |
| `KeyboardAssist` | `keyboardAssists` | 键盘辅助 |
| `ReadRecord` | `readRecord` | 阅读会话记录 |
| `ReplaceRule` | `replace_rules` | 净化替换规则 |
| `RuleSub` | `ruleSubs` | 规则订阅 |
| `SearchKeyword` | `search_keywords` | 搜索关键词 |
| `Server` | `servers` | 服务器配置 |
| `TxtTocRule` | `txtTocRules` | TXT 目录规则 |
| `SearchBook` | - | 搜索结果 (非表实体) |
| `BookProgress` | - | 阅读进度快照 |
| `VideoResolution` | - | 视频分辨率 |

### 接口 (`entities/`)

| 接口 | 说明 |
|------|------|
| `BaseBook` | Book/SearchBook 的公共契约 |
| `BaseSource` | BookSource/HttpTTS 的公共契约，含登录、JS 执行 |

### 规则实体 (`entities/rule/`)

| 类 | 说明 |
|-----|------|
| `BookInfoRule` | 书籍详情页提取规则 |
| `BookListRule` | 列表提取规则接口 (SearchRule/ExploreRule 共用) |
| `ContentRule` | 章节内容提取规则 |
| `ExploreKind` | 发现/探索分类 |
| `ExploreRule` | 发现页提取规则 |
| `SearchRule` | 搜索结果提取规则 |
| `TocRule` | 目录页提取规则 |
| `ReviewRule` | 段落评论规则 |
| `RowUi` | 登录表单 UI 行定义 |
| `FlexChildStyle` | Flex 布局样式 |
| `ExploreKind` | 探索分类项 |

---

## 模型层

> 路径: `app/src/main/java/io/legado/app/model/`

### 顶层文件

| 文件 | 说明 |
|------|------|
| `ReadBook.kt` | **核心单例**，管理整个阅读会话：当前书、章节列表、阅读位置、翻页、进度同步、TTS 集成 |
| `AudioPlay.kt` | 音频书播放状态单例，跨 Activity/Service 共享 |
| `BookCover.kt` | 封面图片加载 (Glide)，支持模糊、默认封面 |
| `CacheBook.kt` | 章节后台缓存下载管理，含重试和并发控制 |
| `CheckSource.kt` | 书源批量校验配置 |
| `Debug.kt` | 书源调试工具，端到端测试书源管道 |
| `Download.kt` | 文件下载便捷对象 |
| `ImageProvider.kt` | 阅读器图片加载和 Bitmap 缓存 |
| `LrcParser.kt` | LRC 歌词解析，支持双语歌词 |
| `ReadAloud.kt` | TTS 朗读管理，分发命令到 TTS/HTTP 朗读服务 |
| `ReadTimeRecorder.kt` | 阅读时间追踪，引用计数避免重复计时 |
| `SharedJsScope.kt` | 共享 Rhino JS 作用域缓存 |

### 规则解析引擎 (`analyzeRule/`)

| 文件 | 说明 |
|------|------|
| `AnalyzeRule.kt` | **主规则引擎**，支持 CSS/XPath/JsonPath/Regex/JS，自动检测规则类型，支持链式调用和变量存储 |
| `AnalyzeUrl.kt` | URL 解析和执行，处理 `@js`/`{{}}` 插值、请求选项、Cookie、限流、WebView 加载 |
| `RuleAnalyzer.kt` | 底层字符串分词器，按 `&&`/`||`/`%%` 分割规则 |
| `AnalyzeByJSoup.kt` | JSoup CSS 选择器提取，支持复杂索引和步长 |
| `AnalyzeByJSonPath.kt` | JsonPath JSON 提取 |
| `AnalyzeByXPath.kt` | XPath HTML/XML 提取 |
| `AnalyzeByRegex.kt` | 正则表达式链式提取 |
| `RuleCombiner.kt` | 多规则结果合并 (交织/拼接) |
| `RuleData.kt` | 内存变量存储 |
| `RuleDataInterface.kt` | 变量存储接口，大值自动路由 |
| `CustomUrl.kt` | URL + JSON 属性构造工具 |

### 在线书籍获取 (`webBook/`)

| 文件 | 说明 |
|------|------|
| `WebBook.kt` | **在线书源操作门面**：搜索、获取书籍信息、目录、内容 |
| `BookList.kt` | 解析搜索/发现结果页 |
| `BookInfo.kt` | 解析书籍详情页 |
| `BookChapterList.kt` | 解析目录页，支持多页目录 |
| `BookContent.kt` | 解析章节内容页，处理清洗和图片 |
| `SearchModel.kt` | 并发多源搜索管理 |
| `ExploreOption.kt` | 发现页动态筛选选项 |

### 本地文件解析 (`fileBook/`)

| 文件 | 说明 |
|------|------|
| `FileBook.kt` | **本地文件操作门面**，按扩展名路由到对应处理器 |
| `BaseFileBook.kt` | 文件处理器接口 |
| `TextFile.kt` | TXT 文件解析，自动编码检测，正则分章 |
| `EpubFile.kt` | EPUB 解析 |
| `PdfFile.kt` | PDF 解析 (PdfRenderer) |
| `MobiFile.kt` | MOBI/AZW3 解析 |
| `CbzFile.kt` | CBZ 漫画 ZIP 解析 |
| `ZipFileWrapper.kt` | ZIP 文件访问抽象接口 |
| `LocalZipWrapper.kt` | 本地 ZIP 实现 |
| `RemoteZipWrapper.kt` | WebDAV 远程 ZIP 实现 (HTTP range) |
| `ContentZipWrapper.kt` | Content URI ZIP 实现 |
| `LocalArchiveWrapper.kt` | 非 ZIP 归档实现 (RAR/7z/tar) |

### 远程书籍 (`remote/`)

| 文件 | 说明 |
|------|------|
| `RemoteBook.kt` | 远程文件数据类 |
| `RemoteBookManager.kt` | 远程存储操作抽象基类 |
| `RemoteBookWebDav.kt` | WebDAV 实现 |

---

## UI 层

> 路径: `app/src/main/java/io/legado/app/ui/`

### 主界面 (`main/`)

| 目录/文件 | 说明 |
|-----------|------|
| `MainActivity.kt` | 应用入口，ViewPager + BottomNav 三 Tab |
| `MainViewModel.kt` | 启动任务：WebDAV 备份同步、线程池、更新计数 |
| `main/bookshelf/` | 书架 Tab，两种样式 (style1 分组/ style2 平铺) |
| `main/explore/` | 发现 Tab，浏览书源探索规则 |
| `main/my/` | 我的 Tab，设置、备份、关于、统计 |

### 书籍相关 (`book/`)

#### 阅读器 (`book/read/`)

| 文件 | 说明 |
|------|------|
| `ReadBookActivity.kt` | 全屏阅读器 Activity |
| `ReadBookViewModel.kt` | 章节加载、阅读位置、内容处理 |
| `ReadMenu.kt` / `MangaMenu.kt` | 阅读器设置覆盖菜单 |
| `read/page/ReadView.kt` | 自定义页面渲染 View |
| `read/page/PageView.kt` | 单页视图 |
| `read/page/ContentTextView.kt` | 文本内容渲染 |
| `read/page/AutoPager.kt` | 自动翻页控制器 |
| `read/page/delegate/` | 翻页动画：滚动、仿真卷页、覆盖、滑动、水平、无动画 |
| `read/page/entities/` | 渲染数据模型：TextChapter、TextPage、TextLine、TextParagraph |
| `read/page/provider/ChapterContentParser.kt` | 章节内容解析为可渲染实体树 |
| `read/config/` | 阅读器配置对话框：自动阅读、背景文字、朗读、字体、点击区域等 |

#### 音频播放器 (`book/audio/`)

| 文件 | 说明 |
|------|------|
| `AudioPlayActivity.kt` | 音频播放界面 |
| `AudioPlayViewModel.kt` | 音频状态管理 |

#### 漫画阅读器 (`book/manga/`)

| 文件 | 说明 |
|------|------|
| `ReadMangaActivity.kt` | 垂直滚动漫画阅读器 |
| `ReadMangaViewModel.kt` | 漫画页面加载 |
| `manga/recyclerview/` | 自定义组件：WebtoonRecyclerView、MangaAdapter |
| `manga/entities/` | 数据模型：MangaChapter、MangaPage |
| `manga/config/` | 设置：色彩滤镜、电子纸、页脚 |

#### 视频播放器 (`book/video/`)

| 文件 | 说明 |
|------|------|
| `VideoPlayActivity.kt` | ExoPlayer/Media3 视频播放，手势控制 |
| `VideoViewModel.kt` | 视频加载 |

#### 书籍信息 (`book/info/`)

| 文件 | 说明 |
|------|------|
| `BookInfoActivity.kt` | 书籍详情页 |
| `BookInfoViewModel.kt` | 详情加载 |
| `info/edit/BookInfoEditActivity.kt` | 手动编辑书籍元数据 |

#### 搜索 (`book/search/`)

| 文件 | 说明 |
|------|------|
| `SearchActivity.kt` | 全局搜索，多源并发 |
| `SearchViewModel.kt` | 搜索状态管理 |

#### 书内搜索 (`book/searchContent/`)

| 文件 | 说明 |
|------|------|
| `SearchContentActivity.kt` | 书内文本搜索 |

#### 目录 (`book/toc/`)

| 文件 | 说明 |
|------|------|
| `TocActivity.kt` | 目录页 (章节列表 + 书签) |
| `ChapterListFragment.kt` | 章节列表 |
| `BookmarkFragment.kt` | 书签列表 |
| `toc/rule/` | TXT 目录规则管理 |

#### 书源管理 (`book/source/`)

| 文件 | 说明 |
|------|------|
| `source/manage/BookSourceActivity.kt` | 书源列表管理 |
| `source/edit/BookSourceEditActivity.kt` | 书源规则编辑器 |
| `source/debug/BookSourceDebugActivity.kt` | 书源调试工具 |

#### 其他

| 目录 | 说明 |
|------|------|
| `book/explore/` | 发现详情页 |
| `book/changesource/` | 切换书源/章节源 |
| `book/changecover/` | 更换封面 |
| `book/bookmark/` | 书签管理 |
| `book/rss/` | RSS 阅读 |
| `book/import/local/` | 本地导入 |
| `book/import/remote/` | WebDAV 远程导入 |
| `book/manage/` | 书架批量管理 |
| `book/group/` | 分组管理 |

### 设置 (`config/`)

| 文件 | 说明 |
|------|------|
| `ConfigActivity.kt` | 设置宿主 Activity |
| `ThemeConfigFragment.kt` | 主题外观设置 |
| `OtherConfigFragment.kt` | 其他设置 |
| `BackupConfigFragment.kt` | 备份恢复设置 |
| `CoverConfigFragment.kt` | 封面显示设置 |
| `WelcomeConfigFragment.kt` | 欢迎页配置 |

### 替换规则 (`replace/`)

| 文件 | 说明 |
|------|------|
| `ReplaceRuleActivity.kt` | 净化规则管理 |
| `edit/ReplaceEditActivity.kt` | 规则编辑器 |

### 其他 UI 目录

| 目录 | 说明 |
|------|------|
| `about/` | 关于、阅读统计、崩溃日志、更新对话框 |
| `welcome/` | 启动欢迎页 |
| `association/` | Deep Link / Intent 处理，导入各种规则 |
| `dict/` | 字典查词 |
| `font/` | 字体选择 |
| `browser/` | 内置 WebView 浏览器 |
| `file/` | 文件管理器和选择器 |
| `login/` | 书源登录表单 |
| `widget/` | 可复用自定义 View 组件 |

### Widget 组件 (`widget/`)

| 组件 | 说明 |
|------|------|
| `TitleBar` | 标题栏 |
| `SearchView` | 搜索视图 |
| `SelectActionBar` | 批量操作栏 |
| `LrcView` | 歌词显示 |
| `CoverImageView` | 封面图片 |
| `PhotoView` | 双指缩放图片 |
| `CodeView` | 代码高亮编辑器 |
| `FastScrollRecyclerView` | 快速滚动列表 |
| `ItemTouchCallback` | 拖拽/滑动回调 |
| `dialog/` | 通用对话框 (Text、Code、Photo、Wait) |
| `recycler/` | RecyclerView 辅助组件 |
| `anima/` | 动画组件 (进度条、加载旋转、粒子爆炸) |

---

## 服务层

> 路径: `app/src/main/java/io/legado/app/service/`

| 服务 | 说明 |
|------|------|
| `AudioPlayService.kt` | 音频书播放前台服务，ExoPlayer + MediaSession |
| `BaseReadAloudService.kt` | 朗读服务抽象基类 |
| `TTSReadAloudService.kt` | 本地 TTS 引擎朗读 |
| `HttpReadAloudService.kt` | HTTP TTS 引擎朗读 |
| `CacheBookService.kt` | 章节后台缓存 |
| `CheckSourceService.kt` | 批量校验书源 |
| `DownloadService.kt` | 系统 DownloadManager 封装 |
| `ExportBookService.kt` | 书籍导出 (EPUB 等) |
| `WebService.kt` | 内嵌 NanoHTTPD Web 服务器 |
| `WebTileService.kt` | 快速设置磁贴开关 |

---

## 帮助层

> 路径: `app/src/main/java/io/legado/app/help/`

### 顶层

| 文件 | 说明 |
|------|------|
| `AppWebDav.kt` | WebDAV 同步阅读进度和备份 |
| `CacheManager.kt` | LRU 内存缓存 (50MB) |
| `ConcurrentRateLimiter.kt` | 每源并发/速率限制 |
| `CrashHandler.kt` | 全局崩溃处理 |
| `DefaultData.kt` | 内置默认数据导入 |
| `JsExtensions.kt` | **JS 桥接接口** (35KB)，暴露 HTTP/缓存/文件等给书源 JS |
| `JsEncodeUtils.kt` | JS 加密方法 (MD5/AES/RSA/Base64) |
| `ReplaceAnalyzer.kt` | 替换规则 JSON 解析 |
| `TTS.kt` | 轻量一次性 TTS |

### help/book/

| 文件 | 说明 |
|------|------|
| `BookHelp.kt` | 章节缓存、图片下载、封面加载 |
| `BookExtensions.kt` | Book 扩展函数 (类型检查、变量操作) |
| `BookFilter.kt` | 客户端书籍过滤 |
| `ContentProcessor.kt` | 内容净化处理 (替换规则、图片) |
| `ContentHelp.kt` | 段落重排算法 |

### help/config/

| 文件 | 说明 |
|------|------|
| `AppConfig.kt` | **中央配置对象**，读写所有 SharedPreferences 设置 |
| `ReadBookConfig.kt` | 阅读页配置 (动画、字体、间距、背景) |
| `ThemeConfig.kt` | 主题配置 (日夜模式、颜色) |
| `SourceConfig.kt` | 每源评分系统 |

### help/http/

| 文件 | 说明 |
|------|------|
| `HttpHelper.kt` | **共享 OkHttpClient 构建** |
| `CookieManager.kt` | OkHttp/WebView Cookie 同步 |
| `CookieStore.kt` | CookieJar 数据库实现 |
| `Cronet.kt` | Cronet (HTTP/3) 集成入口 |
| `BackstageWebView.kt` | 后台无头 WebView |
| `SSLHelper.kt` | 自签名证书/证书固定 |
| `StrResponse.kt` | HTTP 响应字符串封装 |

### help/glide/

| 文件 | 说明 |
|------|------|
| `LegadoGlideModule.kt` | Glide 模块配置 |
| `ImageLoader.kt` | 图片加载辅助 |
| `OkHttpModelLoader.kt` | OkHttp 图片加载器 |
| `MangaModelLoader.kt` | 漫画图片加载器 |
| `BlurTransformation.kt` | 模糊变换 |

### help/storage/

| 文件 | 说明 |
|------|------|
| `Backup.kt` | 创建备份 ZIP |
| `Restore.kt` | 恢复备份 |
| `BackupAES.kt` | 备份加密 |
| `ImportOldData.kt` | 旧版数据导入 |

### help/media/

| 文件 | 说明 |
|------|------|
| `AudioFocusController.kt` | 音频焦点状态机 |
| `SleepTimer.kt` | 睡眠定时器 |
| `MediaPlaybackNotification.kt` | 播放通知构建 |

### help/coroutine/

| 文件 | 说明 |
|------|------|
| `Coroutine.kt` | 链式协程封装 |
| `CompositeCoroutine.kt` | 协程集合管理 |

### help/crypto/

| 文件 | 说明 |
|------|------|
| `SymmetricCryptoAndroid.kt` | 对称加密 (AES/DES) |
| `AsymmetricCrypto.kt` | 非对称加密 (RSA) |
| `Sign.kt` | 数字签名 |

---

## 工具层

> 路径: `app/src/main/java/io/legado/app/utils/`

80+ 个扩展函数文件，按类型组织：

| 分类 | 文件 | 说明 |
|------|------|------|
| **Activity** | `ActivityExtensions.kt` | 全屏、状态栏、软键盘 |
| **View** | `ViewExtensions.kt` | 可见性、点击防抖、测量 |
| **Context** | `ContextExtensions.kt` | SP、PendingIntent、剪贴板 |
| **String** | `StringExtensions.kt` | 数字/URL 判断、分割 |
| **File** | `FileExtensions.kt` | MIME、大小、删除 |
| **Bitmap** | `BitmapUtils.kt` | 缩放、裁剪、模糊 |
| **Gson** | `GsonExtensions.kt` | JSON 解析辅助 |
| **Flow** | `FlowExtensions.kt` | 节流、生命周期绑定 |
| **Coroutine** | `CoroutineExtensions.kt` | 超时、并行、IO 调度 |
| **Network** | `NetworkUtils.kt` | WiFi、IP、域名 |
| **Color** | `ColorUtils.kt` | 亮度、对比、混合 |
| **HTML** | `HtmlFormatter.kt` | 标签剥离、图片提取 |
| **Encoding** | `EncoderUtils.kt` | URL/Base64/HTML 编码 |
| **Throttle** | `Throttle.kt` | 函数节流 |
| **Debounce** | `Debounce.kt` | 函数防抖 |
| **EventBus** | `FlowBus.kt` | Flow 事件总线 |

### 子目录

| 目录 | 说明 |
|------|------|
| `canvasrecorder/` | Canvas 绘制录制/回放 (支持 API 23/29) |
| `compress/` | ZIP/RAR/7Z 压缩解压 |
| `objectpool/` | 对象池 (线程安全) |
| `viewbindingdelegate/` | ViewBinding 委托属性 |

---

## 基础层

> 路径: `app/src/main/java/io/legado/app/base/`

| 文件 | 说明 |
|------|------|
| `BaseActivity.kt` | 基础 Activity (ViewBinding、主题、状态栏、EventBus) |
| `BaseFragment.kt` | 基础 Fragment (Toolbar、菜单、EventBus) |
| `BaseDialogFragment.kt` | 基础对话框 (圆角、协程) |
| `BaseBottomDialogFragment.kt` | 底部弹出对话框 |
| `BaseViewModel.kt` | 基础 ViewModel (协程 execute) |
| `BaseReadActivity.kt` | 阅读 Activity 基类 (方向锁定、音量键) |
| `BaseReadViewModel.kt` | 阅读 ViewModel 基类 (书架管理) |
| `BaseService.kt` | 基础 Service (协程、前台通知) |
| `VMBaseActivity.kt` | 带 ViewModel 的 Activity 基类 |
| `VMBaseFragment.kt` | 带 ViewModel 的 Fragment 基类 |
| `AppContextWrapper.kt` | Locale 包装器 |
| `adapter/DiffRecyclerAdapter.kt` | DiffUtil RecyclerView 适配器 |
| `adapter/RecyclerAdapter.kt` | 多类型 RecyclerView 适配器 |

---

## 常量层

> 路径: `app/src/main/java/io/legado/app/constant/`

| 文件 | 说明 |
|------|------|
| `AppConst.kt` | 全局常量 (UA、线程数、签名、日期格式) |
| `AppPattern.kt` | 编译的正则模式 (JS 标签、图片、文件类型) |
| `AppLog.kt` | 内存日志存储 (最多 100 条) |
| `BookSourceType.kt` | 书源类型 (text/audio/image/file/video/rss) |
| `BookType.kt` | 书籍类型位掩码 |
| `EventBus.kt` | EventBus 事件键 |
| `IntentAction.kt` | Service Intent Action |
| `NotificationId.kt` | 通知 ID |
| `PageAnim.kt` | 翻页动画类型 |
| `PreferKey.kt` | SharedPreferences 键 |
| `SourceType.kt` | 源实体类型 |
| `Status.kt` | 播放状态 |
| `Theme.kt` | 主题枚举 |

---

## API 层

> 路径: `app/src/main/java/io/legado/app/api/`

| 文件 | 说明 |
|------|------|
| `ReaderProvider.kt` | ContentProvider API，暴露书籍数据给外部应用 |
| `ReturnData.kt` | 标准 API 响应包装 |
| `ShortCuts.kt` | Android 快捷方式 |
| `controller/BookController.kt` | 书架/章节/内容 API |
| `controller/BookSourceController.kt` | 书源 CRUD API |
| `controller/ReplaceRuleController.kt` | 替换规则 CRUD API |

---

## Web 层

> 路径: `app/src/main/java/io/legado/app/web/`

| 文件 | 说明 |
|------|------|
| `HttpServer.kt` | NanoHTTPD HTTP 服务器，路由 REST API + 静态资源 |
| `WebSocketServer.kt` | WebSocket 服务器 |
| `socket/BookSearchWebSocket.kt` | 实时搜索 WebSocket |
| `socket/BookSourceDebugWebSocket.kt` | 书源调试 WebSocket |
| `utils/AssetsWeb.kt` | 静态资源服务 |

---

## 库层

> 路径: `app/src/main/java/io/legado/app/lib/`

### Cronet (`lib/cronet/`)

Chromium 网络栈集成，提供 HTTP/3 和 QUIC 支持。通过 OkHttp 拦截器透明接入。

| 文件 | 说明 |
|------|------|
| `CronetHelper.kt` | CronetEngine 构建配置 |
| `CronetInterceptor.kt` | OkHttp 拦截器 |
| `CronetLoader.kt` | 原生库下载加载 |

### EPUB (`lib/epublib/`)

EPUB 文件读写库 (vendored)。

| 目录 | 说明 |
|------|------|
| `domain/` | EPUB 领域模型 (EpubBook、Resource、Metadata、Spine) |
| `epub/` | 解析和写入 (EpubReader、EpubWriter、PackageDocument) |
| `util/` | IO 和 ZIP 工具 |

### MOBI (`lib/mobi/`)

MOBI/AZW3 电子书解析 (vendored)。

| 文件 | 说明 |
|------|------|
| `MobiReader.kt` | MOBI 文件解析入口 |
| `MobiBook.kt` | 解析结果数据类 |
| `KF6Book.kt` / `KF8Book.kt` | KF6/KF8 格式支持 |
| `decompress/` | 解压算法 (PalmDoc、Huffman) |

### ICU4J (`lib/icu4j/`)

字符编码检测 (vendored Java)。

### WebDAV (`lib/webdav/`)

WebDAV 客户端实现。

| 文件 | 说明 |
|------|------|
| `WebDav.kt` | WebDAV 操作 (列目录、上传、下载、删除) |
| `WebDavFile.kt` | 文件元数据 |

### 其他

| 目录 | 说明 |
|------|------|
| `lib/dialogs/` | 对话框 DSL 构建器 |
| `lib/permission/` | 运行时权限请求 |
| `lib/prefs/` | 自定义 Preference 控件 |
| `lib/theme/` | Material 主题引擎 |

---

## 导航流程

```
WelcomeActivity (启动页)
    │
    ▼
MainActivity (3 Tab)
    ├── bookshelf/ (书架)
    │       │
    │       ▼
    │   BookInfoActivity (书籍详情)
    │       │
    │       ├── ReadBookActivity (文本阅读)
    │       │       └── read/page/ (自定义渲染引擎)
    │       │
    │       ├── AudioPlayActivity (音频播放)
    │       │
    │       ├── ReadMangaActivity (漫画阅读)
    │       │
    │       └── VideoPlayActivity (视频播放)
    │
    ├── explore/ (发现)
    │       └── ExploreShowActivity (探索详情)
    │
    └── my/ (我的)
            ├── ConfigActivity (设置)
            ├── AboutActivity (关于)
            ├── ReplaceRuleActivity (替换规则)
            ├── BookSourceActivity (书源管理)
            └── ReadRecordActivity (阅读统计)

AssociationActivity (Deep Link 接收器)
    └── 处理外部 URL、文件、分享
```
