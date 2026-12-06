package com.lumian.morningup.feature.ring

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.perform
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import kotlin.math.ceil
import kotlinx.coroutines.delay

/** 다 차는 데 걸리는 시간(10초, 결정 145 9-1). */
const val HOLD_MILLIS = 10_000

/** 손을 뗀 뒤 비우기 전에 기다리는 여유. 이 안에 다시 누르면 이어서 차요. */
const val HOLD_GRACE_MILLIS = 500L

/** 꽉 찬 바가 다 비워지는 시간. */
private const val HOLD_DRAIN_MILLIS = 1_000

private const val MILLIS_PER_SECOND = 1_000f

/** 피그마 `Hold Bar` `1598:20205` 크기(D0 `Button` Large와 같은 208×60 알약). */
private val HoldBarWidth = 208.dp
private val HoldBarHeight = 60.dp

/**
 * 길게 누르는 가로 알약 버튼 `Hold Bar`(W2, W3, W4, 결정 145 9-1, TSK-406, 407, 419).
 * - 대기(Idle): 칠 primary/default, 글 primary/on.
 * - 누르는 중(Holding): 바탕 primary/subtle 위로 왼쪽부터 primary/default가 10초에 걸쳐 차요. 찬 쪽 글은 흰색,
 *   안 찬 쪽 글은 파란색이에요. [countdown]이면 누르는 순간부터 문장은 두고 숫자만 '10초간 눌러 주세요', '9초간 눌러 주세요'...로
 *   줄어들고(12-05 FB-22, 12-06 메모 16: 숫자만 남기지 않음), 손을 떼면 대기 글로 돌아와요. 아니면 글은 대기 때 글 그대로예요.
 * - 다 차면 진동과 함께 [onComplete]. 손을 떼면 0.5초 기다렸다가 1초에 걸쳐 비우고 [onReleasedEarly]를 불러요.
 * - 톡백에서는 두 번 탭하면 10초 동안 저절로 차요(손을 대고 있기 어렵기 때문이에요). 남은 초는 읽어 줘요.
 */
@Composable
fun HoldBar(
    label: String,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onReleasedEarly: () -> Unit = {},
    onPressed: () -> Unit = {},
    countdown: Boolean = false,
) {
    val colors = MorningTheme.colors
    val view = LocalView.current
    val progress = remember { Animatable(0f) }
    var pressed by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    val complete by rememberUpdatedState(onComplete)
    val releasedEarly by rememberUpdatedState(onReleasedEarly)
    val pressStarted by rememberUpdatedState(onPressed)
    LaunchedEffect(pressed, done) {
        if (done) return@LaunchedEffect
        if (pressed) {
            pressStarted()
            val left = ((1f - progress.value) * HOLD_MILLIS).toInt()
            progress.animateTo(1f, tween(left, easing = LinearEasing))
            done = true
            view.perform(MorningHaptic.Confirm)
            complete()
        } else if (progress.value > 0f) {
            delay(HOLD_GRACE_MILLIS)
            releasedEarly()
            val drain = (progress.value * HOLD_DRAIN_MILLIS).toInt()
            progress.animateTo(0f, tween(drain, easing = LinearEasing))
        }
    }
    val holdLabel = stringResource(R.string.ring_hold_action)
    val secondsLeft = ceil((1f - progress.value) * HOLD_MILLIS / MILLIS_PER_SECOND).toInt()
    val holding = (pressed || progress.value > 0f) && !done
    val stateText = if (holding) stringResource(R.string.ring_hold_seconds_left, secondsLeft) else ""
    val shownLabel = if (countdown && pressed && !done) {
        stringResource(R.string.ring_hold_guide_count, secondsLeft)
    } else {
        label
    }
    // 대기와 다 찬 뒤는 바 전체가 칠, 누르는 중에는 진행만큼만 칠이에요.
    val filled = if (holding) progress.value else 1f
    val shape = RoundedCornerShape(MorningDimens.radiusFull)
    Box(
        modifier = modifier
            .size(HoldBarWidth, HoldBarHeight)
            .clip(shape)
            .background(colors.primarySubtle)
            .testTag(HOLD_BUTTON_TAG)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                stateDescription = stateText
                onClick(label = holdLabel) {
                    if (enabled && !done) pressed = true
                    enabled && !done
                }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    waitForUpOrCancellation()
                    pressed = false
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        HoldBarLabel(shownLabel, colors.primaryDefault)
        // 찬 쪽: 칠과 흰 글을 같은 자리에 겹쳐 그리고 진행 폭만큼 잘라 보여요(피그마 `progress` 프레임).
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawWithContent {
                    clipRect(right = size.width * filled) { this@drawWithContent.drawContent() }
                }
                .background(colors.primaryDefault)
                .clearAndSetSemantics {},
            contentAlignment = Alignment.Center,
        ) {
            HoldBarLabel(shownLabel, colors.primaryOn)
        }
    }
}

@Composable
private fun HoldBarLabel(label: String, color: Color) {
    Text(
        text = label,
        style = MorningTheme.typography.titleMedium,
        color = color,
        textAlign = TextAlign.Center,
        maxLines = 1,
    )
}

const val HOLD_BUTTON_TAG = "hold_button"
