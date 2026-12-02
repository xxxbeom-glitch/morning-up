package com.lumian.morningup.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

/**
 * 피그마 Day Chip(`112:54`). 36 정사각, 모서리 `radius/chip` 10.
 * 고름: `primary/subtle` 바탕 + 안쪽 테두리 `stroke/1` `primary/default`(11-29 고른 요일 테두리 한 줄, '칠로만' 규칙의 예외)
 * + `Body/Small Strong` `primary/text`.
 * 안 고름: `background/raised` 바탕 + `Body/Small` `text/tertiary`, 칸 전체 투명도 50%(결정 76).
 */
private const val UNSELECTED_ALPHA = 0.5f

/** 피그마 `stroke/1`. */
private val DayChipStroke = 1.dp

@Composable
fun MorningDayChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = label,
) {
    val colors = MorningTheme.colors
    val fill by animateColorAsState(
        targetValue = if (selected) colors.primarySubtle else colors.backgroundRaised,
        animationSpec = MorningMotion.effects(MorningMotion.EffectsFast),
        label = "dayChipFill",
    )
    val text by animateColorAsState(
        targetValue = if (selected) colors.primaryText else colors.textTertiary,
        animationSpec = MorningMotion.effects(MorningMotion.EffectsFast),
        label = "dayChipText",
    )
    val stroke by animateColorAsState(
        targetValue = if (selected) colors.primaryDefault else colors.primaryDefault.copy(alpha = 0f),
        animationSpec = MorningMotion.effects(MorningMotion.EffectsFast),
        label = "dayChipStroke",
    )
    val shape = RoundedCornerShape(MorningDimens.radiusChip)
    Box(
        modifier = modifier
            .size(MorningDimens.sizeChip)
            .alpha(if (selected) 1f else UNSELECTED_ALPHA)
            .semantics {
                this.selected = selected
                this.contentDescription = contentDescription
            }
            .morningClickable(haptic = MorningHaptic.Tick, role = Role.Checkbox, onClick = onClick)
            .background(fill, shape)
            .border(DayChipStroke, stroke, shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = if (selected) MorningTheme.typography.bodySmallStrong else MorningTheme.typography.bodySmall,
            color = text,
        )
    }
}
