package com.wangzan101.mika.ui

import com.wangzan101.mika.core.agent.TaskState
import com.wangzan101.mika.ui.identity.PresenceState
import org.junit.Assert.assertEquals
import org.junit.Test

class PresenceStateTest {
    private val live = Exchange("goal", emptyList(), ExchangeStatus.Working, live = true)

    @Test fun mapsOnlyActualLiveSignals() {
        assertEquals(PresenceState.Idle, presenceFor(null, listening = false))
        assertEquals(PresenceState.Listening, presenceFor(null, listening = true))
        assertEquals(PresenceState.Thinking, presenceFor(live.copy(waitingForModel = true, draft = "streamed"), false))
        assertEquals(PresenceState.Working, presenceFor(live.copy(toolRunning = true), false))
        assertEquals(PresenceState.Working, presenceFor(live.copy(toolRunning = true, waitingForModel = true, draft = "streamed"), false))
        // A live run with narration but no tool is still working; a model request with nothing yet is thinking.
        assertEquals(PresenceState.Working, presenceFor(live, false))
        assertEquals(PresenceState.Thinking, presenceFor(live.copy(waitingForModel = true), false))
        assertEquals(PresenceState.Idle, presenceFor(live.copy(status = ExchangeStatus.Queued("wait")), false))
        assertEquals(PresenceState.Idle, presenceFor(live.copy(status = ExchangeStatus.Cancelled()), false))
    }

    @Test fun attentionAndTerminalStatesDoNotAnimateOldHistory() {
        val confirmation = live.copy(status = ExchangeStatus.NeedsConfirmation("title", "body", 1))
        val done = live.copy(status = ExchangeStatus.Done("answer", null))
        val failed = live.copy(status = ExchangeStatus.Failed("error"))
        assertEquals(PresenceState.NeedsUser, presenceFor(confirmation, false))
        assertEquals(PresenceState.NeedsUser, presenceFor(live.copy(status = ExchangeStatus.NeedsInput("question", null)), false))
        assertEquals(PresenceState.NeedsUser, presenceFor(live.copy(status = ExchangeStatus.NeedsTakeover("login", "sign in")), false))
        assertEquals(PresenceState.Success, presenceFor(done, false))
        assertEquals(PresenceState.Error, presenceFor(failed, false))
        assertEquals(PresenceState.Idle, presenceFor(done.copy(live = false), false))
        assertEquals(PresenceState.Idle, presenceFor(failed.copy(live = false), false))
        assertEquals(PresenceState.Listening, presenceFor(confirmation, true))
        assertEquals(PresenceState.NeedsUser, presenceFor(live.copy(status = ExchangeStatus.WaitingUnlock), false))
        assertEquals(PresenceState.NeedsUser, presenceFor(live.copy(status = ExchangeStatus.Paused("why", resumable = true)), false))
        assertEquals(PresenceState.Idle, presenceFor(live.copy(status = ExchangeStatus.Paused("why", resumable = false)), false))
    }

    @Test fun successSettlesAShortWhileAfterTheRunEnds() {
        val done = live.copy(status = ExchangeStatus.Done("answer", null), startedAt = 1_000L, elapsedMs = 500L)
        assertEquals(PresenceSignal(PresenceState.Success, 1_500L + SUCCESS_HOLD_MS), presenceSignal(done, false))
        // Unknown finish time: the success hold starts when the presence first sees it.
        assertEquals(PresenceSignal(PresenceState.Success, null), presenceSignal(done.copy(elapsedMs = null), false))
        assertEquals(PresenceSignal(PresenceState.Working), presenceSignal(live.copy(toolRunning = true), false))
    }

    @Test fun toolSignalFollowsTheCurrentRuntimeState() {
        val runningTool = ChatViewModel.reduce(live, TaskState.Running(1, "", tool = "read"))
        val waitingModel = ChatViewModel.reduce(runningTool, TaskState.Running(2, "", preview = "streamed"))
        assertEquals(true, runningTool.toolRunning)
        assertEquals(false, waitingModel.toolRunning)
        assertEquals(PresenceState.Thinking, presenceFor(waitingModel, false))
        val done = ChatViewModel.reduce(runningTool, TaskState.Succeeded("done"))
        assertEquals(false, done.toolRunning)
    }

    @Test fun typingDotsRiseInTurn() {
        assertEquals(1f, typingLift(0.2f, 0), 0.001f)
        assertEquals(0f, typingLift(0.2f, 2), 0.001f)
        assertEquals(1f, typingLift(0.5f, 2), 0.001f)
        assertEquals(0f, typingLift(0.95f, 0), 0.001f)
    }

    @Test fun typingShowsOnlyWhenNothingRuns() {
        assertEquals(PresenceState.Typing, presenceSignal(null, false, typing = true).state)
        assertEquals(PresenceState.Typing, presenceSignal(live.copy(live = false), false, typing = true).state)
        assertEquals(PresenceState.Working, presenceSignal(live, false, typing = true).state)
        assertEquals(PresenceState.Listening, presenceSignal(null, true, typing = true).state)
    }

    @Test fun bendingTheWaveKeepsTheRestingMarkAtRest() {
        val rest = com.wangzan101.mika.ui.identity.WaveBend()
        assertEquals(44f, com.wangzan101.mika.ui.identity.bendY(rest, 30f, 44f), 0.001f)
        // Flattening pulls a point toward the wave's middle; a swell lifts it.
        val flat = com.wangzan101.mika.ui.identity.WaveBend(amp = 0.5f)
        assertEquals(49f, com.wangzan101.mika.ui.identity.bendY(flat, 30f, 44f), 0.001f)
        val swell = com.wangzan101.mika.ui.identity.WaveBend(ripple = 1f, phase = 0f)
        assertEquals(58f, com.wangzan101.mika.ui.identity.bendY(swell, 25f, 54f), 0.001f)
    }
}
