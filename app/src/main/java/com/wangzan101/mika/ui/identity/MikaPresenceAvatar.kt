package com.wangzan101.mika.ui.identity

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.wangzan101.mika.settings.OrbitIdentityMode
import com.wangzan101.mika.ui.theme.MikaTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.wangzan101.mika.ui.theme.MikaMotion
import com.wangzan101.mika.ui.theme.MikaSize

enum class PresenceState { Idle, Typing, Listening, Thinking, Working, NeedsUser, Success, Error }

/** Loop length of each state in beats of the shared [MikaMotion.LOOP_MS] rhythm; success and error settle instead of looping. */
private fun loopBeats(state: PresenceState): Float? = when (state) {
    PresenceState.Idle -> 3f
    PresenceState.Typing -> 1.5f
    PresenceState.Listening -> 1.5f
    PresenceState.Thinking -> 1f
    PresenceState.Working -> 1.5f
    PresenceState.NeedsUser -> 2f
    PresenceState.Success, PresenceState.Error -> null
}

/**
 * How each state bends the mark's wave: thinking flattens it and rolls a swell through it, working stretches it
 * and keeps it rolling, typing lifts it a little toward you. The avatar mixes these by each state's weight.
 */
private fun waveAmp(state: PresenceState): Float = when (state) {
    PresenceState.Typing -> 1.12f
    PresenceState.Thinking -> 0.7f
    PresenceState.Working -> 1.2f
    PresenceState.NeedsUser -> 1.1f
    PresenceState.Error -> 0.85f
    else -> 1f
}

private fun waveRipple(state: PresenceState): Float = when (state) {
    PresenceState.Typing -> 0.3f
    PresenceState.Listening -> 0.8f
    PresenceState.Thinking -> 1f
    PresenceState.Working -> 0.6f
    else -> 0f
}

/** How close the loop speed (loops per second) must get before its ease counts as done. */
private const val SpeedThreshold = 0.001f

/** A smooth 0..1..0 swing over one loop, so a restarting phase never jumps. */
private fun swing(p: Float): Float = sin(2f * PI.toFloat() * p)

/** Where the sphere of the mark sits inside the avatar box, and the box's own size. */
private class OrbGeometry(val cx: Float, val cy: Float, val r: Float, val box: Float, val mark: Float)

private fun DrawScope.orbGeometry(markScale: Float): OrbGeometry {
    val mark = size.minDimension * markScale
    // The mark's sphere is drawn at (55, 46) with radius 24 on its 100-unit canvas.
    return OrbGeometry(size.width / 2f + mark * 0.05f, size.height / 2f - mark * 0.04f, mark * 0.24f, size.minDimension, mark)
}

/**
 * Decorative presence after the presence study: idle breathes, listening ripples, thinking trails,
 * working orbits, needs-you sends out rays, success settles inside a halo. A caller supplies the
 * visible or accessible status text. One phase float drives every loop and is only read while
 * drawing, so the avatar never recomposes per frame; reduced motion shows each state as a still.
 * A change of state never restarts anything: the phase keeps turning at the new state's speed, and
 * each state's effects and wave shape blend in by a weight while the old state's blend out.
 */
@Composable
fun MikaPresenceAvatar(
    modifier: Modifier = Modifier,
    state: PresenceState = PresenceState.Idle,
    dark: Boolean = MikaTheme.colors.isDark,
    reduceMotion: Boolean = MikaTheme.reduceMotion,
    framed: Boolean = false,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var started by remember(lifecycle) { mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, _ -> started = lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    val animate = started && !reduceMotion
    val motion = MikaMotion.specs(reduceMotion = !animate)
    // One phase that never resets: a new state changes how fast it turns, never where it is, so loops carry on.
    // Loops per second; the spring's threshold is small enough that a slow loop still eases into a fast one.
    val targetSpeed = if (animate) loopBeats(state)?.let { 1_000f / (it * MikaMotion.LOOP_MS) } ?: 0f else 0f
    val speed = animateFloatAsState(targetSpeed, motion.gentle(SpeedThreshold), label = "presence-speed")
    val phase = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(animate) {
        if (!animate) return@LaunchedEffect
        var last = 0L
        while (true) withFrameNanos { now ->
            if (last != 0L) phase.floatValue = (phase.floatValue + (now - last) / 1_000_000_000f * speed.value) % 1f
            last = now
        }
    }
    // Every state keeps a weight; the new one grows in while the old one fades out, so a change is a morph.
    val weights = remember { PresenceState.entries.associateWith { Animatable(if (it == state) 1f else 0f) } }
    LaunchedEffect(state, animate) {
        weights.forEach { (s, w) ->
            val target = if (s == state) 1f else 0f
            if (animate) launch { w.animateTo(target, motion.gentle()) } else w.snapTo(target)
        }
    }
    val glow = orbitIdentityPalette(MikaTheme.identity, dark).glow
    val error = if (MikaTheme.identity == OrbitIdentityMode.Monochrome) glow else MikaTheme.colors.bad
    val surface = MikaTheme.colors.surface
    val edge = MikaTheme.colors.hair
    val markScale = if (framed) 0.84f else 1f
    Box(modifier.size(MikaSize.IconButton), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val p = if (animate) phase.floatValue else 0f
            val g = orbGeometry(markScale)
            if (framed) {
                var base = 0f
                weights.forEach { (s, w) ->
                    base += w.value * when (s) {
                        PresenceState.NeedsUser -> if (dark) 0.22f else 0.16f
                        PresenceState.Success -> if (dark) 0.20f else 0.14f
                        else -> if (dark) 0.13f else 0.09f
                    }
                }
                val breath = if (animate) swing(p) * 0.02f * weights.getValue(PresenceState.Idle).value else 0f
                drawCircle(
                    Brush.radialGradient(
                        0f to glow.copy(alpha = (base + breath).coerceIn(0f, 1f)).compositeOver(surface),
                        0.68f to surface,
                        1f to surface,
                        center = Offset(size.width * 0.5f, size.height * 0.56f),
                        radius = size.minDimension * 0.55f,
                    ),
                )
                drawCircle(edge, style = Stroke(width = g.box * 0.015f))
            }
            weights.forEach { (s, w) -> if (w.value > 0.01f) behind(s, g, p, animate, w.value, glow) }
        }
        MikaMark(
            Modifier.fillMaxSize(markScale).graphicsLayer {
                val p = if (animate) phase.floatValue else 0f
                var scale = 0f
                var sway = 0f
                var lift = 0f
                var total = 0f
                weights.forEach { (s, weight) ->
                    val w = weight.value
                    total += w
                    scale += w * when (s) {
                        PresenceState.Idle -> if (animate) 1f + swing(p) * 0.022f else 1f
                        PresenceState.Typing -> 1.03f
                        // Success dips a touch and settles back as it takes over.
                        PresenceState.Success -> 0.92f + 0.08f * w
                        else -> 1f
                    }
                    if (s == PresenceState.Thinking && animate) sway += w * swing(p) * size.width * 0.025f
                    // Typing leans the mark toward the composer below it.
                    if (s == PresenceState.Typing) lift += w * size.height * 0.03f
                }
                // A state change interrupted mid-blend can leave the weights short of 1; share them out again.
                val norm = if (total > 0.01f) total else 1f
                scaleX = scale / norm
                scaleY = scale / norm
                translationX = sway
                translationY = lift
            },
            dark,
            bend = {
                var amp = 0f
                var ripple = 0f
                var total = 0f
                weights.forEach { (s, w) ->
                    total += w.value
                    amp += w.value * waveAmp(s)
                    ripple += w.value * waveRipple(s)
                }
                val norm = if (total > 0.01f) total else 1f
                WaveBend(amp / norm, if (animate) ripple / norm else 0f, if (animate) phase.floatValue else 0f)
            },
        )
        Canvas(Modifier.matchParentSize()) {
            val p = if (animate) phase.floatValue else 0f
            val g = orbGeometry(markScale)
            weights.forEach { (s, w) -> if (w.value > 0.01f) front(s, g, p, animate, w.value, glow, error) }
        }
    }
}

/** Effects under the mark: ripples, trails, the back of the orbit ring, halo and glow. */
private fun DrawScope.behind(state: PresenceState, g: OrbGeometry, p: Float, moving: Boolean, a: Float, glow: Color) {
    val center = Offset(g.cx, g.cy)
    when (state) {
        PresenceState.Listening -> {
            val inner = g.r * 1.15f
            val outer = g.box * 0.48f
            repeat(3) { k ->
                val t = if (moving) (p + k / 3f) % 1f else (k + 0.5f) / 3f
                drawCircle(glow.copy(alpha = 0.4f * (1f - t) * a), inner + (outer - inner) * t, center,
                    style = Stroke(width = g.box * 0.022f))
            }
        }
        PresenceState.Thinking -> {
            val sway = if (moving) 0.75f + 0.25f * swing(p) else 1f
            for (k in 2 downTo 1) {
                drawCircle(glow.copy(alpha = 0.24f / k * a), g.r, Offset(g.cx - g.r * 0.55f * k * sway, g.cy))
            }
        }
        PresenceState.Working -> orbit(g) { topLeft, oval ->
            drawOval(glow.copy(alpha = 0.24f * a), topLeft, oval, style = Stroke(width = g.box * 0.02f))
        }
        PresenceState.NeedsUser -> {
            val pulse = if (moving) 0.85f + 0.15f * swing(p) else 1f
            drawCircle(Brush.radialGradient(listOf(glow.copy(alpha = 0.3f * pulse * a), glow.copy(alpha = 0f)), center, g.r * 2f),
                g.r * 2f, center)
        }
        PresenceState.Success -> {
            drawCircle(Brush.radialGradient(listOf(glow.copy(alpha = 0.26f * a), glow.copy(alpha = 0f)), center, g.r * 2.2f),
                g.r * 2.2f, center)
            drawCircle(glow.copy(alpha = 0.5f * a), g.r * (1.25f + 0.4f * a), center, style = Stroke(width = g.box * 0.024f))
        }
        else -> Unit
    }
}

/** Effects over the mark: the bright sweep of the orbit, the attention rays and the error dot. */
private fun DrawScope.front(state: PresenceState, g: OrbGeometry, p: Float, moving: Boolean, a: Float, glow: Color, error: Color) {
    when (state) {
        PresenceState.Working -> orbit(g) { topLeft, oval ->
            drawArc(glow.copy(alpha = 0.9f * a), if (moving) p * 360f else 200f, 70f, false, topLeft, oval,
                style = Stroke(width = g.box * 0.03f, cap = StrokeCap.Round))
        }
        PresenceState.NeedsUser -> {
            // Three short rays at one to two o'clock, as in the study.
            val reach = if (moving) 0.8f + 0.2f * swing(p) else 1f
            for (deg in floatArrayOf(-72f, -50f, -28f)) {
                val rad = deg * PI.toFloat() / 180f
                val dir = Offset(cos(rad), sin(rad))
                val start = Offset(g.cx, g.cy) + dir * (g.r * 1.32f)
                drawLine(glow.copy(alpha = 0.95f * a), start, start + dir * (g.r * 0.5f * reach * a),
                    strokeWidth = g.r * 0.17f, cap = StrokeCap.Round)
            }
        }
        PresenceState.Error -> drawCircle(error, radius = g.box * 0.07f, center = Offset(size.width * 0.83f, size.height * 0.20f))
        else -> Unit
    }
}

/** A tilted elliptical orbit around the mark, shared by the back ring and the front sweep. */
private inline fun DrawScope.orbit(g: OrbGeometry, draw: DrawScope.(Offset, Size) -> Unit) {
    val oval = Size(minOf(g.mark * 1.04f, g.box * 0.96f), g.mark * 0.34f)
    val pivot = Offset(size.width / 2f, size.height / 2f + g.mark * 0.02f)
    rotate(-16f, pivot) { draw(Offset(pivot.x - oval.width / 2f, pivot.y - oval.height / 2f), oval) }
}
