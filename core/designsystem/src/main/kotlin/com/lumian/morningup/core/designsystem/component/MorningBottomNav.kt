package com.lumian.morningup.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningShadows
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.designsystem.theme.morningShadow

/** 하단 메뉴 탭 하나. 글자는 보이지 않고 화면 읽기 프로그램용 이름으로만 써요. */
data class MorningNavItem(val icon: ImageVector, val label: String)

private val NavItemSize = 48.dp

/** 떠 있는 하단 메뉴 높이(48 + 위아래 8). 화면이 아래 여백과 토스트 자리를 잡을 때 써요. */
val MorningBottomNavHeight = 64.dp

/**
 * 피그마 Bottom Nav(`285:7033`). 가운데 떠 있는 알약(176x64)과 `shadow/float`.
 * 라이트 모드는 칠을 `surface/card`(흰색) 그대로 두고 그림자로만 구분해요(11-18 사용자 요청).
 * 다크 모드는 그림자가 잘 안 보여서 카드보다 한 단계 밝은 `background/raised`를 써요.
 * 48 원형 아이콘 버튼, 고른 탭 바탕 `primary/subtle`. 고른 탭을 바꾸면 바탕 원 하나가 탭 칩과 같은
 * '늘었다 줄며 이동'([rememberStretchIndicator])으로 다음 버튼까지 알약처럼 늘었다 줄며 옮겨 가요(TSK-460).
 */
@Composable
fun MorningBottomNav(
    items: List<MorningNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    alertIndex: Int? = null,
    alertLabel: String = "",
) {
    val colors = MorningTheme.colors
    val pill = RoundedCornerShape(MorningDimens.radiusFull)
    val base = navBase()
    // 고른 탭 바탕(`primary/subtle` 48 원)은 버튼마다 칠하지 않고 하나를 옮겨 그려요(TSK-460, 탭 칩과 같은 A안).
    // 버튼은 48 고정, 사이 8이라 자리는 순서로 바로 계산해요(안쪽 여백 안 좌표).
    val density = LocalDensity.current
    val step = with(density) { (NavItemSize + MorningDimens.space8).toPx() }
    val itemPx = with(density) { NavItemSize.toPx() }
    val target = selectedIndex.takeIf { it in items.indices }?.let { i ->
        Rect(Offset(i * step, 0f), Size(itemPx, itemPx))
    }
    val mark = rememberStretchIndicator { target }
    val markColor = colors.primarySubtle
    Row(
        modifier = modifier
            .morningShadow(MorningShadows.float, pill)
            .background(base, pill)
            .padding(MorningDimens.space8)
            .drawBehind {
                if (!mark.placed || target == null) return@drawBehind
                val width = mark.right.value - mark.left.value
                val height = mark.bottom - mark.top
                if (width <= 0f || height <= 0f) return@drawBehind
                val radius = height / 2f
                drawRoundRect(
                    color = markColor,
                    topLeft = Offset(mark.left.value, mark.top),
                    size = Size(width, height),
                    cornerRadius = CornerRadius(radius, radius),
                )
            }
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            NavButton(
                item = item,
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                alert = alertLabel.takeIf { index == alertIndex },
            )
        }
    }
}

/** 알약 칠. 라이트는 흰 카드색, 다크는 한 단계 밝은 칠. */
@Composable
private fun navBase() = MorningTheme.colors.let { if (it.isDark) it.backgroundRaised else it.surfaceCard }

@Composable
private fun NavButton(item: MorningNavItem, selected: Boolean, onClick: () -> Unit, alert: String?) {
    val colors = MorningTheme.colors
    // 아이콘 색은 탭 칩 글자색처럼 200ms([MorningMotion.ControlEasing])로 바뀌어요.
    val tint by animateColorAsState(
        targetValue = if (selected) colors.primaryDefault else colors.textTertiary,
        animationSpec = tween(MorningMotion.TAB_LABEL_MILLIS, easing = MorningMotion.ControlEasing),
        label = "navTint",
    )
    Box(
        modifier = Modifier
            .size(NavItemSize)
            .semantics {
                this.selected = selected
                contentDescription = item.label
            }
            .morningClickable(haptic = MorningHaptic.Tick, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(MorningDimens.iconLg),
        )
        if (alert != null) {
            AlertBubble(
                text = alert,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = -BubbleLift)
                    .wrapContentSize(unbounded = true),
            )
        }
    }
}

private val BubbleHeight = 24.dp
private val TailWidth = 10.dp
private val TailHeight = 6.dp

/** 피그마 PL2-1 `765:13473`: Alert Bubble y 678, Bottom Nav y 712. '확인 필요' 말풍선이 메뉴 위로 솟는 높이(메뉴 위 4 + 꼬리 6 + 알약 24). 토스트처럼 메뉴 위에 뜨는 것을 이만큼 더 올려요. */
val MorningBottomNavAlertRise = 34.dp

/** 말풍선 아래 끝이 메뉴 위 4에 오게 버튼 위에서 올리는 거리(메뉴 안 여백 8 + 4 + 꼬리 6 + 알약 24). */
private val BubbleLift = 42.dp

/**
 * '확인 필요' 말풍선(design-system 하단 메뉴 Alert). `primary/default` 알약(모서리 `radius/chip` 10, 피그마 393:1071, 안쪽 위아래 4 좌우 10)과
 * 꼬리 10x6, `primary/on` `Caption/Strong` 글자. 꼬리 끝이 아이콘 가운데를 가리켜요. 테두리와 그림자는 없어요.
 */
@Composable
private fun AlertBubble(text: String, modifier: Modifier = Modifier) {
    val colors = MorningTheme.colors
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        // 높이를 24로 못 박으면 시스템 글자가 커질 때 글줄이 안쪽 16을 넘쳐 글자가 통째로 안 보여요(ISS-175).
        // 알약은 최소 24, 글자는 가운데에 두고 높이를 자르지 않아요.
        Box(
            modifier = Modifier
                .heightIn(min = BubbleHeight)
                .background(colors.primaryDefault, RoundedCornerShape(MorningDimens.radiusChip))
                .padding(horizontal = MorningDimens.space8 + MorningDimens.space2),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MorningTheme.typography.captionStrong,
                color = colors.primaryOn,
                maxLines = 1,
                softWrap = false,
            )
        }
        Canvas(Modifier.size(TailWidth, TailHeight)) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width / 2, size.height)
                close()
            }
            drawPath(path, colors.primaryDefault)
        }
    }
}
