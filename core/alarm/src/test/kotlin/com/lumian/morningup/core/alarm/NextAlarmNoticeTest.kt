package com.lumian.morningup.core.alarm

import android.app.NotificationManager
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.data.AlarmRepository
import com.lumian.morningup.core.data.db.MorningDatabase
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.engine.KoreanHolidays
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.Executor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowLooper

/** '다음 알람 늘 보이기' 알림은 지워도 켜 둔 동안 다시 떠요(ISS-231). */
@RunWith(RobolectricTestRunner::class)
class NextAlarmNoticeTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val direct = Executor { it.run() }
    private val db = Room.inMemoryDatabaseBuilder(context, MorningDatabase::class.java)
        .allowMainThreadQueries()
        .setQueryExecutor(direct)
        .setTransactionExecutor(direct)
        .build()
    private val repository = AlarmRepository(db.alarmDao())
    private val start = ZonedDateTime.of(2026, 12, 9, 22, 0, 0, 0, ZoneId.of("Asia/Seoul"))
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val notice = NextAlarmNotice(context, repository, KoreanHolidays, NowProvider { start }, scope)
    private val manager = context.getSystemService(NotificationManager::class.java)

    @After
    fun close() {
        scope.cancel()
        db.close()
    }

    private fun posted() = shadowOf(manager).allNotifications.filter { it.channelId == "next_alarm" }

    /** Room 흐름이 다른 스레드에서 오는 것을 잠깐 기다려요. */
    private fun waitUntil(check: () -> Boolean) {
        repeat(WAIT_STEPS) {
            ShadowLooper.idleMainLooper()
            if (check()) return
            Thread.sleep(WAIT_STEP_MILLIS)
        }
    }

    @Test
    fun dismissed_whileOn_isPostedAgain_withDeleteIntent() {
        runBlocking { repository.insert(Alarm(time = LocalTime.of(7, 0))) }
        notice.setEnabled(true)
        waitUntil { posted().isNotEmpty() }
        // 지우면 우리 받는 쪽([NextAlarmNoticeReceiver])으로 '지웠어요' 신호가 와요.
        val deleted = shadowOf(posted().single().deleteIntent).savedIntent
        assertThat(deleted.component?.className).isEqualTo(NextAlarmNoticeReceiver::class.java.name)
        assertThat(deleted.action).isEqualTo(NextAlarmNotice.ACTION_DISMISSED)

        // '모두 지우기'와 같아요: 알림이 사라지고, 받는 쪽이 repost를 불러요.
        manager.cancel(NextAlarmNotice.NOTIFICATION_ID)
        assertThat(posted()).isEmpty()
        notice.repost()
        waitUntil { posted().isNotEmpty() }
        assertThat(posted()).hasSize(1)
    }

    @Test
    fun dismissed_whileOff_staysGone() {
        runBlocking { repository.insert(Alarm(time = LocalTime.of(7, 0))) }
        notice.setEnabled(true)
        waitUntil { posted().isNotEmpty() }
        notice.setEnabled(false)
        waitUntil { posted().isEmpty() }
        assertThat(posted()).isEmpty()

        notice.repost()
        waitUntil { posted().isNotEmpty() }
        assertThat(posted()).isEmpty()
    }

    private companion object {
        const val WAIT_STEPS = 20
        const val WAIT_STEP_MILLIS = 50L
    }
}
