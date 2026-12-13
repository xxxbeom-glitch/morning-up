package com.lumian.morningup.feature.edit

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.lumian.morningup.core.designsystem.component.MorningButton
import com.lumian.morningup.core.designsystem.component.MorningSheetHeader
import com.lumian.morningup.core.designsystem.component.MorningButtonStyle
import com.lumian.morningup.core.designsystem.component.MorningDayChip
import com.lumian.morningup.core.designsystem.component.MorningMessageHost
import com.lumian.morningup.core.designsystem.component.MorningMissionCheck
import com.lumian.morningup.core.designsystem.component.MorningRadioRow
import com.lumian.morningup.core.designsystem.component.MorningToast
import com.lumian.morningup.core.designsystem.component.MorningTopBar
import com.lumian.morningup.core.designsystem.component.MorningValueSwitchRow
import com.lumian.morningup.core.designsystem.component.ValueSwitchType
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningLightArea
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.MissionSetting
import com.lumian.morningup.core.model.MissionType
import com.lumian.morningup.core.model.mission.QuizCategory
import com.lumian.morningup.core.ui.AlarmText
import com.lumian.morningup.core.ui.alarmResources
import kotlinx.coroutines.delay

/** 이름표(테스트용). 카드는 `"$MISSION_CARD_TAG${type.name}"`. */
const val MISSION_CARD_TAG = "missionCard"
const val SHEET_LEVEL_TAG = "sheetLevel"
const val SHEET_SPEED_TAG = "sheetSpeed"
const val SHEET_COUNT_TAG = "sheetCount"

/** 피그마 Mission Card: 높이 88(안쪽 16 + 56), 썸네일 56 모서리 12, 카드 사이 8. */
/** 이름과 설명 사이(데모와 같음). */
private val NameGap = MorningDimens.space2
private val ThumbSize = 56.dp
internal val PreviewButtonWidth = 106.dp
private const val DISABLED_ALPHA = 0.45f

/**
 * S1-2 미션 고르기(전체 화면 페이지). 고른 미션이 고른 순서대로 위로 올라가고, 해제하면 원래 자리로 돌아가요.
 * 카드나 체크 원을 누르면 그 미션 설정 시트가 열려요. 3개를 골랐거나 흔들기 센서가 없으면 그 카드는 누를 수 없어요.
 */
@Composable
fun MissionPickPage(state: EditUiState, actions: EditActions, modifier: Modifier = Modifier) {
    val colors = MorningTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.backgroundBase)
            // 아래에 깔린 S0이 눌리지 않게 막아요.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
    ) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            MorningTopBar(
                title = stringResource(R.string.edit_mission),
                onBack = actions.onCloseDetail,
                backContentDescription = stringResource(R.string.edit_back),
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = MorningDimens.layoutScreenMargin,
                    end = MorningDimens.layoutScreenMargin,
                    top = MorningDimens.space16,
                    bottom = MorningDimens.space32,
                ),
                verticalArrangement = Arrangement.spacedBy(MorningDimens.space8),
            ) {
                // 맨 위 '사용 안 함'. 누르면 고른 미션을 모두 비워요(미션 없는 알람).
                item(key = "off") {
                    MorningRadioRow(
                        label = stringResource(R.string.edit_off_value),
                        selected = !state.hasMissions,
                        onClick = { actions.onMissions(false) },
                        modifier = Modifier
                            .background(colors.backgroundElevated, RoundedCornerShape(MorningDimens.radiusTile)),
                    )
                }
                items(state.missionOrder, key = { it.name }) { type ->
                    val setting = state.draft.missions.firstOrNull { it.type == type }
                    MissionCard(
                        type = type,
                        selected = setting,
                        enabled = state.canOpen(type),
                        onClick = { actions.onOpenMissionSheet(type) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
        // 미션 설정 시트는 편집 화면(EditScreen)이 이 페이지 위에 띄워요.
    }
}

/** 미션 카드 한 장. [showCheck]가 false면 오른쪽 체크 원을 그리지 않아요(미션 확인용 앱 목록). */
@Composable
internal fun MissionCard(
    type: MissionType,
    selected: MissionSetting?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showCheck: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(MorningDimens.space16),
    thumbGap: Dp = MorningDimens.space12,
    /** 고른 카드 서브 글을 설정 값 대신 이 글로(첫 실행 O4-4, 12-04 메모 3). */
    selectedText: String? = null,
    /** 서브 글 줄 수. 첫 실행 O4-4는 두 줄까지(TSK-463 6번, '난이도는 알람을 만든 뒤…'가 잘리지 않게). */
    textMaxLines: Int = 1,
) {
    val colors = MorningTheme.colors
    val typography = MorningTheme.typography
    val name = AlarmText.missionName(alarmResources(), type)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("$MISSION_CARD_TAG${type.name}")
            .semantics { this.selected = selected != null }
            .morningClickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .background(colors.backgroundElevated, RoundedCornerShape(MorningDimens.radiusTile))
            .padding(contentPadding)
            .alpha(if (enabled) 1f else DISABLED_ALPHA),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(thumbOf(type)),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(ThumbSize).clip(MissionThumbShape),
        )
        Spacer(Modifier.width(thumbGap))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, style = typography.bodyMediumStrong, color = colors.textPrimary)
            Spacer(Modifier.height(NameGap))
            Text(
                text = selected?.let { selectedText ?: missionValue(it) } ?: stringResource(descriptionOf(type)),
                style = typography.bodySmall,
                color = colors.textSecondary,
                maxLines = textMaxLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (showCheck) {
            Spacer(Modifier.width(MorningDimens.space12))
            MorningMissionCheck(selected = selected != null)
        }
    }
}

/** 고른 카드 설명 줄: '1단계, 속도 1, 10문제', '1단계, 3문제', '10번'. */
@Composable
internal fun missionValue(setting: MissionSetting): String = when (setting.type) {
    MissionType.DropWords -> stringResource(
        R.string.edit_mission_value_drop_words,
        setting.level,
        setting.speed,
        setting.count,
    )
    MissionType.PopQuiz -> if (setting.allQuizCategories) {
        stringResource(R.string.edit_mission_value_questions, setting.level, setting.count)
    } else {
        stringResource(
            R.string.edit_mission_value_questions_category,
            setting.level,
            setting.count,
            AlarmText.quizCategories(alarmResources(), setting.quizCategories),
        )
    }
    MissionType.QuickMath -> stringResource(R.string.edit_mission_value_questions, setting.level, setting.count)
    MissionType.ShakeShake -> stringResource(R.string.edit_mission_value_shakes, setting.count)
}

/**
 * S1-3~S1-7 설정 시트 내용. 제목은 미션 이름, 줄은 값 넘기기 줄, 아래 '미리보기'(Soft, 폭 106)와
 * '선택 완료'(안 고른 미션) 또는 '선택 해제'(고른 미션, Secondary).
 * [onStart]가 있으면(미션 확인용 앱) 버튼은 '시작하기' 하나예요.
 */
@Composable
internal fun MissionSheetContent(sheet: MissionSheet, actions: EditActions, onStart: (() -> Unit)? = null) {
    val setting = sheet.setting
    val typography = MorningTheme.typography
    // 피그마 S1-3A~S1-6A(ISS-154): 제목 `Title/Large`와 오른쪽 X 원(시트 공통 Sheet Header). 머리 아래 16에 예제 칸.
    MorningSheetHeader(
        title = AlarmText.missionName(alarmResources(), setting.type),
        // 12-05 FB-06-3: 머리와 첫 항목(예제 칸) 사이 12.
        modifier = Modifier.padding(bottom = MorningDimens.space12),
    )
    // 결정 87: 머리 아래 예제 영역(피그마 size/example-h: 수학, 단어 184, 퀴즈 160, 흔들기 240). 미션 화면을 줄인 예제가 움직여요(11-18 사용자 지시).
    // 결정 276, ISS-233: 칸 바탕까지 라이트로 감싸야 다크 시트에서도 피그마 Light 고정 칸과 같아요.
    MorningLightArea {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(exampleHeight(setting.type))
                .clip(RoundedCornerShape(MorningDimens.radiusTile))
                .background(MorningTheme.colors.backgroundRaised)
                .testTag(SHEET_EXAMPLE_TAG),
        ) {
            MissionExample(
                type = setting.type,
                level = setting.level,
                speed = setting.speed,
                count = setting.count,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
    Spacer(Modifier.height(MorningDimens.space16))
    // ISS-075(피그마 S1-5A `1218:21082`, 결정 227, 245): 드럼롤 대신 카운터 줄을 위아래로. 줄 사이 16. 설명 글 없음.
    MissionCounters(missionWheelsOf(setting, actions))
    if (setting.type == MissionType.PopQuiz) {
        QuizCategoryRow(setting.quizCategories, actions.onQuizCategory)
    }
    Spacer(Modifier.height(MorningDimens.space24))
    if (onStart != null) {
        MorningButton(
            text = stringResource(R.string.edit_mission_start),
            onClick = onStart,
            modifier = Modifier.fillMaxWidth().bleed(FooterBleed),
        )
        return
    }
    // 피그마 S1-6A `1290:29174`: 버튼 줄은 시트 좌우 16(미리보기 106, 선택 완료 214, ISS-201).
    Row(
        modifier = Modifier.fillMaxWidth().bleed(FooterBleed),
        horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8),
    ) {
        MorningButton(
            text = stringResource(R.string.edit_mission_preview),
            onClick = { actions.onPreview(listOf(setting)) },
            style = MorningButtonStyle.Soft,
            modifier = Modifier.width(PreviewButtonWidth),
        )
        if (sheet.selected) {
            MorningButton(
                text = stringResource(R.string.edit_mission_deselect),
                onClick = actions.onDeselectMission,
                style = MorningButtonStyle.Secondary,
                modifier = Modifier.weight(1f),
            )
        } else {
            MorningButton(
                text = stringResource(R.string.edit_mission_select),
                onClick = actions.onConfirmMission,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * Pop Quiz '분야' 줄(TSK-284, 시안 S1-6). 제목 오른쪽에 '전체' 또는 'n개 골랐어요', 아래 '전체' 칩과 분야 칩 7개가 Day Chip으로 한 줄 4개씩 놓여요.
 * 마지막 하나를 빼려 하면 빠지지 않고 토스트 '분야를 하나 이상 골라 주세요'.
 */
@Composable
private fun QuizCategoryRow(selected: Set<QuizCategory>, onToggle: (QuizCategory?) -> Unit) {
    val colors = MorningTheme.colors
    val typography = MorningTheme.typography
    val all = selected.containsAll(MissionSetting.ALL_QUIZ_CATEGORIES)
    var minNotice by remember { mutableIntStateOf(0) }
    LaunchedEffect(minNotice) {
        if (minNotice > 0) {
            delay(CATEGORY_NOTICE_MILLIS)
            minNotice = 0
        }
    }
    Box(Modifier.zIndex(1f).testTag(SHEET_CATEGORY_TAG)) {
        Column(Modifier.padding(top = MorningDimens.space16)) {
            // 피그마 S1-6A: '분야' 줄 오른쪽에는 글이 없어요(ISS-154).
            // 12-05 FB-12: 난이도, 문제 수 이름과 같은 글자 단계(Body/Medium, text/primary, 시안 1855:33346).
            Text(
                text = stringResource(R.string.edit_mission_category),
                style = typography.bodyMedium,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(MorningDimens.space12))
            // 피그마 S1-6A `chips`(1290:29305): Day Chip 한 줄 4개(칸 폭을 나눠 72), 사이 8, 줄 사이 8(ISS-128).
            val chips = listOf<QuizCategory?>(null) + QuizCategory.entries
            Column(verticalArrangement = Arrangement.spacedBy(MorningDimens.space8)) {
                chips.chunked(QUIZ_CHIPS_PER_ROW).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8),
                    ) {
                        row.forEach { category ->
                            MorningDayChip(
                                label = if (category == null) {
                                    stringResource(R.string.edit_mission_category_all)
                                } else {
                                    stringResource(AlarmText.quizCategoryRes(category))
                                },
                                selected = if (category == null) all else category in selected,
                                onClick = {
                                    if (category == null) {
                                        onToggle(null)
                                    } else if (MissionSetting.toggleQuizCategory(selected, category) == null) {
                                        minNotice++
                                    } else {
                                        onToggle(category)
                                    }
                                },
                                modifier = Modifier.width(QuizChipWidth),
                            )
                        }
                    }
                }
            }
        }
        MorningMessageHost(
            message = minNotice.takeIf { it > 0 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = CategoryNoticeOffset),
        ) {
            MorningToast(text = stringResource(R.string.edit_mission_category_min))
        }
    }
}

private const val CATEGORY_NOTICE_MILLIS = 2_000L

/** 피그마 S1-6A `1290:29174` 분야 칩: 폭 72 고정, 사이 8, 왼쪽 정렬. 넓은 폰에서도 늘어나지 않아요(ISS-128). */
private val QuizChipWidth = 72.dp

/** 피그마 S1-6A 분야 칩 한 줄 개수(`row 1`, `row 2`). */
private const val QUIZ_CHIPS_PER_ROW = 4

private val CategoryNoticeOffset = 64.dp
const val SHEET_CATEGORY_TAG = "missionSheetCategory"

/** 미션 섬네일 모서리. 피그마 Mission Card, Mission List Row thumb는 `radius/chip` 10이에요. */
internal val MissionThumbShape = RoundedCornerShape(MorningDimens.radiusChip)

/** 미션 섬네일 도형 아이콘(TSK-233, 벡터). Light와 Dark 모두 같은 그림이에요. */
internal fun thumbOf(type: MissionType): Int = when (type) {
    MissionType.DropWords -> R.drawable.mission_thumb_drop_words
    MissionType.PopQuiz -> R.drawable.mission_thumb_pop_quiz
    MissionType.QuickMath -> R.drawable.mission_thumb_quick_math
    MissionType.ShakeShake -> R.drawable.mission_thumb_shake_shake
}

internal fun descriptionOf(type: MissionType): Int = when (type) {
    MissionType.DropWords -> R.string.edit_mission_desc_drop_words
    MissionType.PopQuiz -> R.string.edit_mission_desc_pop_quiz
    MissionType.QuickMath -> R.string.edit_mission_desc_quick_math
    MissionType.ShakeShake -> R.string.edit_mission_desc_shake_shake
}

/** 미션 설정 시트 예제 영역 높이(피그마 size/example-h 184, 퀴즈 S1-6A `1290:29291` 160, 흔들기 240, ISS-116). */
private val ExampleAreaHeight = 184.dp
private val QuizExampleHeight = 160.dp
private val ShakeExampleHeight = 240.dp

private fun exampleHeight(type: MissionType) = when (type) {
    MissionType.ShakeShake -> ShakeExampleHeight
    MissionType.PopQuiz -> QuizExampleHeight
    MissionType.QuickMath, MissionType.DropWords -> ExampleAreaHeight
}

/** 미션 설정 카운터 한 줄: 이름, 고를 수 있는 값 [range], 지금 값 [value], 숫자 뒤 [unit]. */
internal data class MissionWheel(
    val label: Int,
    val unit: Int,
    val range: IntRange,
    val value: Int,
    val tag: String,
    val onDelta: (Int) -> Unit,
)

/** 미션 종류마다 보여 줄 카운터 줄: 흔들기는 횟수만, Drop Words는 난이도, 속도, 단어 수, 나머지는 난이도와 문제 수. */
internal fun missionWheelsOf(setting: MissionSetting, actions: EditActions): List<MissionWheel> {
    val range = MissionSetting.rangeOf(setting.type)
    val level = MissionWheel(
        R.string.edit_mission_level,
        R.string.edit_mission_unit_level,
        range.levels,
        setting.level,
        SHEET_LEVEL_TAG,
        actions.onMissionLevel,
    )
    val speed = MissionWheel(
        R.string.edit_mission_speed,
        R.string.edit_mission_unit_level,
        MissionSetting.SPEEDS,
        setting.speed,
        SHEET_SPEED_TAG,
        actions.onMissionSpeed,
    )
    val (countLabel, countUnit) = when (setting.type) {
        MissionType.DropWords -> R.string.edit_mission_words to R.string.edit_mission_unit_words
        MissionType.ShakeShake -> R.string.edit_mission_shakes to R.string.edit_mission_unit_shakes
        MissionType.PopQuiz, MissionType.QuickMath ->
            R.string.edit_mission_questions to R.string.edit_mission_unit_questions
    }
    val count = MissionWheel(
        countLabel,
        countUnit,
        range.counts,
        setting.count,
        SHEET_COUNT_TAG,
        actions.onMissionCount,
    )
    return when (setting.type) {
        MissionType.ShakeShake -> listOf(count)
        MissionType.DropWords -> listOf(level, speed, count)
        MissionType.PopQuiz, MissionType.QuickMath -> listOf(level, count)
    }
}

/**
 * 카운터 줄을 위아래로(피그마 S1-5A `1218:21082`, ISS-075). 값은 '1단계', '1개'처럼 숫자와 단위를 붙여 보여요.
 * 끝 값에서는 그쪽 버튼이 막혀요. 액션은 증감이라 ±1을 보내요.
 */
@Composable
private fun MissionCounters(wheels: List<MissionWheel>) {
    // 카운터 줄 사이 4(12-05 FB-06-3: 모든 시트 머리-항목 12, 항목 사이 4).
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(MorningDimens.space4)) {
        wheels.forEach { wheel ->
            val label = stringResource(wheel.label)
            MorningValueSwitchRow(
                label = label,
                value = wheel.value.toString() + stringResource(wheel.unit),
                type = ValueSwitchType.Count,
                canDecrease = wheel.value > wheel.range.first,
                canIncrease = wheel.value < wheel.range.last,
                onDecrease = { wheel.onDelta(-1) },
                onIncrease = { wheel.onDelta(1) },
                decreaseDescription = stringResource(R.string.edit_mission_decrease, label),
                increaseDescription = stringResource(R.string.edit_mission_increase, label),
                tag = wheel.tag,
            )
        }
    }
}

const val SHEET_EXAMPLE_TAG = "missionSheetExample"
