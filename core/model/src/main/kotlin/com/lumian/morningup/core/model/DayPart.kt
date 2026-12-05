package com.lumian.morningup.core.model

import java.time.LocalTime

/**
 * 울림 화면의 아침과 밤(design-system '알람 울림 (D)': 아침 하늘과 밤 p8 다크 모드).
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
         * 화면 테마(라이트, 다크)를 시각에 따라 바꿀지(TSK-463, 12-05 사용자 지시: 일단 라이트로 고정).
         * true로 돌리면 앱 테마, 울림 화면, 버튼 속이기 미리보기가 다시 시각을 따라요. 수면 플레이어는 원래 다크라 상관없어요.
         */
        const val FOLLOW_CLOCK: Boolean = false

        /** 시각으로 나눈 값을 화면 테마용으로 바꿔요. [FOLLOW_CLOCK]이 꺼져 있으면 늘 아침(라이트)이에요. */
        fun forTheme(clock: DayPart): DayPart = if (FOLLOW_CLOCK) clock else Morning

        /** [of]와 [forTheme]을 한 번에. */
        fun themeAt(time: LocalTime): DayPart = forTheme(of(time))
    }
}
