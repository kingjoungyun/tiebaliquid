package com.huanchengfly.tieba.post.ui.page.forum.pinned

import androidx.compose.runtime.Stable
import com.huanchengfly.tieba.post.api.TiebaApi
import com.huanchengfly.tieba.post.api.models.AgreeBean
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.api.models.protos.frsPage.FrsPageResponse
import com.huanchengfly.tieba.post.api.models.protos.updateAgreeStatus
import com.huanchengfly.tieba.post.api.retrofit.exception.TiebaUnknownException
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorMessage
import com.huanchengfly.tieba.post.arch.BaseViewModel
import com.huanchengfly.tieba.post.arch.CommonUiEvent
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import com.huanchengfly.tieba.post.arch.PartialChange
import com.huanchengfly.tieba.post.arch.PartialChangeProducer
import com.huanchengfly.tieba.post.arch.UiEvent
import com.huanchengfly.tieba.post.arch.UiIntent
import com.huanchengfly.tieba.post.arch.UiState
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.repository.FrsPageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

/**
 * 「置顶」入口页的 ViewModel（v1.9.3 §29.3）。
 *
 * 数据复用 `frsPage` 的第一页响应：`forum_rule` + `thread_list` 里 `isTop == 1` 的帖子。
 * 这样不用新接口，也不用为了吧页入口上的计数额外打请求（吧页入口目前不显示计数）。
 */
@Stable
@HiltViewModel
class ForumPinnedViewModel @Inject constructor() :
    BaseViewModel<ForumPinnedUiIntent, ForumPinnedPartialChange, ForumPinnedUiState, UiEvent>() {
    override fun createInitialState(): ForumPinnedUiState = ForumPinnedUiState()

    override fun createPartialChangeProducer(): PartialChangeProducer<ForumPinnedUiIntent, ForumPinnedPartialChange, ForumPinnedUiState> =
        ForumPinnedPartialChangeProducer

    override fun dispatchEvent(partialChange: ForumPinnedPartialChange): UiEvent? =
        when (partialChange) {
            is ForumPinnedPartialChange.Load.Failure ->
                CommonUiEvent.Toast(partialChange.error.getErrorMessage())

            is ForumPinnedPartialChange.Agree.Failure ->
                CommonUiEvent.Toast(partialChange.error.getErrorMessage())

            else -> null
        }

    private object ForumPinnedPartialChangeProducer :
        PartialChangeProducer<ForumPinnedUiIntent, ForumPinnedPartialChange, ForumPinnedUiState> {
        @OptIn(ExperimentalCoroutinesApi::class)
        override fun toPartialChangeFlow(intentFlow: Flow<ForumPinnedUiIntent>): Flow<ForumPinnedPartialChange> =
            merge(
                intentFlow.filterIsInstance<ForumPinnedUiIntent.Load>()
                    .flatMapConcat { it.producePartialChange() },
                intentFlow.filterIsInstance<ForumPinnedUiIntent.Agree>()
                    .flatMapConcat { it.producePartialChange() },
            )

        private fun ForumPinnedUiIntent.Load.producePartialChange(): Flow<ForumPinnedPartialChange.Load> =
            FrsPageRepository.frsPage(
                forumName,
                1,
                1,
                sortType,
                null,
                true,
            )
                .map<FrsPageResponse, ForumPinnedPartialChange.Load> { response ->
                    if (response.data_?.page == null) throw TiebaUnknownException
                    val ruleTitle = response.data_.forum_rule?.takeIf {
                        it.has_forum_rule == 1 && it.title.isNotBlank()
                    }?.title
                    val pinnedThreads = response.data_.thread_list
                        .filter { it.isTop == 1 }
                        .map { it.wrapImmutable() }
                        .toImmutableList()
                    ForumPinnedPartialChange.Load.Success(
                        ruleTitle = ruleTitle,
                        pinnedThreads = pinnedThreads,
                    )
                }
                .onStart { emit(ForumPinnedPartialChange.Load.Start) }
                .catch { emit(ForumPinnedPartialChange.Load.Failure(it)) }

        private fun ForumPinnedUiIntent.Agree.producePartialChange(): Flow<ForumPinnedPartialChange.Agree> =
            TiebaApi.getInstance().opAgreeFlow(
                threadId.toString(),
                postId.toString(),
                hasAgree,
                objType = 3,
            ).map<AgreeBean, ForumPinnedPartialChange.Agree> {
                ForumPinnedPartialChange.Agree.Success(threadId, hasAgree xor 1)
            }
                .catch {
                    emit(
                        ForumPinnedPartialChange.Agree.Failure(
                            threadId = threadId,
                            postId = postId,
                            hasAgree = hasAgree,
                            error = it,
                        )
                    )
                }
                .onStart {
                    emit(
                        ForumPinnedPartialChange.Agree.Start(threadId, hasAgree xor 1)
                    )
                }
    }
}

sealed interface ForumPinnedUiIntent : UiIntent {
    data class Load(
        val forumName: String,
        val sortType: Int = -1,
    ) : ForumPinnedUiIntent

    data class Agree(
        val threadId: Long,
        val postId: Long,
        val hasAgree: Int,
    ) : ForumPinnedUiIntent
}

sealed interface ForumPinnedPartialChange : PartialChange<ForumPinnedUiState> {
    sealed class Load : ForumPinnedPartialChange {
        override fun reduce(oldState: ForumPinnedUiState): ForumPinnedUiState =
            when (this) {
                Start -> oldState.copy(isLoading = true, isError = false)
                is Success -> oldState.copy(
                    isLoading = false,
                    isError = false,
                    ruleTitle = ruleTitle,
                    pinnedThreads = pinnedThreads,
                )

                is Failure -> oldState.copy(isLoading = false, isError = true)
            }

        data object Start : Load()

        data class Success(
            val ruleTitle: String?,
            val pinnedThreads: ImmutableList<ImmutableHolder<ThreadInfo>>,
        ) : Load()

        data class Failure(val error: Throwable) : Load()
    }

    sealed class Agree : ForumPinnedPartialChange {
        private fun ImmutableList<ImmutableHolder<ThreadInfo>>.updateAgreeStatus(
            threadId: Long,
            hasAgree: Int,
        ): ImmutableList<ImmutableHolder<ThreadInfo>> = map { holder ->
            if (holder.get { id } == threadId) {
                holder.getImmutable { updateAgreeStatus(hasAgree) }
            } else {
                holder
            }
        }.toImmutableList()

        override fun reduce(oldState: ForumPinnedUiState): ForumPinnedUiState =
            when (this) {
                is Start -> oldState.copy(
                    pinnedThreads = oldState.pinnedThreads.updateAgreeStatus(threadId, hasAgree)
                )

                is Success -> oldState.copy(
                    pinnedThreads = oldState.pinnedThreads.updateAgreeStatus(threadId, hasAgree)
                )

                is Failure -> oldState.copy(
                    pinnedThreads = oldState.pinnedThreads.updateAgreeStatus(
                        threadId,
                        hasAgree,
                    )
                )
            }

        data class Start(
            val threadId: Long,
            val hasAgree: Int,
        ) : Agree()

        data class Success(
            val threadId: Long,
            val hasAgree: Int,
        ) : Agree()

        data class Failure(
            val threadId: Long,
            val postId: Long,
            val hasAgree: Int,
            val error: Throwable,
        ) : Agree()
    }
}

data class ForumPinnedUiState(
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val ruleTitle: String? = null,
    val pinnedThreads: ImmutableList<ImmutableHolder<ThreadInfo>> = persistentListOf(),
) : UiState
