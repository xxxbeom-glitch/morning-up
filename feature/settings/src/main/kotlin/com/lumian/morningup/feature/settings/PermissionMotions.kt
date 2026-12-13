package com.lumian.morningup.feature.settings

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.BellRing
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.theme.MorningLightArea
import com.lumian.morningup.core.designsystem.theme.MorningTheme

/*
 * T2-2 시트 셋과 T2 접는 카드 다섯의 움직임 칸(피그마 Motion Slot 구역 1515:23128, TSK-440).
 * 자리, 크기, 색, 키프레임 시각과 곡선은 피그마 값 그대로예요. 피그마 키의 곡선은 그 키로 들어오는 구간에 써요.
 * 폰의 '애니메이션 줄이기'가 켜져 있으면 움직이지 않고 마지막 장면(허용된 모습)에 멈춰요.
 */

/** 피그마 곡선: Ease Out, Ease In, Ease Out Back(완료 표시가 살짝 넘쳤다 돌아옴). Ease In And Out은 [MorningMotion.EaseInOut]. */
private val EaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)
private val EaseIn = CubicBezierEasing(0.42f, 0f, 1f, 1f)
private val EaseOutBack = CubicBezierEasing(0.45f, 1.45f, 0.8f, 1f)

/** T2 접는 카드 움직임 칸 280x184(T2-2 시트 칸은 312x200, [MotionSlotHeight]). */
internal val GuideSlotWidth = 280.dp
internal val GuideSlotHeight = 184.dp

/** 키 하나: 바퀴 안 시각(ms), 값, 이 키로 들어오는 구간의 곡선. */
private class Key(val ms: Int, val value: Float, val easing: Easing = LinearEasing)

@Composable
private fun InfiniteTransition.loop(label: String, loopMs: Int, vararg keys: Key): State<Float> = animateFloat(
    initialValue = keys.first().value,
    targetValue = keys.last().value,
    animationSpec = infiniteRepeatable(
        animation = keyframes {
            durationMillis = loopMs
            keys.forEachIndexed { i, key ->
                key.value at key.ms using (keys.getOrNull(i + 1)?.easing ?: LinearEasing)
            }
        },
        repeatMode = RepeatMode.Restart,
    ),
    label = label,
)

/** 폰 화면이 0.325초에 나타나고 바퀴 끝 0.39초 동안 사라져요(피그마 screen 투명도). */
@Composable
private fun InfiniteTransition.screenAlpha(loopMs: Int, fadeOutStart: Int = loopMs - 390, fadeOutEnd: Int = loopMs) =
    loop("screen", loopMs, Key(0, 0f), Key(325, 1f, EaseOut), Key(fadeOutStart, 1f), Key(fadeOutEnd, 0f, EaseIn))

/** 0에서 1로 켜지는 투명도(누름 칸, 켜진 토글, 고른 라디오). */
@Composable
private fun InfiniteTransition.showAt(
    label: String,
    loopMs: Int,
    from: Int,
    to: Int,
    start: Float = 0f,
    end: Float = 1f,
) =
    loop(label, loopMs, Key(from, start), Key(to, end, EaseOut))

/** 손가락 원 32: [appear]에 오른쪽 아래(+20, +36)에서 와서 눌림(0.8배) 뒤 사라져요. 피그마 tap 키는 모든 칸이 같은 간격이에요. */
private class Tap(val alpha: State<Float>, val scale: State<Float>, val travel: State<Float>)

@Composable
private fun InfiniteTransition.tap(loopMs: Int, appear: Int): Tap = Tap(
    alpha = loop(
        "tapAlpha$appear",
        loopMs,
        Key(appear, 0f),
        Key(appear + 195, 0.2f, EaseOut),
        Key(appear + 910, 0.2f),
        Key(appear + 1235, 0f, EaseOut),
    ),
    scale = loop(
        "tapScale$appear",
        loopMs,
        Key(appear + 520, 1f),
        Key(appear + 650, 0.8f, EaseOut),
        Key(appear + 975, 1f, EaseOut),
    ),
    travel = loop("tapTravel$appear", loopMs, Key(appear, 1f), Key(appear + 455, 0f, EaseOut)),
)

@Composable
private fun TapDot(x: Dp, y: Dp, tap: Tap) {
    Box(
        Modifier
            .offset(x = x, y = y)
            .size(32.dp)
            .graphicsLayer {
                alpha = tap.alpha.value
                scaleX = tap.scale.value
                scaleY = tap.scale.value
                translationX = 20f * tap.travel.value * density
                translationY = 36f * tap.travel.value * density
            }
            .background(MorningTheme.colors.textPrimary, CircleShape),
    )
}

/** 폰 그림 안 작은 글자(피그마 값 그대로, 글꼴은 앱 글꼴). */
@Composable
private fun deviceText(size: Float, lineHeight: Float, weight: FontWeight, center: Boolean = false): TextStyle =
    MorningTheme.typography.bodySmall.copy(
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        fontWeight = weight,
        textAlign = if (center) TextAlign.Center else TextAlign.Start,
    )

/** 흐린 부분(피그마 투명도 0.6). */
private const val DIM = 0.6f

@Composable
private fun DeviceIcon(icon: ImageVector, x: Dp, y: Dp, size: Dp, tint: Color, dim: Boolean = false) {
    Icon(
        icon,
        null,
        Modifier.offset(x = x, y = y).size(size).graphicsLayer { alpha = if (dim) DIM else 1f },
        tint = tint,
    )
}

// ---------------------------------------------------------------- T2-2 시트 칸 (312x200)

/** 시트 칸 바탕 위에 피그마 312x200 자리를 그대로 두고 가운데 맞춰요. */
@Composable
private fun SheetSlot(content: @Composable BoxScope.() -> Unit) {
    MotionSlot {
        Box(Modifier.size(312.dp, MotionSlotHeight), content = content)
    }
}

/** 한 바퀴 4.16초(피그마 1515:15842). */
private const val NOTIFICATIONS_LOOP_MS = 4160

/**
 * T2-2 알림 움직임(1515:15842): 알림 허용 창이 나타나고, 손가락이 '허용'을 누르면 창이 작아지며 사라진 뒤
 * 종 아이콘과 체크 표시가 튀어나왔다 사라져요.
 */
@Composable
internal fun NotificationsSheetMotion() {
    // 결정 276, TSK-512: 다크 화면에서도 이 칸은 라이트(피그마 다크 장의 Light 고정 칸).
    MorningLightArea {
        val colors = MorningTheme.colors
        val still = MorningTheme.reduceMotion
        val loop = NOTIFICATIONS_LOOP_MS
        val t = rememberInfiniteTransition(label = "t2Notifications")
        val dialogAlpha by t.screenAlpha(loop, fadeOutStart = 2210, fadeOutEnd = 2535)
        val dialogScale by t.loop("dialogScale", loop, Key(2210, 1f), Key(2535, 0.96f, EaseIn))
        val press by t.showAt("press", loop, 1495, 1690)
        val tap = t.tap(loop, 975)
        val doneAlpha by t.loop(
            "doneAlpha",
            loop,
            Key(2535, 0f),
            Key(2860, 1f, EaseOut),
            Key(3770, 1f),
            Key(4160, 0f, EaseIn),
        )
        val doneScale by t.loop("doneScale", loop, Key(2535, 0.7f), Key(3055, 1f, EaseOutBack))
        SheetSlot {
            // 시스템 알림 허용 창 248x168(왼쪽 32, 위 16, 모서리 16)
            Box(
                modifier = Modifier
                    .offset(x = 32.dp, y = 16.dp)
                    .size(248.dp, 168.dp)
                    .graphicsLayer {
                        alpha = if (still) 1f else dialogAlpha
                        val s = if (still) 1f else dialogScale
                        scaleX = s
                        scaleY = s
                    }
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surfaceCard),
            ) {
                DeviceIcon(Lucide.BellRing, 114.dp, 16.dp, 20.dp, colors.primaryDefault, dim = true)
                Text(
                    text = stringResource(R.string.t2m_notifications_ask),
                    style = deviceText(14f, 20f, FontWeight.Bold, center = true),
                    color = colors.textPrimary,
                    modifier = Modifier.offset(x = 16.dp, y = 44.dp).width(216.dp).graphicsLayer { alpha = DIM },
                )
                Box(
                    Modifier
                        .offset(x = 12.dp, y = 96.dp)
                        .size(224.dp, 28.dp)
                        .graphicsLayer { alpha = if (still) 1f else press }
                        .background(colors.primarySubtle, RoundedCornerShape(8.dp)),
                )
                Text(
                    text = stringResource(R.string.t2m_allow),
                    style = deviceText(13f, 16f, FontWeight.SemiBold, center = true),
                    color = colors.primaryDefault,
                    modifier = Modifier.offset(x = 12.dp, y = 102.dp).width(224.dp),
                )
                Text(
                    text = stringResource(R.string.t2m_deny),
                    style = deviceText(13f, 16f, FontWeight.Medium, center = true),
                    color = colors.textSecondary,
                    modifier = Modifier.offset(x = 12.dp, y = 132.dp).width(224.dp).graphicsLayer { alpha = DIM },
                )
            }
            if (!still) {
                TapDot(140.dp, 110.dp, tap)
                // 완료: 종 원 64와 오른쪽 위 체크 배지 22
                Box(
                    Modifier
                        .offset(x = 124.dp, y = 68.dp)
                        .size(64.dp)
                        .graphicsLayer {
                            alpha = doneAlpha
                            scaleX = doneScale
                            scaleY = doneScale
                        },
                ) {
                    Box(
                        Modifier.fillMaxSize().background(colors.primarySubtle, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.BellRing, null, Modifier.size(28.dp), tint = colors.primaryDefault)
                    }
                    Box(
                        Modifier
                            .offset(x = 44.dp, y = (-2).dp)
                            .size(22.dp)
                            .background(colors.primaryDefault, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.Check, null, Modifier.size(14.dp), tint = colors.primaryOn)
                    }
                }
            }
        }
    }
}
