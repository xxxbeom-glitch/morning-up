package com.lumian.morningup.core.alarm.ring

import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.model.engine.RingPhase
import com.lumian.morningup.core.model.engine.RingPlan
import com.lumian.morningup.core.model.engine.RingSession
import org.junit.Test

/** 결정 185, M-14 A안: W2, W3 증기 사이렌은 1분 동안 10초마다(0, 10, ... 50초) 모두 6번 울려요. */
class ChimeNudgeTest {
    private val plan = RingPlan(
        alarmId = 7,
        missions = emptyList(),
        intervalMinutes = 5,
        ringAgainCount = 3,
        wakeCheckEnabled = true,
        wakeCheckAskAfterMinutes = 3,
        wakeCheckAnswerSeconds = 60,
    )

    private fun session(phase: RingPhase, endsAt: Long = 60_000L, paused: Long? = null) =
        RingSession(plan, phase, 3, 0, endsAt, pausedLeftMillis = paused)

    @Test
    fun label_w2AndW3_onlyWhileAsking() {
        assertThat(ChimeNudge.label(RingPhase.WakeCheckAsking)).isEqualTo("w2")
        assertThat(ChimeNudge.label(RingPhase.RecheckAsking)).isEqualTo("w3")
        assertThat(ChimeNudge.label(RingPhase.Ringing)).isNull()
        assertThat(ChimeNudge.label(null)).isNull()
    }

    @Test
    fun delay_everyTenSeconds_sixTimesInOneMinute() {
        // 0초는 화면이 뜰 때 PlayChime이 내고, 그 뒤 10초마다예요.
        assertThat(ChimeNudge.delayMillis(session(RingPhase.WakeCheckAsking), now = 0L)).isEqualTo(10_000L)
        assertThat(ChimeNudge.delayMillis(session(RingPhase.RecheckAsking), now = 13_000L)).isEqualTo(7_000L)
        // 핸들러가 지점에 맞춰(또는 조금 일찍) 불리면 같은 지점이 아니라 다음 지점을 걸어요.
        assertThat(ChimeNudge.delayMillis(session(RingPhase.WakeCheckAsking), now = 10_000L)).isEqualTo(10_000L)
        assertThat(ChimeNudge.delayMillis(session(RingPhase.WakeCheckAsking), now = 9_990L)).isEqualTo(10_010L)
        // 0초부터 지점을 따라가면 10, 20, 30, 40, 50초 다섯 번(뜰 때 한 번까지 모두 6번)이에요.
        val points = generateSequence(0L) { t ->
            ChimeNudge.delayMillis(session(RingPhase.WakeCheckAsking), t)?.let { t + it }
        }.drop(1).toList()
        assertThat(points).containsExactly(10_000L, 20_000L, 30_000L, 40_000L, 50_000L).inOrder()
    }

    @Test
    fun delay_nullWhenPassedPausedOrNotAsking() {
        assertThat(ChimeNudge.delayMillis(session(RingPhase.WakeCheckAsking), now = 50_000L)).isNull()
        assertThat(ChimeNudge.delayMillis(session(RingPhase.WakeCheckAsking, paused = 40_000L), now = 0L)).isNull()
        assertThat(ChimeNudge.delayMillis(session(RingPhase.Ringing), now = 0L)).isNull()
        assertThat(ChimeNudge.delayMillis(null, now = 0L)).isNull()
    }
}
