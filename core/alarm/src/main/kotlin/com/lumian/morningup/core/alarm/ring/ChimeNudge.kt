package com.lumian.morningup.core.alarm.ring

import com.lumian.morningup.core.model.engine.RingPhase
import com.lumian.morningup.core.model.engine.RingSession

/**
 * W2 '깨어 있나요?'와 W3 '정말 깼어요?' 알림음 규칙(결정 182, 185, 12-06 메모 14 M-14 A안). 둘 다 증기 사이렌을 그 알람의
 * 벨소리 볼륨으로, 대답할 1분 동안 10초마다 고르게 울려요(0, 10, 20, 30, 40, 50초, 모두 6번). 0초는 화면이 뜰 때
 * 상태 기계의 PlayChime이 내고, 나머지는 끝 시각에서 10초씩 거꾸로 잰 지점이라 통화로 멈췄다 다시 물어도 간격이 같아요.
 */
internal object ChimeNudge {
    /** 사이렌 사이 간격(사이렌 4초 + 쉼 6초). */
    const val EVERY_MILLIS = 10_000L

    /** 이만큼 안쪽으로 남은 지점은 지금 울린 것으로 봐요(핸들러가 조금 일찍 불려 같은 지점을 두 번 울리지 않게). */
    private const val SLACK_MILLIS = 1_000L

    /** 진단 기록 이름(`chime w2`, `chime w3`). 묻는 중이 아니면 null. */
    fun label(phase: RingPhase?): String? = when (phase) {
        RingPhase.WakeCheckAsking -> "w2"
        RingPhase.RecheckAsking -> "w3"
        else -> null
    }

    /**
     * 다음 사이렌까지 남은 시간. 지점은 끝 시각 10, 20, ... 초 전이고 끝 시각 자체는 빼요.
     * 묻는 중이 아니거나 멈춰 있거나 남은 지점이 없으면 null.
     */
    fun delayMillis(session: RingSession?, now: Long): Long? {
        if (session == null || label(session.phase) == null || session.pausedLeftMillis != null) return null
        val left = session.phaseEndsAt - now
        if (left <= EVERY_MILLIS) return null
        val nextLeft = ((left - SLACK_MILLIS - 1) / EVERY_MILLIS) * EVERY_MILLIS
        return (left - nextLeft).takeIf { nextLeft >= EVERY_MILLIS }
    }
}
