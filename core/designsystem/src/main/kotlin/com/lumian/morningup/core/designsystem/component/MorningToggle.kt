package com.lumian.morningup.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.perform
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningShadows
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.designsystem.theme.morningShadow

/**
 * 토글 크기. [markX]와 [markHeight]는 켬 세로선 `on-mark`의 틀 안 x와 높이예요(피그마 `Toggle` 112:49, 11-30 TSK-394).
 */
enum class MorningToggleSize(val width: Dp, val height: Dp, val markX: Dp, val markHeight: Dp) {
    Default(MorningDimens.sizeSwitchW, MorningDimens.sizeSwitchH, 10.75.dp, 8.dp),
    Small(MorningDimens.sizeSwitchSmW, MorningDimens.sizeSwitchSmH, 8.75.dp, 6.dp),
}

/** 켬 세로선 두께. */
private val MarkWidth = 1.5.dp

/** 홈 알람 카드 토글(Icon=Yes)의 손잡이 안 체크, X 아이콘 크기. */
private val KnobIconSize = 14.dp

/** 손잡이가 누르는 동안 옆으로 늘어나는 길이. */
private val KnobStretch = 4.dp

/** 비활성 토글 투명도(design-system 설정 줄 규칙). */
private const val DISABLED_ALPHA = 0.45f

/**
 * 피그마 Toggle. 켜짐 `primary/default`, 꺼짐 `control/track-off`, 손잡이 `control/knob` + `shadow/knob`.
 * 틀과 손잡이 모두 완전히 둥글어요. 켜면 손잡이 왼쪽 빈 곳에 흰 세로선이 생겨요(11-30 TSK-394 확정).
 * [knobIcons]를 켜면(홈 알람 카드, Icon=Yes) 세로선 대신 손잡이 안에 켬 체크, 끔 X 아이콘을 그려요.
 * 손잡이는 스프링으로 미끄러지고, 누르는 동안 살짝 늘어나요. 켜고 끌 때 TOGGLE 진동을 울려요.
 */
@Composable
fun MorningToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    size: MorningToggleSize = MorningToggleSize.Default,
    enabled: Boolean = true,
    knobIcons: Boolean = false,
) {
    val colors = MorningTheme.colors
    val reduceMotion = MorningTheme.reduceMotion
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val inset = MorningDimens.sizeSwitchInset
    val knob = size.height - inset * 2
    val knobWidth by animateDpAsState(
        targetValue = if (pressed && enabled && !reduceMotion) knob + KnobStretch else knob,
        animationSpec = MorningMotion.spatial(MorningMotion.SpatialFast, reduceMotion),
        label = "knobWidth",
    )
    val travel = size.width - inset * 2 - knobWidth
    val knobOffset by animateDpAsState(
        targetValue = if (checked) travel else 0.dp,
        animationSpec = MorningMotion.spatial(MorningMotion.SpatialDefault, reduceMotion),
        label = "knobOffset",
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.primaryDefault else colors.controlTrackOff,
        animationSpec = MorningMotion.effects(MorningMotion.EffectsDefault),
        label = "trackColor",
    )
    val markAlpha by animateFloatAsState(
        targetValue = if (checked && !knobIcons) 1f else 0f,
        animationSpec = MorningMotion.effects(MorningMotion.EffectsDefault),
        label = "markAlpha",
    )

    Box(
        modifier = modifier
            .size(size.width, size.height)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .background(trackColor, RoundedCornerShape(MorningDimens.radiusFull))
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Switch,
            ) { next ->
                view.perform(if (next) MorningHaptic.ToggleOn else MorningHaptic.ToggleOff)
                onCheckedChange(next)
            }
            .padding(inset),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (markAlpha > 0f) {
            Box(
                Modifier
                    .offset(x = size.markX - inset)
                    .size(MarkWidth, size.markHeight)
                    .alpha(markAlpha)
                    .background(colors.surfaceCard, RoundedCornerShape(MorningDimens.radiusFull)),
            )
        }
        Box(
            Modifier
                .offset { IntOffset(knobOffset.roundToPx(), 0) }
                .size(knobWidth, knob)
                .morningShadow(MorningShadows.knob, CircleShape)
                .background(colors.controlKnob, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (knobIcons) {
                Icon(
                    imageVector = if (checked) Lucide.Check else Lucide.X,
                    contentDescription = null,
                    tint = if (checked) colors.primaryDefault else colors.controlTrackOff,
                    modifier = Modifier.size(KnobIconSize),
                )
            }
        }
    }
}
