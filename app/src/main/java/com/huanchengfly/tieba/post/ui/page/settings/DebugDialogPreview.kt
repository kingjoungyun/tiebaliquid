package com.huanchengfly.tieba.post.ui.page.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.common.components.glass.GlassDialogTitle
import com.huanchengfly.tieba.post.ui.widgets.compose.ConfirmDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.Dialog
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogNegativeButton
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogPositiveButton
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.picker.ListSinglePicker
import kotlinx.collections.immutable.persistentListOf
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import com.huanchengfly.tieba.post.ui.common.components.glass.ProfileAction
import com.huanchengfly.tieba.post.ui.common.components.glass.ProfileActionPill
import com.huanchengfly.tieba.post.ui.common.components.glass.ProfileHeaderTabs
import com.huanchengfly.tieba.post.ui.common.components.glass.UserProfileCard
import com.huanchengfly.tieba.post.ui.common.components.glass.UserProfileCardSpec
import com.huanchengfly.tieba.post.ui.common.theme.glass.AppTokens
import com.huanchengfly.tieba.post.ui.common.theme.glass.HarmonyTextProvider
import com.huanchengfly.tieba.post.ui.common.theme.glass.LiquidGlassTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.unit.sp

/**
 * **仅 debug 包**的弹窗预览（设置 → 关于组末尾的三行入口）。
 *
 * 为什么需要：列表选择 / 文本输入 / 确认这三类弹窗以前只能靠业务入口才能截到图
 * （要登录态、要收藏过帖子、要关注过吧…），UI 验收时几乎截不到。
 * 这里用**固定假数据**搭三个弹窗，入口由 `SettingsPage` 用 `BuildConfig.DEBUG` 包住，
 * release 包里根本不存在。
 *
 * 调用方只需要准备三个 [DialogState] 并在三行入口的 onClick 里 `show()`。
 */
@Composable
fun DebugDialogPreviewDialogs(
    listDialogState: DialogState,
    promptDialogState: DialogState,
    confirmDialogState: DialogState,
    profileCardDialogState: DialogState,
) {
    // ── 列表选择：4 项，默认选中第 2 项（验证 accent 文字 + 勾、无高亮底）
    var selected by remember { mutableStateOf(1) }
    Dialog(
        dialogState = listDialogState,
        title = { GlassDialogTitle { Text("列表选择预览") } },
        buttons = {
            DialogNegativeButton(text = stringResource(id = R.string.button_cancel))
        },
    ) {
        ListSinglePicker(
            itemTitles = persistentListOf("选项 A", "选项 B（已选中）", "选项 C", "选项 D"),
            itemValues = persistentListOf("a", "b", "c", "d"),
            selectedPosition = selected,
            onItemSelected = { position, _, _, _ -> selected = position },
        )
    }

    // ── 文本输入：标题 + 说明 + 两个文字按钮（输入框截图请用「屏蔽词」真实入口，
    //    真实入口走 GlassPromptDialog，才有 GlassTextField）
    Dialog(
        dialogState = promptDialogState,
        title = { GlassDialogTitle { Text("文本输入预览") } },
        buttons = {
            DialogNegativeButton(text = stringResource(id = R.string.button_cancel))
            DialogPositiveButton(text = stringResource(id = R.string.button_sure_default))
        },
    ) {
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text("固定假数据：这里是一段说明文字，用来检查正文 15sp / 次级色的观感。")
        }
    }

    // ── 个人主页资料卡（固定假数据，含「关注」按钮态）：不走真实用户导航也能验收布局
    Dialog(
        dialogState = profileCardDialogState,
        title = { GlassDialogTitle { Text("资料卡预览") } },
        buttons = {
            DialogNegativeButton(text = stringResource(id = R.string.button_cancel))
        },
    ) {
        // 头像固定 80dp（AvatarSize）：v1.9.2 已定「资料卡头像 = 80dp」，不再做 76/74 变体
        val avatarSize = 80
        var nameEmpty by remember { mutableStateOf(false) }
        // §32 名字长度变体：4 / 10 / 16 / 24 字（验证自动缩字号 + 超长省略）
        var nameLength by remember { mutableStateOf(10) }
        val nameSample = "一二三四五六七八九十"
        val displayName = if (nameEmpty) {
            ""
        } else {
            nameSample.repeat(nameLength / nameSample.length + 1).take(nameLength)
        }
        var action by remember { mutableStateOf(ProfileAction.Follow) }
        var tabIndex by remember { mutableStateOf(0) }
        // 名字长度四档（4/10/16/24 字）+「空」变体（验 name.ifEmpty { nameShow } 兜底）
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 4.dp),
        ) {
            listOf(
                4 to "短名 4",
                10 to "中名 10",
                16 to "长名 16",
                24 to "超长 24",
            ).forEach { (len, label) ->
                Text(
                    text = label,
                    fontSize = 13.sp,
                    color = if (!nameEmpty && nameLength == len) AppTokens.primary else AppTokens.textSecondary,
                    modifier = Modifier
                        .height(28.dp)
                        .pointerInput(len) {
                            detectTapGestures {
                                nameLength = len
                                nameEmpty = false
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
            Text(
                text = "名字 空",
                fontSize = 13.sp,
                color = if (nameEmpty) AppTokens.primary else AppTokens.textSecondary,
                modifier = Modifier
                    .height(28.dp)
                    .pointerInput(Unit) { detectTapGestures { nameEmpty = true } }
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
        // 动作胶囊三态（v1.9.2：胶囊已从卡片挪到 tab 行右侧）
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp),
        ) {
            listOf(
                ProfileAction.Follow to "动作 未关注",
                ProfileAction.Following to "动作 已关注",
                ProfileAction.EditProfile to "动作 编辑资料",
            ).forEach { (a, label) ->
                Text(
                    text = label,
                    fontSize = 13.sp,
                    color = if (action == a) AppTokens.primary else AppTokens.textSecondary,
                    modifier = Modifier
                        // 28dp：debug 开关不该按 48dp 触摸区撑高，否则弹窗放不下卡片 + tab 行
                        .height(28.dp)
                        .pointerInput(a) { detectTapGestures { action = a } }
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
        // 弹窗是独立 Window，拿不到页面的 LiquidGlassTheme：不补这层的话
        // GlasmioTheme.colors 会退回**默认浅色**，深色下就是「白卡 + 白字」。
        LiquidGlassTheme(accent = AppTokens.primary) {
        // 必须补 HarmonyTextProvider：真实主页在 GlassPage 里，M2 Text 用的是鸿蒙字族；
        // 少了这层，预览会用系统兜底 CJK 字体，行盒 1.42em vs 真实页 1.172em —— 量出来的
        // 墨迹位置和真实页完全不是一回事（2026-11-28 踩过）。
        HarmonyTextProvider {
        // 注意：这里**不**模拟页底灰（groupedBackground）。弹窗高度有限，多一层灰底 + 上下留白
        // 会把资料卡压扁（实测卡片少 62px、数据行只剩 1px）。卡片边界请在真实主页看：
        // 真实页 AppScaffold 已经是 groupedBackground（见 UserProfilePage）。
        Column(modifier = Modifier.fillMaxWidth()) {
        UserProfileCard(
            avatarSize = avatarSize.dp,
            // §32 长数据变体：真实数据才暴露的问题——名字 8 字 + 性别、统计 3 位/1.2W/3 位、
            // 简介 40 字（2 行省略）、ID 11 位 + 3 字省份 + 10.1 YEAR。所有数字/标签必须单行。
            spec = UserProfileCardSpec(
                name = displayName,
                // name 为空时卡片应显示这个（name.ifEmpty { nameShow }）
                nameShow = "贴吧用户_GDQCDeM",
                sex = 2,
                id = 23875513846L,
                ipAddress = "黑龙江",
                tbAge = "10.1",
                concernNum = 999,
                fansNum = 12000,
                agreeNum = 956,
                intro = "这是一段很长的简介用来验证两行省略号是否生效以及展开按钮是否只在溢出时出现。再加一句让它超过两行：贴吧资料卡的简介在真机上可能很长，需要折叠并提供展开入口。",
                portraitUrl = "",
                // 预览用本地 drawable，保证能看到真实图片（不是空灰圆）
                portraitRes = com.huanchengfly.tieba.post.R.drawable.ic_launcher_new_round,
            ),
            onCopyIdClick = {},
            onFollowListClick = {},
            modifier = Modifier.fillMaxWidth(),
        )
        // tab 行 + 右侧动作胶囊（真实页的玻璃轨道在弹窗里没有 backdrop host，
        // 这里用 M2 样式画同一套布局：滚动区域 + 胶囊位置/尺寸可验）
        ProfileHeaderTabs(
            labels = persistentListOf("贴子 36", "关注吧 69"),
            selectedIndex = tabIndex,
            onSelected = { tabIndex = it },
            glass = false,
            action = {
                ProfileActionPill(action = action, onClick = {})
            },
            modifier = Modifier.padding(top = 8.dp),
        )
        }
        }
        }
    }

    // ── 确认弹窗：标题 + 一句话 + 正负两个文字按钮
    ConfirmDialog(
        dialogState = confirmDialogState,
        onConfirm = {},
        title = { GlassDialogTitle { Text("确认弹窗预览") } },
    ) {
        Text("固定假数据：这是一个确认类弹窗，只有标题、一句话和两个文字按钮。")
    }
}
