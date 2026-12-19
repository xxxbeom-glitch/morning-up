package com.lumian.morningup.core.alarm.ring

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioManager
import android.os.Build
import androidx.core.content.edit
import com.lumian.morningup.core.alarm.AlarmDiagnostics
import com.lumian.morningup.core.model.engine.VolumeFloor
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 알람 볼륨 0 대책(결정 143, C-14). 소리를 내는 쪽이 [hold]로 잡고 [release]로 놓아요.
 * 처음 잡을 때 알람 볼륨이 가장 작으면 [VolumeFloor]대로 올리고, 모두 놓으면 원래대로 돌려요.
 * 울리는 동안 사용자가 볼륨을 직접 바꿨으면 그 값을 그대로 둬요.
 * 올린 값은 저장해 두고, 울리는 중 앱이 강제 종료돼 되돌리지 못했으면 다음에 [recoverLeftover]가 돌려요(ISS-237).
 */
@Singleton
class AlarmVolumeGuard internal constructor(
    private val audio: AudioManager?,
    private val prefs: SharedPreferences,
    private val record: (event: String, alarmId: Long?, detail: String) -> Unit,
) {
    @Inject constructor(
        @ApplicationContext context: Context,
        diagnostics: AlarmDiagnostics,
    ) : this(
        context.getSystemService(AudioManager::class.java),
        // 폰을 켠 뒤 잠금을 풀기 전에도 읽을 수 있게 기기 보호 저장소에 둬요.
        context.createDeviceProtectedStorageContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE),
        diagnostics::record,
    )

    private var holders = 0
    private var saved: Int? = null
    private var raised: Int? = null

    @Synchronized
    fun hold(alarmId: Long?) {
        holders++
        if (holders > 1) return
        val a = audio ?: return
        val current = a.getStreamVolume(STREAM)
        // 지난번에 올린 채 남은 음량이면 그때의 원래 값을 이어받아, 이번 울림이 끝날 때 돌려요.
        leftover()?.let { (from, to) ->
            if (VolumeFloor.shouldRestore(current, to)) {
                saved = from
                raised = to
                return
            }
            clear()
        }
        val min = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) a.getStreamMinVolume(STREAM) else 0
        val to = VolumeFloor.raisedTo(current, min, a.getStreamMaxVolume(STREAM)) ?: return
        // 올린 직후 강제 종료돼도 남게, 올리기 전에 바로 저장해요.
        prefs.edit(commit = true) {
            putInt(KEY_SAVED, current)
            putInt(KEY_RAISED, to)
        }
        runCatching { a.setStreamVolume(STREAM, to, 0) }
            .onSuccess {
                saved = current
                raised = to
                record(EVENT_RAISED, alarmId, "$current->$to")
            }
            .onFailure {
                clear()
                record(EVENT_FAILED, alarmId, it.javaClass.simpleName)
            }
    }

    @Synchronized
    fun release() {
        holders = (holders - 1).coerceAtLeast(0)
        if (holders > 0) return
        val to = raised
        val from = saved
        raised = null
        saved = null
        val a = audio
        if (to == null || from == null || a == null) return
        val current = a.getStreamVolume(STREAM)
        if (VolumeFloor.shouldRestore(current, to)) {
            runCatching { a.setStreamVolume(STREAM, from, 0) }
            record(EVENT_RESTORED, null, "$to->$from")
        } else {
            record(EVENT_KEPT, null, "user=$current")
        }
        clear()
    }

    /**
     * 강제 종료로 못 돌린 음량을 돌려요. 지금 울리는 중이면 건드리지 않아요(끝날 때 [release]가 돌려요).
     * 지금 음량이 우리가 올린 값과 다르면 그 사이 사용자가 바꾼 것이라 그대로 둬요.
     */
    @Synchronized
    fun recoverLeftover() {
        if (holders > 0) return
        val a = audio ?: return
        val (from, to) = leftover() ?: return
        val current = a.getStreamVolume(STREAM)
        if (VolumeFloor.shouldRestore(current, to)) {
            runCatching { a.setStreamVolume(STREAM, from, 0) }
            record(EVENT_LEFTOVER, null, "$to->$from")
        } else {
            record(EVENT_KEPT, null, "user=$current")
        }
        clear()
    }

    private fun leftover(): Pair<Int, Int>? =
        if (prefs.contains(KEY_SAVED) && prefs.contains(KEY_RAISED)) {
            prefs.getInt(KEY_SAVED, 0) to prefs.getInt(KEY_RAISED, 0)
        } else {
            null
        }

    private fun clear() = prefs.edit(commit = true) { clear() }

    companion object {
        private const val STREAM = AudioManager.STREAM_ALARM
        private const val PREFS = "alarm_volume_guard"
        private const val KEY_SAVED = "saved"
        private const val KEY_RAISED = "raised"
        const val EVENT_RAISED = "volume_raised"
        const val EVENT_FAILED = "volume_raise_failed"
        const val EVENT_RESTORED = "volume_restored"
        const val EVENT_KEPT = "volume_kept_user"
        const val EVENT_LEFTOVER = "volume_leftover_restored"
    }
}
