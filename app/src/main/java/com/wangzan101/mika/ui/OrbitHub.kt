package com.wangzan101.mika.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wangzan101.mika.R
import com.wangzan101.mika.personal.PersonalRuntime
import com.wangzan101.mika.chat.ConversationStore
import com.wangzan101.mika.chat.FileLibrary
import com.wangzan101.mika.chat.FileLibrarySnapshot
import com.wangzan101.mika.chat.LibraryFile
import com.wangzan101.mika.browser.UserBrowser
import com.wangzan101.mika.memory.MemoryRuntime
import com.wangzan101.mika.core.memory.MemoryStatus
import com.wangzan101.mika.core.memory.MemoryStore
import com.wangzan101.mika.core.skills.PersonalSkill
import com.wangzan101.mika.settings.FeatureFlags
import com.wangzan101.mika.settings.OrbitIdentityMode
import com.wangzan101.mika.core.run.RunPhase
import com.wangzan101.mika.core.run.RunStore
import com.wangzan101.mika.core.run.StoredRun
import com.wangzan101.mika.core.agent.TaskState
import com.wangzan101.mika.task.TaskCenterState
import com.wangzan101.mika.task.TriggerRuntime
import com.wangzan101.mika.core.trigger.TriggerSnapshot
import com.wangzan101.mika.ui.components.MikaCard
import com.wangzan101.mika.ui.identity.MikaPresenceAvatar
import com.wangzan101.mika.ui.identity.PresenceState
import com.wangzan101.mika.ui.components.GroupCard
import com.wangzan101.mika.ui.components.GroupLabel
import com.wangzan101.mika.ui.components.ListRow
import com.wangzan101.mika.ui.components.RowChevron
import com.wangzan101.mika.ui.components.RowValue
import com.wangzan101.mika.ui.theme.MikaIcons
import com.wangzan101.mika.ui.theme.MikaMotion
import com.wangzan101.mika.ui.theme.MikaShapes
import com.wangzan101.mika.ui.theme.MikaTheme
import com.wangzan101.mika.ui.theme.MikaType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date
import com.wangzan101.mika.ui.theme.motion
import com.wangzan101.mika.ui.theme.MikaSpace
import com.wangzan101.mika.ui.theme.SettingsTint
import com.wangzan101.mika.ui.theme.MikaSize

@Composable
internal fun orbitHeaderSize(): Dp = MikaTheme.presence.headerForWidth(LocalConfiguration.current.screenWidthDp).dp

@Composable
internal fun orbitHeaderBarHeight(hasSubtitle: Boolean = false): Dp {
    val avatar = maxOf(orbitHeaderSize(), 48.dp)
    val subtitle = if (hasSubtitle) 17.dp * LocalDensity.current.fontScale else 0.dp
    return maxOf(56.dp, avatar + subtitle + 4.dp)
}

/** The header and expanded hub use the same state-driven presence. */
@Composable
internal fun OrbitHubButton(state: PresenceState, onClick: () -> Unit) {
    val size = orbitHeaderSize()
    val haptic = LocalHapticFeedback.current
    val keyboard = LocalSoftwareKeyboardController.current
    val label = stringResource(R.string.orbit_hub_open)
    val status = stringResource(presenceLabel(state))
    Box(Modifier.size(maxOf(size, 48.dp)).clip(MikaShapes.Pill)
        .semantics { contentDescription = label; stateDescription = status }
        .clickable(role = Role.Button) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            keyboard?.hide()
            onClick()
        }.testTag("orbit-hub-open"), contentAlignment = Alignment.Center) {
        val hidden = LocalOrbitHubShowing.current
        MikaPresenceAvatar(Modifier.size(size).graphicsLayer { alpha = if (hidden) 0f else 1f }, state = state, framed = true)
    }
}

private data class HubSection(val label: Int, val icon: ImageVector)
private data class HubMemoryData(val store: MemoryStore, val skills: List<PersonalSkill>)
private class HubSectionCache {
    var memory by mutableStateOf<Result<HubMemoryData>?>(null)
    var files by mutableStateOf<Result<FileLibrarySnapshot>?>(null)
    var filesRevision by mutableIntStateOf(0)
    // Today keeps its last read too, so coming back to the tab never flashes "Loading" again.
    var schedules by mutableStateOf<Result<TriggerSnapshot>?>(null)
    var history by mutableStateOf<Result<List<StoredRun>>?>(null)
}

/** Whether the Orbit hub is on screen (or animating); header avatars hide so only one presence shows. */
internal val LocalOrbitHubShowing = androidx.compose.runtime.compositionLocalOf { false }
private val hubSections = listOf(
    HubSection(R.string.orbit_hub_today, MikaIcons.Clock),
    HubSection(R.string.drawer_browser, MikaIcons.Globe),
    HubSection(R.string.memory_and_skills, MikaIcons.Spark),
    HubSection(R.string.file_library_title, MikaIcons.Doc),
    HubSection(R.string.orbit_hub_personalization, MikaIcons.Gear),
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun OrbitHub(
    state: PresenceState,
    expansion: Float,
    ready: Boolean,
    personal: PersonalRuntime,
    taskState: TaskCenterState,
    runStore: RunStore,
    memory: MemoryRuntime,
    onClose: () -> Unit,
    onTasks: () -> Unit,
    onPlans: () -> Unit,
    onOpenTask: (String) -> Unit,
    onBrowser: (String?) -> Unit,
    onMemory: () -> Unit,
    onFiles: () -> Unit,
    onPersonalization: () -> Unit,
    /** The voice personal assistant; it lives here, with Orbit, rather than in the side panel. */
    onPersonal: () -> Unit = {},
) {
    BackHandler(onBack = onClose)
    val c = MikaTheme.colors
    val context = LocalContext.current
    val cache = remember { HubSectionCache() }
    LaunchedEffect(context, cache) {
        ConversationStore.shared(context).changes.collect {
            cache.files = null
            cache.filesRevision++
        }
    }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val list = rememberLazyListState()
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val bubble = MikaTheme.presence.hubForWindow(configuration.screenWidthDp, configuration.screenHeightDp, density.fontScale).dp
    val header = orbitHeaderSize()
    val headerCenter = orbitHeaderBarHeight() / 2f
    val collapseOffset = with(density) { maxOf(96.dp, bubble * 0.75f).roundToPx() }
    val collapsed by remember(list, collapseOffset) {
        derivedStateOf { list.firstVisibleItemIndex > 0 || list.firstVisibleItemScrollOffset >= collapseOffset }
    }
    val presenceLimit = with(density) { (86.dp + bubble).roundToPx() }
    val presenceVisible by remember(list, presenceLimit) {
        derivedStateOf { list.firstVisibleItemIndex == 0 && list.firstVisibleItemScrollOffset < presenceLimit }
    }
    // The page goes opaque quickly while the presence grows out of the header, then the content fades in:
    // nothing from the screen underneath shows through, and there is only ever one avatar.
    val backdropAlpha = (expansion * 2.2f).coerceIn(0f, 1f)
    val contentAlpha = ((expansion - 0.35f) / 0.65f).coerceIn(0f, 1f)
    Box(Modifier.fillMaxSize().background(c.bg.copy(alpha = backdropAlpha)).statusBarsPadding().navigationBarsPadding().testTag("orbit-hub")) {
        LazyColumn(Modifier.fillMaxSize().padding(top = 48.dp).graphicsLayer { alpha = contentAlpha }.testTag("orbit-hub-scroll"), state = list) {
            item(key = "presence") {
                Column(Modifier.fillMaxWidth().padding(top = MikaSpace.S16), horizontalAlignment = Alignment.CenterHorizontally) {
                    // Space for the presence, drawn above the list to preserve its entrance path.
                    Box(Modifier.size(bubble))
                    Text(stringResource(R.string.app_name), Modifier.padding(top = MikaSpace.S16), style = MikaType.Title, color = c.ink)
                    Text(stringResource(presenceLabel(state, ready)), Modifier.padding(top = MikaSpace.S4), style = MikaType.Caption, color = c.ink2)
                }
            }
            stickyHeader(key = "sections") {
                Box(Modifier.fillMaxWidth().background(c.bg)) { OrbitHubTabs(selected) { selected = it } }
            }
            item(key = "content") {
                val contentModifier = Modifier.fillMaxWidth().padding(horizontal = MikaSpace.S24)
                Column(if (MikaTheme.reduceMotion) contentModifier else contentModifier.animateContentSize(MikaTheme.motion.size())) {
                    val section = hubSections[selected]
                    Text(stringResource(section.label), style = MikaType.Title, color = c.ink,
                        modifier = Modifier.padding(bottom = MikaSpace.S16))
                    when (selected) {
                        0 -> HubToday(personal, taskState, runStore, cache, onTasks, onPlans, onOpenTask, onPersonal)
                        1 -> HubBrowser(onBrowser)
                        2 -> HubMemory(memory, cache, onMemory)
                        3 -> HubFiles(cache, onFiles)
                        else -> HubPersonalization(onPersonalization)
                    }
                }
            }
        }
        if (presenceVisible) {
            // Draw outside the lazy viewport so the avatar can move from the compact header.
            Box(Modifier.align(Alignment.TopCenter).padding(top = 66.dp).size(bubble)
                .graphicsLayer { translationY = -list.firstVisibleItemScrollOffset.toFloat() },
                contentAlignment = Alignment.Center) {
                MikaPresenceAvatar(
                    Modifier.size(header + (bubble - header) * expansion).graphicsLayer {
                        translationY = -(66.dp + bubble / 2f - headerCenter).toPx() * (1f - expansion)
                    }, state = state, framed = true,
                )
            }
        }
        Row(Modifier.fillMaxWidth().align(Alignment.TopCenter).graphicsLayer { alpha = contentAlpha }
            .background(if (collapsed) c.bg else c.bg.copy(alpha = 0f)).padding(horizontal = MikaSpace.S12),
            verticalAlignment = Alignment.CenterVertically) {
            HubIconButton(MikaIcons.Close, stringResource(R.string.personal_close), onClose)
            Crossfade(collapsed, Modifier.weight(1f), animationSpec = MikaTheme.motion.effectsDefault(), label = "hub-header") { compact ->
                if (compact) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        MikaPresenceAvatar(Modifier.size(32.dp), state = state, framed = true)
                        Text(stringResource(R.string.app_name), Modifier.padding(start = MikaSpace.S8), style = MikaType.BodyStrong, color = c.ink)
                    }
                } else {
                    Text(stringResource(R.string.orbit_hub_title).uppercase(), style = MikaType.Label, color = c.ink3, textAlign = TextAlign.Center)
                }
            }
            HubIconButton(MikaIcons.Gear, stringResource(R.string.orbit_hub_personalization), onPersonalization)
        }
    }
}

/**
 * The hub's section bar. One pill slides under the chosen section on a spring, so a switch never shows
 * two highlights at once; with reduced motion it jumps.
 */
@Composable
internal fun OrbitHubTabs(selected: Int, onSelect: (Int) -> Unit) {
    val c = MikaTheme.colors
    val count = hubSections.size
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = MikaSpace.S16, vertical = MikaSpace.S16)
        .clip(MikaShapes.Pill).background(c.surface).padding(MikaSpace.S4)) {
        val slot = maxWidth / count
        val offset by animateDpAsState(
            slot * selected.coerceIn(0, count - 1),
            animationSpec = MikaTheme.motion.spatialDefault(), label = "hub-tab-indicator",
        )
        Box(Modifier.matchParentSize()) {
            Box(Modifier.offset(x = offset).width(slot).fillMaxHeight().clip(MikaShapes.Pill).background(c.answer))
        }
        Row(Modifier.fillMaxWidth().selectableGroup()) {
            hubSections.forEachIndexed { index, section ->
                val label = stringResource(section.label)
                Box(Modifier.weight(1f).heightIn(min = 48.dp).clip(MikaShapes.Pill)
                    .selectable(selected == index, role = Role.Tab) { onSelect(index) }
                    .semantics { contentDescription = label }
                    .testTag("orbit-hub-section-$index"), contentAlignment = Alignment.Center) {
                    Icon(section.icon, contentDescription = null, Modifier.size(21.dp), tint = if (selected == index) c.ink else c.ink3)
                }
            }
        }
    }
}

@Composable
private fun HubIconButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(Modifier.size(MikaSize.TouchTarget).clip(MikaShapes.Pill).clickable(role = Role.Button, onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = label, Modifier.size(MikaSize.Icon), tint = MikaTheme.colors.ink)
    }
}

@Composable
private fun HubToday(personal: PersonalRuntime, taskState: TaskCenterState, runStore: RunStore, cache: HubSectionCache, onTasks: () -> Unit, onPlans: () -> Unit, onOpenTask: (String) -> Unit, onPersonal: () -> Unit) {
    val c = MikaTheme.colors
    val context = LocalContext.current
    val snapshot by personal.state.collectAsState()
    val runs by taskState.runs.collectAsState()
    val locale = LocalConfiguration.current.locales[0]
    val schedules by produceState(cache.schedules) {
        value = try {
            Result.success(withContext(Dispatchers.IO) { TriggerRuntime.snapshot(context) })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
        cache.schedules = value
    }
    val tasks = remember(snapshot.tasks) { snapshot.tasks.sortedByDescending { it.at }.take(4) }
    val otherRuns = runs.filter { run -> snapshot.tasks.none { it.conversationId == run.conversationId } }.take(4)
    val plans = schedules?.getOrNull()?.triggers.orEmpty().filter { it.enabled }.sortedBy { it.nextAtMs }.take(3)
    val history by produceState(cache.history, runs.map { it.key }) {
        value = try {
            Result.success(withContext(Dispatchers.IO) {
                val conversations = ConversationStore.shared(context).list(includeArchived = true).mapTo(mutableSetOf()) { it.id }
                runStore.all().filter { it.threadId in conversations && (it.phase == RunPhase.Ended || it.phase == RunPhase.Interrupted) }.asReversed()
            })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
        cache.history = value
    }
    val personalIds = snapshot.tasks.mapTo(mutableSetOf()) { it.conversationId }
    val liveIds = runs.mapNotNullTo(mutableSetOf()) { it.runId.value }
    val recent = history?.getOrNull().orEmpty().filter {
        it.threadId !in personalIds && (it.recordId == null || it.recordId !in liveIds)
    }.take(3)
    MikaCard {
        Column(Modifier.fillMaxWidth().padding(MikaSpace.S16)) {
            Text(stringResource(R.string.orbit_hub_activity), style = MikaType.BodyStrong, color = c.ink)
            if (tasks.isEmpty() && otherRuns.isEmpty() && plans.isEmpty() && recent.isEmpty() && schedules?.isSuccess == true && history?.isSuccess == true) {
                Text(stringResource(R.string.orbit_hub_empty), Modifier.padding(top = MikaSpace.S12), style = MikaType.Caption, color = c.ink2)
            }
            tasks.forEach { task -> key(task.id) {
                val run = runs.firstOrNull { it.conversationId == task.conversationId }
                val live = run?.state?.collectAsState()?.value
                val status = terminalStatus(live) ?: if (live == null) personalStatus(task) else null
                HubTask(task.title, taskSection(task, live), { onOpenTask(task.conversationId) }, statusOverride = status)
            } }
            otherRuns.forEach { run -> key(run.key) {
                val live by run.state.collectAsState()
                val status = terminalStatus(live)
                taskSection(live)?.let { section -> HubTask(run.goal, section, { onOpenTask(run.conversationId) }, statusOverride = status) }
            } }
            recent.forEach { run ->
                val status = when {
                    run.phase == RunPhase.Interrupted || run.runSucceeded == false -> stringResource(R.string.personal_status_incomplete)
                    run.runSucceeded == true -> stringResource(R.string.personal_status_completed)
                    else -> null
                }
                HubTask(run.userText ?: run.goal, TaskSection.Resolved, { onOpenTask(run.threadId) }, statusOverride = status)
            }
            plans.forEach { plan ->
                val whenText = remember(plan.nextAtMs, locale) {
                    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale).format(Date(plan.nextAtMs))
                }
                HubTask(plan.reminderText ?: plan.goal, TaskSection.Upcoming, onPlans, whenText)
            }
            if (schedules == null || history == null) Text(stringResource(R.string.loading), style = MikaType.Caption, color = c.ink2)
            if (schedules?.isFailure == true || history?.isFailure == true) Text(stringResource(R.string.op_failed), style = MikaType.Caption, color = c.bad)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onTasks) { Text(stringResource(R.string.orbit_hub_tasks)) }
                TextButton(onClick = onPersonal, modifier = Modifier.testTag("hub-personal")) { Text(stringResource(R.string.drawer_personal)) }
            }
        }
    }
}

@Composable
private fun HubTask(title: String, section: TaskSection, onClick: () -> Unit, detail: String? = null, statusOverride: String? = null) {
    val c = MikaTheme.colors
    val status = when (section) {
        TaskSection.Review -> R.string.tasks_review
        TaskSection.NeedsYou -> R.string.personal_status_needs_you
        TaskSection.Working -> R.string.chat_working
        TaskSection.Waiting -> R.string.tasks_waiting
        TaskSection.Upcoming -> R.string.personal_status_queued
        TaskSection.Resolved -> R.string.tasks_resolved
    }
    Column(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(vertical = MikaSpace.S12)) {
        Text(title, style = MikaType.Body, color = c.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
        val statusText = statusOverride ?: stringResource(status)
        Text(if (detail == null) statusText else "$statusText · $detail", style = MikaType.Caption, color = c.ink2)
    }
}

@Composable
private fun terminalStatus(state: TaskState?): String? = when (state) {
    TaskState.Cancelled -> stringResource(R.string.personal_status_cancelled)
    is TaskState.Failed -> stringResource(R.string.personal_status_incomplete)
    is TaskState.Succeeded -> stringResource(R.string.personal_status_completed)
    else -> null
}

@Composable
private fun HubBrowser(onOpen: (String?) -> Unit) {
    val c = MikaTheme.colors
    val context = LocalContext.current
    val browser = remember(context) { UserBrowser.of(context) }
    val page by browser.page.collectAsState()
    val recent by browser.recent.entries.collectAsState()
    MikaCard {
        Column(Modifier.fillMaxWidth().padding(MikaSpace.S16)) {
            Text(stringResource(R.string.browser_recent_source), style = MikaType.BodyStrong, color = c.ink)
            page?.let { current -> HubEntry(current.title.ifBlank { current.url }) { onOpen(null) } }
            val pages = recent.filter { it.url != page?.url }.take(3)
            if (page == null && pages.isEmpty()) HubHint(stringResource(R.string.browser_no_recent))
            pages.forEach { item -> HubEntry(item.title.ifBlank { item.url }) { onOpen(item.url) } }
            TextButton(onClick = { onOpen(null) }) { Text(stringResource(R.string.orbit_hub_open_section)) }
        }
    }
}

@Composable
private fun HubMemory(memory: MemoryRuntime, cache: HubSectionCache, onOpen: () -> Unit) {
    LaunchedEffect(memory, cache) {
        if (cache.memory == null) {
            cache.memory = try {
                Result.success(withContext(Dispatchers.IO) { HubMemoryData(memory.store(), memory.skills().list()) })
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    val loaded = cache.memory
    val data = loaded?.getOrNull()
    val items = data?.store?.takeIf { it.available }?.items?.collectAsState()?.value.orEmpty()
    val active = items.filter { it.status == MemoryStatus.active }.sortedByDescending { it.updatedAt }
    val skills = data?.skills.orEmpty()
    val memorySub = when {
        loaded == null -> stringResource(R.string.loading)
        data == null || !data.store.available -> stringResource(R.string.memory_unavailable)
        else -> stringResource(R.string.orbit_hub_memory_count, active.size)
    }
    val skillsSub = when {
        loaded == null -> stringResource(R.string.loading)
        data == null -> stringResource(R.string.memory_unavailable)
        else -> stringResource(R.string.orbit_hub_skills_count, skills.size)
    }
    Column(verticalArrangement = Arrangement.spacedBy(MikaSpace.S16)) {
        HubGlowPair(
            stringResource(R.string.memory_memory), memorySub, active.firstOrNull()?.updatedAt,
            stringResource(R.string.memory_skills), skillsSub, skills.maxOfOrNull { it.createdAt },
            onOpen,
        )
        // The latest few, plain, under the cards; the full lists open from either card.
        val latest = active.take(3).map { it.content } + skills.take(2).map { it.name }
        if (latest.isNotEmpty()) MikaCard {
            Column(Modifier.fillMaxWidth().padding(horizontal = MikaSpace.S16, vertical = MikaSpace.S8)) {
                latest.forEach { HubEntry(it, onOpen) }
            }
        }
        if (items.any { it.status == MemoryStatus.pending }) {
            TextButton(onClick = onOpen) { Text(stringResource(R.string.memory_pending)) }
        }
    }
}

@Composable
private fun HubFiles(cache: HubSectionCache, onOpen: () -> Unit) {
    val c = MikaTheme.colors
    val context = LocalContext.current
    LaunchedEffect(context, cache.filesRevision) {
        if (cache.files == null) {
            cache.files = try {
                Result.success(withContext(Dispatchers.IO) { FileLibrary(ConversationStore.shared(context)).snapshot() })
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    val loaded = cache.files
    MikaCard {
        Column(Modifier.fillMaxWidth().padding(MikaSpace.S16)) {
            val snapshot = loaded?.getOrNull()
            when {
                loaded == null -> HubHint(stringResource(R.string.file_library_loading))
                snapshot == null -> HubHint(stringResource(R.string.file_library_load_failed))
                else -> {
                    val files = snapshot.files.sortedByDescending {
                        when (it) {
                            is LibraryFile.Input -> it.latestAtMs
                            is LibraryFile.Output -> it.latestAtMs
                        } ?: 0L
                    }.take(3)
                    if (files.isEmpty() && !snapshot.hasReadFailures) HubHint(stringResource(R.string.file_library_empty))
                    files.forEach { file ->
                        val name = when (file) {
                            is LibraryFile.Input -> file.name
                            is LibraryFile.Output -> file.sources.maxByOrNull { it.source.atMs ?: 0L }?.file?.name.orEmpty()
                        }
                        HubEntry(name, onOpen)
                    }
                    if (snapshot.hasReadFailures) HubHint(stringResource(R.string.file_library_partial))
                }
            }
            TextButton(onClick = onOpen) { Text(stringResource(R.string.orbit_hub_open_section)) }
        }
    }
}

private enum class HubSheet { Appearance, Instructions, SystemPrompt }

/** The hub's gear tab: look rows with their values, the two prompt files, and a way into all of Settings. */
@Composable
private fun HubPersonalization(onOpen: () -> Unit) {
    val context = LocalContext.current
    val flags = remember(context) { FeatureFlags.get(context) }
    val mode by remember(flags) { flags.themeModeChanges() }.collectAsState(flags.themeMode())
    val identity = MikaTheme.identity
    val files = remember(context) { com.wangzan101.mika.settings.PromptFiles.get(context) }
    var sheet by remember { mutableStateOf<HubSheet?>(null) }
    GroupCard {
        ListRow(MikaIcons.Moon, stringResource(R.string.appearance_group), stringResource(R.string.orbit_hub_appearance_sub),
            first = true, tint = SettingsTint.Indigo, onClick = { sheet = HubSheet.Appearance }) {
            RowValue(appearanceLabel(mode)); RowChevron()
        }
        ListRow(MikaIcons.Spark, stringResource(R.string.orbit_hub_look), stringResource(R.string.orbit_hub_look_sub),
            tint = SettingsTint.Gray, onClick = { sheet = HubSheet.Appearance }) {
            RowValue(stringResource(if (identity == OrbitIdentityMode.Original) R.string.orbit_identity_original else R.string.orbit_identity_monochrome))
            RowChevron()
        }
    }
    GroupLabel(stringResource(R.string.prompts_group))
    GroupCard {
        ListRow(MikaIcons.Doc, com.wangzan101.mika.settings.PromptFile.Instructions.fileName, stringResource(R.string.prompts_instructions_sub),
            first = true, tint = SettingsTint.Orange, onClick = { sheet = HubSheet.Instructions }) {
            RowValue(promptFileState(files, com.wangzan101.mika.settings.PromptFile.Instructions)); RowChevron()
        }
        ListRow(MikaIcons.Doc, com.wangzan101.mika.settings.PromptFile.SystemPrompt.fileName, stringResource(R.string.prompts_system_sub),
            tint = SettingsTint.Gray, onClick = { sheet = HubSheet.SystemPrompt }) {
            RowValue(promptFileState(files, com.wangzan101.mika.settings.PromptFile.SystemPrompt)); RowChevron()
        }
    }
    GroupCard {
        ListRow(MikaIcons.Gear, stringResource(R.string.orbit_hub_all_settings), first = true, tint = SettingsTint.Gray,
            onClick = onOpen) { RowChevron() }
    }
    sheet?.let { s ->
        val close = { sheet = null }
        androidx.compose.ui.window.Dialog(close, androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
            when (s) {
                HubSheet.Appearance -> {
                    val language = remember { com.wangzan101.mika.i18n.AppLanguage.current(context) }
                    LanguageScreen(language, onLanguage = { com.wangzan101.mika.i18n.AppLanguage.set(context, it) }, onBack = close, languageOnly = false)
                }
                HubSheet.Instructions -> PromptEditorScreen(com.wangzan101.mika.settings.PromptFile.Instructions, onBack = close)
                HubSheet.SystemPrompt -> PromptEditorScreen(com.wangzan101.mika.settings.PromptFile.SystemPrompt, onBack = close)
            }
        }
    }
}

@Composable
private fun HubEntry(title: String, onOpen: () -> Unit) {
    Text(title, Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onOpen)
        .heightIn(min = 48.dp).padding(vertical = MikaSpace.S12), style = MikaType.Body, color = MikaTheme.colors.ink,
        maxLines = 2, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun HubHint(text: String) {
    Text(text, Modifier.padding(top = MikaSpace.S12), style = MikaType.Caption, color = MikaTheme.colors.ink2)
}

internal fun presenceLabel(state: PresenceState, ready: Boolean = true): Int = when (state) {
    PresenceState.Idle, PresenceState.Typing -> if (ready) R.string.orbit_hub_ready else R.string.banner_no_model
    PresenceState.Listening -> R.string.orbit_hub_listening
    PresenceState.Thinking -> R.string.orbit_hub_thinking
    PresenceState.Working -> R.string.orbit_hub_working
    PresenceState.NeedsUser -> R.string.orbit_hub_needs_you
    PresenceState.Success -> R.string.orbit_hub_success
    PresenceState.Error -> R.string.orbit_hub_error
}
