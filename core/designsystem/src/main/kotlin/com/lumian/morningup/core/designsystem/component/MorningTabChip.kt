package com.lumian.morningup.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

/** 피그마 Tab Chip 높이 36, 안 좌우 12. */
private val TabChipHeight = 36.dp
private val TabChipBorderSelected = 1.5.dp
private val TabChipBorderDefault = 1.dp

/**
 * 테두리선 버튼형 탭(피그마 `Tab Chip` `1509:27124`, 11-29 사용자 지시, ISS-091). 칠은 둘 다 `surface/card`.
 * 고른 칸은 `primary/default` 1.5 선과 `Body/Small Strong` `primary/text`, 안 고른 칸은 `border/default` 1 선과
 * `Body/Small` `text/tertiary`. 선택 버튼은 칠로만 고른다는 규칙의 예외이고 알람음, 자주 묻는 질문 탭에만 써요.
 */
@Composable
fun MorningTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MorningTheme.colors
    val line by animateColorAsState(
        targetValue = if (selected) colors.primaryDefault else colors.borderDefault,
        animationSpec = MorningMotion.effects(MorningMotion.EffectsFast),
        label = "tabChipLine",
    )
    val shape = RoundedCornerShape(MorningDimens.radiusChip)
    Box(
        modifier = modifier
            .height(TabChipHeight)
            .semantics { this.selected = selected }
            .morningClickable(haptic = MorningHaptic.Tick, role = Role.Tab, onClick = onClick)
            .background(colors.surfaceCard, shape)
            .border(if (selected) TabChipBorderSelected else TabChipBorderDefault, line, shape)
            .padding(horizontal = MorningDimens.space12),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = if (selected) MorningTheme.typography.bodySmallStrong else MorningTheme.typography.bodySmall,
            color = if (selected) colors.primaryText else colors.textTertiary,
        )
    }
}
