package com.lumian.morningup.feature.settings

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pointer
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import kotlinx.coroutines.delay

/*
 * 권한 안내 실제 화면 차례 넘김(TSK-457, 디자인 TSK-395, 피그마 확정 구역 `1816:26366`).
 * Z플립5 라이트 실제 설정 화면 캡처를 장면마다 보여 주고, 누를 곳에 탭 원과 Lucide pointer 손가락을 얹어요.
 * 장면은 1.4초 뒤 다음 장으로 디졸브 0.3초(EASE_OUT), 끝 장은 2초 뒤 첫 장으로 돌아가요(피그마 프로토타입 값).
 * 탭 원과 손가락 자리는 피그마 `shot` 안 `tap`, `icon/pointer` 자리 그대로예요. 끝 장(결과 화면)은 탭이 없어요.
 * 폰의 '애니메이션 줄이기'가 켜져 있으면 넘기지 않고 첫 장(누를 곳이 보이는 장)에 멈춰요.
 * 알림 허용은 시스템 팝업 하나라 옛 움직임 그대로예요.
 */

/** 장면 하나: 캡처 그림과 탭 원 왼쪽 위 자리(없으면 탭 없음). 손가락은 원에서 (15.3, 27.3) 떨어져 있어요. */
internal class CaptureScene(@DrawableRes val image: Int, val tapX: Float? = null, val tapY: Float? = null)

private const val SCENE_MS = 1_400L
private const val LAST_SCENE_MS = 2_000L
private const val DISSOLVE_MS = 300
private val EaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)
private val TapSize = 36.dp
private val PointerSize = 32.dp
private val PointerDx = 15.3f
private val PointerDy = 27.3f

/** 피그마 `pointer` 그림자: 검정 50%, 아래 1, 흐림 3. */
private val PointerShadow = Color.Black.copy(alpha = 0.5f)

/** 장면 차례 넘김 그림 칸. [width] x [height]는 T2 카드 280x184, T2-2 시트 312x200이에요. */
@Composable
internal fun CaptureSlideshow(scenes: List<CaptureScene>, width: Dp, height: Dp, tag: String) {
    val still = MorningTheme.reduceMotion
    var index by remember(scenes) { mutableIntStateOf(0) }
    LaunchedEffect(scenes, still) {
        if (still) {
            index = 0
            return@LaunchedEffect
        }
        while (true) {
            delay(if (index == scenes.lastIndex) LAST_SCENE_MS else SCENE_MS)
            index = (index + 1) % scenes.size
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .testTag(tag),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            Modifier
                .size(width, height)
                .clip(RoundedCornerShape(MorningDimens.radiusCard))
                .background(MorningTheme.colors.backgroundRaised),
        ) {
            Crossfade(
                targetState = index,
                animationSpec = tween(DISSOLVE_MS, easing = EaseOut),
                label = "captureScene",
            ) { i -> SceneView(scenes[i]) }
        }
    }
}

@Composable
private fun SceneView(scene: CaptureScene) {
    val primary = MorningTheme.colors.primaryDefault
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(scene.image),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        val x = scene.tapX
        val y = scene.tapY
        if (x != null && y != null) {
            Box(
                Modifier
                    .offset(x.dp, y.dp)
                    .size(TapSize)
                    .background(primary.copy(alpha = 0.18f), CircleShape)
                    .border(2.5.dp, primary, CircleShape),
            )
            Icon(
                Lucide.Pointer,
                null,
                Modifier
                    .offset((x + PointerDx).dp, (y + PointerDy + 1f).dp)
                    .size(PointerSize)
                    .blur(3.dp),
                tint = PointerShadow,
            )
            Icon(
                Lucide.Pointer,
                null,
                Modifier
                    .offset((x + PointerDx).dp, (y + PointerDy).dp)
                    .size(PointerSize),
                tint = Color.White,
            )
        }
    }
}

/** T2 카드 7곳 장면(피그마 확정 장 1 + `1816:26366` 2장 이후). */
internal object CaptureScenes {
    val dnd = listOf(
        CaptureScene(R.drawable.t2cap_dnd_1, 87f, 123.6f),
        CaptureScene(R.drawable.t2cap_dnd_2, 224.7f, 84.1f),
        CaptureScene(R.drawable.t2cap_dnd_3),
    )
    val sleep = listOf(
        CaptureScene(R.drawable.t2cap_sleep_1, 87f, 9.2f),
        CaptureScene(R.drawable.t2cap_sleep_2, 104.5f, 51.6f),
        CaptureScene(R.drawable.t2cap_sleep_3, 98.7f, 104.5f),
        CaptureScene(R.drawable.t2cap_sleep_4, 223.1f, 80.7f),
        CaptureScene(R.drawable.t2cap_sleep_5, 31f, 106.9f),
        CaptureScene(R.drawable.t2cap_sleep_6),
        CaptureScene(R.drawable.t2cap_sleep_7),
    )
    val battery = listOf(
        CaptureScene(R.drawable.t2cap_bat_1, 46.2f, 120.5f),
        CaptureScene(R.drawable.t2cap_bat_2, 19.3f, 144.7f),
        CaptureScene(R.drawable.t2cap_bat_3),
    )
    val powerSaving = listOf(
        CaptureScene(R.drawable.t2cap_pw_1, 108f, 103.4f),
        CaptureScene(R.drawable.t2cap_pw_2, 48.1f, 144f),
        CaptureScene(R.drawable.t2cap_pw_3, 233.2f, 8.7f),
        CaptureScene(R.drawable.t2cap_pw_4, 31f, 41.1f),
        CaptureScene(R.drawable.t2cap_pw_5),
        CaptureScene(R.drawable.t2cap_pw_6, 200.6f, 9.5f),
        CaptureScene(R.drawable.t2cap_pw_7),
    )
    val volume = listOf(
        CaptureScene(R.drawable.t2cap_vol_1, 31f, 143.8f),
        CaptureScene(R.drawable.t2cap_vol_2, 75.3f, 107.2f),
        CaptureScene(R.drawable.t2cap_vol_3),
    )
    val fullScreen = listOf(
        CaptureScene(R.drawable.t2cap_fs_1, 252.4f, 124.5f),
        CaptureScene(R.drawable.t2cap_fs_2),
    )
    val overlay = listOf(
        CaptureScene(R.drawable.t2cap_ov_1, 252.4f, 72.2f),
        CaptureScene(R.drawable.t2cap_ov_2),
    )
}

/** T2 접는 카드 그림 칸(280x184). */
@Composable
internal fun GuideCapture(scenes: List<CaptureScene>, tag: String) =
    CaptureSlideshow(scenes, GuideSlotWidth, GuideSlotHeight, tag)

/** T2-2 시트 그림 칸(312x200). */
@Composable
internal fun SheetCapture(scenes: List<CaptureScene>, tag: String) =
    CaptureSlideshow(scenes, 312.dp, MotionSlotHeight, tag)

internal const val CAPTURE_TAG = "t2Capture_"
