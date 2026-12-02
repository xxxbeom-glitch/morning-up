package com.lumian.morningup.feature.edit

import androidx.compose.foundation.background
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

/** 피그마 Crazy Mode 카드 줄 높이(글 40 + 위아래 7). */
private val CrazyRowHeight = 54.dp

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
            .border(CardBorder, plusHorizontalBrush(), shape)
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
            MorningSettingRow(
                label = stringResource(R.string.edit_catch_me),
                value = if (lab.trickEnabled) {
                    stringResource(R.string.edit_catch_me_level, catchMeLevel(lab.trickSpeed))
                } else {
                    stringResource(R.string.edit_catch_me_desc)
                },
                state = if (lab.trickEnabled) SettingRowState.On else SettingRowState.Off,
                onCheckedChange = actions.onCatchMe,
                modifier = Modifier.heightIn(min = CrazyRowHeight),
            )
            MorningSettingRow(
                label = stringResource(R.string.edit_zombie),
                value = if (lab.recheckEnabled) {
                    stringResource(R.string.edit_times, alarm.wakeCheck.normalized().recheckCount)
                } else {
                    stringResource(R.string.edit_zombie_desc)
                },
                state = SettingRowState.Navigate,
                onCheckedChange = {},
                onClick = { onOpenSheet(EditSheet.Zombie) },
                modifier = Modifier.heightIn(min = CrazyRowHeight),
            )
        }
    }
}

/**
 * 캐치미 '레벨 n'(결정 217, 218): 레벨 1 = 140ms에서 레벨 10 = 50ms까지 10ms씩. 저장된 빠르기가 140ms보다 느리면
 * (옛 처음 값 1250ms 등) 레벨 1이에요.
 */
internal fun catchMeLevel(speed: TrickSpeed): Int =
    ((CATCH_ME_SLOWEST_MILLIS - speed.millis) / CATCH_ME_STEP_MILLIS + 1).coerceIn(1, CATCH_ME_MAX_LEVEL)

private const val CATCH_ME_SLOWEST_MILLIS = 140
private const val CATCH_ME_STEP_MILLIS = 10
private const val CATCH_ME_MAX_LEVEL = 10

/**
 * S9-2 좀비모드 시트(피그마 `1385:11549`, 결정 217, 218, D88): '횟수' 카운터 하나, '안 함', 1~99번.
 * '안 함'이면 좀비모드(전체 설정)가 꺼지고 - 는 흐려요. 헤더는 제목만이에요.
 */
@Composable
internal fun ZombieSheetContent(alarm: Alarm, lab: LabSettings, actions: EditActions, onDone: () -> Unit) {
    val count = alarm.wakeCheck.normalized().recheckCount
    val on = lab.recheckEnabled
    EditSheetFrame(title = stringResource(R.string.edit_zombie), description = null, onDone = onDone) {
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
