package com.lumian.morningup.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningShadows
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.designsystem.theme.morningShadow
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/** 피그마 Snackbar(`137:693`) 328×52: 안쪽 16, 글 20 한 줄이면 52예요(ISS-092). */
private val MessageMinHeight = 52.dp

/** 이만큼 옆으로 밀면 스낵바를 닫아요. */
private val SwipeDismissDistance = 96.dp

/**
 * 저장 토스트(H6). 그레이 바탕(`text/secondary`)에 흰 글자(`text/inverse`).
 * 12-05 FB-20-3(시안 `1867:38991`): 버튼이 없으면 글 너비만큼만 차지하고 가운데에 떠요.
 */
@Composable
fun MorningToast(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        MessageBody(fill = false) {
            Text(
                text = text,
                style = MorningTheme.typography.bodyMedium,
                color = MorningTheme.colors.textInverse,
            )
        }
    }
}

/** 삭제 스낵바(H7). 토스트와 같은 몸체에 오른쪽 '되돌리기'. 버튼이 있어 전체 폭이에요(FB-20-3 `1867:39002`). 옆으로 밀면 닫혀요. */
@Composable
fun MorningSnackbar(
    text: String,
    actionLabel: String,
    onAction: () -> Unit,
    onSwipeDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f) }
    val reduceMotion = MorningTheme.reduceMotion
    val dismissPx = with(LocalDensity.current) { SwipeDismissDistance.toPx() }
    MessageBody(
        modifier = modifier
            .offset { IntOffset(offset.value.roundToInt(), 0) }
            .graphicsLayer { alpha = 1f - (abs(offset.value) / (dismissPx * 2)).coerceIn(0f, 1f) }
            .draggable(
                orientation = Orientation.Horizontal,
                state = rememberDraggableState { delta -> scope.launch { offset.snapTo(offset.value + delta) } },
                onDragStopped = {
                    if (abs(offset.value) > dismissPx) {
                        onSwipeDismiss()
                    } else {
                        offset.animateTo(0f, MorningMotion.spatial(MorningMotion.SpatialDefault, reduceMotion))
                    }
                },
            ),
    ) {
        Text(
            text = text,
            style = MorningTheme.typography.bodyMedium,
            color = MorningTheme.colors.textInverse,
            modifier = Modifier.weight(1f),
        )
        // 피그마 Snackbar: 되돌리기 `Body/Medium Strong` `sky/2`, 글과 사이 12.
        Text(
            text = actionLabel,
            style = MorningTheme.typography.bodyMediumStrong,
            color = MorningTheme.colors.sky2,
            modifier = Modifier
                .morningClickable(haptic = MorningHaptic.Press, onClick = onAction)
                .padding(vertical = MorningDimens.space8),
        )
    }
}

@Composable
private fun MessageBody(
    modifier: Modifier = Modifier,
    fill: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    // 12-05 FB-20-3: 모서리 `radius/full`(999), 바탕 `text/secondary`, 안쪽 위아래 16, 좌우 20(TSK-488, 피그마 `1867:38990`).
    val shape = RoundedCornerShape(MorningDimens.radiusFull)
    Row(
        modifier = modifier
            .then(if (fill) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = MessageMinHeight)
            .morningShadow(MorningShadows.float, shape)
            .background(MorningTheme.colors.textSecondary, shape)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = MorningDimens.space20, vertical = MorningDimens.space16),
        horizontalArrangement = Arrangement.spacedBy(MorningDimens.space12),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * 토스트와 스낵바를 띄우는 자리. 아래에서 스프링(`spatialDefault`)으로 올라와 머물다 아래로 사라져요.
 * [message]가 null이면 숨어요. 바뀐 메시지는 [content]로 그려요.
 */
@Composable
fun <T : Any> MorningMessageHost(
    message: T?,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    val reduceMotion = MorningTheme.reduceMotion
    // 사라지는 동안에도 마지막 메시지를 그대로 그려요.
    val last = remember { arrayOfNulls<Any>(1) }
    if (message != null) last[0] = message
    Box(modifier = modifier.fillMaxWidth()) {
        AnimatedVisibility(
            visible = message != null,
            enter = slideInVertically(MorningMotion.spatial(MorningMotion.SpatialDefault, reduceMotion)) { it } +
                fadeIn(MorningMotion.effects(MorningMotion.EffectsDefault)),
            exit = slideOutVertically(MorningMotion.spatial(MorningMotion.SpatialDefault, reduceMotion)) { it } +
                fadeOut(MorningMotion.effects(MorningMotion.EffectsDefault)),
        ) {
            @Suppress("UNCHECKED_CAST")
            (last[0] as? T)?.let { content(it) }
        }
    }
}
