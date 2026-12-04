package com.lumian.morningup.feature.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumian.morningup.core.alarm.ShakeSupport
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.AlarmBook
import com.lumian.morningup.core.model.MissionSetting
import com.lumian.morningup.core.model.MissionType
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.DayOfWeek
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 첫 알람 만들기 3단계(결정 191, 피그마 확정 `1 온보딩`: O4-1 → O4-3 → O4-4).
 * O4-2 배경은 11-27 피드백 16(결정 199)으로 빠졌어요. 배경은 새 알람 처음 값(시간대 하늘)이에요.
 */
enum class FirstRunStep {
    Time,
    Sound,
    Mission,
    ;

    /** 다음 단계. 마지막(미션)이면 null이고, 그때 '완료'가 알람을 저장해요. */
    val next: FirstRunStep? get() = entries.getOrNull(ordinal + 1)

    /** 이전 단계. 첫 단계(알람 시간)면 null이고, 그때 뒤로 가기는 앱을 나가요. */
    val previous: FirstRunStep? get() = entries.getOrNull(ordinal - 1)
}

/** 첫 실행이 어떻게 끝났는지. [Saved]면 홈에서 '알람을 저장했어요' 토스트를 띄워요. */
sealed interface FirstRunExit {
    data class Saved(val alarmId: Long) : FirstRunExit

    /** 건너뛰기. 알람을 만들지 않고 홈은 빈 상태예요. */
    data object Skipped : FirstRunExit
}

data class FirstRunUiState(
    val step: FirstRunStep = FirstRunStep.Time,
    val draft: Alarm = FirstRunViewModel.firstAlarm(),
    val shakeAvailable: Boolean = true,
    val saving: Boolean = false,
    val exit: FirstRunExit? = null,
    /** O4-4에서 카드를 하나라도 골랐는지. 처음에는 다섯 카드 모두 빈 원이에요(피그마 확정, ISS-083). */
    val missionPicked: Boolean = false,
) {
    /** 처음 고른 미션. null이면 미션 없이(처음 값, 11-16 결정). */
    val mission: MissionType? get() = draft.missionTypes.firstOrNull()

    /** 주 버튼을 누를 수 있는지. O4-4는 카드를 고르기 전까지 흐리고 못 눌러요('건너뛰기'는 미션 없이 끝냄). */
    val canGoNext: Boolean get() = !saving && (step != FirstRunStep.Mission || missionPicked)
}

/**
 * 첫 알람 만들기(O4-1, O4-3, O4-4) 상태. 단계마다 고른 값을 한 알람 초안에 모았다가 O4-4 '완료'에서 한 번 저장해요.
 * 중간에 앱을 닫으면 저장한 것이 없어서 다음 실행에 O4-1부터 다시 해요(기획 1절).
 */
@HiltViewModel
class FirstRunViewModel @Inject constructor(
    private val book: AlarmBook,
    shakeSupport: ShakeSupport,
) : ViewModel() {
    private val state = MutableStateFlow(FirstRunUiState(shakeAvailable = shakeSupport.available()))
    val uiState: StateFlow<FirstRunUiState> = state.asStateFlow()

    private fun edit(change: (Alarm) -> Alarm) = state.update { it.copy(draft = change(it.draft)) }

    fun setTime(hour: Int, minute: Int) = edit { it.copy(time = LocalTime.of(hour, minute)) }

    fun setSound(id: String) = edit { it.copy(soundId = id) }

    /**
     * 미션 카드를 눌렀어요(12-04 메모 3). 최대 [MissionSetting.MAX_MISSIONS]개, 고른 순서 = 미션 순서.
     * 고른 카드를 다시 누르면 풀리고 뒤 미션이 당겨져요. null은 '미션 없이'로, 고른 미션을 모두 풀어요.
     * 값은 모두 처음 값(결정 187)이고 설정 시트는 열지 않아요.
     */
    fun setMission(type: MissionType?) {
        if (type == MissionType.ShakeShake && !state.value.shakeAvailable) return
        state.update { current ->
            if (type == null) return@update current.copy(draft = current.draft.copy(missions = emptyList()), missionPicked = true)
            val missions = current.draft.missions
            val next = when {
                missions.any { it.type == type } -> missions.filterNot { it.type == type }
                missions.size >= MissionSetting.MAX_MISSIONS -> return@update current
                else -> missions + MissionSetting.default(type)
            }
            current.copy(draft = current.draft.copy(missions = next), missionPicked = next.isNotEmpty())
        }
    }

    /** 다음 단계로. 마지막 단계면 알람을 저장해요. [save]가 false(확인용 앱)면 저장하지 않고 끝내요. */
    fun next(save: Boolean = true) {
        val current = state.value
        if (!current.canGoNext || current.exit != null) return
        val following = current.step.next
        when {
            following != null -> state.update { it.copy(step = following) }
            save -> save()
            else -> state.update { it.copy(exit = FirstRunExit.Skipped) }
        }
    }

    /** 이전 단계로. 첫 단계면 false(부르는 쪽이 앱을 나가게 둬요). */
    fun back(): Boolean {
        val previous = state.value.step.previous ?: return false
        state.update { it.copy(step = previous) }
        return true
    }

    fun skip() = state.update { if (it.exit == null && !it.saving) it.copy(exit = FirstRunExit.Skipped) else it }

    /** 확인용 앱에서 한 바퀴를 마치고 처음부터 다시 볼 때. 저장한 알람은 건드리지 않아요. */
    fun restart() = state.update { FirstRunUiState(shakeAvailable = it.shakeAvailable) }

    private fun save() {
        state.update { it.copy(saving = true) }
        viewModelScope.launch {
            val saved = book.save(state.value.draft.copy(enabled = true))
            state.update { it.copy(saving = false, exit = FirstRunExit.Saved(saved.id)) }
        }
    }

    companion object {
        /**
         * 첫 알람 처음 값: 새 알람과 같고 반복만 매일(알라미와 같음, 기획 O4-1). 요일은 나중에 알람 편집에서 바꿔요.
         * 소리는 '랜덤' 대신 기본 알람음이에요(12-04 메모 1, 첫 실행 목록에는 '랜덤'이 없어요).
         */
        fun firstAlarm(): Alarm = EditViewModel.newAlarm().copy(
            repeatDays = DayOfWeek.entries.toSet(),
            soundId = Alarm.DEFAULT_SOUND_ID,
        )
    }
}
