package com.wangzan101.mika.ui.identity

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.wangzan101.mika.ui.theme.MikaTheme
import com.wangzan101.mika.settings.OrbitIdentityMode
import com.wangzan101.mika.ui.theme.MikaSize

internal data class OrbitIdentityPalette(val orb: Color, val wave: Color, val glow: Color)

internal fun orbitIdentityPalette(mode: OrbitIdentityMode, dark: Boolean): OrbitIdentityPalette {
    val wave = if (dark) Color(0xFFF8F5F1) else Color(0xFF22201F)
    val orb = if (mode == OrbitIdentityMode.Original) Color(0xFFE97D60) else wave
    return OrbitIdentityPalette(orb, wave, orb)
}

/**
 * How the mark's wave is bent this frame. [amp] stretches the wave's height around its middle (1 is the
 * resting mark), and [ripple] rolls a travelling swell along it at [phase] (0..1). Every state of the
 * presence avatar is a mix of these three numbers, so changing state bends one wave instead of swapping it.
 */
internal class WaveBend(val amp: Float = 1f, val ripple: Float = 0f, val phase: Float = 0f)

/** Decorative Orbit mark. The caller supplies semantics when the mark conveys meaning. */
@Composable
fun MikaMark(modifier: Modifier = Modifier, dark: Boolean = MikaTheme.colors.isDark) = MikaMark(modifier, dark, null)

/** The mark with a live [bend], read only while drawing so a moving wave never recomposes. */
@Composable
internal fun MikaMark(modifier: Modifier = Modifier, dark: Boolean, bend: (() -> WaveBend)?) {
    val mode = MikaTheme.identity
    val palette = orbitIdentityPalette(mode, dark)
    Canvas(modifier.size(MikaSize.IconButton)) {
        val unit = size.minDimension / 100f
        val x = (size.width - unit * 100f) / 2f
        val y = (size.height - unit * 100f) / 2f
        drawContext.transform.translate(x, y)
        scale(unit, unit, pivot = Offset.Zero) {
            val b = bend?.invoke()
            // Bends one point of the 100-unit wave; the gap and the wave share it, so the cut always follows.
            fun Path.line(x: Float, y: Float) = if (b == null) lineTo(x, y) else lineTo(x, bendY(b, x, y))
            fun Path.from(x: Float, y: Float) = if (b == null) moveTo(x, y) else moveTo(x, bendY(b, x, y))
            fun Path.curve(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) =
                if (b == null) cubicTo(x1, y1, x2, y2, x3, y3)
                else cubicTo(x1, bendY(b, x1, y1), x2, bendY(b, x2, y2), x3, bendY(b, x3, y3))
            // A narrow negative-space separation retains the same silhouette in one colour.
            val gap = Path().apply {
                from(5f, 54f)
                curve(19f, 40f, 30f, 37f, 44f, 41f)
                curve(58f, 45f, 72f, 63f, 95f, 48f)
                line(95f, 56f)
                curve(72f, 71f, 58f, 53f, 44f, 49f)
                curve(30f, 45f, 19f, 48f, 5f, 62f)
                close()
            }
            if (mode == OrbitIdentityMode.Monochrome) {
                clipPath(gap, clipOp = ClipOp.Difference) {
                    if (dark) {
                        drawCircle(Brush.linearGradient(listOf(Color(0xFFF7F6F4), Color(0xFF696969)),
                            start = Offset(40f, 22f), end = Offset(68f, 70f)), radius = 24f, center = Offset(55f, 46f))
                    } else {
                        drawCircle(palette.orb, radius = 24f, center = Offset(55f, 46f))
                    }
                }
            } else {
                drawCircle(palette.orb, radius = 24f, center = Offset(55f, 46f))
            }
            val wave = Path().apply {
                from(5f, 58f)
                curve(19f, 44f, 30f, 41f, 44f, 45f)
                curve(58f, 49f, 72f, 67f, 95f, 52f)
                curve(84f, 68f, 69f, 69f, 55f, 63f)
                curve(37f, 54f, 25f, 48f, 5f, 58f)
                close()
            }
            drawPath(wave, palette.wave)
        }
        drawContext.transform.translate(-x, -y)
    }
}

/** The wave's middle line on the 100-unit canvas, and how far a full ripple lifts a point. */
private const val WAVE_MID = 54f
private const val WAVE_SWELL = 4f

/** Where a point of the wave sits once bent: stretched around the middle, then lifted by the rolling swell. */
internal fun bendY(b: WaveBend, x: Float, y: Float): Float =
    WAVE_MID + (y - WAVE_MID) * b.amp + b.ripple * WAVE_SWELL * kotlin.math.sin(2f * kotlin.math.PI.toFloat() * (x / 100f - b.phase))
