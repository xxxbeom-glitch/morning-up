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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.CloudSun
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.MapPin
import com.composables.icons.lucide.X
import com.lumian.morningup.core.designsystem.component.MorningButton
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningLightArea
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningFixedColors
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.designsystem.theme.morningShadow

/** 피그마 Sheet Header 닫기 32(아이콘 16). */
private val CloseSize = 32.dp
private val CloseIconSize = MorningDimens.iconSm

/** Motion Slot 칸 기본 높이 200(T2-2, T3-4, P5, P6 같음), 모서리 `radius/card`. */
internal val MotionSlotHeight = 200.dp

/**
 * 움직임 칸이 있는 바텀시트 안 내용(피그마 T3-4 `1414:48439`, P5 `1418:71916` 짜임, 결정 240).
 * 왼쪽 제목(`Title/Large`)과 오른쪽 원형 닫기 X, 그 아래 20에 움직임 칸, 12 아래 설명, 24 아래 버튼 하나.
 * 손잡이와 판은 [com.lumian.morningup.core.designsystem.component.MorningModalSheet]가 그려요.
 */
@Composable
internal fun ColumnScope.MotionSheetBody(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onClose: () -> Unit,
    motion: @Composable () -> Unit,
) {
    val colors = MorningTheme.colors
    Row(
        modifier = Modifier.padding(top = MorningDimens.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MorningTheme.typography.titleLarge,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        val closeLabel = stringResource(R.string.power_sheet_close)
        Box(
            modifier = Modifier
                .padding(start = MorningDimens.space12)
                .size(CloseSize)
                .clip(CircleShape)
                .background(colors.backgroundIconCircle)
                .morningClickable(haptic = null, role = Role.Button, onClick = onClose)
                .semantics { contentDescription = closeLabel },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.X, null, Modifier.size(CloseIconSize), tint = colors.textPrimary)
        }
    }
    // 12-05 FB-06-3: 모든 시트 머리와 첫 항목 사이 12.
    Spacer(Modifier.height(MorningDimens.space12))
    motion()
    Spacer(Modifier.height(MorningDimens.space12))
    Text(text = message, style = MorningTheme.typography.bodyMedium, color = colors.textSecondary)
    Spacer(Modifier.height(MorningDimens.space24))
    // 피그마 footer는 좌우 16이라 내용(24)보다 8씩 넓어요.
    MorningButton(text = confirmLabel, onClick = onConfirm, modifier = Modifier.fillMaxWidth().bleed(FooterBleed))
}

/** 움직임 칸 바탕: 폭 가득, 높이 [MotionSlotHeight], `background/raised`, 모서리 `radius/card`, 넘치면 잘라요. */
@Composable
internal fun MotionSlot(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(MotionSlotHeight)
            .clip(RoundedCornerShape(MorningDimens.radiusCard))
            .background(MorningTheme.colors.backgroundRaised),
        contentAlignment = Alignment.TopCenter,
    ) { content() }
}

/**
 * 피그마 키프레임(바퀴 안 비율 0~1, 값) 그대로 [durationMs] 한 바퀴를 되풀이해요. 구간마다 [MorningMotion]의
 * `ease-in-out`(피그마 Ease In And Out)을 써요. 피그마 css의 `linear` 구간은 [linear]에 그 구간 시작 비율을 넣어요.
 */
@Composable
internal fun InfiniteTransition.figmaLoop(
    label: String,
    durationMs: Int,
    vararg frames: Pair<Float, Float>,
    linear: Set<Float> = emptySet(),
): State<Float> = animateFloat(
    initialValue = frames.first().second,
    targetValue = frames.last().second,
    animationSpec = infiniteRepeatable(
        animation = keyframes {
            durationMillis = durationMs
            frames.forEach { (at, value) ->
                value at (at * durationMs).toInt() using if (at in linear) LinearEasing else MorningMotion.EaseInOut
            }
        },
        repeatMode = RepeatMode.Restart,
    ),
    label = label,
)

// ---------------------------------------------------------------- T3-4 미션 포기 알림 패널 (FB-15, 16 시안 `1855:33766`)

/** 알림 패널 그림 색(피그마 값 그대로, 라이트, 다크 같은 그림 색). */
private val NoticeCard = MorningFixedColors.White
private val NoticeTextStrong = Color(0xFF14202E)
private val NoticeText = Color(0xFF4A5563)

/** 알림 패널 그림자: 피그마 0 4 12 rgba(20,31,51,0.12). */
private val NoticeShadow = Shadow(
    radius = 12.dp,
    color = Color(0xFF141F33),
    alpha = 0.12f,
    offset = DpOffset(0.dp, 4.dp),
)
/** 12-05 FB-15-3(시안 `1867:38906`): 모서리 20 → `radius/16`. */
private val NoticeShape = RoundedCornerShape(MorningDimens.radius16)

/** 한 바퀴 4.6초(TSK-377 타임라인 유지). */
private const val ESCAPE_LOOP_MS = 4600

/** 패널 자리: 피그마 칸 안 왼쪽 16, 다 내려온 위 49(FB-15-2, 3: 칸 200 가운데). 들어오기 전 위 -120(칸 밖). */
private const val NOTICE_TOP = 49f
private const val NOTICE_START = -120f

/**
 * T3-4 움직임(12-05 FB-15, 16): 폰 그림 없이 움직임 칸을 화면으로 보고, '미션 포기' 알림 패널만 위(-120)에서
 * 내려와 칸 가운데(위 49)에 머물렀다 다시 올라가요(4.6초 되풀이, 누름 없음). 글은 N8 최종 문구예요.
 * 폰의 '애니메이션 줄이기'가 켜져 있으면 패널이 다 내려온 장면에 멈춰요.
 */
@Composable
internal fun EscapeBannerMotion() {
    // 결정 276, TSK-512: 다크 화면에서도 이 칸은 라이트(피그마 다크 장의 Light 고정 칸).
    MorningLightArea {
        val still = MorningTheme.reduceMotion
        val t = rememberInfiniteTransition(label = "escapeBanner")
        val lift = NOTICE_START - NOTICE_TOP
        val drop by t.figmaLoop(
            "drop",
            ESCAPE_LOOP_MS,
            0f to lift,
            0.1087f to lift,
            0.25f to 0f,
            0.78261f to 0f,
            0.8913f to lift,
            1f to lift,
            linear = setOf(0f, 0.25f, 0.8913f),
        )
        MotionSlot {
            Box(Modifier.size(312.dp, MotionSlotHeight)) {
                Column(
                    modifier = Modifier
                        .offset(x = MorningDimens.space16, y = NOTICE_TOP.dp)
                        .width(280.dp)
                        .graphicsLayer { translationY = (if (still) 0f else drop) * density }
                        .morningShadow(NoticeShadow, NoticeShape)
                        .background(NoticeCard, NoticeShape)
                        .padding(start = 13.333.dp, end = 13.333.dp, top = 11.667.dp, bottom = 13.333.dp),
                    verticalArrangement = Arrangement.spacedBy(6.667.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ic_power_sheet_app_icon),
                            contentDescription = null,
                            modifier = Modifier.size(16.667.dp).clip(CircleShape),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.power_motion_app_name),
                            style = deviceText(10f, 13.333f, FontWeight.Medium),
                            color = NoticeText,
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.lab_escape_motion_time),
                            style = deviceText(10f, 13.333f, FontWeight.Medium),
                            color = NoticeText,
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.667.dp)) {
                        Text(
                            text = stringResource(R.string.lab_escape_motion_title),
                            style = deviceText(12.5f, 18.333f, FontWeight.SemiBold),
                            color = NoticeTextStrong,
                        )
                        Text(
                            text = stringResource(R.string.lab_escape_motion_body),
                            style = deviceText(11.667f, 16.667f, FontWeight.Normal),
                            color = NoticeText,
                        )
                    }
                }
            }
        }
    }
}

/** 폰 그림 안 작은 글자(피그마 값 그대로, 글꼴은 앱 글꼴). */
@Composable
private fun deviceText(size: Float, lineHeight: Float, weight: FontWeight): TextStyle =
    MorningTheme.typography.bodySmall.copy(fontSize = size.sp, lineHeight = lineHeight.sp, fontWeight = weight)

// ---------------------------------------------------------------- P5 위치 권한 (Motion Slot `1515:15850`)

/** 한 바퀴 3.2초(피그마 타임라인). */
private const val LOCATION_LOOP_MS = 3200

/** 피그마 css의 ease-out, ease-in, 완료 표시가 살짝 넘쳤다 돌아오는 곡선. */
private val FigmaEaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)
private val FigmaEaseIn = CubicBezierEasing(0.42f, 0f, 1f, 1f)
private val PopOvershoot = CubicBezierEasing(0.45f, 1.45f, 0.8f, 1f)

/** 키프레임 하나: 바퀴 안 비율, 값, 여기서 다음 키까지 쓰는 곡선(피그마 css 기본은 linear). */
private fun key(at: Float, value: Float, easing: Easing = LinearEasing) = Triple(at, value, easing)

@Composable
private fun InfiniteTransition.track(label: String, vararg keys: Triple<Float, Float, Easing>): State<Float> =
    animateFloat(
        initialValue = keys.first().second,
        targetValue = keys.last().second,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = LOCATION_LOOP_MS
                keys.forEach { (at, value, easing) -> value at (at * LOCATION_LOOP_MS).toInt() using easing }
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = label,
    )

/**
 * P5 움직임(3.2초 되풀이): 위치 권한 창이 나타나고, 손가락 원이 '앱 사용 중에만 허용'으로 와서 누르고,
 * 창이 작아지며 사라진 뒤 날씨 아이콘과 체크 표시가 튀어나왔다 사라져요. 시간은 피그마 키프레임 그대로예요.
 * '애니메이션 줄이기'가 켜져 있으면 '앱 사용 중에만 허용'이 눌린 창 장면에 멈춰요.
 */
@Composable
internal fun LocationPermissionMotion() {
    // 결정 276, TSK-512: 다크 화면에서도 이 칸은 라이트(피그마 다크 장의 Light 고정 칸).
    MorningLightArea {
        val colors = MorningTheme.colors
        val still = MorningTheme.reduceMotion
        val t = rememberInfiniteTransition(label = "locationPermission")
        val dialogAlpha by t.track(
            "dialogAlpha",
            key(0f, 0f, FigmaEaseOut),
            key(0.07813f, 1f),
            key(0.53125f, 1f, FigmaEaseIn),
            key(0.60938f, 0f),
            key(1f, 0f),
        )
        val dialogScale by t.track(
            "dialogScale",
            key(0f, 1f),
            key(0.53125f, 1f, FigmaEaseIn),
            key(0.60938f, 0.96f),
            key(1f, 0.96f),
        )
        val pressAlpha by t.track("press", key(0f, 0f), key(0.35938f, 0f, FigmaEaseOut), key(0.40625f, 1f), key(1f, 1f))
        val tapAlpha by t.track(
            "tapAlpha",
            key(0f, 0f),
            key(0.23438f, 0f, FigmaEaseOut),
            key(0.28125f, 0.2f),
            key(0.45313f, 0.2f, FigmaEaseOut),
            key(0.53125f, 0f),
            key(1f, 0f),
        )
        val tapScale by t.track(
            "tapScale",
            key(0f, 1f),
            key(0.35938f, 1f, FigmaEaseOut),
            key(0.39063f, 0.8f, FigmaEaseOut),
            key(0.46875f, 1f),
            key(1f, 1f),
        )
        val tapTravel by t.track(
            "tapTravel", key(0f, 1f), key(0.23438f, 1f, FigmaEaseOut), key(0.34375f, 0f), key(1f, 0f),
        )
        val doneAlpha by t.track(
            "doneAlpha",
            key(0f, 0f),
            key(0.60938f, 0f, FigmaEaseOut),
            key(0.6875f, 1f),
            key(0.90625f, 1f, FigmaEaseIn),
            key(1f, 0f),
        )
        val doneScale by t.track(
            "doneScale",
            key(0f, 0.7f),
            key(0.60938f, 0.7f, PopOvershoot),
            key(0.73438f, 1f),
            key(1f, 1f),
        )

        MotionSlot {
            // 피그마 칸 312x200 기준 자리를 그대로 두고 가운데 맞춰요.
            Box(Modifier.size(312.dp, MotionSlotHeight)) {
                // 시스템 위치 권한 창 흉내 248x154(왼쪽 32, 위 23, 모서리 16)
                Box(
                    modifier = Modifier
                        .offset(x = 32.dp, y = 23.dp)
                        .size(248.dp, 154.dp)
                        .graphicsLayer {
                            alpha = if (still) 1f else dialogAlpha
                            val s = if (still) 1f else dialogScale
                            scaleX = s
                            scaleY = s
                        }
                        .background(colors.surfaceCard, RoundedCornerShape(16.dp)),
                ) {
                    Icon(
                        Lucide.MapPin,
                        null,
                        Modifier.offset(x = 114.dp, y = 16.dp).size(20.dp),
                        tint = colors.primaryDefault,
                    )
                    Text(
                        text = stringResource(R.string.weather_motion_ask),
                        style = MorningTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier.offset(x = 16.dp, y = 44.dp).width(216.dp),
                    )
                    Box(
                        Modifier
                            .offset(x = 12.dp, y = 94.dp)
                            .size(224.dp, 26.dp)
                            .graphicsLayer { alpha = if (still) 1f else pressAlpha }
                            .background(colors.primarySubtle, RoundedCornerShape(8.dp)),
                    )
                    Text(
                        text = stringResource(R.string.weather_motion_allow),
                        style = dialogButtonText(FontWeight.SemiBold),
                        color = colors.primaryDefault,
                        modifier = Modifier.offset(x = 12.dp, y = 99.dp).width(224.dp),
                    )
                    Text(
                        text = stringResource(R.string.weather_motion_deny),
                        style = dialogButtonText(FontWeight.Medium),
                        color = colors.textSecondary,
                        modifier = Modifier.offset(x = 12.dp, y = 125.dp).width(224.dp),
                    )
                }
                if (!still) {
                    // 손가락 원 32(옅은 검정 20%): 오른쪽 아래(+20, +36)에서 와서 눌림 0.8배
                    Box(
                        Modifier
                            .offset(x = 140.dp, y = 114.dp)
                            .size(32.dp)
                            .graphicsLayer {
                                alpha = tapAlpha
                                scaleX = tapScale
                                scaleY = tapScale
                                translationX = 20f * tapTravel * density
                                translationY = 36f * tapTravel * density
                            }
                            .background(colors.textPrimary, CircleShape),
                    )
                    // 완료: 날씨 원 64와 오른쪽 위 체크 배지 22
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
                            Icon(Lucide.CloudSun, null, Modifier.size(28.dp), tint = colors.primaryDefault)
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
}

@Composable
private fun dialogButtonText(weight: FontWeight): TextStyle = MorningTheme.typography.bodySmall.copy(
    fontSize = 13.sp,
    lineHeight = 16.sp,
    fontWeight = weight,
    textAlign = TextAlign.Center,
)
