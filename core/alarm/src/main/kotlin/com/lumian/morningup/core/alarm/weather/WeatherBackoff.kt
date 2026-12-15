package com.lumian.morningup.core.alarm.weather

/**
 * 날씨 받기에 실패하면 다음 시도까지 점점 길게 쉬어요(TSK-518, `docs/qa/battery-weak-signal-1215.md` 중간 1).
 * 약한 신호에서 홈을 열 때마다 다시 받으러 가 통신칩이 오래 깨어 있던 것을 막아요.
 * 실패 1번 5분, 2번 15분, 3번부터 30분. 성공하면 처음으로 돌아가요. 메모리에만 둬요(앱을 다시 켜면 처음부터).
 * 안드로이드와 상관없는 순수 로직이라 단위 시험으로 확인해요. 여러 스레드에서 불러도 되게 잠가요.
 */
class WeatherBackoff {
    private var failures = 0
    private var lastFailAt = 0L

    /** 지금([now], ms) 다시 받으러 가도 되는지. */
    @Synchronized
    fun canTry(now: Long): Boolean = failures == 0 || now - lastFailAt >= waitAfter(failures)

    @Synchronized
    fun onFailure(now: Long) {
        failures++
        lastFailAt = now
    }

    @Synchronized
    fun onSuccess() {
        failures = 0
        lastFailAt = 0L
    }

    companion object {
        private val WAITS = longArrayOf(5 * 60_000L, 15 * 60_000L, 30 * 60_000L)

        /** 실패 [failures]번 뒤 쉬는 시간(ms). 0번이면 0. */
        fun waitAfter(failures: Int): Long = if (failures <= 0) 0L else WAITS[minOf(failures, WAITS.size) - 1]
    }
}
