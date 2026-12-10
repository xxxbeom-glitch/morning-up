package com.lumian.morningup.core.alarm.ring

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import androidx.core.content.edit
import com.lumian.morningup.core.alarm.AlarmDiagnostics
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 설정 > 소리 '이어폰, 블루투스로 울리기'(TSK-276 3절, TSK-287). 처음 꺼짐 = 지금 동작 그대로(길을 정하지 않아요).
 * 켜면 울리기 시작할 때마다 연결된 유선, 블루투스 이어폰을 찾아 그쪽으로만 울리고, 없으면 폰 스피커예요.
 * 안전장치([SpeakerFallback]): 다시 울림 두 번째부터는 연결과 상관없이 폰 스피커로 울리고, 마지막 울림은 이어폰으로
 * 시작해도 잠시 뒤 폰 스피커로 바꿔요(ISS-063). 울리는 도중 이어폰이 끊겨도 폰 스피커로 바꿔요(ISS-232).
 *
 * ISS-232: 알람 소리 통로(USAGE_ALARM)는 이어폰이 꽂혀 있으면 안드로이드가 이어폰과 폰 스피커 둘 다로 내보내서,
 * 이어폰으로만 울릴 때는 미디어 통로(USAGE_MEDIA)로 열어요([RingRoute]). 미디어 볼륨이 0이면 이어폰에서 소리가 안
 * 나니 울리는 동안 알람 볼륨과 같은 비율로 맞추고 끝나면 돌려놔요.
 */
@Singleton
class AlarmOutputRoute @Inject constructor(
    @ApplicationContext private val context: Context,
    private val diagnostics: AlarmDiagnostics,
) {
    private val prefs by lazy { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    private val enabledState by lazy { MutableStateFlow(prefs.getBoolean(KEY_ENABLED, false)) }
    private val audio: AudioManager? get() = context.getSystemService(AudioManager::class.java)

    val enabled: StateFlow<Boolean> get() = enabledState.asStateFlow()

    fun setEnabled(on: Boolean) {
        prefs.edit { putBoolean(KEY_ENABLED, on) }
        enabledState.value = on
    }

    /** 이번 울림의 길과, 이어폰으로 울릴 때 고른 이어폰 장치. */
    class Decision(val route: RingRoute, val earphone: AudioDeviceInfo?)

    /**
     * 이번 울림을 낼 길을 정해요. [restsDone]은 이 울림 세션에서 다시 울림 사이에 쉰 횟수, [lastRing]은
     * 이번 울림이 끝나면 놓친 알람이 되는지, [forceSpeaker]는 이어폰으로 울리다 스피커로 바꾸는 중인지예요.
     */
    fun decide(restsDone: Int, lastRing: Boolean, forceSpeaker: Boolean = false): Decision {
        val supported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
        val enabled = enabledState.value && supported
        val outputs = if (enabled) {
            audio?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)?.toList().orEmpty()
        } else {
            emptyList()
        }
        val earphone = EarphonePick.indexOf(outputs.map { it.type })?.let(outputs::get)
        val route = if (forceSpeaker && enabled) {
            RingRoute.Speaker
        } else {
            RingRoute.choose(enabled, earphone != null, restsDone, lastRing)
        }
        return Decision(route, earphone.takeIf { route is RingRoute.Earphone })
    }

    /** [route]로 울릴 때 쓸 소리 속성. 이어폰으로만 울릴 때 말고는 지금까지처럼 알람 소리 통로예요. */
    fun attributesFor(route: RingRoute): AudioAttributes = if (route is RingRoute.Earphone) MEDIA else ALARM

    /** [player]를 [decision]의 장치로 보내요. 처음 꺼짐([RingRoute.System])이면 아무것도 안 해요. */
    fun applyTo(player: MediaPlayer, decision: Decision, restsDone: Int, lastRing: Boolean) {
        if (decision.route == RingRoute.System || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val target = decision.earphone ?: speaker()
        val ok = target != null && runCatching { player.setPreferredDevice(target) }.getOrDefault(false)
        val switchAfter = (decision.route as? RingRoute.Earphone)?.speakerAfterMillis
        diagnostics.record(
            "sound_route",
            detail = "route=${decision.route.javaClass.simpleName} type=${target?.type} rests=$restsDone " +
                "last=$lastRing ok=$ok speaker_after=${switchAfter ?: "-"}",
        )
    }

    private fun speaker(): AudioDeviceInfo? = audio?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        ?.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }

    private var savedMedia: Int? = null
    private var setMedia: Int? = null

    /** 이어폰으로 울리는 동안 미디어 볼륨을 알람 볼륨과 같은 비율로 맞춰요. [releaseMediaVolume]으로 돌려놔요. */
    @Synchronized
    fun holdMediaVolume() {
        if (setMedia != null) return
        val a = audio ?: return
        val current = a.getStreamVolume(AudioManager.STREAM_MUSIC)
        val to = EarphonePick.mediaVolumeFor(
            alarm = a.getStreamVolume(AudioManager.STREAM_ALARM),
            alarmMax = a.getStreamMaxVolume(AudioManager.STREAM_ALARM),
            mediaMax = a.getStreamMaxVolume(AudioManager.STREAM_MUSIC),
        )
        if (to == current) return
        runCatching { a.setStreamVolume(AudioManager.STREAM_MUSIC, to, 0) }
            .onSuccess {
                savedMedia = current
                setMedia = to
                diagnostics.record("earphone_volume", detail = "$current->$to")
            }
            .onFailure { diagnostics.record("earphone_volume_failed", detail = it.javaClass.simpleName) }
    }

    /** 맞춰 둔 미디어 볼륨을 돌려놔요. 울리는 동안 사용자가 직접 바꿨으면 그 값을 그대로 둬요. */
    @Synchronized
    fun releaseMediaVolume() {
        val to = setMedia ?: return
        val from = savedMedia
        setMedia = null
        savedMedia = null
        val a = audio ?: return
        if (from != null && a.getStreamVolume(AudioManager.STREAM_MUSIC) == to) {
            runCatching { a.setStreamVolume(AudioManager.STREAM_MUSIC, from, 0) }
            diagnostics.record("earphone_volume_restored", detail = "$to->$from")
        }
    }

    private var watcher: AudioDeviceCallback? = null

    /** 울리는 도중 [device]가 끊기면 [onGone]을 불러요(ISS-232: 끊기면 폰 스피커로). */
    @Synchronized
    fun watchDisconnect(device: AudioDeviceInfo, handler: Handler, onGone: () -> Unit) {
        unwatch()
        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
                if (removedDevices.any { it.id == device.id }) {
                    diagnostics.record("earphone_disconnected", detail = "type=${device.type}")
                    onGone()
                }
            }
        }
        watcher = callback
        audio?.registerAudioDeviceCallback(callback, handler)
    }

    @Synchronized
    fun unwatch() {
        watcher?.let { audio?.unregisterAudioDeviceCallback(it) }
        watcher = null
    }

    companion object {
        private const val PREFS = "alarm_output"
        private const val KEY_ENABLED = "external_output"

        /** 알람 소리 통로: 무음 모드와 미디어 볼륨에 상관없이 들려요. 이어폰이 꽂혀 있으면 스피커로도 나와요. */
        val ALARM: AudioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        /** 미디어 통로: 이어폰이 연결돼 있으면 이어폰으로만 나와요(ISS-232). */
        private val MEDIA: AudioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
    }
}
