# BUG-FEEDBACK（v1.9.3 起）

> 规则（PLAN §28）：每轮开发时把发现的 P1/P2 **随手记下、不修**；P0 当轮修；
> 全部功能完成后进 Stabilization Sprint，按这里批量收。
> 每条尽量带：页面 / 复现 / 现象 / 期望 / 截图或日志。

## P1

### P1-01 深色吧页：顶栏区域的内容压在状态栏上，略抢眼

- 页面：吧页（`ForumPage`），**仅深色模式**
- 复现：吧页（如 deepseek吧）在深色下上滑，吧头卡/分区行/帖子滚过顶栏时观察状态栏那一条。
- 现象：内容会从玻璃顶栏下穿过，顶栏区只叠了一层 `groupedBackground` 的竖向渐变 scrim
  （`GlassPage(scrimAlpha)` 的三段渐变：82% → 48% → 0）。深色下这层渐变透明度低、没有模糊感，
  卡片标题/图片仍比较清楚地压在状态栏与返回钮上，观感略抢眼。
- 期望：与帖子页对比后再定配方；帖子页当前效果用户明确说过「挺好的」，所以**先不改**。
- 记录：2026-11-29 吧页阶段 3 验收时观察（阶段 4 清单第 3 条）。
- 待办：Stabilization Sprint 时对比帖子页 / 吧页的 scrim 参数与顶栏材质，
  再决定是统一参数还是在顶栏加一层真正的背景模糊。

## P2

### P2-02 用户页顶栏仍是「固定 topBar + 折叠占位」，未对齐吧页 v2

- 页面：用户页（`UserProfilePage` 的 **Normal（手机）变体**；Expanded/宽屏保持原样，不适配）
- 现状（2026-11-29 截图 `profile_card_normal_light.png`）：`AppScaffold` + 固定 `topBar`（`statusBarsPadding`），
  卡片上方留出几十 dp 空白；中央用户名胶囊没有「卡片滚出视口才出现」的联动；分区行（帖子/回复/关注吧）
  + 关注胶囊不随内容滚走。
- 期望（吧页 §29.6 v2 同款）：
  1. `GlassPage` overlay 顶栏（返回 + 中心用户名胶囊 + ⋯），**不再占一行高度**；
  2. 内容 edge-to-edge，`contentPadding.top` 用 `GlassPageInsets`，不手算；
  3. 卡片上方留白 **12dp**；
  4. 中心胶囊 = 用户名，卡片滚出后浮现；
  5. 分区行 + 关注胶囊在卡片下方、随内容滚走（不吸顶）；
  6. 无 dock。
- 状态：**未开始**。2026-11-29 本轮先完成资料卡修复（`66b3c89` / `c9d1c7d`），时间不够，
  下一轮接这条；涉及 `UserProfilePage` 的 Normal 内容骨架 + `UserPostPage` 的滚动联动。

### P2-01 楼中楼「来自」后面没有 IP（pb/floor 响应里就没有这个字段）

> **处理：已按方案 C 处理（`660ab32`）**：IP 为空白时不拼「来自」，只留时间/楼层；
> `ipAddress` 参数保留，未来接口恢复可直接生效。

- 页面：楼中楼（`SubPostsPage` / `SubPostsGlasmio`）
- 复现：任意有楼中楼的帖子 →「查看全部 N 条回复」→ 每条回复的 meta 是
  `11-28 16:51 · 来自`，`来自` 后面为空（主楼回复与楼中楼都一样）。
- 期望：`来自 江苏`（与帖子页主楼一致）；没有 IP 时整段「来自」应隐藏。
- **结论 A：服务端（pb/floor 接口）不返回，不是客户端解析/映射丢了字段。**
  2026-11-29 在孙笑川吧实测（未登录，模拟器），证据：
  1. **请求参数**：`POST /c/f/pb/floor?cmd=302002&format=protobuf`，客户端固定
     `ClientVersion.TIEBA_V22`（body `common.client_version=22.10.1.0`，UA `tieba/22.10.1.0`）；
     body 字段：`kz`（threadId）、`pid`（postId）、`pn`（page）、`spid`（subPostId）、
     `forum_id`、`scr_dip/scr_h/scr_w`、`is_comm_reverse=0`、`ori_ugc_type=0`。
     对照：帖子页主楼走 `pbPageFlow`（`/c/f/pb/page`，`ClientVersion.TIEBA_V12`），主楼能显示 IP。
  2. **同一响应里主楼也没有 IP**：临时日志 `LOAD main.author.ip=''`，30 条 subpost 全部
     `author.ip=''`、`location.name` 为空。`SubPostList.author` 就是同一个 `User` proto
     （`ip_address = 127`），映射路径与主楼一致，不存在「只给楼中楼换了模型」的可能。
  3. **原始响应里根本没有该字段**：抓到 87,552 字节的 pb/floor 原始 body，全文搜索
     `User.ip_address` 的 protobuf tag（field 127 / wire type 2 → `FA 07`）出现 **0 次**；
     也没有任何省份字符串（北京/江苏/浙江/… 全无）。→ 服务端没下发，客户端无从显示。
  4. 同一帖子在帖子页（pb/page）主楼能显示「来自浙江」，账号、网络、脱敏均无关；
     upstream TiebaLite 同样缺（历史遗留，已由 lead 确认）。
- 相关代码：`SubPostsPage.kt:744/747`、`:831/833`（读 `author.ip_address`）；
  `getDescText()` 用 `ipAddress?.let { ... }`，空串也会拼出「来自」。
- 待办（**本轮未改 UI**，等 lead 定）：
  1. 接受现状（upstream 同样缺）；
  2. 客户端遮丑：IP 为空时隐藏「来自」段，只留 `时间 · 第 N 楼`；
  3. 换接口/参数再试（例如 pb/floor 换更高 client version；源码里目前只有 V11/V12/V22，
     V22 已是该端点现有实现，本轮未完成对照）。
