package com.wangzan101.mika.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.compositeOver
import com.wangzan101.mika.settings.ThemeAccent

/**
 * 界面用到的全部颜色。页面一律从 [MikaTheme.colors] 取,不写死色值。
 * 实色只用在强调(主按钮、选中、开关、用户消息)和状态(成功、需要你、出错);图标块一律中性。
 */
@Immutable
class MikaColors(
    /** 页面背景。 */
    val bg: Color,
    /** 卡片、分组。 */
    val surface: Color,
    /** 浅填充:次按钮、分段控件底、代码块底。 */
    val fill: Color,
    /** 文字三级:正文、次要、辅助。 */
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    /** 正文与辅助之间:比正文淡一点点的字(插话收成小字后用它)。 */
    val inkSoft: Color,
    /** 分隔线。 */
    val hair: Color,
    /** 卡片描边。 */
    val edge: Color,
    val accent: Color,
    val accentSoft: Color,
    /** 强调色上的文字和图标。 */
    val onAccent: Color,
    val ok: Color,
    val okSoft: Color,
    /** 「需要你」:[warn] 用于文字,[warnSolid] 用于圆点、描边。 */
    val warn: Color,
    val warnSolid: Color,
    val warnSoft: Color,
    val bad: Color,
    val badSoft: Color,
    /** 图标块的底。 */
    val neutralSoft: Color,
    /** Mika 回答的底:比页面背景深一点点的灰,和用户的蓝色气泡区分开。 */
    val answer: Color,
    /** 灰色胶囊、关着的开关。 */
    val greySoft: Color,
    /** 悬浮玻璃(输入栏、浮在内容上的按钮)的底和描边。 */
    val glass: Color,
    val glassEdge: Color,
    /** 卡片阴影;深色下卡片只靠描边,为透明。 */
    val cardShadow: Color,
    /** 悬浮元素的阴影。 */
    val floatShadow: Color,
    /** 开关的圆钮。 */
    val thumb: Color,
    /**
     * 图表里分类的颜色(例如每家服务商一种),按固定的先后取;超出的归到 [seriesOther]。
     * 只给图形上色,文字一律用 ink 三级。
     */
    val series: List<Color>,
    val seriesOther: Color,
    /** 图表的网格线。 */
    val grid: Color,
    val isDark: Boolean,
) {
    /** 换一种强调色,其余不变;淡底的透明度和原来一样(浅色 10%、深色 16%)。 */
    fun withAccent(accent: Color, onAccent: Color) = MikaColors(
        bg = bg, surface = surface, fill = fill, ink = ink, ink2 = ink2, ink3 = ink3, inkSoft = inkSoft, hair = hair, edge = edge,
        accent = accent, accentSoft = accent.copy(alpha = if (isDark) 0x29 / 255f else 0x1A / 255f), onAccent = onAccent,
        ok = ok, okSoft = okSoft, warn = warn, warnSolid = warnSolid, warnSoft = warnSoft, bad = bad, badSoft = badSoft,
        neutralSoft = neutralSoft, answer = answer, greySoft = greySoft, glass = glass, glassEdge = glassEdge,
        cardShadow = cardShadow, floatShadow = floatShadow, thumb = thumb, series = series, seriesOther = seriesOther,
        grid = grid, isDark = isDark,
    )
}

val LightColors = MikaColors(
    bg = Color(0xFFFAF9F7),
    surface = Color(0xFFFFFFFF),
    fill = Color(0x0A000000),
    ink = Color(0xFF222322),
    ink2 = Color(0xFF625F5B),
    ink3 = Color(0xFF6A6763),
    // Between ink and ink2 on Orbit's warm neutrals (upstream's inkSoft, retoned)
    inkSoft = Color(0xFF45433F),
    hair = Color(0x12000000),
    edge = Color(0x0D000000),
    accent = Color(0xFF0A7CFF),
    accentSoft = Color(0x1A0A7CFF),
    onAccent = Color(0xFFFFFFFF),
    ok = Color(0xFF1F9D55),
    okSoft = Color(0x1F1F9D55),
    warn = Color(0xFFB86E00),
    warnSolid = Color(0xFFFF9F0A),
    warnSoft = Color(0x1FFF9F0A),
    bad = Color(0xFFE5483D),
    badSoft = Color(0x1AE5483D),
    neutralSoft = Color(0x0B000000),
    answer = Color(0xFFF0EFEC),
    greySoft = Color(0x1F767680),
    glass = Color(0xB8FFFFFF),
    glassEdge = Color(0x0F000000),
    cardShadow = Color(0xFF000000),
    floatShadow = Color(0xFF000000),
    thumb = Color(0xFFFFFFFF),
    series = listOf(Color(0xFF2A78D6), Color(0xFFEB6834), Color(0xFF1BAF7A)),
    seriesOther = Color(0xFFB4B5BC),
    grid = Color(0x0F000000),
    isDark = false,
)

val DarkColors = MikaColors(
    bg = Color(0xFF000000),
    surface = Color(0xFF18191B),
    fill = Color(0x0FFFFFFF),
    ink = Color(0xFFF2F0EC),
    ink2 = Color(0xFFB4B1AD),
    ink3 = Color(0xFFAAA7A3),
    inkSoft = Color(0xFFCFCCC8),
    hair = Color(0x14FFFFFF),
    edge = Color(0x0FFFFFFF),
    accent = Color(0xFF3D97FF),
    accentSoft = Color(0x293D97FF),
    onAccent = Color(0xFFFFFFFF),
    ok = Color(0xFF3CCF7A),
    okSoft = Color(0x243CCF7A),
    warn = Color(0xFFFFB340),
    warnSolid = Color(0xFFFF9F0A),
    warnSoft = Color(0x29FF9F0A),
    bad = Color(0xFFFF6961),
    badSoft = Color(0x24FF6961),
    neutralSoft = Color(0x12FFFFFF),
    answer = Color(0xFF202123),
    greySoft = Color(0x38767680),
    glass = Color(0xE618191B),
    glassEdge = Color(0x14FFFFFF),
    cardShadow = Color.Transparent,
    floatShadow = Color(0xFF000000),
    thumb = Color(0xFFFFFFFF),
    series = listOf(Color(0xFF3987E5), Color(0xFFD95926), Color(0xFF199E70)),
    seriesOther = Color(0xFF5A5B62),
    grid = Color(0x12FFFFFF),
    isDark = true,
)

/** 按深浅色和强调色取整套颜色。蓝色就是 [LightColors] / [DarkColors] 本身;别的颜色只换强调色那三项。 */
fun palette(dark: Boolean, accent: ThemeAccent): MikaColors {
    val base = if (dark) DarkColors else LightColors
    // Wallpaper colors are applied in MikaTheme on Android 12+; here they fall back to the default blue.
    if (accent == ThemeAccent.Blue || accent == ThemeAccent.Dynamic) return base
    val (color, on) = accentTone(accent, dark)
    return base.withAccent(color, on)
}

/**
 * 强调色在浅色 / 深色下的取值,和它上面的文字、图标色。
 * 文字的对比度不低于默认蓝色,和页面背景的对比度不低于 3:1(见 `AccentPaletteTest`)。
 */
fun accentTone(accent: ThemeAccent, dark: Boolean): Pair<Color, Color> = when (accent) {
    ThemeAccent.Blue, ThemeAccent.Dynamic -> (if (dark) DarkColors else LightColors).let { it.accent to it.onAccent }
    ThemeAccent.Indigo -> Color(if (dark) 0xFF7D7AFF else 0xFF5856D6) to Color.White
    ThemeAccent.Purple -> Color(if (dark) 0xFFBF5AF2 else 0xFF9B3FD9) to Color.White
    ThemeAccent.Pink -> Color(if (dark) 0xFFFF4F80 else 0xFFE0306A) to Color.White
    ThemeAccent.Teal -> Color(if (dark) 0xFF1E9E97 else 0xFF0A8F8A) to Color.White
    // 深色下的石墨是浅灰,上面配深色字
    ThemeAccent.Graphite -> if (dark) Color(0xFFE5E5EA) to Color(0xFF1C1C1E) else Color(0xFF3A3A3C) to Color.White
}

/** 没有包在 [MikaTheme] 里时(比如界面测试)按浅色。 */
val LocalMikaColors = staticCompositionLocalOf { LightColors }

/** The voice call sphere's default dot colours, from Orbit's accent; the call page itself follows the theme. */
object CallColors {
    /** Sphere dots nearest the viewer. */
    val sphereNear = lerp(DarkColors.accent, Color.White, 0.55f)
    /** Sphere dots at the back. */
    val sphereFar = lerp(DarkColors.accent, DarkColors.bg, 0.65f)
}

/** Fixed light tile behind brand logos (both modes), so dark brand marks stay readable in dark mode. */
val BrandTileBg: Color get() = LightColors.bg

/** The user's own message bubble: [bg] is a Material You tonal container, [fg] the text on it. */
@Immutable
data class UserBubbleColors(val bg: Color, val fg: Color)

val LocalUserBubble = staticCompositionLocalOf { userBubbleTone(LightColors.accent, dark = false) }

/**
 * A tonal container of [accent] for the user's bubbles when the wallpaper scheme isn't there (before
 * Android 12, a fixed accent, an image accent): a deep tint on black, a pale tint on white, with text
 * that reads on it at 4.5:1 or better. The tint is eased off until it does.
 */
fun userBubbleTone(accent: Color, dark: Boolean): UserBubbleColors {
    val base = if (dark) Color(0xFF0E0E10) else Color.White
    val text = if (dark) Color(0xFFF2F2F7) else Color(0xFF16161A)
    var alpha = if (dark) 0.42f else 0.20f
    var bg = accent.copy(alpha = alpha).compositeOver(base)
    while (contrast(bg, text) < 4.5 && alpha > 0.06f) {
        alpha -= 0.04f
        bg = accent.copy(alpha = alpha).compositeOver(base)
    }
    return UserBubbleColors(bg, text)
}

/** Solid icon-tile colours on the Settings home, so a row can be found by eye. */
object SettingsTint {
    val Blue = Color(0xFF0A7CFF)
    val Purple = Color(0xFF9B5CF5)
    val Green = Color(0xFF25B35F)
    val Orange = Color(0xFFF08A1C)
    val Red = Color(0xFFE5483D)
    val Teal = Color(0xFF1AA5A5)
    val WhatsApp = Color(0xFF1FA855)
    val Pink = Color(0xFFE0306A)
    val Indigo = Color(0xFF5856D6)
    val Gray = Color(0xFF636366)
    val Yellow = Color(0xFFC99700)
}

/** Typing dots: a little lighter than tertiary ink on black so they read as alive, not disabled. */
val MikaColors.indicator: Color get() = if (isDark) Color(0xFFB4B6BA) else ink3
/** The pill behind the typing dots. */
val MikaColors.indicatorSurface: Color get() = if (isDark) Color(0xFF222326) else surface
/** The "Thinking" shimmer: its resting tone and the light that sweeps across it. */
val MikaColors.shimmerBase: Color get() = if (isDark) Color(0xFF8E9197) else ink3
val MikaColors.shimmerShine: Color get() = if (isDark) Color(0xFFF2F3F5) else ink
/** Needs-you and error text on cards; darker than [MikaColors.warn]/[MikaColors.bad] in light mode for 4.5:1 contrast. */
val MikaColors.attentionInk: Color get() = if (isDark) warn else Color(0xFF8C5000)
val MikaColors.errorInk: Color get() = if (isDark) bad else Color(0xFFAB3028)
/** Over a live screen or photo: a black scrim and white text, the same in light and dark. */
val MikaColors.mediaScrim: Color get() = Color.Black
val MikaColors.onMedia: Color get() = Color.White
/** The end-call button: the universal hang-up red, the same in light and dark. */
val MikaColors.hangUp: Color get() = Color(0xFFFF3B30)

/** Dark mode: the floating composer's smoke, just above the black page. */
internal val BarSmoke = Color(0xFF201F1E)

/** Dark mode: the floating tab bar's smoke, one step darker than the composer's. */
internal val DeepSmoke = Color(0xFF151515)
