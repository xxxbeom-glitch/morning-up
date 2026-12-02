package com.lumian.morningup.core.alarm.ring

import com.lumian.morningup.core.model.engine.RingSession

/**
 * '이어폰, 블루투스로 울리기' 안전장치(기획 3절 '이어폰을 귀에서 뺀 채 자도 결국 깨우게요').
 * - 다시 울림 두 번째부터(두 번 쉰 뒤)는 처음부터 폰 스피커예요(TSK-287).
 * - 마지막 울림(뒤에 더 울릴 차례가 없음)은 이어폰으로 시작해도 [SPEAKER_AFTER_MILLIS] 뒤 폰 스피커로 바꿔요(ISS-063).
 *   다시 울림이 꺼졌거나 1번인 알람도 놓친 알람으로 끝나기 전에 스피커로 울리게요.
 */
object SpeakerFallback {
    /** 다시 울림 두 번째부터 폰 스피커예요(처음 울림과 첫 다시 울림까지만 이어폰). */
    const val SPEAKER_FROM_RESTS = 2

    /** 마지막 울림에서 이어폰으로 울린 뒤 폰 스피커로 바꾸기까지. 한 번 울리는 길이 2분의 절반이에요. */
    const val SPEAKER_AFTER_MILLIS = 60_000L

    /** 이번 울림이 끝나면 놓친 알람이 되는지(뒤에 다시 울림이 남지 않음). 끌 때까지 울리는 알람은 아니에요. */
    fun isLastRing(session: RingSession?): Boolean = session?.ringsLeft?.let { it <= 0 } == true

    /**
     * 폰 스피커로 바꿀 때까지 기다릴 시간. 0이면 처음부터 스피커, null이면 이번 울림은 이어폰 그대로예요.
     * [restsDone]은 이 울림 세션에서 다시 울림 사이에 쉰 횟수예요.
     */
    fun speakerAfterMillis(restsDone: Int, lastRing: Boolean): Long? = when {
        restsDone >= SPEAKER_FROM_RESTS -> 0L
        lastRing -> SPEAKER_AFTER_MILLIS
        else -> null
    }
}

/**
 * 울림 세션마다 다시 울림 사이에 쉰 횟수(TSK-287). 세션은 알람 id와 처음 울린 시각([RingSession.firedAt])으로 구분해요.
 * ISS-064: 전에는 알람 id 하나만 기억하고 미션을 끝냈을 때만 비워서, 놓친 뒤 같은 알람이 다음 날 울리면 쉰 횟수가
 * 이어져 처음부터 스피커였어요. 새로 울린 세션은 시각이 달라 0부터 세고, 세션이 끝나면 그 알람 기록을 지워요.
 * 다른 알람이 끼어들었다 끝나도 쉬던 알람의 횟수는 남아요.
 */
internal class RestCounter {
    private data class Key(val alarmId: Long, val firedAt: Long)

    private val counts = mutableMapOf<Key, Int>()

    private fun key(session: RingSession) = Key(session.plan.alarmId, session.firedAt)

    @Synchronized
    fun current(session: RingSession?): Int = session?.let { counts[key(it)] } ?: 0

    @Synchronized
    fun rested(session: RingSession?) {
        val k = session?.let(::key) ?: return
        counts[k] = (counts[k] ?: 0) + 1
    }

    /** 울림이 끝났거나(놓침, 해제, 취소) 미션을 끝내 처음부터 다시 셀 때. */
    @Synchronized
    fun ended(alarmId: Long) {
        counts.keys.removeAll { it.alarmId == alarmId }
    }
}
