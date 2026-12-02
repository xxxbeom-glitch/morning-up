package com.lumian.morningup.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

/** 피그마 Tab Chip 높이 36, 안 좌우 12. */
private val TabChipHeight = 36.dp
private val TabChipBorderSelected = 1.5.dp
private val TabChipBorderDefault = 1.dp

/** [MorningTabChipRow] 안의 칩이 고른 칸 자리를 알려 주는 곳. 줄 밖에서 쓰면 null이에요. */
@Stable
private class TabChipIndicator {
    /** 고른 칩의 자리(줄 안쪽 좌표, px). */
    var target by mutableStateOf<Rect?>(null)
}

private val LocalTabChipIndicator = staticCompositionLocalOf<TabChipIndicator?> { null }

/**
 * 탭 칩 줄(T6 자주 묻는 질문, S5-2 알람음). 고른 칸 표시(`primary/default` 1.5 선)가 알약처럼 옮겨 가요.
 * 결정 241 견본 A안 '늘었다 줄며 이동'(`docs/exports/tsk-327-motion` #c4, ISS-137): 가는 쪽 끝이 먼저
 * 220ms cubic-bezier(.2, .8, .2, 1)로 뻗고, 뒤쪽 끝은 60ms 늦게 스프링 강도 400, 감쇠 30(감쇠비 0.75)으로 따라붙어요.
 * '애니메이션 줄이기'면 두 끝이 같이 150ms로 옮겨요. 안 고른 칸의 `border/default` 1 선은 칩마다 그대로 그려요.
 */
@Composable
fun MorningTabChipRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(MorningDimens.space8),
    content: @Composable RowScope.() -> Unit,
) {
    val indicator = remember { TabChipIndicator() }
    val left = remember { Animatable(0f) }
    val right = remember { Animatable(0f) }
    var top by remember { mutableFloatStateOf(0f) }
    var bottom by remember { mutableFloatStateOf(0f) }
    var placed by remember { mutableStateOf(false) }
    val reduceMotion = MorningTheme.reduceMotion

    LaunchedEffect(indicator, reduceMotion) {
        snapshotFlow { indicator.target }.filterNotNull().collectLatest { rect ->
            top = rect.top
            bottom = rect.bottom
            if (!placed) {
                left.snapTo(rect.left)
                right.snapTo(rect.right)
                placed = true
                return@collectLatest
            }
            if (reduceMotion) {
                val spec = tween<Float>(MorningMotion.REDUCED_MOTION_MILLIS)
                launch { left.animateTo(rect.left, spec) }
                launch { right.animateTo(rect.right, spec) }
                return@collectLatest
            }
            // 오른쪽으로 가면 오른쪽 끝이 앞 끝, 왼쪽으로 가면 왼쪽 끝이 앞 끝이에요.
            val forward = rect.right > right.value
            val lead = if (forward) right else left
            val trail = if (forward) left else right
            val leadTarget = if (forward) rect.right else rect.left
            val trailTarget = if (forward) rect.left else rect.right
            launch { lead.animateTo(leadTarget, tabLeadSpec()) }
            launch {
                delay(MorningMotion.TAB_TRAIL_DELAY_MILLIS.toLong())
                trail.animateTo(trailTarget, tabTrailSpec())
            }
        }
    }

    val line = MorningTheme.colors.primaryDefault
    val corner = MorningDimens.radiusChip
    CompositionLocalProvider(LocalTabChipIndicator provides indicator) {
        Row(
            modifier = modifier.drawWithContent {
                drawContent()
                if (!placed) return@drawWithContent
                val stroke = TabChipBorderSelected.toPx()
                val half = stroke / 2f
                val width = right.value - left.value - stroke
                val height = bottom - top - stroke
                if (width <= 0f || height <= 0f) return@drawWithContent
                val radius = (corner.toPx() - half).coerceAtLeast(0f)
                drawRoundRect(
                    color = line,
                    topLeft = Offset(left.value + half, top + half),
                    size = Size(width, height),
                    cornerRadius = CornerRadius(radius, radius),
                    style = Stroke(stroke),
                )
            },
            horizontalArrangement = horizontalArrangement,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/** 앞 끝: 220ms cubic-bezier(.2, .8, .2, 1). */
internal fun tabLeadSpec(): FiniteAnimationSpec<Float> =
    tween(MorningMotion.TAB_LEAD_MILLIS, easing = MorningMotion.TabLeadEasing)

/** 뒤 끝: 스프링 강도 400, 감쇠 30(감쇠비 0.75). 출발은 [MorningMotion.TAB_TRAIL_DELAY_MILLIS] 늦게. */
internal fun tabTrailSpec(): FiniteAnimationSpec<Float> =
    spring(MorningMotion.ControlGlide.dampingRatio, MorningMotion.ControlGlide.stiffness)

/**
 * 테두리선 버튼형 탭(피그마 `Tab Chip` `1509:27124`, 11-29 사용자 지시, ISS-091). 칠은 둘 다 `surface/card`.
 * 고른 칸은 `primary/default` 1.5 선과 `Body/Small Strong` `primary/text`, 안 고른 칸은 `border/default` 1 선과
 * `Body/Small` `text/tertiary`. 선택 버튼은 칠로만 고른다는 규칙의 예외이고 알람음, 자주 묻는 질문 탭에만 써요.
 * [MorningTabChipRow] 안에서는 고른 칸 선을 줄이 알약으로 옮겨 그리고, 글자색은 200ms로 바뀌어요.
 */
@Composable
fun MorningTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MorningTheme.colors
    val indicator = LocalTabChipIndicator.current
    val shape = RoundedCornerShape(MorningDimens.radiusChip)
    val textColor by animateColorAsState(
        targetValue = if (selected) colors.primaryText else colors.textTertiary,
        animationSpec = tween(MorningMotion.TAB_LABEL_MILLIS, easing = MorningMotion.ControlEasing),
        label = "tabChipText",
    )
    val line by animateColorAsState(
        targetValue = if (selected && indicator == null) colors.primaryDefault else colors.borderDefault,
        animationSpec = MorningMotion.effects(MorningMotion.EffectsFast),
        label = "tabChipLine",
    )
    // 줄 안에서는 고른 칸 선을 줄이 옮겨 그리니 칩은 늘 안 고른 칸 선(1)만 그려요.
    val borderWidth: Dp = if (selected && indicator == null) TabChipBorderSelected else TabChipBorderDefault
    val report = if (indicator != null && selected) {
        Modifier.onPlaced { coords ->
            val parent = coords.parentLayoutCoordinates ?: return@onPlaced
            indicator.target = Rect(parent.localPositionOf(coords, Offset.Zero), coords.size.toSize())
        }
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .then(report)
            .height(TabChipHeight)
            .semantics { this.selected = selected }
            .morningClickable(haptic = MorningHaptic.Tick, role = Role.Tab, onClick = onClick)
            .background(colors.surfaceCard, shape)
            .border(borderWidth, line, shape)
            .padding(horizontal = MorningDimens.space12),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = if (selected) MorningTheme.typography.bodySmallStrong else MorningTheme.typography.bodySmall,
            color = textColor,
        )
    }
}
