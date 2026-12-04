package com.lumian.morningup.feature.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import com.composables.icons.lucide.BellRing
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.lumian.morningup.core.designsystem.component.LocalSheetDismiss
import com.lumian.morningup.core.designsystem.component.MorningButton
import com.lumian.morningup.core.designsystem.component.MorningButtonStyle
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningFixedColors
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.component.MorningPlusLabel
import com.lumian.morningup.core.designsystem.component.MorningSettingRow
import com.lumian.morningup.core.designsystem.component.MorningValueSwitchRow
import com.lumian.morningup.core.designsystem.component.SettingRowState
import com.lumian.morningup.core.designsystem.component.ValueSwitchType
import com.lumian.morningup.core.designsystem.component.plusHorizontalBrush
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningShadows
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.designsystem.theme.morningShadow
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.LabSettings
import com.lumian.morningup.core.model.TrickSpeed

/** 테스트에서 Crazy Mode 카드를 찾는 이름표. */
const val CRAZY_MODE_CARD_TAG = "crazyModeCard"

/** 테스트에서 좀비모드 '횟수' 줄 +, - 버튼을 찾는 이름표 앞부분. */
const val ZOMBIE_COUNT_TAG = "zombieCount"

private val CardBorder = 1.5.dp
private val HeaderFillHeight = 64.dp

/** 피그마 Crazy Mode 카드 제목 줄 높이. */
private val TitleLineHeight = 24.dp
private const val HEADER_FILL_ALPHA = 0.12f

/**
 * 알람 편집 Crazy Mode 카드(피그마 `1542:12814`, 결정 207, 212, 213, 216, 결정함 D88). 테두리 1.5 Plus 그라데이션,
 * 머리 64 옅은 그라데이션 칠, 제목 옆 PLUS+ 라벨(줄에는 라벨 없음). 줄은 캐치미 토글, 좀비모드 > 둘이에요.
 * 쓰지 않을 때는 줄 아래에 설명, 쓰면 설정 값을 보여요(TSK-376).
 */
@Composable
internal fun CrazyModeCard(alarm: Alarm, lab: LabSettings, actions: EditActions, onOpenSheet: (EditSheet) -> Unit) {
    val shape = RoundedCornerShape(MorningDimens.radiusCard)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .morningShadow(MorningShadows.card, shape)
            .clip(shape)
            .background(MorningTheme.colors.surfaceCard)
            .border(CardBorder, plusDiagonalBrush(), shape)
            .testTag(CRAZY_MODE_CARD_TAG),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(HeaderFillHeight)
                .background(plusHorizontalBrush(HEADER_FILL_ALPHA)),
        )
        // 피그마 `1542:12814`(TSK-433): 테두리 1.5 안쪽에서 옆 24, 위 20, 아래 16. 제목 줄 48(제목 24 + 아래 24),
        // 줄은 54 높이로 줄 사이 간격 없이 붙어요.
        Column(
            modifier = Modifier.padding(
                start = MorningDimens.layoutCardPadding + CardBorder,
                end = MorningDimens.layoutCardPadding + CardBorder,
                top = MorningDimens.space20 + CardBorder,
                bottom = MorningDimens.space16 + CardBorder,
            ),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8),
                // 제목 줄은 피그마처럼 24 높이(글자 칸만 재면 21.7이라 S24+에서 카드가 192로 낮았어요).
                modifier = Modifier
                    .padding(bottom = MorningDimens.space24)
                    .heightIn(min = TitleLineHeight),
            ) {
                Text(
                    text = stringResource(R.string.edit_crazy_mode),
                    style = MorningTheme.typography.titleMedium,
                    color = MorningTheme.colors.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                MorningPlusLabel()
            }
            // TSK-450 V7: 두 줄 모두 '값 + >'. 누르면 S1-9A 캐치미, S1-8A 좀비모드 시트. 끄기는 시트 안 '안 함'이에요.
            MorningSettingRow(
                label = stringResource(R.string.edit_catch_me),
                value = if (lab.trickEnabled) {
                    stringResource(R.string.edit_catch_me_level, catchMeLevel(lab.trickSpeed))
                } else {
                    stringResource(R.string.edit_none)
                },
                state = SettingRowState.Navigate,
                onCheckedChange = {},
                onClick = { onOpenSheet(EditSheet.CatchMe) },
            )
            MorningSettingRow(
                label = stringResource(R.string.edit_zombie),
                value = if (lab.recheckEnabled) {
                    stringResource(R.string.edit_times, alarm.wakeCheck.normalized().recheckCount)
                } else {
                    stringResource(R.string.edit_none)
                },
                state = SettingRowState.Navigate,
                onCheckedChange = {},
                onClick = { onOpenSheet(EditSheet.Zombie) },
            )
        }
    }
}

/**
 * 카드 테두리 그라데이션(ISS-151): 피그마는 왼쪽 위 보라 → 46% 남보라 → 오른쪽 아래 빨강으로 비스듬히 흘러서,
 * 왼쪽 아래가 남보라, 오른쪽이 빨강으로 보여요. 가로 그라데이션이면 위 가운데가 남보라라 달라 보였어요.
 */
private fun plusDiagonalBrush(): Brush = Brush.linearGradient(
    0f to MorningFixedColors.PlusViolet,
    PLUS_DIAGONAL_MID to MorningFixedColors.PlusIndigo,
    1f to MorningFixedColors.PlusRed,
    start = Offset.Zero,
    end = Offset.Infinite,
)

private const val PLUS_DIAGONAL_MID = 0.46f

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
 * S1-8A 좀비모드 시트(피그마 `1511:13288`, TSK-450 V7): 머리(제목 + PLUS+ + X), 예제 칸, '횟수' 카운터('안 함', 1~99번),
 * 아래 '미리보기'와 '14일간 무료 체험하기'. '안 함'이면 좀비모드(전체 설정)가 꺼지고 - 는 흐려요.
 * 피그마의 '해제 지연 시간' 줄은 숨겨요: 울림 엔진에 해제 지연 기능이 아직 없어서, 줄만 두면 값이 아무 일도 안 해요
 * (R5 결정 뒤 엔진과 같이 넣어요).
 */
@Composable
internal fun ZombieSheetContent(alarm: Alarm, lab: LabSettings, actions: EditActions, onDone: () -> Unit) {
    val count = alarm.wakeCheck.normalized().recheckCount
    val on = lab.recheckEnabled
    CrazySheetFrame(
        title = stringResource(R.string.edit_zombie),
        example = { ZombieExample() },
        onPreview = actions.onTrickPreview,
        onTrial = { onDone(); actions.onSubscribe() },
    ) {
        val label = stringResource(R.string.edit_recheck)
        MorningValueSwitchRow(
            label = label,
            value = if (on) stringResource(R.string.edit_times, count) else stringResource(R.string.edit_none),
            type = ValueSwitchType.Count,
            canDecrease = on,
            canIncrease = !on || count < EditViewModel.MAX_ZOMBIE_COUNT,
            onDecrease = { actions.onRecheckStep(-1) },
            onIncrease = { actions.onRecheckStep(1) },
            decreaseDescription = stringResource(R.string.edit_mission_decrease, label),
            increaseDescription = stringResource(R.string.edit_mission_increase, label),
            tag = ZOMBIE_COUNT_TAG,
        )
    }
}

/** S1-9A 캐치미 시트(피그마 `1511:13792`, TSK-450 V7): '레벨' 카운터('안 함', 레벨 1~10). */
@Composable
internal fun CatchMeSheetContent(lab: LabSettings, actions: EditActions, onDone: () -> Unit) {
    val on = lab.trickEnabled
    val level = catchMeLevel(lab.trickSpeed)
    CrazySheetFrame(
        title = stringResource(R.string.edit_catch_me),
        example = { CatchMeExample() },
        onPreview = actions.onTrickPreview,
        onTrial = { onDone(); actions.onSubscribe() },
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
private val ExampleButtonHeight = 40.dp
private val ExampleWideButtonHeight = 52.dp
private val FooterButtonHeight = 56.dp
private val ExampleBellSize = 32.dp

/**
 * Crazy Mode 시트 틀(S1-8A, S1-9A): 머리 줄 제목 `Title/Large` + PLUS+ 라벨 + 오른쪽 X 원, 아래 16에 예제 칸
 * (`background/base`, `radius/card`, 높이 160), 24 아래 줄들, 32 아래 '미리보기'(Soft, 폭 1)와
 * '14일간 무료 체험하기'(Plus 그라데이션, 폭 2).
 */
@Composable
private fun CrazySheetFrame(
    title: String,
    example: @Composable () -> Unit,
    onPreview: () -> Unit,
    onTrial: () -> Unit,
    rows: @Composable ColumnScope.() -> Unit,
) {
    val colors = MorningTheme.colors
    val onClose = LocalSheetDismiss.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = MorningDimens.space8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8),
    ) {
        Text(
            text = title,
            style = MorningTheme.typography.titleLarge,
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() },
        )
        MorningPlusLabel()
        Spacer(Modifier.weight(1f))
        if (onClose != null) {
            Box(
                modifier = Modifier
                    .size(MorningDimens.space32)
                    .background(colors.backgroundBase, CircleShape)
                    .morningClickable(haptic = null, role = Role.Button, onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Lucide.X,
                    contentDescription = stringResource(R.string.edit_sheet_close),
                    tint = colors.textPrimary,
                    modifier = Modifier.size(MorningDimens.iconSm),
                )
            }
        }
    }
    Spacer(Modifier.height(MorningDimens.space16))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(ExampleHeight)
            .background(colors.backgroundBase, RoundedCornerShape(MorningDimens.radiusCard)),
        contentAlignment = Alignment.Center,
    ) { example() }
    Spacer(Modifier.height(MorningDimens.space16))
    Column(verticalArrangement = Arrangement.spacedBy(MorningDimens.space8), content = rows)
    Spacer(Modifier.height(MorningDimens.space24))
    Row(horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8)) {
        MorningButton(
            text = stringResource(R.string.edit_crazy_preview),
            onClick = onPreview,
            style = MorningButtonStyle.Soft,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .weight(2f)
                .height(FooterButtonHeight)
                .clip(RoundedCornerShape(MorningDimens.radiusButton))
                .background(trialBrush())
                .morningClickable(role = Role.Button, onClick = onTrial),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.edit_crazy_trial),
                style = MorningTheme.typography.bodyMediumStrong,
                color = MorningFixedColors.White,
            )
        }
    }
}

/** 피그마 체험 버튼: 왼쪽 보라 → 가운데 깊은 남색 → 오른쪽 하늘(구독하기 T1-9 버튼 색). */
private fun trialBrush(): Brush = Brush.horizontalGradient(
    0f to MorningFixedColors.PlusButton1,
    0.4f to MorningFixedColors.PlusButton2,
    0.75f to MorningFixedColors.PlusButton3,
    1f to MorningFixedColors.PlusButton4,
)

/** 캐치미 예제: 가운데 '알람 해제' 버튼(움직임은 '미리보기'에서 봐요). */
@Composable
private fun CatchMeExample() {
    Box(
        modifier = Modifier
            .height(ExampleButtonHeight)
            .background(MorningTheme.colors.primaryDefault, RoundedCornerShape(MorningDimens.radiusChip))
            .padding(horizontal = MorningDimens.space24),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.edit_crazy_example_off),
            style = MorningTheme.typography.bodyMediumStrong,
            color = MorningTheme.colors.primaryOn,
        )
    }
}

/** 좀비모드 예제: 종 아이콘 아래 넓은 '알람 해제' 버튼. */
@Composable
private fun ZombieExample() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MorningDimens.space20),
        modifier = Modifier.padding(horizontal = MorningDimens.space32),
    ) {
        Icon(
            Lucide.BellRing,
            contentDescription = null,
            tint = MorningTheme.colors.primaryDefault,
            modifier = Modifier.size(ExampleBellSize),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(ExampleWideButtonHeight)
                .background(MorningTheme.colors.primaryDefault, RoundedCornerShape(MorningDimens.radiusButton)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.edit_crazy_example_off),
                style = MorningTheme.typography.bodyMediumStrong,
                color = MorningTheme.colors.primaryOn,
            )
        }
    }
}
