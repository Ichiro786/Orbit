package com.wangzan101.mika.ui

import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.gestures.stopScroll
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.wangzan101.mika.ui.theme.MikaSpace
import com.wangzan101.mika.ui.theme.MikaTheme
import com.wangzan101.mika.ui.theme.motion
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/** The primary tabs in page order. The personal agent shares Chat's page. */
private val TabPages = listOf(Route.Chat, Route.Tasks, Route.Make)

internal fun tabPageOf(route: Route): Int = TabPages.indexOf(route).coerceAtLeast(0)

/**
 * The primary tabs as pages side by side. A tab picked on the bar slides the whole row there on the page spring,
 * which overshoots a little before it settles; the old page never fades, it just leaves.
 *
 * A horizontal swipe moves between the pages too, with two exceptions that keep the chat's own gestures: a swipe
 * that starts at the left edge, and a rightward swipe on the first page, both go to the drawer. Anything a page
 * scrolls sideways itself (a row of chips, a code block) gets the swipe first. While a swipe is on, [onSwipe]
 * gets the pager's position in tabs, for the bar's pill to follow, and null once it ends. Letting go settles on
 * the nearest page, or the next one in the direction of a flick, and selects that tab with [onSelect].
 */
@Composable
internal fun TabPager(
    route: Route,
    still: Boolean,
    onSelect: (Route) -> Unit,
    onSwipe: ((() -> Float)?) -> Unit,
    page: @Composable (Route) -> Unit,
) {
    val motion = MikaTheme.motion
    val pager = rememberPagerState(initialPage = tabPageOf(route)) { TabPages.size }
    val scope = rememberCoroutineScope()
    val routeNow by rememberUpdatedState(route)
    val select by rememberUpdatedState(onSelect)
    val swipeTo by rememberUpdatedState(onSwipe)
    // The page a swipe let go on is already sliding there; the route catching up must not restart that slide.
    val settling = remember { intArrayOf(-1) }
    // +1 when a finger moving right goes back a page.
    val back = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f

    LaunchedEffect(route, still) {
        val i = tabPageOf(route)
        if (i == settling[0]) return@LaunchedEffect
        if (pager.currentPage == i && pager.currentPageOffsetFraction == 0f && !pager.isScrollInProgress) return@LaunchedEffect
        if (still) pager.scrollToPage(i) else pager.animateScrollToPage(i, animationSpec = motion.page())
    }

    HorizontalPager(
        state = pager,
        modifier = Modifier.fillMaxSize().pointerInput(still, back) {
            val edge = DrawerEdge.toPx()
            val fling = FlingVelocityDp * density
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val fromEdge = if (back > 0f) down.position.x else size.width - down.position.x
                if (fromEdge < edge) return@awaitEachGesture
                val from = pager.currentPage
                var overSlop = 0f
                val first = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
                    val opensDrawer = pager.currentPage == 0 && over * back > 0f && !pager.isScrollInProgress
                    if (!opensDrawer) {
                        change.consume()
                        overSlop = over
                    }
                } ?: return@awaitEachGesture

                scope.launch { pager.stopScroll(MutatePriority.UserInput) }
                val tracker = VelocityTracker()
                tracker.addPosition(first.uptimeMillis, first.position)
                swipeTo { pager.currentPage + pager.currentPageOffsetFraction }
                pager.dispatchRawDelta(-overSlop * back)
                horizontalDrag(first.id) { change ->
                    tracker.addPosition(change.uptimeMillis, change.position)
                    pager.dispatchRawDelta(-change.positionChange().x * back)
                    change.consume()
                }

                // Positive: thrown back toward the earlier pages.
                val velocity = tracker.calculateVelocity().x * back
                val at = pager.currentPage + pager.currentPageOffsetFraction
                val target = when {
                    velocity < -fling -> floor(at).toInt() + 1
                    velocity > fling -> ceil(at).toInt() - 1
                    else -> at.roundToInt()
                }.coerceIn(from - 1, from + 1).coerceIn(0, TabPages.lastIndex)

                settling[0] = target
                swipeTo(null)
                scope.launch {
                    try {
                        if (still) pager.scrollToPage(target) else pager.animateScrollToPage(target, animationSpec = motion.page())
                    } finally {
                        if (settling[0] == target) settling[0] = -1
                    }
                }
                if (target != tabPageOf(routeNow)) select(TabPages[target])
            }
        },
        userScrollEnabled = false,
        key = { TabPages[it].name },
    ) { i -> page(TabPages[i]) }
}

/** A swipe that starts this close to the left edge belongs to the drawer and the system back gesture. */
private val DrawerEdge = MikaSpace.S24

/** A swipe let go faster than this goes on to the next page in its direction. */
private const val FlingVelocityDp = 400f
