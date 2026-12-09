package com.lumian.morningup.feature.edit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumian.morningup.core.alarm.SoundNames
import com.lumian.morningup.core.designsystem.component.MorningButton
import com.lumian.morningup.core.designsystem.component.MorningDayChip
import com.lumian.morningup.core.designsystem.component.MorningDialog
import com.lumian.morningup.core.designsystem.component.MorningMessageHost
import com.lumian.morningup.core.designsystem.component.MorningModalSheet
import com.lumian.morningup.core.designsystem.component.MorningSettingRow
import com.lumian.morningup.core.designsystem.component.MorningSettingsCard
import com.lumian.morningup.core.designsystem.component.MorningToast
import com.lumian.morningup.core.designsystem.component.MorningTopBar
import com.lumian.morningup.core.designsystem.component.MorningWheelPicker
import com.lumian.morningup.core.designsystem.component.SettingRowState
import com.lumian.morningup.core.designsystem.component.WHEEL_VISIBLE_ROWS
import com.lumian.morningup.core.designsystem.component.WheelItemHeight
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.MissionSetting
import com.lumian.morningup.core.model.MissionType
import com.lumian.morningup.core.model.Ringtones
import com.lumian.morningup.core.model.SaveWarning
import com.lumian.morningup.core.model.TrickSpeed
import com.lumian.morningup.core.model.VibrationPattern
import com.lumian.morningup.core.model.mission.QuizCategory
import com.lumian.morningup.core.ui.AlarmText
import com.lumian.morningup.core.ui.WeekStart
import com.lumian.morningup.core.ui.alarmResources
import java.time.DayOfWeek
import kotlinx.coroutines.delay

/** 편집 화면의 하위 화면. */
enum class EditDetail { Mission, Preview, RingAgain, PowerOff, Sound, Vibration, Gentle, Background }

private const val HOURS_HALF_DAY = 12
private const val MINUTES_PER_HOUR = 60

// 피그마 S0 드럼롤(`1692:13081`): 오전오후 76(글 칸 60 + 오른쪽 16), 시 60, 쌍점 28, 분 60, 사이 0(ISS-121).
private val PeriodWidth = MorningDimens.sizeDrumrollAmpmW
private val PeriodEndGap = MorningDimens.space16
private val NumberWidth = MorningDimens.sizeDrumrollNumberW
private val ColonWidth = MorningDimens.sizeDrumrollColonW

/** 피그마 쌍점 줄 아래 여백 `space/6`(`1690:8248`). */
private val ColonLift = MorningDimens.space6

/**
 * 알람 편집 S0. [onSaved]는 저장한 알람 id를, [onClose]는 저장 없이 닫을 때 불러요.
 * [onSaved]의 `fix`가 있으면 저장 경고 창에서 '권한 켜기', '설정 열기'를 눌렀어요(앱이 고칠 곳을 열어요).
 * [onOpenDetail]은 아직 없는 하위 화면을 열 자리예요(지금은 아무 일 없음).
 * [onPreview]는 '미리 해보기'(S0, 고른 미션 전부)와 시트 '미리보기'(그 미션 하나)에서 불러요.
 */
@Composable
fun AlarmEditRoute(
    onSaved: (alarmId: Long, checksStopped: Boolean, restReleased: Boolean, fix: SaveWarning?) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenDetail: (EditDetail) -> Unit = {},
    onPreview: (List<MissionSetting>) -> Unit = {},
    hideEscapeSheet: HideEscapeSheetSlot = { _, _ -> },
    /** 캐치미 미리보기. 편집 중인 값을 넘겨요: 꺼져 있으면 null(버튼이 움직이지 않아요, TSK-463 9번). */
    onTrickPreview: (TrickSpeed?) -> Unit = {},
    /** 지연 해제 미리보기. 편집 중인 지연 시간(초)을 넘겨요. '안 함'이면 0이고, 미리보기는 5초로 보여요(기획 1-4). */
    onZombiePreview: (Int) -> Unit = {},
    onSubscribe: () -> Unit = {},
    viewModel: EditViewModel = hiltViewModel(),
) {
    val trickPreview by rememberUpdatedState(onTrickPreview)
    val zombiePreview by rememberUpdatedState(onZombiePreview)
    val subscribe by rememberUpdatedState(onSubscribe)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val saved by rememberUpdatedState(onSaved)
    val close by rememberUpdatedState(onClose)
    val preview by rememberUpdatedState(onPreview)
    LaunchedEffect(state.exit) {
        when (val exit = state.exit) {
            is EditExit.Saved -> saved(exit.alarmId, exit.checksStopped, exit.restReleased, exit.fix)
            EditExit.Discarded -> close()
            null -> Unit
        }
    }
    EditScreen(
        state = state,
        actions = remember(viewModel) {
            EditActions(
                onBack = viewModel::onBack,
                onTime = viewModel::setTime,
                onToggleDay = viewModel::toggleDay,
                onSkipHolidays = viewModel::setSkipHolidays,
                onMissions = viewModel::setMissionsEnabled,
                onRingAgain = viewModel::setRingAgain,
                onWakeCheck = viewModel::setWakeCheck,
                onWakeCheckAsk = viewModel::setWakeCheckAsk,
                onWakeCheckAskStep = viewModel::stepWakeCheckAsk,
                onRecheckStep = viewModel::stepRecheckCount,
                onReleaseDelayStep = viewModel::stepReleaseDelay,
                onCatchMe = viewModel::setCatchMe,
                onCatchMeStep = viewModel::stepCatchMe,
                onOpenCrazySheet = viewModel::openCrazySheet,
                onConfirmCrazySheet = viewModel::confirmCrazySheet,
                onCloseCrazySheet = viewModel::closeCrazySheet,
                onTrickPreview = { trickPreview(it) },
                onZombiePreview = { zombiePreview(it) },
                onSubscribe = { subscribe() },
                onEscapeUsed = viewModel::setEscapeUsed,
                onSnooze = viewModel::setSnooze,
                onSnoozeMinutes = viewModel::setSnoozeMinutes,
                onSnoozeMinutesStep = viewModel::stepSnoozeMinutes,
                onSnoozeStep = viewModel::stepSnoozeCount,
                onSoundId = viewModel::setSoundId,
                onVibrate = viewModel::setVibrate,
                onGentle = viewModel::setGentleWake,
                onBackground = viewModel::setBackground,
                onSave = viewModel::save,
                onKeepEditing = viewModel::keepEditing,
                onDiscard = viewModel::discard,
                onRingAgainInterval = viewModel::setRingAgainInterval,
                onRingAgainCount = viewModel::setRingAgainCount,
                onRingAgainIntervalStep = viewModel::stepRingAgainInterval,
                onRingAgainCountStep = viewModel::stepRingAgainCount,
                onVolume = viewModel::setVolume,
                onVibrationPattern = viewModel::setVibrationPattern,
                onGentleSeconds = viewModel::setGentleSeconds,
                onBackgroundId = viewModel::setBackgroundId,
                onCloseDetail = viewModel::closeDetail,
                onOpenMissionSheet = viewModel::openMissionSheet,
                onCloseMissionSheet = viewModel::closeMissionSheet,
                onMissionLevel = viewModel::stepMissionLevel,
                onMissionSpeed = viewModel::stepMissionSpeed,
                onMissionCount = viewModel::stepMissionCount,
                onQuizCategory = viewModel::toggleQuizCategory,
                onConfirmMission = viewModel::confirmMissionSheet,
                onDeselectMission = viewModel::deselectMission,
                onRemoveMission = viewModel::removeMission,
                onPreview = { preview(it) },
                onRingingNoticeShown = viewModel::ringingNoticeShown,
                onSaveAnyway = viewModel::saveAnyway,
                onCloseSaveWarning = viewModel::closeSaveWarning,
            )
        },
        onOpenDetail = { detail ->
            if (detail in PAGE_DETAILS) viewModel.openDetail(detail) else onOpenDetail(detail)
        },
        modifier = modifier,
        hideEscapeSheet = hideEscapeSheet,
    )
}

/**
 * T3-4 '미션 포기'를 끌까요? 시트 내용(설정 모듈 것을 앱이 넘겨요). 첫 인자는 취소, 둘째는 '끄기'예요(ISS-117).
 */
typealias HideEscapeSheetSlot = @Composable ColumnScope.(onCancel: () -> Unit, onHide: () -> Unit) -> Unit

/** 편집 화면이 부르는 일 묶음. */
data class EditActions(
    val onBack: () -> Unit = {},
    val onTime: (hour: Int, minute: Int) -> Unit = { _, _ -> },
    val onToggleDay: (DayOfWeek) -> Unit = {},
    val onSkipHolidays: (Boolean) -> Unit = {},
    val onMissions: (Boolean) -> Unit = {},
    val onRingAgain: (Boolean) -> Unit = {},
    val onWakeCheck: (Boolean) -> Unit = {},
    val onWakeCheckAsk: (Int) -> Unit = {},
    val onWakeCheckAskStep: (Int) -> Unit = {},
    val onRecheckStep: (Int) -> Unit = {},
    /** 지연 해제 시트 '지연 시간' 카운터 한 단계(5초, FB-07). */
    val onReleaseDelayStep: (Int) -> Unit = {},
    /** Crazy Mode '캐치미' 토글(D88). */
    val onCatchMe: (Boolean) -> Unit = {},
    /** S1-9A 캐치미 시트 '레벨' 카운터 한 단계(TSK-450 V7). */
    val onCatchMeStep: (Int) -> Unit = {},
    /** 캐치미 시트 '미리보기': 시트 안 임시 빠르기로 미리 해보기 화면. 꺼져 있으면 null(TSK-463 9번, TSK-501). */
    val onTrickPreview: (TrickSpeed?) -> Unit = {},
    /** 캐치미, 지연 해제 시트를 열 때 시트 안 임시 값을 지금 값으로 만들어요(TSK-501). */
    val onOpenCrazySheet: (CrazySheetKind) -> Unit = {},
    /** 캐치미, 지연 해제 시트 '선택 완료': 임시 값을 알람에 넣어요(TSK-501). */
    val onConfirmCrazySheet: () -> Unit = {},
    /** 캐치미, 지연 해제 시트를 X, 밖 누르기, 뒤로 가기로 닫음: 임시 값을 버려요(TSK-501). */
    val onCloseCrazySheet: () -> Unit = {},
    /** 지연 해제 시트 '미리보기': 지금 지연 시간(초)으로 잠긴 버튼을 보여 줘요(FB-07, 기획 1-4). */
    val onZombiePreview: (Int) -> Unit = {},
    /** Crazy Mode 시트 '14일간 무료 체험하기': T1-9 구독하기. */
    val onSubscribe: () -> Unit = {},
    /** 기상 미션 카드 '미션 포기 사용하기' 토글(결정 213). */
    val onEscapeUsed: (Boolean) -> Unit = {},
    val onSnooze: (Boolean) -> Unit = {},
    val onSnoozeMinutes: (Int) -> Unit = {},
    val onSnoozeMinutesStep: (Int) -> Unit = {},
    val onSnoozeStep: (Int) -> Unit = {},
    val onSoundId: (String) -> Unit = {},
    val onVibrate: (Boolean) -> Unit = {},
    val onGentle: (Boolean) -> Unit = {},
    val onBackground: (Boolean) -> Unit = {},
    val onSave: () -> Unit = {},
    val onKeepEditing: () -> Unit = {},
    val onDiscard: () -> Unit = {},
    val onRingAgainInterval: (Int) -> Unit = {},
    val onRingAgainCount: (Int?) -> Unit = {},
    val onRingAgainIntervalStep: (Int) -> Unit = {},
    val onRingAgainCountStep: (Int) -> Unit = {},
    val onVolume: (Int) -> Unit = {},
    val onVibrationPattern: (VibrationPattern) -> Unit = {},
    val onGentleSeconds: (Int) -> Unit = {},
    val onBackgroundId: (String?) -> Unit = {},
    val onCloseDetail: () -> Unit = {},
    val onOpenMissionSheet: (MissionType) -> Unit = {},
    val onCloseMissionSheet: () -> Unit = {},
    val onMissionLevel: (Int) -> Unit = {},
    val onMissionSpeed: (Int) -> Unit = {},
    val onMissionCount: (Int) -> Unit = {},
    /** Pop Quiz '분야' 칩. null은 '전체' 칩(TSK-284). */
    val onQuizCategory: (QuizCategory?) -> Unit = {},
    val onConfirmMission: () -> Unit = {},
    val onDeselectMission: () -> Unit = {},
    val onRemoveMission: (MissionType) -> Unit = {},
    val onPreview: (List<MissionSetting>) -> Unit = {},
    /** 저장 막음 토스트(결정 165)가 닫혔어요. */
    val onRingingNoticeShown: () -> Unit = {},
    /** 저장 경고 창 버튼. true면 '권한 켜기', '설정 열기'(저장하고 고칠 곳을 열어요), false면 '그래도 저장', '괜찮아요'. */
    val onSaveAnyway: (fix: Boolean) -> Unit = {},
    /** 저장 경고 창 밖을 누르거나 뒤로 갔어요. 저장하지 않아요. */
    val onCloseSaveWarning: () -> Unit = {},
)

/** 편집 화면 안에서 페이지로 여는 하위 화면. */
private val PAGE_DETAILS = setOf(
    EditDetail.Mission,
    EditDetail.Sound,
    EditDetail.RingAgain,
    EditDetail.Vibration,
    EditDetail.Gentle,
    EditDetail.Background,
)

/** S0 알람 편집(미션 있음, 없음)과 S0-1 저장 안 하고 나가기. 상태와 콜백만 받아요. */
@Composable
fun EditScreen(
    state: EditUiState,
    actions: EditActions,
    modifier: Modifier = Modifier,
    onOpenDetail: (EditDetail) -> Unit = {},
    hideEscapeSheet: HideEscapeSheetSlot = { _, _ -> },
) {
    BackHandler(onBack = actions.onBack)
    val colors = MorningTheme.colors
    // 편집 화면 위에 띄우는 시트(볼륨 등). 화면 회전에도 열린 채로 남아요.
    var sheet by rememberSaveable { mutableStateOf<EditSheet?>(null) }
    var lastSheet by remember { mutableStateOf<EditSheet?>(null) }
    if (sheet != null) lastSheet = sheet
    // 시, 분 숫자 입력(11-19 사용자 지시 5). 입력 칸 밖을 누르면 그때까지 넣은 값으로 마쳐요.
    val timeInput = remember { TimeInputState() }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.backgroundBase)
            .finishTimeInputOnOutsideTap(timeInput),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            MorningTopBar(
                title = stringResource(if (state.isNew) R.string.edit_title_new else R.string.edit_title),
                onBack = actions.onBack,
                backContentDescription = stringResource(R.string.edit_back),
            )
            if (!state.loading) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = MorningDimens.layoutScreenMargin),
                    verticalArrangement = Arrangement.spacedBy(MorningDimens.layoutCardGap),
                ) {
                    UntilLine(state)
                    // 피그마 S0 `1455:34591`(ISS-150): 남은 시간 글 아래 24, 반복 카드 위 32. 줄 사이(layoutCardGap 12)에 더해요.
                    TimeWheels(
                        state.draft,
                        actions.onTime,
                        timeInput,
                        PaddingValues(top = MorningDimens.space12, bottom = MorningDimens.space20),
                    )
                    RepeatCard(state.draft, actions)
                    MissionCard(state, actions, onOpenSheet = { sheet = it })
                    RingAgainCard(state.draft, actions, onOpenSheet = { sheet = it })
                    SoundCard(state.draft, onOpenDetail, onOpenSheet = { sheet = it }, onVibrate = actions.onVibrate)
                    // 저장 버튼은 고정하지 않고 내용 맨 끝에 둬요. 끝까지 내려 봐야 보여서 아래 설정을 놓치지 않아요.
                    MorningButton(
                        text = stringResource(R.string.edit_save),
                        onClick = actions.onSave,
                        enabled = !state.saving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = MorningDimens.space16)
                            .navigationBarsPadding()
                            .padding(bottom = MorningDimens.space16),
                    )
                }
            }
        }
        if (state.confirmExit) {
            MorningDialog(
                title = stringResource(R.string.edit_exit_title),
                message = stringResource(R.string.edit_exit_message),
                dismissLabel = stringResource(R.string.edit_exit_keep),
                confirmLabel = stringResource(R.string.edit_exit_leave),
                onDismiss = actions.onKeepEditing,
                onConfirm = actions.onDiscard,
                danger = true,
            )
        }
        state.saveWarning?.let { SaveWarningDialog(it, actions) }
        when (state.detail) {
            EditDetail.Mission -> MissionPickPage(state = state, actions = actions)
            EditDetail.Sound -> SoundPage(
                selectedId = state.draft.soundId,
                onBack = actions.onCloseDetail,
                volumePercent = state.draft.volumePercent,
                onSelect = actions.onSoundId,
            )
            EditDetail.RingAgain -> RingAgainPage(
                ringAgain = state.draft.ringAgain,
                onBack = actions.onCloseDetail,
                onInterval = actions.onRingAgainInterval,
                onCount = actions.onRingAgainCount,
                onOff = { actions.onRingAgain(false) },
            )
            EditDetail.Vibration -> VibrationPage(
                alarm = state.draft,
                onBack = actions.onCloseDetail,
                onPattern = actions.onVibrationPattern,
                onOff = { actions.onVibrate(false) },
            )
            EditDetail.Gentle -> GentlePage(
                seconds = state.draft.gentleSeconds,
                on = state.draft.gentleWake,
                onBack = actions.onCloseDetail,
                onSeconds = actions.onGentleSeconds,
                onOff = { actions.onGentle(false) },
            )
            EditDetail.Background -> BackgroundPage(
                selectedId = state.draft.background,
                onBack = actions.onCloseDetail,
                onSelect = actions.onBackgroundId,
                onOff = { actions.onBackground(false) },
            )
            else -> Unit
        }
        // TSK-501: 캐치미, 지연 해제 시트의 임시 값. 닫히는 동안에도 마지막 값을 그려요.
        var lastCrazy by remember { mutableStateOf<CrazySheetDraft?>(null) }
        if (state.crazySheet != null) lastCrazy = state.crazySheet
        fun crazyDraft(kind: CrazySheetKind) =
            (state.crazySheet ?: lastCrazy)?.takeIf { it.kind == kind } ?: CrazySheetDraft.of(kind, state.draft, state.lab)
        MorningModalSheet(
            visible = sheet != null,
            onDismiss = {
                // X, 밖 누르기, 뒤로 가기: 캐치미, 지연 해제 시트에서 바꾼 값은 버려요(미션 시트와 같음).
                if (sheet == EditSheet.CatchMe || sheet == EditSheet.Zombie) actions.onCloseCrazySheet()
                sheet = null
            },
            tag = EDIT_SHEET_TAG,
        ) {
            // 닫히는 동안에도 마지막 내용을 그대로 그려요.
            when (lastSheet) {
                EditSheet.Volume -> VolumeSheetContent(state.draft, actions, onDone = { sheet = null })
                EditSheet.RingAgain -> RingAgainSheetContent(state.draft, actions, onDone = { sheet = null })
                EditSheet.Snooze -> SnoozeSheetContent(state.draft, actions, onDone = { sheet = null })
                EditSheet.WakeCheck ->
                    WakeCheckSheetContent(state.draft, actions, onDone = { sheet = null })
                EditSheet.Zombie -> ZombieSheetContent(crazyDraft(CrazySheetKind.Zombie), actions, onDone = {
                    actions.onConfirmCrazySheet()
                    sheet = null
                })
                EditSheet.CatchMe -> CatchMeSheetContent(crazyDraft(CrazySheetKind.CatchMe), actions, onDone = {
                    actions.onConfirmCrazySheet()
                    sheet = null
                })
                EditSheet.HideEscape -> hideEscapeSheet(
                    { sheet = null },
                    {
                        sheet = null
                        actions.onEscapeUsed(false)
                    },
                )
                EditSheet.MissionPick -> MissionPickSheetContent(
                    state = state,
                    onPick = { type ->
                        sheet = null
                        actions.onOpenMissionSheet(type)
                    },
                )
                null -> Unit
            }
        }
        // S1-3~S1-7 미션 설정 시트. '선택 완료'나 '선택 해제' 뒤에는 편집 화면으로 돌아와요(결정 99).
        var lastMissionSheet by remember { mutableStateOf<MissionSheet?>(null) }
        if (state.missionSheet != null) lastMissionSheet = state.missionSheet
        MorningModalSheet(
            visible = state.missionSheet != null,
            onDismiss = actions.onCloseMissionSheet,
            tag = MISSION_SHEET_TAG,
        ) {
            lastMissionSheet?.let { MissionSheetContent(sheet = it, actions = actions) }
        }
        RingingNotice(
            shown = state.ringingBlocked,
            onDismiss = actions.onRingingNoticeShown,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = MorningDimens.space16)
                .padding(horizontal = MorningDimens.layoutScreenMargin),
        )
    }
}

/** 지금 울리는 알람이라 저장을 막았다는 토스트(결정 165). 홈 토스트와 같은 모양, 같은 시간이에요. */
@Composable
private fun RingingNotice(shown: Boolean, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    LaunchedEffect(shown) {
        if (shown) {
            delay(RINGING_NOTICE_MILLIS)
            onDismiss()
        }
    }
    MorningMessageHost(message = Unit.takeIf { shown }, modifier = modifier) {
        MorningToast(text = stringResource(R.string.edit_ringing_blocked))
    }
}

private const val RINGING_NOTICE_MILLIS = 2_500L

const val EDIT_SHEET_TAG = "editSheet"
const val MISSION_SHEET_TAG = "missionSheet"

@Composable
private fun UntilLine(state: EditUiState) {
    val resources = alarmResources()
    val text = state.until?.let { stringResource(R.string.edit_until, AlarmText.until(resources, it)) }.orEmpty()
    Text(
        text = text,
        style = MorningTheme.typography.bodyMedium,
        color = MorningTheme.colors.textBody,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            // 피그마 S0 `1455:34591`: Top Bar 아래 32(ISS-150).
            .padding(top = MorningDimens.space32),
    )
}

/**
 * 오전오후, 시, 분 드럼롤. 가운데 줄 뒤에 흰 띠가 있어요.
 * 가운데 시나 분 숫자를 누르면 그 칸이 숫자 입력 칸으로 바뀌고 숫자 키패드가 올라와요(11-19 사용자 지시 5).
 * 시를 다 넣으면 분으로 넘어가고, 분을 다 넣거나 '완료', 칸 밖 누름, 키패드 내리기로 마쳐요. 오전, 오후는 그대로예요.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TimeWheels(
    alarm: Alarm,
    onTime: (Int, Int) -> Unit,
    input: TimeInputState,
    outerPadding: PaddingValues = PaddingValues(vertical = MorningDimens.space8),
) {
    val resources = alarmResources()
    val periods = remember(resources) {
        listOf(AlarmText.period(resources, pm = false), AlarmText.period(resources, pm = true))
    }
    val hours = remember { (1..HOURS_HALF_DAY).map { it.toString() } }
    val minutes = remember { (0 until MINUTES_PER_HOUR).map { it.toString().padStart(2, '0') } }
    val hour24 = alarm.time.hour
    val minute = alarm.time.minute
    val pm = hour24 >= HOURS_HALF_DAY
    val hour12 = AlarmText.hour12(hour24)
    fun to24(h12: Int, isPm: Boolean) = h12 % HOURS_HALF_DAY + if (isPm) HOURS_HALF_DAY else 0
    val editing = input.field
    // 키패드를 뒤로 가기로 내리면 넣은 값으로 마쳐요.
    val imeVisible = WindowInsets.isImeVisible
    var imeSeen by remember { mutableStateOf(false) }
    LaunchedEffect(imeVisible, editing) {
        if (editing == null) {
            imeSeen = false
        } else if (imeVisible) {
            imeSeen = true
        } else if (imeSeen) {
            input.finish()
        }
    }
    fun commit(field: TimeField, text: String) {
        when (field) {
            TimeField.Hour -> onTime(to24(TimeEntry.hour12(text, hour12), pm), minute)
            TimeField.Minute -> onTime(hour24, TimeEntry.minute(text, minute))
        }
    }
    input.onCommit = ::commit

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxWidth().padding(outerPadding),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(WheelItemHeight)
                .background(
                    MorningTheme.colors.surfaceCard,
                    RoundedCornerShape(MorningDimens.radiusTile),
                ),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            MorningWheelPicker(
                items = periods,
                selectedIndex = if (pm) 1 else 0,
                onSelect = { onTime(to24(hour12, it == 1), minute) },
                width = PeriodWidth - PeriodEndGap,
                contentDescription = stringResource(R.string.edit_period),
                compactText = true,
            )
            Spacer(Modifier.width(PeriodEndGap))
            Box(modifier = Modifier.width(NumberWidth), contentAlignment = Alignment.Center) {
                MorningWheelPicker(
                    items = hours,
                    selectedIndex = hour12 - 1,
                    onSelect = { onTime(to24(it + 1, pm), minute) },
                    width = NumberWidth,
                    looping = true,
                    contentDescription = stringResource(R.string.edit_hour),
                    onCenterTap = { input.start(TimeField.Hour) },
                )
                if (editing == TimeField.Hour) {
                    TimeInputField(
                        field = TimeField.Hour,
                        current = hour12.toString(),
                        state = input,
                        label = stringResource(R.string.edit_hour),
                        modifier = Modifier.trackTimeInput(input),
                    )
                }
            }
            // 피그마 S0처럼 위아래 연한 줄에도 쌍점이 있어요(가운데만 진하게).
            Column(modifier = Modifier.width(ColonWidth)) {
                repeat(WHEEL_VISIBLE_ROWS) { row ->
                    val centered = row == WHEEL_VISIBLE_ROWS / 2
                    Box(
                        modifier = Modifier.fillMaxWidth().height(WheelItemHeight),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.edit_colon),
                            style = if (centered) {
                                MorningTheme.typography.displayMedium
                            } else {
                                MorningTheme.typography.displayMediumMuted
                            },
                            color = if (centered) MorningTheme.colors.textPrimary else MorningTheme.colors.textDisabled,
                            textAlign = TextAlign.Center,
                            // 쌍점은 숫자 가운데보다 살짝 아래로 보여서 6 올려요(피그마 `1690:8248` 아래 6).
                            modifier = Modifier.fillMaxWidth().padding(bottom = ColonLift),
                        )
                    }
                }
            }
            Box(modifier = Modifier.width(NumberWidth), contentAlignment = Alignment.Center) {
                MorningWheelPicker(
                    items = minutes,
                    selectedIndex = minute,
                    onSelect = { onTime(hour24, it) },
                    width = NumberWidth,
                    looping = true,
                    contentDescription = stringResource(R.string.edit_minute),
                    onCenterTap = { input.start(TimeField.Minute) },
                )
                if (editing == TimeField.Minute) {
                    TimeInputField(
                        field = TimeField.Minute,
                        current = minute.toString().padStart(2, '0'),
                        state = input,
                        label = stringResource(R.string.edit_minute),
                        modifier = Modifier.trackTimeInput(input),
                    )
                }
            }
        }
    }
}

@Composable
private fun RepeatCard(alarm: Alarm, actions: EditActions) {
    val resources = alarmResources()
    // 피그마 `1542:12345`: 반복 카드는 머리, 요일, 공휴일 줄 사이 12예요.
    MorningSettingsCard(title = stringResource(R.string.edit_card_repeat), itemSpacing = MorningDimens.space12) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            WeekStart.rememberDays().forEach { day ->
                val label = AlarmText.dayShort(resources, day)
                MorningDayChip(
                    label = label,
                    selected = day in alarm.repeatDays,
                    onClick = { actions.onToggleDay(day) },
                    contentDescription = stringResource(R.string.edit_day_description, label),
                )
            }
        }
        MorningSettingRow(
            label = stringResource(R.string.edit_skip_holidays),
            value = stringResource(R.string.edit_skip_holidays_value),
            state = onOff(alarm.skipHolidays),
            onCheckedChange = actions.onSkipHolidays,
        )
    }
}

@Composable
private fun MissionCard(
    state: EditUiState,
    actions: EditActions,
    onOpenSheet: (EditSheet) -> Unit,
) {
    val alarm = state.draft
    MorningSettingsCard(title = stringResource(R.string.edit_card_mission)) {
        // 결정 87, 95: '미션 선택' 줄과 '미리 해보기' 대신 미션 칸 4개. 미리보기는 미션 설정 시트 안에 있어요(결정 88).
        MissionSlots(
            missions = alarm.missions,
            onOpen = actions.onOpenMissionSheet,
            onRemove = actions.onRemoveMission,
            onAdd = { onOpenSheet(EditSheet.MissionPick) },
            modifier = Modifier.padding(top = MorningDimens.space8, bottom = MorningDimens.space12),
        )
        // 결정 272(피그마 `1970:47685`): 미션 칸 아래 캐치미, 지연 해제(옛 Crazy Mode 카드 줄), 그 아래 미션 포기 사용하기.
        // 결정 271: 1차 출시는 모두 무료라 구독 없이 켜고 써요.
        CrazyRows(alarm, state.lab, actions, onOpenSheet)
        // 결정 213, 272: '미션 포기 사용하기'는 기상 미션 카드 맨 아래 토글이에요.
        // 미션이 없는 알람은 포기할 미션이 없어 숨겨요. 값은 전체 설정이에요(D88).
        // 끌 때는 바로 끄지 않고 T3-4 확인 시트를 먼저 열어요. 켜는 것은 바로 돼요(12-02 사용자 결정, ISS-117).
        if (state.hasMissions) {
            MorningSettingRow(
                label = stringResource(R.string.edit_escape),
                value = null,
                state = onOff(!state.lab.escapeHidden),
                onCheckedChange = { use -> if (use) actions.onEscapeUsed(true) else onOpenSheet(EditSheet.HideEscape) },
                modifier = EditToggleRowHeight,
            )
        }
    }
}

/** 테스트에서 '다시 울림' 토글 줄을 찾는 이름표(카드 제목과 글이 같아요). */
const val RING_AGAIN_ROW_TAG = "ringAgainRow"

/**
 * 다시 울림 카드(결정 272, 피그마 `1972:40759`): 기상 미션 아래, 알람 사운드 위. 미루기, 다시 잠들기 방지 '값 + >' 줄이에요.
 * 맨 위 '다시 울림' 토글 줄은 피그마에 없지만(결정 204) 엔진과 함께 지우는 일(TSK-420)이 남아서 아직 둬요.
 */
@Composable
private fun RingAgainCard(
    alarm: Alarm,
    actions: EditActions,
    onOpenSheet: (EditSheet) -> Unit,
) {
    MorningSettingsCard(title = stringResource(R.string.edit_card_ring_again)) {
        val ringAgain = alarm.ringAgain
        val ringAgainCount = ringAgain.count
        MorningSettingRow(
            label = stringResource(R.string.edit_ring_again),
            value = when (ringAgainCount) {
                0 -> offValue()
                null -> stringResource(R.string.edit_ring_again_until_off, ringAgain.intervalMinutes)
                else -> stringResource(R.string.edit_ring_again_value, ringAgain.intervalMinutes, ringAgainCount)
            },
            state = onOff(ringAgainCount != 0),
            // 글자 쪽을 누르면 S3 시트가 열려요(결정 78). 토글을 켜면 켜고 나서 시트도 바로 띄워요(11-18 사용자 지시).
            onCheckedChange = { on ->
                actions.onRingAgain(on)
                if (on) onOpenSheet(EditSheet.RingAgain)
            },
            onClick = { onOpenSheet(EditSheet.RingAgain) },
            modifier = Modifier.testTag(RING_AGAIN_ROW_TAG),
        )
        // 미루기(결정 195, 217, 226): 고를 값이 있어 '값 + >' 줄이에요. 끄기는 시트 '간격'의 '안 함'(피그마 `1380:10828`).
        val snooze = alarm.snooze
        MorningSettingRow(
            label = stringResource(R.string.edit_snooze),
            value = if (snooze.enabled) {
                stringResource(R.string.edit_snooze_value, snooze.minutes, snooze.count)
            } else {
                stringResource(R.string.edit_none)
            },
            state = SettingRowState.Navigate,
            onCheckedChange = {},
            onClick = { onOpenSheet(EditSheet.Snooze) },
        )
        // 결정 180, 226(ISS-074): W2, W3 값은 알람마다라 S4 시트에서 정해요. '값 + >' 줄이고 끄기는 시트의 '안 함'이에요.
        MorningSettingRow(
            label = stringResource(R.string.edit_wake_check),
            value = if (alarm.wakeCheck.enabled) {
                wakeCheckValue(alarm)
            } else {
                stringResource(R.string.edit_none)
            },
            state = SettingRowState.Navigate,
            onCheckedChange = {},
            onClick = { onOpenSheet(EditSheet.WakeCheck) },
        )
    }
}

/**
 * 알람 사운드 카드(결정 97, 98, 233, 피그마 `1542:12821`): '알람음'과 '볼륨'은 > 줄, 아래 '진동'은 토글 줄(값 글 없음).
 * 볼륨 줄은 S6 볼륨 시트를 열어요.
 */
@Composable
private fun SoundCard(
    alarm: Alarm,
    onOpenDetail: (EditDetail) -> Unit,
    onOpenSheet: (EditSheet) -> Unit,
    onVibrate: (Boolean) -> Unit,
) {
    MorningSettingsCard(title = stringResource(R.string.edit_card_sound)) {
        val soundOn = alarm.soundId != Alarm.SILENT_SOUND_ID
        MorningSettingRow(
            label = stringResource(R.string.edit_sound),
            value = if (soundOn) stringResource(SoundNames.ringtone(Ringtones.find(alarm.soundId).id)) else offValue(),
            // 알람음은 토글 없이 '>'로 들어가서 골라요. S5에 '사용 안 함'은 없어요(11-19). 시험 알람 F(진동만)만 '사용 안 함'으로 보여요.
            state = SettingRowState.Navigate,
            onCheckedChange = {},
            onClick = { onOpenDetail(EditDetail.Sound) },
        )
        MorningSettingRow(
            label = stringResource(R.string.edit_volume_title),
            value = volumeValue(alarm),
            state = SettingRowState.Navigate,
            onCheckedChange = {},
            onClick = { onOpenSheet(EditSheet.Volume) },
        )
        MorningSettingRow(
            label = stringResource(R.string.edit_vibration_title),
            value = null,
            state = onOff(alarm.vibrate),
            onCheckedChange = onVibrate,
            modifier = EditToggleRowHeight,
        )
    }
}

/** ISS-200: 편집 카드 줄은 토글만 있어도 피그마 S0(`1455:34591`)처럼 `size/row-tall` 54예요. */
private val EditToggleRowHeight = Modifier.heightIn(min = MorningDimens.sizeRowTall)

/** 꺼진 줄의 값 글자. 고른 것처럼 보이는 값을 남기지 않아요. */
@Composable
private fun offValue(): String = stringResource(R.string.edit_off_value)

private fun onOff(on: Boolean) = if (on) SettingRowState.On else SettingRowState.Off

/** 저장 경고 창 S0-2, S0-3(TSK-220). 왼쪽은 그냥 저장, 오른쪽(파란 기본 버튼)은 저장하고 고칠 곳 열기예요. */
@Composable
private fun SaveWarningDialog(warning: SaveWarning, actions: EditActions) {
    val ids = when (warning) {
        SaveWarning.AlarmsSilenced -> listOf(
            R.string.edit_warn_silenced_title,
            R.string.edit_warn_silenced_message,
            R.string.edit_warn_silenced_save,
            R.string.edit_warn_silenced_fix,
        )
        SaveWarning.CannotDismiss -> listOf(
            R.string.edit_warn_dismiss_title,
            R.string.edit_warn_dismiss_message,
            R.string.edit_warn_dismiss_save,
            R.string.edit_warn_dismiss_fix,
        )
    }
    val texts = ids.map { stringResource(it) }
    MorningDialog(
        title = texts[0],
        message = texts[1],
        dismissLabel = texts[2],
        confirmLabel = texts[3],
        onDismiss = { actions.onSaveAnyway(false) },
        onConfirm = { actions.onSaveAnyway(true) },
        onDismissRequest = actions.onCloseSaveWarning,
        // 피그마 S0-2 `1153:15051`, S0-3 `1153:15343`: 제목 위 ⚠️(ISS-155).
        emoji = "⚠️",
    )
}
