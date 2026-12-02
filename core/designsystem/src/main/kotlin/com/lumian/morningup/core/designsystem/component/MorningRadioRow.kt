package com.lumian.morningup.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

internal val RadioSize = 20.dp
internal val RadioDot = 8.dp
private val RadioOffStroke = 1.5.dp

/**
 * 피그마 Radio(`148:69`). 지름 20. 고르면 `primary/default` 칠 원 안에 흰 점, 안 고르면 `text/disabled` 선 원
 * (라디오 부품 모양 그대로. 줄 자체에는 배경 칠이 없어요).
 *
 * 움직임(결정 241, 견본 라디오 B, TSK-435): 누르면 원이 0.82배로 움찔하고, 묶음([MorningSettingsCard]) 안에서는
 * 고른 표시 하나가 새 줄로 미끄러져 가요([RadioIndicatorState]). 묶음 밖(목록 속)에서는 고를 때 표시가 세로로 늘었다
 * 돌아오며 나타나요. '애니메이션 줄이기'면 움찔과 늘어남 없이 150ms로 바뀌어요.
 */
@Composable
fun MorningRadio(selected: Boolean, modifier: Modifier = Modifier, pressed: Boolean = false) {
    val colors = MorningTheme.colors
    val reduceMotion = MorningTheme.reduceMotion
    val group = LocalRadioIndicator.current
    val squeezed = pressed && !reduceMotion
    val pressScale by animateFloatAsState(
        targetValue = if (squeezed) MorningMotion.RADIO_PRESS_SCALE else 1f,
        animationSpec = if (squeezed) {
            tween(MorningMotion.CONTROL_PRESS_MILLIS)
        } else {
            // 놓을 때 튕김은 약하게(감쇠 0.75). 원이 제자리보다 크게 부풀지 않아요.
            MorningMotion.spatial(MorningMotion.ControlGlide, reduceMotion)
        },
        label = "radioPress",
    )
    val ring = Modifier
        .size(RadioSize)
        .graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        }
        .border(RadioOffStroke, colors.textDisabled, CircleShape)
        // 움직임은 라디오 원 안에서만 보여요(사용자 지적 12-02: 고를 때 배경이 영역 밖으로 튀어나감).
        .clip(CircleShape)
    if (group != null) {
        GroupedRadio(group, selected, reduceMotion, modifier.then(ring))
    } else {
        LoneRadio(selected, reduceMotion, modifier.then(ring))
    }
}

/** 묶음이 고른 표시를 그려요. 이 라디오는 선 원과 자기 자리만 알려 줘요. */
@Composable
private fun GroupedRadio(group: RadioIndicatorState, selected: Boolean, reduceMotion: Boolean, modifier: Modifier) {
    val key = remember { Any() }
    var coords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    DisposableEffect(group) { onDispose { group.release(key) } }
    SideEffect {
        if (selected) coords?.let(group::centerOf)?.let { group.select(key, it, reduceMotion) }
    }
    Box(
        Modifier
            .onGloballyPositioned {
                coords = it
                if (selected) group.centerOf(it)?.let { at -> group.select(key, at, reduceMotion) }
            }
            .then(modifier),
    )
}

/** 묶음 밖 라디오. 고를 때 칠 원은 제자리에서 나타나고, 가운데 점만 원 안에서 세로로 살짝 늘었다 돌아와요. */
@Composable
private fun LoneRadio(selected: Boolean, reduceMotion: Boolean, modifier: Modifier) {
    val colors = MorningTheme.colors
    val stretch = remember { Animatable(1f) }
    var wasSelected by remember { mutableStateOf(selected) }
    LaunchedEffect(selected) {
        if (selected && !wasSelected && !reduceMotion) {
            stretch.snapTo(1f)
            stretch.animateTo(
                1f,
                keyframes {
                    durationMillis = MorningMotion.RADIO_STRETCH_MILLIS
                    RadioSoftStretchY at MorningMotion.RADIO_STRETCH_MILLIS / 2
                },
            )
        }
        wasSelected = selected
    }
    val fillAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = MorningMotion.effects(MorningMotion.EffectsFast),
        label = "radioFill",
    )
    Box(
        modifier.drawWithContent {
            drawContent()
            if (fillAlpha > 0f) {
                drawCircle(colors.primaryDefault.copy(alpha = fillAlpha), radius = RadioSize.toPx() / 2)
                scale(scaleX = radioSoftSqueeze(stretch.value), scaleY = stretch.value) {
                    drawCircle(colors.primaryOn.copy(alpha = fillAlpha), radius = RadioDot.toPx() / 2)
                }
            }
        },
    )
}

/**
 * 라디오 늘어남은 견본(세로 1.4배)보다 약하게 세로 1.15배, 가로 0.95배로 해요(12-02 사용자 지적, 영역 밖으로 튀어나감).
 * 공통 토큰 [MorningMotion.RADIO_STRETCH_Y]는 그대로 두고 라디오 부품 안에서만 줄여요.
 */
internal const val RadioSoftStretchY = 1.15f
private const val RADIO_SOFT_STRETCH_X = 0.95f
private const val RADIO_SOFT_SQUEEZE_PER_STRETCH = (1f - RADIO_SOFT_STRETCH_X) / (RadioSoftStretchY - 1f)

internal fun radioSoftSqueeze(stretch: Float): Float = 1f - (stretch - 1f) * RADIO_SOFT_SQUEEZE_PER_STRETCH

/**
 * 피그마 Radio Row(`148:92`). 왼쪽 라디오, 사이 `space/8`, 이름. 고른 줄은 이름이 `primary/text` 굵은 글자예요
 * (설정 줄 값 글자의 파란색 금지와는 다른 부품). 카드 안에서는 줄 높이 `size/row` 36이에요.
 */
@Composable
fun MorningRadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MorningTheme.colors
    val typography = MorningTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(MorningDimens.sizeRow)
            .semantics { this.selected = selected }
            .morningClickable(
                haptic = MorningHaptic.Tick,
                role = Role.RadioButton,
                interactionSource = interactionSource,
                // 줄 대신 라디오 원이 움찔해요(견본 라디오 B 눌림 0.82배).
                scaleOnPress = false,
                onClick = onClick,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8),
    ) {
        MorningRadio(selected = selected, pressed = pressed)
        Text(
            text = label,
            style = if (selected) typography.bodyMediumStrong else typography.bodyMedium,
            color = if (selected) colors.primaryText else colors.textPrimary,
        )
    }
}
