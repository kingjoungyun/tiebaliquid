package com.huanchengfly.tieba.post.ui.common.theme.compose

import androidx.compose.material.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.common.theme.glass.HarmonyFontFamily

internal val DefaultTextStyle = TextStyle.Default.copy()

/**
 * 换字体：只改 `fontFamily`，`fontSize` / `lineHeight` / `letterSpacing` / `fontWeight` 一律不动。
 *
 * 为什么需要：M2 的 [Typography] 有 13 个档位，这里原来只写了 `body1` / `subtitle1` / `button`，
 * 其余（`caption` / `body2` / `h6` …）都落回 M2 默认值 → `FontFamily.Default` → 系统 Noto。
 * 结果就是同一屏两种字体：正文（`PbContentRender`，走 [HarmonyTextProvider] 注入的 M2
 * `LocalTextStyle`）是鸿蒙，而楼层元信息（`MaterialTheme.typography.caption`）是 Noto。
 *
 * 这里把 13 个档位全部换成鸿蒙字族，尺寸/行高保持 M2 原值 —— 换字体可能改变换行，
 * 但**不允许**顺手改字号来「调回去」（会让所有排版偏离规范）。
 */
private fun TextStyle.harmony(): TextStyle = copy(fontFamily = HarmonyFontFamily)

private val BaseTypography = Typography(
    body1 = DefaultTextStyle.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp
    ),
    subtitle1 = DefaultTextStyle.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        letterSpacing = 0.15.sp
    ),
    button = DefaultTextStyle.copy(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        letterSpacing = 0.15.sp
    )
)

// Set of Material typography styles to start with
val Typography = BaseTypography.copy(
    h1 = BaseTypography.h1.harmony(),
    h2 = BaseTypography.h2.harmony(),
    h3 = BaseTypography.h3.harmony(),
    h4 = BaseTypography.h4.harmony(),
    h5 = BaseTypography.h5.harmony(),
    h6 = BaseTypography.h6.harmony(),
    subtitle1 = BaseTypography.subtitle1.harmony(),
    subtitle2 = BaseTypography.subtitle2.harmony(),
    body1 = BaseTypography.body1.harmony(),
    body2 = BaseTypography.body2.harmony(),
    button = BaseTypography.button.harmony(),
    caption = BaseTypography.caption.harmony(),
    overline = BaseTypography.overline.harmony(),
)
