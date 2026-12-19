package com.lumian.morningup.core.alarm

import android.content.Context
import android.media.AudioManager
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.alarm.ring.AlarmVolumeGuard
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 울리는 동안만 알람 볼륨 0을 최소로 올리고, 끈 뒤 돌려요(결정 143, C-14). */
@RunWith(RobolectricTestRunner::class)
class AlarmVolumeGuardTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val audio = context.getSystemService(AudioManager::class.java)
    private val events = mutableListOf<String>()
    private val prefs = context.getSharedPreferences("volume_test", Context.MODE_PRIVATE)
    private val guard = newGuard()
    private val stream = AudioManager.STREAM_ALARM
    private val max get() = audio.getStreamMaxVolume(stream)
    private val volume get() = audio.getStreamVolume(stream)

    /** 앱이 강제 종료된 뒤 새로 켠 것과 같아요. 메모리 값은 없고 저장된 값만 남아요. */
    private fun newGuard() = AlarmVolumeGuard(audio, prefs) { event, _, _ -> events += event }

    @Test
    fun zero_raisedWhileHeld_thenRestored() {
        audio.setStreamVolume(stream, 0, 0)
        guard.hold(7)
        assertThat(volume).isGreaterThan(0)
        assertThat(volume).isAtMost(max)
        guard.release()
        assertThat(volume).isEqualTo(0)
        assertThat(events).containsExactly(AlarmVolumeGuard.EVENT_RAISED, AlarmVolumeGuard.EVENT_RESTORED).inOrder()
    }

    @Test
    fun audible_untouched() {
        audio.setStreamVolume(stream, 3, 0)
        guard.hold(7)
        guard.release()
        assertThat(volume).isEqualTo(3)
        assertThat(events).isEmpty()
    }

    @Test
    fun userChangedWhileRinging_keepsUserValue() {
        audio.setStreamVolume(stream, 0, 0)
        guard.hold(7)
        audio.setStreamVolume(stream, max, 0)
        guard.release()
        assertThat(volume).isEqualTo(max)
        assertThat(events.last()).isEqualTo(AlarmVolumeGuard.EVENT_KEPT)
    }

    @Test
    fun twoHolders_restoreAfterBothRelease() {
        audio.setStreamVolume(stream, 0, 0)
        guard.hold(7)
        guard.hold(7)
        guard.release()
        assertThat(volume).isGreaterThan(0)
        guard.release()
        assertThat(volume).isEqualTo(0)
        guard.release()
        assertThat(volume).isEqualTo(0)
    }

    // ---- 울리는 중 강제 종료(ISS-237) ----

    @Test
    fun killedWhileRinging_nextStartRestoresOnce() {
        audio.setStreamVolume(stream, 0, 0)
        guard.hold(7)
        val next = newGuard()
        next.recoverLeftover()
        assertThat(volume).isEqualTo(0)
        assertThat(events.last()).isEqualTo(AlarmVolumeGuard.EVENT_LEFTOVER)
        // 한 번 돌리면 끝이에요. 그 뒤 사용자가 같은 크기로 맞춰도 건드리지 않아요.
        audio.setStreamVolume(stream, 4, 0)
        next.recoverLeftover()
        assertThat(volume).isEqualTo(4)
    }

    @Test
    fun killedWhileRinging_userChangedSince_keepsUserValue() {
        audio.setStreamVolume(stream, 0, 0)
        guard.hold(7)
        audio.setStreamVolume(stream, max, 0)
        newGuard().recoverLeftover()
        assertThat(volume).isEqualTo(max)
        assertThat(events.last()).isEqualTo(AlarmVolumeGuard.EVENT_KEPT)
    }

    @Test
    fun killedThenRingsAgain_restoresOriginalAfterRing() {
        audio.setStreamVolume(stream, 0, 0)
        guard.hold(7)
        val raised = volume
        val next = newGuard()
        next.hold(7)
        assertThat(volume).isEqualTo(raised)
        // 울리는 중에는 앱을 열어도 소리를 줄이지 않아요.
        next.recoverLeftover()
        assertThat(volume).isEqualTo(raised)
        next.release()
        assertThat(volume).isEqualTo(0)
    }

    @Test
    fun killed_userChanged_thenRings_keepsUserValue() {
        audio.setStreamVolume(stream, 0, 0)
        guard.hold(7)
        audio.setStreamVolume(stream, max, 0)
        val next = newGuard()
        next.hold(7)
        next.release()
        assertThat(volume).isEqualTo(max)
        audio.setStreamVolume(stream, 0, 0)
        next.recoverLeftover()
        assertThat(volume).isEqualTo(0)
    }

    @Test
    fun normalEnd_leavesNothingToRecover() {
        audio.setStreamVolume(stream, 0, 0)
        guard.hold(7)
        val raised = volume
        guard.release()
        audio.setStreamVolume(stream, raised, 0)
        newGuard().recoverLeftover()
        assertThat(volume).isEqualTo(raised)
    }
}
