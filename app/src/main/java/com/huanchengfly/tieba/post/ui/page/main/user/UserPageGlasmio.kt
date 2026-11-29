package com.huanchengfly.tieba.post.ui.page.main.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Text
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.goToActivity
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.api.models.protos.User
import com.huanchengfly.tieba.post.models.database.Account
import com.huanchengfly.tieba.post.ui.common.components.glass.ProfileAction
import com.huanchengfly.tieba.post.ui.common.components.glass.ProfileActionPill
import com.huanchengfly.tieba.post.ui.common.components.glass.UserProfileCard
import com.huanchengfly.tieba.post.ui.common.components.glass.UserProfileCardSpec
import com.huanchengfly.tieba.post.ui.common.prefs.GroupHeader
import com.huanchengfly.tieba.post.ui.common.prefs.LocalPrefsRowIndex
import com.huanchengfly.tieba.post.ui.common.prefs.PrefsCard
import com.huanchengfly.tieba.post.ui.common.prefs.PrefsIcon
import com.huanchengfly.tieba.post.ui.common.prefs.PrefsLargeTitle
import com.huanchengfly.tieba.post.ui.common.prefs.widgets.TextPref
import com.huanchengfly.tieba.post.ui.common.theme.glass.LiquidGlassTheme
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.AppThemePageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.FollowListPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.HistoryPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.LoginPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.SettingsPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ThreadStorePageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ToolboxPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.UserLikeForumListPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.UserPostListPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.UserProfilePageDestination
import com.huanchengfly.tieba.post.ui.page.user.edit.EditProfileActivity
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyColumn
import com.huanchengfly.tieba.post.utils.StringUtil
import com.huanchengfly.tieba.post.utils.TiebaUtil
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.IosTypography
import io.github.neoruaa.glasmio.core.systemGray5
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.ui.GlasmioGroupedList
import com.huanchengfly.tieba.post.ui.common.theme.glass.AppTokens
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.asPaddingValues
import com.huanchengfly.tieba.post.ui.common.theme.glass.GlassPageInsets

/**
 * 「我的」页的玻璃版。
 *
 * 版式对齐 iOS「设置」首页的账户区：
 *
 * ```
 * 我的                                     ← 大标题 34sp / w700，静态，随列表滚走
 * ┌────────────────────────────────┐
 * │ (60dp 头像)  名字 22sp          › │     ← 一张分组卡片（GlasmioGroupedList）
 * │              关注 12 · 粉丝 34 · 回帖 56 │
 * └────────────────────────────────┘
 * 通用
 * ┌────────────────────────────────┐
 * │ 浏览记录                       › │
 * │ 主题选择                       › │
 * └────────────────────────────────┘
 * 更多
 * ┌────────────────────────────────┐
 * │ 设置                           › │
 * └────────────────────────────────┘
 * ```
 *
 * 深色模式只在「主题选择」页切（含「跟随系统」二次确认）；「关于」只在「设置 → 更多」里，
 * 本页不再重复放这两个入口。
 * 账户卡上的统计数字只做摘要；「关注 / 粉丝 / 我的帖子」三个入口在账户卡点进去的
 * 个人主页里（`UserProfilePage`），与本页的账户卡不重复。
 *
 * 头部卡片没有现成的 Glasmio 组件，所以用它的基础件自己拼：
 * - 卡片壳 = `GlasmioGroupedList`（26dp 连续圆角 + `elevatedBackground`）；
 * - 行内 = 普通 `Row` + `GlasmioTheme.colors` / `IosTypography` 令牌；
 * - 右侧箭头 = `SfIcon("chevron.right")`，着色 `colors.accent`（与设置页的行 chevron 同源）。
 *
 * 头部以下的功能列表**完全复用设置页的渲染层**（`PrefsCard` + `GroupHeader` + `TextPref`），
 * 只是这里没有 `PrefsScreen`，所以直接给每行补
 * `LocalPrefsRowIndex`（Glasmio 行自己画分隔线，且会吞掉组内第一行那条线）。
 *
 * 视觉约束：
 * - 页面底色 = `GlasmioTheme.colors.groupedBackground`（深色纯黑、浅色 #F2F2F7），卡片 = #1C1C1E / 白；
 * - 图标一律 `PrefsIcon`（`SfIcon`，23dp、accent），随 `AppTokens.primary`
 *   注入的 accent 变（[LiquidGlassTheme] 负责注入）；
 * - 不加装饰性灰色副标题；状态/数值（统计数字、未登录…）只放行尾或头部那一行小字。
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
internal fun GlasmioUserPage(viewModel: UserViewModel) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val isLoading by viewModel.uiState.collectPartialAsState(
        prop1 = UserUiState::isLoading,
        initial = false
    )
    val account by viewModel.uiState.collectPartialAsState(
        prop1 = UserUiState::account,
        initial = null
    )
    val user by viewModel.uiState.collectPartialAsState(
        prop1 = UserUiState::user,
        initial = null
    )

    // 夜间开关与「跟随系统」确认逻辑不在本页：深色只从「主题选择」页切，
    // 确认逻辑也随开关一起搬到了 AppThemePage。

    val currentAccount = account

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isLoading,
        onRefresh = { viewModel.send(UserUiIntent.Refresh) },
    )

    LiquidGlassTheme(accent = AppTokens.primary) {
        // 设置页的前置条件在这里手动补齐（这个页面不是 PrefsScreen 的子树）：
        // PrefsCard / TextPref / PrefsLargeTitle 固定走玻璃渲染层；
        // 图标仍走 Glasmio 自带的 `SfIcon` → Material 解析表（本页没有自定义符号）。
        run {
            val colors = GlasmioTheme.colors
            val statusBarTop = GlassPageInsets.statusBarTop()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.groupedBackground)
                    .pullRefresh(pullRefreshState),
            ) {
                MyLazyColumn(
                    // 与帖子页（GlassPage）一致：列表铺满整屏，内容可以滚到状态栏下方，
                    // 只把「状态栏高度」塞进 contentPadding，让首项起始位置在状态栏之下。
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        // 状态栏之下留 8dp 直接起大标题（PrefsLargeTitle 自己还有 4dp）。
                        top = statusBarTop + 8.dp,
                        // 底部再叠加 LocalMainTabBottomInset（MyLazyColumn 自动加），让最后一行能滚到 dock 上方。
                        bottom = 24.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(com.huanchengfly.tieba.post.ui.page.main.home.PostCardTokens.CardGap),
                ) {
                    item(key = "mine-title") {
                        PrefsLargeTitle(text = stringResource(id = R.string.mine_title))
                    }

                    item(key = "mine-account-card") {
                        if (currentAccount == null) {
                            if (isLoading) {
                                AccountHeaderSkeleton()
                            } else {
                                LoggedOutHeaderCard(
                                    onClick = { navigator.navigate(LoginPageDestination) }
                                )
                            }
                        } else {
                            SelfProfileHeader(
                                account = currentAccount,
                                user = user?.get(),
                                onClickCard = {
                                    navigator.navigate(
                                        UserProfilePageDestination(
                                            currentAccount.uid.toLong()
                                        )
                                    )
                                },
                                onEditProfile = { context.goToActivity<EditProfileActivity>() },
                                onCopyId = {
                                    TiebaUtil.copyText(
                                        context,
                                        currentAccount.uid,
                                        context.getString(R.string.toast_copy_user_id),
                                    )
                                },
                                onFollowListClick = {
                                    navigator.navigate(
                                        FollowListPageDestination(
                                            currentAccount.uid.toLong()
                                        )
                                    )
                                },
                            )
                        }
                    }

                    item(key = "mine-group-content") {
                        UserPrefsGroup(title = stringResource(id = R.string.title_toolbox_group_content)) {
                            val selfUid = currentAccount?.uid?.toLongOrNull() ?: 0L
                            val authorName = currentAccount?.name.orEmpty()
                            val authorNameShow = currentAccount?.nameShow.orEmpty()
                            val authorPortrait = currentAccount?.portrait.orEmpty()
                            if (currentAccount != null) {
                                UserRow(index = 0) {
                                    TextPref(
                                        title = stringResource(id = R.string.title_toolbox_threads),
                                        leadingIcon = { PrefsIcon("square.and.pencil") },
                                        onClick = {
                                            navigator.navigate(
                                                UserPostListPageDestination(
                                                    uid = selfUid,
                                                    isThread = true,
                                                    authorName = authorName,
                                                    authorNameShow = authorNameShow,
                                                    authorPortrait = authorPortrait,
                                                )
                                            )
                                        },
                                    )
                                }
                                UserRow(index = 1) {
                                    TextPref(
                                        title = stringResource(id = R.string.title_toolbox_posts),
                                        leadingIcon = { PrefsIcon("bubble.left.and.bubble.right") },
                                        onClick = {
                                            navigator.navigate(
                                                UserPostListPageDestination(
                                                    uid = selfUid,
                                                    isThread = false,
                                                    authorName = authorName,
                                                    authorNameShow = authorNameShow,
                                                    authorPortrait = authorPortrait,
                                                )
                                            )
                                        },
                                    )
                                }
                            }
                            if (currentAccount != null) {
                                UserRow(index = 2) {
                                    TextPref(
                                        title = stringResource(id = R.string.title_my_collect),
                                        leadingIcon = { PrefsIcon("star") },
                                        onClick = {
                                            navigator.navigate(ThreadStorePageDestination)
                                        },
                                    )
                                }
                                UserRow(index = 3) {
                                    TextPref(
                                        title = stringResource(id = R.string.title_toolbox_like_forum),
                                        leadingIcon = { PrefsIcon("rectangle.stack") },
                                        onClick = {
                                            navigator.navigate(
                                                UserLikeForumListPageDestination(uid = selfUid)
                                            )
                                        },
                                    )
                                }
                            }
                            UserRow(index = if (currentAccount != null) 4 else 0) {
                                TextPref(
                                    title = stringResource(id = R.string.title_history),
                                    leadingIcon = { PrefsIcon("clock.arrow.circlepath") },
                                    onClick = {
                                        navigator.navigate(HistoryPageDestination)
                                    },
                                )
                            }
                        }
                    }

                    item(key = "mine-group-tools") {
                        UserPrefsGroup(title = stringResource(id = R.string.mine_group_tools)) {
                            UserRow(index = 0) {
                                TextPref(
                                    title = stringResource(id = R.string.title_toolbox),
                                    leadingIcon = { PrefsIcon("wrench.and.screwdriver") },
                                    onClick = {
                                        navigator.navigate(ToolboxPageDestination)
                                    },
                                )
                            }
                        }
                    }

                    item(key = "mine-group-app") {
                        UserPrefsGroup(title = stringResource(id = R.string.title_toolbox_group_app)) {
                            UserRow(index = 0) {
                                TextPref(
                                    title = stringResource(id = R.string.my_info_settings),
                                    leadingIcon = { PrefsIcon("gearshape") },
                                    onClick = {
                                        navigator.navigate(SettingsPageDestination)
                                    },
                                )
                            }
                            UserRow(index = 1) {
                                TextPref(
                                    title = stringResource(id = R.string.title_theme),
                                    leadingIcon = { PrefsIcon("paintpalette") },
                                    onClick = {
                                        navigator.navigate(AppThemePageDestination)
                                    },
                                )
                            }
                        }
                    }
                }

                PullRefreshIndicator(
                    refreshing = isLoading,
                    state = pullRefreshState,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        // insets：这里属于【顶栏/悬浮控件自身】，勿改（见 docs/INSETS-WHITELIST.md）
                        .statusBarsPadding(),
                    backgroundColor = colors.elevatedBackground,
                    contentColor = colors.accent,
                )
            }
        }
    }
}

/**
 * 已登录的账户卡：**直接复用他人主页那套资料卡**（`UserProfileCard` + `UserProfileCardSpec`）。
 *
 * - 头像 80dp 圆、26dp 白卡 + 1dp 描边、卡内 12dp 纵向留白；
 * - 名字 26sp + 性别；`ID xxx · 河北 · 10.1 YEAR`；关注 / 粉丝 / 获赞；简介；
 * - 墨迹对齐由 `UserProfileCard` 里的 `InkLine` 负责（名字顶齐头像顶、数据底齐头像底）；
 * - `isSelf` 的动作胶囊「编辑资料」放在卡片下方右对齐（本页没有 tab 行可挂）。
 */
@Composable
private fun SelfProfileHeader(
    account: Account,
    user: User?,
    onClickCard: () -> Unit,
    onEditProfile: () -> Unit,
    onCopyId: () -> Unit,
    onFollowListClick: () -> Unit,
) {
    val spec = remember(account, user) { myProfileCardSpec(account, user) }
    Column(modifier = Modifier.fillMaxWidth()) {
        UserProfileCard(
            spec = spec,
            nameSp = 26.sp,
            onCopyIdClick = onCopyId,
            onFollowListClick = onFollowListClick,
            modifier = Modifier
                .fillMaxWidth()
                // 整卡可点 → 自己的个人主页（旧版账户卡的行为）；先 clip 保证 ripple 不越过圆角
                .clip(RoundedCornerShape(26.dp))
                .clickable(role = Role.Button, onClick = onClickCard),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            ProfileActionPill(
                action = ProfileAction.EditProfile,
                label = stringResource(id = R.string.menu_edit_info),
                onClick = onEditProfile,
            )
        }
    }
}

/**
 * 把 `Account`（本地缓存）与 `User`（profile 接口）拍平成资料卡 spec。
 *
 * `ip_address` / `total_agree_num` 只在 `User` 上有；网络回来之前先用 Account 的字段兜底
 * （IP 留空、获赞 0），布局不变，数据到了原地刷新。
 */
private fun myProfileCardSpec(account: Account, user: User?): UserProfileCardSpec {
    if (user != null) {
        return UserProfileCardSpec(
            name = user.name,
            nameShow = user.nameShow,
            sex = user.sex,
            id = user.id,
            ipAddress = user.ip_address,
            tbAge = user.tb_age,
            concernNum = user.concern_num,
            fansNum = user.fans_num,
            agreeNum = user.total_agree_num,
            intro = user.intro,
            portraitUrl = StringUtil.getBigAvatarUrl(user.portrait),
        )
    }
    return UserProfileCardSpec(
        name = account.name,
        nameShow = account.nameShow.orEmpty(),
        sex = account.sex?.toIntOrNull() ?: 0,
        id = account.uid.toLongOrNull() ?: 0L,
        ipAddress = "",
        tbAge = account.tbAge.orEmpty(),
        concernNum = account.concernNum?.toIntOrNull() ?: 0,
        fansNum = account.fansNum?.toIntOrNull() ?: 0,
        agreeNum = 0,
        intro = account.intro.orEmpty(),
        portraitUrl = StringUtil.getBigAvatarUrl(account.portrait),
    )
}

/** 未登录的账户卡：保持原来的「未登录 / 点击登录」入口（点击进登录页）。 */
@Composable
private fun LoggedOutHeaderCard(onClick: () -> Unit) {
    val colors = GlasmioTheme.colors
    GlasmioGroupedList {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(colors.systemGray5),
                contentAlignment = Alignment.Center,
            ) {
                SfIcon(
                    systemName = "person.fill",
                    contentDescription = null,
                    size = 30.dp,
                    tint = colors.secondaryContent,
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = R.string.status_not_logged_in),
                    style = IosTypography.title2.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(id = R.string.mine_click_to_login),
                    style = IosTypography.footnote,
                    color = colors.secondaryContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            SfIcon(
                systemName = "chevron.right",
                contentDescription = null,
                size = 22.dp,
                mirrored = true,
                tint = colors.accent,
            )
        }
    }
}

/**
 * 加载中的头部骨架：与真卡片同尺寸（60dp 圆 + 两行文字 + chevron），
 * 避免「先弹出一张未登录卡、再跳成已登录」的闪变。
 */
@Composable
private fun AccountHeaderSkeleton() {
    val colors = GlasmioTheme.colors
    GlasmioGroupedList {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(colors.systemGray5)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .height(22.dp)
                        .width(128.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.systemGray5)
                )
                Spacer(modifier = Modifier.height(7.dp))
                Box(
                    modifier = Modifier
                        .height(13.dp)
                        .width(190.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.systemGray5)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            SfIcon(
                systemName = "chevron.right",
                contentDescription = null,
                size = 22.dp,
                mirrored = true,
                tint = colors.accent.copy(alpha = 0.4f),
            )
        }
    }
}

/**
 * 一张分组卡片 = 组标题 + `GlasmioGroupedList`。
 *
 * 直接复用设置页的 [PrefsCard]：GLASSMIO 路径下它负责 26dp 连续圆角、卡片底色、
 * 组尾 footnote（本页没有 footnote），以及组标题与卡片之间的间距。
 */
@Composable
private fun UserPrefsGroup(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    PrefsCard(
        header = { GroupHeader(title = title) },
        content = content,
    )
}

/**
 * 组内行的下标注入。
 *
 * `GlasmioGroupedList` 由**行自己**画上边界分隔线，并吞掉「组的第一行」那条线；
 * 没有 `PrefsScreen` 的 DSL 包办时，这里手动给每行补一个 0 起的下标。
 */
@Composable
private fun UserRow(index: Int, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalPrefsRowIndex provides index) {
        content()
    }
}
