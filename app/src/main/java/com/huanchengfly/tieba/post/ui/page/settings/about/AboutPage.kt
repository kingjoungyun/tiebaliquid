package com.huanchengfly.tieba.post.ui.page.settings.about

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.AlertDialog
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.huanchengfly.tieba.post.BuildConfig
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.ui.common.prefs.PrefsLargeTitle
import com.huanchengfly.tieba.post.ui.common.prefs.PrefsScreen
import com.huanchengfly.tieba.post.ui.common.prefs.widgets.TextPref
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.utils.UpdateChecker
import com.huanchengfly.tieba.post.utils.appPreferences
import com.huanchengfly.tieba.post.utils.launchUrl
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * 关于页（设置页风格）：在此致谢卡片 + 当前版本卡片。
 *
 * - 项目行：整行可点 → [launchUrl] 打开对应 GitHub（Custom Tabs / 外部浏览器）；
 * - 字体行：不可点、也不画 chevron（仅署名，无跳转）；
 * - 当前版本行：点一次检查更新（逻辑与设置页原「检查更新」行相同），
 *   有新版弹对话框、否则 snackbar「已是最新」；
 * - 设置页原来的「检查更新」行已删除，避免两个入口。
 */
@OptIn(ExperimentalMaterialApi::class)
@Destination
@Composable
fun AboutPage(
    navigator: DestinationsNavigator,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var checkingUpdate by remember { mutableStateOf(false) }
    var latestRelease by remember { mutableStateOf<UpdateChecker.Release?>(null) }
    // PrefsScope 的 content lambda 不是 @Composable，标题字符串要先取出来
    val groupThanks = stringResource(id = R.string.about_group_thanks)
    val versionTitle = stringResource(id = R.string.about_current_version)

    fun checkUpdate() {
        if (checkingUpdate) return
        checkingUpdate = true
        coroutineScope.launch {
            val result = withContext(Dispatchers.IO) {
                UpdateChecker.fetchLatest()
            }
            checkingUpdate = false
            result
                .onSuccess { release ->
                    if (UpdateChecker.isNewer(release.version)) {
                        latestRelease = release
                    } else {
                        snackbarHostState.showSnackbar(
                            context.getString(
                                R.string.toast_already_latest,
                                UpdateChecker.currentVersion(),
                            )
                        )
                    }
                }
                .onFailure {
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.toast_check_update_failed)
                    )
                }
        }
    }

    ProvideNavigator(navigator = navigator) {
        PrefsScreen(
            dataStore = context.dataStore,
            snackbarHostState = snackbarHostState,
            modifier = Modifier.fillMaxSize(),
            onBack = { navigator.navigateUp() },
            title = stringResource(id = R.string.title_about),
            header = { PrefsLargeTitle(text = stringResource(id = R.string.title_about)) },
        ) {
            prefsGroup(title = groupThanks) {
                prefsItem {
                    TextPref(
                        title = stringResource(id = R.string.about_project_tieba_lite),
                        onClick = {
                            launchUrl(context, navigator, "https://github.com/zzc10086/TiebaLite")
                        },
                    )
                }
                prefsItem {
                    TextPref(
                        title = stringResource(id = R.string.about_project_flux_tie),
                        onClick = {
                            launchUrl(context, navigator, "https://github.com/makise2060/FluxTie")
                        },
                    )
                }
                prefsItem {
                    TextPref(
                        title = stringResource(id = R.string.about_project_glasmi_o),
                        onClick = {
                            launchUrl(context, navigator, "https://github.com/NEORUAA/Glasmio")
                        },
                    )
                }
                prefsItem {
                    TextPref(
                        title = stringResource(id = R.string.about_project_phosphor_icons),
                        onClick = {
                            launchUrl(context, navigator, "https://github.com/phosphor-icons/core")
                        },
                    )
                }
                prefsItem {
                    // 字体只署名、不跳转：不可点 + 不画 chevron，但字色保持正常
                    TextPref(
                        title = stringResource(id = R.string.about_font_harmony_sans),
                        enabled = true,
                        darkenOnDisable = false,
                        showChevron = false,
                    )
                }
            }
            // 当前版本：独立卡片（无组标题），点击 = 检查更新
            prefsItem {
                Box(
                    modifier = Modifier.onVersionLongPress {
                        // 隐藏入口（不写任何 UI 提示）：长按 1.5s 切换实验性功能；
                        // 与点击「检查更新」不冲突——长按后消费抬手，行自身的 onClick 不会触发。
                        val enable = !context.appPreferences.showExperimentalFeatures
                        context.appPreferences.showExperimentalFeatures = enable
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                context.getString(
                                    if (enable) {
                                        R.string.about_experimental_on
                                    } else {
                                        R.string.about_experimental_off
                                    }
                                )
                            )
                        }
                    }
                ) {
                    TextPref(
                        title = versionTitle,
                        trailingValue = BuildConfig.VERSION_NAME,
                        enabled = !checkingUpdate,
                        onClick = { checkUpdate() },
                    )
                }
            }
        }

        // 有新版：弹玻璃风格对话框（显示版本号，「前往下载」打开发布页）
        latestRelease?.let { release ->
            AlertDialog(
                onDismissRequest = { latestRelease = null },
                title = { Text(text = stringResource(id = R.string.title_update_available)) },
                text = {
                    Text(
                        text = stringResource(
                            id = R.string.summary_update_available,
                            release.version,
                            UpdateChecker.currentVersion(),
                        )
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            latestRelease = null
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(release.htmlUrl))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        }
                    ) {
                        Text(text = stringResource(id = R.string.btn_update_now))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { latestRelease = null }) {
                        Text(text = stringResource(id = R.string.button_cancel))
                    }
                },
            )
        }
    }
}

/**
 * 长按 1.5s 的回调（只给「当前版本」行的隐藏入口用）。
 *
 * 为什么不用 `combinedClickable`：行内部由 GlasmioPreferenceEntry 自带 clickable，
 * 外层再挂 clickable 会被它吃掉（见 PrefsListItem 的注释）。这里在 Initial pass 观察手势：
 * - 1.5s 内抬手 → 不处理，行自己的 onClick（检查更新）照常触发；
 * - 超时 → 触发 [onLongPress]，然后把随后的抬手 consume 掉，避免行再触发一次 onClick；
 * - 滚动等 cancel 不会误触发（只有超时才走长按分支）。
 */
private fun Modifier.onVersionLongPress(onLongPress: () -> Unit): Modifier = pointerInput(onLongPress) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        var released = false
        withTimeoutOrNull(1_500L) {
            waitForUpOrCancellation(pass = PointerEventPass.Initial)
            released = true
        }
        if (!released) {
            onLongPress()
            // 消费之后的抬手，防止行的 onClick 也触发
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) {
                    change.consume()
                    break
                }
                if (change.isConsumed) break
            }
        }
    }
}
