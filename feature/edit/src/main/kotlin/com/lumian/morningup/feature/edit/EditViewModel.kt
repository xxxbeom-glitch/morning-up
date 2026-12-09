package com.lumian.morningup.feature.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumian.morningup.core.alarm.MinuteTicker
import com.lumian.morningup.core.alarm.NowProvider
import com.lumian.morningup.core.alarm.ShakeSupport
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.AlarmBook
import com.lumian.morningup.core.model.CrazyMode
import com.lumian.morningup.core.model.LabSettings
import com.lumian.morningup.core.model.TrickSpeed
import com.lumian.morningup.core.model.MissionSetting
import com.lumian.morningup.core.model.MissionType
import com.lumian.morningup.core.model.PermissionChecker
import com.lumian.morningup.core.model.RingAgain
import com.lumian.morningup.core.model.Snooze
import com.lumian.morningup.core.model.Ringtones
import com.lumian.morningup.core.model.SaveWarning
import com.lumian.morningup.core.model.VibrationPattern
import com.lumian.morningup.core.model.WakeCheck
import com.lumian.morningup.core.model.WakeCheckGate
import com.lumian.morningup.core.model.WakeCheckSettings
import com.lumian.morningup.core.model.WakeCheckSettingsStore
import com.lumian.morningup.core.model.engine.HolidayCalendar
import com.lumian.morningup.core.model.engine.NextAlarm
import com.lumian.morningup.core.model.engine.TimeUntil
import com.lumian.morningup.core.model.mission.QuizCategory
import com.lumian.morningup.core.model.saveWarning
import com.lumian.morningup.core.ui.AlarmBackgrounds
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

/** 알람 편집 화면 경로. [alarmId]가 [NEW_ALARM]이면 새 알람이에요. */
@Serializable
data class EditRoute(val alarmId: Long = NEW_ALARM) {
    companion object {
        const val NEW_ALARM = 0L
    }
}

/** 편집 화면을 닫는 이유. */
sealed interface EditExit {
    data object Discarded : EditExit

    /**
     * [restReleased]면 쉬는 알람의 시각, 요일, 공휴일 쉬기를 바꿔 '이번만 쉬기'를 풀었어요(결정 159).
     * [fix]가 있으면 저장 경고 창에서 '설정 열기', '권한 켜기'를 눌렀어요. 앱이 그 경고를 고칠 곳을 열어요.
     */
    data class Saved(
        val alarmId: Long,
        val checksStopped: Boolean = false,
        val restReleased: Boolean = false,
        val fix: SaveWarning? = null,
    ) : EditExit
}

data class EditUiState(
    val loading: Boolean = true,
    val isNew: Boolean = true,
    val draft: Alarm = EditViewModel.newAlarm(),
    /** 처음 연 때와 달라졌으면 true. 뒤로가기에서 S0-1을 띄워요. */
    val changed: Boolean = false,
    /** 저장하면 몇 시간 몇 분 뒤에 울리는지(안내 글). */
    val until: TimeUntil? = null,
    /** S0-1 저장 안 하고 나가기 확인 중. */
    val confirmExit: Boolean = false,
    val saving: Boolean = false,
    /** 화면을 닫아야 하면 값이 생겨요. */
    val exit: EditExit? = null,
    /** 열려 있는 하위 페이지(S1-2 미션 고르기, S4 다시 잠들기 방지). */
    val detail: EditDetail? = null,
    /** 열려 있는 미션 설정 시트(S1-3~S1-7). */
    val missionSheet: MissionSheet? = null,
    /** 흔들기 센서가 있어야 Shake Shake를 고를 수 있어요. */
    val shakeAvailable: Boolean = true,
    /** 지금 울리는 알람이라 저장을 막았어요(결정 165). 토스트가 떠요. */
    val ringingBlocked: Boolean = false,
    /** 저장 전에 띄운 경고 창 S0-2, S0-3(TSK-177 답 1, 2). 두 버튼 모두 저장해요. */
    val saveWarning: SaveWarning? = null,
    /**
     * 편집 중인 Crazy Mode 값: 캐치미 [LabSettings.trickEnabled], 좀비모드 [LabSettings.recheckEnabled]는 이 알람 값
     * ([Alarm.crazy], 결정 265)이고, 미션 포기 사용하기 `!`[LabSettings.escapeHidden]는 앱 전체 값이에요(D88).
     * '저장'을 누를 때 함께 저장해요.
     */
    val lab: LabSettings = LabSettings(),
    /** 열려 있는 캐치미, 지연 해제 시트의 임시 값(TSK-501). 닫혀 있으면 null이에요. */
    val crazySheet: CrazySheetDraft? = null,
) {
    /** 좀비모드(옛 '한 번 더 확인', 결정 184, 188)가 켜져 있는지. */
    val labRecheck: Boolean get() = lab.recheckEnabled

    /** 미션이 없으면 '미션 선택' 토글 꺼짐, 값 '없음', '미리 해보기' 숨김, '전원 종료 방지' 비활성(dev-readiness 4-1). */
    val hasMissions: Boolean get() = draft.missions.isNotEmpty()

    /** 칸 4개를 다 채웠으면 더 고를 수 없어요. */
    val missionsFull: Boolean get() = draft.missions.size >= MissionSetting.MAX_MISSIONS

    /** 고른 미션 순서 그대로 위, 안 고른 미션은 원래 순서로 아래(S1-2). */
    val missionOrder: List<MissionType>
        get() = draft.missionTypes + MISSION_LIST_ORDER.filter { it !in draft.missionTypes }

    /** 이 미션 카드를 누를 수 있는지. 고른 카드는 늘 눌러요. */
    fun canOpen(type: MissionType): Boolean = when {
        type in draft.missionTypes -> true
        type == MissionType.ShakeShake && !shakeAvailable -> false
        else -> !missionsFull
    }

    companion object {
        /** S1-2 카드 원래 순서. */
        val MISSION_LIST_ORDER =
            listOf(MissionType.DropWords, MissionType.PopQuiz, MissionType.QuickMath, MissionType.ShakeShake)
    }
}

/** 캐치미(S1-9A), 지연 해제(S1-8A) 시트 중 어느 것인지. */
enum class CrazySheetKind { CatchMe, Zombie }

/**
 * 캐치미, 지연 해제 시트 안 임시 값(TSK-501, 12-09 사용자 결정 "미션처럼 맞춰"). +, - 는 이 값만 바꾸고,
 * '선택 완료'를 눌러야 편집 중인 알람에 들어가요. X, 밖 누르기, 뒤로 가기로 닫으면 버려요.
 */
data class CrazySheetDraft(
    val kind: CrazySheetKind,
    val releaseDelaySeconds: Int,
    val trickEnabled: Boolean,
    val trickSpeed: TrickSpeed,
) {
    /** '안 함'이면 0, 켜져 있으면 레벨 1~10. */
    val catchMeLevel: Int get() = if (trickEnabled) catchMeLevel(trickSpeed) else 0

    companion object {
        /** 지금 편집 중인 알람 값으로 시트를 열어요. */
        fun of(kind: CrazySheetKind, draft: Alarm, lab: LabSettings) = CrazySheetDraft(
            kind = kind,
            releaseDelaySeconds = draft.crazy.normalized().releaseDelaySeconds,
            trickEnabled = lab.trickEnabled,
            trickSpeed = lab.trickSpeed,
        )
    }
}

/** 미션 설정 시트 하나. [selected]면 이미 고른 미션이라 값이 바로 저장되고 버튼이 '선택 해제'예요. */
data class MissionSheet(val setting: MissionSetting, val selected: Boolean) {
    private val range get() = MissionSetting.rangeOf(setting.type)
    val canLevelDown: Boolean get() = setting.level > range.levels.first
    val canLevelUp: Boolean get() = setting.level < range.levels.last
    val canSpeedDown: Boolean get() = setting.speed > MissionSetting.SPEEDS.first
    val canSpeedUp: Boolean get() = setting.speed < MissionSetting.SPEEDS.last
    val canCountDown: Boolean get() = setting.count > range.counts.first
    val canCountUp: Boolean get() = setting.count < range.counts.last
}

/** 알람 편집 S0과 S0-1. 하위 페이지와 미션 시트도 같은 상태라 화면 하나에 뷰모델 하나로 둬요(ADR 0005). */
@Suppress("TooManyFunctions")
@HiltViewModel
class EditViewModel @Inject constructor(
    private val book: AlarmBook,
    private val now: NowProvider,
    private val holidays: HolidayCalendar,
    ticker: MinuteTicker,
    savedStateHandle: SavedStateHandle,
    shakeSupport: ShakeSupport,
    private val checks: WakeCheckGate? = null,
    private val permissions: PermissionChecker? = null,
    labSettings: WakeCheckSettingsStore? = null,
) : ViewModel() {
    private data class Editor(
        val loading: Boolean = true,
        val original: Alarm = newAlarm(),
        val draft: Alarm = newAlarm(),
        val confirmExit: Boolean = false,
        val saving: Boolean = false,
        val exit: EditExit? = null,
        val detail: EditDetail? = null,
        val sheet: MissionSheet? = null,
        /** 고른 미션의 값을 기억해 둬요. 빼거나 해제한 뒤 다시 열면 그 값으로 열려요(이 편집 화면 안에서만). */
        val remembered: Map<MissionType, MissionSetting> = emptyMap(),
        /** 배경 토글을 다시 켤 때 되살릴 배경(null은 시간대 하늘). */
        val lastBackground: String? = null,
        val ringingBlocked: Boolean = false,
        val saveWarning: SaveWarning? = null,
        /** Crazy Mode 값. 캐치미, 좀비모드는 알람에, 미션 포기는 전체 설정에 저장해요(결정 265, D88). */
        val lab: LabSettings = LabSettings(),
        val labOriginal: LabSettings = LabSettings(),
        /** 열려 있는 캐치미, 지연 해제 시트의 임시 값(TSK-501). */
        val crazySheet: CrazySheetDraft? = null,
    ) {
        /** 불러오는 중, 저장 중, 닫는 중이거나 경고 창이 떠 있으면 저장을 다시 받지 않아요. */
        val busy: Boolean get() = loading || saving || exit != null || saveWarning != null
    }

    private val shakeAvailable = shakeSupport.available()

    private val alarmId: Long = savedStateHandle.get<Long>(ALARM_ID_KEY) ?: EditRoute.NEW_ALARM
    private val editor = MutableStateFlow(Editor())
    private val clock = merge(flowOf(Unit), ticker.ticks()).map { now.now() }

    private val labStore = labSettings

    val uiState: StateFlow<EditUiState> = combine(editor, clock) { e, at ->
        EditUiState(
            loading = e.loading,
            isNew = e.original.id == EditRoute.NEW_ALARM,
            draft = e.draft,
            changed = e.draft != e.original || e.lab != e.labOriginal,
            // 결정 159: 시각, 요일을 안 바꾼 동안은 쉬기를 넣고, 바꾸면 쉬기를 뺀 새 울림으로 세요.
            until = NextAlarm.ringTimeIfSaved(toSave(e.original, e.draft), at, holidays)
                ?.let { TimeUntil.between(at, it) },
            confirmExit = e.confirmExit,
            saving = e.saving,
            exit = e.exit,
            detail = e.detail,
            missionSheet = e.sheet,
            shakeAvailable = shakeAvailable,
            ringingBlocked = e.ringingBlocked,
            saveWarning = e.saveWarning,
            lab = e.lab,
            crazySheet = e.crazySheet,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), EditUiState())

    init {
        viewModelScope.launch {
            val loaded = alarmId.takeIf { it != EditRoute.NEW_ALARM }?.let { book.get(it) }
                ?: newAlarm(startTimeAt(now.now().toLocalTime()))
            // 결정 265: 캐치미, 좀비모드는 이 알람 값이에요. 새 알람은 모두 '안 함'(결정 261, FB-02).
            val lab = (labStore?.settings?.value?.lab ?: LabSettings()).withCrazy(loaded.crazy)
            editor.update {
                it.copy(
                    loading = false,
                    original = loaded,
                    draft = loaded,
                    lastBackground = loaded.background.takeUnless { b -> b == Alarm.BACKGROUND_PLAIN },
                    lab = lab,
                    labOriginal = lab,
                )
            }
        }
    }

    private fun edit(change: (Alarm) -> Alarm) = editor.update { it.copy(draft = change(it.draft)) }

    fun setTime(hour: Int, minute: Int) = edit { it.copy(time = LocalTime.of(hour, minute)) }

    fun toggleDay(day: DayOfWeek) = edit {
        it.copy(repeatDays = if (day in it.repeatDays) it.repeatDays - day else it.repeatDays + day)
    }

    fun setSkipHolidays(on: Boolean) = edit { it.copy(skipHolidays = on) }

    /** 끄면 고른 미션을 비워요. 켜면 미션 고르기(S1-2)를 열어요(골라야 켜져요). */
    fun setMissionsEnabled(on: Boolean) {
        if (on) {
            editor.update { it.copy(detail = EditDetail.Mission) }
        } else {
            edit { it.copy(missions = emptyList()) }
        }
    }

    /** S1-2 카드나 체크 원을 눌러 그 미션 설정 시트를 열어요. 고를 수 없는 카드면 아무 일 없어요. */
    fun openMissionSheet(type: MissionType) = editor.update { e ->
        val selected = e.draft.missions.firstOrNull { it.type == type }
        val full = e.draft.missions.size >= MissionSetting.MAX_MISSIONS
        when {
            selected != null -> e.copy(sheet = MissionSheet(selected.normalized(), selected = true))
            full || (type == MissionType.ShakeShake && !shakeAvailable) -> e
            else -> e.copy(sheet = MissionSheet(e.remembered[type] ?: MissionSetting.default(type), selected = false))
        }
    }

    /** 시트 난이도 < >. */
    fun stepMissionLevel(delta: Int) = changeSheet { it.copy(level = it.level + delta) }

    /** 시트 속도 < >(Drop Words). */
    fun stepMissionSpeed(delta: Int) = changeSheet { it.copy(speed = it.speed + delta) }

    /** 시트 개수 − +. 한 번에 [MissionSetting.Range.countStep]씩(11-19 사용자 결정으로 모든 미션 1씩). */
    fun stepMissionCount(delta: Int) = changeSheet {
        it.copy(count = it.count + delta * MissionSetting.rangeOf(it.type).countStep)
    }

    /** 시트 '분야' 칩(Pop Quiz, TSK-284). null은 '전체' 칩. 마지막 하나는 빠지지 않아요(화면이 토스트를 띄워요). */
    fun toggleQuizCategory(category: QuizCategory?) = changeSheet {
        it.copy(quizCategories = MissionSetting.toggleQuizCategory(it.quizCategories, category) ?: it.quizCategories)
    }

    /** 범위 밖은 끝 값으로 맞춰요. 고른 미션이면 값이 바로 저장돼요. */
    private fun changeSheet(change: (MissionSetting) -> MissionSetting) = editor.update { e ->
        val sheet = e.sheet ?: return@update e
        val next = change(sheet.setting).normalized()
        val draft = if (sheet.selected) {
            e.draft.copy(missions = e.draft.missions.map { m -> if (m.type == next.type) next else m })
        } else {
            e.draft
        }
        // 안 고른 미션은 '선택 완료'를 눌러야 반영돼요. 그냥 닫으면 바꾼 값은 버려요(11-18 사용자 지시).
        val remembered = if (sheet.selected) e.remembered + (next.type to next) else e.remembered
        e.copy(sheet = sheet.copy(setting = next), draft = draft, remembered = remembered)
    }

    /** '선택 완료'. 고른 순서대로 뒤에 붙여요(최대 [MissionSetting.MAX_MISSIONS]개). */
    fun confirmMissionSheet() = editor.update { e ->
        val sheet = e.sheet ?: return@update e
        val canAdd = !sheet.selected &&
            e.draft.missions.none { it.type == sheet.setting.type } &&
            e.draft.missions.size < MissionSetting.MAX_MISSIONS
        val draft = if (canAdd) e.draft.copy(missions = e.draft.missions + sheet.setting) else e.draft
        e.copy(sheet = null, draft = draft)
    }

    /** '선택 해제'. 목록에서 빼고 시트를 닫아요(값은 기억해 둬요). */
    fun deselectMission() = editor.update { e ->
        val sheet = e.sheet ?: return@update e
        e.copy(
            sheet = null,
            draft = e.draft.copy(missions = e.draft.missions.filterNot { it.type == sheet.setting.type }),
        )
    }

    fun closeMissionSheet() = editor.update { it.copy(sheet = null) }

    /** 미션 칸 오른쪽 위 X(결정 87). 확인 창 없이 바로 빼요(값은 기억해 둬요). */
    fun removeMission(type: MissionType) = edit { it.copy(missions = it.missions.filterNot { m -> m.type == type }) }

    fun setRingAgain(on: Boolean) = edit {
        val count = if (on) countWhenOn(it.ringAgain.count) else 0
        it.copy(ringAgain = RingAgain(it.ringAgain.intervalMinutes, count))
    }

    fun setWakeCheck(on: Boolean) = edit { it.copy(wakeCheck = it.wakeCheck.copy(enabled = on)) }

    // S4 시트(결정 180). 값을 고르면 다시 잠들기 방지도 켜요(꺼진 줄의 글자를 눌러 시트를 연 경우).
    fun setWakeCheckAsk(minutes: Int) {
        if (minutes in WakeCheckSettings.ASK_MINUTES) editCheck { it.copy(askAfterMinutes = minutes) }
    }

    /**
     * S4 '간격' 카운터(결정 269): 안 함 ↔ 1 ↔ 3 ↔ 5 ↔ 10분. 1분에서 - 는 끄고, '안 함'에서 + 는 1분으로 켜요.
     * 켜면 '횟수'는 이 알람에 저장된 값 그대로예요(FB-05 미루기 시트와 같은 규칙).
     */
    fun stepWakeCheckAsk(delta: Int) = edit {
        val check = it.wakeCheck
        val (on, minutes) = stepAskMinutes(check.enabled, check.normalized().askAfterMinutes, delta)
        it.copy(wakeCheck = check.copy(enabled = on, askAfterMinutes = minutes))
    }

    /** S4 '횟수' 카운터(결정 270): 깼는지 모두 묻는 번 수 1~5번. 간격이 '안 함'이면 흐려서 바꾸지 않아요. */
    fun stepRecheckCount(delta: Int) = edit {
        val check = it.wakeCheck
        if (!check.enabled) return@edit it
        it.copy(wakeCheck = check.withAskCount(check.askCount + delta))
    }

    /** 캐치미, 지연 해제 시트를 열어요. 시트 안 임시 값은 지금 편집 중인 값에서 시작해요(TSK-501). */
    fun openCrazySheet(kind: CrazySheetKind) = editor.update { e ->
        e.copy(crazySheet = CrazySheetDraft.of(kind, e.draft, e.lab))
    }

    /**
     * 시트 '선택 완료'(TSK-501): 그 시트의 임시 값만 편집 중인 알람에 넣고 닫아요. 알람 '저장' 때 함께 저장돼요.
     */
    fun confirmCrazySheet() = editor.update { e ->
        val sheet = e.crazySheet ?: return@update e
        when (sheet.kind) {
            CrazySheetKind.Zombie -> e.copy(
                crazySheet = null,
                draft = e.draft.copy(crazy = e.draft.crazy.copy(releaseDelaySeconds = sheet.releaseDelaySeconds)),
            )
            CrazySheetKind.CatchMe -> e.copy(
                crazySheet = null,
                lab = e.lab.copy(trickEnabled = sheet.trickEnabled, trickSpeed = sheet.trickSpeed),
            )
        }
    }

    /** X, 밖 누르기, 뒤로 가기로 닫으면 시트 안에서 바꾼 값을 버려요(미션 시트와 같음, TSK-501). */
    fun closeCrazySheet() = editor.update { it.copy(crazySheet = null) }

    /** 열린 시트의 임시 값을 바꿔요. 시트가 없으면(열기 전) 지금 값에서 시작해요. */
    private fun changeCrazySheet(kind: CrazySheetKind, change: (CrazySheetDraft) -> CrazySheetDraft) =
        editor.update { e -> e.copy(crazySheet = change(e.crazySheet ?: CrazySheetDraft.of(kind, e.draft, e.lab))) }

    /**
     * 지연 해제 시트 '지연 시간' 카운터(FB-07, 결정 262~264): '안 함' ↔ 5~30초, 5초씩. '안 함'에서 + 면 5초로 켜지고,
     * 5초에서 - 면 '안 함'이에요. 시트 안 임시 값만 바꾸고, '선택 완료' 때 알람(`crazy.releaseDelaySeconds`)에 들어가요.
     */
    fun stepReleaseDelay(delta: Int) = changeCrazySheet(CrazySheetKind.Zombie) { d ->
        val next = (d.releaseDelaySeconds + delta * CrazyMode.RELEASE_DELAY_STEP).coerceIn(0, CrazyMode.RELEASE_DELAY_MAX)
        d.copy(releaseDelaySeconds = CrazyMode.normalizeReleaseDelay(next))
    }

    /** Crazy Mode '캐치미' 토글(결정 213, D88). 켜면 저장된 빠르기 그대로예요. */
    fun setCatchMe(on: Boolean) = editor.update { it.copy(lab = it.lab.copy(trickEnabled = on)) }

    /**
     * S1-9A 캐치미 시트 '레벨' 카운터(TSK-450 V7): '안 함' ↔ 레벨 1~10. 레벨 1 = 140ms, 한 단계마다 10ms 빨라져요.
     * 레벨 1에서 - 면 '안 함'(캐치미 꺼짐), '안 함'에서 + 면 레벨 1로 켜져요. 시트 안 임시 값만 바꿔요(TSK-501).
     */
    fun stepCatchMe(delta: Int) = changeCrazySheet(CrazySheetKind.CatchMe) { d ->
        val next = (d.catchMeLevel + delta).coerceIn(0, MAX_CATCH_ME_LEVEL)
        if (next == 0) d.copy(trickEnabled = false) else d.copy(trickEnabled = true, trickSpeed = catchMeSpeed(next))
    }

    /** 기상 미션 카드 '미션 포기 사용하기' 토글(결정 213). 화면 켜짐이 [LabSettings.escapeHidden] 꺼짐이에요(결정 188). */
    fun setEscapeUsed(on: Boolean) = editor.update { it.copy(lab = it.lab.copy(escapeHidden = !on)) }

    private fun editCheck(transform: (WakeCheck) -> WakeCheck) =
        edit { it.copy(wakeCheck = transform(it.wakeCheck).copy(enabled = true)) }

    /** 미루기 켜고 끄기(결정 195). 처음 켜면 5분, 3번이에요. */
    fun setSnooze(on: Boolean) = edit { it.copy(snooze = it.snooze.copy(enabled = on)) }

    /** 미루기 시트 '간격'. 값을 고르면 미루기도 켜요. */
    fun setSnoozeMinutes(minutes: Int) {
        if (minutes in Snooze.MINUTES) editSnooze { it.copy(minutes = minutes) }
    }

    /** 미루기 시트 '간격' 카운터(결정 215, 217): '안 함', 1~30분. 1분에서 - 는 끄고, '안 함'에서 + 는 1분으로 켜요. */
    fun stepSnoozeMinutes(delta: Int) = edit {
        val snooze = it.snooze
        val (on, minutes) = stepOffMinutes(
            snooze.enabled, snooze.normalized().minutes, delta, Snooze.MIN_MINUTES, Snooze.MAX_MINUTES,
        )
        it.copy(snooze = snooze.copy(enabled = on, minutes = minutes))
    }

    /** 미루기 시트 '횟수' +, -. 최소 1, 최대 없음. */
    fun stepSnoozeCount(delta: Int) = editSnooze {
        it.copy(count = (it.normalized().count + delta).coerceAtLeast(Snooze.MIN_COUNT))
    }

    private fun editSnooze(transform: (Snooze) -> Snooze) =
        edit { it.copy(snooze = transform(it.snooze).copy(enabled = true)) }

    /** S3 '간격'. 꺼져 있었으면 처음 횟수(3번)로 켜져요. */
    fun setRingAgainInterval(minutes: Int) {
        if (minutes in RING_AGAIN_INTERVALS) {
            edit {
                it.copy(ringAgain = RingAgain(minutes, countWhenOn(it.ringAgain.count)))
            }
        }
    }

    /** 꺼짐(0)일 때만 처음 횟수(3번)를 넣어요. 무제한(null)과 고른 횟수는 그대로 둬요(ISS-036). */
    private fun countWhenOn(count: Int?): Int? = if (count == 0) DEFAULT_RING_AGAIN_COUNT else count

    /** S3 '횟수'. 1회, 3회, 5회, null(무제한). 꺼져 있었으면 고른 횟수로 켜져요(꺼짐은 횟수 0이라서요). */
    fun setRingAgainCount(count: Int?) {
        if (count in RING_AGAIN_COUNTS) edit { it.copy(ringAgain = it.ringAgain.copy(count = count)) }
    }

    /**
     * S3 '간격' 카운터(결정 232): 안 함 → 1 → 3 → 5 → 10분. 맨 아래 값 밑이 '안 함'(꺼짐, 횟수 0)이고,
     * 꺼져 있을 때 + 를 누르면 지금 간격으로 켜져요(처음 횟수 3번). 예전에 저장한 15분은 10분 칸으로 봐요.
     */
    fun stepRingAgainInterval(delta: Int) = edit {
        val ringAgain = it.ringAgain
        val on = ringAgain.count != 0
        val index = RING_AGAIN_INTERVALS.indexOf(ringAgain.intervalMinutes).let { i ->
            if (i < 0) RING_AGAIN_INTERVALS.lastIndex else i
        }
        when {
            !on && delta > 0 -> it.copy(ringAgain = RingAgain(RING_AGAIN_INTERVALS[index], DEFAULT_RING_AGAIN_COUNT))
            !on -> it
            index + delta < 0 -> it.copy(ringAgain = RingAgain(ringAgain.intervalMinutes, 0))
            else -> {
                val next = RING_AGAIN_INTERVALS[(index + delta).coerceAtMost(RING_AGAIN_INTERVALS.lastIndex)]
                it.copy(ringAgain = ringAgain.copy(intervalMinutes = next))
            }
        }
    }

    /** S3 '횟수' 카운터(결정 232): 1 → 3 → 5번 → 무제한(맨 끝 값). 꺼져 있으면 바뀌지 않아요(줄이 숨어요). */
    fun stepRingAgainCount(delta: Int) = edit {
        val count = it.ringAgain.count
        if (count == 0) return@edit it
        val index = RING_AGAIN_COUNT_STEPS.indexOf(count).let { i -> if (i < 0) 0 else i }
        val next = RING_AGAIN_COUNT_STEPS[(index + delta).coerceIn(0, RING_AGAIN_COUNT_STEPS.lastIndex)]
        it.copy(ringAgain = it.ringAgain.copy(count = next))
    }

    /** S6 볼륨(0~100). */
    fun setVolume(percent: Int) = edit { it.copy(volumePercent = percent.coerceIn(0, MAX_VOLUME)) }

    /** S6 진동 모양. 고르면 진동도 켜요. */
    fun setVibrationPattern(pattern: VibrationPattern) =
        edit { it.copy(vibrationPattern = pattern, vibrate = true) }

    /** S7 길이. 고르면 켜져요. */
    fun setGentleSeconds(seconds: Int) {
        if (seconds in Alarm.GENTLE_SECONDS) edit { it.copy(gentleSeconds = seconds, gentleWake = true) }
    }

    /** S8에서 고른 배경. null은 시간대 하늘, "photo:"로 시작하면 내 사진이에요. 모르는 id는 무시해요. */
    fun setBackgroundId(id: String?) {
        val known = id == null || AlarmBackgrounds.isPhoto(id) || AlarmBackgrounds.find(id) != null
        if (known) editor.update { it.copy(draft = it.draft.copy(background = id), lastBackground = id) }
    }

    /** 하위 페이지 열기. '미리 해보기'와 '전원 종료 방지'는 앱이 따로 열어요. */
    fun openDetail(detail: EditDetail) {
        if (detail in OPENABLE_DETAILS) editor.update { it.copy(detail = detail) }
    }

    fun closeDetail() = editor.update { it.copy(detail = null, sheet = null) }

    fun setPowerOffGuard(on: Boolean) = edit { it.copy(powerOffGuard = on) }

    /** S5에서 고른 알람음. 목록에 없는 id는 무시해요. */
    fun setSoundId(id: String) {
        if (Ringtones.all.any { it.id == id }) {
            editor.update { it.copy(draft = it.draft.copy(soundId = id)) }
        }
    }

    fun setVibrate(on: Boolean) = edit { it.copy(vibrate = on) }

    fun setGentleWake(on: Boolean) = edit { it.copy(gentleWake = on) }

    fun setBackground(on: Boolean) = editor.update {
        it.copy(draft = it.draft.copy(background = if (on) it.lastBackground else Alarm.BACKGROUND_PLAIN))
    }

    /** 뒤로가기. 하위 페이지가 열려 있으면 그것만 닫고, 바뀐 게 있으면 S0-1로 묻고, 없으면 바로 닫아요. */
    fun onBack() = editor.update {
        when {
            it.sheet != null -> it.copy(sheet = null)
            it.detail != null -> it.copy(detail = null)
            it.saving || it.exit != null -> it
            it.saveWarning != null -> it.copy(saveWarning = null)
            it.draft != it.original -> it.copy(confirmExit = true)
            else -> it.copy(exit = EditExit.Discarded)
        }
    }

    fun keepEditing() = editor.update { it.copy(confirmExit = false) }

    fun discard() = editor.update { it.copy(confirmExit = false, exit = EditExit.Discarded) }

    /** 저장하면 알람이 켜지고 예약이 따라와요. 두 번 눌러도 한 번만 저장해요. */
    fun save() {
        val current = editor.value
        if (current.busy) return
        // 결정 165: 울리는 중, 쉬는 중, 미션 중인 알람은 저장하지 않고 울림 화면에서 끄라고 알려요. 편집 화면은 그대로예요.
        if (current.original.id != EditRoute.NEW_ALARM && checks?.isRinging(current.original.id) == true) {
            editor.update { it.copy(ringingBlocked = true) }
            return
        }
        // TSK-177 답 1, 2: 경고할 것이 있으면 저장 전에 창부터 띄워요. 창의 두 버튼이 모두 저장해요.
        val warning = permissions?.let {
            it.refresh()
            it.report.value.saveWarning
        }
        if (warning != null) {
            editor.update { it.copy(saveWarning = warning) }
            return
        }
        write(fix = null)
    }

    /** 경고 창에서 저장. [fix]면 '설정 열기', '권한 켜기'를 눌러 저장 뒤 고칠 곳을 열어요. */
    fun saveAnyway(fix: Boolean) {
        val warning = editor.value.saveWarning ?: return
        editor.update { it.copy(saveWarning = null) }
        write(fix = warning.takeIf { fix })
    }

    /** 창 밖을 누르거나 뒤로 가면 저장하지 않고 편집으로 돌아가요. */
    fun closeSaveWarning() = editor.update { it.copy(saveWarning = null) }

    private fun write(fix: SaveWarning?) {
        val current = editor.value
        editor.update { it.copy(saving = true) }
        val released = restingAt(current.original, now.now()) && timingChanged(current.original, current.draft)
        viewModelScope.launch {
            val saved = book.save(
                toSave(current.original, current.draft).copy(
                    enabled = true,
                    crazy = current.lab.toCrazy(current.draft.crazy.releaseDelaySeconds),
                ),
            )
            writeLab(current.labOriginal, current.lab)
            // 울린 뒤 남은 확인(W2, W3)이 있던 알람을 저장하면 그 확인을 멈춰요(결정 145, 홈 토스트).
            val stopped = current.draft.id != 0L && checks?.cancelFor(saved.id) == true
            editor.update { it.copy(saving = false, exit = EditExit.Saved(saved.id, stopped, released, fix)) }
        }
    }

    /**
     * 편집에서 바꾼 '미션 포기 사용하기'를 전체 설정에 써요(D88). 캐치미, 좀비모드는 알람에 저장해서 여기서 쓰지 않아요
     * (결정 265). 이 알람에 남은 W3는 저장할 때 [WakeCheckGate.cancelFor]가 멈춰요.
     */
    private fun writeLab(before: LabSettings, after: LabSettings) {
        if (before.escapeHidden == after.escapeHidden) return
        labStore?.update { it.copy(lab = it.lab.copy(escapeHidden = after.escapeHidden)) }
    }

    /** 저장 막음 토스트가 닫혔어요. */
    fun ringingNoticeShown() = editor.update { it.copy(ringingBlocked = false) }

    /** 결정 159: 언제 울리는지(시각, 요일, 공휴일 쉬기)를 바꿨으면 '이번만 쉬기'를 풀어요. 처음 값으로 되돌렸으면 안 바꾼 거예요. */
    private fun toSave(original: Alarm, draft: Alarm): Alarm =
        if (timingChanged(original, draft)) draft.copy(skipOnceDate = null) else draft

    /** 연 알람이 지금 쉬는 중인지. 쉬는 날이 오늘이나 어제(자정을 넘겨 울린 날)거나 그 뒤면 쉬는 중으로 쳐요. */
    private fun restingAt(original: Alarm, at: ZonedDateTime): Boolean {
        val skip = original.skipOnceDate ?: return false
        return original.enabled && original.isRepeating && !skip.isBefore(at.toLocalDate().minusDays(1))
    }

    companion object {
        /** 울리는 때를 바꾸는 값이 바뀌었는지(결정 159). */
        fun timingChanged(original: Alarm, draft: Alarm): Boolean =
            original.time != draft.time ||
                original.repeatDays != draft.repeatDays ||
                original.skipHolidays != draft.skipHolidays

        /** [EditRoute]의 속성 이름. 타입 안전 경로는 속성 이름으로 SavedStateHandle에 값을 넣어요. */
        const val ALARM_ID_KEY = "alarmId"
        private const val STOP_TIMEOUT_MILLIS = 5_000L
        const val DEFAULT_RING_AGAIN_COUNT = 3
        private val DEFAULT_TIME: LocalTime = LocalTime.of(7, 0)

        /** S3 다시 울림 시트 선택지(결정 82). 횟수 null은 '무제한'이에요. */
        val RING_AGAIN_INTERVALS = listOf(1, 3, 5, 10)
        val RING_AGAIN_COUNTS = listOf(null, 1, 3, 5)

        /** S3 '횟수' 카운터 순서. 무제한(null)이 맨 끝이에요(결정 232). */
        val RING_AGAIN_COUNT_STEPS: List<Int?> = listOf(1, 3, 5, null)
        const val MAX_VOLUME = 100

        private val OPENABLE_DETAILS = setOf(
            EditDetail.Mission,
            EditDetail.Sound,
            EditDetail.RingAgain,
            EditDetail.Vibration,
            EditDetail.Gentle,
            EditDetail.Background,
        )

        /**
         * 새 알람 처음 값. 미션 없음(4-1), 다시 울림 꺼짐(결정 187, 켜면 5분 3번. 옛 알람은 저장된 값 그대로),
         * 다시 잠들기 방지 꺼짐(간격과 시간은 전체 설정, 결정 145),
         * 알람음 기본, 진동 켬, 배경 시간대 하늘. 시각은 [time](처음 값 오전 7:00).
         * 알람 편집의 새 알람은 [startTimeAt]으로 지금 시각을 넣고(알라미와 같음, TSK-432),
         * 온보딩 첫 알람(O4-1)은 기획대로 오전 7:00 그대로예요.
         */
        fun newAlarm(time: LocalTime = DEFAULT_TIME): Alarm = Alarm(time = time, ringAgain = RingAgain(count = 0))

        /** 새 알람 처음 시각: 지금 시각을 분 단위로(초는 버림). */
        fun startTimeAt(now: LocalTime): LocalTime = now.truncatedTo(ChronoUnit.MINUTES)
    }
}

/** S4 '간격'(결정 269) 한 칸: 안 함 ↔ 1 ↔ 3 ↔ 5 ↔ 10분. 끝에서는 멈춰요. */
internal fun stepAskMinutes(enabled: Boolean, now: Int, delta: Int): Pair<Boolean, Int> {
    val steps = WakeCheckSettings.ASK_MINUTES
    val index = if (enabled) steps.indexOf(WakeCheckSettings.nearestAskMinutes(now)) else -1
    val next = (index + delta).coerceIn(-1, steps.lastIndex)
    return if (next < 0) false to now else true to steps[next]
}

/**
 * 맨 아래 값 밑에 '안 함'(꺼짐)이 있는 '간격' 카운터 한 칸 움직이기(결정 226). 꺼져 있으면 + 만 받아 [min]으로 켜고,
 * 켜져 있으면 [min]에서 - 로 꺼요(값은 그대로 둬요). 위로는 [max]에서 멈춰요.
 */
internal fun stepOffMinutes(enabled: Boolean, now: Int, delta: Int, min: Int, max: Int): Pair<Boolean, Int> = when {
    !enabled -> if (delta > 0) true to min else false to now
    now + delta < min -> false to now
    else -> true to (now + delta).coerceAtMost(max)
}

/** 알람의 캐치미, 좀비모드 값을 편집 화면 값에 넣어요(결정 265). */
private fun LabSettings.withCrazy(crazy: CrazyMode) =
    copy(trickEnabled = crazy.catchMe, trickSpeed = crazy.catchMeSpeed, recheckEnabled = crazy.zombie)

/** 편집 화면 값에서 알람에 저장할 캐치미, 좀비모드 값. */
private fun LabSettings.toCrazy(releaseDelaySeconds: Int) = CrazyMode(
    catchMe = trickEnabled,
    catchMeSpeed = trickSpeed,
    zombie = recheckEnabled,
    releaseDelaySeconds = releaseDelaySeconds,
).normalized()
