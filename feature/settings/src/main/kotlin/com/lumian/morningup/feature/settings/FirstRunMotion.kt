package com.lumian.morningup.feature.settings

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.composables.icons.lucide.Lock
import com.composables.icons.lucide.Lucide
import com.lumian.morningup.core.designsystem.theme.MorningFixedColors
import com.lumian.morningup.core.designsystem.theme.MorningShadows
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.designsystem.theme.Pretendard
import com.lumian.morningup.core.designsystem.theme.morningShadow
import com.lumian.morningup.core.ui.AlarmText
import com.lumian.morningup.feature.settings.FirstRunMotionTokens as T
import java.time.LocalDate
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 시험에서 그림 칸을 찾는 이름. */
internal const val FIRST_RUN_PICTURE_TAG_PREFIX = "firstRunPicture"

/**
 * 권한 장(O2-2, O2-3, O2-4) 그림 칸(328x280). 움직임 부품(328x360)은 칸보다 40 위에서 시작하고, 넘쳐도 자르지 않아요.
 * O2-2: 퍼지는 원 + 잠금 화면 위로 알람이 올라오는 폰(75%). O2-3: 배터리 최적화 해제 창. O2-4: '다른 앱 위에 표시' 스위치.
 * 폰의 '애니메이션 줄이기'가 켜져 있으면 끝 장면에서 멈춰 있어요.
 */
@Composable
internal fun FirstRunPicture(step: FirstRunPermissionStep, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(T.SLOT_WIDTH.dp, T.SLOT_HEIGHT.dp)
            .testTag(FIRST_RUN_PICTURE_TAG_PREFIX + step.name),
    ) {
        when (step) {
            FirstRunPermissionStep.FullScreen -> {
                MotionWaves(Modifier.figma(T.Motion))
                // 부품(328x360)을 75%로 줄여 칸의 (41, 5)에 246x270으로 놓아요.
                Box(Modifier.figma(T.FullscreenPlace)) {
                    MotionFullscreen(
                        Modifier
                            .figma(ScaledFullscreen)
                            .graphicsLayer {
                                scaleX = T.FULLSCREEN_SCALE
                                scaleY = T.FULLSCREEN_SCALE
                            },
                    )
                }
            }
            FirstRunPermissionStep.Battery -> MotionBatteryDialog(Modifier.figma(T.Motion))
            FirstRunPermissionStep.Overlay -> MotionOverlayToggle(Modifier.figma(T.Motion))
        }
    }
}

/** 줄이기 전 부품을 246x270 칸 가운데에 놓으면 (41, 45)만큼 밖으로 나가요. */
private val ScaledFullscreen = FigmaRect(
    x = (T.FullscreenPlace.w - T.Motion.w) / 2,
    y = (T.FullscreenPlace.h - T.Motion.h) / 2,
    w = T.Motion.w,
    h = T.Motion.h,
)

/** 부모 안 (x, y)에 w x h로 놓아요(피그마 좌표 그대로). 부모보다 커도 줄이지 않고, 넘치는 부분은 자르지 않아요. */
internal fun Modifier.figma(r: FigmaRect): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(Constraints.fixed(r.w.dp.roundToPx(), r.h.dp.roundToPx()))
    layout(constraints.constrainWidth(placeable.width), constraints.constrainHeight(placeable.height)) {
        placeable.place(r.x.dp.roundToPx(), r.y.dp.roundToPx())
    }
}

/** 피그마 글자 크기(dp)를 폰 글자 크기 설정과 상관없이 그대로 써요. 그림 속 글자라 커지면 칸 밖으로 나가요. */
@Composable
internal fun fixedSp(size: Float): TextUnit = with(LocalDensity.current) { size.dp.toSp() }

@Composable
internal fun FigmaText(
    text: String,
    rect: FigmaRect,
    size: Float,
    weight: FontWeight,
    color: Color,
    alignment: Alignment = Alignment.Center,
    lineHeight: Float? = null,
) {
    Box(Modifier.figma(rect), contentAlignment = alignment) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = Pretendard,
                fontWeight = weight,
                fontSize = fixedSp(size),
                lineHeight = lineHeight?.let { fixedSp(it) } ?: TextUnit.Unspecified,
                color = color,
                // ISS-215, 216: 한 줄 글도 피그마처럼 줄 높이 안 가운데에 두고 위아래를 자르지 않아요(앱 글 스타일과 같음).
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.None,
                ),
            ),
            textAlign = if (alignment == Alignment.Center) TextAlign.Center else TextAlign.Start,
            // 줄은 문구 안 줄바꿈으로만 나눠요(피그마처럼 정해 둔 줄).
            softWrap = false,
        )
    }
}

/** 피그마 GENTLE 스프링(질량 1, 강성 100, 감쇠 15). */
internal fun gentle(): AnimationSpec<Float> =
    spring(dampingRatio = T.GENTLE_DAMPING_RATIO, stiffness = T.GENTLE_STIFFNESS)

/** 누름 원. (cx, cy)를 가운데로 [from]에서 [to]로 커지며 [alpha]만큼 보여요. */
@Composable
private fun TapCircle(
    centerX: Float,
    centerY: Float,
    grow: Float,
    alpha: Float,
    from: Float = T.TAP_FROM,
    to: Float = T.TAP_TO,
) {
    if (alpha <= 0f) return
    val diameter = lerp(from, to, grow)
    Box(
        Modifier
            .figma(FigmaRect(centerX - diameter / 2, centerY - diameter / 2, diameter, diameter))
            .background(MorningTheme.colors.textPrimary.copy(alpha = alpha.coerceIn(0f, 1f)), CircleShape),
    )
}

// ---------------------------------------------------------------- Motion Waves 4 (O2-2)

/**
 * 원 4개가 안쪽부터 하나씩 커지며 나타나고(0.1초 기다림, 원마다 0.45초 Ease out, 사이 0.01초),
 * 0.3초 쉰 뒤 0.6초 동안 함께 80% 크기로 줄며 사라져요. 한 바퀴 약 2.8초.
 */
@Composable
private fun MotionWaves(modifier: Modifier = Modifier) {
    val reduceMotion = MorningTheme.reduceMotion
    val rings = remember { List(T.WaveSizes.size) { Animatable(0f) } }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            rings.forEach { it.snapTo(1f) }
            return@LaunchedEffect
        }
        rings.forEach { it.snapTo(0f) }
        while (true) {
            delay(T.WAVE_START_WAIT)
            rings.forEachIndexed { index, ring ->
                if (index > 0) delay(T.WAVE_GAP)
                ring.animateTo(1f, tween(T.WAVE_GROW, easing = T.EaseOut))
            }
            delay(T.WAVE_HOLD)
            coroutineScope {
                rings.forEach { ring -> launch { ring.animateTo(0f, tween(T.WAVE_FADE, easing = T.EaseInOut)) } }
            }
        }
    }
    val color = MorningTheme.colors.primaryDefault
    Canvas(modifier) {
        val center = Offset(T.WAVE_CENTER_X.dp.toPx(), T.WAVE_CENTER_Y.dp.toPx())
        // 피그마 순서대로 큰 원이 아래에 깔려요.
        for (index in rings.indices.reversed()) {
            val shown = rings[index].value
            if (shown <= 0f) continue
            val diameter = T.WaveSizes[index] * lerp(T.WAVE_HIDDEN_SCALE, 1f, shown)
            drawCircle(
                color = color.copy(alpha = T.WaveAlphas[index] * shown),
                radius = (diameter / 2).dp.toPx(),
                center = center,
            )
        }
    }
}

// ---------------------------------------------------------------- Motion Fullscreen (O2-2)

/**
 * 폰 잠금 화면 06:59 → 1.2초 뒤 07:00 → 0.35초 뒤 알람 화면이 0.15초 만에 올라와요(Ease out) →
 * 0.25초 뒤 폰이 좌우로 9번(0.04초씩) 떨고, 0.45초 쉬고 다시 9번 떨어요 → 1.2초 뒤 0.4초 동안 잠금 화면으로 겹쳐 바뀌어요.
 */
@Composable
private fun MotionFullscreen(modifier: Modifier = Modifier) {
    val reduceMotion = MorningTheme.reduceMotion
    val clockNew = remember { Animatable(0f) }
    val alarmRise = remember { Animatable(0f) }
    val alarmAlpha = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            clockNew.snapTo(1f)
            alarmRise.snapTo(1f)
            alarmAlpha.snapTo(1f)
            shake.snapTo(0f)
            return@LaunchedEffect
        }
        suspend fun shakeNine() {
            repeat(T.PHONE_SHAKE_COUNT) { index ->
                if (index > 0) delay(T.FULL_SHAKE_GAP)
                val target = when {
                    index == T.PHONE_SHAKE_COUNT - 1 -> 0f
                    index % 2 == 0 -> -T.PHONE_SHAKE_PX
                    else -> T.PHONE_SHAKE_PX
                }
                shake.animateTo(target, tween(T.FULL_SHAKE_STEP, easing = LinearEasing))
            }
        }
        while (true) {
            clockNew.snapTo(0f)
            alarmRise.snapTo(0f)
            alarmAlpha.snapTo(0f)
            delay(T.FULL_LOCK_HOLD)
            clockNew.snapTo(1f)
            delay(T.FULL_ALARM_WAIT)
            coroutineScope {
                launch { alarmRise.animateTo(1f, tween(T.FULL_ALARM_RISE, easing = T.EaseOut)) }
                launch { alarmAlpha.animateTo(1f, tween(T.FULL_ALARM_RISE, easing = T.EaseOut)) }
            }
            delay(T.FULL_SHAKE_WAIT)
            shakeNine()
            delay(T.FULL_SHAKE_PAUSE)
            shakeNine()
            delay(T.FULL_END_HOLD)
            // 겹쳐 바뀌기: 알람 화면 밑의 시계를 06:59로 돌려 두고 알람 화면만 흐려지게 하면 두 장면이 겹쳐 보여요.
            clockNew.snapTo(0f)
            alarmAlpha.animateTo(0f, tween(T.FULL_DISSOLVE, easing = T.EaseInOut))
        }
    }
    Box(modifier) {
        Box(Modifier.figma(T.Phone).graphicsLayer { translationX = shake.value.dp.toPx() }) {
            PhoneBody(clockNew = clockNew.value, alarmRise = alarmRise.value, alarmAlpha = alarmAlpha.value)
        }
    }
}

@Composable
private fun PhoneBody(clockNew: Float, alarmRise: Float, alarmAlpha: Float) {
    val colors = MorningTheme.colors
    val buttonShape = RoundedCornerShape(T.PHONE_BUTTON_RADIUS.dp)
    listOf(T.PhonePower, T.PhoneVolDown, T.PhoneVolUp).forEach { rect ->
        Box(Modifier.figma(rect).background(T.PhoneButtonColor, buttonShape))
    }
    Box(
        Modifier
            .figma(FigmaRect(0f, 0f, T.Phone.w, T.Phone.h))
            .background(colors.borderDefault, RoundedCornerShape(T.PHONE_RADIUS.dp)),
    )
    Box(Modifier.figma(T.PhoneBezel).background(T.PhoneBezelColor, RoundedCornerShape(T.PHONE_BEZEL_RADIUS.dp)))
    Box(
        Modifier
            .figma(T.PhoneScreen)
            .clip(RoundedCornerShape(T.PHONE_SCREEN_RADIUS.dp))
            .background(T.PhoneScreenColor),
    ) {
        Box(Modifier.figma(T.PhoneLock)) {
            Icon(
                imageVector = Lucide.Lock,
                contentDescription = null,
                tint = MorningFixedColors.White,
                modifier = Modifier.size(T.PhoneLock.w.dp),
            )
        }
        Box(Modifier.graphicsLayer { alpha = 1f - clockNew }) {
            FigmaText(
                stringResource(R.string.first_run_motion_clock_before),
                T.PhoneClock,
                T.PHONE_CLOCK_SIZE,
                FontWeight.Bold,
                MorningFixedColors.White,
            )
        }
        Box(Modifier.graphicsLayer { alpha = clockNew }) {
            FigmaText(
                stringResource(R.string.first_run_motion_clock_after),
                T.PhoneClock,
                T.PHONE_CLOCK_SIZE,
                FontWeight.Bold,
                MorningFixedColors.White,
            )
        }
        if (alarmAlpha > 0f) {
            val y = lerp(T.ALARM_FROM_Y, 0f, alarmRise)
            AlarmScreen(
                Modifier
                    .figma(FigmaRect(0f, y, T.PhoneScreen.w, T.PhoneScreen.h))
                    .graphicsLayer { alpha = alarmAlpha },
            )
        }
    }
    Box(Modifier.figma(T.PhoneIsland).background(T.PhoneIslandColor, CircleShape))
}

/**
 * 폰 속 알람 화면(피그마 O2-2 `I1517:20538;632:6966`): 빨강 `art/system/F2555A → B3242A` 바탕에 날짜
 * `text/on-sky-soft`, 시각 `text/on-sky`, 알약 '미션 시작'(ISS-134, 피그마가 최종이라 ISS-082의 하늘색을 되돌림).
 * 날짜는 오늘이에요.
 */
@Composable
private fun AlarmScreen(modifier: Modifier) {
    val colors = MorningTheme.colors
    val resources = LocalContext.current.resources
    val today = remember { LocalDate.now() }
    Box(modifier.background(Brush.verticalGradient(listOf(T.PhoneAlarmTop, T.PhoneAlarmBottom)))) {
        FigmaText(
            AlarmText.dateLong(resources, today),
            T.AlarmDate,
            T.ALARM_DATE_SIZE,
            FontWeight.Medium,
            colors.textOnSkySoft,
        )
        FigmaText(
            stringResource(R.string.first_run_motion_time),
            T.AlarmTime,
            T.ALARM_TIME_SIZE,
            FontWeight.Bold,
            colors.textOnSky,
        )
        Box(Modifier.figma(T.AlarmButton).background(colors.primaryDefault, CircleShape)) {
            FigmaText(
                stringResource(R.string.first_run_motion_mission_start),
                FigmaRect(0f, 0f, T.AlarmButton.w, T.AlarmButton.h),
                T.ALARM_BUTTON_TEXT_SIZE,
                FontWeight.Bold,
                colors.primaryOn,
            )
        }
    }
}

// ---------------------------------------------------------------- 대화 상자 움직임(O2-3, O4-1a 같음)

/** 대화 상자 움직임 값. 등장 0.2초 뒤 아래에서 GENTLE로 떠오르고, '허용'을 누르고 내려가며 사라졌다가 다시 떠요. */
private class DialogMotion {
    val y = Animatable(1f)
    val shown = Animatable(0f)
    val pressed = Animatable(0f)
    val tapAlpha = Animatable(0f)
    val tapGrow = Animatable(0f)
}

/** [y]: 0 제자리, 1 등장 전(아래), [T.DIALOG_CLOSED_RATIO] 닫힌 자리. 위치 거리는 부르는 쪽 크기에 곱해요. */
@Composable
private fun rememberDialogMotion(): DialogMotion {
    val reduceMotion = MorningTheme.reduceMotion
    val motion = remember { DialogMotion() }
    LaunchedEffect(reduceMotion) {
        with(motion) {
            if (reduceMotion) {
                y.snapTo(0f)
                shown.snapTo(1f)
                pressed.snapTo(0f)
                tapAlpha.snapTo(0f)
                return@LaunchedEffect
            }
            y.snapTo(1f)
            shown.snapTo(0f)
            delay(T.ENTER_WAIT)
            coroutineScope {
                launch { y.animateTo(0f, gentle()) }
                launch { shown.animateTo(1f, gentle()) }
                delay(T.ENTER_RISE)
            }
            while (true) {
                delay(T.DIALOG_START_WAIT)
                coroutineScope {
                    launch { tapAlpha.animateTo(T.TAP_ALPHA, tween(T.DIALOG_PRESS, easing = T.EaseOut)) }
                    launch { pressed.animateTo(1f, tween(T.DIALOG_PRESS, easing = T.EaseOut)) }
                }
                delay(T.DIALOG_PRESS_HOLD)
                coroutineScope {
                    launch { y.animateTo(T.DIALOG_CLOSED_RATIO, gentle()) }
                    launch { shown.animateTo(0f, gentle()) }
                    launch { tapGrow.animateTo(1f, gentle()) }
                    launch { tapAlpha.animateTo(0f, gentle()) }
                    delay(T.DIALOG_CLOSE)
                }
                delay(T.DIALOG_CLOSED_HOLD)
                tapGrow.snapTo(0f)
                coroutineScope {
                    launch { y.animateTo(0f, gentle()) }
                    launch { shown.animateTo(1f, gentle()) }
                    launch { pressed.animateTo(0f, gentle()) }
                    delay(T.DIALOG_REOPEN)
                }
            }
        }
    }
    return motion
}

// ---------------------------------------------------------------- Motion Battery Dialog (O2-3)

/** 온보딩 전용 배터리 최적화 해제 창(피그마 `Motion Battery Dialog`). 제목, 본문 세 줄, '거부'와 '허용'. */
@Composable
private fun MotionBatteryDialog(modifier: Modifier = Modifier) {
    val motion = rememberDialogMotion()
    val colors = MorningTheme.colors
    val shape = RoundedCornerShape(T.DIALOG_RADIUS.dp)
    val y = T.DIALOG_Y + motion.y.value * T.ENTER_FROM
    Box(modifier) {
        Box(
            Modifier
                .figma(FigmaRect(T.DIALOG_X, y, T.DIALOG_WIDTH, T.DIALOG_HEIGHT))
                .graphicsLayer { alpha = motion.shown.value.coerceIn(0f, 1f) }
                .clip(shape)
                .background(colors.surfaceCard, shape),
        ) {
            FigmaText(
                stringResource(R.string.first_run_motion_dialog_title),
                T.DialogTitle,
                T.DIALOG_TITLE_SIZE,
                FontWeight.SemiBold,
                colors.textPrimary,
                lineHeight = T.DIALOG_TITLE_LINE,
            )
            FigmaText(
                stringResource(R.string.first_run_motion_dialog_body),
                T.DialogBody,
                T.DIALOG_BODY_SIZE,
                FontWeight.Medium,
                colors.textTertiary,
                lineHeight = T.DIALOG_BODY_LINE,
            )
            Box(
                Modifier
                    .figma(T.DialogAllow)
                    .background(colors.primarySubtle.copy(alpha = colors.primarySubtle.alpha * motion.pressed.value)),
            )
            FigmaText(
                stringResource(R.string.first_run_motion_dialog_deny),
                T.DialogDeny,
                T.DIALOG_BUTTON_SIZE,
                FontWeight.SemiBold,
                colors.textTertiary,
                lineHeight = T.DIALOG_BUTTON_LINE,
            )
            FigmaText(
                stringResource(R.string.first_run_motion_dialog_allow),
                T.DialogAllow,
                T.DIALOG_BUTTON_SIZE,
                FontWeight.SemiBold,
                colors.primaryDefault,
                lineHeight = T.DIALOG_BUTTON_LINE,
            )
            TapCircle(T.DIALOG_TAP_CENTER_X, T.DIALOG_TAP_CENTER_Y, motion.tapGrow.value, motion.tapAlpha.value)
            Box(Modifier.figma(T.DialogDividerH).background(colors.borderDivider))
            Box(Modifier.figma(T.DialogDividerV).background(colors.borderDivider))
        }
    }
}

// ---------------------------------------------------------------- Motion Notification Dialog (O4-1a)

/**
 * O4-1a 알림 권한 창(피그마 `Motion Notification Dialog`, 0.857배). 움직임 칸(328x180) 안에 놓여요.
 * 등장과 누름은 배터리 창과 같고, 거리와 누름 원만 0.857배예요. 그림자 0 5.14 20.57, #14202E 14%.
 */
@Composable
internal fun MotionNotificationDialog(modifier: Modifier = Modifier) {
    val motion = rememberDialogMotion()
    val colors = MorningTheme.colors
    val shape = RoundedCornerShape(T.NOTIF_RADIUS.dp)
    val shadow = remember {
        Shadow(
            radius = T.NOTIF_SHADOW_BLUR.dp,
            color = T.NotifShadowColor,
            alpha = T.NOTIF_SHADOW_ALPHA,
            offset = DpOffset(0.dp, T.NOTIF_SHADOW_Y.dp),
        )
    }
    val y = T.NotifWindow.y + motion.y.value * T.ENTER_FROM * T.NOTIF_SCALE
    Box(modifier.size(T.NOTIF_SLOT_WIDTH.dp, T.NOTIF_SLOT_HEIGHT.dp)) {
        Box(
            Modifier
                .figma(FigmaRect(T.NotifWindow.x, y, T.NotifWindow.w, T.NotifWindow.h))
                .graphicsLayer { alpha = motion.shown.value.coerceIn(0f, 1f) }
                .morningShadow(shadow, shape)
                .clip(shape)
                .background(colors.surfaceCard, shape),
        ) {
            FigmaText(
                stringResource(R.string.first_run_motion_notif_title),
                T.NotifTitle,
                T.NOTIF_TITLE_SIZE,
                FontWeight.SemiBold,
                colors.textPrimary,
                lineHeight = T.NOTIF_TITLE_LINE,
            )
            Box(
                Modifier
                    .figma(T.NotifAllow)
                    .background(colors.primarySubtle.copy(alpha = colors.primarySubtle.alpha * motion.pressed.value)),
            )
            FigmaText(
                stringResource(R.string.first_run_motion_notif_deny),
                T.NotifDeny,
                T.NOTIF_BUTTON_SIZE,
                FontWeight.SemiBold,
                colors.textTertiary,
                lineHeight = T.NOTIF_BUTTON_LINE,
            )
            FigmaText(
                stringResource(R.string.first_run_motion_dialog_allow),
                T.NotifAllow,
                T.NOTIF_BUTTON_SIZE,
                FontWeight.SemiBold,
                colors.primaryDefault,
                lineHeight = T.NOTIF_BUTTON_LINE,
            )
            TapCircle(
                T.NOTIF_TAP_CENTER_X,
                T.NOTIF_TAP_CENTER_Y,
                motion.tapGrow.value,
                motion.tapAlpha.value,
                from = T.TAP_FROM * T.NOTIF_SCALE,
                to = T.TAP_TO * T.NOTIF_SCALE,
            )
            Box(Modifier.figma(T.NotifDividerH).background(colors.borderDivider))
            Box(Modifier.figma(T.NotifDividerV).background(colors.borderDivider))
        }
    }
}

// ---------------------------------------------------------------- Motion Overlay Toggle (O2-4)

/**
 * '다른 앱 위에 표시' 카드(이르나 아이콘, 이름, 스위치). 0.2초 뒤 16 아래에서 GENTLE로 떠오르며 나타나고,
 * 0.6초 쉰 뒤 누르는 원 → 스위치가 켜지며 서브 글이 '안 함'에서 '함'으로 바뀌어요. 1.6초 뒤 처음 장면으로 겹쳐 바뀌어요.
 */
@Composable
private fun MotionOverlayToggle(modifier: Modifier = Modifier) {
    val reduceMotion = MorningTheme.reduceMotion
    val enter = remember { Animatable(0f) }
    val on = remember { Animatable(0f) }
    val tapAlpha = remember { Animatable(0f) }
    val tapGrow = remember { Animatable(0f) }
    val leaving = remember { Animatable(0f) }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            enter.snapTo(1f)
            on.snapTo(1f)
            tapAlpha.snapTo(0f)
            leaving.snapTo(0f)
            return@LaunchedEffect
        }
        enter.snapTo(0f)
        delay(T.ENTER_WAIT)
        coroutineScope {
            launch { enter.animateTo(1f, gentle()) }
            delay(T.ENTER_RISE)
        }
        while (true) {
            on.snapTo(0f)
            tapAlpha.snapTo(0f)
            tapGrow.snapTo(0f)
            leaving.snapTo(0f)
            delay(T.TOGGLE_START_WAIT)
            tapAlpha.animateTo(T.TAP_ALPHA, tween(T.TOGGLE_PRESS, easing = T.EaseOut))
            delay(T.TOGGLE_PRESS_HOLD)
            coroutineScope {
                launch { on.animateTo(1f, gentle()) }
                launch { tapGrow.animateTo(1f, gentle()) }
                launch { tapAlpha.animateTo(0f, gentle()) }
                delay(T.TOGGLE_SWITCH)
            }
            delay(T.TOGGLE_END_HOLD)
            // 겹쳐 바뀌기: 밑에는 꺼진 장면, 위에는 켜진 장면을 두고 위쪽만 흐려지게 해요.
            on.snapTo(0f)
            leaving.snapTo(1f)
            leaving.animateTo(0f, tween(T.TOGGLE_DISSOLVE, easing = T.EaseInOut))
        }
    }
    val colors = MorningTheme.colors
    Box(
        modifier.graphicsLayer {
            alpha = enter.value.coerceIn(0f, 1f)
            translationY = ((1f - enter.value) * T.ENTER_FROM).dp.toPx()
        },
    ) {
        Box(Modifier.figma(T.ToggleCard).background(colors.surfaceCard, RoundedCornerShape(T.TOGGLE_CARD_RADIUS.dp)))
        // 피그마 회색 칸 대신 실제 이르나 아이콘(P6 시트와 같은 그림).
        Image(
            painter = painterResource(R.drawable.ic_power_sheet_app_icon),
            contentDescription = null,
            modifier = Modifier.figma(T.ToggleIcon),
        )
        FigmaText(
            stringResource(R.string.power_motion_app_name),
            T.ToggleLabel,
            T.TOGGLE_LABEL_SIZE,
            FontWeight.SemiBold,
            colors.textPrimary,
            Alignment.CenterStart,
            lineHeight = T.TOGGLE_LABEL_LINE,
        )
        ToggleState(on.value, alpha = 1f)
        if (leaving.value > 0f) ToggleState(1f, alpha = leaving.value)
        TapCircle(T.TOGGLE_TAP_CENTER_X, T.TOGGLE_TAP_CENTER_Y, tapGrow.value, tapAlpha.value)
    }
}

/** 서브 글 두 장(안 함, 함)과 스위치. [on]은 0(꺼짐)~1(켜짐), 스프링이라 조금 넘칠 수 있어요. */
@Composable
private fun ToggleState(on: Float, alpha: Float) {
    val colors = MorningTheme.colors
    val p = on.coerceIn(0f, 1f)
    val offAlpha = (1f - p) * alpha
    val onAlpha = p * alpha
    val shift = T.TOGGLE_SUB_SHIFT * on
    if (offAlpha > 0f) {
        Box(Modifier.graphicsLayer { this.alpha = offAlpha }) {
            FigmaText(
                stringResource(R.string.first_run_motion_overlay_off),
                FigmaRect(T.TOGGLE_SUB_X, T.TOGGLE_SUB_OFF_Y - shift, T.TOGGLE_SUB_W, T.TOGGLE_SUB_H),
                T.TOGGLE_SUB_SIZE,
                FontWeight.Medium,
                colors.textTertiary,
                Alignment.CenterStart,
                lineHeight = T.TOGGLE_SUB_H,
            )
        }
    }
    if (onAlpha > 0f) {
        Box(Modifier.graphicsLayer { this.alpha = onAlpha }) {
            FigmaText(
                stringResource(R.string.first_run_motion_overlay_on),
                FigmaRect(T.TOGGLE_SUB_X, T.TOGGLE_SUB_ON_Y - shift, T.TOGGLE_SUB_W, T.TOGGLE_SUB_H),
                T.TOGGLE_SUB_SIZE,
                FontWeight.Medium,
                colors.textTertiary,
                Alignment.CenterStart,
                lineHeight = T.TOGGLE_SUB_H,
            )
        }
    }
    Box(Modifier.graphicsLayer { this.alpha = alpha }) {
        Box(
            Modifier
                .figma(T.ToggleTrack)
                .background(
                    lerp(colors.controlTrackOff, colors.primaryDefault, p),
                    RoundedCornerShape(T.TOGGLE_TRACK_RADIUS.dp),
                ),
        )
        Box(
            Modifier
                .figma(
                    FigmaRect(
                        x = lerp(T.TOGGLE_KNOB_OFF_X, T.TOGGLE_KNOB_ON_X, on),
                        y = T.TOGGLE_KNOB_Y,
                        w = T.TOGGLE_KNOB_SIZE,
                        h = T.TOGGLE_KNOB_SIZE,
                    ),
                )
                .morningShadow(MorningShadows.knob, CircleShape)
                .background(colors.controlKnob, CircleShape),
        )
    }
}
