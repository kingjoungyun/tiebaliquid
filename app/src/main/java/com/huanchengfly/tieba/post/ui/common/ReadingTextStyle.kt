package com.huanchengfly.tieba.post.ui.common

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.text.TextStyle

/**
 * §31 阅读面正文样式（帖子页 / 楼中楼）。
 *
 * null = 旧行为：`TextContentRender` 固定 15sp + body1 字族（首页 / 吧页卡片继续用这套）。
 * 阅读面 provide `body1.copy(fontSize = 16.sp, lineHeight = 25.sp)`，让正文走 16/25。
 */
val LocalReadingTextStyle = compositionLocalOf<TextStyle?> { null }
