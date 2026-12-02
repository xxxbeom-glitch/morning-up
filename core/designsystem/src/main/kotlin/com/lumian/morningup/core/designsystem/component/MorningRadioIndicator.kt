package com.lumian.morningup.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.keyframes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * 한 묶음 안 라디오의 '고른 표시' 하나(결정 241, 견본 라디오 B '점이 옮겨 감', TSK-435).
 * 묶음([MorningSettingsCard])이 표시를 그리고, 고른 라디오는 자기 자리만 알려 줘요. 다른 줄을 고르면 표시가
 * 강도 400, 감쇠 30 스프링으로 새 줄로 미끄러져 가고, 가는 동안 세로 1.4배, 가로 0.86배로 늘었다 돌아와요(420ms).
 * '애니메이션 줄이기'면 늘어나지 않고 150ms로 옮겨 가요.
 */
class RadioIndicatorState internal constructor(private val scope: CoroutineScope) {
    internal var host: LayoutCoordinates? = null
    private var ownerKey: Any? = null
    private var target: Offset? = null
    private var shown by mutableStateOf(false)
    private val center = Animatable(Offset.Zero, Offset.VectorConverter)
    private val stretch = Animatable(1f)

    internal val visible: Boolean get() = shown
    internal val position: Offset get() = center.value
    internal val stretchY: Float get() = stretch.value
    internal val stretchX: Float get() = 1f - (stretch.value - 1f) * SQUEEZE_PER_STRETCH

    /** 고른 라디오가 자기 가운데(묶음 기준)를 알려요. 같은 라디오면 바로 옮기고, 다른 라디오면 움직여 가요. */
    internal fun select(key: Any, at: Offset, reduceMotion: Boolean) {
        // 자리를 다시 잴 때마다(스크롤, 다시 그리기) 불려요. 같은 라디오, 같은 자리면 하던 움직임을 그대로 둬요.
        if (shown && ownerKey == key && target == at) return
        val moving = shown && ownerKey != null && (ownerKey != key || center.isRunning)
        val newOwner = ownerKey != key
        ownerKey = key
        target = at
        shown = true
        scope.launch {
            if (moving) {
                center.animateTo(at, MorningMotion.spatial<Offset>(MorningMotion.ControlGlide, reduceMotion))
            } else {
                center.snapTo(at)
            }
        }
        if (moving && newOwner && !reduceMotion) {
            scope.launch {
                stretch.snapTo(1f)
                stretch.animateTo(
                    1f,
                    keyframes {
                        durationMillis = MorningMotion.RADIO_STRETCH_MILLIS
                        MorningMotion.RADIO_STRETCH_Y at MorningMotion.RADIO_STRETCH_MILLIS / 2
                    },
                )
            }
        }
    }

    /** 고른 라디오가 사라지면(고른 것이 없는 묶음) 표시를 숨겨요. */
    internal fun release(key: Any) {
        if (ownerKey == key) {
            ownerKey = null
            target = null
            shown = false
        }
    }

    private companion object {
        /** 세로 1.4배일 때 가로 0.86배가 되게: (1 - 0.86) / (1.4 - 1). */
        const val SQUEEZE_PER_STRETCH = (1f - MorningMotion.RADIO_STRETCH_X) / (MorningMotion.RADIO_STRETCH_Y - 1f)
    }
}

/** 지금 묶음의 고른 표시. 없으면(목록 속 라디오) 라디오가 스스로 그려요. */
internal val LocalRadioIndicator = compositionLocalOf<RadioIndicatorState?> { null }

@Composable
internal fun rememberRadioIndicatorState(): RadioIndicatorState {
    val scope = rememberCoroutineScope()
    return remember(scope) { RadioIndicatorState(scope) }
}

/** 묶음이 고른 표시(칠 원 + 가운데 점)를 내용 위에 그리고, 자기 자리를 라디오들에 알려요. */
internal fun Modifier.radioIndicator(
    state: RadioIndicatorState,
    fill: Color,
    dot: Color,
    size: Dp,
    dotSize: Dp,
): Modifier = this
    .onGloballyPositioned { state.host = it }
    .drawWithContent {
        drawContent()
        if (state.visible) {
            val at = state.position
            scale(scaleX = state.stretchX, scaleY = state.stretchY, pivot = at) {
                drawCircle(fill, radius = size.toPx() / 2, center = at)
                drawCircle(dot, radius = dotSize.toPx() / 2, center = at)
            }
        }
    }

/** 라디오가 자기 가운데를 묶음 기준으로 바꿔요. */
internal fun RadioIndicatorState.centerOf(radio: LayoutCoordinates): Offset? {
    val parent = host ?: return null
    if (!parent.isAttached || !radio.isAttached) return null
    val size = radio.size
    return parent.localPositionOf(radio, Offset(size.width / 2f, size.height / 2f))
}
