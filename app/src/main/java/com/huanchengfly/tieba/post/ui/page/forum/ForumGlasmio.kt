package com.huanchengfly.tieba.post.ui.page.forum

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.frsPage.ForumInfo
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import com.huanchengfly.tieba.post.ui.common.components.glass.GlassDialogCard
import com.huanchengfly.tieba.post.ui.common.components.glass.ProfileAction
import com.huanchengfly.tieba.post.ui.common.components.glass.ProfileActionPill
import com.huanchengfly.tieba.post.ui.common.icons.PhosphorIcons
import com.huanchengfly.tieba.post.ui.common.theme.glass.AppTokens
import com.huanchengfly.tieba.post.ui.widgets.compose.AnchorMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.MenuScope
import com.huanchengfly.tieba.post.ui.widgets.compose.ProvideContentColor
import com.huanchengfly.tieba.post.ui.widgets.compose.debounceClickable
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberMenuState
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.IosTypography
import io.github.neoruaa.glasmio.glass.GlassSurface
import io.github.neoruaa.glasmio.glass.render.backdrops.emptyBackdrop
import io.github.neoruaa.glasmio.ui.GlasmioCard
import io.github.neoruaa.glasmio.ui.GlasmioIconButton
import kotlin.math.max

/**
 * 吧页的玻璃组件（v1.9.3 §29.6 吧页布局 v2）。
 *
 * 页面外壳已经交给统一的 `GlassPage`（自带 LiquidGlassTheme / 双层 backdrop host / overlay 顶栏），
 * 这个文件只留三块「吧页专属」的控件：
 *
 * ```
 *  (←)                     (⋯)        ← GlassPage overlay 顶栏，中央初始为空
 *  ┌────────────────────────────┐
 *  │ deepseek吧                 │      ← 大标题在卡片内第一行（34sp）
 *  │ 🐳 关注 30.2W · 回贴 112.1W │
 *  │ ▰▰▰▰ LV8 ModelV1（已关注时）│
 *  └────────────────────────────┘
 *  〔最新〕〔其他分区▾〕〔置顶〕〔关注〕  ← 随内容滚走（阶段 3 会重做这一行）
 * ```
 *
 * 旧版这里还有 `ForumPageSkin`（整页录制 + 自拼 overlay）与 `ForumTopBar`（自己画返回/搜索/⋯），
 * 阶段 1 全部删掉：顶栏只由 `GlassPage` 提供，页面不再自己算 insets，也不再自建 backdrop host。
 */

/**
 * 顶栏中央的吧名胶囊（收起后出现）。
 *
 * 与帖子页的 `ThreadForumCapsule` 同款：44dp 高、胶囊 shape、13sp SemiBold、左右 13dp、
 * 最大 220dp。区别只是这里没有点击行为——它只是「大标题滚走后的替身」。
 */
@Composable
fun ForumNameCapsule(
    name: String,
    modifier: Modifier = Modifier,
) {
    val colors = GlasmioTheme.colors
    GlassSurface(
        modifier = modifier
            .height(44.dp)
            .widthIn(max = 220.dp)
            .wrapContentWidth(),
        shape = RoundedCornerShape(22.dp),
    ) {
        Text(
            text = name,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 13.dp),
        )
    }
}

/**
 * 顶栏右侧的 ⋯ 锚点菜单（`GlassPage` 的 actions 槽）。
 *
 * 与帖子页 `ThreadTopBarMenu` 同款（Glasmio 玻璃圆钮 + `AnchorMenu`，菜单从触发器长出来）；
 * 菜单宽度沿用吧页原来的 240dp（帖子页是 330dp，条目更多）。
 */
@Composable
fun ForumTopBarMenu(
    menuContent: @Composable MenuScope.() -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val colors = GlasmioTheme.colors
    AnchorMenu(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        menuWidth = 240.dp,
        anchor = { onClick ->
            // 与帖子页一致：锚点直接是 Glasmio 的玻璃圆钮（不要在外层再包 host，
            // 否则 Glasmio 量到的锚点矩形不是这颗按钮，菜单形变会从错误的位置长出来）。
            GlasmioIconButton(onClick = onClick) {
                Icon(
                    imageVector = (PhosphorIcons["dots-three-vertical"] ?: Icons.Rounded.MoreVert),
                    contentDescription = stringResource(id = R.string.btn_more),
                    tint = colors.content,
                    modifier = Modifier.size(20.dp),
                )
            }
        },
    ) {
        val dismissState = rememberMenuState()
        val scope = remember(dismissState) {
            MenuScope(dismissState, onDismiss = { expanded = false })
        }
        ProvideContentColor(color = colors.content) {
            scope.menuContent()
        }
    }
}

/**
 * 吧头卡片：第一行吧名（34sp），第二行 头像 + 统计（+ 关注 / 签到），第三行（已关注时）等级。
 *
 * 整卡可点 → 吧资料页（沿用旧版 `onOpenForumInfo`）。
 * `GlasmioCard` 的 `backdrop` 显式给 `emptyBackdrop()`：这个卡片是实色材质，不需要采样；
 * 让默认值去读 `LocalGlassBackdrop` 在录制层里会变成「自己采样自己」（同 `PostCard` 的处理）。
 */
@Composable
fun GlasmioForumHeaderCard(
    forumInfoImmutableHolder: ImmutableHolder<ForumInfo>,
    onOpenForumInfo: () -> Unit,
    isLoggedIn: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = GlasmioTheme.colors
    val forum = remember(forumInfoImmutableHolder) { forumInfoImmutableHolder.get() }
    val backdrop = remember { emptyBackdrop() }

    GlasmioCard(
        modifier = modifier.fillMaxWidth(),
        backdrop = backdrop,
        onClick = onOpenForumInfo,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            // 大标题搬进卡片第一行：滚动时它随卡片一起收走，收起后由顶栏的吧名胶囊接替。
            Text(
                text = stringResource(id = R.string.title_forum, forum.name),
                style = IosTypography.largeTitle,
                color = colors.content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Avatar(
                    data = forum.avatar,
                    size = 36.dp,
                    contentDescription = null,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = forumStatsText(forum, colors.secondaryContent, colors.content),
                    style = IosTypography.footnote,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            ForumLevelLine(forum = forum, isLoggedIn = isLoggedIn)
        }
    }
}

/** 「关注 12.3万 · 回贴 8.2万」：标签走次级色、数字走主内容色 semibold（与「我的」页统计行同构）。 */
@Composable
private fun forumStatsText(
    forum: ForumInfo,
    labelColor: Color,
    valueColor: Color,
): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(color = labelColor)) { append(stringResource(id = R.string.text_stat_follow)) }
    append(" ")
    withStyle(SpanStyle(color = valueColor, fontWeight = FontWeight.SemiBold)) {
        append(forum.member_num.getShortNumString())
    }
    withStyle(SpanStyle(color = labelColor)) { append("  ·  ") }
    withStyle(SpanStyle(color = labelColor)) { append(stringResource(id = R.string.title_stat_posts_num)) }
    append(" ")
    withStyle(SpanStyle(color = valueColor, fontWeight = FontWeight.SemiBold)) {
        append(forum.post_num.getShortNumString())
    }
}

/**
 * 吧头卡的等级行（§29.2 三态）：
 * - 已关注且有等级：蓝色进度条（`cur_score / levelup_score`）+ `LV8 ModelV1`；
 * - 已登录未关注：灰色空条 + `LV0 未关注`；
 * - 未登录：灰色空条 + `LV0 登录后查看`。
 *
 * 三态结构完全一致（4dp 条 + 5dp 间距 + 一行 caption2），所以切换状态时高度不跳变。
 * 判定按规格：`user_level > 0` 且 `level_name` 非空 → 已关注。
 */
@Composable
private fun ForumLevelLine(forum: ForumInfo, isLoggedIn: Boolean) {
    val colors = GlasmioTheme.colors
    val hasLevel = forum.user_level > 0 && forum.level_name.isNotBlank()
    val fraction = if (hasLevel) {
        (forum.cur_score.toFloat() / max(1f, forum.levelup_score.toFloat())).coerceIn(0f, 1f)
    } else {
        0f
    }
    val trackColor = if (hasLevel) {
        colors.accent.copy(alpha = 0.22f)
    } else {
        // 灰色空条：比正文弱一档，但两种背景（浅 #F2F2F7 / 深 #1C1C1E 卡）上都看得出是「轨道」
        colors.secondaryContent.copy(alpha = 0.20f)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(100))
                .background(trackColor),
        ) {
            if (hasLevel) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(100))
                        .background(colors.accent),
                )
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = when {
                hasLevel -> stringResource(
                    id = R.string.tip_forum_header_liked,
                    forum.user_level.toString(),
                    forum.level_name,
                )

                isLoggedIn -> stringResource(id = R.string.forum_level_not_followed)
                else -> stringResource(id = R.string.forum_level_login_to_view)
            },
            style = IosTypography.caption2,
            color = colors.secondaryContent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * 吧头卡下方的分区行（§29.6）：
 *
 * ```
 * 〔最新〕〔其他分区 ▾〕〔置顶〕                〔+ 关注〕
 * ```
 *
 * - 高频 chip 只留「最新」；选中态用 accent（浅色 12% / 深色 28% 底 + accent 字）；
 * - 选了其他分区时，「其他分区」chip 显示**当前分区名**并进入选中态，否则显示「其他分区」；
 * - 置顶 → 置顶页（由调用方导航）；右侧动作胶囊（关注 / 签到 / 已签到）也由调用方传入；
 * - chips 放在 `weight(1f)` 的横向滚动容器里，分区再多也不会把右侧胶囊挤换行。
 */
@Composable
fun ForumPartitionRow(
    latestLabel: String,
    partitionLabel: String,
    selectedPage: Int,
    action: (@Composable () -> Unit)?,
    onSelectLatest: () -> Unit,
    onOpenPartitions: () -> Unit,
    onOpenPinned: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ForumFilterChip(
                text = latestLabel,
                selected = selectedPage == 0,
                onClick = onSelectLatest,
            )
            ForumFilterChip(
                text = partitionLabel,
                selected = selectedPage >= 1,
                onClick = onOpenPartitions,
                trailingIcon = Icons.Rounded.ArrowDropDown,
            )
            ForumFilterChip(
                text = stringResource(id = R.string.title_top_forum),
                selected = false,
                onClick = onOpenPinned,
            )
        }
        if (action != null) {
            Spacer(modifier = Modifier.width(8.dp))
            action()
        }
    }
}

/** 分区 chip 高度：与右侧动作胶囊（32dp）对齐。 */
private val ForumPartitionChipHeight = 32.dp

@Composable
private fun ForumFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    trailingIcon: ImageVector? = null,
) {
    val shape = RoundedCornerShape(50)
    val background = if (selected) {
        AppTokens.primary.copy(alpha = if (AppTokens.isNightMode) 0.28f else 0.12f)
    } else {
        AppTokens.chip
    }
    val contentColor = if (selected) AppTokens.primary else AppTokens.textSecondary

    Row(
        modifier = Modifier
            .height(ForumPartitionChipHeight)
            .clip(shape)
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
        )
        if (trailingIcon != null) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/** 网格 Sheet 一屏最多几行（2 列 × 6 行 = 12 项）；再多就在 Sheet 内部滚动。 */
private val ForumPartitionGridMaxHeight = 304.dp

/**
 * 「其他分区」底部玻璃 Sheet：2 列网格。
 *
 * - 内容 = 精华 + 所有通用分区（`generalTabs`）；page index 与 pager 一致（精华 = 1）；
 * - 最多 12 项一屏，超过则在 Sheet 内部滚动；
 * - 选中项：accent 文字 + 勾 + accent 淡底；点任意项回调 page index（调用方负责翻页并关闭）。
 */
@Composable
fun ForumPartitionSheet(
    dialogState: DialogState,
    goodLabel: String,
    generalTabNames: List<String>,
    selectedPage: Int,
    onSelect: (pageIndex: Int) -> Unit,
) {
    val partitionLabels = remember(goodLabel, generalTabNames) {
        buildList {
            add(goodLabel)
            addAll(generalTabNames)
        }
    }
    GlassDialogCard(dialogState = dialogState) {
        Text(
            text = stringResource(id = R.string.tab_forum_other_partitions),
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppTokens.text,
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = ForumPartitionGridMaxHeight),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(items = partitionLabels) { index, label ->
                val pageIndex = index + 1
                val selected = selectedPage == pageIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) {
                                AppTokens.primary.copy(
                                    alpha = if (AppTokens.isNightMode) 0.28f else 0.12f
                                )
                            } else {
                                AppTokens.chip
                            }
                        )
                        .clickable { onSelect(pageIndex) }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        fontSize = 15.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) AppTokens.primary else AppTokens.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = AppTokens.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * 分区行右侧的动作胶囊（与资料页同款：32dp / 16dp 圆角 / 14dp 内边距 / 15sp Medium）。
 *
 * 吧页没有「编辑资料」这个第三态：这里按原有吧头按钮的语义给三态 ——
 * 未关注「关注」（填充）、已关注未签到「签到」（填充）、已签到「已签 N 天」（描边 + 禁用）。
 */
@Composable
fun ForumActionPill(
    forum: ForumInfo,
    isLoggedIn: Boolean,
    onClick: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        // 未登录也要有动作入口：显示「关注」，点击进登录页（与「我的」页一致）。
        !isLoggedIn -> ProfileActionPill(
            action = ProfileAction.Follow,
            onClick = onLoginClick,
            modifier = modifier,
            label = stringResource(R.string.button_follow),
        )

        forum.is_like != 1 -> ProfileActionPill(
            action = ProfileAction.Follow,
            onClick = onClick,
            modifier = modifier,
            label = stringResource(R.string.button_follow),
        )

        forum.sign_in_info?.user_info?.is_sign_in == 1 -> ProfileActionPill(
            action = ProfileAction.Following,
            onClick = {},
            modifier = modifier,
            label = stringResource(
                R.string.button_signed_in,
                forum.sign_in_info.user_info.cont_sign_num,
            ),
            enabled = false,
        )

        else -> ProfileActionPill(
            action = ProfileAction.Follow,
            onClick = onClick,
            modifier = modifier,
            label = stringResource(R.string.button_sign_in),
        )
    }
}

/** 底部常驻搜索胶囊的高度（§29.6：44dp）。 */
val ForumSearchBarHeight = 44.dp

/** 搜索胶囊与底部导航栏之间的间距。 */
val ForumSearchBarBottomGap = 8.dp

/**
 * 列表底部需要额外留出的高度（胶囊 + 与导航栏的间距）。
 *
 * 列表自己已经加了 `navigationBars`，所以这里**不含**导航栏，避免重复留白。
 */
val ForumSearchBarInset = ForumSearchBarHeight + ForumSearchBarBottomGap

/** 胶囊里占位文字 / 搜索图标的次级色系数（玻璃表面内取自适应前景色后再压暗）。 */
private const val ForumSearchSecondaryAlpha = 0.62f

/**
 * 吧页底部常驻搜索胶囊（v1.9.3 §29.6）。
 *
 * ```
 * ╭──────────────────────────────────────╮
 * │ 🔍  搜索本吧                        ＋│
 * ╰──────────────────────────────────────╯
 * ```
 *
 * - 高 44dp、全圆（radius 22dp）、左右 16dp、离底部 = `navigationBars` + 8dp；
 * - 左：20dp 搜索图标 + 15sp「搜索本吧」占位（都取玻璃表面自适应色的次级档）；
 * - 右：20dp 加号（主文字色），点击 = 发帖；加号**只占右侧 44dp**，
 *   胶囊主体（左边一大块）点击才是吧内搜索；
 * - 常驻：由 `GlassPage(bottomBar = …)` 放在 overlay 层，不随内容滚动，
 *   列表用 [ForumSearchBarInset] 留出底部空间，最后一条能滚到胶囊上方。
 */
@Composable
fun ForumSearchBar(
    onSearchClick: () -> Unit,
    onPostClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            // insets：这里属于【底栏自身】，勿改（见 docs/INSETS-WHITELIST.md）
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = ForumSearchBarBottomGap),
    ) {
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(ForumSearchBarHeight),
            shape = RoundedCornerShape(ForumSearchBarHeight / 2),
        ) {
            // 玻璃表面内部取自适应前景色：固定色在深色/图片背景上会变成「深底深字」。
            val contentColor = LocalContentColor.current
            val secondaryColor = contentColor.copy(alpha = ForumSearchSecondaryAlpha)
            val postDescription = stringResource(id = R.string.btn_post)

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 主体（非加号区域）→ 吧内搜索。
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .debounceClickable(onClick = onSearchClick)
                        .padding(start = 16.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = PhosphorIcons["magnifying-glass"] ?: Icons.Rounded.Search,
                        contentDescription = null,
                        tint = secondaryColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(id = R.string.hint_search_forum),
                        fontSize = 15.sp,
                        color = secondaryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // 加号 → 发帖（右侧 44dp 的独立点击区，不与搜索区重叠）。
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(ForumSearchBarHeight)
                        .semantics { contentDescription = postDescription }
                        .debounceClickable(onClick = onPostClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = PhosphorIcons["plus"] ?: Icons.Rounded.Add,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
