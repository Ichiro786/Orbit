package com.wangzan101.mika.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wangzan101.mika.ui.theme.MikaColors
import com.wangzan101.mika.ui.theme.MikaShapes
import com.wangzan101.mika.ui.theme.MikaSize
import com.wangzan101.mika.ui.theme.MikaTheme
import com.wangzan101.mika.ui.theme.MikaType
import com.wangzan101.mika.ui.theme.LocalSkinBackdrop
import com.wangzan101.mika.ui.theme.SkinBackdrop
import com.wangzan101.mika.ui.theme.rememberSkinBackdrop
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import com.wangzan101.mika.ui.theme.MikaSpace

/**
 * 页面底:干净的近白(深色下近黑),不加渐变。
 * 设了背景图片时铺满图片、再盖一层同色遮罩(见 [SkinBackdrop]),卡片和文字照旧。
 */
@Composable
fun PageBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val backdrop = rememberSkinBackdrop()
    // 有没有图都是同一个结构:图是异步读的,换结构会让里面的页面整个重建、丢掉状态
    Box(
        modifier.fillMaxSize().background(MikaTheme.colors.bg).then(
            if (backdrop == null) Modifier else Modifier
                .onGloballyPositioned { backdrop.pageOrigin = it.positionInRoot(); backdrop.pageSize = it.size }
                .drawBehind { backdrop.draw(this, backdrop.pageOrigin) },
        ),
    ) {
        CompositionLocalProvider(LocalSkinBackdrop provides backdrop) { content() }
    }
}

/**
 * 页面底色:顶栏、输入栏底下的渐隐这些要挡住滚动内容的地方用它。
 * 有背景图片且 [color] 就是页面底色时,照着同一位置画一块页面背景,和页面底连成一片;
 * [fade] 是从透明到页面底色的渐变,有背景图片时当作透明度的遮罩用。
 */
fun Modifier.pageBackground(color: Color, fade: Brush? = null): Modifier = composed {
    val backdrop = LocalSkinBackdrop.current
    if (backdrop == null || color != MikaTheme.colors.bg) return@composed if (fade != null) background(fade) else background(color)
    var origin by remember { mutableStateOf(Offset.Zero) }
    val placed = onGloballyPositioned { origin = it.positionInRoot() }
    if (fade == null) {
        placed.drawBehind { backdrop.draw(this, origin) }
    } else {
        // 先画背景,再按渐变的透明度裁掉:上面透明、下面实
        placed.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawBehind {
                backdrop.draw(this, origin)
                drawRect(fade, blendMode = BlendMode.DstIn)
            }
    }
}

/** 卡片的底:白底 + 黑 5% 描边 + 极淡阴影;深色下只有描边。 */
fun Modifier.cardSurface(colors: MikaColors, shape: Shape = MikaShapes.Card): Modifier =
    (if (colors.cardShadow.alpha > 0f) {
        shadow(6.dp, shape, clip = false, ambientColor = colors.cardShadow.copy(alpha = 0.45f), spotColor = colors.cardShadow.copy(alpha = 0.16f))
    } else this)
        .background(colors.surface, shape)
        .border(0.5.dp, colors.edge, shape)

/** 悬浮元素的阴影(输入栏、浮在内容上的按钮)。 */
fun Modifier.floatShadow(colors: MikaColors, shape: Shape): Modifier =
    shadow(14.dp, shape, clip = false, ambientColor = colors.floatShadow.copy(alpha = 0.3f), spotColor = colors.floatShadow.copy(alpha = 0.35f))

/** 一张卡片,内容裁在圆角里(行的按压效果不出角)。 */
@Composable
fun MikaCard(modifier: Modifier = Modifier, shape: Shape = MikaShapes.Card, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().cardSurface(MikaTheme.colors, shape).clip(shape), content = content)
}

/**
 * 分组卡片:一组 [ListRow]。下面自带 12dp 间距,和下一组的 [GroupLabel](上 8)合起来是分组之间的 20。
 * 行与行的分隔线由行自己画,从文字处开始。
 */
@Composable
fun GroupCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    MikaCard(modifier.padding(bottom = MikaSpace.S12), content = content)
}

/** 状态卡:左边圆形图标,右边标题和说明。用于页面顶上的总状态。 */
@Composable
fun StateCard(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    tone: TileTone = TileTone.Neutral,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val c = MikaTheme.colors
    MikaCard(modifier.padding(bottom = MikaSpace.S12)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = MikaSpace.S16, vertical = MikaSpace.S16),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MikaSpace.S12),
        ) {
            val (bg, fg) = tone.colors(c)
            Box(Modifier.size(36.dp).background(bg, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, Modifier.size(20.dp), tint = fg)
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MikaType.BodyStrong, color = c.ink)
                if (!subtitle.isNullOrEmpty()) Text(subtitle, style = MikaType.Caption, color = c.ink3)
            }
            trailing()
        }
    }
}

// ---------- 悬浮玻璃 ----------

/** Android 12 and later support in-app RenderEffect blur. */
val GlassBlurSupported: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/** 玻璃后面那层内容的画面:内容用 [glassSource] 画进来,[GlassBar] 取它模糊后垫在自己底下。 */
@Stable
class GlassBackdrop internal constructor(internal val layer: GraphicsLayer) {
    internal var origin by mutableStateOf(Offset.Zero)
}

/** Unsupported devices return null and use a translucent surface. */
@Composable
fun rememberGlassBackdrop(): GlassBackdrop? {
    if (!GlassBlurSupported) return null
    val layer = rememberGraphicsLayer()
    return remember(layer) { GlassBackdrop(layer) }
}

/** 把这块内容记成玻璃的背景。玻璃本身不能在这块内容里面。 */
fun Modifier.glassSource(backdrop: GlassBackdrop?): Modifier =
    if (backdrop == null) this
    else onGloballyPositioned { backdrop.origin = it.positionInRoot() }
        .drawWithContent {
            backdrop.layer.record { this@drawWithContent.drawContent() }
            drawLayer(backdrop.layer)
        }

private val GlassBlur = BlurEffect(30f, 30f, TileMode.Clamp)
/** Heavier frost for small floating menus: more blur so text behind never reads through. */
private val SmokeBlur = BlurEffect(44f, 44f, TileMode.Clamp)
/** Frosted bars (nav and composer): heavy enough that what scrolls behind turns to soft colour. */
private val FrostBlur = BlurEffect(48f, 48f, TileMode.Clamp)

/**
 * 玻璃输入栏的外壳:半透明底 + 背景模糊 + 悬浮阴影,高至少 52。
 * [backdrop] is null when blur is unavailable; a translucent surface remains.
 * [tint] overrides the glass fill opacity (lower shows more of the live blur).
 */
@Composable
fun GlassBar(
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop? = null,
    shape: Shape = MikaShapes.Pill,
    tint: Float? = null,
    frosted: Boolean = false,
    /** Frosted only: in dark mode, the darker smoke of the tab bar, a step below the composer. */
    deep: Boolean = false,
    contentPadding: Dp = MikaSpace.S8,
    content: @Composable RowScope.() -> Unit,
) {
    val c = MikaTheme.colors
    val surface = if (frosted) frostSurface(c, backdrop, shape, deep) else
        Modifier.background(glassFill(c, backdrop, tint)).border(0.5.dp, c.glassEdge, shape)
    GlassShell(modifier, backdrop, shape, if (frosted && backdrop != null) FrostBlur else GlassBlur) {
        Row(
            Modifier.fillMaxWidth().then(surface)
                .heightIn(min = MikaSize.Composer).padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MikaSpace.S4),
            content = content,
        )
    }
}

/**
 * Smoked glass panel for floating menus (the composer's attach menu): darker tint,
 * stronger live blur and a top-lit hairline. Falls back to a near-opaque surface
 * when [backdrop] is null.
 */
@Composable
fun SmokedGlassPanel(
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop? = null,
    shape: Shape = MikaShapes.Card,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = MikaTheme.colors
    val smoke = if (c.isDark) Color(0xFF151618) else Color(0xFFF4F3F1)
    val fill = if (backdrop != null) smoke.copy(alpha = if (c.isDark) 0.62f else 0.66f) else smoke.copy(alpha = 0.97f)
    val rim = Brush.verticalGradient(
        listOf(Color.White.copy(alpha = if (c.isDark) 0.16f else 0.7f), Color.White.copy(alpha = if (c.isDark) 0.04f else 0.25f)),
    )
    GlassShell(modifier, backdrop, shape, SmokeBlur) {
        Column(
            Modifier.background(fill).border(0.75.dp, rim, shape).padding(vertical = MikaSpace.S8),
            content = content,
        )
    }
}

/**
 * A small round frosted surface for a button that floats over content (jump to latest): the same frost
 * and float shadow as the bars, sized by [modifier]. Falls back to a solid surface when [backdrop] is null.
 */
@Composable
fun FrostedDisc(modifier: Modifier = Modifier, backdrop: GlassBackdrop? = null, content: @Composable BoxScope.() -> Unit) {
    val c = MikaTheme.colors
    GlassShell(modifier, backdrop, CircleShape, if (backdrop != null) FrostBlur else GlassBlur) {
        Box(Modifier.matchParentSize().then(frostSurface(c, backdrop, CircleShape)))
        content()
    }
}

/**
 * Frosted glass for the floating bars. In dark mode it is a dark smoke close to the page, flat and with one faint
 * even hairline, so the composer and the tab bar read as dark capsules floating over the page rather than lit
 * grey slabs ([deep] is the tab bar, one step darker than the composer). Light mode keeps a milky veil with a
 * top-lit rim. Without blur both fall back to a solid surface.
 */
private fun frostSurface(c: MikaColors, backdrop: GlassBackdrop?, shape: Shape, deep: Boolean = false): Modifier {
    if (c.isDark) {
        val smoke = if (deep) DeepSmoke else BarSmoke
        val fill = smoke.copy(alpha = if (backdrop != null) 0.9f else 0.97f)
        val edge = Color.White.copy(alpha = if (deep) 0.11f else 0.09f)
        return Modifier.background(fill).border(1.dp, edge, shape)
    }
    val rim = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.95f), Color.Black.copy(alpha = 0.06f)))
    val fill = if (backdrop == null) Modifier.background(c.surface.copy(alpha = 0.96f))
    else Modifier.background(Color.White.copy(alpha = 0.58f))
    return fill.border(0.75.dp, rim, shape)
}

/** The composer's dark smoke and the tab bar's, one step darker; both sit just above the black page. */
private val BarSmoke = Color(0xFF201F1E)
private val DeepSmoke = Color(0xFF151515)

private fun glassFill(c: MikaColors, backdrop: GlassBackdrop?, tint: Float?): Color =
    if (backdrop != null) c.glass.copy(alpha = tint ?: if (c.isDark) 0.78f else 0.72f)
    else c.surface.copy(alpha = 0.94f)

/** Shared glass plumbing: float shadow, clip, and the blurred copy of [backdrop] behind the content. */
@Composable
private fun GlassShell(
    modifier: Modifier,
    backdrop: GlassBackdrop?,
    shape: Shape,
    blur: BlurEffect,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = MikaTheme.colors
    var origin by remember { mutableStateOf(Offset.Zero) }
    Box(
        modifier.floatShadow(c, shape).clip(shape)
            .then(if (backdrop != null) Modifier.onGloballyPositioned { origin = it.positionInRoot() } else Modifier),
    ) {
        if (backdrop != null) {
            Box(
                Modifier.matchParentSize()
                    .graphicsLayer { renderEffect = blur; clip = true }
                    .drawBehind {
                        val d = backdrop.origin - origin
                        translate(d.x, d.y) { drawLayer(backdrop.layer) }
                    },
            )
        }
        content()
    }
}

/**
 * Soft glass behind a floating header: the content scrolling underneath is blurred and dimmed, strongest at the
 * top (status bar) and fading out at the bottom edge, so there is no solid band and no hard line.
 * Without blur support it is a plain dim gradient.
 */
@Composable
fun FadingGlassScrim(modifier: Modifier, backdrop: GlassBackdrop?) {
    val c = MikaTheme.colors
    var origin by remember { mutableStateOf(Offset.Zero) }
    val mask = remember { Brush.verticalGradient(0f to Color.Black, 0.55f to Color.Black.copy(alpha = 0.9f), 1f to Color.Transparent) }
    Box(
        modifier
            .then(if (backdrop != null) Modifier.onGloballyPositioned { origin = it.positionInRoot() } else Modifier)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(mask, blendMode = BlendMode.DstIn)
            },
    ) {
        if (backdrop != null) {
            Box(
                Modifier.matchParentSize()
                    .graphicsLayer { renderEffect = FrostBlur; clip = true }
                    .drawBehind {
                        val d = backdrop.origin - origin
                        translate(d.x, d.y) { drawLayer(backdrop.layer) }
                    },
            )
        }
        Box(Modifier.matchParentSize().background(c.bg.copy(alpha = if (backdrop != null) 0.55f else 0.9f)))
    }
}

/**
 * 一小块悬浮磨砂玻璃:白 72% + 背景模糊 + 细描边 + 悬浮阴影,尺寸随内容(顶栏的菜单/标题/新建按钮用)。
 * [backdrop] 为 null(不支持模糊、或后面没有内容)时用不透明底。
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop? = null,
    shape: Shape = MikaShapes.Pill,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = MikaTheme.colors
    var origin by remember { mutableStateOf(Offset.Zero) }
    Box(
        modifier.floatShadow(c, shape).clip(shape)
            .then(if (backdrop != null) Modifier.onGloballyPositioned { origin = it.positionInRoot() } else Modifier),
    ) {
        if (backdrop != null) {
            Box(
                Modifier.matchParentSize().graphicsLayer { renderEffect = GlassBlur; clip = true }
                    .drawBehind {
                        val d = backdrop.origin - origin
                        translate(d.x, d.y) { drawLayer(backdrop.layer) }
                    },
            )
        }
        Box(
            Modifier.background(if (backdrop != null) c.glass else c.surface)
                .border(0.5.dp, c.glassEdge, shape),
            content = content,
        )
    }
}
