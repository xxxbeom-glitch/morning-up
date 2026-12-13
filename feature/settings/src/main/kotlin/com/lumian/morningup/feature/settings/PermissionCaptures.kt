package com.lumian.morningup.feature.settings

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.theme.MorningLightArea
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/*
 * TSK-457: 권한 안내 칸의 실제 폰 설정 화면 캡처 차례 넘김(피그마 구역 1816:26366, TSK-395 확정).
 * Z플립5 라이트 캡처를 한 장씩 보여 주고, 다음에 누를 줄에 반투명 큰 사각 강조와 안내 커서를 얹어요
 * (12-05 FB-23, 시안 1856:33864, 1856:33987: 손가락 → 마우스 커서, 동그라미 → 줄 폭 사각).
 * 장마다 1.4초 뒤 다음 장으로 0.3초 디졸브(EASE_OUT), 끝 장은 2초 뒤 첫 장으로 돌아가요.
 * '애니메이션 줄이기'면 첫 장에 멈춰요.
 */

/**
 * 캡처 한 장. [tapX], [tapY]는 칸 안 누를 곳(커서 화살 끝, 피그마 값). 끝 장처럼 누를 곳이 없으면 null이에요.
 * [rowTop], [rowHeight]는 누를 줄을 덮는 사각 강조의 위와 높이예요(좌우는 칸 안쪽 8).
 */
internal class CaptureShot(
    @param:DrawableRes val image: Int,
    val tapX: Float? = null,
    val tapY: Float? = null,
    val rowTop: Float = 0f,
    val rowHeight: Float = 0f,
    /**
     * 12-06 M-3 방식(지금은 배터리만): 사각 강조와 마우스 커서 대신 원형 커서가 [tapFrom]에서 [tapTo]로 움직여요
     * (칸 안 dp, 원 가운데). 캡처는 블러 없이 폰 화면 폭 전체를 칸 폭에 맞춰요. 끝 장처럼 누를 곳이 없으면 null이에요.
     */
    val tapFrom: Offset? = null,
    val tapTo: Offset? = null,
    /** 이 장을 보여 주는 시간(디졸브 전). M-3 방식은 1초예요. */
    val holdMs: Long = SHOT_HOLD_MS,
    /** M-3 방식 장인지(커서가 없는 끝 장도 폭 맞춤으로 그려요). */
    val fitWidth: Boolean = false,
)

private const val SHOT_HOLD_MS = 1400L
private const val LAST_SHOT_HOLD_MS = 2000L
private const val DISSOLVE_MS = 300

/** 사각 강조: 칸 좌우 8 안쪽, 모서리 12, `primary/default` 16%. */
private val HighlightInset = 8.dp
private val HighlightRadius = 12.dp
private const val HIGHLIGHT_ALPHA = 0.16f

/** 안내 커서 24(Lucide mouse-pointer-2, 검정 칠 흰 선). 화살 끝이 그림 왼쪽 위에서 (4, 4)예요. */
private val CursorSize = 24.dp
private const val CURSOR_TIP = 4f
/** 커서 그림자(피그마 drop-shadow 0 1 1.5, ink-18). 흐림은 안드로이드 12부터라 그 아래는 그림자를 빼요. */
private const val CURSOR_SHADOW_ALPHA = 0.18f

/** M-3 원형 커서: 지름 44, 칠 `primary/default` 16%, 안쪽 테두리 2 `primary/default`(피그마 `1366:10870`). */
private val TapCircleSize = 44.dp
private val TapCircleBorder = 2.dp
private const val TAP_CIRCLE_ALPHA = 0.16f

/** M-3: 장이 바뀌고 0.4초 뒤 0.6초 동안 커서가 다음 자리로 가요. 장마다 1초. */
private const val TAP_MOVE_DELAY_MS = 400L
private const val TAP_MOVE_MS = 600
private const val FIT_SHOT_HOLD_MS = 1000L

/** 시트 칸 크기(T2-2, 312x200). */
private val SheetShotWidth = 312.dp

/** T2 접는 카드 칸(280x184) 차례 넘김. */
@Composable
internal fun GuideCaptureSlides(shots: List<CaptureShot>) {
    // 결정 276, TSK-512: 다크 화면에서도 이 칸은 라이트(피그마 다크 장의 Light 고정 칸).
    MorningLightArea {
        CaptureFrame(GuideSlotHeight) {
            CaptureSlides(shots, Modifier.size(GuideSlotWidth, GuideSlotHeight))
        }
    }
}

/** T2-2 시트 칸(312x200) 차례 넘김. */
@Composable
internal fun SheetCaptureSlides(shots: List<CaptureShot>) {
    // 결정 276, TSK-512: 다크 화면에서도 이 칸은 라이트(피그마 다크 장의 Light 고정 칸).
    MorningLightArea {
        CaptureFrame(MotionSlotHeight) {
            CaptureSlides(shots, Modifier.size(SheetShotWidth, MotionSlotHeight))
        }
    }
}

/** 칸 바탕(`background/raised`, 모서리 `radius/card`). 넓은 화면에서는 캡처를 가운데 맞춰요. */
@Composable
private fun CaptureFrame(height: Dp, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            // 12-06 M-4: 그림 칸 둥글기 `radius/tile` 12(T2 칸, T2-2 시트 칸 같이).
            .clip(RoundedCornerShape(MorningDimens.radiusTile))
            .background(MorningTheme.colors.backgroundRaised),
        contentAlignment = Alignment.TopCenter,
    ) { content() }
}

@Composable
private fun CaptureSlides(shots: List<CaptureShot>, modifier: Modifier) {
    val still = MorningTheme.reduceMotion
    var index by remember(shots) { mutableIntStateOf(0) }
    if (!still && shots.size > 1) {
        LaunchedEffect(shots) {
            while (true) {
                delay(if (index == shots.lastIndex) LAST_SHOT_HOLD_MS else shots[index].holdMs)
                index = (index + 1) % shots.size
            }
        }
    }
    Crossfade(
        targetState = if (still) 0 else index,
        animationSpec = tween(DISSOLVE_MS, easing = EaseOut),
        modifier = modifier,
        label = "captureSlides",
    ) { i -> Shot(shots[i]) }
}

@Composable
private fun Shot(shot: CaptureShot) {
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(shot.image),
            contentDescription = null,
            // M-3: 좌우를 자르지 않고 폭에 맞춰 위부터 보여요.
            contentScale = if (shot.fitWidth) ContentScale.FillWidth else ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize(),
        )
        if (shot.tapTo != null) {
            TapCircle(shot.tapFrom ?: shot.tapTo, shot.tapTo)
        } else if (shot.tapX != null && shot.tapY != null) {
            RowHighlight(shot.rowTop, shot.rowHeight)
            GuideCursor(shot.tapX, shot.tapY)
        }
    }
}

/** M-3 원형 커서. [from]에서 0.4초 기다렸다 0.6초 동안 [to]로 가요. 애니메이션 줄이기면 [to]에 멈춰 있어요. */
@Composable
private fun TapCircle(from: Offset, to: Offset) {
    val still = MorningTheme.reduceMotion
    val move = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (still) return@LaunchedEffect
        delay(TAP_MOVE_DELAY_MS)
        move.animateTo(1f, tween(TAP_MOVE_MS, easing = EaseInOut))
    }
    val color = MorningTheme.colors.primaryDefault
    Box(
        Modifier
            .offset {
                val t = move.value
                val x = from.x + (to.x - from.x) * t
                val y = from.y + (to.y - from.y) * t
                val half = TapCircleSize.toPx() / 2
                IntOffset((x.dp.toPx() - half).roundToInt(), (y.dp.toPx() - half).roundToInt())
            }
            .size(TapCircleSize)
            .background(color.copy(alpha = TAP_CIRCLE_ALPHA), CircleShape)
            .border(TapCircleBorder, color, CircleShape),
    )
}

@Composable
private fun RowHighlight(top: Float, height: Float) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = HighlightInset)
            .offset(y = top.dp)
            .height(height.dp)
            .background(
                MorningTheme.colors.primaryDefault.copy(alpha = HIGHLIGHT_ALPHA),
                RoundedCornerShape(HighlightRadius),
            ),
    )
}

@Composable
private fun GuideCursor(x: Float, y: Float) {
    val cx = (x - CURSOR_TIP).dp
    val cy = (y - CURSOR_TIP).dp
    val cursor = painterResource(R.drawable.ic_guide_cursor)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Image(
            painter = cursor,
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color.Black.copy(alpha = CURSOR_SHADOW_ALPHA)),
            modifier = Modifier.offset(cx, cy + 1.dp).size(CursorSize).blur(1.5.dp),
        )
    }
    Image(painter = cursor, contentDescription = null, modifier = Modifier.offset(cx, cy).size(CursorSize))
}

// ---------------------------------------------------------------- 권한마다 장면(피그마 1816:26366)

/*
 * 12-07 TSK-494: 모든 장면을 M-3 방식(원형 커서, 폭 맞춤, 장마다 1초)으로. 다음 장은 앞 장 끝 자리에서 출발해요.
 * T2 칸 280x184 첫 출발 (140, 92), T2-2 칸 312x200 첫 출발 (156, 100). 끝 장은 커서가 없어요.
 */
private val T2Start = Offset(140f, 92f)
private val SheetStart = Offset(156f, 100f)

/** 커서가 [points]를 차례로 지나는 장면들. [images] 끝 장은 커서 없이 보여요. */
private fun m3Shots(images: List<Int>, start: Offset, points: List<Offset>): List<CaptureShot> =
    images.mapIndexed { i, image ->
        val to = points.getOrNull(i)
        CaptureShot(
            image,
            tapFrom = if (to == null) null else if (i == 0) start else points[i - 1],
            tapTo = to,
            holdMs = FIT_SHOT_HOLD_MS,
            fitWidth = true,
        )
    }

/** 방해 금지(1816:26377, 26396, 26494): 알람 및 소리 (59, 163) → 알람 스위치 (243, 100) → 켜짐. */
internal val DndShots = m3Shots(
    listOf(R.drawable.perm_cap_dnd_1, R.drawable.perm_cap_dnd_2, R.drawable.perm_cap_dnd_3),
    T2Start,
    listOf(Offset(59f, 163f), Offset(243f, 100f)),
)

/**
 * 수면 모드 앱 사용 제한(1583:20316, 1816:26606, 26706, 26806): '수면 모드 열기'가 여는 수면 편집 화면부터.
 * 집중하기 (52, 80) → 앱 사용 제한 (257, 148) → 이르나 (33, 84) → 골라짐.
 */
internal val SleepShots = m3Shots(
    listOf(
        R.drawable.perm_cap_sleep_1, R.drawable.perm_cap_sleep_2,
        R.drawable.perm_cap_sleep_3, R.drawable.perm_cap_sleep_4,
    ),
    T2Start,
    listOf(Offset(52f, 80f), Offset(257f, 148f), Offset(33f, 84f)),
)

/** 배터리(1366:10870, 1817:27034, 1817:27135): 배터리 (40, 150) → 제한 없음 (37, 104) → 끝. */
internal val BatteryShots = m3Shots(
    listOf(R.drawable.perm_cap_bat_1, R.drawable.perm_cap_bat_2, R.drawable.perm_cap_bat_3),
    T2Start,
    listOf(Offset(40f, 150f), Offset(37f, 104f)),
)

/** 알람 음량(1378:10962 등): 음량 (33, 108) → 알람 볼륨 손잡이 (93, 126) → 끝. */
internal val VolumeShots = m3Shots(
    listOf(R.drawable.perm_cap_vol_1, R.drawable.perm_cap_vol_2, R.drawable.perm_cap_vol_3),
    T2Start,
    listOf(Offset(33f, 108f), Offset(93f, 126f)),
)

/** 전체 화면 알림 시트(1414:48657): 권한 허용 스위치 (270, 131) → 켜짐. */
internal val FullScreenShots = m3Shots(
    listOf(R.drawable.perm_cap_fs_1, R.drawable.perm_cap_fs_2),
    SheetStart,
    listOf(Offset(270f, 131f)),
)

/** 다른 앱 위에 표시 시트(1414:48793): 이르나 스위치 (270, 95) → 켜짐. */
internal val OverlayShots = m3Shots(
    listOf(R.drawable.perm_cap_ov_1, R.drawable.perm_cap_ov_2),
    SheetStart,
    listOf(Offset(270f, 95f)),
)
