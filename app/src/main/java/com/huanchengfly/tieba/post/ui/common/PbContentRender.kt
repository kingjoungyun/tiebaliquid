package com.huanchengfly.tieba.post.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.panpf.sketch.compose.AsyncImage
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.BaseComposeActivity.Companion.LocalWindowSizeClass
import com.huanchengfly.tieba.post.models.PhotoViewData
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.WindowWidthSizeClass
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.UserProfilePageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.WebViewPageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.EmoticonText
import com.huanchengfly.tieba.post.ui.widgets.compose.NetworkImage
import com.huanchengfly.tieba.post.ui.widgets.compose.VoicePlayer
import com.huanchengfly.tieba.post.utils.EmoticonUtil.emoticonString
import com.huanchengfly.tieba.post.utils.appPreferences
import com.huanchengfly.tieba.post.utils.launchUrl
import com.huanchengfly.tieba.post.ui.common.theme.glass.AppTokens
import com.huanchengfly.tieba.post.ui.common.theme.glass.HarmonyFontFamily
import com.huanchengfly.tieba.post.ui.common.theme.glass.LocalHarmonyTextActive

/**
 * 帖子页专用的图片圆角覆盖（B 阶段楼层视觉：主楼/楼层图片 12dp）。
 * 默认 null，其它页面仍沿用用户设置的 `appPreferences.radius`。
 */
val LocalThreadImageRadius = compositionLocalOf<Dp?> { null }

/**
 * 帖子页首屏转场期间先不发起图片请求，等转场结束再置 true。
 * 默认 true，其它页面行为不变。
 */
val LocalThreadImagesEnabled = compositionLocalOf { true }

@Stable
interface PbContentRender {
    @Composable
    fun Render()

    fun toAnnotationString(): AnnotatedString {
        return buildAnnotatedString {}
    }
}

@Stable
data class TextContentRender(
    val text: AnnotatedString
) : PbContentRender {
    constructor(text: String) : this(AnnotatedString(text))

    override fun toString(): String {
        return text.toString()
    }

    @Composable
    override fun Render() {
        // §31 阅读面：帖子页 / 楼中楼通过 LocalReadingTextStyle 指定 16sp/25sp；
        // 其它页面（首页 / 吧页卡片）保持 v1.10.0 的 15sp + body1 字族，不受影响。
        val readingStyle = LocalReadingTextStyle.current
        // 富文本正文：字号 / 行高仍用 M2 的 body1（15sp + 它的行高），**字体族改用鸿蒙**。
        //
        // 为什么不能直接读 LocalTextStyle：楼层/正文外面套着
        // `ProvideTextStyle(MaterialTheme.typography.body1)`（见 ThreadPage 的楼层行），
        // 那一步把注入进 LocalTextStyle 的鸿蒙字族**重置掉了**，所以这里改用
        // `LocalHarmonyTextActive`（由 HarmonyTextProvider 置真）判断「本页是不是玻璃页」。
        // LEGACY 分支没有 Provider → 保持原来的系统字体，观感不变。
        val bodyStyle = MaterialTheme.typography.body1
        val family = if (LocalHarmonyTextActive.current) {
            HarmonyFontFamily
        } else {
            bodyStyle.fontFamily
        }
        PbContentText(
            text = text,
            fontSize = readingStyle?.fontSize ?: 15.sp,
            style = (readingStyle ?: bodyStyle).copy(fontFamily = family),
            // 阅读面显式把 25sp 行高传进去：EmoticonText 用它算行高（不传会被字体自然行高覆盖）
            lineHeight = readingStyle?.lineHeight ?: TextUnit.Unspecified,
            // 阅读面按 style 的 lineHeight 精确排版（25sp）；旧页面保留 0.8sp 的视觉行距
            lineSpacing = if (readingStyle == null) 0.8.sp else 0.sp,
        )
    }

    override fun toAnnotationString(): AnnotatedString {
        return text
    }

    operator fun plus(text: String): TextContentRender {
        return TextContentRender(this.text + AnnotatedString(text))
    }

    operator fun plus(text: AnnotatedString): TextContentRender {
        return TextContentRender(this.text + text)
    }

    companion object {
        fun MutableList<PbContentRender>.appendText(
            text: String
        ) {
            val lastRender = lastOrNull()
            if (lastRender is TextContentRender) {
                removeAt(lastIndex)
                add(lastRender + text)
            } else
                add(TextContentRender(text))
        }

        fun MutableList<PbContentRender>.appendText(
            text: AnnotatedString
        ) {
            val lastRender = lastOrNull()
            if (lastRender is TextContentRender) {
                removeAt(lastIndex)
                add(lastRender + text)
            } else
                add(TextContentRender(text))
        }
    }
}

@Stable
data class PicContentRender(
    val picUrl: String,
    val originUrl: String,
    val showOriginBtn: Boolean,
    val originSize: Int,
    val width: Int,
    val height: Int,
    val picId: String,
    val photoViewData: PhotoViewData? = null,
) : PbContentRender {
    @Composable
    override fun Render() {
        val widthFraction =
            if (LocalWindowSizeClass.current.widthSizeClass == WindowWidthSizeClass.Compact) 1f else 0.5f
        val context = LocalContext.current
        val radius = LocalThreadImageRadius.current ?: context.appPreferences.radius.dp

        if (LocalThreadImagesEnabled.current) {
            NetworkImage(
                imageUri = picUrl,
                contentDescription = stringResource(id = R.string.desc_image),
                modifier = Modifier
                    .focusable()
                    .clip(RoundedCornerShape(radius))
                    .fillMaxWidth(widthFraction)
                    .aspectRatio(width * 1f / height),
                photoViewData = photoViewData,
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .focusable()
                    .clip(RoundedCornerShape(radius))
                    .fillMaxWidth(widthFraction)
                    .aspectRatio(width * 1f / height)
                    .background(AppTokens.chip)
            )
        }
    }

    @Composable
    fun FullWidthRender() {
        val context = LocalContext.current
        val radius = LocalThreadImageRadius.current ?: context.appPreferences.radius.dp
        val aspectRatio = if (width > 0 && height > 0) width * 1f / height else 1f
        if (LocalThreadImagesEnabled.current) {
            NetworkImage(
                imageUri = picUrl,
                contentDescription = stringResource(id = R.string.desc_image),
                modifier = Modifier
                    .focusable()
                    .clip(RoundedCornerShape(radius))
                    .fillMaxWidth()
                    .aspectRatio(aspectRatio),
                photoViewData = photoViewData,
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .focusable()
                    .clip(RoundedCornerShape(radius))
                    .fillMaxWidth()
                    .aspectRatio(aspectRatio)
                    .background(AppTokens.chip)
            )
        }
    }

    override fun toString(): String {
        return "[图片]"
    }
}

@Stable
data class VoiceContentRender(
    val voiceMd5: String,
    val duration: Int
) : PbContentRender {
    @Composable
    override fun Render() {
        val voiceUrl = remember(voiceMd5) {
            "https://tiebac.baidu.com/c/p/voice?voice_md5=$voiceMd5&play_from=pb_voice_play"
        }
        VoicePlayer(url = voiceUrl, duration = duration)
    }

    override fun toString(): String {
        return "[语音]"
    }
}

@Stable
data class VideoContentRender(
    val videoUrl: String,
    val picUrl: String,
    val webUrl: String,
    val width: Int,
    val height: Int
) : PbContentRender {
    @Composable
    override fun Render() {
        val widthFraction =
            if (LocalWindowSizeClass.current.widthSizeClass == WindowWidthSizeClass.Compact) 1f else 0.5f
        val context = LocalContext.current
        val navigator = LocalNavigator.current

        if (picUrl.isNotBlank()) {
            val picModifier = Modifier
                .clip(RoundedCornerShape(context.appPreferences.radius.dp))
                .fillMaxWidth(widthFraction)
                .aspectRatio(width * 1f / height)

            if (videoUrl.isNotBlank()) {
                Box(
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                ) {
                    com.huanchengfly.tieba.post.ui.widgets.compose.VideoPlayer(
                        videoUrl = videoUrl,
                        thumbnailUrl = picUrl,
                        modifier = picModifier
                    )
                }
            } else {
                AsyncImage(
                    imageUri = picUrl,
                    contentDescription = stringResource(id = R.string.desc_video),
                    modifier = picModifier
                        .clickable {
                            navigator.navigate(
                                WebViewPageDestination(webUrl)
                            )
                        },
                    contentScale = ContentScale.Crop
                )
            }
        }
    }

    override fun toString(): String {
        return "[视频]"
    }
}

@Composable
fun PbContentText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    lineSpacing: TextUnit = 0.sp,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    emoticonSize: Float = 0.9f,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = LocalTextStyle.current,
) {
    PbContentText(
        text = text.emoticonString,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        lineSpacing = lineSpacing,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        emoticonSize = emoticonSize,
        inlineContent = emptyMap(),
        onTextLayout = onTextLayout,
        style = style
    )
}

@Composable
fun PicWaterfallContentRender(
    images: List<PicContentRender>,
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = 8.dp,
    verticalSpacing: Dp = 8.dp,
) {
    if (images.isEmpty()) return

    val columns = when (LocalWindowSizeClass.current.widthSizeClass) {
        WindowWidthSizeClass.Compact -> 1
        WindowWidthSizeClass.Medium -> 2
        WindowWidthSizeClass.Expanded -> 3
        else -> 1
    }

    val columnGroups = remember(images, columns) {
        assignToColumns(images, columns)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(horizontalSpacing)
    ) {
        columnGroups.forEach { columnImages ->
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(verticalSpacing)
            ) {
                columnImages.forEach { image ->
                    image.FullWidthRender()
                }
            }
        }
    }
}

private fun assignToColumns(
    images: List<PicContentRender>,
    columns: Int,
): List<List<PicContentRender>> {
    if (columns <= 1) return listOf(images)
    val ratios = FloatArray(columns) { 0f }
    val result = MutableList(columns) { mutableListOf<PicContentRender>() }
    for (image in images) {
        val ratio = if (image.width > 0) image.height.toFloat() / image.width else 1f
        val idx = ratios.indices.minByOrNull { ratios[it] }!!
        result[idx].add(image)
        ratios[idx] += ratio
    }
    return result
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun PbContentText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    lineSpacing: TextUnit = 0.sp,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    emoticonSize: Float = 0.9f,
    inlineContent: Map<String, InlineTextContent> = emptyMap(),
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = LocalTextStyle.current,
) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current

    val layoutResult = remember { mutableStateOf<TextLayoutResult?>(null) }
    EmoticonText(
        text = text,
        modifier = modifier.pointerInput(Unit) {
            awaitEachGesture {
                val change = awaitFirstDown()
                val annotation =
                    layoutResult.value?.getOffsetForPosition(change.position)?.let { offset ->
                        text.getStringAnnotations(start = offset, end = offset)
                            .firstOrNull { it.tag == "url" || it.tag == "user" }
                    }
                if (annotation != null) {
                    if (change.pressed != change.previousPressed) change.consume()
                    val up =
                        waitForUpOrCancellation()?.also { if (it.pressed != it.previousPressed) it.consume() }
                    if (up != null) {
                        when (annotation.tag) {
                            "url" -> {
                                val url = annotation.item
                                launchUrl(context, navigator, url)
                            }

                            "user" -> {
                                val uid = annotation.item.toLong()
                                navigator.navigate(UserProfilePageDestination(uid))
                            }
                        }
                    }
                }
            }
        },
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        lineSpacing = lineSpacing,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        emoticonSize = emoticonSize,
        inlineContent = inlineContent,
        onTextLayout = {
            layoutResult.value = it
            onTextLayout(it)
        },
        style = style
    )
}