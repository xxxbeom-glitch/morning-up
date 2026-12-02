package com.lumian.morningup.core.designsystem.component

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

private val CheckIconSize = 14.dp
private val OffStroke = 1.5.dp

/**
 * 피그마 Select Mark(`189:1410`). 20 둥근 사각(모서리 6).
 * On은 `primary/default` 칠에 흰 체크 14, Off는 `text/disabled` 1.5 테두리 빈 사각
 * (칠로만 고르는 규칙의 예외, 11-16 사용자 결정).
 * [shape]를 원으로 주면 Background Tile 체크(`121:333`, 원 20)로 써요.
 */
@Composable
fun MorningSelectMark(
    selected: Boolean,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(MorningDimens.radiusCheckbox),
) {
    val colors = MorningTheme.colors
    // 고를 때 칸이 움찔하고 체크가 한 획으로 그려져요(결정 241, TSK-435).
    AnimatedCheckBox(
        selected = selected,
        shape = shape,
        boxSize = MorningDimens.sizeCheckbox,
        checkSize = CheckIconSize,
        offStrokeWidth = OffStroke,
        fill = colors.primaryDefault,
        check = colors.textInverse,
        offStroke = colors.textDisabled,
        modifier = modifier,
    )
}
