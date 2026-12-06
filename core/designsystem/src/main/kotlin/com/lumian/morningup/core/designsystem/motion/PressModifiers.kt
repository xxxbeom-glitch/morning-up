package com.lumian.morningup.core.designsystem.motion

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import com.lumian.morningup.core.designsystem.theme.LocalReduceMotion

/**
 * 누르는 동안 0.96배로 줄었다가 놓으면 스프링으로 돌아와요. 물결 효과는 쓰지 않아요.
 * '애니메이션 줄이기'면 크기는 그대로 둬요.
 */
fun Modifier.pressScale(interactionSource: MutableInteractionSource): Modifier = composed {
    val reduceMotion = LocalReduceMotion.current
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) MorningMotion.PRESS_SCALE else 1f,
        animationSpec = MorningMotion.spatial(MorningMotion.SpatialFast, reduceMotion = false),
        label = "pressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** 누름 크기 반응 + 진동 + 클릭. 앱의 누를 수 있는 부품은 이것을 써요. */
fun Modifier.morningClickable(
    haptic: MorningHaptic? = MorningHaptic.Press,
    enabled: Boolean = true,
    role: Role? = Role.Button,
    interactionSource: MutableInteractionSource? = null,
    scaleOnPress: Boolean = true,
    onClick: () -> Unit,
): Modifier = composed {
    // 부품이 눌림 상태를 따로 쓰려면(라디오 눌림, TSK-435) 자기 interactionSource를 넘겨요.
    val ownSource = remember { MutableInteractionSource() }
    val interactionSource = interactionSource ?: ownSource
    val view = LocalView.current
    // 12-06 메모 13: 시트를 여는 줄(볼륨, 캐치미)은 눌림이 끝났다는 신호를 놓치면 0.96배로 줄어든 채 남아
    // 시트를 닫은 뒤 줄이 안쪽으로 들여 쓴 것처럼 보였어요. 눌림을 직접 세고, 클릭되면 반드시 원래 크기로 돌려요.
    var pressed by remember { mutableStateOf(false) }
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> pressed = true
                is PressInteraction.Release, is PressInteraction.Cancel -> pressed = false
            }
        }
    }
    // 안쪽 컨트롤이 따로 눌리는 움직임을 가지면(라디오 줄) 줄 전체는 줄이지 않아요.
    this
        .then(if (scaleOnPress) Modifier.pressScale(pressed) else Modifier)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            role = role,
        ) {
            pressed = false
            haptic?.let(view::perform)
            onClick()
        }
}

/** [pressed]일 때 0.96배로 줄고, 아니면 스프링으로 1배로 돌아와요. '애니메이션 줄이기'면 크기는 그대로예요. */
private fun Modifier.pressScale(pressed: Boolean): Modifier = composed {
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) MorningMotion.PRESS_SCALE else 1f,
        animationSpec = MorningMotion.spatial(MorningMotion.SpatialFast, reduceMotion = false),
        label = "pressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
