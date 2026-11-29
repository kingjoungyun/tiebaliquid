# 交接说明（2026-11-27 00:35 更新）

> 下次接手先读这份，再读 `PLAN.md`（重点 §17–§24）。

## 当前状态

| 项 | 值 |
| --- | --- |
| 分支 / HEAD | `glass-ui` @ `1669591`（tag `v1.9.0`） |
| 远端 | 与本地一致，tag 已推送 |
| 工作区 | 干净 |
| 冒烟 | 全量 10 条绿 |
| **v1.9.0 已发布** | https://github.com/kingjoungyun/tiebaliquid/releases/tag/v1.9.0 （APK 40.5 MB） |
| 模拟器 | 已关闭 |

## v1.9.0 完成的内容

- 页面骨架统一（`GlassPage` + `largeTitle` + 自动折叠 + snackbar 槽）
- `AppScaffold` / `Toolbar()` 重写为自研实现（M2 依赖清零）
- 信息流卡片统一（视频封面、多图轮播、正文折叠、转发卡、内嵌图提取）
- 设置页六分组、我的页四段结构
- 壁纸链路删除（−983 行）、检查更新 API 化、外部域名依赖清零
- 修复：字体过细、深色背景下底栏图标不可见（内容色未跟随玻璃自适应）

## 下一步：v1.9.1（约 1–1.5 天）

按 PLAN §24.5 / §24.7 的顺序：

1. **`Dialogs.kt` 重写为 `AppDialog`**（432 行 / 62 处调用）
   - 用 Compose `Dialog` + 玻璃壳，不继承 M2
   - 需保证 prompt / time picker / custom 三种形态能力对等
2. **剩余 7 个 `*UiStyle`**：`Home` / `Explore` / `Search` / `Notifications` / `History` / `SearchUser` / `UserProfile`
   - 逐页对比 LEGACY 与玻璃版（§22：缺功能要补，不能连功能一起删）
   - `PrefsUiStyle` / `UserPageUiStyle` / `ToolboxUiStyle` / `AnalysisUiStyle` / `HotTopicListUiStyle` / `ThreadPageUiStyle` / `PostCardUiStyle` / `ForumPageUiStyle` 已删
3. **统一应用内通知（§20）**：`RootNoticeHost` + `AppNoticeController`，替换 37 处 toast/snackbar
4. **收藏页「更新到第 N 楼」角标**（§22.4）：给 `PostCard` 加 `trailingBadge`

## v1.9.2 / v2.0.0

见 PLAN §24.7 全表。

## 环境注意事项

- **代理**：`127.0.0.1:10808`（v2rayN），机器重启后不自启；推送/拉取失败先查端口
- **git 凭据**：Windows 凭据管理器里有 `kingjoungyun` 的 40 位 token（可用于 GitHub API）
- **构建**：`. .\scripts\env.ps1` → `Invoke-AppBuild`；release：`Invoke-AppBuild @(':app:assembleRelease')`（约 9 分钟）
- **冒烟**：`.\scripts\run-smoke.ps1 -Quick`（约 20 秒）/ 全量（约 80 秒）；**不要与构建并发**
- **模拟器**：`C:\AndroidSdk\emulator\emulator.exe -avd glass -no-window -no-snapshot -no-audio -no-boot-anim -gpu host`
- **发布**：见本轮流程（tag → GitHub API 建 release → 上传 APK）；`gh` CLI 未安装，用 REST API

## 已知坑（都验证过）

| 坑 | 教训 |
| --- | --- |
| 用正则批量改 Kotlin 文本 | `[...]` 被当字符类 → 注释被改坏。**一律用字面 `String.Replace`** |
| 替换 `AppScaffold(topBar=…)` | 括号数会少一个，必须在文件末尾补 `}` |
| 构建与冒烟并发 | Gradle 缓存互相破坏，必须串行 |
| 「节点存在」= 测试通过 | 深色背景下图标不可见时 uiautomator 仍能读到，**自动化抓不到**，需要人眼看截图 |
| `GlassSurface` 内部取外层颜色 | 会覆盖玻璃的自适应内容色 → 深色背景上不可见。用 `LocalContentColor.current` |

## 2026-11-27 下午 修 BUG 停点（HEAD `42a6ffb`）

v1.9.0 发布后收到真实设备反馈，已修 4 项并全部推送：

| BUG | 根因 | commit |
| --- | --- | --- |
| 1 大标题重影 | `PrefsLargeTitle` 同一个标题画了两次（34sp + 24sp） | `a2baa5c` |
| 2 状态栏白条 | pager 吃了顶部 inset + tab 页根布局 `statusBarsPadding()` | `3b187f0`、`01373ea` |
| 5 深色配图全黑 | Sketch `MaskTransformation` 静默失败（返回 Success 但涂黑）→ 改 Compose 层遮罩 | `baef50a` |
| 4 白矩形 | `PrefsSwitch` 玻璃采样层是矩形，直角在深色下露白 → 裁胶囊 | `42a6ffb` |

**BUG 3「内容穿透状态栏」经用户澄清是理想状态，不是 bug，未改代码。**

### 晚上继续的清单（详见 `docs/BUGS-v1.9.0.md` 末尾）

1. **edge-to-edge 剩余 5 处**：`NotificationsPage:193`、`SearchPage:267`、`HistoryPage:98`、`ForumGlasmio:324`、`NavigationComponents:161,315`
2. **深色灰阶 token 对照表**：`groupedBackground`/`card`/`elevatedBackground`/`content`/`secondaryContent`/dock/分段控件/搜索框，判据「页面 < 卡片 < 浮层」+ 对比度 ≥ 4.5:1
3. **深色自查**：帖子页底栏、设置页六分组卡片、我的页账户卡
4. 截图欠账：`bug4_settings_dark`、`e2e_notifications`、`e2e_search`、`e2e_history`、`e2e_forum`

### 修完后的发布决定（待定）
- 方案 A：把修复打成 **v1.9.1**（推荐，v1.9.0 已知有严重深色 bug，用户已装）
- 方案 B：删除 v1.9.0 release，重发同 tag（不推荐，历史混乱）

### 环境备注
- 本轮 App 被卸载过一次 → 偏好重置；**验证深色前先重新打开深色开关**
- 系统权限弹窗（"Remember photo locations?"）会把 App 顶到后台；uiautomator 抓不到节点时先 BACK 再拉起

## 2026-11-27 深夜 v1.9.1 已发布 + 真机验收

**Release**: https://github.com/kingjoungyun/tiebaliquid/releases/tag/v1.9.1 （`a433334`，APK 40.5 MB）

### 真机验收结果（用户设备 Android 15/16，非模拟器）
| 项 | 结果 |
| --- | --- |
| 深色模式首页配图 | ✅ 清晰显示（此前全黑） |
| 状态栏白条 / 分界线 | ✅ 消失 |
| 大标题重影 | ✅ 消失 |
| 视频帖封面 | ✅ 有封面 |

**结论**：v1.9.0 → v1.9.1 的 6 类修复在真机全部生效。

### v1.9.1 交付清单
- 修复：深色配图全黑（Sketch transformation 静默失败）、深色顶部白底、卡片色相不统一、开关白矩形、大标题重影、状态栏白条、视频帖无封面、宽窗口崩溃
- 工程化：insets 收口（`GlassPageInsets`）、13 处 insets 白名单、tools/ 与 docs/ 入库
- 测试：标题唯一性断言、状态栏像素断言、深色白块断言、截图基线 + ROI diff（13 条冒烟）
- 文档：`COMPONENT-CONTRACT.md`、`MIGRATION-CHECKLIST.md`、`VISUAL-BASELINE.md`、`INSETS-WHITELIST.md`

### 下一步：v1.9.2（功能版）
1. 统一应用内通知（§20）
2. 收藏页「更新到第 N 楼」角标（§22.4）
3. 空态设计（消息/历史/收藏）
4. 深色材质配方细化（纯黑下玻璃可见度）
5. 剩余菜单接 `AnchorMenu` 真形变
6. （可选）`Dialogs` → `AppDialog`、剩余 7 个 `*UiStyle`

### 待观察（用户使用后反馈）
- 深色图片压暗仍为 60%（`0x99`），用户选择不改
- 视频封面降级链未做日志级验证（视觉已确认）

## 2026-11-29 20:35 v1.10.0 已发布

**Release**: https://github.com/kingjoungyun/tiebaliquid/releases/tag/v1.10.0
- tag `v1.10.0` @ `fa01b9e`，APK 40.5 MB，签名 `CN=Tiebaliquid`
- 定位：**设计重构版**（非补丁）

### 本批内容（a433334..fa01b9e，38 个提交）
1. 弹窗玻璃化（60 处调用，API 不变）
2. 三处资料卡统一（他人主页 / 我的页 / 吧头卡，复用 `UserProfileCard`）
3. 吧页 v2 重构（顶栏 overlay / 大标题进卡 / 分区网格 Sheet / 置顶页 / 等级三态 / 底部搜索胶囊）
4. **阅读白面**（帖子页 + 楼中楼 + 短列表铺满视口）
5. 字体统一（M2 typography 13 档全部继承鸿蒙）
6. 开关修复（页面级 host，去掉淡蓝圈/深色描边，动画正常）
7. 关于页重绘（致谢卡片 + 版本行检查更新 + 长按隐藏实验开关）
8. 楼中楼 IP 空值不再显示残缺「来自」（服务端不返回，P2-01）
9. 列表卡片间距统一 `PostCardTokens.CardGap`（10dp，含用户帖子页/收藏页）

### 验证
- debug 全量 13 条冒烟绿
- release 包 6 页面 × 浅/深自检通过，logcat 无 FATAL/ClassNotFound

### 下一步（v1.10.x / v1.11.0）
按 PLAN §27 Sprint B：统一通知（§20）、空态设计、深色材质配方、菜单形变；以及剩余 7 个 `*UiStyle`、`ThreadCardParts` 消化。

## 2026-11-30 00:00 停点（v1.10.0 后的修复批次）

**HEAD**：见 `git log -1`（资料卡 + 排版修复已提交、冒烟 13/13 绿）

### 本批次已完成（尚未发版）
1. **阅读面排版**（`b49f5bb`）：正文 16/25、meta 12sp、昵称 16sp、头像 44dp、去分隔线、楼层内边距 16dp；新增 `LocalReadingTextStyle` 驱动阅读面
2. **资料卡垂直流**（`66b3c89`）：统计行改全宽三等分（不再折行）、简介独立一行（不再压头像）、meta 单行
3. **资料卡字段分组**（`c9d1c7d`）：IP 移到名字行（性别旁）、meta 只留 `ID · YEAR`、间距 4/8/14、简介折叠+展开、长名字自动缩字号（26→24→22→20，兜底省略）

### 待办（已登记 `docs/BUG-FEEDBACK.md`）
- **P2-02 用户页顶栏对齐吧页**：`UserProfilePage` Normal 变体仍是 `AppScaffold + 固定 topBar`，卡片上方一大块空白；要改成 `GlassPage` overlay + 用户名胶囊 + 分区行随滚动（只改 Normal）
- 深色资料卡截图（浅色四组已有）
- `dist/` 的 1.10.0 包**不含**这批修复，发版前需重出

### 发版计划
下一版 **1.10.1**（修 bug + 排版/资料卡修复）：
1. 完成 P2-02
2. 补深色截图
3. 重出 release 包 → 装机自检 → 发布
