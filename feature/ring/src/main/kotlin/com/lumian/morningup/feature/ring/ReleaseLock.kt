package com.lumian.morningup.feature.ring

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.perform
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import kotlinx.coroutines.launch

/**
 * 지연 해제 한 번(FB-07, 결정 262~264, `docs/plan/plan-15-delay-release-faq.md` 1-1). 울림 화면의 큰 버튼이
 * [seconds]초 동안 잠겨요. [startedAt]은 벽시계(epoch 밀리초)라 화면을 끄거나 다른 앱에 갔다 와도 시간이 계속 흘러요.
 */
@Stable
class ReleaseLock(val seconds: Int, val startedAt: Long) {
    val endsAt: Long get() = startedAt + seconds * MILLIS_PER_SECOND

    fun leftMillis(now: Long): Long = (endsAt - now).coerceAtLeast(0L)

    /** 남은 초(올림). 0이면 풀렸어요. */
    fun leftSeconds(now: Long): Int = ((leftMillis(now) + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND).toInt()

    /** 차오른 정도 0~1. */
    fun progress(now: Long): Float =
        if (seconds <= 0) 1f else (1f - leftMillis(now).toFloat() / (seconds * MILLIS_PER_SECOND)).coerceIn(0f, 1f)

    companion object {
        const val MILLIS_PER_SECOND = 1_000L
    }
}

/** 잠금이 끝날 때까지 프레임마다 지금 시각을 줘요. 풀리면 더 돌지 않아요. */
@Composable
internal fun rememberLockNow(lock: ReleaseLock?, clock: () -> Long = System::currentTimeMillis): Long {
    var now by remember(lock) { mutableLongStateOf(clock()) }
    LaunchedEffect(lock) {
        if (lock == null) return@LaunchedEffect
        while (lock.leftMillis(now) > 0) {
            withFrameMillis { now = clock() }
        }
    }
    return now
}

/** 테스트에서 잠긴 버튼을 찾는 이름표. */
const val RELEASE_LOCK_TAG = "ringReleaseLock"

private val LockWidth = 208.dp
private val LockHeight = 60.dp

/**
 * 잠긴 큰 버튼(피그마 `1859:37949` D0 잠긴 버튼): 208×60 알약, 바탕 `control/track-off`, 글 `Example/Button`
 * `text/secondary`. 왼쪽부터 `primary/default` 칠이 차오르고 칠 위 글은 `primary/on`. 잠긴 동안 누르면 좌우로 떨고
 * 짧게 한 번 진동해요. 톡백은 처음 초 글을 한 번만 읽어요(1초마다 읽지 않아요).
 */
@Composable
internal fun LockedReleaseButton(lock: ReleaseLock, now: Long, hasMissions: Boolean, modifier: Modifier = Modifier) {
    val colors = MorningTheme.colors
    val label = releaseWaitLabel(hasMissions, lock.leftSeconds(now))
    val spoken = releaseWaitLabel(hasMissions, lock.seconds)
    val shake = rememberLockShake()
    Box(
        modifier = modifier
            .offset { IntOffset(shake.offsetPx(), 0) }
            .size(LockWidth, LockHeight)
            .clip(CircleShape)
            .background(colors.controlTrackOff)
            .pointerInput(Unit) { detectLockTap { shake.play() } }
            .clearAndSetSemantics {
                contentDescription = spoken
                role = Role.Button
                onClick { shake.play(); true }
            }
            .testTag(RELEASE_LOCK_TAG),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MorningTheme.typography.exampleButton, color = colors.textSecondary, textAlign = TextAlign.Center)
        // 칠: 왼쪽에서 차오르고, 그 안의 글은 같은 자리에 흰 글로 겹쳐 그려요(피그마 'fill' 묶음).
        // 12-06 메모 17: 흰 글 판(208)을 칠 폭 가운데에 놓으면 바탕 글과 자리가 어긋나 글이 두 번 보였어요.
        // 판은 늘 버튼 왼쪽 끝에 붙이고, 칠 폭만큼만 잘라 보여요.
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .clipToBounds()
                .widthFraction(lock.progress(now)),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                Modifier.requiredWidth(LockWidth).fillMaxHeight().background(colors.primaryDefault),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, style = MorningTheme.typography.exampleButton, color = colors.primaryOn, textAlign = TextAlign.Center)
            }
        }
    }
}

/**
 * 부모 폭의 [fraction]만큼 차지해요(칠이 0에서 다 찰 때까지). 안쪽은 부모 폭 그대로 재서 왼쪽 끝(0)에 놓아요.
 * 바깥의 clipToBounds가 이 폭만큼만 잘라 보여요.
 */
private fun Modifier.widthFraction(fraction: Float): Modifier =
    layout { measurable, constraints ->
        val width = (constraints.maxWidth * fraction).toInt().coerceIn(0, constraints.maxWidth)
        val placeable = measurable.measure(constraints.copy(minWidth = constraints.maxWidth))
        layout(width, placeable.height) { placeable.place(0, 0) }
    }

@Composable
internal fun releaseWaitLabel(hasMissions: Boolean, seconds: Int): String = stringResource(
    if (hasMissions) R.string.ring_release_wait_mission else R.string.ring_release_wait_dismiss,
    seconds,
)

/** 잠긴 버튼 떨기(피그마 S1-8A 예제와 같은 -5, 5, -4, 3, 0 dp, 0.05초 간격)와 짧은 진동. */
@Stable
internal class LockShake(private val run: (suspend () -> Unit) -> Unit, private val haptic: () -> Unit) {
    val offset = Animatable(0f)
    var density = 1f

    fun offsetPx(): Int = (offset.value * density).toInt()

    fun play() {
        haptic()
        run {
            offset.snapTo(0f)
            offset.animateTo(
                0f,
                keyframes {
                    durationMillis = SHAKE_MILLIS
                    SHAKE_STEPS.forEachIndexed { i, x -> x at (i + 1) * SHAKE_STEP_MILLIS }
                },
            )
        }
    }
}

@Composable
internal fun rememberLockShake(): LockShake {
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val density = LocalDensity.current.density
    val currentView by rememberUpdatedState(view)
    return remember {
        LockShake(run = { block -> scope.launch { block() } }, haptic = { currentView.perform(MorningHaptic.Reject) })
    }.also { it.density = density }
}

/** 손가락이 닿는 순간 한 번 떨어요(놓기를 기다리지 않아요). */
internal suspend fun PointerInputScope.detectLockTap(onTap: () -> Unit) {
    awaitEachGesture {
        awaitFirstDown()
        onTap()
    }
}

private val SHAKE_STEPS = listOf(-5f, 5f, -4f, 3f)
private const val SHAKE_STEP_MILLIS = 50
private const val SHAKE_MILLIS = 250
