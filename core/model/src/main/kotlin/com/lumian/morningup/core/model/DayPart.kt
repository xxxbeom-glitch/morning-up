package com.lumian.morningup.core.model

import java.time.LocalTime

/**
 * 하루를 아침과 밤으로 나눈 값. 앱 화면 테마와 홈 하늘은 [of]를 그대로 따라요(결정 279, 폰 다크 모드는 보지 않아요).
 * 울림 화면과 버튼 속이기 미리보기는 [forRing]으로 늘 아침(라이트)이에요.
 * 시각으로 나눠요: 4:00~17:59는 아침, 18:00~3:59는 밤. 새벽 4~5시 알람은 일어나는 시각이라 아침 하늘로 봐요.
 */
enum class DayPart {
    Morning,
    Night,
    ;

    companion object {
        private val MORNING_START: LocalTime = LocalTime.of(4, 0)
        private val NIGHT_START: LocalTime = LocalTime.of(18, 0)

        fun of(time: LocalTime): DayPart =
            if (time >= MORNING_START && time < NIGHT_START) Morning else Night

        /**
         * 울림 화면(D0, W1, W2)과 버튼 속이기 미리보기를 시각에 따라 바꿀지(TSK-463, 12-05 사용자 지시: 라이트로 고정).
         * 앱 화면과 홈 하늘에는 쓰지 않아요(결정 279). 수면 플레이어는 원래 다크라 상관없어요.
         */
        const val RING_FOLLOWS_CLOCK: Boolean = false

        /** 시각으로 나눈 값을 울림 화면용으로 바꿔요. [RING_FOLLOWS_CLOCK]이 꺼져 있으면 늘 아침(라이트)이에요. */
        fun forRing(clock: DayPart): DayPart = if (RING_FOLLOWS_CLOCK) clock else Morning
    }
}
