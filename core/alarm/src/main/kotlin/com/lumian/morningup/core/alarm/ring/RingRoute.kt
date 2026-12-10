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
        TYPE_BLE_HEADSET,
        TYPE_BLUETOOTH_A2DP,
    )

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
