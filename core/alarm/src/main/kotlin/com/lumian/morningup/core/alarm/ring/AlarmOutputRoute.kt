package com.lumian.morningup.core.alarm.ring

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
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
 * 켜면 울리기 시작할 때마다 연결된 블루투스, 유선 이어폰을 찾아 그쪽으로 울리고, 없으면 폰 스피커예요.
 * 안전장치([SpeakerFallback]): 다시 울림 두 번째부터는 연결과 상관없이 폰 스피커로 울리고, 마지막 울림은 이어폰으로
 * 시작해도 잠시 뒤 폰 스피커로 바꿔요(ISS-063).
 */
@Singleton
class AlarmOutputRoute @Inject constructor(
    @ApplicationContext private val context: Context,
    private val diagnostics: AlarmDiagnostics,
) {
    private val prefs by lazy { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    private val enabledState by lazy { MutableStateFlow(prefs.getBoolean(KEY_ENABLED, false)) }

    val enabled: StateFlow<Boolean> get() = enabledState.asStateFlow()

    fun setEnabled(on: Boolean) {
        prefs.edit { putBoolean(KEY_ENABLED, on) }
        enabledState.value = on
    }

    /**
     * 이번 울림을 [player]로 낼 길을 정해요. [restsDone]은 이 울림 세션에서 다시 울림 사이에 쉰 횟수, [lastRing]은
     * 이번 울림이 끝나면 놓친 알람이 되는지예요. 이어폰으로 보냈는데 도중에 폰 스피커로 바꿔야 하면 기다릴 시간을
     * 돌려줘요. 그 시간이 지나면 [toSpeaker]를 불러요. 바꿀 일이 없으면 null이에요.
     */
    fun apply(player: MediaPlayer, restsDone: Int, lastRing: Boolean = false): Long? {
        if (!enabledState.value || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return null
        val manager = context.getSystemService(AudioManager::class.java) ?: return null
        val outputs = manager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).toList()
        val speakerAfter = SpeakerFallback.speakerAfterMillis(restsDone, lastRing)
        val external = outputs.firstOrNull { it.type in EXTERNAL_TYPES }
        val target = if (speakerAfter == 0L || external == null) {
            outputs.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
        } else {
            external
        }
        val ok = target != null && runCatching { player.setPreferredDevice(target) }.getOrDefault(false)
        val switchAfter = speakerAfter?.takeIf { it > 0L && external != null && target == external }
        diagnostics.record(
            "sound_route",
            detail = "type=${target?.type} rests=$restsDone last=$lastRing ok=$ok speaker_after=${switchAfter ?: "-"}",
        )
        return switchAfter
    }

    /** 이어폰으로 울리던 [player]를 폰 스피커로 바꿔요(ISS-063 안전장치). */
    fun toSpeaker(player: MediaPlayer) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val manager = context.getSystemService(AudioManager::class.java) ?: return
        val speaker = manager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            .firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
        val ok = speaker != null && runCatching { player.setPreferredDevice(speaker) }.getOrDefault(false)
        diagnostics.record("sound_route_speaker", detail = "type=${speaker?.type} ok=$ok")
    }

    companion object {
        private const val PREFS = "alarm_output"
        private const val KEY_ENABLED = "external_output"

        private val EXTERNAL_TYPES = buildSet {
            add(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)
            add(AudioDeviceInfo.TYPE_BLUETOOTH_SCO)
            add(AudioDeviceInfo.TYPE_WIRED_HEADSET)
            add(AudioDeviceInfo.TYPE_WIRED_HEADPHONES)
            add(AudioDeviceInfo.TYPE_USB_HEADSET)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(AudioDeviceInfo.TYPE_BLE_HEADSET)
        }
    }
}
