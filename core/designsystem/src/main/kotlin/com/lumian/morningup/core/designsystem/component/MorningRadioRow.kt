package com.lumian.morningup.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.AudioLines
import com.composables.icons.lucide.Lucide
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.motion.perform
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

internal val RadioSize = 20.dp
internal val RadioDot = 10.dp
internal val RadioStroke = 2.dp

/**
 * 라디오 줄을 담은 판의 좌우 안 여백(카드 24, 시트 24). 피그마 Radio Row는 판 끝에서 끝까지 펴지고 안에 좌우 24를
 * 두므로, 줄이 이만큼 양옆으로 넓어져요(ISS-127). 판이 아니면 0이에요.
 */
internal val LocalRowBleed = staticCompositionLocalOf { 0.dp }

/**
 * 피그마 Radio(`148:69`). 지름 20, 선 2(`stroke/2`). 고르면 `primary/default` 테두리 원 안에 `primary/default` 점 10,
 * 안 고르면 `control/track-off` 테두리 원(ISS-127. 줄 자체에는 배경 칠이 없어요).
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
        .border(RadioStroke, colors.controlTrackOff, CircleShape)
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

/** 묶음 밖 라디오. 고를 때 파란 테두리는 제자리에서 나타나고, 가운데 점만 원 안에서 세로로 살짝 늘었다 돌아와요. */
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
                    MorningMotion.RADIO_STRETCH_Y at MorningMotion.RADIO_STRETCH_MILLIS / 2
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
                val stroke = RadioStroke.toPx()
                drawCircle(
                    colors.primaryDefault.copy(alpha = fillAlpha),
                    radius = (RadioSize.toPx() - stroke) / 2,
                    style = Stroke(stroke),
                )
                scale(scaleX = radioSoftSqueeze(stretch.value), scaleY = stretch.value) {
                    drawCircle(colors.primaryDefault.copy(alpha = fillAlpha), radius = RadioDot.toPx() / 2)
                }
            }
        },
    )
}

/** 라디오 늘어남: 세로 [MorningMotion.RADIO_STRETCH_Y]만큼 늘 때 가로는 [MorningMotion.RADIO_STRETCH_X]까지 줄어요. */
private const val RADIO_SOFT_SQUEEZE_PER_STRETCH =
    (1f - MorningMotion.RADIO_STRETCH_X) / (MorningMotion.RADIO_STRETCH_Y - 1f)

internal fun radioSoftSqueeze(stretch: Float): Float = 1f - (stretch - 1f) * RADIO_SOFT_SQUEEZE_PER_STRETCH

/**
 * 피그마 Radio Row(`148:92`). 높이 `size/row-plain` 44, 좌우 24, 모서리 `radius/tile`. 왼쪽 라디오, 사이 `space/8`, 이름.
 * 고른 줄은 이름이 `primary/text` 굵은 글자예요(설정 줄 값 글자의 파란색 금지와는 다른 부품).
 * 카드나 시트 안에서는 판의 좌우 여백만큼 양옆으로 넓어져 판 끝에서 끝까지 펴져요([LocalRowBleed], ISS-127).
 * [playing]이면 라디오와 이름 사이에 미리 듣는 중 표시(피그마 `icon/audio-lines` 16, `primary/text`, TSK-373)를 둬요.
 */
@Composable
fun MorningRadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    playing: Boolean = false,
) {
    val colors = MorningTheme.colors
    val typography = MorningTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val bleed = LocalRowBleed.current
    Row(
        modifier = modifier
            .bleedHorizontally(bleed)
            .fillMaxWidth()
            .height(MorningDimens.sizeRowPlain)
            .clip(RoundedCornerShape(MorningDimens.radiusTile))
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
        Spacer(Modifier.width(MorningDimens.space24 - MorningDimens.space8))
        MorningRadio(selected = selected, pressed = pressed)
        if (playing) {
            Icon(
                imageVector = PlayingIcon,
                contentDescription = null,
                tint = colors.primaryText,
                modifier = Modifier.size(MorningDimens.iconSm),
            )
        }
        Text(
            text = label,
            style = if (selected) typography.bodyMediumStrong else typography.bodyMedium,
            color = if (selected) colors.primaryText else colors.textPrimary,
            modifier = Modifier.weight(1f).padding(end = MorningDimens.space24),
        )
    }
}

/**
 * 알람음 카드 줄(피그마 S5 카드형 `1854:33311`, FB-09). 높이 48(TSK-505로 56에서 한 단계 줄임, 듣는 중도 같음), 라디오 24,
 * 사이 12, 이름 `Body/Large`(고르면 `primary/text`, 아니면 `text/body`), 미리 듣는 중이면 오른쪽 끝에 `audio-lines` 30
 * (`primary/default`). 카드 안 여백만큼 누르는 곳이 넓어지는 건 [MorningRadioRow]와 같아요.
 * TSK-505: 고른 표시가 줄 사이를 미끄러지는 전환(결정 241)과 움찔, 늘어남을 빼고 기본 동작만 둬요. 누르면 기본 물결
 * 효과, 고르면 Material 라디오처럼 가운데 점이 100ms에 커지며 나타나요([PlainRadio]).
 */
@Composable
fun MorningSoundRadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    playing: Boolean = false,
) {
    val colors = MorningTheme.colors
    val view = LocalView.current
    val bleed = LocalRowBleed.current
    Row(
        modifier = modifier
            .bleedHorizontally(bleed)
            .fillMaxWidth()
            // TSK-505: 줄은 늘 48이에요. 전엔 위아래 여백 12에 듣는 중 표시 30이 더해져 듣는 줄만 54로 커지고 아래 줄이
            // 밀렸어요. 위아래 여백 없이 48 안 가운데에 두면 라디오 24, 이름 24, 표시 30 모두 들어가요. 글자를 아주 크게
            // 키워 이름이 두 줄이 될 때만 늘어나요.
            .heightIn(min = SoundRowHeight)
            .clip(RoundedCornerShape(MorningDimens.radiusTile))
            .semantics { this.selected = selected }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                role = Role.RadioButton,
            ) {
                view.perform(MorningHaptic.Tick)
                onClick()
            }
            .padding(horizontal = bleed),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MorningDimens.space12),
    ) {
        // ISS-218: 피그마 Radio 자리 24 안에 원 20을 가운데 두어 이름이 x 76에 와요.
        Box(Modifier.size(SoundRadioSlot), contentAlignment = Alignment.Center) {
            PlainRadio(selected = selected)
        }
        Text(
            text = label,
            style = MorningTheme.typography.bodyLarge,
            color = if (selected) colors.primaryText else colors.textBody,
            modifier = Modifier.weight(1f),
        )
        if (playing) {
            Icon(
                imageVector = Lucide.AudioLines,
                contentDescription = null,
                tint = colors.primaryDefault,
                modifier = Modifier.size(SoundPlayingIconSize),
            )
        }
    }
}

/** 피그마 S5 카드형 줄: 위아래 `space/12` + 라디오 24 = 48(TSK-505, 전엔 `space/16`으로 56). 듣는 중 줄도 48이에요. */
private val SoundRowHeight = 48.dp

/**
 * 기본 라디오(TSK-505). 모양은 [MorningRadio]와 같고(지름 20, 선 2, 점 10), 움직임만 Material 라디오 기본 동작이에요:
 * 고르면 테두리 색이 바뀌고 가운데 점이 100ms에 커지며, 풀면 작아져요. 묶음 안 미끄러짐, 눌림 움찔이 없어요.
 * '애니메이션 줄이기'면 바로 바뀌어요.
 */
@Composable
private fun PlainRadio(selected: Boolean) {
    val colors = MorningTheme.colors
    val reduceMotion = MorningTheme.reduceMotion
    val dot by animateDpAsState(
        targetValue = if (selected) RadioDot / 2 else 0.dp,
        animationSpec = tween(if (reduceMotion) 0 else PLAIN_RADIO_MILLIS),
        label = "plainRadioDot",
    )
    val ring = if (selected) colors.primaryDefault else colors.controlTrackOff
    Box(
        Modifier
            .size(RadioSize)
            .drawBehind {
                val stroke = RadioStroke.toPx()
                drawCircle(ring, radius = (size.minDimension - stroke) / 2, style = Stroke(stroke))
                if (dot > 0.dp) drawCircle(colors.primaryDefault, radius = dot.toPx())
            },
    )
}

/** Material 라디오 점 움직임 길이(RadioButton 기본 100ms). */
private const val PLAIN_RADIO_MILLIS = 100

/** 피그마 S5 Radio 자리 24. */
private val SoundRadioSlot = MorningDimens.iconLg

/** 피그마 '미리듣기 재생 중' 30(Lucide audio-lines, 선 2를 30으로 키워 2.5). */
val SoundPlayingIconSize = 30.dp

/** 판 안 여백 [bleed]만큼 양옆으로 넓혀 그려요. 자리 크기는 그대로라 옆 줄에 영향이 없어요. */
private fun Modifier.bleedHorizontally(bleed: Dp): Modifier = if (bleed == 0.dp) {
    this
} else {
    layout { measurable, constraints ->
        val extra = (bleed * 2).roundToPx()
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth + extra else constraints.maxWidth
        val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
        val ownWidth = constraints.constrainWidth(placeable.width - extra)
        layout(ownWidth, placeable.height) { placeable.place(-extra / 2, 0) }
    }
}

/** 미리 듣는 중 표시. 피그마는 16 칸에 선 2라 24 칸 단위로 선 3이에요. */
private val PlayingIcon = Lucide.AudioLines.withStroke(width = 3f)
