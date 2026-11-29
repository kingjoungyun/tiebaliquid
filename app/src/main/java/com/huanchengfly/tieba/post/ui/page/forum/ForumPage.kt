package com.huanchengfly.tieba.post.ui.page.forum

import com.huanchengfly.tieba.post.ui.common.icons.PhosphorIcons

import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.Tab
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.background
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEach
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.eygraber.compose.placeholder.PlaceholderHighlight
import com.eygraber.compose.placeholder.material.fade
import com.eygraber.compose.placeholder.material.placeholder
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.frsPage.ForumInfo
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.arch.emitGlobalEventSuspend
import com.huanchengfly.tieba.post.arch.onEvent
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.getInt
import com.huanchengfly.tieba.post.models.ForumHistoryExtra
import com.huanchengfly.tieba.post.models.database.History
import com.huanchengfly.tieba.post.toastShort
import io.github.neoruaa.glasmio.core.GlasmioTheme
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.ForumDetailPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.HotTopicListPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ReplyPageDestination
import com.huanchengfly.tieba.post.ui.page.forum.generaltablist.GeneralTabListPage
import com.huanchengfly.tieba.post.ui.page.forum.generaltablist.GeneralTabListUiEvent
import com.huanchengfly.tieba.post.ui.page.forum.threadlist.ForumThreadListPage
import com.huanchengfly.tieba.post.ui.page.forum.threadlist.ForumThreadListUiEvent
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.AvatarPlaceholder
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.Button
import com.huanchengfly.tieba.post.ui.widgets.compose.ClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.ConfirmDialog
import com.huanchengfly.tieba.post.ui.page.main.home.PostCardPlaceholder
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoadHorizontalPager
import com.huanchengfly.tieba.post.ui.widgets.compose.MenuScope
import com.huanchengfly.tieba.post.ui.common.theme.glass.GlassPage
import com.huanchengfly.tieba.post.ui.common.components.glass.GlassSnackbarHost
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshLayout
import androidx.compose.material.ScrollableTabRow
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.debounceClickable
import com.huanchengfly.tieba.post.ui.widgets.compose.picker.ListSinglePicker
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberMenuState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.HistoryUtil
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.huanchengfly.tieba.post.utils.appPreferences
import com.huanchengfly.tieba.post.utils.requestPinShortcut
import com.ramcosta.composedestinations.annotation.DeepLink
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlin.math.max
import kotlin.math.min
import com.huanchengfly.tieba.post.ui.common.theme.glass.AppTokens
import com.huanchengfly.tieba.post.ui.common.components.glass.GlassComponent
import com.huanchengfly.tieba.post.ui.common.components.glass.GlassScrollableTabRow
import com.huanchengfly.tieba.post.ui.common.components.glass.GlassTabLabel
import com.huanchengfly.tieba.post.ui.common.components.glass.GlassTabMenu
import com.huanchengfly.tieba.post.ui.common.components.glass.useGlassComponent


private val LoadDistance = 70.dp

fun getSortType(
    context: Context,
    forumName: String,
): Int {
    val defaultSortType = context.appPreferences.defaultSortType?.toIntOrNull() ?: 0
    return context.dataStore.getInt("${forumName}_sort_type", defaultSortType)
}

suspend fun setSortType(
    context: Context,
    forumName: String,
    sortType: Int,
) {
    context.dataStore.edit {
        it[intPreferencesKey("${forumName}_sort_type")] = sortType
    }
}

@Composable
private fun ForumHeaderPlaceholder(
    forumName: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarPlaceholder(size = Sizes.Large)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.title_forum, forumName),
                    style = MaterialTheme.typography.h6,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (LocalAccount.current != null && !LocalContext.current.appPreferences.safeMode) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100))
                        .placeholder(
                            visible = true,
                            color = MaterialTheme.colors.surface,
                            highlight = PlaceholderHighlight.fade(),
                        )
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                ) {
                    Text(text = stringResource(id = R.string.button_sign_in), fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun ForumHeader(
    forumInfoImmutableHolder: ImmutableHolder<ForumInfo>,
    onOpenForumInfo: () -> Unit,
    onBtnClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (forum) = forumInfoImmutableHolder
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(
                data = forum.avatar,
                size = Sizes.Large,
                contentDescription = null
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.debounceClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onOpenForumInfo
                    )
                ) {
                    Text(
                        text = stringResource(id = R.string.title_forum, forum.name),
                        style = MaterialTheme.typography.h6,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
//                    Icon(
//                        imageVector = Icons.Rounded.KeyboardArrowRight,
//                        contentDescription = null,
//                        modifier = Modifier.size(16.dp)
//                    )
                }
                AnimatedVisibility(visible = forum.is_like == 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LinearProgressIndicator(
                            progress = max(
                                0F,
                                min(
                                    1F,
                                    forum.cur_score * 1.0F / (max(1.0F, forum.levelup_score * 1.0F))
                                )
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(100))
                                .height(8.dp),
                            color = AppTokens.primary,
                            backgroundColor = AppTokens.primary.copy(alpha = 0.25f)
                        )
                        Text(
                            text = stringResource(
                                id = R.string.tip_forum_header_liked,
                                forum.user_level.toString(),
                                forum.level_name
                            ),
                            style = MaterialTheme.typography.caption,
                            color = AppTokens.textSecondary,
                            fontSize = 10.sp,
                        )
                    }
                }
            }
            val btnEnabled =
                (forum.is_like != 1) || (forum.sign_in_info?.user_info?.is_sign_in != 1)
            // 安全模式：关注吧 / 签到均为写操作，直接隐藏入口
            if (LocalAccount.current != null && !LocalContext.current.appPreferences.safeMode) {
                Button(
                    onClick = onBtnClick,
                    elevation = null,
                    shape = RoundedCornerShape(100),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = AppTokens.primary,
                        contentColor = AppTokens.onAccent
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    enabled = btnEnabled
                ) {
                    val text = when {
                        forum.is_like != 1 -> stringResource(id = R.string.button_follow)
                        forum.sign_in_info?.user_info?.is_sign_in == 1 -> stringResource(
                            id = R.string.button_signed_in,
                            forum.sign_in_info.user_info.cont_sign_num
                        )

                        else -> stringResource(id = R.string.button_sign_in)
                    }
                    Text(text = text, fontSize = 13.sp)
                }
            }
        }
//        Row(
//            modifier = Modifier
//                .clip(RoundedCornerShape(8.dp))
//                .background(color = AppTokens.chip)
//                .padding(vertical = 20.dp),
//            verticalAlignment = Alignment.CenterVertically,
//        ) {
//            StatCardItem(
//                statNum = forum.member_num,
//                statText = stringResource(id = R.string.text_stat_follow)
//            )
//            HorizontalDivider(color = Color(if (AppTokens.isNightMode) 0xFF808080 else 0xFFDEDEDE))
//            StatCardItem(
//                statNum = forum.thread_num,
//                statText = stringResource(id = R.string.text_stat_threads)
//            )
//            HorizontalDivider(color = Color(if (AppTokens.isNightMode) 0xFF808080 else 0xFFDEDEDE))
//            StatCardItem(
//                statNum = forum.post_num,
//                statText = stringResource(id = R.string.title_stat_posts_num)
//            )
//        }
    }
}

private fun shareForum(context: Context, forumName: String) {
    TiebaUtil.shareText(
        context,
        "https://tieba.baidu.com/f?kw=$forumName",
        context.getString(R.string.title_forum, forumName)
    )
}

private suspend fun sendToDesktop(
    context: Context,
    forum: ForumInfo,
    onSuccess: () -> Unit = {},
    onFailure: (String) -> Unit = {}
) {
    requestPinShortcut(
        context,
        "forum_${forum.id}",
        forum.avatar,
        context.getString(R.string.title_forum, forum.name),
        Intent(Intent.ACTION_VIEW).setData(Uri.parse("tblite://forum/${forum.name}")),
        onSuccess = onSuccess,
        onFailure = onFailure
    )
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterialApi::class)
@Destination(
    deepLinks = [
        DeepLink(uriPattern = "tblite://forum/{forumName}")
    ]
)
@Composable
fun ForumPage(
    forumName: String,
    viewModel: ForumViewModel = pageViewModel(),
    navigator: DestinationsNavigator
) {
    val context = LocalContext.current
    LazyLoad(loaded = viewModel.initialized) {
        viewModel.send(ForumUiIntent.Load(forumName, getSortType(context, forumName)))
        viewModel.initialized = true
    }

    val snackbarHostState = remember { SnackbarHostState() }
    viewModel.onEvent<ForumUiEvent.SignIn.Success> {
        snackbarHostState.showSnackbar(
            message = context.getString(
                R.string.toast_sign_success,
                "${it.signBonusPoint}",
                "${it.userSignRank}"
            )
        )
    }
    viewModel.onEvent<ForumUiEvent.SignIn.Failure> {
        snackbarHostState.showSnackbar(
            message = context.getString(
                R.string.toast_sign_failed,
                it.errorMsg
            )
        )
    }
    viewModel.onEvent<ForumUiEvent.Like.Success> {
        snackbarHostState.showSnackbar(
            message = context.getString(
                R.string.toast_like_success,
                it.memberSum,
            )
        )
    }
    viewModel.onEvent<ForumUiEvent.Like.Failure> {
        snackbarHostState.showSnackbar(
            message = context.getString(
                R.string.toast_like_failed,
                it.errorMsg
            )
        )
    }
    viewModel.onEvent<ForumUiEvent.Unlike.Success> {
        snackbarHostState.showSnackbar(
            message = context.getString(
                R.string.toast_unlike_success
            )
        )
    }
    viewModel.onEvent<ForumUiEvent.Unlike.Failure> {
        snackbarHostState.showSnackbar(
            message = context.getString(
                R.string.toast_unlike_failed,
                it.errorMsg
            )
        )
    }

    val isLoading by viewModel.uiState.collectPartialAsState(
        prop1 = ForumUiState::isLoading,
        initial = false
    )
    val isError by viewModel.uiState.collectPartialAsState(
        prop1 = ForumUiState::isError,
        initial = false
    )
    val forumInfo by viewModel.uiState.collectPartialAsState(
        prop1 = ForumUiState::forum,
        initial = null
    )
    val tbs by viewModel.uiState.collectPartialAsState(prop1 = ForumUiState::tbs, initial = null)
    val navTabInfo by viewModel.uiState.collectPartialAsState(
        prop1 = ForumUiState::navTabInfo,
        initial = null
    )
    val generalTabs by remember {
        derivedStateOf {
            navTabInfo?.tab?.filter { it.isGeneralTab == 1 }?.filter { it.tabType == 15 } ?: emptyList()
        }
    }

    val account = LocalAccount.current
    val pagerState = rememberPagerState(pageCount = { 2 + generalTabs.size })
    val latestListState = rememberLazyListState()
    val goodListState = rememberLazyListState()

    val currentPage by remember {
        derivedStateOf {
            pagerState.currentPage
        }
    }

    val currentListState = if (currentPage == 0) latestListState else goodListState

    val coroutineScope = rememberCoroutineScope()

    val density = LocalDensity.current

    var heightOffset by rememberSaveable { mutableFloatStateOf(0f) }
    // 0 = 还没量到真实高度：首帧不套 .height()，避免先闪一个被裁掉的 header。
    var headerHeight by rememberSaveable { mutableFloatStateOf(0f) }

    val isListAtTop by remember {
        derivedStateOf {
            currentListState.firstVisibleItemIndex == 0 && currentListState.firstVisibleItemScrollOffset == 0
        }
    }

    val isHeaderExpanded by remember {
        derivedStateOf { heightOffset == 0f }
    }

    val enablePullToRefresh by remember {
        derivedStateOf { currentPage < 2 && isListAtTop && isHeaderExpanded }
    }

    // 顶栏 scrim：内容一开始穿过顶栏就淡入（状态栏那条渐变）。
    val isHeaderScrolled by remember {
        derivedStateOf { heightOffset < -1f }
    }
    val topScrimAlpha by animateFloatAsState(
        targetValue = if (isHeaderScrolled) 1f else 0f,
        animationSpec = tween(180),
        label = "forumTopScrim",
    )

    // 吧头卡是否已完全滚出视口 → 顶栏中央的吧名胶囊出现（初始中央为空）。
    var isCardScrolledOut by remember { mutableStateOf(false) }

    val unlikeDialogState = rememberDialogState()

    LaunchedEffect(forumInfo) {
        if (forumInfo != null && !context.appPreferences.incognitoMode) {
            val (forum) = forumInfo as ImmutableHolder<ForumInfo>
            HistoryUtil.saveHistory(
                History(
                    title = context.getString(R.string.title_forum, forum.name),
                    timestamp = System.currentTimeMillis(),
                    avatar = forum.avatar,
                    type = HistoryUtil.TYPE_FORUM,
                    data = forum.name,
                    extras = Json.encodeToString(ForumHistoryExtra(forum.id))
                )
            )
        }
    }

    if (account != null && forumInfo != null) {
        ConfirmDialog(
            dialogState = unlikeDialogState,
            onConfirm = {
                viewModel.send(
                    ForumUiIntent.Unlike(forumInfo!!.get { id }, forumName, tbs ?: account.tbs)
                )
            },
            title = {
                Text(
                    text = stringResource(
                        id = R.string.title_dialog_unfollow_forum,
                        forumName
                    )
                )
            }
        )
    }

    onGlobalEvent<GlobalEvent.AddThreadSuccess>() {
        coroutineScope.launch {
            if (currentPage >= 2) {
                emitGlobalEvent(GeneralTabListUiEvent.BackToTop)
                emitGlobalEvent(GeneralTabListUiEvent.Refresh())
            } else {
                emitGlobalEventSuspend(
                    ForumThreadListUiEvent.BackToTop(
                        currentPage == 1
                    )
                )
                emitGlobalEventSuspend(
                    ForumThreadListUiEvent.Refresh(
                        currentPage == 1,
                        getSortType(
                            context,
                            forumName
                        )
                    )
                )
            }
        }
    }

    onGlobalEvent<ForumThreadListUiEvent.AddThread>(
        filter = { it.forumName == forumName },
    ) {
        if (account == null) {
            context.toastShort(R.string.title_not_logged_in)
        } else if (forumInfo != null) {
            navigator.navigate(
                ReplyPageDestination(
                    forumId = forumInfo!!.get { id },
                    forumName = forumName,
                    threadId = 0L,
                )
            )
        } else context.toastShort(R.string.toast_add_thread_failed)
    }

    // 顶栏与悬浮条共用的「更多」菜单内容（热榜 / 分享 / 发送到桌面 / 取消关注）
    val forumMenuContent: @Composable MenuScope.() -> Unit = {
        // 热榜的入口：HotTopicListPage 一直带 @Destination，但全仓没有导航到它的地方，
        // 链路（热榜 → 话题详情）整条不可达。这里按 docs/specs/ux-duplicates.md 的结论
        // 「如果产品仍要热榜，改为在『进吧』加入口」补入口，而不是让页面继续当死链。
        DropdownMenuItem(
            onClick = {
                navigator.navigate(HotTopicListPageDestination())
                dismiss()
            }
        ) {
            Text(text = stringResource(id = R.string.title_hot))
        }
        DropdownMenuItem(
            onClick = {
                shareForum(context, forumName)
                dismiss()
            }
        ) {
            Text(text = stringResource(id = R.string.title_share))
        }
        DropdownMenuItem(
            onClick = {
                if (forumInfo != null) {
                    val (forum) = forumInfo!!
                    coroutineScope.launch {
                        sendToDesktop(
                            context,
                            forum,
                            onSuccess = {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = context.getString(
                                            R.string.toast_send_to_desktop_success
                                        )
                                    )
                                }
                            },
                            onFailure = {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = context.getString(
                                            R.string.toast_send_to_desktop_failed,
                                            it
                                        )
                                    )
                                }
                            }
                        )
                    }
                }
                dismiss()
            }
        ) {
            Text(text = stringResource(id = R.string.title_send_to_desktop))
        }
        DropdownMenuItem(
            onClick = {
                unlikeDialogState.show()
                dismiss()
            }
        ) {
            Text(text = stringResource(id = R.string.title_unfollow))
        }
    }

    ProvideNavigator(navigator = navigator) {
        // §29.6：吧页顶栏与帖子页同款，交给 GlassPage 的 overlay（返回 + 中央吧名胶囊 + ⋯）。
        // 内容 edge-to-edge：顶部留白由 GlassPage 的 contentPadding 给出，页面不再自己算状态栏。
        GlassPage(
            title = forumName,
            onBack = { navigator.navigateUp() },
            modifier = Modifier.fillMaxSize(),
            scrimAlpha = topScrimAlpha,
            center = {
                // 初始中央为空；吧头卡完全滚出视口后才浮出吧名胶囊。
                AnimatedVisibility(
                    visible = isCardScrolledOut,
                    enter = fadeIn(animationSpec = tween(180)),
                    exit = fadeOut(animationSpec = tween(120)),
                ) {
                    ForumNameCapsule(name = stringResource(id = R.string.title_forum, forumName))
                }
            },
            actions = {
                ForumTopBarMenu(menuContent = forumMenuContent)
            },
            snackbarHost = {
                GlassSnackbarHost(hostState = snackbarHostState)
            },
            floating = {
                if (context.appPreferences.forumFabFunction != "hide"
                    && !(context.appPreferences.forumFabFunction == "post"
                        && context.appPreferences.safeMode)
                ) {
                    FloatingActionButton(
                        onClick = {
                            when (context.appPreferences.forumFabFunction) {
                                "refresh" -> {
                                    coroutineScope.launch {
                                        if (currentPage >= 2) {
                                            emitGlobalEvent(GeneralTabListUiEvent.BackToTop)
                                            emitGlobalEvent(GeneralTabListUiEvent.Refresh())
                                        } else {
                                            emitGlobalEventSuspend(
                                                ForumThreadListUiEvent.BackToTop(
                                                    currentPage == 1
                                                )
                                            )
                                            emitGlobalEventSuspend(
                                                ForumThreadListUiEvent.Refresh(
                                                    currentPage == 1,
                                                    getSortType(
                                                        context,
                                                        forumName
                                                    )
                                                )
                                            )
                                        }
                                    }
                                }

                                "back_to_top" -> {
                                    coroutineScope.launch {
                                        if (currentPage >= 2) {
                                            emitGlobalEvent(GeneralTabListUiEvent.BackToTop)
                                        } else {
                                            emitGlobalEvent(
                                                ForumThreadListUiEvent.BackToTop(
                                                    currentPage == 1
                                                )
                                            )
                                        }
                                    }
                                }

                                else -> {
                                    if (context.appPreferences.safeMode) {
                                        return@FloatingActionButton
                                    }
                                    coroutineScope.launch {
                                        emitGlobalEvent(
                                            ForumThreadListUiEvent.AddThread(forumName)
                                        )
                                    }
                                }
                            }
                        },
                        backgroundColor = AppTokens.windowBackground,
                        contentColor = AppTokens.primary,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(end = 16.dp, bottom = 16.dp),
                    ) {
                        Icon(
                            imageVector = when (context.appPreferences.forumFabFunction) {
                                "refresh" -> PhosphorIcons["arrow-clockwise"] ?: Icons.Rounded.Refresh
                                "back_to_top" -> PhosphorIcons["arrow-line-up"] ?: Icons.Rounded.VerticalAlignTop
                                else -> PhosphorIcons["plus"] ?: Icons.Rounded.Add
                            },
                            contentDescription = null
                        )
                    }
                }
            },
        ) { contentPadding ->
            val topInset = contentPadding.calculateTopPadding()
            StateScreen(
                modifier = Modifier.fillMaxSize(),
                isEmpty = forumInfo == null,
                isError = isError,
                isLoading = isLoading,
                onReload = {
                    viewModel.send(
                        ForumUiIntent.Load(
                            forumName,
                            getSortType(context, forumName)
                        )
                    )
                },
                loadingScreen = {
                    LoadingPlaceholder(forumName = forumName, topInset = topInset)
                }
            ) {
                var isFakeLoading by remember { mutableStateOf(false) }
                LaunchedEffect(isFakeLoading) {
                    if (isFakeLoading) {
                        delay(1000)
                        isFakeLoading = false
                    }
                }

                PullToRefreshLayout(
                    refreshing = isFakeLoading,
                    enabled = enablePullToRefresh,
                    // 内容改为 edge-to-edge 后，默认指示器会贴着窗口顶（压到状态栏里）。
                    // 这里只把指示器下移「状态栏 + 顶栏」，样式与默认值保持一致。
                    indicator = { isRefreshing, willLoad ->
                        Box(modifier = Modifier.padding(top = topInset)) {
                            Text(
                                text = if (isRefreshing || willLoad)
                                    stringResource(id = R.string.release_to_refresh)
                                else stringResource(id = R.string.pull_down_to_refresh),
                                style = MaterialTheme.typography.caption,
                            )
                        }
                    },
                    onRefresh = {
                        coroutineScope.emitGlobalEvent(
                            ForumThreadListUiEvent.Refresh(
                                currentPage == 1,
                                getSortType(
                                    context,
                                    forumName
                                )
                            )
                        )
                        isFakeLoading = true
                    }
                ) {
                    val headerNestedScrollConnection = remember {
                        object : NestedScrollConnection {
                            override fun onPreScroll(
                                available: Offset,
                                source: NestedScrollSource,
                            ): Offset {
                                if (available.y < 0) {
                                    val prevHeightOffset = heightOffset
                                    heightOffset = max(heightOffset + available.y, -headerHeight)
                                    if (prevHeightOffset != heightOffset) {
                                        return available.copy(x = 0f)
                                    }
                                }

                                return Offset.Zero
                            }

                            override fun onPostScroll(
                                consumed: Offset,
                                available: Offset,
                                source: NestedScrollSource,
                            ): Offset {
                                if (available.y > 0f) {
                                    // Adjust the height offset in case the consumed delta Y is less than what was
                                    // recorded as available delta Y in the pre-scroll.
                                    val prevHeightOffset = heightOffset
                                    heightOffset = min(heightOffset + available.y, 0f)
                                    if (prevHeightOffset != heightOffset) {
                                        return available.copy(x = 0f)
                                    }
                                }

                                return Offset.Zero
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(headerNestedScrollConnection)
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // 吧头卡 + 分区行是**一个整体**：一起量高、一起折叠，滚动时随内容滚走（不吸顶）。
                            // 高度 = 实测内容高 + heightOffset；未量到之前不套 .height()，避免首帧闪裁切。
                            val headerContainerHeight = if (headerHeight > 0f) {
                                with(density) {
                                    (headerHeight + heightOffset).toDp()
                                }
                            } else {
                                Dp.Unspecified
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (headerHeight > 0f) {
                                            Modifier.height(headerContainerHeight)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clipToBounds()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight(
                                            align = Alignment.Bottom,
                                            unbounded = true
                                        )
                                        .onSizeChanged {
                                            headerHeight = it.height.toFloat()
                                        }
                                ) {
                                    // 顶栏留白：内容从玻璃顶栏下方开始（不自己算状态栏高度）。
                                    Spacer(modifier = Modifier.height(topInset))

                                    forumInfo?.let { holder ->
                                        GlasmioForumHeaderCard(
                                            forumInfoImmutableHolder = holder,
                                            onOpenForumInfo = {
                                                navigator.navigate(
                                                    ForumDetailPageDestination(
                                                        forumId = holder.get { this.id })
                                                )
                                            },
                                            onBtnClick = {
                                                val (forum) = holder
                                                when {
                                                    forum.is_like != 1 -> viewModel.send(
                                                        ForumUiIntent.Like(
                                                            forum.id,
                                                            forum.name,
                                                            tbs ?: account!!.tbs
                                                        )
                                                    )

                                                    forum.sign_in_info?.user_info?.is_sign_in != 1 -> {
                                                        viewModel.send(
                                                            ForumUiIntent.SignIn(
                                                                forum.id,
                                                                forum.name,
                                                                tbs ?: account!!.tbs
                                                            )
                                                        )
                                                    }
                                                }
                                            },
                                            showAction = account != null &&
                                                !context.appPreferences.safeMode,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 16.dp, end = 16.dp, top = 8.dp)
                                                .onGloballyPositioned { coordinates ->
                                                    // 卡片布局位置随折叠实时变化：底边越过窗口顶部 = 已滚出视口。
                                                    isCardScrolledOut =
                                                        coordinates.positionInWindow().y +
                                                            coordinates.size.height <= 0f
                                                },
                                        )
                                    }

                                // T3：吧内分类 tab —— Glass 分段控件优先，回滚走下面 M2 官方 ScrollableTabRow
                                val forumTabLabels = buildList {
                                    add(stringResource(id = R.string.tab_forum_latest))
                                    add(stringResource(id = R.string.tab_forum_good))
                                    generalTabs.forEach { add(it.tabName) }
                                }
                                val tabTextStyle = MaterialTheme.typography.body1.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    letterSpacing = 0.sp
                                )
                                val tabSelectedColor = GlasmioTheme.colors.content
                                val tabUnselectedColor = GlasmioTheme.colors.secondaryContent
                                // tab 0 的排序（回复时间 / 发帖时间）与各分类 tab 的排序下标
                                var currentSortType by remember {
                                    mutableIntStateOf(getSortType(context, forumName))
                                }
                                val generalTabSortIndexes = remember {
                                    mutableStateMapOf<Int, Int>()
                                }

                                if (useGlassComponent(GlassComponent.TabRow)) {
                                    GlassScrollableTabRow(
                                        selectedTabIndex = currentPage,
                                        onTabSelected = { index ->
                                            coroutineScope.launch {
                                                pagerState.animateScrollToPage(index)
                                            }
                                        },
                                        tabCount = forumTabLabels.size,
                                        modifier = Modifier
                                            .wrapContentWidth(align = Alignment.Start)
                                            .align(Alignment.Start)
                                            .padding(horizontal = 12.dp, vertical = 4.dp),
                                        tabMenu = GlassTabMenu(
                                            hasMenu = { index ->
                                                index == 0 || (
                                                    index >= 2 &&
                                                        generalTabs.getOrNull(index - 2)
                                                            ?.sort_menu?.isNotEmpty() == true
                                                    )
                                            },
                                        ) { index ->
                                            when {
                                                index == 0 -> ListSinglePicker(
                                                    itemTitles = persistentListOf(
                                                        stringResource(id = R.string.title_sort_by_reply),
                                                        stringResource(id = R.string.title_sort_by_send)
                                                    ),
                                                    itemValues = persistentListOf(0, 1),
                                                    selectedPosition = currentSortType,
                                                    onItemSelected = { _, _, value, changed ->
                                                        if (changed) {
                                                            currentSortType = value
                                                            coroutineScope.launch {
                                                                setSortType(context, forumName, value)
                                                                emitGlobalEvent(
                                                                    ForumThreadListUiEvent.Refresh(
                                                                        currentPage == 1,
                                                                        value
                                                                    )
                                                                )
                                                            }
                                                        }
                                                        dismiss()
                                                    }
                                                )

                                                else -> {
                                                    val tab = generalTabs[index - 2]
                                                    val currentSortIndex =
                                                        generalTabSortIndexes[tab.tabId] ?: 0
                                                    ListSinglePicker(
                                                        itemTitles = tab.sort_menu.map { it.text }
                                                            .toImmutableList(),
                                                        itemValues = tab.sort_menu.map { it.source_id }
                                                            .toImmutableList(),
                                                        selectedPosition = currentSortIndex,
                                                        onItemSelected = { position, _, value, changed ->
                                                            if (changed) {
                                                                generalTabSortIndexes[tab.tabId] =
                                                                    position
                                                                coroutineScope.launch {
                                                                    emitGlobalEvent(
                                                                        GeneralTabListUiEvent.Refresh(
                                                                            sortType = value
                                                                        )
                                                                    )
                                                                }
                                                            }
                                                            dismiss()
                                                        }
                                                    )
                                                }
                                            }
                                        },
                                    ) { index, selected ->
                                        GlassTabLabel(
                                            text = forumTabLabels[index],
                                            selected = selected
                                        )
                                    }
                                } else {
                                    ScrollableTabRow(
                                        selectedTabIndex = currentPage,
                                        divider = {},
                                        backgroundColor = Color.Transparent,
                                        contentColor = tabSelectedColor,
                                        edgePadding = 12.dp,
                                        modifier = Modifier
                                            .wrapContentWidth(align = Alignment.Start)
                                            .align(Alignment.Start)
                                    ) {
                                        Tab(
                                            selected = currentPage == 0,
                                            onClick = {
                                                coroutineScope.launch {
                                                    pagerState.animateScrollToPage(0)
                                                }
                                            },
                                            selectedContentColor = tabSelectedColor,
                                            unselectedContentColor = tabUnselectedColor
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .padding(horizontal = 16.dp)
                                            ) {
                                                Text(
                                                    text = stringResource(id = R.string.tab_forum_latest),
                                                    style = tabTextStyle
                                                )
                                            }
                                        }
                                        Tab(
                                            selected = currentPage == 1,
                                            onClick = {
                                                coroutineScope.launch {
                                                    pagerState.animateScrollToPage(1)
                                                }
                                            },
                                            selectedContentColor = tabSelectedColor,
                                            unselectedContentColor = tabUnselectedColor
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .padding(horizontal = 16.dp)
                                            ) {
                                                Text(
                                                    text = stringResource(id = R.string.tab_forum_good),
                                                    style = tabTextStyle
                                                )
                                            }
                                        }
                                        generalTabs.forEach { tab ->
                                            val tabIndex = 2 + generalTabs.indexOf(tab)
                                            Tab(
                                                selected = currentPage == tabIndex,
                                                onClick = {
                                                    coroutineScope.launch {
                                                        pagerState.animateScrollToPage(tabIndex)
                                                    }
                                                },
                                                selectedContentColor = tabSelectedColor,
                                                unselectedContentColor = tabUnselectedColor
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .padding(horizontal = 16.dp)
                                                ) {
                                                    Text(text = tab.tabName, style = tabTextStyle)
                                                }
                                            }
                                        }
                                    }
                                }
                                }
                            }

                            if (forumInfo != null) {
                                LazyLoadHorizontalPager(
                                    state = pagerState,
                                    modifier = Modifier.fillMaxSize(),
                                    key = { it },
                                    verticalAlignment = Alignment.Top,
                                    userScrollEnabled = true,
                                ) { pageIndex ->
                                    when (pageIndex) {
                                        0, 1 -> ForumThreadListPage(
                                            forumId = forumInfo!!.get { id },
                                            forumName = forumInfo!!.get { name },
                                            isGood = pageIndex == 1,
                                            lazyListState = if (pageIndex == 0) latestListState else goodListState
                                        )
                                        else -> {
                                            val tabIndex = pageIndex - 2
                                            if (tabIndex < generalTabs.size) {
                                                GeneralTabListPage(
                                                    forumId = forumInfo!!.get { id },
                                                    forumName = forumInfo!!.get { name },
                                                    navTabInfo = generalTabs[tabIndex],
                                                    viewModel = pageViewModel(key = "general_tab_$tabIndex"),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun LoadingPlaceholder(
    forumName: String,
    topInset: Dp = 0.dp,
) {
    val context = LocalContext.current

    // 加载占位不再画顶栏（分享仍在吧页 ⋯ 菜单里），只留占位内容。
    // topInset 来自 GlassPage 的 contentPadding（状态栏 + 顶栏），页面不自己算。
    Column(modifier = Modifier.fillMaxSize().padding(top = topInset)) {
            ForumHeaderPlaceholder(
                forumName = forumName,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
            Row(modifier = Modifier.height(48.dp)) {
                persistentListOf(
                    stringResource(id = R.string.tab_forum_latest),
                    stringResource(id = R.string.tab_forum_good),
                ).fastForEach {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = it,
                            modifier = Modifier.placeholder(
                                visible = true,
                                color = MaterialTheme.colors.surface,
                                highlight = PlaceholderHighlight.fade(),
                            ),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.sp,
                            style = MaterialTheme.typography.button,
                        )
                    }
                }
            }
            repeat(4) {
                PostCardPlaceholder()
            }
    }
}

@Composable
private fun BackNavigationIconPlaceholder() {
    IconButton(
        onClick = {},
        enabled = false,
        modifier = Modifier.alpha(0f)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = null
        )
    }
}

@Composable
private fun RowScope.StatCardItem(
    statNum: Int,
    statText: String
) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = statNum.getShortNumString(),
            fontSize = 20.sp,
            fontFamily = FontFamily(
                Typeface.createFromAsset(
                    LocalContext.current.assets,
                    "bebas.ttf"
                )
            ),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = statText,
            fontSize = 12.sp,
            color = AppTokens.textSecondary
        )
    }
}
