package com.lumian.morningup.feature.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.lumian.morningup.core.designsystem.component.LocalSheetDismiss
import com.lumian.morningup.core.designsystem.component.MorningButton
import com.lumian.morningup.core.designsystem.component.MorningButtonStyle
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningFixedColors
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.component.MorningPlusLabel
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
internal fun CrazyRows(alarm: Alarm, lab: LabSettings, onOpenSheet: (EditSheet) -> Unit) {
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
        onClick = { onOpenSheet(EditSheet.CatchMe) },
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
        onClick = { onOpenSheet(EditSheet.Zombie) },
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
 * S1-8A 지연 해제 시트(피그마 `1859:37025`, FB-07, 결정 262~264): 머리(제목 + PLUS+ + X), 예제 칸, '지연 시간' 카운터
 * ('안 함', 5~30초, 5초씩), 아래 '미리보기'와 '14일간 무료 체험하기'. '안 함'이면 - 는 흐려요.
 * 옛 좀비모드(W3 다시 묻기)는 쓰지 않아요(DB v11에서 모두 꺼짐).
 */
@Composable
internal fun ZombieSheetContent(alarm: Alarm, actions: EditActions, onDone: () -> Unit) {
    val seconds = alarm.crazy.normalized().releaseDelaySeconds
    val on = seconds > 0
    CrazySheetFrame(
        title = stringResource(R.string.edit_zombie),
        example = { ZombieExample() },
        onPreview = { actions.onZombiePreview(seconds) },
        onTrial = { onDone(); actions.onSubscribe() },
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
private val FooterButtonHeight = 56.dp

/**
 * Crazy Mode 시트 틀(S1-8A, S1-9A): 머리 줄 제목 `Title/Large` + PLUS+ 라벨 + 오른쪽 X 원, 아래 16에 예제 칸
 * (`background/raised`, `radius/tile`, 높이 160), 24 아래 줄들, 32 아래 '미리보기'(Soft, 폭 1)와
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
    // 12-05 FB-06-3: 머리와 첫 항목(예제 칸) 사이 12.
    Spacer(Modifier.height(MorningDimens.space12))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(ExampleHeight)
            // 피그마 example box(`1511:13924`): `background/raised`, 모서리 `radius/tile`, 넘치는 그림은 잘라요(ISS-170).
            .clip(RoundedCornerShape(MorningDimens.radiusTile))
            .background(colors.backgroundRaised),
        contentAlignment = Alignment.Center,
    ) { example() }
    // ISS-223: 피그마 S1-9A `1511:13792` 시트 위에서 '레벨' 274, 버튼 글 352(예제 칸 아래 24, 줄 아래 28).
    Spacer(Modifier.height(MorningDimens.space24))
    Column(verticalArrangement = Arrangement.spacedBy(MorningDimens.space8), content = rows)
    Spacer(Modifier.height(MorningDimens.space28))
    // ISS-223: 버튼 줄은 시트 판 밖으로 8씩 넓혀 양옆 16, 폭 106 + 214(편집 시트 footer와 같음).
    Row(
        modifier = Modifier.fillMaxWidth().bleed(FooterBleed),
        horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8),
    ) {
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
                // 12-06 M-21: 버튼 글 기본 Title/Medium 16 SemiBold(피그마 `1511:13288`, `1511:13792`).
                style = MorningTheme.typography.titleMedium,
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
