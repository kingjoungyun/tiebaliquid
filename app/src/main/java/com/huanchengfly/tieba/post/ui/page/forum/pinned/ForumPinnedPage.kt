package com.huanchengfly.tieba.post.ui.page.forum.pinned

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import com.huanchengfly.tieba.post.ui.common.icons.PhosphorIcons
import com.huanchengfly.tieba.post.ui.common.theme.glass.AppTokens
import com.huanchengfly.tieba.post.ui.common.theme.glass.GlassPage
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.ForumRuleDetailPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ThreadPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.UserProfilePageDestination
import com.huanchengfly.tieba.post.ui.page.forum.getSortType
import com.huanchengfly.tieba.post.ui.page.main.home.PostCard
import com.huanchengfly.tieba.post.ui.page.main.home.PostCardTokens
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.collections.immutable.persistentListOf

/**
 * 「置顶」入口页（v1.9.3 §29.3）。
 *
 * 把原来吧页首屏的「1 条吧规 + N 条置顶帖」收进这里：
 * 1. 第一行：吧规（文件图标 + 标题），点进吧规详情；
 * 2. 其后：置顶帖列表，复用 `PostCard`，点进帖子详情。
 *
 * 数据来源与吧页最新列表同一份 `frsPage` 第一页（`forum_rule` + `isTop == 1` 的帖子），
 * 不新增接口；吧页入口因此也不显示条数（不为计数多打请求）。
 */
@OptIn(androidx.compose.material.ExperimentalMaterialApi::class)
@Destination
@Composable
fun ForumPinnedPage(
    forumId: Long,
    forumName: String,
    navigator: DestinationsNavigator,
    viewModel: ForumPinnedViewModel = pageViewModel(),
) {
    val context = LocalContext.current
    LazyLoad(loaded = viewModel.initialized) {
        viewModel.send(
            ForumPinnedUiIntent.Load(
                forumName = forumName,
                sortType = getSortType(context, forumName),
            )
        )
        viewModel.initialized = true
    }

    val isLoading by viewModel.uiState.collectPartialAsState(
        prop1 = ForumPinnedUiState::isLoading,
        initial = true,
    )
    val isError by viewModel.uiState.collectPartialAsState(
        prop1 = ForumPinnedUiState::isError,
        initial = false,
    )
    val ruleTitle by viewModel.uiState.collectPartialAsState(
        prop1 = ForumPinnedUiState::ruleTitle,
        initial = null,
    )
    val pinnedThreads by viewModel.uiState.collectPartialAsState(
        prop1 = ForumPinnedUiState::pinnedThreads,
        initial = persistentListOf(),
    )

    ProvideNavigator(navigator = navigator) {
        GlassPage(
            title = stringResource(id = R.string.title_top_forum),
            largeTitle = stringResource(id = R.string.title_top_forum),
            onBack = { navigator.navigateUp() },
        ) { padding ->
            val topInset = padding.calculateTopPadding()
            StateScreen(
                modifier = Modifier.fillMaxSize(),
                isEmpty = ruleTitle == null && pinnedThreads.isEmpty(),
                isError = isError,
                isLoading = isLoading,
                onReload = {
                    viewModel.send(
                        ForumPinnedUiIntent.Load(
                            forumName = forumName,
                            sortType = getSortType(context, forumName),
                        )
                    )
                },
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = topInset, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(PostCardTokens.CardGap),
                ) {
                    ruleTitle?.let { title ->
                        item(key = "forum_rule") {
                            PinnedRuleRow(
                                title = title,
                                onClick = {
                                    navigator.navigate(
                                        ForumRuleDetailPageDestination(forumId)
                                    )
                                },
                            )
                        }
                    }
                    items(
                        items = pinnedThreads,
                        key = { it.get { id } },
                    ) { holder: ImmutableHolder<ThreadInfo> ->
                        PostCard(
                            item = holder,
                            onClick = { thread ->
                                navigator.navigate(
                                    ThreadPageDestination(
                                        thread.threadId,
                                        forumId = thread.forumId,
                                        threadInfo = thread,
                                    )
                                )
                            },
                            onClickReply = { thread ->
                                navigator.navigate(
                                    ThreadPageDestination(
                                        thread.threadId,
                                        forumId = thread.forumId,
                                        threadInfo = thread,
                                        scrollToReply = true,
                                    )
                                )
                            },
                            onAgree = { thread ->
                                viewModel.send(
                                    ForumPinnedUiIntent.Agree(
                                        threadId = thread.threadId,
                                        postId = thread.firstPostId,
                                        hasAgree = thread.agree?.hasAgree ?: 0,
                                    )
                                )
                            },
                            onClickUser = {
                                navigator.navigate(UserProfilePageDestination(it.id))
                            },
                            forumNameFallback = forumName,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                        )
                    }
                }
            }
        }
    }
}

/** 置顶页第一行：吧规入口（文件图标 + 「吧规」小字 + 标题 + 右箭头）。 */
@Composable
private fun PinnedRuleRow(
    title: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(AppTokens.card)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = PhosphorIcons["file-text"] ?: Icons.Rounded.Info,
            contentDescription = null,
            tint = AppTokens.primary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.desc_forum_rule),
                fontSize = 12.sp,
                color = AppTokens.textSecondary,
            )
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppTokens.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = PhosphorIcons["caret-right"] ?: Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = AppTokens.textSecondary,
            modifier = Modifier.size(18.dp),
        )
    }
}
