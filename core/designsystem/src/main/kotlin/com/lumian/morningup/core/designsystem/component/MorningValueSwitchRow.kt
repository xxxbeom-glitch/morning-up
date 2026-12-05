package com.lumian.morningup.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.ChevronLeft
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Minus
import com.composables.icons.lucide.Plus
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.perform
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 피그마 Value Switch Row의 Type. Level은 < >(난이도, 속도), Count는 − +(개수). */
enum class ValueSwitchType { Level, Count }

// 결정 227(피그마 Count Stepper `1257:29055`): 줄 48, 한 덩어리 바탕(안 여백 4, 사이 8, 모서리 14) 안에 흰 버튼 32
// (모서리 `radius/chip`, 아이콘 16), 가운데 숫자(폭 56, 15 SemiBold).
private val RowMinHeight = 48.dp
private val BarRadius = 14.dp
private val BarPadding = MorningDimens.space4
private val BoxSize = 32.dp
private val BoxIcon = MorningDimens.iconSm
private val ValueWidth = 56.dp
private val BoxGap = MorningDimens.space8

/** 누르는 곳은 버튼 32에 덩어리 안 여백 4와 사이 8의 반을 더한 40이에요. 겉모습은 피그마와 같아요. */
private val BoxTouch = BoxSize + BarPadding * 2

/** 꾹 누르면 처음 한 번 바뀌고, 0.4초 뒤부터 점점 빨라지며 계속 바뀌어요. */
private const val REPEAT_START_MILLIS = 400L
private const val REPEAT_FIRST_MILLIS = 150L
private const val REPEAT_FASTEST_MILLIS = 40L
private const val REPEAT_SPEED_UP = 0.85

/** 테스트에서 줄 안 버튼을 찾는 이름표. `"$tag-dec"`, `"$tag-inc"`. */
const val VALUE_DEC_SUFFIX = "-dec"
const val VALUE_INC_SUFFIX = "-inc"

/**
 * 피그마 Count Stepper(`1257:29055`, 결정 227). 왼쪽 이름(`Body/Medium`)과 그 아래 서브(`Caption/Medium` `text/secondary`),
 * 오른쪽 한 덩어리 바탕(`background/raised`, 안 여백 4, 사이 8, 모서리 14) 안에 흰 버튼 2개(32, 모서리 `radius/chip`)와
 * 가운데 값(폭 56, 15 SemiBold). 줄 높이 48.
 * - 값은 늘면 위로, 줄면 아래로 굴러 바뀌어요. 바뀔 때마다 틱, 끝 값에 닿으면 `REJECT` 한 번.
 * - 끝 값에서는 그쪽 버튼이 Disabled(아이콘 `text/primary` 투명도 0.3, 피그마 Count Stepper, ISS-115)이고 눌러도 아무 일 없어요.
 * - 꾹 누르면 점점 빨라지며 계속 바뀌어요. 버튼은 32로 보이지만 누르는 곳은 덩어리 안쪽까지 40이에요.
 * - [enabled]가 false면 줄 전체를 `opacity/40`으로 흐리게 두고 누를 수 없어요(FB-05, 피그마 `1854:30987`).
 *   앞 항목을 고르기 전 둘째 항목에 써요. 안쪽 버튼은 따로 흐리게 하지 않아요.
 */
@Composable
fun MorningValueSwitchRow(
    label: String,
    value: String,
    type: ValueSwitchType,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    decreaseDescription: String,
    increaseDescription: String,
    modifier: Modifier = Modifier,
    sub: String? = null,
    tag: String = "valueRow",
    enabled: Boolean = true,
) {
    val colors = MorningTheme.colors
    val typography = MorningTheme.typography
    val view = LocalView.current
    var lastDirection by remember { mutableIntStateOf(0) }
    LaunchedEffect(canDecrease, canIncrease) {
        val hitEnd = (lastDirection < 0 && !canDecrease) || (lastDirection > 0 && !canIncrease)
        if (hitEnd) {
            view.perform(MorningHaptic.Reject)
            lastDirection = 0
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = RowMinHeight)
            .alpha(if (enabled) 1f else ROW_DISABLED_ALPHA),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = typography.bodyMedium, color = colors.textPrimary)
            if (sub != null) {
                Text(text = sub, style = typography.captionMedium, color = colors.textSecondary)
            }
        }
        Row(
            modifier = Modifier.background(colors.backgroundRaised, RoundedCornerShape(BarRadius)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BoxGap - BarPadding),
        ) {
            BoxButton(
                icon = if (type == ValueSwitchType.Level) Lucide.ChevronLeft else Lucide.Minus,
                enabled = enabled && canDecrease,
                dimmed = enabled && !canDecrease,
                description = decreaseDescription,
                tag = tag + VALUE_DEC_SUFFIX,
                onStep = {
                    lastDirection = -1
                    view.perform(MorningHaptic.Tick)
                    onDecrease()
                },
            )
            RollingText(
                text = value,
                style = typography.controlValue.copy(textAlign = TextAlign.Center),
                color = colors.textPrimary,
                direction = RollDirection.ByValue,
                modifier = Modifier.width(ValueWidth),
            )
            BoxButton(
                icon = if (type == ValueSwitchType.Level) Lucide.ChevronRight else Lucide.Plus,
                enabled = enabled && canIncrease,
                dimmed = enabled && !canIncrease,
                description = increaseDescription,
                tag = tag + VALUE_INC_SUFFIX,
                onStep = {
                    lastDirection = 1
                    view.perform(MorningHaptic.Tick)
                    onIncrease()
                },
            )
        }
    }
}

/** 카운터 숫자: 피그마 15 SemiBold, 글자 사이 -0.15(`Title/Medium`에서 크기만 줄임). */

/** 카운터 버튼(피그마 Count Stepper의 minus, plus). 흰 칠, 누르는 동안 `control/track-off` 칠과 0.96배, 꾹 누르면 반복. */
@Composable
private fun BoxButton(
    icon: ImageVector,
    enabled: Boolean,
    dimmed: Boolean,
    description: String,
    tag: String,
    onStep: () -> Unit,
) {
    val colors = MorningTheme.colors
    val reduceMotion = MorningTheme.reduceMotion
    val currentEnabled by rememberUpdatedState(enabled)
    val step by rememberUpdatedState(onStep)
    var pressed by remember { mutableStateOf(false) }
    val fill by animateColorAsState(
        targetValue = if (pressed && enabled) colors.controlTrackOff else colors.surfaceCard,
        animationSpec = MorningMotion.effects(MorningMotion.EffectsFast),
        label = "boxFill",
    )
    Box(
        modifier = Modifier
            .size(BoxTouch)
            .testTag(tag)
            .semantics {
                role = Role.Button
                contentDescription = description
                if (!enabled) disabled()
                onClick {
                    if (currentEnabled) step()
                    currentEnabled
                }
            }
            .pointerInput(Unit) {
                coroutineScope {
                    val scope = this
                    awaitEachGesture {
                        awaitFirstDown()
                        if (!currentEnabled) return@awaitEachGesture
                        pressed = true
                        step()
                        val repeater = scope.launch {
                            delay(REPEAT_START_MILLIS)
                            var interval = REPEAT_FIRST_MILLIS.toDouble()
                            while (currentEnabled) {
                                step()
                                delay(interval.toLong())
                                interval = (interval * REPEAT_SPEED_UP).coerceAtLeast(REPEAT_FASTEST_MILLIS.toDouble())
                            }
                        }
                        waitForUpOrCancellation()
                        repeater.cancel()
                        pressed = false
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(BoxSize)
                .graphicsLayer {
                    val scale = if (pressed && enabled && !reduceMotion) MorningMotion.PRESS_SCALE else 1f
                    scaleX = scale
                    scaleY = scale
                }
                .background(fill, RoundedCornerShape(MorningDimens.radiusChip)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (dimmed) colors.textPrimary.copy(alpha = DISABLED_ICON_ALPHA) else colors.textPrimary,
                modifier = Modifier.size(BoxIcon),
            )
        }
    }
}

/** 피그마 Count Stepper 끝 값 아이콘 투명도(`text/primary` 0.3). */
private const val DISABLED_ICON_ALPHA = 0.3f

/** 앞 항목을 고르기 전 둘째 줄 투명도(피그마 `opacity/40`, FB-05). */
private const val ROW_DISABLED_ALPHA = 0.4f
