package com.lumian.morningup.feature.edit

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.BellRing
import com.composables.icons.lucide.CircleCheck
import com.composables.icons.lucide.Lucide
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

/*
 * Crazy Mode 설명 시트 예제 칸 움직임(피그마 확정 S1-9A 캐치미 `1511:13792`, S1-8A 좀비모드 `1511:13288`, TSK-376).
 * 칸은 312x160 기준이고, 아래 위치는 모두 칸 가운데(156, 80)에서 잰 값이에요. 키프레임 시간은 한 바퀴를 0~1로 둔 값이에요.
 * '애니메이션 줄이기'가 켜져 있으면 첫 장면에서 멈춰요.
 */

/** CSS 이징 이름과 같은 곡선(피그마 모션 내보내기 기준). */
private val EaseOutBack = CubicBezierEasing(0.45f, 1.45f, 0.8f, 1f)
private val EaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)
private val EaseIn = CubicBezierEasing(0.42f, 0f, 1f, 1f)
private val EaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

/** 키프레임 하나: 시각 [at](0~1), 값 [value], 여기서 다음 키프레임까지 가는 이징 [ease]. */
private data class Key(val at: Float, val value: Float, val ease: Easing = LinearEasing)

private fun List<Key>.valueAt(t: Float): Float {
    if (t <= first().at) return first().value
    for (i in 1 until size) {
        val a = this[i - 1]
        val b = this[i]
        if (t <= b.at) {
            val f = if (b.at == a.at) 1f else ((t - a.at) / (b.at - a.at)).coerceIn(0f, 1f)
            return a.value + (b.value - a.value) * a.ease.transform(f)
        }
    }
    return last().value
}

/** 0에서 1로 되풀이하는 시간. 멈춤이면 0에 머물러요. */
@Composable
private fun crazyLoop(millis: Int): State<Float> {
    if (MorningTheme.reduceMotion) return remember { mutableFloatStateOf(0f) }
    return rememberInfiniteTransition(label = "crazyExample").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(millis, easing = LinearEasing), RepeatMode.Restart),
        label = "t",
    )
}

/** 누름 표시 원(피그마 'tap'): `#14202E`(text/primary) 칠, 투명도는 키프레임 값. */
@Composable
private fun TapDot(size: Dp, x: Float, y: Float, fillAlpha: Float, alpha: Float) {
    val color = MorningTheme.colors.textPrimary
    Canvas(
        Modifier
            .offset(x.dp, y.dp)
            .size(size)
            .graphicsLayer { this.alpha = alpha.coerceIn(0f, 1f) },
    ) { drawCircle(color.copy(alpha = fillAlpha)) }
}

// ---------- 캐치미(3.9초) ----------

private const val CATCH_ME_MILLIS = 3_900

/** 버튼 자리(가운데 기준 이동 값). 머무는 칸은 그대로, 옮겨 가는 칸은 EASE_OUT_BACK으로 튕겨 가요. */
private val CatchSpots = listOf(
    0f to 0f, -88f to -44f, 84f to 40f, -30f to 48f, 92f to -46f, -94f to 22f, 20f to -50f,
    70f to 46f, -80f to -30f, 40f to 10f, -60f to 50f, 90f to -20f, 0f to 0f,
)

private fun catchButtonKeys(axis: (Pair<Float, Float>) -> Float): List<Key> = buildList {
    // 0, 4.615 머묾 → 7.692 도착, 12.308 머묾 → 15.385 도착 … 92.308에 처음 자리, 100까지 머묾.
    add(Key(0f, axis(CatchSpots[0])))
    CatchSpots.forEachIndexed { i, spot ->
        if (i == 0) return@forEachIndexed
        val leave = 0.04615f + (i - 1) * 0.076923f
        add(Key(leave, axis(CatchSpots[i - 1]), EaseOutBack))
        add(Key(leave + 0.030769f, axis(spot)))
    }
    add(Key(1f, axis(CatchSpots.last())))
}

private val CatchButtonX = catchButtonKeys { it.first }
private val CatchButtonY = catchButtonKeys { it.second }

/** 손가락(누름 원) 자리: 4.103에서 떠나 7.692% 간격으로 EASE_IN_OUT으로 따라가요. */
private val TapSpots = listOf(
    8f to 8f, -80f to -36f, 92f to 48f, -22f to 56f, 100f to -38f, -86f to 30f, 28f to -42f,
    78f to 54f, -72f to -22f, 48f to 18f, -52f to 58f, 98f to -12f, 8f to 8f,
)

private fun catchTapKeys(axis: (Pair<Float, Float>) -> Float): List<Key> = buildList {
    TapSpots.forEachIndexed { i, spot ->
        if (i == 0) add(Key(0f, axis(spot))) else add(Key(0.04103f + (i - 1) * 0.076923f, axis(TapSpots[i - 1]), EaseInOut))
    }
    // 위에서 각 키는 '떠나는 시각'에 앞 자리 값을 둬요. 도착은 다음 떠남 시각이에요. 끝은 96.41에 처음 자리.
    add(Key(0.9641f, axis(TapSpots.last())))
    add(Key(1f, axis(TapSpots.last())))
}

private val CatchTapX = catchTapKeys { it.first }
private val CatchTapY = catchTapKeys { it.second }

/** 누름 원 투명도: 0.6으로 있다가 버튼에 닿을 때마다 EASE_OUT으로 1, EASE_IN_OUT으로 0.6(13번). */
private val CatchTapAlpha: List<Key> = buildList {
    add(Key(0f, 0.6f))
    repeat(13) { i ->
        val start = 0.0359f + i * 0.076923f
        add(Key(start, 0.6f, EaseOut))
        add(Key(start + 0.01538f, 1f, EaseInOut))
        add(Key(start + 0.03589f, 0.6f))
    }
    add(Key(1f, 0.6f))
}

/** 캐치미 예제: 104x40 '알람 해제' 버튼이 멈췄다 튕겨 가고, 누름 원(30, 35%)이 뒤쫓아요. */
@Composable
internal fun CatchMeExample() {
    val t by crazyLoop(CATCH_ME_MILLIS)
    val colors = MorningTheme.colors
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .offset(CatchButtonX.valueAt(t).dp, CatchButtonY.valueAt(t).dp)
                .size(width = 104.dp, height = 40.dp)
                .clip(RoundedCornerShape(MorningDimens.radiusButton))
                .background(colors.primaryDefault),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.edit_crazy_example_off),
                style = MorningTheme.typography.exampleButtonSmall,
                color = colors.primaryOn,
                textAlign = TextAlign.Center,
            )
        }
        // 원 왼쪽 위 (141, 71) = 가운데에서 (-15, -9). 키프레임 이동은 그 위에 더해요.
        TapDot(30.dp, CatchTapX.valueAt(t), CatchTapY.valueAt(t) + 6f, fillAlpha = 0.35f, alpha = CatchTapAlpha.valueAt(t))
    }
}

// ---------- 지연 해제(옛 좀비모드, 8초) ----------

private const val ZOMBIE_MILLIS = 8_000

/** 종과 버튼 묶음('ringing') 투명도: 손가락이 '알람 해제'를 누른 뒤 사라졌다가 처음으로 돌아와요. */
private val RingingAlpha = listOf(
    Key(0f, 1f), Key(0.69375f, 1f, EaseInOut), Key(0.71875f, 0f), Key(0.85f, 0f, EaseInOut), Key(0.875f, 1f), Key(1f, 1f),
)

/**
 * 체크(circle-check 56, 피그마 `1859:37083`): 종과 버튼이 사라진 동안(71.875~85%) 가운데에 보이고, 처음으로 돌아가요.
 * 끝의 '다시 울림'(87.5% 종 흔들기)은 뺐어요(FB-07, TSK-376).
 */
private val CheckAlpha = listOf(
    Key(0f, 0f), Key(0.71875f, 0f, EaseInOut), Key(0.74375f, 1f), Key(0.825f, 1f, EaseInOut), Key(0.85f, 0f), Key(1f, 0f),
)

/** 종 흔들기(도): 0, 12.5, 25, 37.5, 50%에서 1%씩 -14, 14, -10, 6, 0. */
private val BellRotation: List<Key> = buildList {
    add(Key(0f, 0f))
    listOf(0f, 0.125f, 0.25f, 0.375f, 0.5f).forEach { s ->
        listOf(0f, -14f, 14f, -10f, 6f, 0f).forEachIndexed { i, deg ->
            add(Key(s + i * 0.01f, deg, if (i < 5) EaseInOut else LinearEasing))
        }
    }
    add(Key(1f, 0f))
}

/** 잠긴 버튼을 누르면 옆으로 떨려요(11.875, 24.375, 38.125%부터 0.625% 간격). */
private val ButtonShake: List<Key> = buildList {
    add(Key(0f, 0f))
    listOf(0.11875f, 0.24375f, 0.38125f).forEach { s ->
        listOf(0f, -5f, 5f, -4f, 3f, 0f).forEachIndexed { i, x -> add(Key(s + i * 0.00625f, x)) }
    }
    add(Key(1f, 0f))
}

/** 누름 원(32, 55%): 11.25, 23.75, 37.5, 67.5%에 EASE_OUT으로 나타나 EASE_IN으로 사라져요. */
private val ZombieTapAlpha: List<Key> = buildList {
    add(Key(0f, 0f))
    listOf(0.1125f, 0.2375f, 0.375f, 0.675f).forEach { s ->
        add(Key(s, 0f, EaseOut))
        add(Key(s + 0.01f, 1f, EaseIn))
        add(Key(s + 0.0375f, 0f))
    }
    add(Key(1f, 0f))
}

/** 좀비모드 버튼 폭(232)과 처음 보이는 칠 폭(232 - 176). */
private const val ZOMBIE_BUTTON_WIDTH = 232f
private const val ZOMBIE_FILL_START = -176f

/**
 * 좀비모드 예제: 흔들리는 종(32) 아래 232x52 버튼. 회색 바탕 위 파란 칠이 5초 동안 차오르고 글은 '5초 후 알람 해제 가능'에서
 * 1초씩 줄어 '알람 해제'가 돼요. 그 전에 누르면 버튼이 떨리고, 다 찬 뒤 누르면 종과 버튼이 사라졌다 처음부터 다시예요.
 */
@Composable
internal fun ZombieExample() {
    val t by crazyLoop(ZOMBIE_MILLIS)
    val colors = MorningTheme.colors
    // 칠: 0%에서 -176, 62.5%까지 고르게 0, 87.5%에 한 번에 -176.
    val fillShift = if (t < 0.625f) ZOMBIE_FILL_START * (1f - t / 0.625f) else if (t < 0.875f) 0f else ZOMBIE_FILL_START
    val left = when {
        t < 0.625f -> 5 - (t / 0.125f).toInt()
        t < 0.875f -> 0
        else -> 5
    }
    val label = if (left > 0) {
        stringResource(R.string.edit_crazy_example_wait, left)
    } else {
        stringResource(R.string.edit_crazy_example_off)
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = RingingAlpha.valueAt(t) }, contentAlignment = Alignment.Center) {
            // 종 왼쪽 위 (140, 22): 가운데에서 (0, -42).
            Icon(
                Lucide.BellRing,
                contentDescription = null,
                tint = colors.primaryDefault,
                modifier = Modifier
                    .offset(y = (-42).dp)
                    .size(32.dp)
                    .graphicsLayer { rotationZ = BellRotation.valueAt(t) },
            )
            // 버튼 왼쪽 위 (40, 78): 가운데에서 (0, 24). 모서리 14.
            Box(
                modifier = Modifier
                    .offset(x = ButtonShake.valueAt(t).dp, y = 24.dp)
                    .size(width = ZOMBIE_BUTTON_WIDTH.dp, height = 52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.controlTrackOff),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { translationX = fillShift.dp.toPx() }
                        .background(colors.primaryDefault),
                )
                Text(
                    text = label,
                    style = MorningTheme.typography.exampleButton,
                    color = colors.primaryOn,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Icon(
            Lucide.CircleCheck,
            contentDescription = null,
            tint = colors.primaryDefault,
            modifier = Modifier.size(56.dp).graphicsLayer { alpha = CheckAlpha.valueAt(t) },
        )
        // 누름 원 왼쪽 위 (200, 92): 가운데에서 (60, 28).
        TapDot(32.dp, 60f, 28f, fillAlpha = 0.55f, alpha = ZombieTapAlpha.valueAt(t))
    }
}
