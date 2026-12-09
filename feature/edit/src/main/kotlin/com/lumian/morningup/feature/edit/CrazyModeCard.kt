package com.lumian.morningup.feature.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import com.lumian.morningup.core.designsystem.component.MorningButton
import com.lumian.morningup.core.designsystem.component.MorningButtonStyle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import com.lumian.morningup.core.designsystem.component.MorningSheetHeader
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.component.MorningSettingRow
import com.lumian.morningup.core.designsystem.component.MorningValueSwitchRow
import com.lumian.morningup.core.designsystem.component.SettingRowState
import com.lumian.morningup.core.designsystem.component.ValueSwitchType
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.CrazyMode
import com.lumian.morningup.core.model.LabSettings
import com.lumian.morningup.core.model.TrickSpeed

/** 테스트에서 지연 해제 '지연 시간' 줄 +, - 버튼을 찾는 이름표 앞부분. */
const val ZOMBIE_COUNT_TAG = "zombieCount"

/**
 * 기상 미션 카드의 캐치미, 지연 해제 줄(결정 272, 피그마 `1970:47685`). 옛 Crazy Mode 카드(결정 207, 212, 213, 216)는 없앴고
 * 줄만 미션 칸 바로 아래로 옮겼어요. 두 줄 모두 이름 아래 설명 한 줄, 오른쪽 값 + >(FB-07). 켜도 꺼도 설명이 보여요.
 * 누르면 S1-9A 캐치미, S1-8A 지연 해제 시트. 끄기는 시트 안 '안 함'이에요. 결정 271: 구독 없이 켜고 써요.
 */
@Composable
internal fun CrazyRows(alarm: Alarm, lab: LabSettings, actions: EditActions, onOpenSheet: (EditSheet) -> Unit) {
    MorningSettingRow(
        label = stringResource(R.string.edit_catch_me),
        description = stringResource(R.string.edit_catch_me_desc),
        value = if (lab.trickEnabled) {
            stringResource(R.string.edit_catch_me_level, catchMeLevel(lab.trickSpeed))
        } else {
            stringResource(R.string.edit_none)
        },
        state = SettingRowState.Navigate,
        onCheckedChange = {},
        onClick = {
            actions.onOpenCrazySheet(CrazySheetKind.CatchMe)
            onOpenSheet(EditSheet.CatchMe)
        },
    )
    MorningSettingRow(
        label = stringResource(R.string.edit_zombie),
        description = stringResource(R.string.edit_zombie_desc),
        value = if (alarm.crazy.normalized().releaseDelayOn) {
            stringResource(R.string.edit_seconds, alarm.crazy.normalized().releaseDelaySeconds)
        } else {
            stringResource(R.string.edit_none)
        },
        state = SettingRowState.Navigate,
        onCheckedChange = {},
        onClick = {
            actions.onOpenCrazySheet(CrazySheetKind.Zombie)
            onOpenSheet(EditSheet.Zombie)
        },
    )
}

/**
 * 캐치미 '레벨 n'(결정 217, 218): 레벨 1 = 140ms에서 레벨 10 = 50ms까지 10ms씩. 저장된 빠르기가 140ms보다 느리면
 * (옛 처음 값 1250ms 등) 레벨 1이에요.
 */
internal fun catchMeLevel(speed: TrickSpeed): Int =
    ((CATCH_ME_SLOWEST_MILLIS - speed.millis) / CATCH_ME_STEP_MILLIS + 1).coerceIn(1, CATCH_ME_MAX_LEVEL)

/** 레벨 n의 빠르기(레벨 1 = 140ms, 10 = 50ms). */
internal fun catchMeSpeed(level: Int): TrickSpeed =
    TrickSpeed.ofMillis(CATCH_ME_SLOWEST_MILLIS - (level.coerceIn(1, CATCH_ME_MAX_LEVEL) - 1) * CATCH_ME_STEP_MILLIS)

internal const val MAX_CATCH_ME_LEVEL = 10

private const val CATCH_ME_SLOWEST_MILLIS = 140
private const val CATCH_ME_STEP_MILLIS = 10
private const val CATCH_ME_MAX_LEVEL = 10

/**
 * S1-8A 지연 해제 시트(피그마 `1974:40749`, FB-07, 결정 262~264, 274): 머리(제목 + X), 예제 칸, '지연 시간' 카운터
 * ('안 함', 5~30초, 5초씩), 아래 '미리보기'와 '선택 완료'. '안 함'이면 - 는 흐려요.
 * 옛 좀비모드(W3 다시 묻기)는 쓰지 않아요(DB v11에서 모두 꺼짐).
 */
@Composable
internal fun ZombieSheetContent(draft: CrazySheetDraft, actions: EditActions, onDone: () -> Unit) {
    // TSK-501: 시트 안 임시 값을 그려요. '선택 완료'를 눌러야 알람에 들어가요.
    val seconds = draft.releaseDelaySeconds
    val on = seconds > 0
    CrazySheetFrame(
        title = stringResource(R.string.edit_zombie),
        example = { ZombieExample() },
        onPreview = { actions.onZombiePreview(seconds) },
        onSelect = onDone,
    ) {
        val label = stringResource(R.string.edit_release_delay_label)
        MorningValueSwitchRow(
            label = label,
            value = if (on) stringResource(R.string.edit_seconds, seconds) else stringResource(R.string.edit_none),
            type = ValueSwitchType.Count,
            canDecrease = on,
            canIncrease = seconds < CrazyMode.RELEASE_DELAY_MAX,
            onDecrease = { actions.onReleaseDelayStep(-1) },
            onIncrease = { actions.onReleaseDelayStep(1) },
            decreaseDescription = stringResource(R.string.edit_mission_decrease, label),
            increaseDescription = stringResource(R.string.edit_mission_increase, label),
            tag = ZOMBIE_COUNT_TAG,
        )
    }
}

/** S1-9A 캐치미 시트(피그마 `1974:41092`, TSK-450 V7, 결정 274): '레벨' 카운터('안 함', 레벨 1~10), '미리보기'와 '선택 완료'. */
@Composable
internal fun CatchMeSheetContent(draft: CrazySheetDraft, actions: EditActions, onDone: () -> Unit) {
    // TSK-501: 시트 안 임시 값을 그려요. 미리보기도 이 값으로 해요.
    val on = draft.trickEnabled
    val level = catchMeLevel(draft.trickSpeed)
    CrazySheetFrame(
        title = stringResource(R.string.edit_catch_me),
        example = { CatchMeExample() },
        onPreview = { actions.onTrickPreview(draft.trickSpeed.takeIf { on }) },
        onSelect = onDone,
    ) {
        val label = stringResource(R.string.edit_catch_me_level_label)
        MorningValueSwitchRow(
            label = label,
            value = if (on) stringResource(R.string.edit_catch_me_level, level) else stringResource(R.string.edit_none),
            type = ValueSwitchType.Count,
            canDecrease = on,
            canIncrease = !on || level < MAX_CATCH_ME_LEVEL,
            onDecrease = { actions.onCatchMeStep(-1) },
            onIncrease = { actions.onCatchMeStep(1) },
            decreaseDescription = stringResource(R.string.edit_mission_decrease, label),
            increaseDescription = stringResource(R.string.edit_mission_increase, label),
            tag = CATCH_ME_LEVEL_TAG,
        )
    }
}

/** 테스트에서 캐치미 '레벨' 줄 +, - 버튼을 찾는 이름표 앞부분. */
const val CATCH_ME_LEVEL_TAG = "catchMeLevel"

private val ExampleHeight = 160.dp

/**
 * 캐치미, 지연 해제 시트 틀(S1-8A `1974:40749`, S1-9A `1974:41092`, 결정 273, 274): 미션 시트처럼 머리는 제목과 X(PLUS+ 없음),
 * 아래 12에 예제 칸(`background/raised`, `radius/tile`, 높이 160), 20 아래 줄들, 28 아래 '미리보기'(Soft, 106)와
 * '선택 완료'(기본 버튼). 1차 출시는 무료라 '14일간 무료 체험하기'는 없어요(결정 271).
 * +, - 는 시트 안 임시 값만 바꿔요. '선택 완료'를 눌러야 편집 중인 알람에 들어가고(알람 '저장' 때 함께 저장돼요),
 * X, 밖 누르기, 뒤로 가기로 닫으면 버려요. 미션 시트와 같아요(TSK-501).
 */
@Composable
private fun CrazySheetFrame(
    title: String,
    example: @Composable () -> Unit,
    onPreview: () -> Unit,
    onSelect: () -> Unit,
    rows: @Composable ColumnScope.() -> Unit,
) {
    // 12-05 FB-06-3: 머리와 첫 항목(예제 칸) 사이 12. 미션 시트와 같은 머리예요.
    MorningSheetHeader(title = title, modifier = Modifier.padding(bottom = MorningDimens.space12))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(ExampleHeight)
            // 피그마 example box: `background/raised`, 모서리 `radius/tile`, 넘치는 그림은 잘라요(ISS-170).
            .clip(RoundedCornerShape(MorningDimens.radiusTile))
            .background(MorningTheme.colors.backgroundRaised),
        contentAlignment = Alignment.Center,
    ) { example() }
    // 피그마 `1974:40749`: 예제 칸 아래 8 + 줄 위 12 = 20, 줄 아래 8 + 버튼 줄 위 20 = 28.
    Spacer(Modifier.height(MorningDimens.space20))
    Column(verticalArrangement = Arrangement.spacedBy(MorningDimens.space8), content = rows)
    Spacer(Modifier.height(MorningDimens.space28))
    // 버튼 줄은 시트 판 밖으로 8씩 넓혀 양옆 16, 미리보기 106 + 선택 완료(미션 시트 S1-3A `1218:20928`과 같음).
    Row(
        modifier = Modifier.fillMaxWidth().bleed(FooterBleed),
        horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8),
    ) {
        MorningButton(
            text = stringResource(R.string.edit_crazy_preview),
            onClick = onPreview,
            style = MorningButtonStyle.Soft,
            modifier = Modifier.width(PreviewButtonWidth),
        )
        MorningButton(
            text = stringResource(R.string.edit_mission_select),
            onClick = onSelect,
            modifier = Modifier.weight(1f),
        )
    }
}
