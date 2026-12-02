package com.lumian.morningup.core.designsystem.component

import android.graphics.Matrix
import android.graphics.RadialGradient
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.R
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningFixedColors

/**
 * PLUS+ 라벨 칠: 피그마 `Plus Label / Small`(`1305:22786`)의 방사 그라데이션(ISS-133).
 * 피그마 SVG 내보내기의 그라데이션 행렬(43 x 18 기준)을 그대로 쓰고, 그리는 크기에 맞춰 늘려요.
 * 보라 0, 남보라 0.46, 빨강 1.
 */
val PlusLabelBrush: Brush = object : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        val shader = RadialGradient(
            0f,
            0f,
            1f,
            intArrayOf(
                MorningFixedColors.PlusViolet.toArgb(),
                MorningFixedColors.PlusIndigo.toArgb(),
                MorningFixedColors.PlusRed.toArgb(),
            ),
            floatArrayOf(0f, PLUS_MID_STOP, 1f),
            android.graphics.Shader.TileMode.CLAMP,
        )
        val sx = size.width / PLUS_LABEL_W
        val sy = size.height / PLUS_LABEL_H
        // SVG matrix(31.7722 41.7692 -63.1817 44.8483 5.49444 -8.76923)를 크기에 맞춘 것.
        val matrix = Matrix().apply {
            setValues(
                floatArrayOf(
                    31.7722f * sx, -63.1817f * sx, 5.49444f * sx,
                    41.7692f * sy, 44.8483f * sy, -8.76923f * sy,
                    0f, 0f, 1f,
                ),
            )
        }
        shader.setLocalMatrix(matrix)
        return shader
    }
}

private const val PLUS_MID_STOP = 0.461538f
private const val PLUS_LABEL_W = 43f
private const val PLUS_LABEL_H = 18f

/** Crazy Mode 카드 테두리, 머리 칠에 쓰는 가로 그라데이션(보라 → 남보라 46% → 빨강). */
fun plusHorizontalBrush(alpha: Float = 1f): Brush = Brush.horizontalGradient(
    0f to MorningFixedColors.PlusViolet.copy(alpha = alpha),
    0.46f to MorningFixedColors.PlusIndigo.copy(alpha = alpha),
    1f to MorningFixedColors.PlusRed.copy(alpha = alpha),
)

/**
 * Plus 기능 이름 옆 작은 라벨(피그마 `Plus Label / Small` `1305:22786`, 결정 207, 212). 안 여백 6, 2, 모서리 6.
 * 글자는 피그마 Cal Sans 글자를 outline 경로로 내보낸 벡터(`plus_label_text`, 31 x 14)예요(ISS-109).
 * 화면 읽기와 시험에는 'PLUS+' 글로 알려요.
 */
@Composable
fun MorningPlusLabel(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.plus_label_text),
        contentDescription = null,
        modifier = modifier
            .clearAndSetSemantics { text = AnnotatedString(PLUS_LABEL_TEXT) }
            .background(PlusLabelBrush, RoundedCornerShape(MorningDimens.radiusCheckbox))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

private const val PLUS_LABEL_TEXT = "PLUS+"
