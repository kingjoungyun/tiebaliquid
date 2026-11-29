package com.huanchengfly.tieba.post.ui.common.components.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.LocalContentColor
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.common.icons.PhosphorIcons
import com.huanchengfly.tieba.post.ui.common.theme.glass.AppTokens
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.utils.StringUtil
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import io.github.neoruaa.glasmio.core.GlasmioTheme
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

/** 头像尺寸（主页这一处 80dp 圆形）。 */
val AvatarSize = 80.dp

/**
 * 一行文字的**墨迹盒**几何（两个都是字号的倍数，即 em）。
 *
 * - [inkHeight]：这一行墨迹的高度；
 * - [inkTop]：字形墨迹在行盒内的顶部留白。
 *
 * 为什么需要它（2026-11-28 实测，1080×2400 / 420dpi / **HarmonyOS Sans SC**）：
 *
 * | 字号 | `lineHeight` 设 | 实际行盒 |
 * | --- | --- | --- |
 * | 22sp | 22sp（1.0×，58px） | 68px = 1.172em |
 * | 13sp | 13sp（34px） | 40px = 1.172em |
 * | 15sp | 15sp（39px） | 48px = 1.172em |
 *
 * 也就是说：**`lineHeight = 字号` 压不矮行盒**（鸿蒙字族 ascent 0.928 + descent 0.244
 * = 1.172em 就是下限；Compose 单行文本按字体自然高排版），`includeFontPadding = false`
 * 也只削掉 1px。行盒压不矮 → `SpaceBetween` 均分的仍是「行盒间隙」，三行留白不同 → 墨迹永远不齐。
 *
 * 所以这里反过来做：**自己造一个高度 = 墨迹高的盒子**，把字形整体上移 [inkTop] 塞进去，
 * 盒子的上下边就恰好是墨迹的上下边。这样 `SpaceBetween` 均分的才是真正的墨迹间隙。
 *
 * ⚠️ 系数是**按鸿蒙字族**量的。预览入口（`DebugDialogPreview`）必须包
 * `HarmonyTextProvider`，否则会退回系统兜底 CJK 字体（行盒 1.42em、墨迹系数完全不同），
 * 量出来的数字和真实页对不上 —— 2026-11-28 就踩过这个坑。
 */
private data class InkMetrics(val inkHeight: Float, val inkTop: Float)

/**
 * 名字：墨迹高 0.94em。
 *
 * 墨迹顶缩进取 0.105em（比最早实测的 5px/22sp≈0.087em 多 0.018em）：CJK 名字（如「小玖打水漂」）
 * 会向上 1px，仍在 ±2px 内；以 Latin 开头的吧名（如「deepseek吧」，首字墨迹更低）则从 3px 收敛到 2px。
 * 两头都在验收阈值内。
 */
private val NameInk = InkMetrics(inkHeight = 0.94f, inkTop = 0.105f)

/** ID 行：13sp 时墨迹顶缩进 3px（0.088em）、墨迹高 0.938em。 */
private val MetaInk = InkMetrics(inkHeight = 0.94f, inkTop = 0.09f)

/** 数据行：15sp 时墨迹顶缩进 4px（0.102em）、墨迹高 0.914em。 */
private val StatInk = InkMetrics(inkHeight = 0.91f, inkTop = 0.10f)

/**
 * 把一行内容装进「墨迹盒」：盒子 = 墨迹大小，内容上移 [InkMetrics.inkTop]。
 *
 * 三层结构，缺一层都会错（都实测过）：
 * 1. 外层 Box = 墨迹盒尺寸 → `SpaceBetween` 看到的就是墨迹，均分的才是墨迹间隙；
 * 2. 中层 `wrapContentHeight(unbounded = true)` → 让文字按**自然行盒**（1.44em）测量。
 *    少了这层，文字会被父约束压到墨迹盒高度，**字形底部直接被裁掉**（实测名字被切 15px，
 *    「特没谱先生」的下缘笔画全丢）；
 * 3. 内层 offset 上移 [InkMetrics.inkTop] → 墨迹顶贴住墨迹盒顶，墨迹底正好落在盒底。
 *    只给外层加 offset 会把墨迹盒一起挪走，末行就会浮起来 —— 也踩过。
 */
@Composable
private fun InkLine(
    size: TextUnit,
    metrics: InkMetrics,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    // sp → dp 走 LocalDensity，所以系统字体放大时盒子跟着一起放大（与文字同步）
    val em = with(LocalDensity.current) { size.toDp().value }
    Box(modifier.height((em * metrics.inkHeight).dp)) {
        Box(
            Modifier
                .wrapContentHeight(align = Alignment.Top, unbounded = true)
                .offset(y = -(em * metrics.inkTop).dp)
        ) { content() }
    }
}

/**
 * 三行文字的基础样式：`includeFontPadding = false` + 行高 = 字号（1.0 倍）。
 *
 * **它本身解决不了墨迹对齐**（见 [InkMetrics] 的实测表：行盒仍被钳在 1.172em），
 * 保留它只为了两件事：去掉 Android 的字形上下留白（实测 1px）、行高不再比字号更松，
 * 让 [InkMetrics] 的 em 系数稳定、可预测。真正的对齐交给 [InkLine] 的墨迹盒。
 *
 * 详细实测过程见 `docs/PROFILE-CARD-INK.md`。
 */
private fun TextStyle.tight(size: TextUnit): TextStyle = copy(
    fontSize = size,
    lineHeight = size,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    ),
)

/**
 * 个人主页「资料卡」的数据：把 `User` 拍平成基础类型，便于**复用**（真实页面 + debug 预览）。
 *
 * 为什么单独抽出来：预览入口要能显示完整资料区，但造一个假 `User`
 * 需要填几十个接口字段。拍平成 [UserProfileCardSpec] 后，预览只要给几个字符串。
 *
 * 注意：**动作（关注 / 已关注 / 编辑资料）不在卡片里**，它在 tab 行右侧的
 * [ProfileActionPill]；卡片只负责「头像 + 名字 / 元信息 / 数据 + 简介」。
 */
data class UserProfileCardSpec(
    val name: String,
    /** 显示名。
ame 为空时兜底用它（贴吧有把 name 置空的账号，页面别处也是这么兜的）。 */
    val nameShow: String = "",
    val sex: Int,
    val id: Long,
    val ipAddress: String,
    val tbAge: String,
    val concernNum: Int,
    val fansNum: Int,
    val agreeNum: Int,
    val intro: String,
    val portraitUrl: String,
    /** 吧务等级 / 神认证之类的一行徽标文字（没有就 null）。 */
    val badgeText: String? = null,
    /** 覆盖「ID xxx · 地区 · 吧龄」那一行（吧页展示关注/回贴统计）。null = 按 id/ip/tbAge 自动拼。 */
    val metaOverride: String? = null,
    /** 是否画简介行；吧页没有简介，传 false（也不显示占位）。 */
    val showIntro: Boolean = true,
    /** 仅 debug 预览用：本地 drawable 资源 id（非 null 时优先于 [portraitUrl]）。 */
    val portraitRes: Int? = null,
)

/**
 * 个人主页资料卡（v1.9.2 改版）。
 *
 * 布局（名字顶 = 头像顶、数据底 = 头像底）：
 * ```
 * ╭──────────────────────────────────────────╮
 * │ ╭──────╮ 名字 ♀                            │
 * │ │ 80dp │ ID 12345 · 河北 · 10.1 YEAR  ⧉   │
 * │ ╰──────╯ 关注 220  粉丝 0  获赞 9055       │
 * │ 个性签名…                                  │
 * ╰──────────────────────────────────────────╯
 * ```
 * 排版：名字 22/26/30、ID 13、数据 15；三行各自装进「墨迹盒」（见 [InkMetrics] / [InkLine]），
 * 由 `SpaceBetween` 均分剩余空间。墨迹间隙不是写死的常数：它等于
 * （头像高 − 三行墨迹高之和）/ 2，所以 22sp 时约 15.8dp、26/30sp 时约 11.8dp。
 */
@Composable
fun UserProfileCard(
    spec: UserProfileCardSpec,
    avatarSize: Dp = AvatarSize,
    nameSp: TextUnit = 26.sp,
    onCopyIdClick: () -> Unit,
    onFollowListClick: () -> Unit,
    modifier: Modifier = Modifier,
    /**
     * 第三行（默认是「关注 / 粉丝 / 获赞」）的自定义内容。
     *
     * 吧页把它换成等级行（进度条 + LV8 ModelV1 / LV0 未关注 / LV0 登录后查看）：
     * 布局仍然三行、名字顶齐头像顶、最后一行贴住头像底，所以和资料页是同一套版式。
     */
    stats: (@Composable () -> Unit)? = null,
    /**
     * 卡片底部（简介 / 徽标之后）的可选追加槽。
     *
     * 例如「简介 + 吧等级行」这种两行尾部的场景；只有一行尾部时优先用 [stats] 或 [action]，
     * 避免卡片被撑高。
     */
    footer: (@Composable () -> Unit)? = null,
    /**
     * 卡片内的动作槽（尾部、右对齐）：`isSelf` 的「编辑资料」胶囊放这里。
     *
     * 资料页的动作在 tab 行右侧（不传）；「我的」页没有 tab 行，必须留在卡片内，
     * 否则动作看起来与卡片脱离。
     */
    action: (@Composable () -> Unit)? = null,
) {
    val colors = GlasmioTheme.colors
    // name 为空时退回 nameShow：真实存在这种账号（实测「伏枥骥」那页 name 为空，
    // 名字行整行空白）。与 UserProfilePage 里 name.ifEmpty { nameShow } 的写法一致。
    val displayName = spec.name.ifEmpty { spec.nameShow }
    val sexEmoji = when (spec.sex) {
        1 -> "♂"
        2 -> "♀"
        else -> null
    }
    // 「ID xxx · 10.1 YEAR」：ID 与吧龄不可改，放同一行；IP 可改，移到名字行。
    val metaLine = spec.metaOverride ?: buildList {
        add("ID " + spec.id)
        if (spec.tbAge.isNotEmpty()) add(spec.tbAge + " YEAR")
    }.joinToString(" · ")
    // 简介展开态（不持久化，离开页面重置）
    var introExpanded by remember(spec.intro) { mutableStateOf(false) }
    var introCanExpand by remember(spec.intro) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(colors.elevatedBackground)
            // 1dp 细描边：浅色下白卡叠在 #F2F2F7 页底上本来就有对比，但深色下
            // 卡片(#1C1C1E)与页底(纯黑)只差一点，加一道 8%/10% 的 hairline 才「一眼看出边界」。
            .border(width = 1.dp, color = colors.subtleStroke, shape = RoundedCornerShape(26.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        // §32：头像行只放「头像 + 名字/meta」；统计与简介改为下方全宽行，
        // 避免真实数据（长名字 / 4 位数统计 / 长简介）在 230dp 的窄列里换行/溢出。
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 头像：主页这一处 80dp 圆形（其它页面仍按原规则）
            if (spec.portraitRes != null) {
                // 预览用本地资源：ndroid.resource:// 在 Coil 里不稳，直接 painterResource
                Image(
                    painter = painterResource(id = spec.portraitRes),
                    contentDescription = stringResource(id = R.string.user_portrait),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(avatarSize)
                        .clip(CircleShape),
                )
            } else {
                Avatar(
                    data = spec.portraitUrl,
                    size = avatarSize,
                    contentDescription = stringResource(id = R.string.user_portrait),
                    modifier = Modifier
                        .clip(CircleShape),
                )
            }

            // 右侧列只装名字 + meta：名字墨迹顶仍贴头像顶（InkLine），meta 12sp 单行省略。
            Column(
                modifier = Modifier.weight(1f),
            ) {
                // §32 长名字：先按 26sp 量，放不下依次 24/22/20sp；20sp 仍放不下就省略。
                // 名字必须单行（换行会破坏「名字顶对齐头像顶」）。
                androidx.compose.foundation.layout.BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val baseStyle = LocalTextStyle.current
                    val measurer = rememberTextMeasurer()
                    val density = LocalDensity.current
                    val childCount = 1 + (if (sexEmoji != null) 1 else 0) +
                        (if (spec.ipAddress.isNotEmpty()) 1 else 0)
                    val gapPx = with(density) { (6.dp * (childCount - 1)).roundToPx() }
                    val sexWidthPx = sexEmoji?.let {
                        measurer.measure(it, baseStyle.tight(13.sp)).size.width
                    } ?: 0
                    val ipWidthPx = if (spec.ipAddress.isNotEmpty()) {
                        measurer.measure(spec.ipAddress, baseStyle.tight(12.sp)).size.width
                    } else {
                        0
                    }
                    val availPx = (with(density) { maxWidth.roundToPx() } - gapPx - sexWidthPx - ipWidthPx)
                        .coerceAtLeast(1)
                    val nameSize = remember(displayName, availPx, nameSp) {
                        listOf(nameSp, 24.sp, 22.sp, 20.sp).distinct().firstOrNull { candidate ->
                            measurer.measure(
                                text = displayName,
                                style = baseStyle.tight(candidate).copy(fontWeight = FontWeight.SemiBold),
                                constraints = androidx.compose.ui.unit.Constraints(maxWidth = availPx),
                            ).lineCount == 1
                        } ?: 20.sp
                    }
                    InkLine(size = nameSize, metrics = NameInk) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = displayName,
                            style = LocalTextStyle.current.tight(nameSize).copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            // fill = false：名字长（如「贴吧用户_GDQCDeM」）时让名字自己省略，
                            // 别把后面的性别符号挤出可用宽度（不加这个，♀ 会压在最后一个字上）
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (sexEmoji != null) {
                            Text(
                                text = sexEmoji,
                                style = LocalTextStyle.current.tight(13.sp),
                                color = AppTokens.textSecondary,
                            )
                        }
                        // IP 可改、性别可改 → 与名字同行；ID/吧龄不可改 → 下一行
                        if (spec.ipAddress.isNotEmpty()) {
                            Text(
                                text = spec.ipAddress,
                                style = LocalTextStyle.current.tight(12.sp),
                                color = AppTokens.textSecondary,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = metaLine,
                        style = LocalTextStyle.current.tight(12.sp),
                        color = AppTokens.textSecondary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                        // 自定义 meta（吧页统计行）没有 ID 可复制，不画复制图标
                        if (spec.metaOverride == null) {
                            Icon(
                                imageVector = PhosphorIcons["copy"] ?: Icons.Outlined.ContentCopy,
                                contentDescription = stringResource(
                                    id = R.string.text_profile_user_id,
                                    spec.id.toString(),
                                ),
                                tint = AppTokens.textSecondary,
                                // requiredSize 而不是 size：ID 行的墨迹盒只有 0.94×13sp ≈ 12.2dp，
                                // size 会被父约束压小；这里保住 15dp 的点击区域，溢出部分画在盒外。
                                modifier = Modifier
                                    .requiredSize(15.dp)
                                    .clickable(onClick = onCopyIdClick),
                            )
                        }
                }
            }
        }

        // §32 统计数据：卡片内独立一行、全宽三等分；数字/标签全部单行不换行。
        // 吧页的等级行（stats 槽）也放这一行的位置，全宽不变。
        Spacer(modifier = Modifier.height(8.dp))
        if (stats != null) {
            Box(modifier = Modifier.fillMaxWidth()) {
                stats()
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProfileStat(
                    label = stringResource(id = R.string.text_stat_follow),
                    value = spec.concernNum.getShortNumString(),
                    onClick = onFollowListClick,
                    modifier = Modifier.weight(1f),
                )
                ProfileStat(
                    label = stringResource(id = R.string.text_stat_fans),
                    value = spec.fansNum.getShortNumString(),
                    modifier = Modifier.weight(1f),
                )
                ProfileStat(
                    label = stringResource(id = R.string.text_stat_agrees),
                    value = spec.agreeNum.getShortNumString(),
                    modifier = Modifier.weight(1f),
                )
            }
        }
        if (spec.showIntro) {
            Spacer(modifier = Modifier.height(14.dp))
            val introText = spec.intro.takeIf { it.isNotEmpty() }
                ?: stringResource(id = R.string.tip_no_intro)
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = introText,
                    style = LocalTextStyle.current.copy(fontSize = 15.sp, lineHeight = 20.sp),
                    color = AppTokens.text,
                    maxLines = if (introExpanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { result ->
                        if (!introExpanded) introCanExpand = result.hasVisualOverflow
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (introCanExpand || introExpanded) {
                    Text(
                        text = stringResource(
                            if (introExpanded) R.string.profile_intro_collapse
                            else R.string.profile_intro_expand
                        ),
                        style = LocalTextStyle.current.tight(12.sp),
                        color = AppTokens.primary,
                        maxLines = 1,
                        modifier = Modifier
                            .align(Alignment.End)
                            .clickable { introExpanded = !introExpanded }
                            .padding(start = 12.dp, top = 2.dp),
                    )
                }
            }
        }

        if (spec.badgeText != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = PhosphorIcons["seal-check"] ?: Icons.Rounded.Verified,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = AppTokens.primary,
                )
                Text(
                    text = spec.badgeText!!,
                    style = LocalTextStyle.current.copy(fontSize = 15.sp),
                    color = AppTokens.primary,
                )
            }
        }

        if (footer != null) {
            Box(modifier = Modifier.fillMaxWidth()) {
                footer()
            }
        }

        if (action != null) {
            Spacer(modifier = Modifier.height(8.dp))
            // 卡片内尾部动作：右对齐（「我的」页的「编辑资料」胶囊）
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd,
            ) {
                action()
            }
        }
    }
}

/** 资料卡里的一项数据：标签（次级色 15/20）+ 数字（主文字色 SemiBold），整项可点。 */
@Composable
private fun ProfileStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = LocalTextStyle.current.tight(12.sp),
            color = AppTokens.textSecondary,
            maxLines = 1,
            softWrap = false,
        )
        Text(
            text = value,
            style = LocalTextStyle.current.tight(15.sp).copy(fontWeight = FontWeight.SemiBold),
            color = AppTokens.text,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** 资料卡里的一项数据：标签（次级色 15/20）+ 数字（主文字色 SemiBold），整项可点。 */
