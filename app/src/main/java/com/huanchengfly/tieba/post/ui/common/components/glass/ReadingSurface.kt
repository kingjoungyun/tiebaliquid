package com.huanchengfly.tieba.post.ui.common.components.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.common.theme.glass.AppTokens

/**
 * §30 阅读面：长文列表的一整块内容面（不是每层一张卡）。
 *
 * 每个列表 item 都画同一块面：左右 8dp gutter、白底（深色 = AppTokens.card）、上下连续拼接；
 * 只有第一块切 26dp 顶角、最后一块不切底角，所以视觉上是一整块。非首块顶部画 1px 分隔线，
 * 左侧缩进 16dp。
 *
 * 页面仍是灰色外壳（[AppTokens.groupedBackground]），只有阅读内容是白的。
 * 楼层内边距由各 item 自己给（帖子页 / 楼中楼都是水平 16dp、垂直 12dp）。
 */
@Composable
fun ReadingSurface(
    first: Boolean,
    showDivider: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .then(
                if (first) {
                    Modifier.clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                } else {
                    Modifier
                }
            )
            .background(AppTokens.floorSurface),
    ) {
        if (!first && showDivider) {
            Divider(
                modifier = Modifier.padding(start = 16.dp),
                color = AppTokens.floorSeparator,
                thickness = 1.dp,
            )
        }
        content()
    }
}
