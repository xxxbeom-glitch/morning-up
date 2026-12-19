package com.lumian.morningup.core.alarm

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.alarm.ring.RingController
import com.lumian.morningup.core.alarm.ring.RingEffectRunner
import com.lumian.morningup.core.data.session.RingSessionStore
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.MissionSetting
import com.lumian.morningup.core.model.MissionType
import com.lumian.morningup.core.model.RingAgain
import com.lumian.morningup.core.model.Snooze
import com.lumian.morningup.core.model.WakeCheck
import com.lumian.morningup.core.model.engine.AlarmStore
import com.lumian.morningup.core.model.engine.ClockAnchor
import com.lumian.morningup.core.model.engine.RingEffect
import com.lumian.morningup.core.model.engine.RingEvent
import com.lumian.morningup.core.model.engine.RingPhase
import com.lumian.morningup.core.model.engine.RingSession
import com.lumian.morningup.core.model.engine.RingStateMachine
import com.lumian.morningup.core.model.engine.TimerKind
import java.io.File
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 울리는 중 폰 시계를 바꿔도 실제로 흐른 시간대로 멈추고 다시 울려요(ISS-238). */
@RunWith(RobolectricTestRunner::class)
class RingClockChangeTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val zone = ZoneId.of("Asia/Seoul")
    private var wall = ZonedDateTime.of(2026, 12, 19, 6, 0, 0, 0, zone).toInstant().toEpochMilli()
    private var elapsed = 50_000_000L
    private var boots = 10
    private val now = NowProvider { ZonedDateTime.ofInstant(Instant.ofEpochMilli(wall), zone) }
    private val clock = ClockAnchorSource { ClockAnchor(wall - elapsed, boots) }

    private val plain = Alarm(
        id = 3,
        time = LocalTime.of(6, 0),
        missions = listOf(MissionSetting(MissionType.QuickMath, 1, 1)),
        ringAgain = RingAgain(5, 2),
    )

    private class Alarms(private val alarm: Alarm) : AlarmStore {
        override suspend fun all() = listOf(alarm)

        override suspend fun get(id: Long) = alarm.copy(id = id)

        override suspend fun save(alarm: Alarm) = Unit
    }

    private class Recorder : RingEffectRunner {
        val effects = mutableListOf<RingEffect>()
        val timer get() = effects.filterIsInstance<RingEffect.ScheduleTimer>().last()

        override suspend fun run(session: RingSession?, effects: List<RingEffect>) {
            this.effects += effects
        }
    }

    private val runner = Recorder()

    private fun TestScope.store(): RingSessionStore {
        val file = File(tmp.newFolder(), "s.preferences_pb")
        return RingSessionStore(PreferenceDataStoreFactory.create(scope = backgroundScope, produceFile = { file }))
    }

    private fun controller(sessions: RingSessionStore, alarm: Alarm = plain) =
        RingController(sessions, Alarms(alarm), runner, now, clock = clock)

    /** 실제로 시간이 흘러요. */
    private fun pass(millis: Long) {
        wall += millis
        elapsed += millis
    }

    private fun left() = runner.timer.at - wall

    private suspend fun RingController.timer() = send(RingEvent.TimerFired(runner.timer.kind))

    @Test
    fun setBack_stopsTwoMinutesAfterFirstRing() = runTest {
        for (back in listOf(30 * MINUTE, 24 * 60 * MINUTE)) {
            val c = controller(store())
            c.fire(3)
            pass(30_000)
            wall -= back
            c.resume()
            assertThat(left()).isEqualTo(RingStateMachine.RING_MILLIS - 30_000)
            pass(90_000)
            c.timer()
            assertThat(c.session.value?.phase).isEqualTo(RingPhase.Resting)
            assertThat(left()).isEqualTo(5 * MINUTE)
        }
    }

    @Test
    fun setForward_keepsRinging_notMissed() = runTest {
        val c = controller(store())
        c.fire(3)
        pass(30_000)
        wall += 60 * MINUTE
        c.resume()
        assertThat(c.session.value?.phase).isEqualTo(RingPhase.Ringing)
        assertThat(runner.effects.filterIsInstance<RingEffect.PostMissedNotification>()).isEmpty()
        assertThat(left()).isEqualTo(90_000)
    }

    @Test
    fun setForward_oldTimerArrivesFirst_isIgnoredAndSetAgain() = runTest {
        val c = controller(store())
        c.fire(3)
        pass(30_000)
        wall += 60 * MINUTE
        // 옛 시각의 타이머가 시계 변경 신호보다 먼저 왔어요.
        c.timer()
        assertThat(c.session.value?.phase).isEqualTo(RingPhase.Ringing)
        assertThat(runner.timer.kind).isEqualTo(TimerKind.RingTimeout)
        assertThat(left()).isEqualTo(90_000)
        // 이어서 온 신호로 두 번 옮기지 않아요.
        c.resume()
        assertThat(left()).isEqualTo(90_000)
    }

    @Test
    fun restSnoozeAndWakeCheck_keepRealWait() = runTest {
        val alarm = plain.copy(snooze = Snooze(enabled = true, minutes = 5, count = 1), wakeCheck = WakeCheck(true))
        val c = controller(store(), alarm)
        c.fire(3)
        c.send(RingEvent.Snoozed)
        val snooze = left()
        pass(MINUTE)
        wall -= 60 * MINUTE
        c.resume()
        assertThat(left()).isEqualTo(snooze - MINUTE)
        pass(left())
        c.timer()
        assertThat(c.session.value?.phase).isEqualTo(RingPhase.Ringing)

        c.send(RingEvent.MissionStarted)
        c.send(RingEvent.MissionCompleted)
        assertThat(c.session.value?.phase).isEqualTo(RingPhase.AwaitingWakeCheck)
        val wait = left()
        wall += 60 * MINUTE
        c.resume()
        assertThat(left()).isEqualTo(wait)
        pass(wait)
        c.timer()
        assertThat(c.session.value?.phase).isEqualTo(RingPhase.WakeCheckAsking)
    }

    @Test
    fun suspendedAlarm_movesTogether() = runTest {
        val c = controller(store())
        c.fire(3)
        pass(RingStateMachine.RING_MILLIS)
        c.timer()
        // 쉬는 중에 다른 알람이 울려요. 앞 알람은 5분 뒤에 다시 울려야 해요.
        c.fire(4)
        wall -= 60 * MINUTE
        pass(MINUTE)
        c.resume()
        c.send(RingEvent.MissionStarted)
        c.send(RingEvent.MissionCompleted)
        assertThat(c.session.value?.plan?.alarmId).isEqualTo(3)
        assertThat(left()).isEqualTo(4 * MINUTE)
        // 이어간 뒤에도 같은 변경을 또 옮기지 않아요.
        c.resume()
        assertThat(left()).isEqualTo(4 * MINUTE)
    }

    @Test
    fun reboot_isNotClockChange() = runTest {
        val sessions = store()
        controller(sessions).fire(3)
        val ends = runner.timer.at
        // 3분 동안 껐다 켰어요. 흐른 시간은 0부터 다시 세요.
        wall += 3 * MINUTE
        elapsed = 20_000
        boots++
        val revived = controller(sessions)
        revived.resume()
        assertThat(runner.timer.at).isEqualTo(ends)
        // 켠 뒤에 바꾼 시계는 새 기준점으로 따라가요.
        wall -= 60 * MINUTE
        revived.resume()
        assertThat(runner.timer.at).isEqualTo(ends - 60 * MINUTE)
    }

    @Test
    fun reboot_afterLongOff_stillMissed() = runTest {
        val sessions = store()
        controller(sessions).fire(3)
        wall += 15 * MINUTE
        elapsed = 20_000
        boots++
        assertThat(controller(sessions).resume()).isNull()
        assertThat(runner.effects).contains(RingEffect.PostMissedNotification(3))
    }

    @Test
    fun noClockChange_oldSessionWithoutAnchor_sameAsBefore() = runTest {
        val sessions = store()
        // 옛 판이 저장한 세션에는 기준점이 없어요.
        RingController(sessions, Alarms(plain), runner, now).fire(3)
        assertThat(sessions.load()?.clock).isNull()
        val ends = runner.timer.at
        pass(10_000)
        val c = controller(sessions)
        c.resume()
        assertThat(runner.timer.at).isEqualTo(ends)
        assertThat(sessions.load()?.clock).isNotNull()
        // 1초 안쪽 차이는 시계 변경으로 보지 않아요.
        wall += 400
        c.resume()
        assertThat(runner.timer.at).isEqualTo(ends)
    }

    private companion object {
        const val MINUTE = 60_000L
    }
}
