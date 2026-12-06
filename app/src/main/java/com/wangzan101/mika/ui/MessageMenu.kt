package com.wangzan101.mika.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.positionInRoot
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.foundation.background
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.launch
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.sp
import com.wangzan101.mika.core.agent.AnswerMarkup
import com.wangzan101.mika.ui.components.floatShadow
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.wangzan101.mika.R
import com.wangzan101.mika.core.agent.QuoteMessage
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.wangzan101.mika.ui.components.GlassBlurSupported
import com.wangzan101.mika.ui.components.cardSurface
import com.wangzan101.mika.ui.theme.MikaIcons
import com.wangzan101.mika.ui.theme.MikaTheme
import com.wangzan101.mika.ui.theme.MikaType
import com.wangzan101.mika.ui.theme.motion
import com.wangzan101.mika.ui.theme.MikaSpace
import com.wangzan101.mika.ui.theme.MikaRadius
import com.wangzan101.mika.ui.theme.MikaSize
import com.wangzan101.mika.ui.theme.MikaShapes

/**
 * 对话页里长按的一条消息:[key] 认是哪一条(「选择文字」记的就是它),[from] 是谁说的,[text] 是复制、引用用的纯文字
 * (回答去掉了 Markdown 符号,用户的话去掉了附件、屏幕、引用那几行),[bounds] 是它在窗口里的位置和大小,[lifted] 画抬起的那一张。
 */
internal class MessageTarget(
    val key: String,
    val from: QuoteMessage.From,
    val text: String,
    val bounds: Rect,
    val lifted: @Composable () -> Unit,
)

/**
 * What can be done with one message. The long-press menu and TalkBack's actions menu both read it, so the two
 * always offer the same things. A null entry isn't offered for that message.
 */
internal class MessageActions(
    val copy: () -> Unit,
    val quote: () -> Unit,
    val select: () -> Unit,
    val branch: (() -> Unit)? = null,
    val branchRetry: (() -> Unit)? = null,
    val edit: (() -> Unit)? = null,
    val withdraw: (() -> Unit)? = null,
    val share: (() -> Unit)? = null,
    /** React to Orbit's reply with one of [AnswerMarkup.REACTIONS]; null where the message takes no reaction. */
    val react: ((String) -> Unit)? = null,
    /** The reaction already on that reply, shown picked in the bar. */
    val reaction: String? = null,
    /** Save the user's request as a reusable task (item 8); null where it does not apply. */
    val saveTask: (() -> Unit)? = null,
    /** Save Orbit's reply as a checklist (item 8); null where it does not apply. */
    val saveChecklist: (() -> Unit)? = null,
    /** A finished task's run, step by step ("See how it went"); null for plain replies. */
    val openProcess: (() -> Unit)? = null,
    /** A finished task's report; null for plain replies. */
    val openReport: (() -> Unit)? = null,
    /** What the run cost (its token count), shown beside the report entry. */
    val reportNote: String? = null,
)

/**
 * 对话页给消息的长按菜单:[selecting] 是此刻处在「选择文字」里的那一条,[open] 弹出菜单。
 * [actions] gives a message's actions straight to TalkBack (custom actions), so they work without the menu.
 */
internal class MessageMenuHost(
    val selecting: String?,
    val actions: ((MessageTarget) -> MessageActions)? = null,
    /** Swiping a message to the right replies to it (puts it above the input as a quote); null turns the swipe off. */
    val reply: ((MessageTarget) -> Unit)? = null,
    val open: (MessageTarget) -> Unit,
)

/** 没有时(单独测某个部件)消息照旧长按就选中文字。 */
internal val LocalMessageMenu = compositionLocalOf<MessageMenuHost?> { null }

/**
 * 一条消息的文字部分:长按(振一下)弹出复制 / 引用 / 选择文字的菜单;选了「选择文字」的那条换回系统的长按选中([selectTag] 标在选区上)。
 * 文字里的链接照旧点开(点击由里面的文字先处理)。文件卡片、「查看过程」不包在里面。[text] 为空时不弹菜单。
 * [modifier] 是这条消息自己的底(背景、宽度、内边距),抬起的那张按它的位置和大小摆;外边距放在外面。
 */
@Composable
internal fun MessageArea(
    key: String,
    from: QuoteMessage.From,
    text: String,
    selectTag: String,
    modifier: Modifier = Modifier,
    lifted: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val host = LocalMessageMenu.current
    if (host == null || host.selecting == key || text.isBlank()) {
        SelectionContainer(modifier.testTag(selectTag)) { content() }
        return
    }
    val haptic = LocalHapticFeedback.current
    val label = stringResource(R.string.chat_message_actions)
    val labels = MessageActionLabels(
        copy = stringResource(R.string.chat_copy), quote = stringResource(R.string.chat_quote),
        select = stringResource(R.string.chat_select_text), branch = stringResource(R.string.chat_branch),
        branchRetry = stringResource(R.string.chat_branch_retry), edit = stringResource(R.string.chat_edit_message),
        withdraw = stringResource(R.string.chat_withdraw_message), share = stringResource(R.string.chat_share_message),
    )
    // 在窗口里的位置和大小(不裁掉滚出列表的部分);只在回调里读,不引起重组
    val bounds = remember { mutableStateOf(Rect.Zero) }
    // 手势一直用最新的这一份(流式回答时会不停重组),不因重组重启、丢掉按到一半的长按
    val open by rememberUpdatedState({ host.open(MessageTarget(key, from, text, bounds.value, lifted)) })
    val target by rememberUpdatedState({ MessageTarget(key, from, text, bounds.value, lifted) })
    val reply = host.reply
    val replyNow by rememberUpdatedState(reply)
    val swipe = remember { Animatable(0f) }
    val swipeScope = rememberCoroutineScope()
    val swipeBack = MikaTheme.motion.spatialDefault<Float>()
    val density = LocalDensity.current
    val trigger = with(density) { SwipeTrigger.toPx() }
    val limit = with(density) { SwipeLimit.toPx() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        Modifier
            .then(if (reply == null) Modifier else Modifier.pointerInput(Unit) {
                var armed = false
                var pulled = 0f
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (pulled >= trigger) replyNow?.invoke(target())
                        armed = false
                        pulled = 0f
                        swipeScope.launch { swipe.animateTo(0f, swipeBack) }
                    },
                    onDragCancel = { armed = false; pulled = 0f; swipeScope.launch { swipe.animateTo(0f, swipeBack) } },
                ) { change, dx ->
                    val toward = if (rtl) -dx else dx
                    val next = (pulled + toward * (if (pulled > trigger) 0.35f else 1f)).coerceIn(0f, limit)
                    if (next != pulled) change.consume()
                    pulled = next
                    if (!armed && next >= trigger) {
                        armed = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    } else if (next < trigger) armed = false
                    swipeScope.launch { swipe.snapTo(next) }
                }
            })
            .graphicsLayer { translationX = if (rtl) -swipe.value else swipe.value },
    ) {
    // The reply arrow fades in behind the message as it slides
    if (reply != null) Icon(
        MikaIcons.Quote, null,
        Modifier.align(Alignment.CenterStart).graphicsLayer {
            val p = (swipe.value / trigger).coerceIn(0f, 1f)
            alpha = p
            scaleX = 0.6f + 0.4f * p
            scaleY = scaleX
            translationX = (if (rtl) 1 else -1) * 34.dp.toPx()
        }.size(20.dp),
        tint = MikaTheme.colors.ink3,
    )
    Box(
        Modifier
            .onGloballyPositioned { bounds.value = Rect(it.positionInWindow(), it.size.toSize()) }
            .then(modifier)
            .pointerInput(Unit) {
                detectTapGestures(onLongPress = {
                    // 和系统里长按一样振一下
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    open()
                })
            }
            .semantics {
                onLongClick(label) { open(); true }
                // TalkBack's actions menu: copy, quote, ask again, branch… without opening the long-press menu
                host.actions?.let { actionsFor -> customActions = labels.of(actionsFor(target())) }
            }
            .testTag("message-$key"),
    ) { content() }
    }
}

/** How far a message slides before letting go replies to it, and how far it can be pulled. */
private val SwipeTrigger = 56.dp
private val SwipeLimit = 84.dp

private class MessageActionLabels(
    val copy: String, val quote: String, val select: String, val branch: String,
    val branchRetry: String, val edit: String, val withdraw: String, val share: String = "",
) {
    fun of(a: MessageActions): List<CustomAccessibilityAction> = buildList {
        fun put(label: String, run: (() -> Unit)?) { if (run != null) add(CustomAccessibilityAction(label) { run(); true }) }
        put(copy, a.copy)
        put(quote, a.quote)
        put(branchRetry, a.branchRetry)
        put(branch, a.branch)
        put(edit, a.edit)
        put(withdraw, a.withdraw)
        put(share, a.share)
        put(select, a.select)
    }
}

/**
 * 长按一条消息后的菜单(和侧栏里长按对话同一个样子,见 [LongPressMenu]):那条消息抬起,下面是复制、引用、选择文字;
 * 一条已答完的回答还能「从这里分支」,用户自己的话能「从这里重新问」(见 [onBranch]、[onBranchRetry])。用户自己的话靠右,菜单也靠右。
 */
@Composable
internal fun MessageMenu(
    target: MessageTarget,
    progress: () -> Float,
    onCopy: () -> Unit,
    onQuote: () -> Unit,
    onSelect: () -> Unit,
    onDismiss: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onWithdraw: (() -> Unit)? = null,
    onBranch: (() -> Unit)? = null,
    onBranchRetry: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    onReact: ((String) -> Unit)? = null,
    reaction: String? = null,
    onSaveTask: (() -> Unit)? = null,
    onSaveChecklist: (() -> Unit)? = null,
    onOpenProcess: (() -> Unit)? = null,
    onOpenReport: (() -> Unit)? = null,
    reportNote: String? = null,
    reactionFlight: ReactionFlight? = null,
) {
    LongPressMenu(
        target.bounds, progress, pane = stringResource(R.string.chat_message_actions), tag = "message-menu",
        entries = buildList {
            add(MenuEntry(stringResource(R.string.chat_quote), MikaIcons.Quote, "message-menu-quote", onClick = onQuote))
            add(MenuEntry(stringResource(R.string.chat_copy), MikaIcons.Copy, "message-menu-copy", onClick = onCopy))
            add(MenuEntry(stringResource(R.string.chat_select_text), MikaIcons.SelectText, "message-menu-select", onClick = onSelect))
            onShare?.let { add(MenuEntry(stringResource(R.string.chat_share_message), MikaIcons.Share, "message-menu-share", onClick = it)) }
            onSaveChecklist?.let { add(MenuEntry(stringResource(R.string.checklist_save_reply), MikaIcons.ListChecks, "message-menu-checklist", onClick = it)) }
            onSaveTask?.let { add(MenuEntry(stringResource(R.string.saved_task_save), MikaIcons.Star, "message-menu-save-task", onClick = it)) }
            onBranch?.let { add(MenuEntry(stringResource(R.string.chat_branch), MikaIcons.Route, "message-menu-branch", onClick = it)) }
            onBranchRetry?.let { add(MenuEntry(stringResource(R.string.chat_branch_retry), MikaIcons.Route, "message-menu-branch-retry", onClick = it)) }
            onEdit?.let { add(MenuEntry(stringResource(R.string.chat_edit_message), MikaIcons.Edit, "message-menu-edit", onClick = it)) }
            onWithdraw?.let { add(MenuEntry(stringResource(R.string.chat_withdraw_message), MikaIcons.Close, "message-menu-withdraw", onClick = it)) }
            onOpenProcess?.let { add(MenuEntry(stringResource(R.string.chat_view_process), MikaIcons.Clock, "message-menu-process", onClick = it)) }
            onOpenReport?.let {
                val title = stringResource(R.string.report_title)
                add(MenuEntry(reportNote?.let { note -> "$title · $note" } ?: title, MikaIcons.Chart, "message-menu-report", onClick = it))
            }
        },
        onDismiss = onDismiss,
        alignEnd = target.from == QuoteMessage.From.You,
        header = onReact?.let { react -> { ReactionBar(reaction, react, reactionFlight) } },
        lifted = target.lifted,
    )
}

/**
 * The row of reactions over a long-pressed reply; the one already picked sits on a tinted circle. With a
 * [flight], picking a new emoji lifts it off from where it sits here so it can fly to its badge.
 */
@Composable
internal fun ReactionBar(picked: String?, onPick: (String) -> Unit, flight: ReactionFlight? = null) {
    val c = MikaTheme.colors
    val shape = RoundedCornerShape(MikaRadius.Xxl)
    val spots = remember { mutableMapOf<String, Rect>() }
    Row(
        Modifier.floatShadow(c, shape).background(c.surface, shape).border(0.5.dp, c.hair, shape)
            .padding(horizontal = MikaSpace.S8, vertical = MikaSpace.S4).testTag("reaction-bar"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnswerMarkup.REACTIONS.forEach { emoji ->
            val on = emoji == picked
            val label = stringResource(R.string.chat_react_with, emoji)
            Box(
                Modifier.size(44.dp)
                    .onGloballyPositioned { spots[emoji] = it.boundsInRoot() }
                    .clip(CircleShape)
                    .background(if (on) c.fill else Color.Transparent, CircleShape)
                    .clickable(role = Role.Button, onClickLabel = label) {
                        // Picking the reaction already there takes it off, so nothing flies.
                        if (!on) spots[emoji]?.let { flight?.lift(emoji, it) }
                        onPick(emoji)
                    }
                    .semantics { contentDescription = label; selected = on }
                    .testTag("react-$emoji"),
                contentAlignment = Alignment.Center,
            ) { Text(emoji, style = MikaType.Headline) }
        }
    }
}

/**
 * A reaction under a bubble, overlapping its bottom edge a little, like a sticker. When [flight] is carrying
 * this [emoji] to the row [flightKey], the badge tells the flight where it sits, grows its chip in while the
 * emoji travels, and keeps its own emoji hidden until the flying one lands; then the emoji pops from 1.2x
 * back to size, as on Claude Duet. [popIn] does the landing alone, for a reaction that arrives without a pick.
 */
@Composable
internal fun ReactionBadge(
    emoji: String,
    description: String,
    modifier: Modifier = Modifier,
    flight: ReactionFlight? = null,
    flightKey: String? = null,
    popIn: Boolean = false,
) {
    val c = MikaTheme.colors
    val motion = MikaTheme.motion
    val mine = flight != null && flightKey != null && flight.key == flightKey && flight.emoji == emoji
    val chip = remember { Animatable(if (mine || popIn) 0f else 1f) }
    val glyph = remember { Animatable(if (popIn) 1.2f else 1f) }
    // Orbit's own reaction has no flight: the chip grows in and the emoji pops on it in the same beat.
    LaunchedEffect(Unit) {
        if (!popIn) return@LaunchedEffect
        launch { chip.animateTo(1f, motion.snappy()) }
        glyph.animateTo(1f, motion.pop())
    }
    LaunchedEffect(mine) {
        if (mine) {
            chip.snapTo(0f)
            chip.animateTo(1f, motion.snappy())
        } else if (!popIn) chip.snapTo(1f)
    }
    val popping = if (mine && flight != null && flight.landed) flight.id else -1
    LaunchedEffect(popping) {
        if (popping < 0) return@LaunchedEffect
        try {
            glyph.snapTo(1.2f)
            glyph.animateTo(1f, motion.pop())
        } finally {
            withContext(NonCancellable) { glyph.snapTo(1f) }
        }
        flight?.let { if (it.id == popping) it.clear() }
    }
    Box(
        modifier
            .onGloballyPositioned { if (mine) flight?.to = it.boundsInRoot() }
            .graphicsLayer { scaleX = chip.value; scaleY = chip.value; alpha = chip.value }
            .background(c.surface, CircleShape).border(1.5.dp, c.bg, CircleShape)
            .padding(horizontal = MikaSpace.S8, vertical = MikaSpace.S4)
            .semantics { contentDescription = description }
            .testTag("reaction-badge"),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            emoji,
            Modifier.graphicsLayer {
                val hidden = flight != null && flightKey != null && flight.key == flightKey && flight.emoji == emoji && !flight.landed
                alpha = if (hidden) 0f else 1f
                scaleX = glyph.value
                scaleY = glyph.value
            },
            style = MikaType.Body,
        )
    }
}

/**
 * A reaction on its way from the picker to its badge: the [emoji], where it was picked ([from]), the row it
 * belongs to ([key], set once the pick is known to land on a reply) and where that row's badge is laid out
 * ([to]). [landed] flips when the flying copy arrives, and the badge then takes over. Root coordinates.
 */
@Stable
internal class ReactionFlight {
    var id by mutableIntStateOf(0)
    var emoji by mutableStateOf<String?>(null)
    var from by mutableStateOf<Rect?>(null)
    var key by mutableStateOf<String?>(null)
    var to by mutableStateOf<Rect?>(null)
    var landed by mutableStateOf(false)

    fun lift(emoji: String, from: Rect) {
        id++
        key = null
        to = null
        landed = false
        this.from = from
        this.emoji = emoji
    }

    /** The picked emoji goes to the badge of row [key]. */
    fun aim(key: String) {
        if (emoji != null && !landed) this.key = key
    }

    fun clear() {
        emoji = null
        from = null
        key = null
        to = null
        landed = false
    }
}

/**
 * The picked emoji flying from the reaction bar to its badge on a critically damped spring, shrinking from the
 * bar's size to the badge's and rising a little on the way, so it reads as thrown. Dropped if no badge shows up.
 */
@Composable
internal fun BoxScope.ReactionGhost(f: ReactionFlight) {
    val emoji = f.emoji ?: return
    if (f.landed) return
    val id = f.id
    val motion = MikaTheme.motion
    val density = LocalDensity.current
    val progress = remember(id) { Animatable(0f) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    LaunchedEffect(id) {
        val to = withTimeoutOrNull(ReactionLandingWait) { snapshotFlow { f.to }.first { it != null } }
        if (to == null) {
            if (f.id == id) f.clear()
            return@LaunchedEffect
        }
        progress.animateTo(1f, motion.snappy())
        if (f.id == id) f.landed = true
    }
    val shrink = MikaType.Body.fontSize.value / MikaType.Headline.fontSize.value
    val rise = with(density) { MikaSpace.S24.toPx() }
    Box(Modifier.matchParentSize().onGloballyPositioned { origin = it.positionInRoot() }) {
        Text(
            emoji,
            Modifier
                .layout { measurable, _ ->
                    val placeable = measurable.measure(androidx.compose.ui.unit.Constraints())
                    val from = f.from ?: return@layout layout(0, 0) {}
                    val to = f.to ?: from
                    val t = progress.value
                    val x = from.center.x + (to.center.x - from.center.x) * t
                    val y = from.center.y + (to.center.y - from.center.y) * t - rise * sin(PI.toFloat() * t)
                    layout(placeable.width, placeable.height) {
                        placeable.place(
                            (x - origin.x - placeable.width / 2f).roundToInt(),
                            (y - origin.y - placeable.height / 2f).roundToInt(),
                        )
                    }
                }
                .graphicsLayer {
                    val scale = 1f + (shrink - 1f) * progress.value
                    scaleX = scale
                    scaleY = scale
                },
            style = MikaType.Headline,
        )
    }
}

/** The reaction a flight is aimed at, for rows inside the chat list. */
internal val LocalReactionFlight = compositionLocalOf<ReactionFlight?> { null }

/** How long a picked reaction waits for its badge before the flight is dropped. */
private const val ReactionLandingWait = 1_000L

/** 菜单开着时后面那层:安卓 12 起按出现的进度模糊([MenuBlur]),无障碍也只读菜单。菜单没开时什么也不加。 */
internal fun Modifier.behindMenu(open: Boolean, progress: () -> Float): Modifier =
    if (!open) this else this
        .then(
            if (GlassBlurSupported) Modifier.graphicsLayer {
                val r = MenuBlur.toPx() * progress()
                renderEffect = if (r >= 0.5f) BlurEffect(r, r, TileMode.Clamp) else null
            } else Modifier,
        )
        .clearAndSetSemantics {}

/** 把消息的纯文字放进剪贴板,提示一句「已复制」。 */
internal fun copyMessage(context: Context, text: String) {
    context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText(context.getString(R.string.app_name), text))
    Toast.makeText(context, context.getString(R.string.chat_copied), Toast.LENGTH_SHORT).show()
}

/** Hands the message's plain text to the system share sheet. */
internal fun shareMessage(context: Context, text: String) {
    val send = android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain")
        .putExtra(android.content.Intent.EXTRA_TEXT, text)
    runCatching {
        context.startActivity(android.content.Intent.createChooser(send, null).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

/** 引用怎么念给读屏:「引用 Mika:……」「引用你的话:……」。 */
@Composable
private fun quoteDescription(q: QuoteMessage.Quote): String =
    stringResource(if (q.from == QuoteMessage.From.Mika) R.string.chat_quoting_mika else R.string.chat_quoting_you, q.text)

/** 输入框上方待发的引用:左边一道竖线,引的内容最多两行,右边 × 去掉。 */
@Composable
internal fun QuoteChip(quote: QuoteMessage.Quote, onRemove: () -> Unit, modifier: Modifier = Modifier) {
    val c = MikaTheme.colors
    val remove = stringResource(R.string.chat_quote_remove)
    val said = quoteDescription(quote)
    Row(
        modifier.fillMaxWidth().testTag("quote-chip").cardSurface(c, QuoteShape).padding(start = MikaSpace.S12, top = MikaSpace.S8, bottom = MikaSpace.S8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(3.dp).height(30.dp).background(c.accent, CircleShape))
        Text(
            quote.text, Modifier.weight(1f).padding(start = MikaSpace.S12).semantics { contentDescription = said },
            style = MikaType.Caption, color = c.ink2, maxLines = 2, overflow = TextOverflow.Ellipsis,
        )
        Box(
            Modifier.size(MikaSize.IconButton).clip(CircleShape)
                .clickable(role = Role.Button, onClickLabel = remove, onClick = onRemove)
                .semantics { contentDescription = remove }
                .testTag("quote-remove"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(MikaIcons.Close, null, Modifier.size(14.dp), tint = c.ink3)
        }
    }
}

/** 用户的话里引的那条:气泡上方一小块淡色,最多两行。 */
@Composable
internal fun SentQuote(quote: QuoteMessage.Quote, maxWidth: Dp) {
    val c = MikaTheme.colors
    val said = quoteDescription(quote)
    Row(
        Modifier.padding(bottom = MikaSpace.S4).widthIn(max = maxWidth).background(c.ink.copy(alpha = 0.05f), QuoteShape)
            .padding(horizontal = MikaSpace.S12, vertical = MikaSpace.S8)
            .semantics(mergeDescendants = true) { contentDescription = said }
            .testTag("sent-quote"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(2.dp).height(16.dp).background(c.ink3, CircleShape))
        Text(quote.text, Modifier.padding(start = MikaSpace.S8), style = MikaType.Caption, color = c.ink2, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

private val QuoteShape = RoundedCornerShape(MikaRadius.Md)
