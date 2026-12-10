package com.lumian.morningup.core.alarm.ring

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.alarm.AlarmDiagnostics
import com.lumian.morningup.core.data.db.MorningDatabase
import com.lumian.morningup.core.data.diagnostics.DiagnosticLog
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.Executor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.AudioDeviceInfoBuilder

/**
 * ISS-232: 벨소리, 볼륨 미리듣기도 '이어폰, 블루투스로 울리기'가 켜져 있고 이어폰이 있으면 이어폰으로만 들려줘요.
 * 이어폰으로 들려주는 동안 미디어 볼륨을 알람 볼륨 비율로 맞췄다가 멈추면 돌려놔요. 그 밖에는 지금처럼 알람 통로예요.
 * S24+ 결함: 초점 없이 볼륨부터 올려 듣던 음악만 커졌어요. 어느 길이든 초점을 받고, 음악이 멈출 틈 뒤에 볼륨을 맞춰요.
 */
@RunWith(RobolectricTestRunner::class)
class PreviewOutputTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val direct = Executor { it.run() }
    private val db = Room.inMemoryDatabaseBuilder(context, MorningDatabase::class.java)
        .allowMainThreadQueries()
        .setQueryExecutor(direct)
        .setTransactionExecutor(direct)
        .build()
    private val diagnostics = AlarmDiagnostics(
        DiagnosticLog(db.diagnosticLogDao()),
        { ZonedDateTime.now() },
        CoroutineScope(Dispatchers.Unconfined),
    )
    private val audio = context.getSystemService(AudioManager::class.java)
    private val route = AlarmOutputRoute(context, diagnostics)

    private fun device(type: Int): AudioDeviceInfo = AudioDeviceInfoBuilder.newBuilder().setType(type).build()

    private fun connect(vararg types: Int) {
        shadowOf(audio).setOutputDevices(types.map(::device))
    }

    @Before
    fun volumes() {
        audio.setStreamVolume(AudioManager.STREAM_ALARM, audio.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0)
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0)
    }

    @After
    fun close() = db.close()

    @Test
    fun `Hilt 앱이 아니면 지금처럼 알람 통로`() {
        assertThat(AlarmOutputRoute.from(context)).isNull()
        val output = PreviewOutput(context)
        val decision = output.decide()
        assertThat(decision.route).isEqualTo(RingRoute.System)
        assertThat(output.attributes(decision).usage).isEqualTo(AudioAttributes.USAGE_ALARM)
    }

    @Test
    fun `설정이 꺼져 있으면 이어폰이 있어도 알람 통로`() {
        route.setEnabled(false)
        connect(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, AudioDeviceInfo.TYPE_WIRED_HEADSET)
        val output = PreviewOutput(context, route)
        val decision = output.decide()
        assertThat(decision.route).isEqualTo(RingRoute.System)
        assertThat(output.attributes(decision).usage).isEqualTo(AudioAttributes.USAGE_ALARM)
    }

    @Test
    fun `설정이 켜져 있어도 이어폰이 없으면 알람 통로`() {
        route.setEnabled(true)
        connect(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)
        val output = PreviewOutput(context, route)
        val decision = output.decide()
        assertThat(decision.route).isEqualTo(RingRoute.System)
        assertThat(output.attributes(decision).usage).isEqualTo(AudioAttributes.USAGE_ALARM)
    }

    @Test
    fun `켜져 있고 이어폰이 있으면 이어폰으로만, 초점을 받고 음악이 멈출 틈 뒤에 볼륨을 맞춰요`() {
        route.setEnabled(true)
        connect(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)
        val output = PreviewOutput(context, route)
        val decision = output.decide()
        assertThat(decision.route).isEqualTo(RingRoute.Earphone(null))
        assertThat(decision.earphone?.type).isEqualTo(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)
        assertThat(output.attributes(decision).usage).isEqualTo(AudioAttributes.USAGE_MEDIA)

        val player = MediaPlayer()
        output.begin(player, decision, "test")
        val focus = shadowOf(audio).lastAudioFocusRequest.audioFocusRequest
        assertThat(focus.focusGain).isEqualTo(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        assertThat(focus.audioAttributes.usage).isEqualTo(AudioAttributes.USAGE_MEDIA)
        // 초점을 받자마자 볼륨을 바꾸면 아직 멈추지 않은 음악이 커져요(ISS-232 S24+).
        assertThat(audio.getStreamVolume(AudioManager.STREAM_MUSIC)).isEqualTo(0)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(AlarmOutputRoute.FOCUS_SETTLE_MILLIS))
        assertThat(audio.getStreamVolume(AudioManager.STREAM_MUSIC))
            .isEqualTo(audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC))

        output.stopped()
        assertThat(audio.getStreamVolume(AudioManager.STREAM_MUSIC)).isEqualTo(0)
        assertThat(shadowOf(audio).lastAbandonedAudioFocusRequest).isSameInstanceAs(focus)
        player.release()
    }

    @Test
    fun `금방 멈추면 볼륨은 건드리지 않고 초점만 놓아요`() {
        route.setEnabled(true)
        connect(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, AudioDeviceInfo.TYPE_WIRED_HEADSET)
        val output = PreviewOutput(context, route)
        val player = MediaPlayer()
        output.begin(player, output.decide(), "test")
        output.stopped()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
        assertThat(audio.getStreamVolume(AudioManager.STREAM_MUSIC)).isEqualTo(0)
        assertThat(shadowOf(audio).lastAbandonedAudioFocusRequest).isNotNull()
        player.release()
    }

    @Test
    fun `알람 통로로 들려줄 때도 초점을 받아 다른 앱 음악을 멈춰요`() {
        route.setEnabled(false)
        connect(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, AudioDeviceInfo.TYPE_WIRED_HEADSET)
        val output = PreviewOutput(context, route)
        val player = MediaPlayer()
        output.begin(player, output.decide(), "test")
        val focus = shadowOf(audio).lastAudioFocusRequest.audioFocusRequest
        assertThat(focus.focusGain).isEqualTo(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        assertThat(focus.audioAttributes.usage).isEqualTo(AudioAttributes.USAGE_ALARM)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
        assertThat(audio.getStreamVolume(AudioManager.STREAM_MUSIC)).isEqualTo(0)
        output.stopped()
        assertThat(shadowOf(audio).lastAbandonedAudioFocusRequest).isSameInstanceAs(focus)
        player.release()
    }
}
