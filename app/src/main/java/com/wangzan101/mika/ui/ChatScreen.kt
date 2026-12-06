package com.wangzan101.mika.ui

import androidx.compose.foundation.gestures.scrollBy
import com.wangzan101.mika.cap.sandbox.AttachmentFailure
import com.wangzan101.mika.cap.sandbox.AttachmentFailureReason
import com.wangzan101.mika.chat.ChecklistSource
import com.wangzan101.mika.core.agent.QuoteMessage
import com.wangzan101.mika.core.record.ConversationTokens
import com.wangzan101.mika.core.agent.AttachedPage
import com.wangzan101.mika.i18n.trPlural
import com.wangzan101.mika.settings.FeatureFlags
import com.wangzan101.mika.ui.components.DirectionalIcon
import com.wangzan101.mika.ui.components.keepsKeyboard
import com.wangzan101.mika.ui.components.pageBackground
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.runtime.derivedStateOf
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.IntOffset
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.offset
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.sp
import com.wangzan101.mika.MikaApp
import com.wangzan101.mika.R
import com.wangzan101.mika.cap.web.KeptPage
import com.wangzan101.mika.chat.SharedFile
import com.wangzan101.mika.confirm.ConfirmationCopy
import com.wangzan101.mika.settings.Prerequisites
import com.wangzan101.mika.settings.RecommendedTask
import com.wangzan101.mika.settings.RecommendedTaskStore
import com.wangzan101.mika.takeover.Takeover
import com.wangzan101.mika.task.TaskGate
import com.wangzan101.mika.core.shell.BuiltinShellStatus
import com.wangzan101.mika.task.SteerNote
import com.wangzan101.mika.task.SteerState
import com.wangzan101.mika.task.TaskService
import com.wangzan101.mika.task.unconsumed
import com.wangzan101.mika.ui.components.BarIconButton
import com.wangzan101.mika.ui.components.ButtonKind
import com.wangzan101.mika.ui.components.ButtonSize
import com.wangzan101.mika.ui.components.GlassBackdrop
import com.wangzan101.mika.ui.components.GlassBar
import com.wangzan101.mika.ui.components.MikaButton
import com.wangzan101.mika.ui.components.MikaCard
import com.wangzan101.mika.ui.components.MikaDialog
import com.wangzan101.mika.ui.components.PageBackground
import com.wangzan101.mika.ui.components.TopBar
import com.wangzan101.mika.ui.components.cardSurface
import com.wangzan101.mika.ui.components.floatShadow
import com.wangzan101.mika.ui.components.glassSource
import com.wangzan101.mika.ui.components.rememberGlassBackdrop
import com.wangzan101.mika.ui.identity.MikaPresenceAvatar
import com.wangzan101.mika.ui.identity.PresenceState
import com.wangzan101.mika.ui.theme.MikaIcons
import com.wangzan101.mika.ui.theme.MikaMotion
import com.wangzan101.mika.ui.theme.MikaShapes
import com.wangzan101.mika.ui.theme.MikaSize
import com.wangzan101.mika.ui.theme.MikaTheme
import com.wangzan101.mika.ui.viewer.FileViewer
import com.wangzan101.mika.ui.theme.MikaType
import com.wangzan101.mika.voice.HoldToTalk
import com.wangzan101.mika.voice.VoiceSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalTime
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Stable
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Density
import kotlin.math.roundToInt
import kotlin.math.PI
import kotlin.math.sin
import com.wangzan101.mika.ui.theme.rememberMikaPhase
import com.wangzan101.mika.ui.theme.motion
import androidx.compose.animation.core.VisibilityThreshold
import com.wangzan101.mika.ui.plan.LivePlans
import com.wangzan101.mika.ui.plan.LivePlanCard
import com.wangzan101.mika.ui.plan.LivePlanSteps
import androidx.compose.ui.graphics.TransformOrigin
import com.wangzan101.mika.ui.theme.MikaSpace
import com.wangzan101.mika.ui.theme.MikaRadius
import com.wangzan101.mika.ui.theme.indicator
import com.wangzan101.mika.ui.theme.indicatorSurface
import com.wangzan101.mika.ui.theme.attentionInk
import com.wangzan101.mika.ui.theme.errorInk
import com.wangzan101.mika.ui.components.HoldToAllowButton
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode

/**
 * 对话页:顶栏(左边打开侧栏、中间对话标题和此刻在做什么、右边新对话),对话在顶栏和玻璃输入栏之间滚动。
 * 进行中是一行状态加一条竖线步骤,不套卡片;要你处理时停在当前步,下面一张白卡;完成后过程收成一行,回答直接排在背景上。
 * Agent 的虚拟屏以悬浮小窗([AgentPip])盖在对话上,不占布局。
 */
@Composable
fun ChatScreen(
    vm: ChatViewModel,
    check: Prerequisites.Check,
    frames: StateFlow<Bitmap?>,
    webOpen: StateFlow<Boolean>,
    /** 小窗直接操作的入口(点/滑/返回注入到虚拟屏);屏没建好或任务结束时为 null。 */
    pipInput: StateFlow<com.wangzan101.mika.cap.phone.display.PipInput?> = MutableStateFlow(null),
    /** 用户在设置里开了「允许我在小窗里直接操作」。 */
    pipOperateEnabled: Boolean = false,
    reduceMotion: Boolean,
    /** 左上角菜单:打开侧栏。 */
    onOpenDrawer: () -> Unit,
    onOpenFiles: () -> Unit = {},
    /** 被拦下的提示里的「去设置」。 */
    openSettings: () -> Unit,
    openRun: (String) -> Unit = {},
    /** The task needs the phone but phone control is not ready: a line under the last turn links to setup. */
    phoneSetupNeed: com.wangzan101.mika.cap.phone.setup.PhoneSetupPrompt.Need? = null,
    /** Whether the running task's app sound was restored by the user (the live view's mute button follows it). */
    pipSoundOn: StateFlow<Boolean>? = null,
    onOpenBrowser: () -> Unit = {},
    /** Opens a finished run's report and its step-by-step playback. */
    openReport: (String) -> Unit = {},
    openPlayback: (String) -> Unit = {},
    /** Opens a voice call with Orbit; null keeps the header's hands-free call. */
    onVoiceCall: (() -> Unit)? = null,
    /** The phone-control helper's status when it has dropped after being set up; null while it runs or was never set up. */
    helperDropped: BuiltinShellStatus? = null,
    onReconnectHelper: () -> Unit = {},
    openPhoneSetup: () -> Unit = {},
    /** 按运行记录取依据的来处(「来源」胶囊和点开后的截图);读盘的活由调用方放到后台线程。 */
    loadSource: suspend (runId: String) -> EvidenceSource? = { null },
    openSource: (runId: String?, legacyText: String?) -> Unit = { _, _ -> },
    /** 输入栏按住说话从这里开会话;null 时只能打字。 */
    voice: VoiceSource? = null,
    /** 「还不能语音输入」里的「去选」。 */
    openSpeechModel: () -> Unit = {},
    /** 输入框里还没发出的字，交给「教 Mika」预填，不会自己开始。 */
    onOpenTeach: (String) -> Unit = {},
    /** 首页推荐任务。不传时用本机保存的那一份;测试传入单独的存储,避免改到用户的数据。 */
    recommendations: RecommendedTaskStore? = null,
    /** Saved checklists and multi-step tasks; null uses the app's (tests pass their own). */
    checklists: com.wangzan101.mika.chat.SavedChecklistStore? = null,
    workflows: com.wangzan101.mika.workflow.WorkflowRuntime? = null,
    onOpenOrbitHub: () -> Unit = {},
    onVoiceListeningChanged: (Boolean) -> Unit = {},
    primaryBottomInset: Dp = 0.dp,
    /** The name the user gave in the first-run flow, for the greeting; blank when none. */
    userName: String = "",
    /** Right after the first-run flow: three starters shown in place of the saved suggestions until a message is sent. */
    starters: List<RecommendedTask>? = null,
    onStartersUsed: () -> Unit = {},
) {
    DisposableEffect(vm) {
        onDispose { onVoiceListeningChanged(false) }
    }
    val phoneSetupNeeded = phoneSetupNeed != null
    val soundOn by (pipSoundOn ?: remember { MutableStateFlow(false) }).collectAsState()
    // A hands-free call with Orbit, opened from the header's call button.
    var calling by rememberSaveable { mutableStateOf(false) }
    val onCallOrbit: () -> Unit = { calling = true }
    if (calling) OrbitCallScreen(vm, check, voice, openSpeechModel) { calling = false }
    val recommendationStore = recommendations
        ?: (LocalContext.current.applicationContext as? MikaApp)?.recommendedTasks
    val recommendedTasksFlow = remember(recommendationStore) {
        recommendationStore?.also { it.ensureLoaded { ChatCopy.recommendationSeeds() }; it.retire(ChatCopy.retiredSeeds) { ChatCopy.recommendationSeeds() } }?.tasks
            ?: MutableStateFlow<List<RecommendedTask>>(emptyList())
    }
    val recommendedTasks by recommendedTasksFlow.collectAsState()
    val ui by vm.ui.collectAsState()
    val isSideChat = remember(ui.conversationId) { vm.isSideChat(ui.conversationId) }
    var channel by remember(ui.conversationId) { mutableStateOf(vm.channelInfo(ui.conversationId)) }
    LaunchedEffect(vm, ui.conversationId) {
        val id = ui.conversationId
        vm.workspaceChanges.collect { changed -> if (changed == id) channel = vm.channelInfo(id) }
    }
    val pendingJump by vm.jump.collectAsState()
    val others by vm.otherRunning.collectAsState()
    val keptAny by vm.keptPage.collectAsState()
    // 只管这个对话留下的那一页
    val kept = keptAny?.takeIf { it.conversationId == ui.conversationId }
    // 注册文字的 Android 状态保存;平时由进程内的 ViewModel 管理完整会话草稿。
    rememberSaveable(vm, saver = androidx.compose.runtime.saveable.listSaver(
        save = { model: ChatViewModel -> model.saveDraftTexts() },
        restore = { saved -> vm.also { it.restoreDraftTexts(saved) } },
    )) { vm }
    val input = ui.input
    // 推荐任务可以直接填进空输入框;已有内容时先确认,不能因误触把草稿换掉。
    var pendingExample by remember { mutableStateOf<String?>(null) }
    // Saved tasks with fill-in fields (item 8): pick one and fill its fields before it goes into the composer.
    var fillTaskPrompt by rememberSaveable(ui.conversationId) { mutableStateOf<String?>(null) }
    var fillTaskTitle by rememberSaveable(ui.conversationId) { mutableStateOf("") }
    val fillDraft: (String) -> Unit = { prompt -> if (vm.ui.value.input.isEmpty()) vm.input(prompt) else pendingExample = prompt }
    val pickTask: (RecommendedTask) -> Unit = { task ->
        if (task.fillIn && com.wangzan101.mika.settings.TaskTemplate.fields(task.prompt).isNotEmpty()) {
            fillTaskTitle = task.title
            fillTaskPrompt = task.prompt
        } else fillDraft(task.prompt)
    }
    // Checklists and multi-step tasks (item 8) and device folders (item 31), opened from the attach menu.
    val checklistStore = checklists ?: (LocalContext.current.applicationContext as? MikaApp)?.savedChecklists
    val workflowRuntime = workflows ?: (LocalContext.current.applicationContext as? MikaApp)?.workflows
    var showChecklists by remember(ui.conversationId) { mutableStateOf(false) }
    var checklistIncoming by remember(ui.conversationId) { mutableStateOf<ChecklistSource?>(null) }
    var showWorkflows by rememberSaveable { mutableStateOf(false) }
    var saveTaskPrompt by remember(ui.conversationId) { mutableStateOf<String?>(null) }
    var deviceBrowserConversation by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(ui.conversationId, deviceBrowserConversation) {
        if (deviceBrowserConversation != null && deviceBrowserConversation != vm.ui.value.conversationId) deviceBrowserConversation = null
    }
    deviceBrowserConversation?.takeIf { it == ui.conversationId }?.let { id ->
        DeviceFileBrowser(vm, id) { deviceBrowserConversation = null }
    }
    var retryFailures by remember { mutableStateOf<Pair<String, String>?>(null) }
    var voiceHolding by remember { mutableStateOf(false) }
    var voiceListening by remember { mutableStateOf(false) }
    var editRequest by remember { mutableIntStateOf(0) }
    var composerHeight by rememberSaveable { mutableIntStateOf(0) }
    var attachOpen by rememberSaveable { mutableStateOf(false) }
    var topHeight by rememberSaveable { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // 从搜索或文件库跳过来时,短暂高亮目标行;新跳转带新 serial,会重新计时。
    var jumpHighlight by remember { mutableStateOf<ChatJump?>(null) }
    LaunchedEffect(jumpHighlight) {
        val active = jumpHighlight ?: return@LaunchedEffect
        delay(JUMP_HIGHLIGHT_MS)
        if (jumpHighlight == active) jumpHighlight = null
    }

    // 只有原本跟着最新消息时才继续跟随。这个状态与列表位置一起跨页面保存。
    var followingTail by rememberSaveable { mutableStateOf(true) }
    var previousScrollMarker by rememberSaveable { mutableStateOf<String?>(null) }
    var previousConversation by rememberSaveable { mutableStateOf<String?>(null) }
    // Store small per-conversation viewport snapshots in the existing saved UI state.
    var savedPositions by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    DisposableEffect(ui.conversationId) {
        val id = ui.conversationId
        onDispose {
            if (id != null) {
                val other = savedPositions.chunked(4).filter { it.size == 4 && it[0] != id }.flatten()
                savedPositions = ArrayList((other + listOf(id, listState.firstVisibleItemIndex.toString(),
                    listState.firstVisibleItemScrollOffset.toString(), if (followingTail) "1" else "0")).takeLast(400))
            }
        }
    }
    val tailThresholdPx = with(density) { 240.dp.roundToPx() }
    LaunchedEffect(listState, tailThresholdPx) {
        var wasScrolling = false
        snapshotFlow { listState.isScrollInProgress to listState.nearTail(tailThresholdPx) }.collect { (scrolling, nearTail) ->
            if (scrolling || wasScrolling) followingTail = nearTail
            wasScrolling = scrolling
        }
    }

    // Jump to latest: offered once the newest message is more than about a screen below; replies that arrive
    // while the user is up there are counted on the button until they are back at the bottom.
    LaunchedEffect(starters != null, ui.exchanges.isNotEmpty()) { if (starters != null && ui.exchanges.isNotEmpty()) onStartersUsed() }
    val farFromLatest by remember(listState) { derivedStateOf { listState.farFromTail() } }
    val showJumpToLatest = farFromLatest && ui.exchanges.isNotEmpty()
    val replyCount = chatReplyCount(ui.exchanges)
    var seenReplies by rememberSaveable(ui.conversationId) { mutableIntStateOf(replyCount) }
    LaunchedEffect(showJumpToLatest, followingTail, replyCount) { if (!showJumpToLatest || followingTail) seenReplies = replyCount }

    // 返回聊天时同一条内容不重新滚动；新进展仅在跟随末尾时滚动。
    // 目标行直接由当前 UI 状态计算:layoutInfo 还是上一帧的测量结果,发送后立即读它会滚到旧的末尾。
    val last = ui.exchanges.lastOrNull()
    val rowCount = chatItemCount(ui.exchanges, kept, if (phoneSetupNeeded && ui.exchanges.isNotEmpty()) -1 else null, hasBlocked = ui.blocked != null, operatingPhone = ui.operatingPhone)
    val scrollMarker = "${ui.conversationId}:${ui.exchanges.size}:${last?.steps?.size}:${last?.steers?.size}:${last?.status?.hashCode()}:${ui.blocked?.hashCode()}"
    val jump = pendingJump?.takeIf { it.conversationId == ui.conversationId }
    // 目标行的高亮:只在目标还是当前对话时算。
    val highlightKey = jumpHighlight
        ?.takeIf { it.conversationId == ui.conversationId }
        ?.let { chatTargetKey(ui.exchanges, it.target) }
    LaunchedEffect(scrollMarker, jump) {
        // 从搜索或文件库过来:先滚到目标消息,期间不要跟末尾;目标不在了就退回原来的逻辑。
        if (jump != null) {
            val keys = chatItemKeys(ui.exchanges, kept, if (phoneSetupNeeded && ui.exchanges.isNotEmpty()) -1 else null, hasBlocked = ui.blocked != null, operatingPhone = ui.operatingPhone)
            val index = chatTargetKey(ui.exchanges, jump.target)?.let(keys::indexOf) ?: -1
            if (index >= 0) {
                previousScrollMarker = scrollMarker
                previousConversation = ui.conversationId
                followingTail = false
                listState.scrollToItem(index)
                jumpHighlight = jump
                vm.consumeJump(jump)
                return@LaunchedEffect
            }
            vm.consumeJump(jump)
        }
        if (previousScrollMarker == scrollMarker) return@LaunchedEffect
        val firstEntry = previousScrollMarker == null
        val changedConversation = previousConversation != ui.conversationId
        previousScrollMarker = scrollMarker
        previousConversation = ui.conversationId
        if (changedConversation) {
            val saved = savedPositions.chunked(4).lastOrNull { it.size == 4 && it[0] == ui.conversationId }
            val index = saved?.get(1)?.toIntOrNull()
            val offset = saved?.get(2)?.toIntOrNull()
            if (index != null && offset != null && rowCount > 0) {
                followingTail = saved?.get(3) == "1"
                listState.scrollToItem(index.coerceIn(0, rowCount - 1), offset.coerceAtLeast(0))
                return@LaunchedEffect
            }
            followingTail = true
        }
        if (!firstEntry && !changedConversation && !followingTail) return@LaunchedEffect
        if (rowCount > 0) {
            if (firstEntry || changedConversation || reduceMotion) listState.scrollToItem(rowCount - 1)
            else listState.animateScrollToItem(rowCount - 1)
        }
    }
    // 流式文字增长时跟住底部；用户主动向上翻看过程时不拉回去。
    LaunchedEffect(last?.draft?.length) {
        if (last?.draft.isNullOrEmpty() || !followingTail || listState.isScrollInProgress) return@LaunchedEffect
        val layout = listState.layoutInfo
        val end = layout.totalItemsCount - 1
        val draft = layout.visibleItemsInfo.firstOrNull { it.index == end } ?: return@LaunchedEffect
        val tailGap = draft.offset + draft.size - layout.viewportEndOffset
        if (tailGap > with(density) { 240.dp.roundToPx() }) return@LaunchedEffect
        val viewport = layout.viewportEndOffset - layout.viewportStartOffset
        val offset = (draft.size - viewport + with(density) { 12.dp.roundToPx() }).coerceAtLeast(0)
        listState.scrollToItem(end, offset)
    }

    // 输入栏变高(多半是输入法弹起,也可能是附件、多行输入):原本跟着最新消息时,对话流一起往上顶同样的距离,
    // 最后一条仍贴着输入栏;用户正往上翻看时不动。变矮时列表到底自己会收回来。
    var lastComposerHeight by remember { mutableIntStateOf(composerHeight) }
    LaunchedEffect(composerHeight) {
        val grown = composerHeight - lastComposerHeight
        lastComposerHeight = composerHeight
        if (grown > 0 && followingTail && !listState.isScrollInProgress) listState.scrollBy(grown.toFloat())
    }

    // 已结束各轮的运行小结:每轮结束那一行写这一轮的 token,顶栏闲着时写这个对话合起来的
    val endedRuns = ui.exchanges.filter { !it.status.isActive() }.mapNotNull { it.runId }
    val runMetrics = rememberRunMetrics(endedRuns)

    val c = MikaTheme.colors
    val backdrop = rememberGlassBackdrop()
    val context = LocalContext.current
    /** 长按了的那条消息;菜单开着(收起的动画放完才清掉)。 */
    var menu by remember { mutableStateOf<MessageTarget?>(null) }
    /** 选了「选择文字」的那条:它换回系统的长按选中;换对话时清掉。 */
    var selecting by remember(ui.conversationId) { mutableStateOf<String?>(null) }
    /** 菜单出现的进度:0 是没有,1 是完全出来;关了动画时直接到位。 */
    val lift = remember { Animatable(0f) }
    LaunchedEffect(menu) {
        if (menu != null) {
            lift.animateTo(1f, MikaMotion.specs(reduceMotion).spatialDefault())
        }
    }
    LaunchedEffect(ui.pendingSharedDraft, ui.sharedDraft) {
        if (ui.pendingSharedDraft != null || ui.sharedDraft != null) {
            pendingExample = null
            if (menu != null) {
                lift.snapTo(0f)
                menu = null
            }
        }
    }
    // A reaction picked in the menu flies to its badge (see [ReactionGhost]).
    val reactionFlight = remember { ReactionFlight() }
    /** 收起菜单:倒着放一遍出现的动画,放完再清掉;[then] 当场做。 */
    fun closeMenu(then: () -> Unit = {}) {
        then()
        scope.launch {
            lift.animateTo(0f, MikaMotion.specs(reduceMotion).spatialFast())
            menu = null
        }
    }
    // One place decides what a message offers: the long-press menu and TalkBack's custom actions both use it.
    // closeMenu is harmless when no menu is open, so a TalkBack action runs the same handler.
    val actionsFor: (MessageTarget) -> MessageActions = { m ->
            val pending = withdrawableSteer(ui.exchanges, m.key)
            val canEdit = input.isBlank() && ui.quote == null && ui.attachments.isEmpty() && !ui.importing
            val branchTurn = vm.branchTurn(m.key)
            val retryTurn = vm.retryTurn(m.key)
            // Orbit's finished reply in an exchange (key "r<index>") takes a reaction
            val reactable = m.key.takeIf { m.from == QuoteMessage.From.Mika && it.startsWith("r") }?.drop(1)?.toIntOrNull()
                ?.let(ui.exchanges::getOrNull)?.takeIf { it.status is ExchangeStatus.Done && it.runId != null }
            // A finished task's run: how it went and its report (with what it cost), from the menu, not the page.
            val run = reactable?.takeIf { it.steps.isNotEmpty() }?.runId
            MessageActions(
                openProcess = run?.let { id -> { closeMenu { openRun(id) } } },
                openReport = run?.let { id -> { closeMenu { openReport(id) } } },
                reportNote = run?.let { id -> ConversationTokens.turn(runMetrics[id])?.let(ChatTokensCopy::amount) },
                copy = { closeMenu { copyMessage(context, m.text) } },
                quote = { closeMenu { vm.quote(m.from, m.text) } },
                select = {
                    closeMenu {
                        selecting = m.key
                        Toast.makeText(context, context.getString(R.string.chat_select_hint), Toast.LENGTH_SHORT).show()
                    }
                },
                branch = branchTurn?.let { turn -> {
                    closeMenu {
                        scope.launch {
                            val id = vm.branchFrom(turn)
                            val copy = vm.branchCopy.value
                            val message = when {
                                id == null -> R.string.chat_branch_failed
                                copy?.truncated == true -> R.string.chat_branch_attachments_skipped
                                else -> R.string.chat_branch_done
                            }
                            Toast.makeText(context, context.getString(message), Toast.LENGTH_SHORT).show()
                            vm.clearBranchCopy()
                        }
                    }
                } },
                branchRetry = retryTurn?.let { turn -> {
                    closeMenu {
                        scope.launch {
                            val result = vm.branchBefore(turn)
                            val message = when {
                                result == null -> R.string.chat_branch_failed
                                result.needsReattach -> R.string.chat_branch_attachments_readd
                                vm.branchCopy.value?.truncated == true -> R.string.chat_branch_attachments_skipped
                                else -> R.string.chat_branch_done
                            }
                            if (result != null && result.failures.isNotEmpty() && vm.ui.value.conversationId == result.conversationId) {
                                val details = result.failures.joinToString("\n") { failure ->
                                    val reason = when (failure.status) {
                                        com.wangzan101.mika.chat.RetryAttachmentStatus.MISSING -> R.string.chat_retry_missing
                                        com.wangzan101.mika.chat.RetryAttachmentStatus.OVER_LIMIT -> R.string.chat_retry_limit
                                        else -> R.string.chat_retry_failed
                                    }
                                    context.getString(reason, failure.path.substringAfterLast('/'))
                                }
                                val screenHint = if (result.screenNeedsReattach) "\n" + context.getString(R.string.chat_branch_attachments_readd) else ""
                                retryFailures = result.conversationId to (details + screenHint)
                            } else if (result == null || vm.ui.value.conversationId == result.conversationId) {
                                Toast.makeText(context, context.getString(message), Toast.LENGTH_SHORT).show()
                            }
                            vm.clearBranchCopy()
                        }
                    }
                } },
                edit = if (pending != null && canEdit && editableSteer(pending.text)) ({ closeMenu {
                    vm.editSteer(pending.id)?.let { editRequest++ }
                } }) else null,
                withdraw = pending?.let { n -> ({ closeMenu { vm.withdrawSteer(n.id) } }) },
                share = { closeMenu { shareMessage(context, m.text) } },
                react = reactable?.runId?.let { runId -> { emoji: String -> reactionFlight.aim(m.key); closeMenu { vm.react(runId, emoji) } } },
                reaction = reactable?.reaction,
                saveTask = if (recommendationStore != null && m.from == QuoteMessage.From.You && m.text.isNotBlank()) ({
                    closeMenu { saveTaskPrompt = m.text }
                }) else null,
                saveChecklist = if (checklistStore != null && m.from == QuoteMessage.From.Mika && m.text.isNotBlank() && ui.conversationId != null) ({
                    closeMenu {
                        checklistIncoming = ChecklistSource(ui.conversationId!!, m.key, m.text)
                        showChecklists = true
                    }
                }) else null,
            )
    }
    val currentActions by rememberUpdatedState(actionsFor)
    val menuHost = remember(selecting) {
        MessageMenuHost(selecting, actions = { currentActions(it) }, reply = { vm.quote(it.from, it.text) }) { menu = it }
    }
    val menuOpen = menu != null
    // Rows settle on a spring when the list changes (a send, a new step, a status line), except while a reply
    // streams and on the frames right after switching conversation; see [LocalSettleRows].
    var settledConversation by remember { mutableStateOf(ui.conversationId) }
    LaunchedEffect(ui.conversationId) {
        withFrameNanos { }
        withFrameNanos { }
        settledConversation = ui.conversationId
    }
    val streaming = !last?.draft.isNullOrEmpty()
    val settleRows = !reduceMotion && !streaming && settledConversation == ui.conversationId
    // A plain message just sent flies from the composer into its bubble (see [SendGhost]).
    val flight = remember { SendFlight() }
    val typed = remember { TypedText() }
    PageBackground {
        CompositionLocalProvider(LocalMessageMenu provides menuHost, LocalSettleRows provides settleRows, LocalSendFlight provides flight,
            LocalReactionFlight provides reactionFlight.takeUnless { reduceMotion }) {
            LazyColumn(
                Modifier.fillMaxSize().behindMenu(menuOpen) { lift.value }.voiceDim(voiceHolding, reduceMotion)
                    .headerFade { topHeight }.glassSource(backdrop),
                state = listState,
                contentPadding = with(density) {
                    PaddingValues(
                        start = MikaSpace.S16, end = MikaSpace.S16, top = topHeight.toDp() + MikaSpace.S4, bottom = composerHeight.toDp() + MikaSpace.S12,
                    )
                },
            ) {
                if (ui.exchanges.isEmpty() && ui.blocked == null) {
                    item("empty") {
                        // The welcome screen fades out under the first message instead of vanishing in one frame.
                        val welcomeMotion = if (reduceMotion) Modifier else Modifier.animateItem(
                            fadeInSpec = MikaMotion.specs(false).effectsDefault(), placementSpec = null,
                            fadeOutSpec = MikaMotion.specs(false).effectsFast(),
                        )
                        Box(welcomeMotion) {
                            if (isSideChat || channel != null) {
                                Column(Modifier.fillMaxWidth().padding(horizontal = MikaSpace.S8, vertical = 52.dp)) {
                                    Text(channel?.name ?: stringResource(R.string.orbit_side_chat), style = MikaType.LargeTitle, color = c.ink)
                                    val description = channel?.description?.takeIf { it.isNotBlank() }
                                        ?: stringResource(if (isSideChat) R.string.orbit_side_context else R.string.orbit_channel_empty)
                                    Text(description, Modifier.padding(top = MikaSpace.S12), style = MikaType.Body, color = c.ink2)
                                }
                            } else EmptyState(ui.conversationId, starters ?: recommendedTasks, others.size, onOpenDrawer, userName, onPick = pickTask)
                        }
                    }
                }
                ui.exchanges.forEachIndexed { i, ex ->
                    val backgroundNote = i == ui.exchanges.lastIndex && ui.operatingPhone
                    exchange(
                        i, ex, ui.conversationId, ui.takeoverStage, vm, reduceMotion, backgroundNote, openRun, loadSource, openSource, kept,
                        highlightKey = highlightKey,
                        tokens = ConversationTokens.turn(ex.runId?.let(runMetrics::get)),
                        recover = { resume ->
                            val label = if (resume) R.string.chat_resume_request else R.string.chat_restart_request
                            vm.send(context.getString(label, ex.goal), check)
                        },
                        openReport = openReport,
                    )
                }
                if (phoneSetupNeeded && ui.exchanges.isNotEmpty()) item("phone-setup") { PhoneSetupLine(openPhoneSetup) }
                ui.blocked?.let { problems ->
                    item("blocked") {
                        NeedCard(
                            stringResource(R.string.chat_cannot_start),
                            stringResource(R.string.chat_missing, problems.joinToString(stringResource(R.string.list_sep)) { StatusCopy.banner(it).title }),
                        ) {
                            CardButton(stringResource(R.string.ok_got_it), onClick = vm::dismissBlocked)
                            CardButton(stringResource(R.string.chat_go_settings), primary = true, onClick = { vm.dismissBlocked(); openSettings() })
                        }
                    }
                }
            }
        }

        // 没有任务在跑、这个对话留着一页在后台运行时:顶栏写「后台保持着 1 个网页」;都没有时写这个对话用了多少 token
        // The conversation token total no longer sits in the header (it crowded the orb); each turn still shows its own.
        val sub: Pair<String, ChatCopy.Tone?>? = ChatCopy.subtitle(last, last?.let(vm::livePlace))
            ?: kept?.let { ChatCopy.KEPT_PAGE to ChatCopy.Tone.Ok }
        // Side chats and channels get a focus header: back to Main Chat, and a pill naming where you are.
        val focus = isSideChat || channel != null
        val presence = settledPresence(presenceSignal(last, voiceListening, typing = input.isNotBlank()))
        val subColor = when (sub?.second) {
            ChatCopy.Tone.Accent -> c.accent
            ChatCopy.Tone.Warn -> c.warn
            ChatCopy.Tone.Ok -> c.ok
            null -> Color.Unspecified
        }
        Column(Modifier.behindMenu(menuOpen) { lift.value }.onSizeChanged { topHeight = it.height }) {
            // Glass behind the header: messages scroll under it, blurred and dimmed, fading out below the bar.
            // Laid out at zero height so it never pushes the header or the chat down.
            val scrimHeight = with(LocalDensity.current) { topHeight.toDp() } + HeaderFade
            Box(
                Modifier.fillMaxWidth()
                    .layout { m, cons ->
                        val p = m.measure(cons.copy(minHeight = 0, maxHeight = androidx.compose.ui.unit.Constraints.Infinity))
                        layout(p.width, 0) { p.placeRelative(0, 0) }
                    }
                    .height(scrimHeight),
            ) { com.wangzan101.mika.ui.components.FadingGlassScrim(Modifier.fillMaxSize(), backdrop) }
            TopBar(
                "",
                left = if (focus) MikaIcons.Back else MikaIcons.Menu,
                leftLabel = stringResource(if (focus) R.string.orbit_main_chat else R.string.chat_menu),
                onLeft = if (focus) ({ if (vm.canSwitch()) vm.openMainChat() }) else onOpenDrawer,
                // 别的对话里还有任务在跑(并行时):菜单上一个小圆点,侧栏「进行中」里能切过去
                leftBadge = !focus && others.isNotEmpty(),
                right = {
                    // One call button in place of Files and New chat: both are a tap away in the sidebar.
                    BarIconButton(MikaIcons.Call, stringResource(R.string.orbit_call_orbit), onCallOrbit, pill = true)
                },
                titleIcon = if (focus) {
                    {
                        FocusPill(
                            presence,
                            title = channel?.name?.let { "# $it" } ?: stringResource(R.string.orbit_side_chat),
                            status = sub?.first ?: channel?.description?.takeIf { it.isNotBlank() },
                            statusColor = subColor,
                            onOpenHub = onOpenOrbitHub,
                        )
                    }
                } else {
                    { OrbitHubButton(presence, onOpenOrbitHub) }
                },
                centerTitle = true,
                barHeight = if (focus) maxOf(orbitHeaderBarHeight(), 60.dp) else orbitHeaderBarHeight(hasSubtitle = sub != null),
                subtitle = if (focus) null else sub?.first,
                subtitleColor = subColor,
                background = Color.Transparent,
            )
            // The phone-control helper dropped after it had been set up: one short notice with one tap to reconnect,
            // shown once per drop and gone after a few seconds (a tap on it closes it sooner). Nothing stays on the
            // page: a task that needs apps still says so where it waits, and the sidebar keeps its status line.
            // Only after it has stayed down a moment: the helper reconnects by itself at launch, and that must not flash.
            var dropNoticed by rememberSaveable { mutableStateOf(false) }
            var dropShowing by remember { mutableStateOf(false) }
            val dropped = helperDropped != null
            LaunchedEffect(dropped) {
                if (!dropped) {
                    dropNoticed = false
                    dropShowing = false
                    return@LaunchedEffect
                }
                if (dropNoticed) return@LaunchedEffect
                delay(HELPER_DROP_GRACE_MS)
                dropNoticed = true
                dropShowing = true
            }
            // Stays while a reconnect it started is under way, then leaves on its own.
            val reconnecting = helperDropped == BuiltinShellStatus.Connecting
            LaunchedEffect(dropShowing, reconnecting) {
                if (dropShowing && !reconnecting) {
                    delay(HELPER_NOTICE_MS)
                    dropShowing = false
                }
            }
            AnimatedVisibility(
                dropShowing && dropped, enter = MikaTheme.motion.enter(TransformOrigin(0.5f, 0f)),
                exit = MikaTheme.motion.exit(TransformOrigin(0.5f, 0f)),
            ) {
                helperDropped?.let { HelperDropNotice(it, onReconnectHelper, openPhoneSetup, onDismiss = { dropShowing = false }) }
            }
        }

        // Files can go with a new task, a queued next task, or a message to the running task.
        // Only an answer to the task's own question is words-only.
        val canAttachNow = ui.attachEnabled && (ui.composer != ComposerMode.Answer || ui.followUpMode == FollowUpMode.Queue)
        // Pickers stay registered while attachments are enabled, so a result still arrives after the menu closes.
        val attachActions = if (ui.attachEnabled) androidx.compose.runtime.key(ui.conversationId) {
            val conversation = ui.conversationId
            rememberAttachActions(onPicked = { vm.attach(it, conversation) })
        } else null
        LaunchedEffect(canAttachNow) { if (!canAttachNow) attachOpen = false }
        // Scrolled up away from the newest message: a small glass arrow above the message bar brings you back.
        AnimatedVisibility(
            showJumpToLatest && !followingTail && !menuOpen && !attachOpen,
            Modifier.align(Alignment.BottomCenter)
                .padding(bottom = with(density) { composerHeight.toDp() } + MikaSpace.S12),
            enter = MikaTheme.motion.enter(TransformOrigin(0.5f, 1f)),
            exit = MikaTheme.motion.exit(TransformOrigin(0.5f, 1f)),
        ) {
            JumpToLatest(unreadSince(seenReplies, replyCount), backdrop) {
                followingTail = true
                scope.launch {
                    val end = listState.layoutInfo.totalItemsCount - 1
                    listState.scrollToTail(end, animate = !reduceMotion)
                }
            }
        }
        Composer(
            Modifier.align(Alignment.BottomCenter).behindMenu(menuOpen) { lift.value }
                .onSizeChanged { composerHeight = it.height },
            minBottom = primaryBottomInset,
            backdrop = backdrop,
            text = input,
            draftKey = ui.conversationId,
            onText = vm::input,
            mode = ui.composer,
            hasHistory = ui.exchanges.isNotEmpty(),
            onSend = {
                // Only a plain new message flies: no attachment, quote or running task to hand it to.
                val plain = !reduceMotion && ui.composer == ComposerMode.Idle && ui.attachments.isEmpty() && ui.quote == null
                val words = input.trim()
                val next = "u${ui.exchanges.size}"
                val from = typed.rect()
                if (vm.send(input, check) && plain && words.isNotEmpty() && from != null) flight.start(next, words, from, density)
            },
            typed = typed,
            onStop = vm::cancel,
            followUpMode = ui.followUpMode,
            queued = ui.queued,
            onFollowUpMode = vm::setFollowUpMode,
            onCancelQueued = { id ->
                if (!vm.cancelQueued(id)) Toast.makeText(context, context.getString(R.string.follow_up_already_started), Toast.LENGTH_SHORT).show()
            },
            onEditQueued = { id -> vm.editQueued(id)?.let { editRequest++ } },
            onStartQueued = vm::startQueued,
            followUpStatus = last?.status?.takeIf { it.isActive() },
            attachOpen = attachOpen && canAttachNow,
            onAttachOpen = if (canAttachNow) ({ attachOpen = it }) else null,
            // Answering the task's question takes words only: the plus stays and a tap explains why.
            attachBlocked = ui.attachEnabled && ui.composer == ComposerMode.Answer && ui.followUpMode == FollowUpMode.Steer,
            attachments = ui.attachments,
            importing = ui.importing,
            rejected = ui.rejectedAttachments,
            overLimit = ui.overLimit,
            reduceMotion = reduceMotion,
            onRemove = vm::removeAttachment,
            onDismissRejected = vm::dismissRejected,
            quote = ui.quote,
            onRemoveQuote = vm::clearQuote,
            voice = voice,
            // 说的话接在已有的字后面;任务在跑时发出去就是插话
            onVoiceText = { vm.input(HoldToTalk.join(vm.ui.value.input, it)) },
            // 松开在「在听」卡片里:接上已有的字直接发出;发不出去(比如还在导入附件)就留在输入框里
            onVoiceSend = {
                val text = HoldToTalk.join(vm.ui.value.input, it)
                vm.input(text)
                vm.send(text, check)
            },
            onPickSpeech = openSpeechModel,
            steerTarget = if (ui.followUpMode == FollowUpMode.Steer) last?.goal?.let(ChatCopy::plainTitle) else null,
            onVoiceHolding = { voiceHolding = it },
            onVoiceListening = { voiceListening = it; onVoiceListeningChanged(it) },
            editorial = true,
            editRequest = editRequest,
        )
        // Over the composer, so the message lifts off from where it was typed.
        if (!reduceMotion) SendGhost(flight)

        // 小画面每一帧都在变:帧、网页标记和小窗输入在 PipFeed 里收集,整个对话页不跟着重组
        PipFeed(frames, webOpen, pipInput, ui.pip) { frame, webContent, pipInputLive ->
        AgentPip(
            pip = ui.pip,
            frame = frame,
            webContent = webContent,
            pipInput = pipInputLive,
            operateEnabled = pipOperateEnabled,
            reduceMotion = reduceMotion,
            topInset = topHeight.toFloat(),
            bottomInset = composerHeight.toFloat(),
            onExpand = vm::expandPip,
            onCollapse = vm::collapsePip,
            // Closing the preview leaves a small chip above the message bar until the task ends; say where else to find it
            onClose = {
                vm.closePip()
                Toast.makeText(context, context.getString(R.string.pip_closed_hint), Toast.LENGTH_SHORT).show()
            },
            onReopen = vm::reopenPip,
            soundOn = soundOn,
            onToggleSound = vm::togglePipSound,
            label = last?.let { ChatCopy.progressLine(it) }.orEmpty(),
            steps = last?.let { LivePlans.from(it).stepNumber } ?: 0,
            startedAt = last?.startedAt ?: 0L,
            onStop = vm::cancel,
            onTakeControl = vm::takeOver,
            plan = last?.takeIf { it.status.isActive() }?.let { remember(it) { LivePlans.from(it) } },
            // 要你处理时点小窗:收起,滚到要你处理的那张卡片(在最后一问一答里,它后面只可能还有文件卡片和去设置那一行)
            onAttention = {
                vm.attendPip()
                val count = listState.layoutInfo.totalItemsCount
                val after = (if (last?.files?.isNotEmpty() == true) 1 else 0) + (if (phoneSetupNeeded) 1 else 0)
                val card = count - 1 - after
                if (card >= 0) scope.launch { if (reduceMotion) listState.scrollToItem(card) else listState.animateScrollToItem(card) }
            },
        )
        }
        attachActions?.let { actions ->
            AttachMenuOverlay(
                open = attachOpen && canAttachNow,
                onDismiss = { attachOpen = false },
                actions = actions,
                bottom = with(density) { composerHeight.toDp() },
                onTeach = if (ui.composer == ComposerMode.Idle) ({ onOpenTeach(input.trim()) }) else null,
                backdrop = backdrop,
                reduceMotion = reduceMotion,
                extras = listOfNotNull(
                    if (FeatureFlags.get(context).deviceFiles()) AttachExtra(MikaIcons.Folder, stringResource(R.string.device_browser_title), "attach-device-files") {
                        deviceBrowserConversation = vm.libraryTargetConversation()
                    } else null,
                    checklistStore?.let { AttachExtra(MikaIcons.ListChecks, stringResource(R.string.checklists_title), "attach-checklists") { showChecklists = true } },
                    workflowRuntime?.let { AttachExtra(MikaIcons.Route, stringResource(R.string.workflows_title), "attach-workflows") { showWorkflows = true } },
                ),
            )
        }

        // 长按消息的菜单盖在最上面:复制纯文字;引用放到输入框上方;选择文字让那条换回系统的长按选中;
        // 已经答完的一轮还能从这里分支
        menu?.let { m ->
            val a = actionsFor(m)
            MessageMenu(
                m, progress = { lift.value },
                onCopy = a.copy, onQuote = a.quote, onSelect = a.select, onDismiss = { closeMenu() },
                onBranch = a.branch, onBranchRetry = a.branchRetry, onEdit = a.edit, onWithdraw = a.withdraw,
                onShare = a.share, onReact = a.react, reaction = a.reaction,
                onSaveTask = a.saveTask, onSaveChecklist = a.saveChecklist,
                onOpenProcess = a.openProcess, onOpenReport = a.openReport, reportNote = a.reportNote,
                reactionFlight = reactionFlight.takeUnless { reduceMotion },
            )
        }
        // Over the closing menu, so the picked emoji is seen leaving the bar.
        if (!reduceMotion) ReactionGhost(reactionFlight)
    }

    retryFailures?.takeIf { it.first == ui.conversationId }?.let { (_, details) ->
        MikaDialog(
            onDismissRequest = { retryFailures = null },
            title = { Text(stringResource(R.string.chat_branch_attachments_skipped)) },
            text = { Text(details) },
            confirmButton = { TextButton({ retryFailures = null }) { Text(stringResource(R.string.ok_got_it)) } },
        )
    }

    // Full-screen pages opened from the attach and message menus, on Orbit's page surface.
    if (showChecklists && checklistStore != null) androidx.compose.ui.window.Dialog(
        onDismissRequest = { showChecklists = false; checklistIncoming = null },
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        androidx.compose.material3.Surface(Modifier.fillMaxSize(), color = c.bg) {
            SavedChecklistsScreen(checklistStore, incoming = checklistIncoming,
                onBack = { showChecklists = false; checklistIncoming = null },
                onUseDraft = { text -> showChecklists = false; checklistIncoming = null; fillDraft(text) })
        }
    }
    if (showWorkflows && workflowRuntime != null) androidx.compose.ui.window.Dialog(
        onDismissRequest = { showWorkflows = false },
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        androidx.compose.material3.Surface(Modifier.fillMaxSize(), color = c.bg) {
            WorkflowsScreen(workflowRuntime, onBack = { showWorkflows = false },
                onOpenConversation = { id -> showWorkflows = false; vm.openWorkflowConversation(id) },
                onUseResult = { text -> showWorkflows = false; fillDraft(text) })
        }
    }
    saveTaskPrompt?.let { prompt ->
        recommendationStore?.let { store ->
            RecommendedTaskDialog(store, initial = null, onDismiss = { saveTaskPrompt = null }, seedPrompt = prompt)
        }
    }
    fillTaskPrompt?.let { prompt ->
        TaskFillDialog(fillTaskTitle, prompt, onDismiss = { fillTaskPrompt = null }, onFill = { filled ->
            fillTaskPrompt = null
            fillDraft(filled)
        })
    }
    pendingExample?.let { example ->
        MikaDialog(
            onDismissRequest = { pendingExample = null },
            title = { Text(stringResource(R.string.chat_example_replace_title)) },
            text = { Text(stringResource(R.string.chat_example_replace_body)) },
            confirmButton = {
                TextButton(
                    onClick = { vm.input(example); pendingExample = null },
                    Modifier.testTag("confirm-replace-draft"),
                ) { Text(stringResource(R.string.chat_example_replace_action)) }
            },
            dismissButton = { TextButton({ pendingExample = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    if (ui.pendingSharedDraft != null) {
        MikaDialog(
            onDismissRequest = vm::cancelPendingSharedDraft,
            title = { Text(stringResource(R.string.chat_example_replace_title)) },
            text = { Text(stringResource(R.string.share_draft_replace_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (!vm.confirmPendingSharedDraft()) {
                            Toast.makeText(context, R.string.share_draft_failed, Toast.LENGTH_SHORT).show()
                        }
                    },
                    Modifier.testTag("confirm-replace-shared-draft"),
                ) { Text(stringResource(R.string.chat_example_replace_action)) }
            },
            dismissButton = {
                TextButton(
                    onClick = vm::cancelPendingSharedDraft,
                    Modifier.testTag("cancel-replace-shared-draft"),
                ) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

/** 最后一项可能是一段很长的答复，仅仅看到它的开头不代表用户正在看末尾。 */
private fun LazyListState.nearTail(thresholdPx: Int): Boolean {
    val layout = layoutInfo
    val end = layout.totalItemsCount - 1
    val tail = layout.visibleItemsInfo.firstOrNull { it.index == end } ?: return false
    return tail.offset + tail.size - layout.viewportEndOffset <= thresholdPx
}

/**
 * True when the newest row is more than about one screen below what is showing. When the last row is not laid
 * out yet, the distance is estimated from the rows that are: what is left of the last visible row plus the
 * rows after it at the average visible height.
 */
private fun LazyListState.farFromTail(): Boolean {
    val layout = layoutInfo
    val end = layout.totalItemsCount - 1
    val visible = layout.visibleItemsInfo
    if (end < 0 || visible.isEmpty()) return false
    val viewport = layout.viewportEndOffset - layout.viewportStartOffset
    val lastVisible = visible.last()
    val below = lastVisible.offset + lastVisible.size - layout.viewportEndOffset
    if (lastVisible.index >= end) return below > viewport
    val average = visible.sumOf { it.size } / visible.size
    return below.coerceAtLeast(0) + (end - lastVisible.index) * average > viewport
}

/** Scrolls to the very end of row [end], below a reply taller than the screen too; smoothly when [animate]. */
private suspend fun LazyListState.scrollToTail(end: Int, animate: Boolean) {
    if (end < 0) return
    if (animate) animateScrollToItem(end) else scrollToItem(end)
    val layout = layoutInfo
    val tail = layout.visibleItemsInfo.firstOrNull { it.index == end } ?: return
    val below = tail.offset + tail.size - layout.viewportEndOffset + layout.afterContentPadding
    if (below > 0) if (animate) animateScrollBy(below.toFloat()) else scrollBy(below.toFloat())
}

// ---------- 空对话 ----------

/** 问候、一句「想让 Mika 做什么？」和推荐任务。点一条把提示词填进输入框,改好了再发;一条都没有时不显示列表。 */
@Composable
private fun EmptyState(
    conversation: String?, tasks: List<RecommendedTask>, runningElsewhere: Int, onOpenDrawer: () -> Unit, name: String = "",
    onPick: (RecommendedTask) -> Unit,
) {
    val c = MikaTheme.colors
    val hour = remember(conversation) { LocalTime.now().hour }
    val greeting = ChatCopy.greeting(hour)
    val locale = LocalConfiguration.current.locales[0]
    val english = locale.language == "en"
    val named = if (name.isBlank()) null else stringResource(R.string.chat_greeting_named, greeting, name)
    val latin = locale.language in setOf("en", "es", "in", "pt")
    var expanded by rememberSaveable(conversation) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = MikaSpace.S8, end = MikaSpace.S8, top = 52.dp)) {
            Text(buildAnnotatedString {
                if (english && greeting.startsWith("Good ")) {
                    append("Good ")
                    pushStyle(SpanStyle(fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Normal))
                    append(greeting.removePrefix("Good "))
                    if (name.isBlank()) append('.')
                    pop()
                    if (name.isNotBlank()) append(", $name.")
                } else append(named ?: greeting)
            }, style = MikaType.LargeTitle, color = c.ink)
            Text(stringResource(R.string.home_editorial_subtitle), Modifier.padding(top = MikaSpace.S8), style = EmptyLead, color = c.ink2)
        }
        if (runningElsewhere > 0) {
            Row(Modifier.fillMaxWidth().padding(top = MikaSpace.S32).cardSurface(c).clip(MikaShapes.Card)
                .clickable(role = Role.Button, onClick = onOpenDrawer).heightIn(min = 56.dp).padding(MikaSpace.S16),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MikaSpace.S12)) {
                Box(Modifier.size(8.dp).background(c.accent, CircleShape))
                Text(pluralStringResource(R.plurals.task_active, runningElsewhere, runningElsewhere), style = MikaType.BodyStrong, color = c.ink)
            }
        }
        if (tasks.isNotEmpty()) {
            Row(Modifier.fillMaxWidth().padding(start = MikaSpace.S8, top = MikaSpace.S32, end = MikaSpace.S4, bottom = MikaSpace.S8),
                verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.recommendations_title).uppercase(locale), Modifier.weight(1f),
                    style = if (latin) MikaType.Overline else MikaType.LabelStrong, color = c.ink3)
                if (tasks.size > VISIBLE_SUGGESTIONS) {
                    Text(stringResource(if (expanded) R.string.collapse else R.string.more),
                        Modifier.clip(MikaShapes.Pill).clickable(role = Role.Button) { expanded = !expanded }
                            .heightIn(min = 48.dp).wrapContentHeight(Alignment.CenterVertically).padding(horizontal = MikaSpace.S8),
                        style = MikaType.Caption, color = c.ink)
                }
            }
            // Every suggestion is the same card: one tidy line or two, links shortened, the whole card the tap target.
            val shown = if (expanded) tasks else tasks.take(VISIBLE_SUGGESTIONS)
            val useLabel = stringResource(R.string.orbit_suggestion_use)
            Column(verticalArrangement = Arrangement.spacedBy(MikaSpace.S8)) {
                shown.forEach { task -> SuggestionCard(task.title, useLabel) { onPick(task) } }
            }
        }
    }
}

private const val VISIBLE_SUGGESTIONS = 3

/** One recommended task: spark badge, title on at most two lines, chevron. Tapping puts its prompt in the box. */
@Composable
private fun SuggestionCard(title: String, actionLabel: String, onClick: () -> Unit) {
    val c = MikaTheme.colors
    val shown = remember(title) { ChatCopy.tidySuggestion(title) }
    Row(
        Modifier.fillMaxWidth().cardSurface(c).clip(MikaShapes.Card)
            .clickable(role = Role.Button, onClickLabel = actionLabel, onClick = onClick)
            .heightIn(min = 64.dp).padding(start = MikaSpace.S16, end = MikaSpace.S12, top = MikaSpace.S12, bottom = MikaSpace.S12)
            .testTag("suggestion-card"),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MikaSpace.S12),
    ) {
        Box(Modifier.size(36.dp).background(c.accent.copy(alpha = 0.14f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(MikaIcons.Spark, null, Modifier.size(MikaSize.TileIcon), tint = c.accent)
        }
        Text(shown, Modifier.weight(1f), style = ExampleText, color = c.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Icon(MikaIcons.Chevron, null, Modifier.size(MikaSize.SmallIcon), tint = c.ink3)
    }
}

// ---------- 一问一答 ----------

/** 跳转目标行的短暂高亮:一条全宽淡色底,约 1.8 秒后渐隐。 */
@Composable
private fun JumpHighlight(active: Boolean, reduceMotion: Boolean, content: @Composable () -> Unit) {
    val c = MikaTheme.colors
    val alpha by animateFloatAsState(if (active) 1f else 0f, MikaMotion.specs(reduceMotion).effectsSlow(), label = "jump-highlight")
    Box(
        Modifier.fillMaxWidth()
            .background(c.accent.copy(alpha = 0.12f * alpha), RoundedCornerShape(MikaRadius.Lg)),
    ) { content() }
}

/**
 * Whether chat rows may slide to a new position on the snappy spring. [ChatScreen] turns it off while a reply
 * streams (rows under the growing bubble would lag behind it) and for the first frames after a conversation switch
 * (keys like "u0" exist in both conversations, so their rows would slide from one to the other).
 */
private val LocalSettleRows = compositionLocalOf { false }

/**
 * A chat row that fades in on the effects spring when it is added (a new step, the draft, the reply). Keys stay
 * the stable per-exchange keys. When rows are allowed to settle ([LocalSettleRows]), a row that moves, such as
 * the list making room for a sent message, slides there on the critically damped snappy spring instead of
 * jumping. Nothing animates when animations are removed.
 */
private fun LazyListScope.chatItem(reduceMotion: Boolean, key: String, content: @Composable () -> Unit) = item(key) {
    if (reduceMotion) content()
    else {
        val motion = MikaMotion.specs(false)
        Box(
            Modifier.animateItem(
                fadeInSpec = motion.effectsDefault(),
                placementSpec = if (LocalSettleRows.current) motion.snappy(IntOffset.VisibilityThreshold) else null,
                fadeOutSpec = null,
            ),
        ) { content() }
    }
}

/** Where the composer's typed words sit on screen (root coordinates), for the send flight to start from. */
internal class TypedText {
    var field: androidx.compose.ui.geometry.Rect? = null
    var width = 0f
    var height = 0f

    fun rect(): androidx.compose.ui.geometry.Rect? = field?.takeIf { width > 0f }?.let {
        androidx.compose.ui.geometry.Rect(it.left, it.top, it.left + width, it.top + maxOf(height, 1f))
    }
}

/**
 * A message on its way from the composer to its bubble: the bubble's row [key], the [text], where it starts
 * ([from], the typed words with the bubble's padding around them) and where the bubble is laid out ([to],
 * which moves while the list scrolls to it). Everything is in root coordinates.
 */
@Stable
private class SendFlight {
    var key by mutableStateOf<String?>(null)
    var text by mutableStateOf("")
    var from by mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
    var to by mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)

    fun start(key: String, text: String, typed: androidx.compose.ui.geometry.Rect, density: Density) {
        val padX = with(density) { MikaSpace.S16.toPx() }
        val padY = with(density) { MikaSpace.S12.toPx() }
        this.to = null
        this.text = text
        this.from = androidx.compose.ui.geometry.Rect(typed.left - padX, typed.top - padY, typed.right + padX, typed.bottom + padY)
        this.key = key
    }

    fun clear() {
        key = null
        from = null
        to = null
    }
}

private val LocalSendFlight = compositionLocalOf<SendFlight?> { null }

/**
 * The send flight, as on Duet: the words lift off from where they were typed and travel into their bubble,
 * its right edge leading, on a critically damped spring of about 350ms with no overshoot. The bubble's fill
 * comes up in the first third and the copy goes from 85% to full opacity. The real bubble stays hidden until
 * the copy lands, then takes over in the same frame. If the bubble never lays out (the send turned into
 * something else), the flight is dropped.
 */
@Composable
private fun BoxScope.SendGhost(f: SendFlight) {
    val key = f.key ?: return
    val motion = MikaTheme.motion
    val density = LocalDensity.current
    val tone = MikaTheme.userBubble
    val ink = MikaTheme.colors.ink
    val progress = remember(key) { Animatable(0f) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    LaunchedEffect(key) {
        val landed = withTimeoutOrNull(SendLandingWait) { snapshotFlow { f.to }.first { it != null } }
        if (landed != null) progress.animateTo(1f, motion.snappy())
        if (f.key == key) f.clear()
    }
    // The words wrap as they will in the bubble from the start, so they never re-flow mid-flight.
    val wrap by remember(key) { derivedStateOf { f.to?.width ?: f.from?.width ?: 0f } }
    val padX = with(density) { MikaSpace.S16.toPx() }
    val fill = { (progress.value / 0.35f).coerceIn(0f, 1f) }
    Box(Modifier.matchParentSize().onGloballyPositioned { origin = it.positionInRoot() }) {
        Box(
            Modifier
                .layout { measurable, _ ->
                    val from = f.from ?: return@layout layout(0, 0) {}
                    val to = f.to ?: from
                    val t = progress.value
                    val right = mix(from.right, to.right, t)
                    val top = mix(from.top, to.top, t)
                    val width = mix(from.width, to.width, t).roundToInt().coerceAtLeast(1)
                    val height = mix(from.height, to.height, t).roundToInt().coerceAtLeast(1)
                    val placeable = measurable.measure(androidx.compose.ui.unit.Constraints.fixed(width, height))
                    layout(width, height) {
                        placeable.place((right - width - origin.x).roundToInt(), (top - origin.y).roundToInt())
                    }
                }
                .graphicsLayer { alpha = 0.85f + 0.15f * progress.value }
                .drawBehind { drawRoundedBubble(tone.bg.copy(alpha = tone.bg.alpha * fill())) }
                .clip(MikaShapes.UserBubble),
        ) {
            BasicText(
                f.text,
                Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
                    .padding(horizontal = MikaSpace.S16, vertical = MikaSpace.S12)
                    .requiredWidth(with(density) { (wrap - 2 * padX).coerceAtLeast(1f).toDp() }),
                style = BubbleText,
                color = { androidx.compose.ui.graphics.lerp(ink, tone.fg, fill()) },
                maxLines = 6,
            )
        }
    }
}

/** The user bubble's own shape, filled with [color] (drawn, so the fill can fade without recomposing). */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRoundedBubble(color: Color) {
    val outline = MikaShapes.UserBubble.createOutline(size, layoutDirection, this)
    drawOutline(outline, color)
}

private fun mix(a: Float, b: Float, t: Float): Float = a + (b - a) * t

/** How long a sent message's bubble may take to lay out before its flight is dropped. */
private const val SendLandingWait = 1_000L

private fun LazyListScope.exchange(
    index: Int, ex: Exchange, conversationId: String?, stage: Takeover.Stage, vm: ChatViewModel, reduceMotion: Boolean, backgroundNote: Boolean,
    openRun: (String) -> Unit, loadSource: suspend (String) -> EvidenceSource?, openSource: (String?, String?) -> Unit,
    kept: KeptPage? = null,
    /** 从搜索或文件库跳过来时要高亮的行 key。 */
    highlightKey: String? = null,
    /** 这一轮用了多少 token(结束后、读到运行小结时才有)。 */
    tokens: Long? = null,
    /** 终态后的两个新运行入口:true 从摘要断点继续,false 按原目标重新开始。 */
    recover: (Boolean) -> Unit = {},
    /** Opens the run's task report (upstream item 1); its replay is one tap further in. */
    openReport: (String) -> Unit = {},
) {
    if (ex.goal.isNotEmpty()) chatItem(reduceMotion, "u$index") {
        JumpHighlight(highlightKey == "u$index", reduceMotion) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                UserBubble(ex.goal, conversationId, key = "u$index")
                ex.orbitReaction?.let { emoji ->
                    ReactionBadge(emoji, stringResource(R.string.chat_reaction_orbit, emoji),
                        Modifier.padding(end = MikaSpace.S12).offset(y = (-8).dp), popIn = ex.live && !reduceMotion)
                }
            }
        }
    }
    val paused = ex.status is ExchangeStatus.Paused || ex.status is ExchangeStatus.WaitingUnlock ||
        ex.status is ExchangeStatus.NeedsTakeover || ex.status is ExchangeStatus.NeedsConfirmation ||
        ex.status is ExchangeStatus.NeedsInput || ex.status is ExchangeStatus.Queued
    val active = ex.status.isActive()
    // One "still going" row at a time: the working block, or the plain Thinking line before anything else exists
    // (see [statusRows]; the row model in ChatRows asks the same function).
    val rows = statusRows(ex, backgroundNote)
    if (rows.work) chatItem(reduceMotion, "s$index") {
        if (active) WorkBlock(ex, vm, backgroundNote, openRun) else DoneLine(ex, reduceMotion)
    }
    // 任务进行中插的话:用户的原话,下面一行小字说它的去向。
    // 插话之前已经说完的回复照常显示;插话打断的那段留在原处(淡色、标「被你的新消息打断」);接着才是插话。
    // 还没交给模型的插话排在正在长出来的回答后面:那段回答是它到之前就在写的,不是对它的回复。
    fun steer(n: SteerNote) {
        n.finished?.takeIf(String::isNotBlank)?.let { done ->
            chatItem(reduceMotion, "a$index-${n.id}") {
                JumpHighlight(highlightKey == "a$index-${n.id}", reduceMotion) { FinishedReply(done, "a$index-${n.id}") }
            }
        }
        n.interrupted?.takeIf(String::isNotBlank)?.let { cut ->
            chatItem(reduceMotion, "i$index-${n.id}") {
                JumpHighlight(highlightKey == "i$index-${n.id}", reduceMotion) { InterruptedReply(cut) }
            }
        }
        chatItem(reduceMotion, "m$index-${n.id}") {
            JumpHighlight(highlightKey == "m$index-${n.id}", reduceMotion) {
                UserBubble(n.text, conversationId, steerLabel(n.state, paused), "m$index-${n.id}")
            }
        }
    }
    val (joined, waiting) = steersAroundDraft(ex.steers)
    joined.forEach(::steer)
    val draftText = ex.draft?.takeIf(String::isNotBlank)
    if (draftText != null) chatItem(reduceMotion, "d$index") { DraftText(draftText, ex.waitingForModel, reduceMotion) }
    // While the answer is still streaming in, three dots under it say more is coming.
    if (rows.typing) chatItem(reduceMotion, "t$index") { TypingBubble(reduceMotion) }
    // Nothing to show yet: the same dots pill holds the answer's place, as in Claude Duet.
    if (rows.thinking) chatItem(reduceMotion, "th$index") { TypingBubble(reduceMotion, thinking = true) }
    waiting.forEach(::steer)
    chatItem(reduceMotion, "r$index") {
        JumpHighlight(highlightKey == "r$index", reduceMotion) {
            val done = ex.status is ExchangeStatus.Done
            Column(Modifier.fillMaxWidth()) {
                if (done) ex.replyTo?.let { quoted -> RepliedTo(quoted) }
                StatusCard(ex.status, stage, vm, ex.runId, loadSource, openSource, "r$index", recover)
                if (done) ex.reaction?.let { emoji ->
                    ReactionBadge(emoji, stringResource(R.string.chat_reaction_yours, emoji),
                        Modifier.padding(start = MikaSpace.S12).offset(y = (-18).dp).clickable(role = Role.Button) {
                            ex.runId?.let { vm.react(it, emoji) }
                        },
                        flight = LocalReactionFlight.current, flightKey = "r$index")
                }
            }
        }
    }
    // 这一轮结束后留在后台运行的那一页:还开着是绿色一行(能关),关了是一句原因
    keptPageRow(index, ex, kept, vm::closeKeptPage)
    if (ex.files.isNotEmpty()) chatItem(reduceMotion, "f$index") {
        JumpHighlight(highlightKey == "f$index", reduceMotion) { FileCards(ex.files) }
    }
    learningNotes(index, ex, vm)
}

/**
 * 插话分成两段:第一句还没交给模型的([SteerState.unconsumed])之前的,和它连同之后的。
 * 正在长出来的回答排在两段中间。
 */
internal fun steersAroundDraft(steers: List<SteerNote>): Pair<List<SteerNote>, List<SteerNote>> {
    val visible = steers.filterNot { it.state == SteerState.Withdrawn }
    val first = visible.indexOfFirst { it.state.unconsumed }.let { if (it < 0) visible.size else it }
    return visible.take(first) to visible.drop(first)
}

/**
 * 长按的 [key] 是进行中那一问一答里、模型还没取走的手机插话时给出它,菜单据此提供撤回和编辑(编辑另看 [editableSteer])。
 * 电脑追加的([SteerNote.remote])不给:编辑会把只归当前任务的话变成手机插话、可能转成下一件事;撤不撤由电脑定。
 */
internal fun withdrawableSteer(exchanges: List<Exchange>, key: String): SteerNote? = exchanges.mapIndexedNotNull { i, ex ->
    if (ex.status.isActive()) ex.steers.firstOrNull { key == "m$i-${it.id}" && it.state.unconsumed && !it.remote } else null
}.firstOrNull()

internal fun ExchangeStatus.isActive() =
    this !is ExchangeStatus.Done && this !is ExchangeStatus.Failed && this !is ExchangeStatus.Cancelled

/**
 * 用户的话:圆角气泡,右下尾角 6,最宽八成。[note] 是插话的去向。
 * 带着用户此刻的屏幕时上面是截图缩略图和「你此刻的屏幕 · App · 时刻」,附言在下面的气泡里(见 [UserMessage])。
 * 带着附件时上面是照片格子和文件卡片(见 [SentAttachments]),点开在 App 里的查看页看;写的话在下面另起一个气泡,路径那几行不显示。
 * 引用了前面的消息时最上面是引的那条(见 [SentQuote])。长按气泡弹出复制 / 引用 / 选择文字([key] 认是哪一条,见 [MessageArea])。
 * 在浏览器页上对着一页问的,最上面是「网页 · 网站」和选中的字(见 [SentPage]),页面说明那几行不显示。
 */
@Composable
internal fun UserBubble(text: String, conversationId: String?, note: String? = null, key: String = "") {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val paged = remember(text) { AttachedPage.parse(text) }
    val quoted = remember(text) { QuoteMessage.parse(paged.words) }
    val attached = remember(text) { AttachmentMessage.parse(quoted.words) }
    BoxWithConstraints(Modifier.fillMaxWidth().padding(top = MikaSpace.S12, bottom = MikaSpace.S16), contentAlignment = Alignment.CenterEnd) {
        val max = maxWidth * 0.8f
        Column(horizontalAlignment = Alignment.End) {
            paged.page?.let { SentPage(it, max) }
            quoted.quote?.let { SentQuote(it, max) }
            if (attached.hasAttachments) {
                SentAttachments(attached, conversationId, max) { item ->
                    val id = conversationId ?: return@SentAttachments
                    scope.launch { if (!AttachFiles.openSent(context, id, item.path)) Toast.makeText(context, AttachCopy.GONE, Toast.LENGTH_SHORT).show() }
                }
            }
            if (attached.hasAttachments && attached.words.isNotEmpty()) Spacer(Modifier.size(MikaSpace.S8))
            if ((!attached.hasAttachments || attached.words.isNotEmpty()) && (paged.page == null || quoted.words.isNotEmpty())) UserMessage(conversationId, attached.words.takeIf { attached.hasAttachments } ?: quoted.words, ChatThumbWidth) { words ->
                // Your messages sit on the Material You primary container (or a tone of the accent before Android 12).
                val tone = MikaTheme.userBubble
                val bubble = tone.bg
                // Just sent: hidden while its copy flies in from the composer, and telling the copy where to land.
                val flight = LocalSendFlight.current
                val landing = if (flight == null || key.isEmpty()) Modifier else Modifier
                    .onGloballyPositioned { if (flight.key == key) flight.to = it.boundsInRoot() }
                    .graphicsLayer { alpha = if (flight.key == key) 0f else 1f }
                CompositionLocalProvider(LocalTextSelectionColors provides TextSelectionColors(tone.fg, tone.fg.copy(alpha = 0.25f))) {
                    MessageArea(
                        key, QuoteMessage.From.You, words, "selectable-user",
                        landing.widthIn(max = max).background(bubble, MikaShapes.UserBubble),
                        lifted = { LiftedMessage(MikaShapes.UserBubble, bubble) { UserBubbleText(words) } },
                    ) { UserBubbleText(words) }
                }
            }
            note?.let { Text(it, Modifier.padding(top = MikaSpace.S4, end = MikaSpace.S4), style = MikaType.Hint, color = MikaTheme.colors.ink3) }
        }
    }
}

@Composable
private fun UserBubbleText(words: String) {
    Text(words, Modifier.padding(horizontal = MikaSpace.S16, vertical = MikaSpace.S12), style = BubbleText, color = MikaTheme.userBubble.fg)
}

/** 长按抬起的那条消息:[color] 底、带阴影;太长时(最高半屏)只露开头,下面裁掉。 */
@Composable
private fun LiftedMessage(shape: Shape, color: Color, content: @Composable () -> Unit) {
    Box(
        Modifier.floatShadow(MikaTheme.colors, shape).background(color, shape).clip(shape)
            .wrapContentHeight(Alignment.Top, unbounded = true),
    ) { content() }
}

/** 对话页里截图缩略图的宽。 */
private val ChatThumbWidth = 110.dp

/**
 * The reply-coming pill, measured from Claude Duet: a pill in the answer bubble's own fill and edge, sitting where
 * the answer will start, with three small dots. One dot at a time rises and brightens, left to right, then all three
 * rest before the wave goes again. It holds the answer's place before the first words ([thinking]) and stays under a
 * reply that is still streaming. With reduced motion the dots hold still.
 */
@Composable
internal fun TypingBubble(reduceMotion: Boolean, thinking: Boolean = false) {
    val c = MikaTheme.colors
    val label = stringResource(if (thinking) R.string.orbit_call_thinking else R.string.chat_working)
    // One phase for all three dots, read only in their layers, so the wave never recomposes.
    val phase = if (reduceMotion) null else rememberMikaPhase(label = "typing")
    // It grows in from where the answer will start, so the answer seems to take over from it.
    val appear = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, MikaMotion.specs(reduceMotion).pop()) }
    val dot = c.indicator
    Row(
        Modifier.padding(top = 2.dp, bottom = MikaSpace.S12)
            .graphicsLayer {
                val a = appear.value
                alpha = a.coerceIn(0f, 1f)
                scaleX = 0.8f + 0.2f * a
                scaleY = 0.8f + 0.2f * a
                transformOrigin = TransformOrigin(0f, 0.5f)
            }
            .height(MikaSize.TypingPill)
            .background(c.answer, MikaShapes.Pill)
            .border(0.75.dp, c.edge, MikaShapes.Pill)
            .padding(horizontal = MikaSpace.S16)
            .semantics { contentDescription = label }
            .testTag("typing-indicator"),
        horizontalArrangement = Arrangement.spacedBy(MikaSize.TypingDotGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { i ->
            Box(
                Modifier.size(MikaSize.TypingDot).graphicsLayer {
                    val lift = phase?.let { typingLift(it.value, i) } ?: 0f
                    translationY = -lift * MikaSize.TypingLift.toPx()
                    alpha = 0.45f + 0.5f * lift
                }.background(dot, CircleShape),
            )
        }
    }
}

/** Each dot rises and falls in turn, then all rest briefly before the wave repeats. */
internal fun typingLift(phase: Float, dot: Int): Float {
    val t = ((phase - dot * 0.15f) % 1f + 1f) % 1f
    return if (t < 0.4f) sin(PI.toFloat() * t / 0.4f) else 0f
}

@Composable
private fun DraftText(text: String, generating: Boolean, reduceMotion: Boolean = false) {
    // The model sends text in uneven bursts. Instead of jumping a whole burst at once, the reply eases forward a few
    // characters a frame, faster when it has more to catch up on, so it reads as one steady flow.
    val latest by rememberUpdatedState(text)
    var shown by remember { mutableIntStateOf(if (reduceMotion) text.length else 0) }
    val smooth = generating && !reduceMotion
    LaunchedEffect(smooth) {
        if (!smooth) return@LaunchedEffect
        while (true) {
            withFrameNanos { }
            val target = latest.length
            if (shown > target) shown = target
            if (shown < target) {
                var next = (shown + maxOf(1, (target - shown) / 7)).coerceAtMost(target)
                if (next < target && Character.isHighSurrogate(latest[next - 1])) next++
                shown = next
            }
        }
    }
    val visible = if (smooth) text.take(shown.coerceAtMost(text.length)) else text
    val appear by animateFloatAsState(if (visible.isEmpty()) 0f else 1f, MikaMotion.specs(reduceMotion).effectsDefault(), label = "draft-in")
    MarkdownText(
        visible, AnswerText.copy(color = MikaTheme.colors.ink),
        Modifier.padding(bottom = MikaSpace.S12).answerBubble().graphicsLayer { alpha = appear }, streaming = generating,
    )
}

/** 插话交给模型之前已经说完的回复:和回答一样的底和字,长按一样能复制、引用、选择文字。 */
@Composable
private fun FinishedReply(text: String, key: String) {
    Box(Modifier.padding(bottom = MikaSpace.S4)) {
        AnswerArea(key, text, Modifier.answerBubble()) {
            MarkdownText(text, AnswerText.copy(color = MikaTheme.colors.ink), streaming = false)
        }
    }
}

/**
 * Mika 的一段回答:长按弹出复制 / 引用 / 选择文字(见 [MessageArea]),复制、引用的是去掉 Markdown 符号的纯文字;
 * [modifier] 是回答的底,抬起的那张是同样的字放在白卡上。选择文字时选区的把手在单独的弹出窗口里,拖把手不会带出侧栏。
 */
@Composable
private fun AnswerArea(key: String, answer: String, modifier: Modifier, content: @Composable () -> Unit) {
    val plain = remember(answer) { MarkdownModel.toPlainText(answer) }
    MessageArea(
        key, QuoteMessage.From.Mika, plain, "selectable-answer", modifier,
        lifted = {
            LiftedMessage(MikaShapes.AnswerBubble, MikaTheme.colors.surface) {
                MarkdownText(answer, AnswerText.copy(color = MikaTheme.colors.ink), Modifier.padding(horizontal = MikaSpace.S16, vertical = MikaSpace.S12), streaming = false)
            }
        },
    ) { content() }
}

/** 被插话打断的那段回复:和回答同样的底,字用次要色,下面一行小字「被你的新消息打断」。 */
@Composable
private fun InterruptedReply(text: String) {
    Column(Modifier.fillMaxWidth().padding(bottom = MikaSpace.S4)) {
        MarkdownText(text, AnswerText.copy(color = MikaTheme.colors.ink2), Modifier.answerBubble(), streaming = false)
        Text(stringResource(R.string.steer_interrupted_reply), Modifier.padding(top = MikaSpace.S4, start = MikaSpace.S4), style = MikaType.Hint, color = MikaTheme.colors.ink3)
    }
}

/** The user's earlier message Orbit's reply quotes: a slim line above the answer, like a reply in a messenger. */
@Composable
private fun RepliedTo(text: String) {
    val c = MikaTheme.colors
    val said = stringResource(R.string.chat_replying_to, text)
    Row(
        Modifier.padding(bottom = MikaSpace.S4).fillMaxWidth(0.85f).background(c.ink.copy(alpha = 0.05f), RoundedCornerShape(MikaRadius.Md))
            .padding(horizontal = MikaSpace.S12, vertical = MikaSpace.S8)
            .semantics(mergeDescendants = true) { contentDescription = said }
            .testTag("replied-to"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(2.dp).height(16.dp).background(MikaTheme.userBubble.bg, CircleShape))
        Text(text, Modifier.padding(start = MikaSpace.S8), style = MikaType.Caption, color = c.ink2, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * Orbit's reply as a bubble: at most [AnswerWidthFraction] of the row (like the user's bubble opposite it), so a
 * reply reads as a turn in the conversation rather than a page of text.
 */
@Composable
private fun Modifier.answerBubble(): Modifier = layout { m, c ->
    val max = if (c.hasBoundedWidth) answerBubbleMaxWidth(c.maxWidth) else c.maxWidth
    val p = m.measure(c.copy(minWidth = 0, maxWidth = max))
    layout(p.width, p.height) { p.placeRelative(0, 0) }
}.answerSurface()

/** Mika 回答的底:很淡的灰,左下尾角。 */
@Composable
private fun Modifier.answerSurface(): Modifier =
    background(MikaTheme.colors.answer, MikaShapes.AnswerBubble)
        .border(0.75.dp, MikaTheme.colors.edge, MikaShapes.AnswerBubble)
        .clip(MikaShapes.AnswerBubble)
        .padding(horizontal = MikaSpace.S16, vertical = MikaSpace.S12)

// ---------- 进度 ----------

/**
 * In progress: the shared live plan card (task, step, elapsed time, Stop, every step with its state), then the
 * link into the run timeline and, while Orbit works the phone in the background, a small note.
 */
@Composable
private fun WorkBlock(ex: Exchange, vm: ChatViewModel, backgroundNote: Boolean, openRun: (String) -> Unit) {
    val c = MikaTheme.colors
    val plan = remember(ex) { LivePlans.from(ex) }
    var showSteps by rememberSaveable { mutableStateOf(false) }
    val thinking = ex.status == ExchangeStatus.Working && ex.waitingForModel && ex.steps.isNotEmpty()
    Column(Modifier.fillMaxWidth().padding(bottom = MikaSpace.S8).padding(horizontal = MikaSpace.S4)) {
        LivePlanCard(
            plan, onStop = vm::cancel, showTitle = false,
            statusText = if (thinking) stringResource(R.string.orbit_call_thinking) else null,
            showSteps = showSteps,
        ) {
            if (plan.steps.isNotEmpty() || ex.runId != null) Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MikaSpace.S8),
            ) {
                if (plan.steps.isNotEmpty()) {
                    TextLink(stringResource(if (showSteps) R.string.chat_collapse_steps else R.string.chat_expand_steps)) {
                        showSteps = !showSteps
                    }
                }
                ex.runId?.let { id ->
                    TextLink(stringResource(R.string.chat_view_live), Modifier.testTag("work-view-process")) { openRun(id) }
                }
            }
        }
        if (backgroundNote) {
            Row(
                Modifier.padding(top = MikaSpace.S12), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MikaSpace.S8),
            ) {
                Icon(MikaIcons.Eye, null, Modifier.size(15.dp), tint = c.ink3)
                Text(ChatCopy.BACKGROUND_NOTE, style = NoteText, color = c.ink3)
            }
        }
    }
}

/** 从 [startedAt] 起的用时,每秒更新;不知道开始时刻(为 0)时为 null。 */
@Composable
internal fun rememberElapsed(startedAt: Long): Long? {
    if (startedAt <= 0L) return null
    val now by produceState(System.currentTimeMillis(), startedAt) {
        while (true) {
            value = System.currentTimeMillis()
            delay(1_000L - value % 1_000L)
        }
    }
    return (now - startedAt).coerceAtLeast(0L)
}

/**
 * 小窗的实时画面:帧、网页标记和小窗输入在这里收集,一帧一变只重组这里和 [content],不带着整个对话页重组。
 * 任务一结束虚拟屏就释放了;完成时小窗还要停留几秒打勾,继续显示最后一帧。
 */
@Composable
private fun PipFeed(
    frames: StateFlow<Bitmap?>,
    webOpen: StateFlow<Boolean>,
    pipInput: StateFlow<com.wangzan101.mika.cap.phone.display.PipInput?>,
    pip: PipUi,
    content: @Composable (frame: Bitmap?, webContent: Boolean, pipInput: com.wangzan101.mika.cap.phone.display.PipInput?) -> Unit,
) {
    val live by frames.collectAsState()
    val webLive by webOpen.collectAsState()
    val pipInputLive by pipInput.collectAsState()
    var lastFrame by remember { mutableStateOf<Bitmap?>(null) }
    var lastFrameWasWeb by remember { mutableStateOf(false) }
    LaunchedEffect(live, webLive, pip.mode) {
        live?.let {
            lastFrame = it
            if (webLive) lastFrameWasWeb = true
            else if (pip.mode != PipMode.Done) lastFrameWasWeb = false
        }
    }
    val frame = live ?: lastFrame.takeIf { pip.visible && pip.mode == PipMode.Done }
    val webContent = if (pip.mode == PipMode.Done) lastFrameWasWeb else webLive
    content(frame, webContent, pipInputLive)
}

/** 转圈:淡色圆环,顶上一段实色。[spinning] 为假(关了动画、停下来等你)时停在原处。 */
@Composable
internal fun Spinner(modifier: Modifier, spinning: Boolean, track: Color, head: Color) {
    // Read only in the layer, so a spinning ring redraws without recomposing every frame.
    val turn = if (!spinning) null else rememberMikaPhase(label = "spin")
    Box(
        modifier.graphicsLayer { rotationZ = (turn?.value ?: 0f) * 360f }
            .border(2.dp, track, CircleShape)
            .border(
                2.dp,
                Brush.sweepGradient(0f to Color.Transparent, 0.62f to Color.Transparent, 0.63f to head, 0.88f to head, 0.89f to Color.Transparent),
                CircleShape,
            ),
    )
}

/**
 * After a task ends its work folds into one quiet line, "N steps · time", which opens the steps below it.
 * A reply with no steps (just a few words of chat) gets no line at all.
 */
@Composable
private fun DoneLine(ex: Exchange, reduceMotion: Boolean) {
    // A finished task shows only a quiet "✓ steps" line that opens its steps; a plain reply shows nothing here.
    // The token count, "See how it went" and the task report are in the reply's long-press menu.
    if (ex.steps.isEmpty()) return
    val c = MikaTheme.colors
    var open by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(bottom = MikaSpace.S8)) {
        Row(Modifier.heightIn(min = 28.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MikaSpace.S8)) {
            if (ex.status is ExchangeStatus.Done) Icon(MikaIcons.Check, null, Modifier.size(MikaSize.SmallIcon), tint = c.ink3)
            Text(
                stepsSummary(ex),
                Modifier.clickable(onClickLabel = if (open) stringResource(R.string.chat_collapse_steps) else stringResource(R.string.chat_expand_steps)) { open = !open },
                style = DoneText, color = c.ink3,
            )
        }
        Reveal(open, reduceMotion) {
            LivePlanSteps(remember(ex) { LivePlans.from(ex) }, Modifier.padding(top = MikaSpace.S8))
        }
    }
}

/** 点开的内容:平时展开收起带动画,关了动画时直接出现、消失。 */
@Composable
private fun Reveal(visible: Boolean, reduceMotion: Boolean, content: @Composable () -> Unit) {
    if (reduceMotion) {
        if (visible) content()
    } else {
        val motion = MikaTheme.motion
        AnimatedVisibility(
            visible,
            enter = expandVertically(motion.size()) + fadeIn(motion.effectsDefault()),
            exit = shrinkVertically(motion.spatialFast(androidx.compose.ui.unit.IntSize.VisibilityThreshold)) + fadeOut(motion.effectsFast()),
        ) { content() }
    }
}

// ---------- 状态与结果 ----------

@StringRes
fun takeoverReasonLabel(reason: String): Int? = when (reason) {
    "captcha" -> R.string.takeover_reason_captcha
    "login" -> R.string.takeover_reason_login
    "access_blocked" -> R.string.takeover_reason_access_blocked
    "payment" -> R.string.takeover_reason_payment
    "decision" -> R.string.takeover_reason_decision
    else -> null
}

/** 一问一答此刻的状态:要你做的事是一张白卡([NeedCard]),结果直接排在背景上。 */
@Composable
private fun StatusCard(
    status: ExchangeStatus, stage: Takeover.Stage, vm: ChatViewModel, runId: String?,
    loadSource: suspend (String) -> EvidenceSource?, openSource: (String?, String?) -> Unit,
    /** 回答的长按菜单认这一条用的(见 [MessageArea])。 */
    key: String,
    recover: (Boolean) -> Unit = {},
) {
    when (status) {
        ExchangeStatus.Working -> Unit
        ExchangeStatus.WaitingUnlock -> NeedCard(stringResource(R.string.chat_wait_unlock), stringResource(R.string.chat_unlock_body))
        is ExchangeStatus.NeedsTakeover -> {
            val label = takeoverReasonLabel(status.reason)
            val title = if (label != null) stringResource(R.string.takeover_title_reason, stringResource(label)) else stringResource(R.string.takeover_title)
            val handedOver = stage == Takeover.Stage.HandedOver
            val text = if (handedOver) stringResource(R.string.takeover_handed_over_hint) else status.message
            // 付款的商品、金额、地址单独成行:这张卡片就是付款前的确认
            val body = listOfNotNull(text, StatusCopy.paymentLines(status.item, status.amount, status.address)).joinToString("\n")
            NeedCard(title, body, footer = { TextLink(stringResource(R.string.action_cancel_task), onClick = vm::cancel) }) {
                if (handedOver) {
                    CardButton(stringResource(R.string.action_finished_myself), onClick = vm::finishedMyself)
                    CardButton(stringResource(R.string.action_hand_back), primary = true, onClick = vm::handBack)
                } else {
                    CardButton(stringResource(R.string.action_skip), onClick = vm::skip)
                    CardButton(stringResource(R.string.action_take_over), primary = true, onClick = vm::takeOver)
                }
            }
        }
        is ExchangeStatus.NeedsInput -> {
            val options = status.options.orEmpty()
            val note = stringResource(R.string.no_answer_note, TaskService.INPUT_TIMEOUT_MINUTES)
            NeedCard(
                stringResource(R.string.input_title), stringResource(R.string.chat_input_body, status.prompt, note),
                options = if (options.isEmpty()) null else ({
                    options.forEach { o -> MikaButton(o, { vm.answer(o) }, Modifier.fillMaxWidth(), kind = ButtonKind.Tonal, size = ButtonSize.Medium) }
                }),
            ) {
                if (options.isEmpty()) CardButton(stringResource(R.string.action_cancel_task), onClick = vm::cancel)
            }
        }
        // Keep the runtime request key and wait for its next state before claiming any outcome.
        is ExchangeStatus.NeedsConfirmation -> androidx.compose.runtime.key(status.key) {
            val submission = rememberSaveable(saver = ApprovalSubmission.Saver) { ApprovalSubmission() }
            ApprovalCard(status, submission, onApprove = { vm.approve(status.key) }, onDecline = { vm.decline(status.key) })
        }
        is ExchangeStatus.Paused -> {
            // Paused because the phone control helper dropped (it can, for instance, die while Wi-Fi is off and then
            // has no way back): say what is wrong and offer Reconnect here instead of sending the user to Settings.
            val link = LocalPhoneLink.current
            if (link != null && status.resumable && status.why == TaskGate.SHELL_DOWN) PhoneDownCard(link, vm::cancel, vm::resume)
            else NeedCard(stringResource(if (status.resumable) R.string.chat_paused else R.string.chat_waiting_for_you), status.why) {
                CardButton(stringResource(R.string.action_cancel_task), onClick = vm::cancel)
                if (status.resumable) CardButton(stringResource(R.string.chat_continue), primary = true, onClick = vm::resume)
            }
        }
        // 排队等开始:轮到时自动开始,点继续不能插队,只给取消
        is ExchangeStatus.Queued -> NeedCard(stringResource(R.string.chat_queued), status.why) {
            CardButton(stringResource(R.string.action_cancel_task), onClick = vm::cancel)
        }
        // 长按整块回答弹菜单;复制、引用的只是回答的字,不带上面的提示和下面的来源
        is ExchangeStatus.Done -> Box(Modifier.padding(bottom = MikaSpace.S12)) {
            AnswerArea(key, status.answer, Modifier.answerBubble()) {
                Column {
                    status.unverifiedLine?.let { line ->
                        Row(Modifier.padding(bottom = MikaSpace.S8), horizontalArrangement = Arrangement.spacedBy(MikaSpace.S8), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(MikaSize.TileIcon).background(MikaTheme.colors.warnSoft, CircleShape), contentAlignment = Alignment.Center) {
                                Icon(MikaIcons.Exclaim, null, Modifier.size(11.dp), tint = MikaTheme.colors.warn)
                            }
                            Text(line, style = MikaType.Caption, fontWeight = FontWeight.SemiBold, color = MikaTheme.colors.ink2)
                        }
                    }
                    MarkdownText(status.answer, AnswerText.copy(color = MikaTheme.colors.ink))
                    // 来源:旧记录里模型写的依据文字,或运行记录里代码记下的来源;都没有就不显示
                    if (status.evidence != null || runId != null) SourceChip(status.evidence, runId, loadSource, openSource)
                }
            }
        }
        is ExchangeStatus.Failed -> Column(Modifier.fillMaxWidth().padding(start = 2.dp, end = 2.dp, bottom = MikaSpace.S12)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MikaSpace.S8)) {
                Box(Modifier.size(8.dp).background(MikaTheme.colors.bad, CircleShape))
                Text(stringResource(R.string.chat_not_done), style = MikaType.BodyStrong, color = MikaTheme.colors.ink)
            }
            Text(status.reason, Modifier.padding(top = MikaSpace.S4), style = CardBody, color = MikaTheme.colors.ink2)
            // The task ended because the helper went away: while it is still down, offer to reconnect before retrying.
            val link = LocalPhoneLink.current
            if (link != null && status.reason == TaskService.SHELL_DIED && link.status != BuiltinShellStatus.Running) {
                val copy = PhoneDownCopy.card(link.status)
                Text(copy.body, Modifier.padding(top = MikaSpace.S8), style = MikaType.Caption, color = MikaTheme.colors.ink2)
                Row(Modifier.fillMaxWidth().padding(top = MikaSpace.S12)) {
                    CardButton(PhoneSetupCopy.RECONNECT, primary = true, enabled = !copy.connecting, tag = "phone-reconnect", onClick = link.reconnect)
                }
            }
            RecoveryActions(runId, recover)
        }
        // 停止后补上的交代当作这一轮的回答,排在「已停止」下面;还在写时一行小字
        is ExchangeStatus.Cancelled -> Column(Modifier.fillMaxWidth().padding(bottom = MikaSpace.S12)) {
            Text(stringResource(R.string.chat_stopped), Modifier.padding(start = 2.dp), style = MikaType.Body, color = MikaTheme.colors.ink2)
            if (status.summarizing) Text(
                StatusCopy.STOP_SUMMARIZING, Modifier.padding(start = 2.dp, top = MikaSpace.S4), style = MikaType.Caption, color = MikaTheme.colors.ink3,
            )
            status.summary?.let { summary ->
                Box(Modifier.padding(top = MikaSpace.S8)) {
                    AnswerArea(key, summary, Modifier.answerBubble()) {
                        MarkdownText(summary, AnswerText.copy(color = MikaTheme.colors.ink))
                    }
                }
            }
            RecoveryActions(runId, recover)
        }
    }
}

/** Shows only the request fields supplied by the existing confirmation flow. */
@Composable
internal fun ApprovalCard(
    status: ExchangeStatus.NeedsConfirmation,
    submission: ApprovalSubmission,
    onApprove: () -> Unit,
    onDecline: () -> Unit,
) {
    val c = MikaTheme.colors
    val attention = c.attentionInk
    val errorInk = c.errorInk
    MikaCard(Modifier.padding(top = MikaSpace.S8, bottom = MikaSpace.S12)) {
        Column(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = MikaSpace.S16, vertical = MikaSpace.S16),
                horizontalArrangement = Arrangement.spacedBy(MikaSpace.S12), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(MikaSize.IconButton).border(1.dp, c.hair, RoundedCornerShape(MikaRadius.Md)), contentAlignment = Alignment.Center) {
                    Icon(MikaIcons.Doc, null, Modifier.size(20.dp), tint = c.ink)
                }
                Column(Modifier.weight(1f)) {
                    Text(status.title, style = NeedTitle, color = c.ink)
                    Text(stringResource(R.string.chat_wait_approval), style = MikaType.Caption, color = attention)
                }
            }
            HorizontalDivider(color = c.hair)
            Column(Modifier.padding(MikaSpace.S16)) {
                Text(status.body, style = CardBody, color = c.ink)
                Text(ConfirmationCopy.NOTE, Modifier.padding(top = MikaSpace.S12), style = MikaType.Caption, color = c.ink2)
                if (submission.pending) Text(stringResource(R.string.relay_busy), Modifier.padding(top = MikaSpace.S8),
                    style = MikaType.Caption, color = c.ink2)
                if (submission.failed) Text(stringResource(R.string.op_failed), Modifier.padding(top = MikaSpace.S8),
                    style = MikaType.Caption, color = errorInk)
                if (LocalConfiguration.current.fontScale >= 1.5f) {
                    Column(Modifier.fillMaxWidth().padding(top = MikaSpace.S16), verticalArrangement = Arrangement.spacedBy(MikaSpace.S8)) {
                        ApprovalAction(stringResource(R.string.chat_refuse), { submission.send(onDecline) },
                            Modifier.fillMaxWidth().testTag("confirmation-decline"), enabled = !submission.pending)
                        // Paying or anything else that can't be undone: hold until the ring fills, never a single tap.
                        HoldToAllowButton(stringResource(R.string.chat_hold_to_allow), { submission.send(onApprove) },
                            Modifier.fillMaxWidth().testTag("confirmation-approve"), enabled = !submission.pending)
                    }
                } else {
                    Row(Modifier.fillMaxWidth().padding(top = MikaSpace.S16), horizontalArrangement = Arrangement.spacedBy(MikaSpace.S8)) {
                        ApprovalAction(stringResource(R.string.chat_refuse), { submission.send(onDecline) },
                            Modifier.weight(1f).testTag("confirmation-decline"), enabled = !submission.pending)
                        // Paying or anything else that can't be undone: hold until the ring fills, never a single tap.
                        HoldToAllowButton(stringResource(R.string.chat_hold_to_allow), { submission.send(onApprove) },
                            Modifier.weight(1f).testTag("confirmation-approve"), enabled = !submission.pending)
                    }
                }
            }
        }
    }
}

@Composable
private fun ApprovalAction(text: String, onClick: () -> Unit, modifier: Modifier, primary: Boolean = false, enabled: Boolean) {
    val c = MikaTheme.colors
    Box(
        modifier.heightIn(min = 48.dp).background(if (primary) c.ink else c.surface, MikaShapes.Pill)
            .border(1.dp, if (primary) c.ink else c.hair, MikaShapes.Pill).clip(MikaShapes.Pill)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick).alpha(if (enabled) 1f else 0.5f)
            .padding(horizontal = MikaSpace.S12, vertical = MikaSpace.S12),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MikaType.BodyStrong, color = if (primary) c.bg else c.ink, textAlign = TextAlign.Center)
    }
}

/** 终态后旧现场已经释放:两个按钮都开新运行,区别只是是否沿用摘要里的已确认进度。 */
@Composable
private fun RecoveryActions(runId: String?, recover: (Boolean) -> Unit) {
    if (runId == null) return
    Row(Modifier.fillMaxWidth().padding(top = MikaSpace.S12), horizontalArrangement = Arrangement.spacedBy(MikaSpace.S8)) {
        CardButton(stringResource(R.string.chat_restart_task), onClick = { recover(false) })
        CardButton(stringResource(R.string.chat_resume_checkpoint), primary = true, onClick = { recover(true) })
    }
}

/** 回答下面的「来源」小胶囊,只是入口;依据和截图在独立页面看。 */
@Composable
private fun SourceChip(text: String?, runId: String?, loadSource: suspend (String) -> EvidenceSource?, openSource: (String?, String?) -> Unit) {
    val source by produceState<EvidenceSource?>(null, runId) { value = runId?.let { loadSource(it) } }
    if (text == null && source?.items.isNullOrEmpty() && source?.screenshots.isNullOrEmpty()) return
    val c = MikaTheme.colors
    Row(
        Modifier.padding(top = MikaSpace.S12).heightIn(min = 30.dp)
            .cardSurface(c, MikaShapes.Pill).clip(MikaShapes.Pill)
            .clickable(onClickLabel = stringResource(R.string.chat_view_source)) { openSource(runId, text) }
            .padding(horizontal = MikaSpace.S12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MikaSpace.S8),
    ) {
        Icon(MikaIcons.Link, null, Modifier.size(15.dp), tint = c.ink2)
        Text(sourceLabel(source), style = PillText, color = c.ink2, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * 「需要你」卡片(要你处理、提问、确认、暂停、锁屏、被拦下):白卡,标题前一个橙色圆点,下面说明;
 * [options] 是一列可点的答案;按钮并排,次要的在左(浅色)、主要的在右(蓝色);[footer] 在最下面。
 */
@Composable
private fun NeedCard(
    title: String,
    body: String,
    footer: (@Composable () -> Unit)? = null,
    options: (@Composable () -> Unit)? = null,
    buttons: (@Composable RowScope.() -> Unit)? = null,
) {
    val c = MikaTheme.colors
    MikaCard(Modifier.padding(top = MikaSpace.S8, bottom = MikaSpace.S12)) {
        Column(Modifier.padding(horizontal = MikaSpace.S16, vertical = MikaSpace.S16)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MikaSpace.S8)) {
                Box(Modifier.size(8.dp).background(c.warnSolid, CircleShape))
                Text(title, style = NeedTitle, color = c.ink)
            }
            Text(body, Modifier.padding(top = MikaSpace.S8), style = CardBody, color = c.ink2)
            if (options != null) {
                Column(Modifier.padding(top = MikaSpace.S16).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(MikaSpace.S8)) { options() }
            }
            if (buttons != null) {
                Row(Modifier.padding(top = MikaSpace.S16).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(MikaSpace.S8)) { buttons() }
            }
            footer?.let { Box(Modifier.padding(top = MikaSpace.S12).fillMaxWidth(), contentAlignment = Alignment.Center) { it() } }
        }
    }
}

@Composable
private fun RowScope.CardButton(text: String, primary: Boolean = false, enabled: Boolean = true, tag: String? = null, onClick: () -> Unit) {
    MikaButton(
        text, onClick, Modifier.weight(1f).then(if (tag != null) Modifier.testTag(tag) else Modifier),
        kind = if (primary) ButtonKind.Primary else ButtonKind.Tonal, size = ButtonSize.Medium, enabled = enabled,
    )
}

/**
 * A task paused because phone control dropped. The card follows the helper's live state: what is wrong (Wi-Fi off,
 * wireless debugging off, reconnecting), a Reconnect button that uses the existing paired-key reconnect, and
 * Continue once it is back. After the user asked to reconnect, the task continues by itself when the helper returns.
 */
@Composable
private fun PhoneDownCard(link: PhoneLink, onCancel: () -> Unit, onContinue: () -> Unit) {
    val copy = PhoneDownCopy.card(link.status)
    var asked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(copy.back, asked) {
        if (copy.back && asked) { asked = false; onContinue() }
    }
    NeedCard(copy.title, copy.body) {
        CardButton(stringResource(R.string.action_cancel_task), onClick = onCancel)
        if (copy.back) CardButton(stringResource(R.string.chat_continue), primary = true, tag = "phone-continue", onClick = onContinue)
        else CardButton(PhoneSetupCopy.RECONNECT, primary = true, enabled = !copy.connecting, tag = "phone-reconnect") {
            asked = true
            link.reconnect()
        }
    }
}

@Composable
private fun TextLink(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Text(text, modifier.clip(MikaShapes.Pill).clickable(role = Role.Button, onClick = onClick).padding(MikaSpace.S4), style = MikaType.Caption, color = MikaTheme.colors.ink3)
}

/** 导出到「下载/Mika」的文件:小卡片,名字、大小和存放处;点了能看的在 App 里打开([FileViewer]),其余交给系统里能打开它的 App。 */
@Composable
private fun FileCards(files: List<SharedFile>) {
    val context = LocalContext.current
    val c = MikaTheme.colors
    Column(Modifier.fillMaxWidth().padding(bottom = MikaSpace.S12), verticalArrangement = Arrangement.spacedBy(MikaSpace.S8)) {
        for (f in files) {
            Row(
                Modifier.fillMaxWidth().cardSurface(c, MikaShapes.Card).clip(MikaShapes.Card)
                    .clickable(onClickLabel = stringResource(R.string.chat_open), role = Role.Button) { openShared(context, f) }
                    .padding(horizontal = MikaSpace.S16, vertical = MikaSpace.S12),
                horizontalArrangement = Arrangement.spacedBy(MikaSpace.S12),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(36.dp).background(c.neutralSoft, FileTileShape), contentAlignment = Alignment.Center) {
                    Icon(MikaIcons.Doc, null, Modifier.size(20.dp), tint = c.ink)
                }
                Column(Modifier.weight(1f)) {
                    Text(f.name, style = FileName, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${ChatViewModel.sizeLabel(f.size)} · ${f.savedAs.substringBeforeLast('/')}",
                        style = FileMeta, color = c.ink3, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
                DirectionalIcon(MikaIcons.Chevron, null, Modifier.size(MikaSize.SmallIcon), tint = c.ink3)
            }
        }
    }
}

private fun openShared(context: Context, f: SharedFile) = FileViewer.open(context, Uri.parse(f.uri), f.name)

// ---------- 输入栏 ----------

/**
 * 玻璃胶囊输入栏:左边「＋」,右边发送(没内容时灰);任务在跑时多一个停止,输入框的灰字提示插话会交给当前任务。
 * 「＋」 toggles the attach menu ([attachOpen]); the caller draws it ([AttachMenuOverlay]) floating above
 * the bar, so the bar never moves when it opens. 待发的附件在输入栏上方一排([PendingTray])。
 */
@Composable
internal fun Composer(
    modifier: Modifier,
    text: String,
    onText: (String) -> Unit,
    mode: ComposerMode,
    hasHistory: Boolean,
    onSend: () -> Unit,
    onStop: () -> Unit,
    /** Where the typed words sit on screen, kept up to date for the send flight; null when nothing needs it. */
    typed: TypedText? = null,
    /** 任务进行中补充消息交给谁;只影响下次发送。 */
    followUpMode: FollowUpMode = FollowUpMode.Steer,
    /** 这个对话明确排队、还没开始的下一件。 */
    queued: List<com.wangzan101.mika.task.QueuedFollowUp> = emptyList(),
    onFollowUpMode: (FollowUpMode) -> Unit = {},
    onCancelQueued: (String) -> Unit = {},
    onEditQueued: (String) -> Unit = {},
    onStartQueued: () -> Unit = {},
    /** 显示中的任务状态,选择器据此说「下一步生效」还是「继续后生效」。 */
    followUpStatus: ExchangeStatus? = null,
    /** Whether the attach menu is showing; the plus turns into × while it is. */
    attachOpen: Boolean = false,
    /** 沙箱就绪、没有任务在跑时才有「＋」;null hides it (unless [attachBlocked]). */
    onAttachOpen: ((Boolean) -> Unit)? = null,
    /** 附件已启用但此刻不能加(任务在跑、插话模式):「＋」还在,点了提示改切队列。 */
    attachBlocked: Boolean = false,
    attachments: List<PendingAttachment> = emptyList(),
    importing: Boolean = false,
    rejected: List<AttachmentFailure> = emptyList(),
    overLimit: Int = 0,
    onRemove: (String) -> Unit = {},
    onDismissRejected: () -> Unit = {},
    /** 要随下一句话发出去的引用;有时输入框上方一张小条,× 去掉。 */
    quote: QuoteMessage.Quote? = null,
    onRemoveQuote: () -> Unit = {},
    editRequest: Int = 0,
    /** 输入栏后面那层内容的画面;为 null 时输入栏不做模糊、用不透明底。 */
    backdrop: GlassBackdrop? = null,
    reduceMotion: Boolean = false,
    /** 按住说话从这里开会话;null 时输入框只能打字。 */
    voice: VoiceSource? = null,
    /** 说完的字;调用方把它接在已有的字后面,不自动发送。 */
    onVoiceText: (String) -> Unit = {},
    /** 松开在「在听」卡片里(「松开 发送」)说完的字:调用方接上已有的字直接发出。没给时没有「松开 发送」。 */
    onVoiceSend: ((String) -> Unit)? = null,
    /** 「还不能语音输入」里的「去选」:到设置里选转文字。 */
    onPickSpeech: () -> Unit = {},
    /** 任务在跑时说的话交给谁:卡片顶上写「插话给『…』」。 */
    steerTarget: String? = null,
    /** 按着说话时为 true:对话内容跟着虚化。 */
    onVoiceHolding: (Boolean) -> Unit = {},
    sendFromIme: Boolean = false,
    draftKey: String? = null,
    onVoiceListening: (Boolean) -> Unit = {},
    editorial: Boolean = false,
    /**
     * Space kept free under the bar for the primary navigation. The keyboard rises over that space,
     * so the bar sits at max(keyboard, [minBottom]) and never overshoots or snaps when the keyboard closes.
     */
    minBottom: Dp = 0.dp,
) {
    val c = MikaTheme.colors
    var fieldFocused by remember { mutableStateOf(false) }
    // Lines the message takes: past one, the bar keeps a fixed corner instead of turning into a tall oval.
    var fieldLines by remember { mutableIntStateOf(1) }
    // 底部从页面底色淡出到透明,输入栏是浮在上面的玻璃
    val fade = remember(c) { Brush.verticalGradient(0f to c.bg.copy(alpha = 0f), 0.6f to c.bg, 1f to c.bg) }
    val busy = mode == ComposerMode.Busy
    val context = LocalContext.current
    // 附件功能开着就保留「＋」;任务在跑、插话模式时点它只提示,不展开面板
    val showAttach = onAttachOpen != null || attachBlocked
    val density = LocalDensity.current
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val field = remember { FocusRequester() }
    val ime = WindowInsets.ime
    val nav = WindowInsets.navigationBars
    val closeAttach = { onAttachOpen?.invoke(false); Unit }
    // 「松开 发送」和发送键一样先收起附件菜单
    val vh = androidx.compose.runtime.key(draftKey) { rememberVoiceHold(voice, onVoiceText, onVoiceSend?.let { send -> { text -> closeAttach(); send(text) } }) }
    val vState = voiceState(vh)
    val voiceHolding = vh?.holding == true
    LaunchedEffect(voiceHolding) { onVoiceHolding(voiceHolding) }
    val voiceListening = voiceHolding && (vState as? HoldToTalk.State.Listening)?.ended == false
    LaunchedEffect(voiceListening) { onVoiceListening(voiceListening) }
    LaunchedEffect(editRequest) {
        if (editRequest > 0) {
            closeAttach()
            field.requestFocus()
            keyboard?.show()
        }
    }
    // 输入框聚焦时长按留给系统的选字、粘贴(悬浮、分体、实体键盘也一样);没聚焦时输入框上盖一层按住说话的手势
    val voiceGesture = vh != null && (!fieldFocused || voiceHolding)
    // 键盘从弹着到收起(返回键、键盘自己的收起键):输入框跟着失焦,又能按住说话。只看键盘的变化,实体键盘(从不弹出)不受影响
    LaunchedEffect(ime, density, vh != null) {
        if (vh == null) return@LaunchedEffect
        var wasUp = false
        snapshotFlow { ime.getBottom(density) > 0 }.collect { up ->
            if (wasUp && !up && fieldFocused) focus.clearFocus()
            wasUp = up
        }
    }
    // 输入框外面的字一变(说完填进来、点了示例),光标放到末尾,接着说或接着打都在后面
    var fieldValue by remember { mutableStateOf(TextFieldValue(text, TextRange(text.length))) }
    val shownValue = if (fieldValue.text == text) fieldValue else TextFieldValue(text, TextRange(text.length))
    val turn by animateFloatAsState(
        if (attachOpen) 45f else 0f,
        MikaMotion.specs(reduceMotion).bouncy(),
        label = "plus",
    )
    Box(
        modifier.fillMaxWidth()
            .pageBackground(c.bg, fade)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .then(if (minBottom > 0.dp) Modifier.layout { m, cons ->
                // Read the keyboard in layout, not composition: only a relayout per animation frame.
                val keyboardNow = (ime.getBottom(this) - nav.getBottom(this)).coerceAtLeast(0)
                val extra = (minBottom.roundToPx() - keyboardNow).coerceAtLeast(0)
                val p = m.measure(cons.offset(vertical = -extra))
                layout(p.width, p.height + extra) { p.placeRelative(0, 0) }
            } else Modifier)
            .padding(start = if (editorial) MikaSpace.S16 else MikaSpace.S12, end = if (editorial) MikaSpace.S16 else MikaSpace.S12, top = MikaSpace.S12, bottom = if (editorial) MikaSpace.S8 else MikaSpace.S8),
    ) {
        Column(Modifier.fillMaxWidth()) {
            if (busy || (mode == ComposerMode.Answer && (showAttach || attachments.isNotEmpty()))) {
                FollowUpModeBar(followUpMode, onFollowUpMode, followUpStatus)
            }
            FollowUpTray(queued, active = mode != ComposerMode.Idle, onEdit = onEditQueued, onCancel = onCancelQueued, onStartNow = onStartQueued)
            quote?.let { QuoteChip(it, onRemoveQuote, Modifier.padding(bottom = MikaSpace.S8)) }
            if (attachments.isNotEmpty()) PendingTray(attachments, onRemove, Modifier.padding(bottom = 2.dp))
            if (importing || rejected.isNotEmpty() || overLimit > 0) {
                Column(Modifier.fillMaxWidth().padding(start = MikaSpace.S4, bottom = MikaSpace.S8), verticalArrangement = Arrangement.spacedBy(MikaSpace.S4)) {
                    if (importing) Text(AttachCopy.IMPORTING, style = MikaType.Caption, color = c.ink3)
                    if (rejected.isNotEmpty() || overLimit > 0) {
                        val ctx = LocalContext.current
                        val attachmentLimitLabel = remember(ctx) {
                            trPlural(R.plurals.settings_attachment_file_limit_mb_n, FeatureFlags.get(ctx).attachmentMaxMb())
                        }
                        val why = listOfNotNull(
                            rejected.takeIf { it.isNotEmpty() }?.map { failure ->
                                when (failure.reason) {
                                    // The size message names the limit currently set in Settings (item 32)
                                    AttachmentFailureReason.TOO_LARGE -> stringResource(R.string.chat_attach_too_large, failure.name, attachmentLimitLabel)
                                    AttachmentFailureReason.LOW_DEVICE_SPACE -> stringResource(R.string.chat_attach_low_device_space, failure.name)
                                    AttachmentFailureReason.WORKSPACE_LIMIT -> stringResource(R.string.chat_attach_workspace_limit, failure.name)
                                    AttachmentFailureReason.IO_ERROR -> stringResource(R.string.chat_attach_io_error, failure.name)
                                }
                            }?.joinToString("\n"),
                            overLimit.takeIf { it > 0 }?.let(AttachCopy::overLimit),
                        ).joinToString("\n")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(why, Modifier.weight(1f), style = MikaType.Caption, color = c.warn)
                            TextLink(stringResource(R.string.ok_got_it), onClick = onDismissRejected)
                        }
                    }
                }
            }
            if (vh != null) {
                val title = if (busy && !steerTarget.isNullOrBlank()) stringResource(R.string.voice_steer_to, steerTarget)
                else stringResource(R.string.voice_listening)
                VoiceFloat(vh, vState, title, backdrop, reduceMotion)
            }
            Box(Modifier.fillMaxWidth()) {
            GlassBar(
                Modifier.fillMaxWidth().keepsKeyboard(), backdrop,
                shape = if (fieldLines > 1 && text.isNotEmpty()) RoundedCornerShape(MikaRadius.Xxl) else MikaShapes.Pill, frosted = true,
            ) {
                if (showAttach) {
                    val label = if (attachOpen) AttachCopy.CLOSE else AttachCopy.ADD
                    val blockedHint = stringResource(R.string.attach_blocked_running)
                    Box(
                        Modifier.minimumInteractiveComponentSize().size(MikaSize.IconButton).clip(CircleShape)
                            .clickable(enabled = !importing, onClickLabel = label, onClick = {
                                if (attachBlocked) {
                                    Toast.makeText(context, blockedHint, Toast.LENGTH_SHORT).show()
                                } else onAttachOpen?.invoke(!attachOpen)
                            }),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(MikaIcons.Plus, label, Modifier.size(MikaSize.Icon).graphicsLayer { rotationZ = turn }, tint = c.ink)
                    }
                }
                Box(Modifier.weight(1f).padding(start = if (showAttach) 2.dp else MikaSpace.S12, end = MikaSpace.S4, top = MikaSpace.S8, bottom = MikaSpace.S8)) {
                    val converting = vState is HoldToTalk.State.Converting
                    if (text.isEmpty() && !converting) {
                        // "Message Orbit" and "Say the next task…" blend into each other when a task starts or ends.
                        val hint = if (vh != null) ChatCopy.voicePlaceholder(mode, followUpMode) else ChatCopy.placeholder(mode, hasHistory, followUpMode)
                        Crossfade(hint, Modifier.fillMaxWidth(), animationSpec = MikaMotion.specs(reduceMotion).effectsDefault(), label = "composer-hint") { shown ->
                            Text(shown, style = MikaType.Body, color = c.ink3, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    BasicTextField(
                        shownValue,
                        { v -> fieldValue = v; if (v.text != text) onText(v.text) },
                        Modifier.fillMaxWidth().testTag("composer-field").focusRequester(field)
                            .then(if (typed != null) Modifier.onGloballyPositioned { typed.field = it.boundsInRoot() } else Modifier)
                            .alpha(if (converting) 0f else 1f)
                            .onFocusChanged {
                                fieldFocused = it.isFocused
                                if (it.isFocused && attachOpen) closeAttach()
                            },
                        textStyle = MikaType.Body.copy(color = c.ink, textDirection = TextDirection.Content),
                        cursorBrush = SolidColor(c.accent),
                        // Four lines at most; longer text scrolls inside the field instead of growing the bar.
                        maxLines = 4,
                        onTextLayout = { layout ->
                            fieldLines = layout.lineCount
                            typed?.let { t ->
                                t.width = (0 until layout.lineCount).maxOfOrNull(layout::getLineRight) ?: 0f
                                t.height = layout.size.height.toFloat()
                            }
                        },
                        keyboardOptions = if (sendFromIme) KeyboardOptions(imeAction = ImeAction.Send) else KeyboardOptions.Default,
                        keyboardActions = if (sendFromIme) KeyboardActions(onSend = {
                            if (AttachTray.canSend(text, attachments, importing)) onSend()
                        }) else KeyboardActions.Default,
                    )
                    // 服务商松开后在转:输入框里转圈,转好的字填进来
                    if (converting) VoiceConverting(Modifier.align(Alignment.CenterStart))
                    if (voiceGesture && vh != null) {
                        Box(Modifier.matchParentSize().holdToTalk(vh) { field.requestFocus(); keyboard?.show() })
                    }
                }
                val canSend = AttachTray.canSend(text, attachments, importing)
                // 键盘出来以后长按输入框留给系统选字;话筒按住才听,点一下只提示按住
                if (vh != null) {
                    val hint = stringResource(R.string.voice_hold_to_talk)
                    Box(
                        Modifier.minimumInteractiveComponentSize().size(MikaSize.IconButton).testTag("composer-mic").holdToTalk(vh) { vh.toast = hint },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(MikaIcons.Mic, hint, Modifier.size(MikaSize.Icon), tint = c.ink)
                    }
                }
                // 任务在跑时停止一直在;写了字再多一个发送,发出去的话交给当前任务
                // Stop and send grow and fade in place of each other (one shrinks as the other grows, so the field
                // never jumps), and the send fill eases in as you start typing, as on Claude Duet.
                val motion = MikaMotion.specs(reduceMotion)
                val swapIn = fadeIn(motion.effectsFast()) + scaleIn(motion.snappy(), initialScale = ComposerSwapScale) +
                    expandHorizontally(motion.snappy(), expandFrom = Alignment.CenterHorizontally)
                val swapOut = fadeOut(motion.effectsFast()) + scaleOut(motion.snappy(), targetScale = ComposerSwapScale) +
                    shrinkHorizontally(motion.snappy(), shrinkTowards = Alignment.CenterHorizontally)
                AnimatedVisibility(busy, enter = swapIn, exit = swapOut, label = "composer-stop") {
                    Box(
                        Modifier.minimumInteractiveComponentSize().size(MikaSize.IconButton).background(c.ink, CircleShape).clip(CircleShape)
                            .clickable(onClickLabel = stringResource(R.string.chat_stop), onClick = onStop),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(MikaIcons.Stop, stringResource(R.string.chat_stop), Modifier.size(26.dp), tint = c.bg)
                    }
                }
                val sendFill by animateColorAsState(
                    if (canSend) { if (editorial) c.ink else c.accent } else c.greySoft, motion.effectsDefault(), label = "send-fill",
                )
                val sendTint by animateColorAsState(
                    if (canSend) { if (editorial) c.bg else c.onAccent } else c.ink3, motion.effectsDefault(), label = "send-tint",
                )
                AnimatedVisibility(!busy || canSend, enter = swapIn, exit = swapOut, label = "composer-send") {
                    Box(
                        Modifier.minimumInteractiveComponentSize().size(MikaSize.IconButton)
                            .drawBehind { drawCircle(sendFill) }
                            .clip(CircleShape)
                            .clickable(enabled = canSend, onClickLabel = stringResource(R.string.chat_send)) { closeAttach(); onSend() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(MikaIcons.Up, stringResource(R.string.chat_send), Modifier.size(20.dp), tint = sendTint)
                    }
                }
            }
            if (vh != null) VoiceBarCover(vh, vState, reduceMotion, Modifier.matchParentSize())
            }
            if (vh != null) VoiceSheetHost(vh, onPickSpeech)
        }
    }
}

/**
 * Messages fade to nothing as they slide under the header instead of meeting a hard edge, on every Android
 * version and on a black background. Fully clear up to [HeaderFade] above the header's bottom ([headerPx]),
 * fully shown from the header's bottom down, so a list at rest is never dimmed. Applied outside the glass
 * source, so the header's blur (Android 12 and up) still has the unfaded messages to blur.
 */
private fun Modifier.headerFade(headerPx: () -> Int): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val bottom = headerPx().toFloat()
            if (bottom <= 0f || size.height <= 0f) return@drawWithContent
            val start = (bottom - HeaderFade.toPx()).coerceAtLeast(0f)
            drawRect(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    (start / size.height).coerceIn(0f, 1f) to Color.Transparent,
                    (bottom / size.height).coerceIn(0f, 1f) to Color.Black,
                    1f to Color.Black,
                ),
                blendMode = BlendMode.DstIn,
            )
        }

/** Stop and send start from (and shrink to) this scale when they swap. */
private const val ComposerSwapScale = 0.6f

/** Height of the fade under the chat header. */
private val HeaderFade = 44.dp

/** 跳转目标行高亮停留多久(毫秒)。 */
private const val JUMP_HIGHLIGHT_MS = 1_800L

private val FileTileShape = RoundedCornerShape(MikaRadius.Sm)
private val EmptyLead = MikaType.Body
private val ExampleText = MikaType.Body
private val BubbleText = MikaType.Body
/** 回答:正文字号,行距放宽到 1.7。 */
private val AnswerText = MikaType.Reading
private val NoteText = MikaType.Hint
private val DoneText = MikaType.Caption
private val NeedTitle = MikaType.BodyStrong
private val CardBody = MikaType.Callout
private val PillText = MikaType.Caption
private val FileName = MikaType.CalloutStrong
private val FileMeta = MikaType.Hint

/**
 * The focus header's centre: the live presence beside where you are (a channel or side chat) and
 * what is happening there. Tapping it opens the Orbit hub, like the plain header avatar.
 */
@Composable
private fun FocusPill(state: PresenceState, title: String, status: String?, statusColor: Color, onOpenHub: () -> Unit) {
    val c = MikaTheme.colors
    val label = stringResource(R.string.orbit_hub_open)
    val hidden = LocalOrbitHubShowing.current
    val presenceStatus = stringResource(presenceLabel(state))
    val shape = RoundedCornerShape(MikaRadius.Xl)
    Row(
        Modifier.widthIn(max = 230.dp).heightIn(min = 44.dp).clip(shape).background(c.surface).border(1.dp, c.hair, shape)
            .clickable(onClickLabel = label, role = Role.Button, onClick = onOpenHub)
            .semantics { stateDescription = presenceStatus }
            .testTag("orbit-focus-pill")
            .padding(start = MikaSpace.S4, end = MikaSpace.S16, top = MikaSpace.S4, bottom = MikaSpace.S4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MikaSpace.S8),
    ) {
        MikaPresenceAvatar(Modifier.size((orbitHeaderSize() * 0.62f).coerceIn(30.dp, 48.dp)).graphicsLayer { alpha = if (hidden) 0f else 1f }, state = state, framed = true)
        Column(Modifier.weight(1f, fill = false)) {
            Text(title, style = MikaType.BodyStrong, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!status.isNullOrEmpty()) {
                Text(status, style = MikaType.Hint, color = if (statusColor == Color.Unspecified) c.ink3 else statusColor,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** How wide Orbit's reply bubble may grow, as a share of the chat column. */
internal const val AnswerBubbleWidth = 0.85f

internal fun answerBubbleMaxWidth(rowWidth: Int): Int = (rowWidth * AnswerBubbleWidth).toInt()

/**
 * Phone control dropped (the wireless-debugging helper stopped or lost its connection): a short, toast-like notice
 * that says so and offers the one fix: Reconnect when a retry can do it, Turn on when wireless debugging is off,
 * otherwise Fix (phone setup). While it reconnects, a ring turns in place of the button. The longer explanation is
 * read out by TalkBack. A tap anywhere else on it closes it.
 */
@Composable
private fun HelperDropNotice(status: BuiltinShellStatus, onReconnect: () -> Unit, openSetup: () -> Unit, onDismiss: () -> Unit) {
    val c = MikaTheme.colors
    val connecting = status == BuiltinShellStatus.Connecting
    val retry = status == BuiltinShellStatus.WirelessDebuggingOff ||
        (status as? BuiltinShellStatus.Failed)?.fix == com.wangzan101.mika.core.shell.BuiltinShellFix.Retry
    val title = stringResource(R.string.helper_drop_title)
    val body = stringResource(
        when {
            connecting -> R.string.helper_drop_reconnecting
            status == BuiltinShellStatus.WirelessDebuggingOff -> R.string.helper_drop_wireless_off
            retry -> R.string.helper_drop_stopped
            else -> R.string.helper_drop_needs_setup
        },
    )
    Box(Modifier.fillMaxWidth().padding(horizontal = MikaSpace.S16, vertical = MikaSpace.S4), contentAlignment = Alignment.Center) {
        Row(
            Modifier.floatShadow(c, MikaShapes.Pill).cardSurface(c, MikaShapes.Pill).clip(MikaShapes.Pill)
                .clickable(onClick = onDismiss)
                .padding(start = MikaSpace.S16, end = MikaSpace.S4, top = MikaSpace.S4, bottom = MikaSpace.S4)
                .semantics { liveRegion = LiveRegionMode.Polite; contentDescription = "$title. $body" }
                .testTag("helper-drop-notice"),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MikaSpace.S8),
        ) {
            Box(Modifier.size(MikaSpace.S8).background(c.warnSolid, CircleShape))
            Text(title, Modifier.weight(1f, fill = false), style = MikaType.LabelStrong, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (connecting) {
                Spinner(Modifier.padding(MikaSpace.S8).size(MikaSize.SmallIcon), spinning = !MikaTheme.reduceMotion, track = c.accentSoft, head = c.accent)
            } else {
                val label = stringResource(when {
                    status == BuiltinShellStatus.WirelessDebuggingOff -> R.string.helper_turn_on
                    retry -> R.string.helper_reconnect
                    else -> R.string.helper_fix
                })
                MikaButton(label, if (retry) onReconnect else ({ onDismiss(); openSetup() }), Modifier.testTag("helper-reconnect"), size = ButtonSize.Small)
            }
        }
    }
}

/** How long the helper must stay down before the drop notice shows. */
private const val HELPER_DROP_GRACE_MS = 3_000L

/** How long the drop notice stays before it leaves on its own. */
private const val HELPER_NOTICE_MS = 6_000L
