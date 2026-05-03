# BiliClient Compose 迁移进度报告

> 最后更新：2026-05-03
> 目标：将 Activity/Fragment/XML 传统 UI 逐步替换为 Jetpack Compose Material3

---

## ✅ 已完成

### 基础设施
- [x] Kotlin 1.9.22 + Compose BOM 2024.02.00 + Material3 引入
- [x] `BiliClientTheme` （深色模式 `darkTheme = true` 硬编码）
- [x] `PlayerUiSettings` — 通过 CompositionLocal 传递 DPI、边距、按钮可见性等
- [x] `readPlayerUiSettings()` — 从 SharedPreferences 预读所有 UI 设置

### 小电视播放器移除
- [x] `PlayerApi.mtvPlayer` 分支删除
- [x] `SettingPlayerChooseActivity` mtvPlayer 卡片删除
- [x] strings.xml / readme.md 相关文案清理

### 播放器控制栏 Compose 化
- [x] `PlayerController.java` — Java 接口（14 属性 + 14 方法）
- [x] `PlayerScreen.kt` — Material3 控制栏：顶部/底部/右侧栏 + 倍速面板
- [x] `PlayerActivityBridge.kt` — 在 PlayerActivity 中挂载 ComposeView
- [x] `activity_player.xml` — ComposeView 叠加层，旧控件 visibility=gone
- [x] 按钮可见性受 `player_ui_show*Btn` 设置控制
- [x] DPI 缩放、边距百分比的适配

### 视频详情页 Compose 化
- [x] `VideoInfoScreen.kt` — 卡片化布局：封面/UP 主（头像+粉丝+关注按钮）/统计/描述/三连（含长按抖动动画）/播放+缓存按钮
- [x] `VideoInfoFragmentBridge.kt` — 新 UI 开关启用时在 `onCreateView` 直接返回 ComposeView
- [x] 三连 API 对接（点赞/投币/收藏/一键三连）
- [x] 关注按钮对接 `UserInfoApi.followUser()`
- [x] Loading 2233 图 → 隐藏（Compose 自带 CircularProgressIndicator）

### 推荐页 Compose 化
- [x] `RecommendFragment.kt` — Compose LazyColumn + 顶部菜单栏 + 视频卡片（封面+标题+UP主+播放量）
- [x] 卡片点击跳转 `VideoInfoActivity`
- [x] 顶部标题栏（纯黑 `#000000` 背景 + `#EBE0E2` 白字 + 下箭头 + 右侧粗体时钟）
- [x] 加载状态、错误状态、空状态展示
- [x] Fragment not attached 崩溃修复（后台线程判空 activity）

### 菜单页 Compose 化
- [x] `ComposeMenuScreen.kt` — Compose 菜单：顶栏统一、图标、未读动态/消息数
- [x] `MenuActivityBridge.kt` — 桥接 Java 调用
- [x] 受 `new_ui_enable` 开关控制
- [x] `killAndJump` 改为 public（bridge 调用需要）
- [x] 页面切换动画优化：`overridePendingTransition`

### 设置页面 Compose 化
- [x] `SettingsPages.kt` — 通用设置渲染引擎（Switch / InputFloat / InputInt / InputString / Action / Info 六种控件）
- [x] 所有设置卡片圆角 20dp，间距 4dp，内部 padding 5dp
- [x] 描述文本独立一行显示（11sp / 40% 透明度），不挤在控件行
- [x] ActionItem 选中高亮（深蓝灰背景 + 粗体 + CheckCircle 对勾）
- [x] `ComposeSettingsActivity.kt` — `SettingsNavHost` 内导航 + `key(pageKey)` 强制刷新
- [x] 7 个子页面全部内导航替换：界面/菜单/偏好/评论区/详情页/实验室/关于
- [x] 选择播放器页面 Compose 化（内置播放器/凉腕播放器 + 默认清晰度）
- [x] 关于页面：版本信息 + 开发团队 + 更新日志 + 开源许可 + 彩蛋入口
- [x] `SettingsMainScreen` 导航卡片圆角 20dp
- [x] 旧的 `SettingsScreen.kt`（Phase 1 演示文件）已删除

### 其他
- [x] `CommonSettingKeys.kt`（旧 `SettingKeys.kt`）全部 key 集中管理
- [x] `Theme.kt` 默认 `darkTheme = true`（不再跟随系统）
- [x] ijkplayer arm64-v8a .so 更新
- [x] 权限申请适配：API 30+ 跳过 `WRITE_EXTERNAL_STORAGE` 检查（用 MediaStore/自家目录）
- [x] LazyColumn key 重复崩溃修复（bvid 为 null 时回退 aid）
- [x] 播放器 `text_title` NPE 修复（布局补回 TextView）

---

## 🔧 正在进行

| 任务 | 状态 | 备注 |
|------|------|------|
| ActionItem 点击修复确认 | **编译通过，待 APK 实测** | `@OptIn(ExperimentalMaterial3Api)` + `Surface(onClick)` |
| 评论区 Compose 化 | **待开始** | `ReplyFragment.kt` 还没动 |

---

## 📋 待办

### 优先（影响用户体验）

| 优先级 | 任务 | 说明 |
|--------|------|------|
| P0 | **设置页 ActionItem 点击实测确认** | 修复后需重新安装 APK 验证 |
| ~~P0~~ | ~~**详情页 `RelatedFragment` 卡片统一**~~ | ✅ 已完成 — RelatedCard 排版（字号/字重/图标/透明度/间距）已对齐 RecommendFragment.VideoCardItem |
| P1 | **缓存按钮完整流程** | 目前 onDownloadClick 通过 bridge 调用 Fragment 方法，需验证下载流程无误 |
| P1 | **评论区 Compose 化** | ✅ 已完成 — `ComposeReplyFragment`（UP标识/等级徽章/粉丝铭牌/大会员颜色/点赞/删除/子回复/图片），VideoInfoActivity/DynamicInfoActivity/OpusInfoActivity 全面适配 new_ui_enable |

### 次要

| 优先级 | 任务 | 说明 |
|--------|------|------|
| P2 | 弹幕设置页迁移 | `PlayerSettingsScreen` 已覆盖 `SettingTerminalPlayerActivity`，但弹幕相关设置项也可考虑统一到设置引擎 |
| P2 | 登录/注册页面 Compose 化 | `LoginActivity`、`SpecialLoginActivity`、`QRLoginFragment` |
| P2 | 搜索页 Compose 化 | `SearchActivity` + 4 个 Fragment |
| P2 | 用户空间 Compose 化 | `UserInfoActivity` 及子页面 |
| P2 | 动态/消息 Compose 化 | `DynamicActivity`、`MessageActivity` |
| P3 | `SettingQualityActivity`、`SortSettingActivity` 迁移 | 非主要设置入口 |
| P3 | 清理无用的旧布局 XML | 替换后对应的旧布局文件可删除 |

### 技术债

| 优先级 | 任务 | 说明 |
|--------|------|------|
| P2 | Compose 中的 Java ↔ Kotlin bridge 统一 | 目前 3 个 bridge 文件（Player/VideoInfo/Menu），后续可统一 Pattern |
| P2 | Compose 中 Glide 用 `AndroidView` 封装 | 可抽成通用 `GlideImage` Composable |
| P3 | 移除无用的旧控件 visibility=gone 代码 | PlayActivity 和 VideoInfoFragment 中仍有旧 XML 控件但已 gone |

---

## 🗺️ 未来规划

### Phase 3 — 核心页面全面 Compose 化（当前阶段）
- 评论区 Compose 化
- 弹幕渲染层 Compose 化（DanmakuFlameMaster 通过 AndroidView 嵌入）
- 视频播放页全面 Compose 化（PlayerScreen 已覆盖控制栏，但信息层还在 XML）

### Phase 4 — 导航系统升级
- Compose Navigation 替换页内 enum 导航，支持完整返回栈
- `SettingsNavHost` → 改为 `NavHost` + `composable` 路由
- MenuActivity 的 `killAndJump` 模式逐步替换

### Phase 5 — 收尾
- 移除所有无用的旧 XML 布局和 Activity
- 清理 `visibility=gone` 的兼容代码
- APK 体积优化（移除无用的 .so 架构）
- 编译 warning 清理（deprecated icon、未用参数）

---

## 📐 设计规范

### 顶栏统一风格
- 背景：`#000000`（纯黑）
- 文字色：`#EBE0E2`
- 字号：14sp，粗体
- 左侧：下箭头（菜单页/推荐页）或返回箭头（设置子页）
- 右侧：`TextClock`（24h 格式，粗体）
- padding：start 4dp，end 8dp，top/bottom 3dp

### 卡片风格
- 圆角：20dp
- 间距：上下 4dp
- 内部 padding：水平 14dp，垂直 5dp
- 背景色：`#1E1E1E`
- 选中态：`#2A2A3E` + 右侧蓝色 CheckCircle

### 设置项控件
- Switch：蓝色主题色 `#00A0D8`
- 输入框：80dp 宽，13sp 白色文字
- 描述：独立一行，11sp，40% 透明度
