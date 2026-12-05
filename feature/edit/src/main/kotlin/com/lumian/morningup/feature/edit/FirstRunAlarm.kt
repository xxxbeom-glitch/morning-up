package com.lumian.morningup.feature.edit

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.lumian.morningup.core.designsystem.component.MorningMissionCheck
import com.lumian.morningup.core.designsystem.component.MorningOnboardingPage
import com.lumian.morningup.core.designsystem.component.MorningOnboardingTitle
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.MissionType

/** O4-4 카드 순서(기획 O4-4). */
private val FIRST_RUN_MISSIONS =
    listOf(MissionType.QuickMath, MissionType.PopQuiz, MissionType.DropWords, MissionType.ShakeShake)

const val FIRST_RUN_NEXT_TAG = "firstRunNext"
const val FIRST_RUN_SKIP_TAG = "firstRunSkip"
const val FIRST_RUN_MISSION_NONE_TAG = "firstRunMissionNone"

/**
 * 첫 알람 만들기(결정 191, 피그마 확정 `1 온보딩`: O4-1 → O4-1a → O4-3 → O4-4).
 * O4-1 '다음'에서 [needsNotificationCard]가 true면 [notificationCard](O4-1a)를 띄우고, 카드가 닫히면 O4-3으로 가요.
 * 끝나면(완료로 저장, 또는 건너뛰기) [onFinished]. [demo](첫 실행 확인용 앱)면 저장하지 않아요.
 */
@Composable
fun FirstRunAlarmRoute(
    onFinished: (FirstRunExit) -> Unit,
    needsNotificationCard: () -> Boolean,
    notificationCard: @Composable (onDone: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    demo: Boolean = false,
    viewModel: FirstRunViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showCard by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.exit) { state.exit?.let(onFinished) }
    // 위쪽 뒤로가기는 없어요(D75). 폰 뒤로 가기는 앞 단계로, O4-1에서는 그대로 앱을 나가요.
    BackHandler(enabled = state.step != FirstRunStep.Time) { viewModel.back() }
    FirstRunAlarmScreen(
        state = state,
        actions = FirstRunActions(
            onTime = viewModel::setTime,
            onSound = viewModel::setSound,
            onMission = viewModel::setMission,
            onNext = {
                if (state.step == FirstRunStep.Time && needsNotificationCard()) {
                    showCard = true
                } else {
                    viewModel.next(save = !demo)
                }
            },
            onSkip = viewModel::skip,
        ),
        modifier = modifier,
    )
    if (showCard) {
        notificationCard {
            showCard = false
            viewModel.next(save = !demo)
        }
    }
}

/** 첫 알람 화면이 부르는 동작. */
data class FirstRunActions(
    val onTime: (Int, Int) -> Unit = { _, _ -> },
    val onSound: (String) -> Unit = {},
    val onMission: (MissionType?) -> Unit = {},
    val onNext: () -> Unit = {},
    val onSkip: () -> Unit = {},
)

/** O4-1, O4-3, O4-4 한 장. 온보딩 공통 틀(그라데이션, 가운데 제목, 아래 주 버튼과 '건너뛰기') 안에 단계별 내용을 그려요. */
@Composable
fun FirstRunAlarmScreen(state: FirstRunUiState, actions: FirstRunActions, modifier: Modifier = Modifier) {
    val timeInput = remember { TimeInputState() }
    val step = state.step
    MorningOnboardingPage(
        primaryLabel = stringResource(if (step.next == null) R.string.first_run_done else R.string.first_run_next),
        onPrimary = actions.onNext,
        subLabel = stringResource(R.string.first_run_skip),
        onSub = actions.onSkip,
        primaryEnabled = state.canGoNext,
        primaryTag = FIRST_RUN_NEXT_TAG,
        subTag = FIRST_RUN_SKIP_TAG,
        modifier = modifier.finishTimeInputOnOutsideTap(timeInput),
    ) {
        MorningOnboardingTitle(stringResource(titleOf(step)))
        when (step) {
            FirstRunStep.Time -> TimeStep(state.draft, actions.onTime, timeInput)
            FirstRunStep.Sound -> {
                Spacer(Modifier.height(JukeboxTopGap))
                FirstRunJukebox(selectedId = state.draft.soundId, onSelect = actions.onSound)
            }
            FirstRunStep.Mission -> MissionStep(state, actions.onMission)
        }
    }
}

private fun titleOf(step: FirstRunStep): Int = when (step) {
    FirstRunStep.Time -> R.string.first_run_time_title
    FirstRunStep.Sound -> R.string.first_run_sound_title
    FirstRunStep.Mission -> R.string.first_run_mission_title
}

/** O4-1(피그마 `1479:12470`): 알람 편집과 같은 드럼롤. 선택 띠는 `surface/card` 60%, 아래 안내 글은 없어요. */
@Composable
private fun TimeStep(alarm: Alarm, onTime: (Int, Int) -> Unit, input: TimeInputState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = MorningDimens.space16, end = MorningDimens.space16, top = TimeTopGap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 피그마 Picker Band `surface/card` 100%(`1483:49523`, ISS-121).
        TimeWheels(alarm, onTime, input)
    }
}

/**
 * O4-4(피그마 `1479:12523`): 미션 카드 4장과 '미션 없이'. 하나만 골라요. 제목 아래 24, 카드 사이 8.
 * 흔들기 센서가 없으면 Shake Shake는 흐리고 누르면 안내 토스트.
 */
@Composable
private fun ColumnScope.MissionStep(state: FirstRunUiState, onSelect: (MissionType?) -> Unit) {
    val context = LocalContext.current
    val noSensor = stringResource(R.string.first_run_mission_no_sensor)
    LazyColumn(
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(
            start = MorningDimens.space16,
            end = MorningDimens.space16,
            top = MorningDimens.space24,
            bottom = MorningDimens.space16,
        ),
        verticalArrangement = Arrangement.spacedBy(MorningDimens.space8),
    ) {
        items(FIRST_RUN_MISSIONS, key = { it.name }) { type ->
            val usable = type != MissionType.ShakeShake || state.shakeAvailable
            Box {
                MissionCard(
                    type = type,
                    selected = state.draft.missions.firstOrNull { it.type == type },
                    enabled = usable,
                    onClick = { onSelect(type) },
                    contentPadding = CardPadding,
                    selectedText = stringResource(R.string.first_run_mission_later),
                    textMaxLines = 2,
                )
                if (!usable) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { Toast.makeText(context, noSensor, Toast.LENGTH_SHORT).show() },
                    )
                }
            }
        }
        item(key = "none") {
            NoMissionCard(selected = state.missionPicked && state.mission == null, onClick = { onSelect(null) })
        }
    }
}

/** '미션 없이' 카드: 미션 카드와 같은 틀. 썸네일 칸은 `background/raised` 칠에 X 아이콘 24. */
@Composable
private fun NoMissionCard(selected: Boolean, onClick: () -> Unit) {
    val colors = MorningTheme.colors
    val typography = MorningTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(FIRST_RUN_MISSION_NONE_TAG)
            .semantics { this.selected = selected }
            .morningClickable(role = Role.Button, onClick = onClick)
            .background(colors.backgroundElevated, RoundedCornerShape(MorningDimens.radiusTile))
            .padding(CardPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(NoMissionThumb)
                .background(colors.backgroundRaised, MissionThumbShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Lucide.X,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(MorningDimens.space24),
            )
        }
        Spacer(Modifier.width(MorningDimens.space12))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.first_run_mission_none),
                style = typography.bodyMediumStrong,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(NoMissionNameGap))
            Text(
                text = stringResource(R.string.first_run_mission_none_desc),
                style = typography.bodySmall,
                color = colors.textSecondary,
            )
        }
        Spacer(Modifier.width(MorningDimens.space12))
        MorningMissionCheck(selected = selected)
    }
}

/** 피그마 O4-1 `1479:12470`: 드럼롤이 제목 아래 이만큼(y 250). 드럼롤 칸 안쪽 여백을 뺀 값이에요. */
private val TimeTopGap = 98.dp

private val CardPadding = PaddingValues(horizontal = MorningDimens.space16, vertical = MorningDimens.space12)
private val NoMissionThumb = 56.dp
private val NoMissionNameGap = MorningDimens.space2
