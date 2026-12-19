package com.lumian.morningup.core.alarm

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.alarm.ring.MissionEscapeStore
import com.lumian.morningup.core.alarm.ring.RingNotifications
import com.lumian.morningup.core.data.db.MorningDatabase
import com.lumian.morningup.core.data.diagnostics.DiagnosticLog
import com.lumian.morningup.core.model.engine.RingPhase
import java.time.ZonedDateTime
import java.util.concurrent.Executor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * ISS-071: 울리는 동안 상주 알림(ID 1)과 깨우기 알림(ID 4)이 같은 제목, 글로 두 개 보였어요.
 * 깨우기 알림은 화면을 띄우는 데만 필요해서, 울림 화면이 맨 앞에 뜬 것을 보면 지워 하나만 남겨요.
 * 화면이 아직 안 떴으면(배너로 알려야 하면) 그대로 둬요.
 */
@RunWith(RobolectricTestRunner::class)
class RingAlertDuplicateTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val direct = Executor { it.run() }
    private val db = Room.inMemoryDatabaseBuilder(context, MorningDatabase::class.java)
        .allowMainThreadQueries()
        .setQueryExecutor(direct)
        .setTransactionExecutor(direct)
        .build()
    private val diagnostics = AlarmDiagnostics(
        DiagnosticLog(db.diagnosticLogDao()),
        NowProvider { ZonedDateTime.now() },
        CoroutineScope(Dispatchers.Unconfined),
    )
    private val notifications = RingNotifications(context, { Intent() }, diagnostics, MissionEscapeStore(context))
    private val manager = context.getSystemService(NotificationManager::class.java)

    @After
    fun close() = db.close()

    private fun activeIds() = manager.activeNotifications.map { it.id }.sorted()

    private fun afterChecks() = shadowOf(Looper.getMainLooper()).idleFor(
        java.time.Duration.ofMillis(RingNotifications.ALERT_CHECK_MILLIS * 2),
    )

    @Test
    fun ringScreenInFront_alertRemoved_oneLeft() {
        var front = false
        notifications.ringScreenVisible = { front }
        notifications.showRinging(RingPhase.Ringing)
        notifications.alertRinging(RingPhase.Ringing)
        assertThat(activeIds()).containsExactly(RingNotifications.RING_NOTIFICATION_ID, 4)

        // 화면이 아직 안 떴으면 깨우기 알림을 남겨요.
        afterChecks()
        assertThat(activeIds()).containsExactly(RingNotifications.RING_NOTIFICATION_ID, 4)

        // 울림 화면이 맨 앞에 뜨면 지워서 하나만 보여요.
        front = true
        afterChecks()
        assertThat(activeIds()).containsExactly(RingNotifications.RING_NOTIFICATION_ID)
    }

    @Test
    fun appHomeInFront_ringScreenHidden_alertKept() {
        // ISS-189: 화면이 켜졌는데 울림 화면 대신 앱 홈이 보이면, 앱이 맨 앞이어도 깨우기 알림을 지우지 않아요.
        notifications.appInFront = { true }
        notifications.ringScreenVisible = { false }
        notifications.showRinging(RingPhase.Ringing)
        notifications.alertRinging(RingPhase.Ringing)
        afterChecks()
        assertThat(activeIds()).containsExactly(RingNotifications.RING_NOTIFICATION_ID, 4)
    }

    /** ISS-236: 접은 채 울리면 커버 화면에 보일 깨우기 알림을 올리고, 펼쳐 울림 화면이 보이면 지워요. */
    @Test
    fun folded_alertStaysUntilUnfolded() {
        var unfolded = false
        notifications.mainDisplayOn = { unfolded }
        notifications.ringScreenVisible = { true }
        notifications.showRinging(RingPhase.Ringing)
        notifications.alertIfMainDisplayOff(RingPhase.Ringing)
        afterChecks()
        assertThat(activeIds()).containsExactly(RingNotifications.RING_NOTIFICATION_ID, 4)
        unfolded = true
        afterChecks()
        assertThat(activeIds()).containsExactly(RingNotifications.RING_NOTIFICATION_ID)
    }

    @Test
    fun mainDisplayOn_noExtraAlert() {
        notifications.showRinging(RingPhase.Ringing)
        notifications.alertIfMainDisplayOff(RingPhase.Ringing)
        assertThat(activeIds()).containsExactly(RingNotifications.RING_NOTIFICATION_ID)
    }

    @Test
    fun alertAgain_postsFreshAlert() {
        // 결정 73: 다시 울릴 때 깨우기 알림을 새로 올려 화면을 다시 깨워요. 지운 뒤에도 다시 올라와야 해요.
        notifications.ringScreenVisible = { true }
        notifications.showRinging(RingPhase.Ringing)
        notifications.alertRinging(RingPhase.Ringing)
        afterChecks()
        notifications.alertRinging(RingPhase.WakeCheckAsking)
        assertThat(activeIds()).containsExactly(RingNotifications.RING_NOTIFICATION_ID, 4)
    }
}
