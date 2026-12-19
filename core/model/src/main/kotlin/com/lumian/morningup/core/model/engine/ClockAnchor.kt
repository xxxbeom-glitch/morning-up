package com.lumian.morningup.core.model.engine

import kotlin.math.abs
import kotlinx.serialization.Serializable

/**
 * 폰 시계가 바뀌었는지 알아보는 기준점(ISS-238). [offsetMillis]는 폰 시계에서 '켜진 뒤 흐른 시간'을 뺀 값이라,
 * 사용자나 통신사가 시계를 바꾼 만큼만 달라져요. 폰을 다시 켜면 흐른 시간이 0부터라 [bootCount]가 같을 때만 견줘요.
 */
@Serializable
data class ClockAnchor(val offsetMillis: Long, val bootCount: Int) {
    /** [now]가 되기까지 폰 시계가 옮겨진 만큼(밀리초). 잴 수 없거나 1초 안쪽이면 0이에요. */
    fun movedTo(now: ClockAnchor): Long {
        if (bootCount != now.bootCount) return 0L
        val moved = now.offsetMillis - offsetMillis
        return if (abs(moved) > TOLERANCE_MILLIS) moved else 0L
    }

    private companion object {
        /** 재는 사이의 틈과 자동 시간 맞춤의 작은 차이. 쌓여서 1초를 넘으면 그때 옮겨요. */
        const val TOLERANCE_MILLIS = 1_000L
    }
}

/**
 * 시계를 [moved]만큼 옮겼어도 실제로 남은 시간이 그대로이게, 단계가 끝나는 시각을 같은 만큼 옮겨요.
 * 멈춰 둔 앞 알람도 함께 옮겨요(0은 '바로 이어 묻기' 표시라 그대로 둬요).
 * [RingSession.firedAt]은 이번 울림을 구분하는 값이라 바꾸지 않아요.
 */
fun RingSession.shiftedBy(moved: Long): RingSession =
    if (moved == 0L) {
        this
    } else {
        copy(
            phaseEndsAt = if (phaseEndsAt > 0L) phaseEndsAt + moved else phaseEndsAt,
            suspended = suspended?.shiftedBy(moved),
        )
    }

/** 세션 맨 위에만 기준점을 적어요. 멈춰 둔 앞 알람은 맨 위 기준점을 함께 써요. */
fun RingSession.anchoredTo(anchor: ClockAnchor?): RingSession =
    copy(clock = anchor, suspended = suspended?.anchoredTo(null))
