package com.lumian.morningup.core.alarm.ring

import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.model.engine.RingPhase
import com.lumian.morningup.core.model.engine.RingPlan
import com.lumian.morningup.core.model.engine.RingSession
import org.junit.Test

/**
 * '이어폰, 블루투스로 울리기' 안전장치(기획 3절): 이어폰을 귀에서 뺀 채 자도 결국 폰 스피커로 깨워요.
 * ISS-063: 다시 울림이 꺼졌거나 1번이면 스피커로 넘어가지 않았어요.
 * ISS-064: 놓친 알람 뒤 같은 알람이 다음 날 울리면 쉰 횟수가 이어져 처음부터 스피커였어요.
 */
class SpeakerFallbackTest {
    private fun plan(ringAgain: Int?) = RingPlan(
        alarmId = 7,
        missions = emptyList(),
        intervalMinutes = 5,
        ringAgainCount = ringAgain,
        wakeCheckEnabled = false,
        wakeCheckAskAfterMinutes = 3,
        wakeCheckAnswerSeconds = 60,
    )

    private fun ringing(ringAgain: Int?, ringsLeft: Int? = ringAgain, firedAt: Long = 1_000L, id: Long = 7) =
        RingSession(
            plan(ringAgain).copy(alarmId = id),
            RingPhase.Ringing,
            ringsLeft,
            0,
            firedAt + 120_000L,
            firedAt = firedAt,
        )

    @Test
    fun ringAgainOff_onlyRing_movesToSpeakerAfterAWhile() {
        // ISS-063: 다시 울림이 꺼진 알람은 처음이자 마지막 울림이에요. 이어폰으로 시작해도 도중에 스피커로 바꿔요.
        val delay = SpeakerFallback.speakerAfterMillis(restsDone = 0, lastRing = SpeakerFallback.isLastRing(ringing(0)))
        assertThat(delay).isEqualTo(SpeakerFallback.SPEAKER_AFTER_MILLIS)
    }

    @Test
    fun ringAgainOnce_secondRing_movesToSpeakerAfterAWhile() {
        // ISS-063: 다시 울림 1번이면 두 번째 울림(쉰 횟수 1)이 마지막이라 도중에 스피커로 바꿔요.
        val last = ringing(1, ringsLeft = 0)
        assertThat(SpeakerFallback.speakerAfterMillis(1, SpeakerFallback.isLastRing(last)))
            .isEqualTo(SpeakerFallback.SPEAKER_AFTER_MILLIS)
        // 첫 울림은 뒤에 한 번 더 있어서 이어폰 그대로예요.
        assertThat(SpeakerFallback.speakerAfterMillis(0, SpeakerFallback.isLastRing(ringing(1)))).isNull()
    }

    @Test
    fun secondRingAgainOnward_speakerFromStart() {
        // 기존 규칙: 다시 울림 두 번째부터(두 번 쉰 뒤)는 처음부터 스피커예요.
        assertThat(SpeakerFallback.speakerAfterMillis(2, lastRing = false)).isEqualTo(0L)
        assertThat(SpeakerFallback.speakerAfterMillis(3, lastRing = true)).isEqualTo(0L)
    }

    @Test
    fun untilDismissed_notLastRing() {
        // 끌 때까지 울리는 알람(null)은 마지막 울림이 없어서 쉰 횟수 규칙만 따라요.
        assertThat(SpeakerFallback.isLastRing(ringing(null))).isFalse()
        assertThat(SpeakerFallback.isLastRing(null)).isFalse()
    }

    @Test
    fun restCounter_countsPerSession() {
        val counter = RestCounter()
        val first = ringing(3)
        counter.rested(first)
        counter.rested(first)
        assertThat(counter.current(first)).isEqualTo(2)
    }

    @Test
    fun restCounter_missedThenNextDay_startsFromZero() {
        // ISS-064: 놓친 뒤(미션 끝냄이 아닌 끝) 같은 알람이 다음 날 새로 울리면 0부터 세요.
        val counter = RestCounter()
        val today = ringing(3, firedAt = 1_000L)
        counter.rested(today)
        counter.rested(today)
        counter.rested(today)
        val tomorrow = ringing(3, firedAt = 1_000L + 86_400_000L)
        assertThat(counter.current(tomorrow)).isEqualTo(0)
    }

    @Test
    fun restCounter_sessionEnded_forgetsThatAlarm() {
        val counter = RestCounter()
        val today = ringing(3)
        counter.rested(today)
        counter.ended(7)
        assertThat(counter.current(today)).isEqualTo(0)
    }

    @Test
    fun restCounter_otherAlarmInterrupts_keepsFirstAlarmCount() {
        // 쉬는 중인 알람 A에 알람 B가 끼어들었다 끝나도 A의 쉰 횟수는 그대로예요(전에는 알람 id 하나만 기억해 0이 됐어요).
        val counter = RestCounter()
        val a = ringing(3, id = 1)
        val b = ringing(3, id = 2, firedAt = 5_000L)
        counter.rested(a)
        counter.rested(a)
        assertThat(counter.current(b)).isEqualTo(0)
        counter.ended(2)
        assertThat(counter.current(a)).isEqualTo(2)
    }
}
