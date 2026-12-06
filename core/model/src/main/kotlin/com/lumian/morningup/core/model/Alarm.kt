package com.lumian.morningup.core.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/** 미션 종류. 4~5단계에서 화면이 붙어요. */
enum class MissionType { QuickMath, PopQuiz, DropWords, ShakeShake }

/**
 * 아무도 안 끌 때 다시 울리기. 처음 울림 뒤 [count]번 더 울려요. [count]가 null이면 끌 때까지.
 * 간격은 3, 5, 10, 15분 중 하나예요.
 */
data class RingAgain(val intervalMinutes: Int = 5, val count: Int? = 3) {
    init {
        require(intervalMinutes in ALLOWED_INTERVALS) { "간격은 $ALLOWED_INTERVALS 중 하나예요: $intervalMinutes" }
        require(count == null || count >= 0) { "횟수는 0 이상이에요: $count" }
    }

    companion object {
        // 1분은 결정 82로 새로 넣었고, 15분은 예전에 저장한 알람이 읽히도록 남겨요.
        val ALLOWED_INTERVALS = setOf(1, 3, 5, 10, 15)
    }
}

/**
 * 미루기(결정 195). 울림 화면에서 직접 눌러 [minutes]분 뒤로 미뤄요. 한 번 울림 동안 [count]번까지예요.
 * 처음 값은 꺼짐, 5분, 3번이에요(`docs/plan-11-snooze.md`). 자동 '다시 울림'과 따로 세요.
 */
data class Snooze(
    val enabled: Boolean = false,
    val minutes: Int = DEFAULT_MINUTES,
    val count: Int = DEFAULT_COUNT,
) {
    /** 고를 수 없는 값은 처음 값으로, 횟수는 1 이상으로 맞춰요. */
    fun normalized(): Snooze = copy(
        minutes = minutes.takeIf { it in MINUTES } ?: DEFAULT_MINUTES,
        count = count.coerceAtLeast(MIN_COUNT),
    )

    companion object {
        /** 미루기 '간격' 카운터 맨 아래 값. 그 아래는 '안 함'(꺼짐)이에요(결정 215, 217). */
        const val MIN_MINUTES = 1

        /** 미루기 '간격' 카운터 맨 위 값(결정 215, 1~30분). */
        const val MAX_MINUTES = 30

        /** 미루기 '간격' 1~30분, 1분 단위(결정 215. 결정 204의 1, 3, 5, 10분을 바꿈). 옛 값도 모두 들어 있어요. */
        val MINUTES = (MIN_MINUTES..MAX_MINUTES).toList()
        const val DEFAULT_MINUTES = 5
        const val DEFAULT_COUNT = 3
        const val MIN_COUNT = 1
    }
}

/**
 * 다시 잠들기 방지(W2, W3)를 이 알람에 쓸지와 그 값(결정 180, 알람마다). 알람 편집 S4 시트 두 줄에서 정해요(결정 269, 270).
 * - [enabled]: 켬, 끔. 시트 '간격'의 '안 함'이 끔이에요.
 * - [askAfterMinutes]: '간격' 1, 3, 5, 10분(결정 269). 미션을 끝낸 뒤 W2까지, 그리고 물을 때마다 다음 W3까지 기다려요.
 * - [answerSeconds]: W2 대답할 시간. 결정 183부터 1분 고정이라 [normalized]가 늘 1분으로 맞춰요.
 * - [recheckEnabled], [recheckCount]: '횟수'([askCount], 모두 묻는 번 수 1~5번, 결정 270)를 담는 칸이에요.
 *   1번이면 W2만(끔), n번이면 W2 뒤 W3를 n-1번 물어요. 옛 실험실 좀비모드 스위치와는 상관없어요(12-06 TSK-487).
 * - [recheckWaitMinutes]: W3까지 기다리는 시간. 결정 270부터 [askAfterMinutes]와 같아서 [normalized]가 맞춰요.
 * 새 알람은 끔, 켜면 1분, 2번(W2 + W3 한 번)이에요. 옛 값은 DB v11 → v12에서 옮겨요(Migration11To12).
 */
data class WakeCheck(
    val enabled: Boolean = false,
    val askAfterMinutes: Int = WakeCheckSettings.DEFAULT_ASK_MINUTES,
    val answerSeconds: Int = WakeCheckSettings.DEFAULT_ANSWER_SECONDS,
    val recheckEnabled: Boolean = true,
    val recheckWaitMinutes: Int = WakeCheckSettings.DEFAULT_RECHECK_WAIT_MINUTES,
    val recheckCount: Int = WakeCheckSettings.DEFAULT_RECHECK_COUNT,
) {
    /** '횟수': 깼는지 모두 몇 번 묻는지(W2 한 번 + W3 [recheckCount]번), 1~5번(결정 270). */
    val askCount: Int
        get() = (if (recheckEnabled) recheckCount + 1 else 1)
            .coerceIn(WakeCheckSettings.MIN_ASK_COUNT, WakeCheckSettings.MAX_ASK_COUNT)

    /** '횟수'를 [count]번(1~5)으로 바꿔요. 1번이면 W3를 묻지 않아요. */
    fun withAskCount(count: Int): WakeCheck {
        val total = count.coerceIn(WakeCheckSettings.MIN_ASK_COUNT, WakeCheckSettings.MAX_ASK_COUNT)
        return copy(
            recheckEnabled = total > 1,
            recheckCount = (total - 1).coerceAtLeast(WakeCheckSettings.MIN_RECHECK_COUNT),
        )
    }

    /** 고를 수 없는 값(옛 저장값)은 가까운 값으로, 고정값(결정 183)은 고정값으로, W3까지 기다림은 간격으로 맞춰요. */
    fun normalized(): WakeCheck {
        val ask = WakeCheckSettings.nearestAskMinutes(askAfterMinutes)
        return copy(
            askAfterMinutes = ask,
            answerSeconds = WakeCheckSettings.FIXED_ANSWER_SECONDS,
            recheckWaitMinutes = ask,
            recheckCount = recheckCount.coerceIn(
                WakeCheckSettings.MIN_RECHECK_COUNT,
                WakeCheckSettings.MAX_ASK_COUNT - 1,
            ),
        )
    }

    companion object {
        /** 옛 전체 설정 값을 알람에 옮길 때 써요(결정 180). 켜고 끄기([enabled])는 알람 것 그대로예요. */
        fun valuesOf(settings: WakeCheckSettings, enabled: Boolean) = WakeCheck(
            enabled = enabled,
            askAfterMinutes = settings.askAfterMinutes,
            answerSeconds = settings.answerSeconds,
            recheckEnabled = settings.recheckEnabled,
            recheckWaitMinutes = settings.recheckWaitMinutes,
            recheckCount = settings.recheckCount,
        ).normalized()
    }
}

/**
 * 알람 하나. [repeatDays]가 비어 있으면 한 번 알람이에요.
 * [skipHolidays], [skipOnceDate]는 반복 알람에만 적용해요.
 */
data class Alarm(
    val id: Long = 0,
    val time: LocalTime,
    val repeatDays: Set<DayOfWeek> = emptySet(),
    val skipHolidays: Boolean = false,
    val enabled: Boolean = true,
    /** 고른 순서대로의 미션과 설정. 비어 있으면 미션 없는 알람(4-1)이에요. */
    val missions: List<MissionSetting> = emptyList(),
    val ringAgain: RingAgain = RingAgain(),
    /** 미루기(결정 195). 처음 꺼짐이에요. */
    val snooze: Snooze = Snooze(),
    val wakeCheck: WakeCheck = WakeCheck(),
    /** Crazy Mode 캐치미, 좀비모드(결정 265, 알람마다). 처음 모두 '안 함'(결정 261). */
    val crazy: CrazyMode = CrazyMode(),
    val powerOffGuard: Boolean = false,
    /** 새 알람은 기본 알람음(기본벨 '봄')으로 시작해요(TSK-453, 피그마 S5에 '랜덤'이 없어요). */
    val soundId: String = DEFAULT_SOUND_ID,
    val volumePercent: Int = 100,
    val vibrate: Boolean = true,
    val vibrationPattern: VibrationPattern = VibrationPattern.Basic,
    val gentleWake: Boolean = false,
    /** S7 부드럽게 깨우기: 이 초 동안 작은 소리에서 정한 볼륨까지 올려요. */
    val gentleSeconds: Int = DEFAULT_GENTLE_SECONDS,
    val background: String? = null,
    /** '이번만 쉬기'로 건너뛸 날짜. 그날 한 번만 쉬어요. */
    val skipOnceDate: LocalDate? = null,
    /** 마지막으로 예약한 울릴 시각(epoch 밀리초). 꺼져 있던 동안 놓친 알람을 찾는 데 써요. */
    val nextTriggerAt: Long? = null,
) {
    val isRepeating: Boolean get() = repeatDays.isNotEmpty()

    val missionTypes: List<MissionType> get() = missions.map { it.type }

    companion object {
        /** 기본 알람음: 기본벨 첫 곡 '봄'(TSK-453). 모르는 id도 이 소리로 울려요. */
        const val DEFAULT_SOUND_ID = "bell_1"

        /**
         * 옛 '랜덤'(11-19 ~ 12-04). TSK-453에서 S5 목록에서 빠졌고, 저장돼 있던 값은 DB v9에서 [DEFAULT_SOUND_ID]로 옮겨요.
         * 옛 DB 옮기기(v3 → v4)가 쓰던 값이라 남겨 둬요.
         */
        const val RANDOM_SOUND_ID = "random"

        /**
         * 진동만(알람음 없음). 11-19부터 S5에서 '사용 안 함'을 빼서 사용자가 고를 수 없어요.
         * 저장돼 있던 알람은 DB v4에서 랜덤으로 바꿨고, 설정 '테스트'의 시험 알람 F만 써요.
         */
        const val SILENT_SOUND_ID = "silent"

        /** 편집 화면 '알람 화면 배경' 토글을 끈 상태. null은 기본 '시간대 하늘'이에요. */
        const val BACKGROUND_PLAIN = "plain"

        const val DEFAULT_GENTLE_SECONDS = 30

        /** S6 볼륨 시트 '볼륨 천천히 올리기' 길이(10초, 15초, 20초, 결정 98). 예전에 고른 다른 값도 울림에는 그대로 써요. */
        val GENTLE_SECONDS = listOf(10, 15, 20)
    }
}
