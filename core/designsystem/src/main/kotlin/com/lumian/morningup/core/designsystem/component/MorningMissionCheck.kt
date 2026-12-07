package com.lumian.morningup.core.designsystem.component

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

private val CheckSize = 24.dp
private val CheckIcon = MorningDimens.iconSm
private val OffStroke = 1.5.dp

/**
 * S1-2 미션 카드 오른쪽 체크(피그마 Mission Check `341:1053`, 24 둥근 사각 `radius/checkbox` 6, ISS-090, TSK-495). 고르면 `primary/default` 칠에 체크 16,
 * 안 고르면 `text/disabled` 1.5 테두리 빈 칸(체크박스 예외 규칙과 같은 모양).
 */
@Composable
fun MorningMissionCheck(selected: Boolean, modifier: Modifier = Modifier) {
    val colors = MorningTheme.colors
    // 고를 때 원이 움찔하고 체크가 한 획으로 그려져요(결정 241, TSK-435).
    AnimatedCheckBox(
        selected = selected,
        shape = RoundedCornerShape(MorningDimens.radiusCheckbox),
        boxSize = CheckSize,
        checkSize = CheckIcon,
        offStrokeWidth = OffStroke,
        fill = colors.primaryDefault,
        check = colors.primaryOn,
        offStroke = colors.textDisabled,
        modifier = modifier,
    )
}
