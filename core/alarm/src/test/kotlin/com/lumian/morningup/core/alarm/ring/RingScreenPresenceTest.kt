package com.lumian.morningup.core.alarm.ring

import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.model.engine.RingPhase
import com.lumian.morningup.core.model.engine.RingPlan
import com.lumian.morningup.core.model.engine.RingSession
import org.junit.Test

/** ISS-188: 권한이 없어 울림 화면이 못 떠도, 울리는 중 앱을 열면 울림 화면으로 보내요. 보낼 단계만 골라요. */
class RingScreenPresenceTest {
    private val plan = RingPlan(
        alarmId = 7,
        missions = emptyList(),
        intervalMinutes = 5,
        ringAgainCount = 3,
        wakeCheckEnabled = true,
        wakeCheckAskAfterMinutes = 3,
        wakeCheckAnswerSeconds = 60,
    )

    private fun session(phase: RingPhase, paused: Long? = null) =
        RingSession(plan, phase, 3, 0, 60_000L, pausedLeftMillis = paused)

    @Test
    fun needsScreen_ringingMissionAndAsking() {
        assertThat(RingScreenPresence.needsScreen(session(RingPhase.Ringing))).isTrue()
        assertThat(RingScreenPresence.needsScreen(session(RingPhase.InMission))).isTrue()
        assertThat(RingScreenPresence.needsScreen(session(RingPhase.WakeCheckAsking))).isTrue()
        assertThat(RingScreenPresence.needsScreen(session(RingPhase.RecheckAsking))).isTrue()
    }

    @Test
    fun needsScreen_notWhileRestingWaitingPausedOrNone() {
        assertThat(RingScreenPresence.needsScreen(null)).isFalse()
        assertThat(RingScreenPresence.needsScreen(session(RingPhase.Resting))).isFalse()
        assertThat(RingScreenPresence.needsScreen(session(RingPhase.AwaitingWakeCheck))).isFalse()
        assertThat(RingScreenPresence.needsScreen(session(RingPhase.AwaitingRecheck))).isFalse()
        assertThat(RingScreenPresence.needsScreen(session(RingPhase.WakeCheckAsking, paused = 30_000L))).isFalse()
    }

    @Test
    fun visible_followsStartStop() {
        RingScreenPresence.started()
        assertThat(RingScreenPresence.visible).isTrue()
        RingScreenPresence.stopped()
        assertThat(RingScreenPresence.visible).isFalse()
    }
}
