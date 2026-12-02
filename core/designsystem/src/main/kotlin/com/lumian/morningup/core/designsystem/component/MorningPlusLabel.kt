package com.lumian.morningup.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningFixedColors
import com.lumian.morningup.core.designsystem.theme.Pretendard

/** PLUS+ 라벨 칠: 왼쪽 위 보라에서 오른쪽 아래 빨강으로(피그마 `Plus Label / Small`의 방사 그라데이션을 대각선으로 옮김). */
val PlusLabelBrush: Brush = Brush.linearGradient(
    0f to MorningFixedColors.PlusViolet,
    0.46f to MorningFixedColors.PlusIndigo,
    1f to MorningFixedColors.PlusRed,
    start = Offset.Zero,
    end = Offset.Infinite,
)

/** Crazy Mode 카드 테두리, 머리 칠에 쓰는 가로 그라데이션(보라 → 남보라 46% → 빨강). */
fun plusHorizontalBrush(alpha: Float = 1f): Brush = Brush.horizontalGradient(
    0f to MorningFixedColors.PlusViolet.copy(alpha = alpha),
    0.46f to MorningFixedColors.PlusIndigo.copy(alpha = alpha),
    1f to MorningFixedColors.PlusRed.copy(alpha = alpha),
)

/**
 * Plus 기능 이름 옆 작은 라벨(피그마 `Plus Label / Small` `1305:22786`, 결정 207, 212). 안 여백 6, 2, 모서리 6, 흰 글 11.
 * 피그마 글꼴 Cal Sans는 앱에 없어 Pretendard로 그리고, 굵기는 피그마 `Badge/Plus` Regular 11/14를 따라요(ISS-109).
 */
@Composable
fun MorningPlusLabel(modifier: Modifier = Modifier) {
    Text(
        text = "PLUS+",
        style = TextStyle(
            fontFamily = Pretendard,
            fontWeight = FontWeight.Normal,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            color = Color.White,
        ),
        modifier = modifier
            .background(PlusLabelBrush, RoundedCornerShape(MorningDimens.radiusCheckbox))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}
