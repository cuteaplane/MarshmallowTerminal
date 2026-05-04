# BiliClient Compose 迁移进度报告

> 最后更新：2026-05-04
> 所有新页面通过 `new_ui_enable`（`SettingKeys.NEW_UI_ENABLE`）开关控制
> 暗色设计系统：卡片 #1E1E1E / 文字 #EBE0E2 / 强调 #00A0D8 / 圆角 20dp

---

## ✅ 已完成（全部核心页面）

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

### 视频详情页 Compose 化
- [x] `VideoInfoScreen.kt` — 封面/UP主/统计/三连（含长按抖动动画）/播放+缓存按钮
- [x] `VideoInfoFragmentBridge.kt` — new_ui_enable 时直接返回 ComposeView

### 推荐页 Compose 化
- [x] `RecommendFragment.kt` — LazyColumn + 顶栏统一 + 视频卡片

### 菜单页 Compose 化
- [x] `ComposeMenuScreen.kt` — 顶栏统一、图标、未读计数
- [x] `MenuActivityBridge.kt` — Java ↔ Compose 桥接
- [x] 受 `new_ui_enable` 控制

### 设置页面 Compose 化
- [x] `SettingsPages.kt` — 6 种控件通用引擎（Switch/InputFloat/InputInt/InputString/Action/Info）
- [x] `ComposeSettingsActivity.kt` — 7 个子页面内导航：界面/菜单/偏好/评论区/详情页/实验室/关于
- [x] 选择播放器页面 Compose 化
- [x] 关于页面 Compose 化（版本信息+团队+日志+彩蛋）
- [x] `SettingsMainScreen` 导航卡片

### 评论区 Compose 化 **[Material 3 改造完成]**
- [x] `ComposeReplyFragment.kt` — Chip 徽章（UP/等级/粉丝铭牌）+ 大会员色名 + 点赞/删除/子回复预览/图片
- [x] `ComposeReplyDetailFragment.kt` — 评论详情页（根评论+子回复+翻页）
- [x] `ComposeWriteReplyFragment.kt` — 写评论/回复页（表情+发送）
- [x] VideoInfoActivity / DynamicInfoActivity / OpusInfoActivity / ReplyInfoActivity / WriteReplyActivity 全面适配 new_ui_enable

### 搜索页 Compose 化
- [x] `ComposeSearchFragment.kt` — 统一处理 4 种类型：视频/图文/用户/直播

### 图片查看 Compose 化 **[新增]**
- [x] `ComposeImageViewerFragment.kt` — PhotoView 缩放 + 下载 + 导航点
- [x] ImageViewerActivity 适配 new_ui_enable

### 用户空间 Compose 化 **[本回合新增]**
- [x] `ComposeUserListFragment.kt` — 统一处理 3 种类型：视频/动态/专栏
- [x] UserInfoActivity ViewPager 适配 new_ui_enable

### 动态页 Compose 化 **[本回合新增]**
- [x] `ComposeDynamicFragment.kt` — 动态信息流 + offset 分页
- [x] DynamicActivity 适配 new_ui_enable

### 消息页 Compose 化 **[本回合新增]**
- [x] `ComposeMessageFragment.kt` — 通知卡片（回复/@/赞/系统）+ 会话列表 + 未读计数
- [x] MessageActivity 适配 new_ui_enable

### 视频相关推荐 Compose 化 **[本回合新增]**
- [x] `ComposeVideoRcmdFragment.kt` 卡片排版与 RecommendFragment 统一

---

## 🔧 已知问题

| 问题 | 状态 | 备注 |
|------|------|------|
| ActionItem 点击修复 | **编译通过，待 APK 实测** | `@OptIn(ExperimentalMaterial3Api)` + `Surface(onClick)` |
| 评论区富文本（表情/链接） | **降级为纯文本** | SpannableString → Compose AnnotatedString 转换暂未实现 |
| 动态页 RecentUp 列表未迁移 | **Compose 版暂缺** | 旧版有横向最近 UP 列表，Compose 版简化 |
| 消息页系统通知未读计数 | **简化实现** | Compose 版展示基础未读数 |

---

## 📋 待办

| 优先级 | 任务 | 说明 |
|--------|------|------|
| P1 | 缓存按钮完整流程 | onDownloadClick 通过 bridge 调用 Fragment，需实测 |
| P2 | 登录/注册页面 Compose 化 | `LoginActivity`/`SpecialLoginActivity`/`QRLoginFragment` — QR 轮询逻辑复杂 |
| P2 | 弹幕设置页迁移到设置引擎 | `PlayerSettingsScreen` 已覆盖大部分 |
| P3 | 评论区富文本支持 | 表情 EmoteUtil / @提及 / 链接转换 |
| P3 | 清理无用旧 XML 布局 | 替换后对应旧布局可删除 |
| P3 | Java ↔ Kotlin bridge 统一 | 目前已 6 个 bridge 文件，可抽通用 Pattern |

---

## 🗺️ 新文件清单（本回合创建）

| 文件 | 说明 |
|------|------|
| `compose/ui/ComposeReplyFragment.kt` | 评论区 Compose Fragment（~900 行） |
| `compose/ui/ComposeSearchFragment.kt` | 搜索页 Compose Fragment（~650 行） |
| `compose/ui/ComposeUserListFragment.kt` | 用户空间 Compose Fragment（~420 行） |
| `compose/ui/ComposeDynamicFragment.kt` | 动态页 Compose Fragment（~210 行） |
| `compose/ui/ComposeMessageFragment.kt` | 消息页 Compose Fragment（~260 行） |

---

## 📐 设计规范（保持不变）

- 顶栏：纯黑 `#000000` + 白字 `#EBE0E2` / 14sp 粗体
- 卡片：圆角 12dp（视频）/ 20dp（设置），间距 4-8dp
- 背景：Material3 dark theme
- 设置项控件：Switch 蓝色 `#00A0D8`
- 所有 Compose 页面通过 `new_ui_enable` 控制，旧页面完整保留
