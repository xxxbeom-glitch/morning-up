package com.lumian.morningup.feature.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.alarm.ring.VolumePreviewer
import com.lumian.morningup.core.designsystem.component.MorningButton
import com.lumian.morningup.core.designsystem.component.MorningChoiceChip
import com.lumian.morningup.core.designsystem.component.MorningSheetHeader
import com.lumian.morningup.core.designsystem.component.MorningValueSwitchRow
import com.lumian.morningup.core.designsystem.component.ValueSwitchType
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.Snooze
import com.lumian.morningup.core.model.WakeCheckSettings

/** 알람 편집 화면 위에 띄우는 바텀시트(결정 78, 98). 페이지 대신 시트로 고르는 설정이에요. */
enum class EditSheet { Volume, RingAgain, Snooze, MissionPick, WakeCheck, Zombie, CatchMe, HideEscape }

/** 시트 판(좌우 24) 밖으로 8씩 넓혀 피그마 footer(좌우 16)와 맞춰요. */
private val FooterBleed = 8.dp

private fun Modifier.bleed(horizontal: Dp): Modifier = layout { measurable, constraints ->
    val extra = horizontal.roundToPx() * 2
    val placeable = measurable.measure(
        constraints.copy(minWidth = constraints.minWidth + extra, maxWidth = constraints.maxWidth + extra),
    )
    layout(placeable.width - extra, placeable.height) { placeable.place(-extra / 2, 0) }
}

/** 시트 공통 틀: 머리, 내용(머리 아래 12, 줄 사이 4, 12-05 FB-06-3 시안 1865:211), 아래 '완료' 버튼(위 24). */
@Composable
internal fun EditSheetFrame(
    title: String,
    description: String? = null,
    onDone: () -> Unit,
    rowGap: Dp = MorningDimens.space4,
    content: @Composable ColumnScope.() -> Unit,
) {
    MorningSheetHeader(
        title = title,
        description = description,
        modifier = Modifier.padding(top = MorningDimens.space8),
    )
    Spacer(Modifier.height(MorningDimens.space12))
    Column(verticalArrangement = Arrangement.spacedBy(rowGap), content = content)
    Spacer(Modifier.height(MorningDimens.space24))
    MorningButton(
        text = stringResource(R.string.edit_done),
        onClick = onDone,
        modifier = Modifier.fillMaxWidth().bleed(FooterBleed),
    )
}

/** 줄 이름(`Body/Medium` `text/body`) 아래 12에 Choice Chip을 줄 너비에 꽉 차게 나눠 둬요. 위아래 8. */
@Composable
internal fun <T> ChoiceGroup(
    label: String,
    options: List<T>,
    selected: T?,
    optionLabel: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(vertical = MorningDimens.space8)) {
        Text(text = label, style = MorningTheme.typography.bodyMedium, color = MorningTheme.colors.textBody)
        Spacer(Modifier.height(MorningDimens.space12))
        Row(horizontalArrangement = Arrangement.spacedBy(ChipGap)) {
            options.forEach { option ->
                MorningChoiceChip(
                    label = optionLabel(option),
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private val ChipGap = MorningDimens.space6

/** '볼륨 천천히 올리기' 선택지. 0은 '안 함'(꺼짐). */
private val GentleOptions = listOf(0) + Alarm.GENTLE_SECONDS

/**
 * S6 볼륨 시트(피그마 `1412:11466`, 결정 233, 246): 볼륨 막대와 '볼륨 천천히 올리기' 안 함/10초/15초/20초.
 * 진동은 알람 편집의 따로 된 토글 줄로 옮겼어요(ISS-076). 고르는 즉시 편집 중인 알람에 반영돼요.
 */
@Composable
internal fun VolumeSheetContent(alarm: Alarm, actions: EditActions, onDone: () -> Unit) {
    // 막대를 움직이거나 '볼륨 천천히 올리기'를 누를 때마다 미리 들려줘요(11-18 사용자 지시). 시트를 닫으면 멈춰요.
    val context = LocalContext.current
    val previewer = remember(context) { VolumePreviewer(context.applicationContext) }
    DisposableEffect(previewer) { onDispose { previewer.stop() } }
    EditSheetFrame(
        title = stringResource(R.string.edit_volume_title),
        onDone = onDone,
    ) {
        VolumeSlider(
            percent = alarm.volumePercent,
            onVolume = { percent ->
                actions.onVolume(percent)
                previewer.volume(alarm.soundId, percent)
            },
            // 피그마 S6 새 시안(FB-08-2, 1861:36324): 막대 줄 위아래 8, 다음 묶음까지 16(줄 사이 4 + 12).
            modifier = Modifier.padding(top = MorningDimens.space8, bottom = MorningDimens.space12),
        )
        ChoiceGroup(
            label = stringResource(R.string.edit_gentle),
            options = GentleOptions,
            selected = if (alarm.gentleWake) alarm.gentleSeconds else 0,
            optionLabel = { s ->
                if (s == 0) stringResource(R.string.edit_gentle_none) else stringResource(R.string.edit_seconds, s)
            },
            onSelect = { s ->
                if (s == 0) actions.onGentle(false) else actions.onGentleSeconds(s)
                previewer.gentle(alarm.soundId, alarm.volumePercent, s)
            },
        )
    }
}

/** '볼륨' 줄 값: '80%, 볼륨 천천히 올리기'처럼 볼륨 다음에 켜진 것만 이어 써요(결정 98, 진동은 따로 된 줄, 결정 233). */
@Composable
internal fun volumeValue(alarm: Alarm): String {
    val parts = buildList {
        add(stringResource(R.string.edit_volume_percent, alarm.volumePercent))
        if (alarm.gentleWake) add(stringResource(R.string.edit_gentle))
    }
    return parts.joinToString(", ")
}

/** 테스트에서 다시 울림 '간격', '횟수' 줄 +, - 버튼을 찾는 이름표 앞부분. */
const val RING_AGAIN_INTERVAL_TAG = "ringAgainInterval"
const val RING_AGAIN_COUNT_TAG = "ringAgainCount"

/**
 * S3 다시 울림 시트(피그마 옛 S3 카운터 `1410:11419` 5분 3번, `1410:11624` 무제한, `1536:54662` 안 함, 결정 232, 245, 260).
 * 칩 대신 미루기 시트와 같은 카운터 두 줄이에요. 헤더는 제목만. ① '간격' 안 함/1/3/5/10분 ② '횟수' 1/3/5번/무제한.
 * '안 함'이면 다시 울림이 꺼지고 '횟수' 줄은 보이되 흐리게 잠가요(FB-05, 피그마 `1854:30941`). 고르는 즉시 편집 중인 알람에 반영돼요.
 */
@Composable
internal fun RingAgainSheetContent(alarm: Alarm, actions: EditActions, onDone: () -> Unit) {
    val ringAgain = alarm.ringAgain
    val on = ringAgain.count != 0
    val intervalIndex = EditViewModel.RING_AGAIN_INTERVALS.indexOf(ringAgain.intervalMinutes)
    EditSheetFrame(title = stringResource(R.string.edit_ring_again), description = null, onDone = onDone) {
        val intervalLabel = stringResource(R.string.edit_ring_again_interval_title)
        MorningValueSwitchRow(
            label = intervalLabel,
            value = if (on) {
                stringResource(R.string.edit_minutes, ringAgain.intervalMinutes)
            } else {
                stringResource(R.string.edit_none)
            },
            type = ValueSwitchType.Count,
            canDecrease = on,
            canIncrease = !on || intervalIndex in 0 until EditViewModel.RING_AGAIN_INTERVALS.lastIndex,
            onDecrease = { actions.onRingAgainIntervalStep(-1) },
            onIncrease = { actions.onRingAgainIntervalStep(1) },
            decreaseDescription = stringResource(R.string.edit_mission_decrease, intervalLabel),
            increaseDescription = stringResource(R.string.edit_mission_increase, intervalLabel),
            tag = RING_AGAIN_INTERVAL_TAG,
        )
        val countLabel = stringResource(R.string.edit_ring_again_count_title)
        // 꺼져 있으면 켤 때 들어갈 처음 횟수(3번)를 흐리게 보여 줘요.
        val count = if (on) ringAgain.count else EditViewModel.DEFAULT_RING_AGAIN_COUNT
        val countIndex = EditViewModel.RING_AGAIN_COUNT_STEPS.indexOf(count)
        MorningValueSwitchRow(
            label = countLabel,
            value = if (count == null) {
                stringResource(R.string.edit_ring_again_unlimited)
            } else {
                stringResource(R.string.edit_times, count)
            },
            type = ValueSwitchType.Count,
            canDecrease = countIndex != 0,
            canIncrease = count != null,
            onDecrease = { actions.onRingAgainCountStep(-1) },
            onIncrease = { actions.onRingAgainCountStep(1) },
            decreaseDescription = stringResource(R.string.edit_mission_decrease, countLabel),
            increaseDescription = stringResource(R.string.edit_mission_increase, countLabel),
            tag = RING_AGAIN_COUNT_TAG,
            enabled = on,
        )
    }
}

/** 테스트에서 다시 잠들기 방지 '간격' 줄 +, - 버튼을 찾는 이름표 앞부분. */
const val WAKE_CHECK_ASK_TAG = "wakeCheckAsk"

/** 테스트에서 다시 잠들기 방지 '횟수' 줄 +, - 버튼을 찾는 이름표 앞부분. */
const val WAKE_CHECK_COUNT_TAG = "wakeCheckCount"

/**
 * S4 다시 잠들기 방지 시트(결정 269, 270, 기획 17 2절). 헤더는 제목만. FB-05 미루기 시트와 같은 부품, 같은 규칙이에요.
 * ① '간격' 카운터 안 함 ↔ 1, 3, 5, 10분 ② '횟수' 카운터 1~5번(깼는지 모두 묻는 번 수).
 * '안 함'이면 다시 잠들기 방지가 꺼지고 '횟수' 줄은 보이되 흐리게 잠가요. 고르는 즉시 편집 중인 알람에 반영돼요.
 * W2, W3 대답할 시간 1분은 고정이고, 물을 때마다 고른 간격만큼 기다려요.
 */
@Composable
internal fun WakeCheckSheetContent(alarm: Alarm, actions: EditActions, onDone: () -> Unit) {
    val check = alarm.wakeCheck.normalized()
    EditSheetFrame(title = stringResource(R.string.edit_wake_check), description = null, onDone = onDone) {
        OffMinutesRow(
            on = check.enabled,
            minutes = check.askAfterMinutes,
            max = WakeCheckSettings.MAX_ASK_MINUTES,
            onStep = actions.onWakeCheckAskStep,
            tag = WAKE_CHECK_ASK_TAG,
        )
        val label = stringResource(R.string.edit_recheck)
        val count = check.askCount
        MorningValueSwitchRow(
            label = label,
            value = stringResource(R.string.edit_times, count),
            type = ValueSwitchType.Count,
            canDecrease = count > WakeCheckSettings.MIN_ASK_COUNT,
            canIncrease = count < WakeCheckSettings.MAX_ASK_COUNT,
            onDecrease = { actions.onRecheckStep(-1) },
            onIncrease = { actions.onRecheckStep(1) },
            decreaseDescription = stringResource(R.string.edit_mission_decrease, label),
            increaseDescription = stringResource(R.string.edit_mission_increase, label),
            tag = WAKE_CHECK_COUNT_TAG,
            enabled = check.enabled,
        )
    }
}

/**
 * '간격' 카운터 줄: 맨 아래 값 밑이 '안 함'(결정 226). 꺼져 있으면 값 '안 함', - 는 흐리게(T1-6 규칙),
 * 위로는 [max]분에서 멈춰요. 크기는 결정 227 카운터예요.
 */
@Composable
private fun OffMinutesRow(on: Boolean, minutes: Int, max: Int, onStep: (Int) -> Unit, tag: String) {
    val label = stringResource(R.string.edit_wake_check_ask)
    MorningValueSwitchRow(
        label = label,
        value = if (on) stringResource(R.string.edit_minutes, minutes) else stringResource(R.string.edit_none),
        type = ValueSwitchType.Count,
        canDecrease = on,
        canIncrease = !on || minutes < max,
        onDecrease = { onStep(-1) },
        onIncrease = { onStep(1) },
        decreaseDescription = stringResource(R.string.edit_mission_decrease, label),
        increaseDescription = stringResource(R.string.edit_mission_increase, label),
        tag = tag,
    )
}

/** 테스트에서 미루기 '횟수' 줄 +, - 버튼을 찾는 이름표 앞부분. */
const val SNOOZE_COUNT_TAG = "snoozeCount"

/** 테스트에서 미루기 '간격' 줄 +, - 버튼을 찾는 이름표 앞부분. */
const val SNOOZE_MINUTES_TAG = "snoozeMinutes"

/**
 * S9 미루기 시트(피그마 `1380:11174`, '안 함' `1380:11303`, 결정 215, 217, 245). ① '간격' 카운터('안 함', 1~30분)
 * ② '횟수' +, -(최소 1, 최대 없음). '안 함'이면 미루기가 꺼지고 '횟수' 줄은 보이되 흐리게 잠가요(FB-05). 헤더는 제목만이에요.
 * 고르는 즉시 편집 중인 알람에 반영돼요.
 */
@Composable
internal fun SnoozeSheetContent(alarm: Alarm, actions: EditActions, onDone: () -> Unit) {
    val snooze = alarm.snooze.normalized()
    // 피그마 S9 켠 상태: 카운터 줄(48) 사이 4(12-05 FB-06-3, 모든 시트 12/4).
    EditSheetFrame(
        title = stringResource(R.string.edit_snooze),
        description = null,
        onDone = onDone,
    ) {
        OffMinutesRow(
            on = snooze.enabled,
            minutes = snooze.minutes,
            max = Snooze.MAX_MINUTES,
            onStep = actions.onSnoozeMinutesStep,
            tag = SNOOZE_MINUTES_TAG,
        )
        val label = stringResource(R.string.edit_recheck)
        MorningValueSwitchRow(
            label = label,
            value = stringResource(R.string.edit_times, snooze.count),
            type = ValueSwitchType.Count,
            canDecrease = snooze.count > Snooze.MIN_COUNT,
            canIncrease = true,
            onDecrease = { actions.onSnoozeStep(-1) },
            onIncrease = { actions.onSnoozeStep(1) },
            decreaseDescription = stringResource(R.string.edit_mission_decrease, label),
            increaseDescription = stringResource(R.string.edit_mission_increase, label),
            tag = SNOOZE_COUNT_TAG,
            enabled = snooze.enabled,
        )
    }
}

/** '다시 잠들기 방지' 줄 값: 켬 '1분, 2번'(간격, 횟수, 기획 17 2절). 끔 '안 함'은 줄이 따로 써요. */
@Composable
internal fun wakeCheckValue(alarm: Alarm): String {
    val check = alarm.wakeCheck.normalized()
    return stringResource(R.string.edit_wake_check_value, check.askAfterMinutes, check.askCount)
}
