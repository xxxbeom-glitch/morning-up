package com.lumian.morningup.feature.settings

import androidx.annotation.StringRes
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.BellRing
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.ChevronLeft
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Plus
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.theme.MorningDimens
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
private fun DeviceLabel(
    @StringRes text: Int,
    x: Dp,
    y: Dp,
    strong: Boolean = false,
    dim: Boolean = false,
    size: Float = 13f,
    lineHeight: Float = 18f,
    color: Color = MorningTheme.colors.textPrimary,
) {
    Text(
        text = stringResource(text),
        style = deviceText(size, lineHeight, if (strong) FontWeight.SemiBold else FontWeight.Medium),
        color = color,
        maxLines = 1,
        modifier = Modifier.offset(x = x, y = y).graphicsLayer { alpha = if (dim) DIM else 1f },
    )
}

@Composable
private fun DeviceIcon(icon: ImageVector, x: Dp, y: Dp, size: Dp, tint: Color, dim: Boolean = false) {
    Icon(
        icon,
        null,
        Modifier.offset(x = x, y = y).size(size).graphicsLayer { alpha = if (dim) DIM else 1f },
        tint = tint,
    )
}

/** 화면 위 '<' 와 제목(SemiBold 13/18, 흐림). */
@Composable
private fun DeviceHeader(@StringRes title: Int) {
    DeviceIcon(Lucide.ChevronLeft, 12.dp, 14.dp, 16.dp, MorningTheme.colors.textPrimary, dim = true)
    DeviceLabel(title, 34.dp, 13.dp, strong = true, dim = true)
}

/** 설정 목록 한 줄: 이름(16, y)과 오른쪽 '>' 14(186, y+2). */
@Composable
private fun DeviceNavRow(@StringRes label: Int, y: Dp, picked: Boolean = false) {
    DeviceLabel(label, 16.dp, y, strong = picked, dim = !picked)
    DeviceIcon(Lucide.ChevronRight, 186.dp, y + 2.dp, 14.dp, MorningTheme.colors.textTertiary, dim = !picked)
}

/** 누름 칸 200x34(모서리 8, `background/raised`). */
@Composable
private fun DevicePress(y: Dp, alpha: () -> Float) {
    Box(
        Modifier
            .offset(x = 8.dp, y = y)
            .size(200.dp, 34.dp)
            .graphicsLayer { this.alpha = alpha() }
            .background(MorningTheme.colors.backgroundRaised, RoundedCornerShape(8.dp)),
    )
}

/** 작은 토글 그림 36x20(움직이지 않는 그림, 켜짐은 위에 겹쳐 투명도로 보여요). */
@Composable
private fun DeviceToggle(x: Dp, y: Dp, on: Boolean, alpha: () -> Float = { 1f }) {
    val colors = MorningTheme.colors
    Box(
        Modifier
            .offset(x = x, y = y)
            .size(36.dp, 20.dp)
            .graphicsLayer { this.alpha = alpha() }
            .background(if (on) colors.primaryDefault else colors.controlTrackOff, CircleShape),
    ) {
        Box(
            Modifier
                .offset(x = if (on) 19.dp else 3.dp, y = 3.dp)
                .size(14.dp)
                .background(colors.surfaceCard, CircleShape),
        )
        if (on) {
            Box(
                Modifier
                    .offset(x = 8.75.dp, y = 7.dp)
                    .size(1.5.dp, 6.dp)
                    .background(colors.surfaceCard, CircleShape),
            )
        }
    }
}

/** 라디오 그림 20(고리 16.7, 선 1.67, 고르면 `primary/default` 점 8.3). */
@Composable
private fun DeviceRadio(x: Dp, y: Dp, selected: Boolean, alpha: () -> Float) {
    val colors = MorningTheme.colors
    Box(
        Modifier.offset(x = x, y = y).size(20.dp).graphicsLayer { this.alpha = alpha() },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(16.67.dp)
                .border(1.67.dp, if (selected) colors.primaryDefault else colors.controlTrackOff, CircleShape),
        )
        if (selected) Box(Modifier.size(8.33.dp).background(colors.primaryDefault, CircleShape))
    }
}

/** 이르나 앱 아이콘(피그마 app icon 이르나). */
@Composable
private fun AppIcon(x: Dp, y: Dp, size: Dp, dim: Boolean = false) {
    Image(
        painter = painterResource(R.drawable.ic_power_sheet_app_icon),
        contentDescription = null,
        modifier = Modifier.offset(x = x, y = y).size(size).graphicsLayer { alpha = if (dim) DIM else 1f },
    )
}

/** 다른 앱 아이콘 자리 24(모서리 7, `border/default`, 흐림). */
@Composable
private fun OtherAppIcon(x: Dp, y: Dp) {
    Box(
        Modifier
            .offset(x = x, y = y)
            .size(24.dp)
            .graphicsLayer { alpha = DIM }
            .background(MorningTheme.colors.borderDefault, RoundedCornerShape(7.dp)),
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

/** 폰 화면 248x200(왼쪽 32, 위 28, 모서리 16). 칸 아래로 넘친 부분은 잘려요. */
@Composable
private fun SheetScreen(alpha: () -> Float, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .offset(x = 32.dp, y = 28.dp)
            .size(248.dp, 200.dp)
            .graphicsLayer { this.alpha = alpha() }
            .clip(RoundedCornerShape(16.dp))
            .background(MorningTheme.colors.surfaceCard),
        content = content,
    )
}

/** 한 바퀴 4.16초(피그마 1515:15842). */
private const val NOTIFICATIONS_LOOP_MS = 4160

/**
 * T2-2 알림 움직임(1515:15842): 알림 허용 창이 나타나고, 손가락이 '허용'을 누르면 창이 작아지며 사라진 뒤
 * 종 아이콘과 체크 표시가 튀어나왔다 사라져요.
 */
@Composable
internal fun NotificationsSheetMotion() {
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

/** 한 바퀴 3.9초(피그마 1515:15844). */
private const val FULL_SCREEN_LOOP_MS = 3900

/** T2-2 전체 화면 알림 움직임(1515:15844): 앱 설정 화면에서 손가락이 '권한 허용' 토글을 눌러 켜요. */
@Composable
internal fun FullScreenSheetMotion() {
    val colors = MorningTheme.colors
    val still = MorningTheme.reduceMotion
    val loop = FULL_SCREEN_LOOP_MS
    val t = rememberInfiniteTransition(label = "t2FullScreen")
    val screen by t.screenAlpha(loop)
    val on by t.showAt("toggleOn", loop, 1625, 1885)
    val tap = t.tap(loop, 975)
    SheetSlot {
        SheetScreen({ if (still) 1f else screen }) {
            DeviceHeader(R.string.permission_full_screen)
            AppIcon(16.dp, 48.dp, 28.dp, dim = true)
            DeviceLabel(R.string.t2m_app_name, 52.dp, 53.dp, strong = true, dim = true)
            Box(
                Modifier
                    .offset(x = 16.dp, y = 88.dp)
                    .size(216.dp, 1.dp)
                    .graphicsLayer { alpha = DIM }
                    .background(colors.borderDivider),
            )
            DeviceLabel(R.string.t2m_permission_allow, 16.dp, 102.dp)
            DeviceToggle(196.dp, 100.dp, on = false)
            DeviceToggle(196.dp, 100.dp, on = true) { if (still) 1f else on }
        }
        if (!still) TapDot(230.dp, 122.dp, tap)
    }
}

/** 한 바퀴 4.16초(피그마 1515:15846). */
private const val OVERLAY_LOOP_MS = 4160

/** T2-2 다른 앱 위에 표시 움직임(1515:15846): 앱 목록이 위로 36 밀리고, 손가락이 '이르나' 토글을 눌러 켜요. */
@Composable
internal fun OverlaySheetMotion() {
    val colors = MorningTheme.colors
    val still = MorningTheme.reduceMotion
    val loop = OVERLAY_LOOP_MS
    val t = rememberInfiniteTransition(label = "t2Overlay")
    val screen by t.screenAlpha(loop)
    val scroll by t.loop("scroll", loop, Key(520, 0f), Key(1170, -36f, MorningMotion.EaseInOut))
    val on by t.showAt("toggleOn", loop, 2015, 2275)
    val tap = t.tap(loop, 1365)
    SheetSlot {
        SheetScreen({ if (still) 1f else screen }) {
            // 목록(위 44에서 시작, 줄 40 간격)이 머리 아래로 밀려 올라가요.
            Box(
                Modifier
                    .offset(y = 44.dp)
                    .size(248.dp, 200.dp)
                    .graphicsLayer { translationY = (if (still) -36f else scroll) * density },
            ) {
                listOf(
                    0.dp to R.string.t2m_calculator,
                    40.dp to R.string.t2m_memo,
                    120.dp to R.string.t2m_calendar,
                ).forEach { (top, name) ->
                    OtherAppIcon(16.dp, top + 8.dp)
                    DeviceLabel(name, 50.dp, top + 12.dp, dim = true)
                    DeviceToggle(196.dp, top + 10.dp, on = false) { DIM }
                }
                AppIcon(16.dp, 88.dp, 24.dp)
                DeviceLabel(R.string.t2m_app_name, 50.dp, 92.dp, strong = true)
                DeviceToggle(196.dp, 90.dp, on = false)
                DeviceToggle(196.dp, 90.dp, on = true) { if (still) 1f else on }
            }
            Box(Modifier.size(248.dp, 44.dp).background(colors.surfaceCard)) {
                DeviceHeader(R.string.permission_overlay)
            }
        }
        if (!still) TapDot(230.dp, 120.dp, tap)
    }
}

// ---------------------------------------------------------------- T2 접는 카드 칸 (280x184)

/** 접는 카드 칸 바탕 280x184(`background/raised`, 모서리 `radius/card`). 넓은 화면에서는 가운데 맞춰요. */
@Composable
private fun GuideSlot(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(GuideSlotHeight)
            .clip(RoundedCornerShape(MorningDimens.radiusCard))
            .background(MorningTheme.colors.backgroundRaised),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(Modifier.size(GuideSlotWidth, GuideSlotHeight), content = content)
    }
}

/** 한 바퀴 5.2초(피그마 1515:15854, 15856, 15858, 1583:20169). 알람 음량만 5.46초. */
private const val GUIDE_LOOP_MS = 5200
private const val VOLUME_LOOP_MS = 5460

/** 폰 화면 216x180(왼쪽 32, 위 26, 모서리 16) 안에 두 장이 나란히 있고, 1.625초에 왼쪽으로 216 밀려 둘째 장이 보여요. */
private class GuideTimeline(val screen: State<Float>, val pages: State<Float>, val press: State<Float>, val tap1: Tap)

@Composable
private fun InfiniteTransition.guideTimeline(loopMs: Int) = GuideTimeline(
    screen = screenAlpha(loopMs),
    pages = loop("pages", loopMs, Key(1625, 0f), Key(2145, -216f, MorningMotion.EaseInOut)),
    press = showAt("press", loopMs, 1235, 1430),
    tap1 = tap(loopMs, 715),
)

@Composable
private fun GuideScreen(
    timeline: GuideTimeline,
    page1: @Composable BoxScope.() -> Unit,
    page2: @Composable BoxScope.() -> Unit,
) {
    val still = MorningTheme.reduceMotion
    Box(
        modifier = Modifier
            .offset(x = 32.dp, y = 26.dp)
            .size(216.dp, 180.dp)
            .graphicsLayer { alpha = if (still) 1f else timeline.screen.value }
            .clip(RoundedCornerShape(16.dp))
            .background(MorningTheme.colors.surfaceCard),
    ) {
        Box(
            Modifier
                .size(432.dp, 180.dp)
                .graphicsLayer { translationX = (if (still) -216f else timeline.pages.value) * density },
        ) {
            Box(Modifier.size(216.dp, 180.dp).clip(RoundedCornerShape(0.dp)), content = page1)
            Box(Modifier.offset(x = 216.dp).size(216.dp, 180.dp).clip(RoundedCornerShape(0.dp)), content = page2)
        }
    }
}

/** T2 배터리 펼침 움직임(1515:15854): '배터리'를 눌러 넘어가 '최적화'에서 '제한 없음'으로 골라요. */
@Composable
internal fun BatteryGuideMotion() {
    val still = MorningTheme.reduceMotion
    val loop = GUIDE_LOOP_MS
    val t = rememberInfiniteTransition(label = "t2Battery")
    val timeline = t.guideTimeline(loop)
    val picked by t.showAt("unrestricted", loop, 3185, 3380)
    val wasPicked by t.showAt("optimized", loop, 3185, 3380, start = DIM, end = 0f)
    val tap2 = t.tap(loop, 2535)
    GuideSlot {
        GuideScreen(
            timeline,
            page1 = {
                DeviceHeader(R.string.t2m_app_name)
                DeviceNavRow(R.string.t2m_notifications, 52.dp)
                DeviceNavRow(R.string.t2m_permissions, 86.dp)
                DevicePress(112.dp) { if (still) 0f else timeline.press.value }
                DeviceNavRow(R.string.t2m_battery, 120.dp, picked = true)
            },
            page2 = {
                DeviceHeader(R.string.t2m_battery)
                DeviceLabel(R.string.t2m_unrestricted, 44.dp, 52.dp)
                DeviceRadio(16.dp, 51.dp, selected = false) { 1f }
                DeviceRadio(16.dp, 51.dp, selected = true) { if (still) 1f else picked }
                DeviceLabel(R.string.t2m_optimized, 44.dp, 86.dp, dim = true)
                DeviceRadio(16.dp, 85.dp, selected = false) { DIM }
                DeviceRadio(16.dp, 85.dp, selected = true) { if (still) 0f else wasPicked }
                DeviceLabel(R.string.t2m_restricted, 44.dp, 120.dp, dim = true)
                DeviceRadio(16.dp, 119.dp, selected = false) { DIM }
            },
        )
        if (!still) {
            TapDot(172.dp, 139.dp, timeline.tap1)
            TapDot(42.dp, 71.dp, tap2)
        }
    }
}

/** 두 번째 장이 '이름 + 토글' 줄 셋이고 첫 줄 토글을 켜는 움직임(방해 금지, 수면 모드). */
@Composable
private fun ToggleGuideMotion(
    label: String,
    @StringRes title1: Int,
    rows1: List<Int>,
    pickedRow: Int,
    @StringRes title2: Int,
    rows2: List<Int>,
) {
    val still = MorningTheme.reduceMotion
    val loop = GUIDE_LOOP_MS
    val t = rememberInfiniteTransition(label = label)
    val timeline = t.guideTimeline(loop)
    val on by t.showAt("toggleOn", loop, 3185, 3445)
    val tap2 = t.tap(loop, 2535)
    val pressY = 52.dp + 34.dp * pickedRow - 8.dp
    GuideSlot {
        GuideScreen(
            timeline,
            page1 = {
                DeviceHeader(title1)
                rows1.forEachIndexed { i, row ->
                    if (i == pickedRow) DevicePress(pressY) { if (still) 0f else timeline.press.value }
                    DeviceNavRow(row, 52.dp + 34.dp * i, picked = i == pickedRow)
                }
            },
            page2 = {
                DeviceHeader(title2)
                rows2.forEachIndexed { i, row ->
                    val y = 52.dp + 34.dp * i
                    DeviceLabel(row, 16.dp, y, strong = i == 0, dim = i != 0)
                    if (i == 0) {
                        DeviceToggle(164.dp, y - 1.dp, on = false)
                        DeviceToggle(164.dp, y - 1.dp, on = true) { if (still) 1f else on }
                    } else {
                        DeviceToggle(164.dp, y - 1.dp, on = false) { DIM }
                    }
                }
            },
        )
        if (!still) {
            TapDot(172.dp, pressY + 27.dp, timeline.tap1)
            TapDot(198.dp, 71.dp, tap2)
        }
    }
}

/** T2 방해 금지 펼침 움직임(1515:15856): '알람 및 소리'를 눌러 넘어가 '알람' 토글을 켜요. */
@Composable
internal fun DndGuideMotion() = ToggleGuideMotion(
    label = "t2Dnd",
    title1 = R.string.t2m_dnd,
    rows1 = listOf(R.string.t2m_schedule, R.string.t2m_alarms_sounds, R.string.t2m_app_notifications),
    pickedRow = 1,
    title2 = R.string.t2m_alarms_sounds,
    rows2 = listOf(R.string.t2m_alarms, R.string.t2m_media_sound, R.string.t2m_touch_sound),
)

/** T2 수면 모드 앱 사용 제한 펼침 움직임(1583:20169, TSK-399 B안): '앱 사용 제한'을 눌러 넘어가 '이르나' 토글을 켜요. */
@Composable
internal fun SleepModeGuideMotion() = ToggleGuideMotion(
    label = "t2SleepMode",
    title1 = R.string.t2m_sleep,
    rows1 = listOf(R.string.t2m_on_time, R.string.t2m_app_limit, R.string.t2m_dnd),
    pickedRow = 1,
    title2 = R.string.t2m_app_limit,
    rows2 = listOf(R.string.t2m_app_name, R.string.t2m_camera, R.string.t2m_gallery),
)

/** T2 절전 예외 앱 펼침 움직임(1515:15858): '절전 예외 앱'을 눌러 넘어가 '앱 추가'를 누르면 이르나 줄이 내려앉아요. */
@Composable
internal fun PowerSavingGuideMotion() {
    val colors = MorningTheme.colors
    val still = MorningTheme.reduceMotion
    val loop = GUIDE_LOOP_MS
    val t = rememberInfiniteTransition(label = "t2PowerSaving")
    val timeline = t.guideTimeline(loop)
    val addPress by t.loop(
        "addPress",
        loop,
        Key(2990, 0f),
        Key(3120, 1f, EaseOut),
        Key(3510, 1f),
        Key(3770, 0f, EaseOut),
    )
    val added by t.showAt("added", loop, 3510, 3900)
    val drop by t.loop("addedDrop", loop, Key(3510, -10f), Key(3900, 0f, EaseOut))
    val tap2 = t.tap(loop, 2470)
    GuideSlot {
        GuideScreen(
            timeline,
            page1 = {
                DeviceHeader(R.string.t2m_battery)
                DeviceNavRow(R.string.t2m_power_saving_apps, 52.dp)
                DevicePress(78.dp) { if (still) 0f else timeline.press.value }
                DeviceNavRow(R.string.t2m_power_saving_except, 86.dp, picked = true)
                DeviceNavRow(R.string.t2m_unused_apps, 120.dp)
            },
            page2 = {
                DeviceHeader(R.string.t2m_power_saving_except)
                DevicePress(44.dp) { if (still) 0f else addPress }
                DeviceIcon(Lucide.Plus, 16.dp, 53.dp, 16.dp, colors.primaryDefault)
                DeviceLabel(R.string.t2m_add_app, 40.dp, 52.dp, strong = true, color = colors.primaryDefault)
                Box(
                    Modifier
                        .offset(y = 78.dp)
                        .size(216.dp, 34.dp)
                        .graphicsLayer {
                            alpha = if (still) 1f else added
                            translationY = (if (still) 0f else drop) * density
                        },
                ) {
                    AppIcon(16.dp, 6.dp, 22.dp)
                    DeviceLabel(R.string.t2m_app_name, 46.dp, 8.dp, strong = true)
                }
            },
        )
        if (!still) {
            TapDot(172.dp, 105.dp, timeline.tap1)
            TapDot(76.dp, 71.dp, tap2)
        }
    }
}

/** T2 알람 음량 펼침 움직임(1515:15860): '음량'을 눌러 넘어가 '알람' 막대를 끌어 오른쪽 끝 가까이 올려요. */
@Composable
internal fun VolumeGuideMotion() {
    val colors = MorningTheme.colors
    val still = MorningTheme.reduceMotion
    val loop = VOLUME_LOOP_MS
    val t = rememberInfiniteTransition(label = "t2Volume")
    val timeline = t.guideTimeline(loop)
    // 알람 막대 채움 28 → 166, 손잡이 +138 (3.055초 → 3.965초, Ease In And Out)
    val slide by t.loop("slide", loop, Key(3055, 0f), Key(3965, 1f, MorningMotion.EaseInOut))
    val dragAlpha by t.loop(
        "dragAlpha",
        loop,
        Key(2535, 0f),
        Key(2730, 0.2f, EaseOut),
        Key(4095, 0.2f),
        Key(5460, 0f, EaseOut),
    )
    val dragIn by t.loop("dragIn", loop, Key(2535, 1f), Key(2990, 0f, EaseOut))
    GuideSlot {
        GuideScreen(
            timeline,
            page1 = {
                DeviceHeader(R.string.t2m_sound_vibration)
                DeviceNavRow(R.string.t2m_sound_mode, 52.dp)
                DeviceNavRow(R.string.t2m_ringtone, 86.dp)
                DevicePress(112.dp) { if (still) 0f else timeline.press.value }
                DeviceNavRow(R.string.t2m_volume, 120.dp, picked = true)
            },
            page2 = {
                DeviceHeader(R.string.t2m_volume)
                VolumeBar(R.string.t2m_ringtone, 42.dp, fill = 110.dp, dim = true) { 0f }
                VolumeBar(R.string.t2m_media, 78.dp, fill = 92.dp, dim = true) { 0f }
                VolumeBar(R.string.t2m_alarms, 114.dp, fill = 28.dp, dim = false) { if (still) 1f else slide }
            },
        )
        if (!still) {
            TapDot(172.dp, 139.dp, timeline.tap1)
            Box(
                Modifier
                    .offset(x = 60.dp, y = 146.dp)
                    .size(32.dp)
                    .graphicsLayer {
                        alpha = dragAlpha
                        translationX = (20f * dragIn + 138f * slide) * density
                        translationY = 30f * dragIn * density
                    }
                    .background(colors.textPrimary, CircleShape),
            )
        }
    }
}

/** 음량 막대 한 줄: 이름(12/16), 아래 4 막대 184(16, y+20), 채움과 손잡이 14. [grow]가 1이면 채움이 138 늘어요. */
@Composable
private fun VolumeBar(@StringRes label: Int, y: Dp, fill: Dp, dim: Boolean, grow: () -> Float) {
    val colors = MorningTheme.colors
    DeviceLabel(
        label,
        16.dp,
        y,
        strong = !dim,
        dim = dim,
        size = 12f,
        lineHeight = 16f,
        color = if (dim) colors.textSecondary else colors.textPrimary,
    )
    val barAlpha = if (dim) DIM else 1f
    Box(
        Modifier
            .offset(x = 16.dp, y = y + 20.dp)
            .size(184.dp, 4.dp)
            .graphicsLayer { alpha = barAlpha }
            .background(colors.borderDefault, CircleShape),
    )
    Box(
        Modifier
            .offset(x = 16.dp, y = y + 20.dp)
            .size(184.dp, 4.dp)
            .graphicsLayer {
                alpha = barAlpha
                // 채움 폭을 grow에 맞춰 늘려요(왼쪽 기준).
                val width = fill.toPx() + 138.dp.toPx() * grow()
                scaleX = width / size.width
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
            }
            .background(colors.primaryDefault, CircleShape),
    )
    Box(
        Modifier
            .offset(x = 16.dp + fill - 7.dp, y = y + 15.dp)
            .size(14.dp)
            .graphicsLayer {
                alpha = barAlpha
                translationX = 138.dp.toPx() * grow()
            }
            .background(colors.primaryDefault, CircleShape),
    )
}
