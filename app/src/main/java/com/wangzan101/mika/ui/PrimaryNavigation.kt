package com.wangzan101.mika.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wangzan101.mika.R
import com.wangzan101.mika.ui.components.GlassBackdrop
import com.wangzan101.mika.ui.components.GlassBar
import com.wangzan101.mika.ui.theme.MikaIcons
import com.wangzan101.mika.ui.theme.MikaShapes
import com.wangzan101.mika.ui.theme.MikaSize
import com.wangzan101.mika.ui.theme.MikaSpace
import com.wangzan101.mika.ui.theme.MikaTheme
import com.wangzan101.mika.ui.theme.motion
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

/**
 * The floating tab bar: Chat, Tasks, Make.
 *
 * One glass pill marks the selected tab. It is drawn from two edges that move on different springs, the front
 * edge faster than the back one, so on a switch the pill stretches toward the new tab and then catches up. The
 * pill can also be dragged: it follows the finger, ticks the haptics each time it crosses a tab (lighter when
 * dragged slowly, firmer when dragged fast) and on release springs to the nearest tab, which is then selected.
 * Icons fill as the pill passes over them. Labels are spoken by TalkBack, not shown.
 *
 * While the pages are being swiped, [swipe] gives the pager's position in tabs (0 is Chat) and the pill follows
 * it on the same two springs; it is null when no swipe is in progress.
 */
@Composable
internal fun PrimaryNavigation(
    current: Route,
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop? = null,
    swipe: (() -> Float?)? = null,
    onSelect: (Route) -> Unit,
) {
    val c = MikaTheme.colors
    val motion = MikaTheme.motion
    val tabs = listOf(
        NavTab(Route.Chat, R.string.nav_chat, MikaIcons.Message, MikaIcons.MessageFilled),
        NavTab(Route.Tasks, R.string.personal_tab_tasks, MikaIcons.ListChecks, MikaIcons.ListChecksFilled),
        NavTab(Route.Make, R.string.nav_make, MikaIcons.New, MikaIcons.NewFilled),
    )
    val lastTab = tabs.lastIndex.toFloat()
    val selected = if (current == Route.Personal) Route.Chat else current
    val index = tabs.indexOfFirst { it.route == selected }.coerceAtLeast(0).toFloat()

    // The pill in tab units: its left edge sits at the tab's index, its right edge one tab further.
    val left = remember { Animatable(index) }
    val right = remember { Animatable(index + 1f) }
    var dragging by remember { mutableStateOf(false) }
    val swipeAt by rememberUpdatedState(swipe)
    // Only whether a swipe is on is read here, so the bar recomposes when one starts or ends, not every frame.
    val swiping by remember { derivedStateOf { swipeAt?.invoke() != null } }
    LaunchedEffect(Unit) {
        var last = Float.NaN
        snapshotFlow { swipeAt?.invoke() }.filterNotNull().collect { at ->
            if (dragging) return@collect
            val rightward = last.isNaN() || at >= last
            last = at
            launch { left.animateTo(at, if (rightward) motion.pillTrail() else motion.pillLead()) }
            launch { right.animateTo(at + 1f, if (rightward) motion.pillLead() else motion.pillTrail()) }
        }
    }
    LaunchedEffect(index, dragging, swiping) {
        if (dragging || swiping) return@LaunchedEffect
        val goingRight = index > left.value
        launch { left.animateTo(index, if (goingRight) motion.pillTrail() else motion.pillLead()) }
        launch { right.animateTo(index + 1f, if (goingRight) motion.pillLead() else motion.pillTrail()) }
    }

    // Dark: a lighter grey capsule with a clear light outline on the near-black bar, as on Duet.
    val pillFill = if (c.isDark) Color.White.copy(alpha = 0.11f) else c.answer
    val pillEdge = if (c.isDark) Color.White.copy(alpha = 0.42f) else c.hair
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val select by rememberUpdatedState(onSelect)
    val routes by rememberUpdatedState(tabs.map { it.route })
    val selectedNow by rememberUpdatedState(selected)

    GlassBar(
        // Floats: as wide as the composer above it, lifted clear of the gesture bar, a dark capsule with a shadow.
        modifier.fillMaxWidth().padding(start = MikaSpace.S12, end = MikaSpace.S12, top = MikaSpace.S8, bottom = MikaSpace.S16),
        backdrop = backdrop,
        frosted = true,
        deep = true,
        contentPadding = MikaSize.NavInset,
    ) {
        Row(
            Modifier.weight(1f).selectableGroup()
                .drawBehind {
                    val tabWidth = size.width / tabs.size
                    val x = left.value * tabWidth
                    val width = (right.value - left.value) * tabWidth
                    val radius = CornerRadius(size.height / 2f)
                    drawRoundRect(pillFill, Offset(x, 0f), Size(width, size.height), radius)
                    // The outline sits inside the pill, so its outer edge lines up with the fill.
                    val stroke = (if (c.isDark) 1.5.dp else 1.dp).toPx()
                    val inset = stroke / 2f
                    drawRoundRect(
                        pillEdge, Offset(x + inset, inset), Size(width - stroke, size.height - stroke),
                        CornerRadius(size.height / 2f - inset), style = Stroke(stroke),
                    )
                }
                .pointerInput(tabs.size) {
                    val tracker = VelocityTracker()
                    var grab = 0f
                    var target = 0f
                    var crossed = 0
                    fun tabWidth() = size.width.toFloat() / tabs.size
                    detectHorizontalDragGestures(
                        onDragStart = { start ->
                            dragging = true
                            tracker.resetTracking()
                            val finger = start.x / tabWidth() - 0.5f
                            val center = (left.value + right.value) / 2f - 0.5f
                            // Picked up on the pill: keep it under the finger where it was held, so it never jumps.
                            grab = if (abs(finger - center) < 0.5f) center - finger else 0f
                            target = (finger + grab).coerceIn(0f, lastTab)
                            crossed = (left.value + 0.5f).roundToInt().coerceIn(0, tabs.lastIndex)
                        },
                        onHorizontalDrag = { change, dx ->
                            change.consume()
                            tracker.addPosition(change.uptimeMillis, change.position)
                            target = (change.position.x / tabWidth() - 0.5f + grab).coerceIn(0f, lastTab)
                            // Front edge on the stiff spring, back edge on the soft one: the pill stretches as it goes.
                            val rightward = dx >= 0f
                            scope.launch { left.animateTo(target, if (rightward) motion.pillTrail() else motion.pillLead()) }
                            scope.launch { right.animateTo(target + 1f, if (rightward) motion.pillLead() else motion.pillTrail()) }
                            val nearest = target.roundToInt()
                            if (nearest != crossed) {
                                crossed = nearest
                                view.tabTick(abs(tracker.calculateVelocity().x) / tabWidth())
                            }
                        },
                        onDragEnd = {
                            val velocity = tracker.calculateVelocity().x / tabWidth()
                            // Carry a flick a little further, so a quick throw lands on the next tab.
                            val landing = (target + velocity * 0.12f).roundToInt().coerceIn(0, tabs.lastIndex)
                            if (landing != crossed) view.tabTick(abs(velocity))
                            dragging = false
                            val route = routes[landing]
                            if (route != selectedNow) select(route)
                        },
                        onDragCancel = { dragging = false },
                    )
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { i, tab ->
                val active = selected == tab.route
                val label = stringResource(tab.label)
                Column(
                    Modifier.weight(1f).heightIn(min = MikaSize.RowMin).testTag("primary-nav-${tab.route.name}").clip(MikaShapes.Pill)
                        .selectable(selected = active, role = Role.Tab, onClick = { onSelect(tab.route) })
                        .semantics { contentDescription = label }
                        .padding(horizontal = MikaSpace.S4, vertical = MikaSpace.S8),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    // Filled where the pill is. Read in the draw phase, so a slide or a drag never recomposes the bar.
                    val fill = {
                        val center = (left.value + right.value) / 2f - 0.5f
                        (1f - abs(center - i)).coerceIn(0f, 1f)
                    }
                    Box(Modifier.size(22.dp)) {
                        Icon(tab.outline, null, Modifier.matchParentSize().graphicsLayer { alpha = 1f - fill() }, tint = c.ink3)
                        Icon(tab.filled, null, Modifier.matchParentSize().graphicsLayer { alpha = fill() }, tint = c.ink)
                    }
                }
            }
        }
    }
}

private class NavTab(val route: Route, val label: Int, val outline: ImageVector, val filled: ImageVector)

/**
 * A haptic tick for the pill crossing a tab, firmer the faster it moves ([tabsPerSecond]). Uses the view's own
 * haptic feedback, so it follows the system's touch-feedback setting and needs no vibrate permission.
 */
private fun View.tabTick(tabsPerSecond: Float) {
    val modern = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
    val constant = when {
        tabsPerSecond < 2f -> if (modern) HapticFeedbackConstants.SEGMENT_FREQUENT_TICK else HapticFeedbackConstants.CLOCK_TICK
        tabsPerSecond < 5f -> if (modern) HapticFeedbackConstants.SEGMENT_TICK else HapticFeedbackConstants.CONTEXT_CLICK
        else -> if (modern) HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE else HapticFeedbackConstants.VIRTUAL_KEY
    }
    performHapticFeedback(constant)
}
