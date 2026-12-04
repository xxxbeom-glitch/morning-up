package com.lumian.morningup.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Rect
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

/** 앞 끝: 220ms cubic-bezier(.2, .8, .2, 1). */
internal fun tabLeadSpec(): FiniteAnimationSpec<Float> =
    tween(MorningMotion.TAB_LEAD_MILLIS, easing = MorningMotion.TabLeadEasing)

/** 뒤 끝: 스프링 강도 400, 감쇠 30(감쇠비 0.75). 출발은 [MorningMotion.TAB_TRAIL_DELAY_MILLIS] 늦게. */
internal fun tabTrailSpec(): FiniteAnimationSpec<Float> =
    spring(MorningMotion.ControlGlide.dampingRatio, MorningMotion.ControlGlide.stiffness)

/**
 * 고른 칸 표시가 알약처럼 늘었다 줄며 옮겨 가는 자리(결정 241 견본 A안 '늘었다 줄며 이동', ISS-137, TSK-460).
 * 탭 칩 줄([MorningTabChipRow])과 하단 메뉴([MorningBottomNav])가 같이 써요.
 * 왼쪽, 오른쪽 끝을 따로 움직여요. 가는 쪽 끝이 먼저 [tabLeadSpec]으로 뻗고, 뒤쪽 끝은 60ms 늦게 [tabTrailSpec]으로 따라붙어요.
 */
@Stable
internal class StretchIndicator {
    val left = Animatable(0f)
    val right = Animatable(0f)
    var top by mutableFloatStateOf(0f)
    var bottom by mutableFloatStateOf(0f)

    /** 첫 자리를 놓았는지. 놓기 전에는 그리지 않아요. */
    var placed by mutableStateOf(false)
}

/**
 * [target]이 바뀔 때마다 표시를 옮겨요. 첫 자리(처음 그릴 때, 화면을 돌려 다시 만들 때)는 움직임 없이 바로 놓아요.
 * '애니메이션 줄이기'면 늘어남 없이 두 끝이 같이 150ms로 옮겨요.
 */
@Composable
internal fun rememberStretchIndicator(target: () -> Rect?): StretchIndicator {
    val state = remember { StretchIndicator() }
    val currentTarget by rememberUpdatedState(target)
    val reduceMotion = MorningTheme.reduceMotion
    LaunchedEffect(state, reduceMotion) {
        snapshotFlow { currentTarget() }.filterNotNull().collectLatest { rect ->
            state.top = rect.top
            state.bottom = rect.bottom
            val left = state.left
            val right = state.right
            if (!state.placed) {
                left.snapTo(rect.left)
                right.snapTo(rect.right)
                state.placed = true
                return@collectLatest
            }
            if (reduceMotion) {
                val spec = tween<Float>(MorningMotion.REDUCED_MOTION_MILLIS)
                launch { left.animateTo(rect.left, spec) }
                launch { right.animateTo(rect.right, spec) }
                return@collectLatest
            }
            // 오른쪽으로 가면 오른쪽 끝이 앞 끝, 왼쪽으로 가면 왼쪽 끝이 앞 끝이에요.
            val forward = rect.right > right.value
            val lead = if (forward) right else left
            val trail = if (forward) left else right
            val leadTarget = if (forward) rect.right else rect.left
            val trailTarget = if (forward) rect.left else rect.right
            launch { lead.animateTo(leadTarget, tabLeadSpec()) }
            launch {
                delay(MorningMotion.TAB_TRAIL_DELAY_MILLIS.toLong())
                trail.animateTo(trailTarget, tabTrailSpec())
            }
        }
    }
    return state
}
