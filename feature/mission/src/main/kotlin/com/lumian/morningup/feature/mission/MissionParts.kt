package com.lumian.morningup.feature.mission

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.perform
import com.lumian.morningup.core.designsystem.theme.MissionColors
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

/** 흔들기 왕복 수(세 번, 약 0.3초). */
private const val SHAKE_STEPS = 4

/** 미션 키 공통: 높이 56, 모서리 `radius/tile`(ISS-103), 누르면 0.94배. */
internal val MissionKeyHeight = 56.dp
internal val MissionKeyRadius = MorningDimens.radiusTile
internal val MissionGap = 10.dp
private const val KEY_PRESS_SCALE = 0.94f

/** 피그마 Mission Answer, Mission Input: 높이 64, 모서리 `radius/tile`(ISS-103). */
internal val MissionRowHeight = 64.dp
internal val MissionRowRadius = MorningDimens.radiusTile

/** 좌우로 짧게 흔들고 제자리로 와요(dev-plan 오답). */
internal suspend fun Animatable<Float, AnimationVector1D>.shakeSideways(distance: Float) {
    repeat(SHAKE_STEPS) { step ->
        animateTo(if (step % 2 == 0) distance else -distance, MorningMotion.effects(MorningMotion.EffectsFast))
    }
    animateTo(0f, MorningMotion.effects(MorningMotion.EffectsFast))
}

/** 미션 화면 글자(피그마 11-16 통일 규칙). 토큰 글꼴에서 크기와 굵기만 바꿔 써요. */
internal object MissionText {
    /** 분야, 동작 안내: SemiBold 15. */
    val guide: TextStyle
        @Composable get() = MorningTheme.typography.bodyMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold)

    /** 보조 안내: SemiBold 14. */
    val hint: TextStyle
        @Composable get() = MorningTheme.typography.bodySmall.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold)

    /** 퀴즈 문제: ExtraBold 24, 줄 간격 135%. */
    val question: TextStyle
        @Composable get() = MorningTheme.typography.headlineLarge.copy(
            fontSize = 24.sp,
            lineHeight = 32.4.sp,
            fontWeight = FontWeight.ExtraBold,
        )

    /** 답 줄, 키 글자: SemiBold 18 / 24. */
    val answer: TextStyle
        @Composable get() = MorningTheme.typography.bodyMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold)

    val key: TextStyle
        @Composable get() = MorningTheme.typography.headlineNumber.copy(
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
        )

    /** 떨어지는 단어: Bold 18. */
    val word: TextStyle
        @Composable get() = MorningTheme.typography.bodyMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold)

    /** 입력칸 값: Bold 22(TSK-393, 28에서 줄임). */
    val input: TextStyle
        @Composable get() = MorningTheme.typography.headlineNumber.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold)
}

/** 피그마 Mission Input 인스턴스(TSK-393): 200x56, 모서리 16, 흰 1px 테두리(오답 빨간 2px), 커서 2x24, 간격 4. */
private val InputWidth = 200.dp
private val InputHeight = 56.dp
private val InputBorder = 1.dp
private val WrongBorder = 2.dp
private val InputCursorWidth = 2.dp
private val InputCursorHeight = 24.dp
private val InputCursorGap = 4.dp

/**
 * 미션 입력칸(TSK-393, 결정 254 묶음). 흰 10% 칠에 흰 1px 테두리, 가운데 값(Bold 22)과 흰 커서. 엔터 버튼은 없고
 * 정답을 치는 순간 저절로 넘어가요. [wrong]이면(결정 93) 테두리 2px와 값 글자만 `status/error`로 바꿔요.
 * 값이 비면 [placeholder]를 흐리게 보여 줘요(없으면 커서만). 화면 가운데에 놓는 건 부르는 쪽이에요.
 */
@Composable
internal fun MissionInputField(
    value: String,
    wrong: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    fill: Color = MissionColors.Fill,
    placeholder: String? = null,
) {
    val error = MorningTheme.colors.statusError
    val shape = RoundedCornerShape(MissionRowRadius)
    val description = stringResource(R.string.mission_math_input_description, value)
    Row(
        modifier = modifier
            .size(InputWidth, InputHeight)
            .background(fill, shape)
            .border(if (wrong) WrongBorder else InputBorder, if (wrong) error else MissionColors.Text, shape)
            .testTag(tag)
            .semantics { contentDescription = description },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (value.isEmpty() && placeholder != null) {
            Text(text = placeholder, style = MorningTheme.typography.bodyMedium, color = MissionColors.TextHint)
        } else {
            Text(
                text = value,
                style = MissionText.input,
                color = if (wrong) error else MissionColors.Text,
                maxLines = 1,
            )
            if (!wrong) {
                if (value.isNotEmpty()) Spacer(Modifier.width(InputCursorGap))
                Box(Modifier.width(InputCursorWidth).height(InputCursorHeight).background(MissionColors.Text))
            }
        }
    }
}

/** 미션 키 한 칸(흰색 10% 칠, 눌림 18%, 0.94배, `KEYBOARD_TAP`). */
@Composable
internal fun MissionKeyBox(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    rest: Color = MissionColors.Fill,
    height: Dp = MissionKeyHeight,
    radius: Dp = MissionKeyRadius,
    content: @Composable () -> Unit,
) {
    val reduceMotion = MorningTheme.reduceMotion
    val view = LocalView.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) KEY_PRESS_SCALE else 1f,
        animationSpec = MorningMotion.spatial(MorningMotion.SpatialFast, reduceMotion = false),
        label = "missionKeyScale",
    )
    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(if (pressed) MissionColors.FillPressed else rest, RoundedCornerShape(radius))
            .clickable(interactionSource = interaction, indication = null, role = Role.Button) {
                view.perform(MorningHaptic.KeyTap)
                onClick()
            }
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
