package com.lumian.morningup.core.alarm.ring

import android.annotation.SuppressLint
import android.media.AudioDeviceInfo

/**
 * 이번 울림 소리를 어느 길로 낼지(ISS-232). 안드로이드 기기와 상관없는 판단만 모아 단위 시험으로 확인해요.
 *
 * ISS-232 원인: 알람 소리 통로(USAGE_ALARM)는 이어폰이 꽂혀 있으면 안드로이드가 일부러 이어폰과 폰 스피커 둘 다로
 * 내보내요(이어폰을 뺀 채 자도 깨우려는 시스템 규칙). 그래서 setPreferredDevice로 이어폰을 골라도 스피커 소리가
 * 남았어요. 이어폰으로만 울릴 때는 미디어 통로(USAGE_MEDIA)로 열고 이어폰 장치를 직접 골라요.
 */
sealed interface RingRoute {
    /** 설정이 꺼짐: 지금까지처럼 알람 소리 통로 그대로(길을 정하지 않아요). */
    data object System : RingRoute

    /** 폰 스피커: 알람 소리 통로에 폰 스피커를 골라요(무음 모드에서도 울려요). */
    data object Speaker : RingRoute

    /** 이어폰으로만: 미디어 통로에 이어폰 장치를 골라요. [speakerAfterMillis]가 있으면 그 뒤 폰 스피커로 바꿔요. */
    data class Earphone(val speakerAfterMillis: Long?) : RingRoute

    companion object {
        /**
         * [enabled]는 '이어폰, 블루투스로 울리기' 설정, [hasEarphone]은 지금 이어폰이 연결됐는지예요.
         * 안전장치는 [SpeakerFallback] 규칙 그대로예요.
         */
        fun choose(enabled: Boolean, hasEarphone: Boolean, restsDone: Int, lastRing: Boolean): RingRoute {
            if (!enabled) return System
            val speakerAfter = SpeakerFallback.speakerAfterMillis(restsDone, lastRing)
            return if (!hasEarphone || speakerAfter == 0L) Speaker else Earphone(speakerAfter)
        }

        /**
         * W2, W3 알림음과 벨소리, 볼륨 미리듣기의 길. 설정이 켜져 있고 이어폰이 있으면 이어폰으로만, 아니면 지금처럼
         * 알람 소리 통로 그대로예요. 알람 울림의 다시 울림 안전장치는 여기와 상관없어요.
         */
        fun earphoneOnly(enabled: Boolean, hasEarphone: Boolean): RingRoute =
            if (enabled && hasEarphone) Earphone(null) else System
    }
}

/** 이어폰 장치 고르기와 이어폰 볼륨(ISS-232). 장치 종류는 [AudioDeviceInfo]의 TYPE_ 값이에요. */
object EarphonePick {
    const val TYPE_WIRED_HEADSET = AudioDeviceInfo.TYPE_WIRED_HEADSET
    const val TYPE_WIRED_HEADPHONES = AudioDeviceInfo.TYPE_WIRED_HEADPHONES
    const val TYPE_BLUETOOTH_SCO = AudioDeviceInfo.TYPE_BLUETOOTH_SCO
    const val TYPE_BLUETOOTH_A2DP = AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
    const val TYPE_USB_HEADSET = AudioDeviceInfo.TYPE_USB_HEADSET

    @SuppressLint("InlinedApi") // 안드로이드 12 아래 기기에는 이 종류의 장치가 나오지 않아요.
    const val TYPE_BLE_HEADSET = AudioDeviceInfo.TYPE_BLE_HEADSET

    /**
     * 미디어 소리를 받을 수 있는 이어폰 종류, 앞일수록 먼저 골라요. 유선이 꽂혀 있으면 유선, 아니면 블루투스예요.
     * 블루투스 통화용 길(SCO)은 미디어 소리를 받지 못해 넣지 않아요(블루투스 이어폰은 A2DP나 LE로도 잡혀요).
     */
    val PREFERRED = listOf(
        TYPE_WIRED_HEADSET,
        TYPE_WIRED_HEADPHONES,
        TYPE_USB_HEADSET,
        TYPE_BLUETOOTH_A2DP,
        TYPE_BLE_HEADSET,
    )

    /**
     * [active]는 지금 미디어 소리가 실제로 나가는 장치들(안드로이드 13부터). 알 수 있으면 그 안에서만 이어폰을 찾고
     * (거기 이어폰이 없으면 이어폰이 미디어에 안 쓰이는 중이라 이어폰 없음), 모르면(빈 목록) 연결 목록에서 찾아요.
     */
    fun useActive(active: List<Int>): Boolean = active.isNotEmpty()

    /** 연결된 출력 장치 종류 [types] 가운데 고를 이어폰의 자리. 없으면 null이에요. */
    fun indexOf(types: List<Int>): Int? {
        for (wanted in PREFERRED) {
            val i = types.indexOf(wanted)
            if (i >= 0) return i
        }
        return null
    }

    /**
     * 이어폰으로 울리는 동안 미디어 볼륨. 미디어 볼륨이 0이면 이어폰에서 아무 소리도 안 나니, 알람 볼륨과 같은 비율로
     * 맞춰요(사용자가 정한 알람 크기 그대로). 가장 작아도 1칸이에요.
     */
    fun mediaVolumeFor(alarm: Int, alarmMax: Int, mediaMax: Int): Int {
        if (mediaMax <= 0) return 0
        val ratio = if (alarmMax > 0) alarm.coerceIn(0, alarmMax).toFloat() / alarmMax else 1f
        return Math.round(ratio * mediaMax).coerceIn(1, mediaMax)
    }
}

/**
 * 이어폰으로 울리는 동안 맞춘 미디어 볼륨을 원래 값으로 돌려놓는 장부(ISS-232). 알람 울림과 W2, W3 알림음이 함께
 * 잡을 수 있어 모두 놓을 때 돌려놔요. 미디어 볼륨은 장치마다 따로라, 울리는 도중 이어폰이 끊기면 그때는 폰 스피커
 * 볼륨을 건드리지 않고 기억해 뒀다가 같은 이어폰이 다시 연결될 때 돌려놔요. 사용자가 그사이 직접 바꿨으면 그 값을 둬요.
 * 돌려줄 값이 있으면 그 볼륨을, 바꿀 일이 없으면 null을 돌려줘요.
 */
class MediaVolumeBook(pending: Held? = null) {
    /** [key] 이어폰에서 미디어 볼륨을 [from]에서 [to]로 바꿨어요. */
    data class Held(val key: String, val from: Int, val to: Int)

    private var holders = 0

    var held: Held? = null
        private set

    /** 끊긴 이어폰에 아직 돌려놓지 못한 볼륨. */
    var pending: Held? = pending
        private set

    /** [key] 이어폰으로 울리기 시작할 때. [current]는 지금 미디어 볼륨, [target]은 맞출 값이에요. */
    fun hold(key: String, current: Int, target: Int): Int? {
        holders++
        if (holders > 1) return null
        var baseline = current
        pending?.takeIf { it.key == key }?.let { p ->
            if (current == p.to) baseline = p.from
            pending = null
        }
        if (target == baseline) return target.takeIf { it != current }
        held = Held(key, baseline, target)
        return target.takeIf { it != current }
    }

    /** 볼륨을 바꾸지 못했으면 기록을 지워요(돌려놓을 것도 없어요). */
    fun holdFailed() {
        held = null
    }

    /** 다 울렸을 때. [stillConnected]는 그 이어폰이 아직 연결됐는지, [current]는 지금 미디어 볼륨이에요. */
    fun release(stillConnected: Boolean, current: Int): Int? {
        if (holders == 0) return null
        holders--
        if (holders > 0) return null
        val h = held ?: return null
        held = null
        if (!stillConnected) {
            pending = h
            return null
        }
        return h.from.takeIf { current == h.to && it != current }
    }

    /** 이어폰 [key]가 다시 연결됐을 때. [current]는 그 이어폰의 지금 미디어 볼륨이에요. */
    fun onConnected(key: String, current: Int): Int? {
        val p = pending?.takeIf { it.key == key } ?: return null
        if (holders > 0) return null
        pending = null
        return p.from.takeIf { current == p.to && it != current }
    }
}
