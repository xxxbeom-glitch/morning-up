package com.lumian.morningup.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Lucide `check` 아이콘의 24 칸 좌표. 왼쪽 아래 획부터 한 번에 그려요. */
private const val ICON_GRID = 24f
private const val ICON_STROKE = 2f
private const val CHECK_START_X = 4f
private const val CHECK_START_Y = 12f
private const val CHECK_TURN_X = 9f
private const val CHECK_TURN_Y = 17f
private const val CHECK_END_X = 20f
private const val CHECK_END_Y = 6f

/**
 * 체크박스 칸 움직임(결정 241, 견본 체크박스 A '체크가 그려짐', TSK-435). 고르면 칸이 0.84배로 움찔했다 돌아오고
 * (강도 300, 감쇠 18), 칠이 가운데서 튀어 커진 뒤(강도 2000, 감쇠 50) 체크가 90ms 늦게 220ms 동안 한 획으로 그려져요.
 * 끌 때는 칠과 체크가 120ms로 빠져요. '애니메이션 줄이기'면 움찔과 튐 없이 150ms로 바뀌어요.
 * 안 고른 칸은 [offStroke] 선 테두리예요(체크박스 예외 규칙, 11-16 사용자 결정).
 */
@Composable
internal fun AnimatedCheckBox(
    selected: Boolean,
    shape: Shape,
    boxSize: Dp,
    checkSize: Dp,
    offStrokeWidth: Dp,
    fill: Color,
    check: Color,
    offStroke: Color,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = MorningTheme.reduceMotion
    val bump = remember { Animatable(1f) }
    val fillScale = remember { Animatable(if (selected) 1f else 0f) }
    val drawn = remember { Animatable(if (selected) 1f else 0f) }
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(selected, reduceMotion) {
        if (first) {
            first = false
            return@LaunchedEffect
        }
        coroutineScope {
            if (selected) {
                if (!reduceMotion) {
                    launch {
                        bump.animateTo(MorningMotion.CHECK_PRESS_SCALE, tween(MorningMotion.CONTROL_PRESS_MILLIS))
                        bump.animateTo(1f, MorningMotion.spatial(MorningMotion.ControlBouncy, reduceMotion = false))
                    }
                }
                launch { fillScale.animateTo(1f, MorningMotion.spatial(MorningMotion.ControlSnap, reduceMotion)) }
                launch {
                    if (!reduceMotion) delay(MorningMotion.CHECK_DRAW_DELAY_MILLIS.toLong())
                    val millis =
                        if (reduceMotion) MorningMotion.REDUCED_MOTION_MILLIS else MorningMotion.CHECK_DRAW_MILLIS
                    drawn.animateTo(1f, tween(millis, easing = MorningMotion.ControlEasing))
                }
            } else {
                launch { fillScale.animateTo(0f, tween(MorningMotion.CHECK_OFF_MILLIS)) }
                launch { drawn.animateTo(0f, tween(MorningMotion.CHECK_OFF_MILLIS)) }
            }
        }
    }
    val path = remember { Path() }
    val measure = remember { PathMeasure() }
    val segment = remember { Path() }
    Box(
        modifier = modifier
            .size(boxSize)
            .graphicsLayer {
                scaleX = bump.value
                scaleY = bump.value
            }
            .drawBehind {
                val s = fillScale.value
                // 안 고른 선 테두리는 칠이 다 덮을 때까지 그려요(border 와 같게 안쪽으로).
                if (s < 1f) {
                    val stroke = offStrokeWidth.toPx()
                    val inner = Size(size.width - stroke, size.height - stroke)
                    translate(stroke / 2, stroke / 2) {
                        val outline = shape.createOutline(inner, layoutDirection, this)
                        drawOutline(outline, offStroke, style = Stroke(stroke))
                    }
                }
                if (s > 0f) {
                    scale(s) { drawOutline(shape.createOutline(size, layoutDirection, this), fill) }
                }
                val progress = drawn.value
                if (progress > 0f) {
                    val unit = checkSize.toPx() / ICON_GRID
                    path.reset()
                    path.moveTo(CHECK_START_X * unit, CHECK_START_Y * unit)
                    path.lineTo(CHECK_TURN_X * unit, CHECK_TURN_Y * unit)
                    path.lineTo(CHECK_END_X * unit, CHECK_END_Y * unit)
                    measure.setPath(path, false)
                    segment.reset()
                    measure.getSegment(0f, measure.length * progress, segment, true)
                    val inset = (size.width - checkSize.toPx()) / 2
                    translate(inset, inset) {
                        drawPath(
                            segment,
                            check,
                            style = Stroke(ICON_STROKE * unit, cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    }
                }
            },
    )
}

