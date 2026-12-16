package com.lumian.morningup.feature.settings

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
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Lucide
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
