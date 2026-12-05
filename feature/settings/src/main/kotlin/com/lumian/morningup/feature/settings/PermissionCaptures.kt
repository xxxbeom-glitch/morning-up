package com.lumian.morningup.feature.settings

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pointer
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import kotlinx.coroutines.delay

/*
 * TSK-457: 권한 안내 칸의 실제 폰 설정 화면 캡처 차례 넘김(피그마 구역 1816:26366, TSK-395 확정).
 * Z플립5 라이트 캡처를 한 장씩 보여 주고, 다음에 누를 곳에 탭 원과 손가락을 얹어요.
 * 장마다 1.4초 뒤 다음 장으로 0.3초 디졸브(EASE_OUT), 끝 장은 2초 뒤 첫 장으로 돌아가요.
 * '애니메이션 줄이기'면 첫 장에 멈춰요.
 */

/** 캡처 한 장. [tapX], [tapY]는 칸 안 탭 원 가운데(피그마 값). 끝 장처럼 누를 곳이 없으면 null이에요. */
internal class CaptureShot(@param:DrawableRes val image: Int, val tapX: Float? = null, val tapY: Float? = null)

private const val SHOT_HOLD_MS = 1400L
private const val LAST_SHOT_HOLD_MS = 2000L
private const val DISSOLVE_MS = 300

/** 탭 원 36(primary 테두리 2.5, 칠 18%). */
private val TapSize = 36.dp
private val TapStroke = 2.5.dp
private const val TAP_FILL_ALPHA = 0.18f

/** 손가락(Lucide pointer 32, 흰 선)은 탭 원 가운데에서 (-2.7, +9.3)이 왼쪽 위예요. */
private val PointerSize = 32.dp
private const val POINTER_DX = -2.7f
private const val POINTER_DY = 9.3f
private const val POINTER_SHADOW_ALPHA = 0.5f

/** 시트 칸 크기(T2-2, 312x200). */
private val SheetShotWidth = 312.dp

/** T2 접는 카드 칸(280x184) 차례 넘김. */
@Composable
internal fun GuideCaptureSlides(shots: List<CaptureShot>) {
    CaptureFrame(GuideSlotHeight) {
        CaptureSlides(shots, Modifier.size(GuideSlotWidth, GuideSlotHeight))
    }
}

/** T2-2 시트 칸(312x200) 차례 넘김. */
@Composable
internal fun SheetCaptureSlides(shots: List<CaptureShot>) {
    CaptureFrame(MotionSlotHeight) {
        CaptureSlides(shots, Modifier.size(SheetShotWidth, MotionSlotHeight))
    }
}

/** 칸 바탕(`background/raised`, 모서리 `radius/card`). 넓은 화면에서는 캡처를 가운데 맞춰요. */
@Composable
private fun CaptureFrame(height: Dp, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(MorningDimens.radiusCard))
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
                delay(if (index == shots.lastIndex) LAST_SHOT_HOLD_MS else SHOT_HOLD_MS)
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
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        if (shot.tapX != null && shot.tapY != null) TapMark(shot.tapX, shot.tapY)
    }
}

@Composable
private fun TapMark(x: Float, y: Float) {
    val primary = MorningTheme.colors.primaryDefault
    val half = TapSize.value / 2f
    Box(
        Modifier
            .offset((x - half).dp, (y - half).dp)
            .size(TapSize)
            .background(primary.copy(alpha = TAP_FILL_ALPHA), CircleShape)
            .border(TapStroke, primary, CircleShape),
    )
    val px = (x + POINTER_DX).dp
    val py = (y + POINTER_DY).dp
    // 피그마 그림자(아래 1, 흐림 3, 검정 50%). 흐림은 안드로이드 12부터만 돼서 그 아래는 그림자를 빼요.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Icon(
            imageVector = Lucide.Pointer,
            contentDescription = null,
            tint = Color.Black.copy(alpha = POINTER_SHADOW_ALPHA),
            modifier = Modifier.offset(px, py + 1.dp).size(PointerSize).blur(1.5.dp),
        )
    }
    Icon(
        imageVector = Lucide.Pointer,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.offset(px, py).size(PointerSize),
    )
}

// ---------------------------------------------------------------- 권한마다 장면(피그마 1816:26366)

/** 방해 금지(1378:10798). */
internal val DndShots = listOf(
    CaptureShot(R.drawable.perm_cap_dnd_1, 105f, 142f),
    CaptureShot(R.drawable.perm_cap_dnd_2, 243f, 102f),
    CaptureShot(R.drawable.perm_cap_dnd_3),
)

/** 수면 모드 앱 사용 제한(1583:20316). */
internal val SleepShots = listOf(
    CaptureShot(R.drawable.perm_cap_sleep_1, 105f, 27f),
    CaptureShot(R.drawable.perm_cap_sleep_2, 123f, 70f),
    CaptureShot(R.drawable.perm_cap_sleep_3, 117f, 123f),
    CaptureShot(R.drawable.perm_cap_sleep_4, 241f, 99f),
    CaptureShot(R.drawable.perm_cap_sleep_5, 49f, 125f),
    CaptureShot(R.drawable.perm_cap_sleep_6),
    CaptureShot(R.drawable.perm_cap_sleep_7),
)

/** 배터리(1366:10870). */
internal val BatteryShots = listOf(
    CaptureShot(R.drawable.perm_cap_bat_1, 64f, 139f),
    CaptureShot(R.drawable.perm_cap_bat_2, 37f, 163f),
    CaptureShot(R.drawable.perm_cap_bat_3),
)

/** 절전 예외 앱(1378:10880). */
internal val PowerSavingShots = listOf(
    CaptureShot(R.drawable.perm_cap_pw_1, 126f, 121f),
    CaptureShot(R.drawable.perm_cap_pw_2, 66f, 162f),
    CaptureShot(R.drawable.perm_cap_pw_3, 251f, 27f),
    CaptureShot(R.drawable.perm_cap_pw_4, 49f, 59f),
    CaptureShot(R.drawable.perm_cap_pw_5),
    CaptureShot(R.drawable.perm_cap_pw_6, 219f, 28f),
    CaptureShot(R.drawable.perm_cap_pw_7),
)

/** 알람 음량(1378:10962). 2, 3장은 안내 문단이 걸려 '알람' 카드 아래에서 끝나게 다시 잘랐어요(ISS-181). */
internal val VolumeShots = listOf(
    CaptureShot(R.drawable.perm_cap_vol_1, 49f, 162f),
    CaptureShot(R.drawable.perm_cap_vol_2, 93f, 156f),
    CaptureShot(R.drawable.perm_cap_vol_3),
)

/** 전체 화면 알림 시트(1414:48657). */
internal val FullScreenShots = listOf(
    CaptureShot(R.drawable.perm_cap_fs_1, 270f, 143f),
    CaptureShot(R.drawable.perm_cap_fs_2),
)

/** 다른 앱 위에 표시 시트(1414:48793). */
internal val OverlayShots = listOf(
    CaptureShot(R.drawable.perm_cap_ov_1, 270f, 90f),
    CaptureShot(R.drawable.perm_cap_ov_2),
)
