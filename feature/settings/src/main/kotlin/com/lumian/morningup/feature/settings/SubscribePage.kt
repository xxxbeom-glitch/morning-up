package com.lumian.morningup.feature.settings

import android.graphics.Matrix
import android.graphics.SweepGradient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Info
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.lumian.morningup.core.designsystem.component.MorningTopBar
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningFixedColors
import com.lumian.morningup.core.designsystem.theme.MorningTheme

private val HeroHeight = 380.dp
private val PlanBorder = 1.5.dp

/** 피그마 T1-9 `1455:34014`: '14일 무료 체험' 배지(높이 30)가 월 구독 카드 위로 15 걸쳐요(배지 y -15). 카드는 간격 40 바로 아래예요. */
private val BadgeOverlap = 15.dp
private val CtaButtonHeight = 56.dp
private val CtaNoteIcon = 14.dp
private val InfoIcon = MorningDimens.iconSm
private val BulletDot = 4.dp

/** 아래 고정 칸 그림자(피그마 `1455:34084`: 위로 4, 흐림 16, `#1A1F26` 6%, 효과 스타일 밖 값). */
private val CtaShadow = Shadow(
    radius = 16.dp,
    color = Color(0xFF1A1F26),
    alpha = 0.06f,
    offset = DpOffset(0.dp, (-4).dp),
)

/**
 * 월 구독 카드 테두리(피그마 `1455:34033` 각도 그라데이션, ISS-133). 오른쪽(3시)에서 시계 방향으로
 * plus-button-2 0, -3 0.33, -4 0.60, -1 0.82, -2 1. 피그마처럼 카드 가로세로 비율로 눌린 각도예요.
 */
private val PlanBorderBrush: Brush = object : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        val shader = SweepGradient(
            0f,
            0f,
            intArrayOf(
                MorningFixedColors.PlusButton2.toArgb(),
                MorningFixedColors.PlusButton3.toArgb(),
                MorningFixedColors.PlusButton4.toArgb(),
                MorningFixedColors.PlusButton1.toArgb(),
                MorningFixedColors.PlusButton2.toArgb(),
            ),
            floatArrayOf(0f, 0.33f, 0.6f, 0.82f, 1f),
        )
        shader.setLocalMatrix(
            Matrix().apply {
                setScale(size.width, size.height)
                postTranslate(size.width / 2f, size.height / 2f)
            },
        )
        return shader
    }
}

/** 피그마 T1-9 `1455:34014` bottom/cta 높이 118. 아래 고정 칸 높이(위 14, 안내 18, 사이 10, 버튼 56, 아래 20). 스크롤 끝 여백으로도 써요. */
private val CtaAreaHeight = 118.dp

/** 아래 칸 각도형 그라데이션 순서(피그마 `1455:34084`, 90도에서 시작). */
private val CtaSweep = arrayOf(
    0f to MorningFixedColors.PlusButton2,
    0.33f to MorningFixedColors.PlusButton3,
    0.60f to MorningFixedColors.PlusButton4,
    0.82f to MorningFixedColors.PlusButton1,
    1f to MorningFixedColors.PlusButton2,
)

/**
 * T1-9 구독하기(피그마 `1455:34014`, 결정 203). 화면만 만들고 결제는 아직 하지 않아요(11-30 사용자 지시).
 * '14일 무료 체험 시작하기'는 지금은 아무것도 하지 않아요. 결제를 붙일 때 [onStartTrial]을 이어요.
 */
@Composable
fun SubscribePage(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onStartTrial: () -> Unit = {},
    onTerms: (() -> Unit)? = null,
    onPrivacy: (() -> Unit)? = null,
) {
    val colors = MorningTheme.colors
    Box(
        modifier
            .fillMaxSize()
            .background(colors.backgroundBase),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(HeroHeight)
                .background(Brush.verticalGradient(listOf(MorningFixedColors.PlusHeroSky, colors.backgroundBase))),
        )
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            MorningTopBar(
                title = stringResource(R.string.subscribe_title),
                onBack = onClose,
                backContentDescription = stringResource(R.string.subscribe_close),
                backIcon = Lucide.X,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = MorningDimens.layoutScreenMargin)
                    .padding(top = MorningDimens.space20),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.subscribe_hero),
                    style = MorningTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 36.sp,
                        letterSpacing = (-0.52).sp,
                    ),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(MorningDimens.space40))
                MonthlyPlan()
                Spacer(Modifier.height(MorningDimens.space12))
                YearlyPlan()
                Spacer(Modifier.height(MorningDimens.space16))
                Text(
                    text = stringResource(R.string.subscribe_free_note),
                    // ISS-225: 피그마 '무료 안내'(`1455:34053`)는 세 줄 60, 줄 높이 20.
                    style = MorningTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(MorningDimens.space24))
                RefundInfo(onTerms = onTerms, onPrivacy = onPrivacy)
                Spacer(Modifier.navigationBarsPadding().height(CtaAreaHeight + MorningDimens.space24))
            }
        }
        CtaArea(onStartTrial, Modifier.align(Alignment.BottomCenter))
    }
}

/** 월 구독 카드(고름). 흰 카드, 각도 그라데이션 테두리 1.5, 위로 걸친 '14일 무료 체험' 배지. */
@Composable
private fun MonthlyPlan() {
    val colors = MorningTheme.colors
    val shape = RoundedCornerShape(MorningDimens.radiusCard)
    Box(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceCard, shape)
                .border(PlanBorder, PlanBorderBrush, shape)
                .padding(
                    start = MorningDimens.space20,
                    end = MorningDimens.space20,
                    // ISS-225: 피그마 T1-9 `1455:34033` 가격 묶음 위 27.5, 아래 21.5(카드 115). 28 + 22로 반올림하고,
                    // 아래 안내 칸 안쪽 위 15(앱 14)와 합쳐 '환불 및 이용 안내'가 피그마 550에 와요.
                    top = MorningDimens.space28,
                    bottom = MorningDimens.space20 + MorningDimens.space2,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MorningDimens.space12),
        ) {
            Text(
                text = stringResource(R.string.subscribe_monthly),
                style = MorningTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                ),
                color = colors.textSecondary,
                modifier = Modifier.weight(1f),
            )
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(MorningDimens.space2),
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(MorningDimens.space6),
                ) {
                    Text(
                        text = stringResource(R.string.subscribe_first_month),
                        style = MorningTheme.typography.titleMedium.copy(lineHeight = 22.sp, letterSpacing = 0.sp),
                        color = colors.textBody,
                        // ISS-225: 피그마 '첫 달'은 가격 줄(44) 바닥에서 4 위(y 18, 높이 22).
                        modifier = Modifier.padding(bottom = MorningDimens.space4),
                    )
                    Text(
                        text = stringResource(R.string.subscribe_first_price),
                        style = MorningTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp,
                            lineHeight = 44.sp,
                            letterSpacing = (-0.72).sp,
                        ),
                        color = colors.textPrimary,
                    )
                }
                Text(
                    text = stringResource(R.string.subscribe_next_price),
                    style = MorningTheme.typography.bodyMedium,
                    color = colors.textTertiary,
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-20).dp, y = -BadgeOverlap)
                .background(MorningFixedColors.PlusBadge, RoundedCornerShape(percent = 50))
                .padding(horizontal = MorningDimens.space14, vertical = MorningDimens.space6),
        ) {
            Text(
                text = stringResource(R.string.subscribe_trial_badge),
                style = MorningTheme.typography.bodySmallStrong.copy(fontWeight = FontWeight.Bold),
                color = MorningFixedColors.White,
            )
        }
    }
}

/** 연 구독 카드(준비 중). background/raised 칠, 흰 알약 '준비 중입니다'. */
@Composable
private fun YearlyPlan() {
    val colors = MorningTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.backgroundRaised, RoundedCornerShape(MorningDimens.radiusCard))
            .padding(horizontal = MorningDimens.space20, vertical = MorningDimens.space18),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.subscribe_yearly),
            style = MorningTheme.typography.titleMedium,
            color = colors.textTertiary,
            modifier = Modifier.weight(1f),
        )
        Box(
            Modifier
                .background(colors.surfaceCard, RoundedCornerShape(percent = 50))
                .padding(horizontal = MorningDimens.space10, vertical = MorningDimens.space4),
        ) {
            Text(
                text = stringResource(R.string.subscribe_coming_soon),
                style = MorningTheme.typography.captionStrong,
                color = colors.textTertiary,
            )
        }
    }
}

/** 환불 및 이용 안내 상자. 점 목록 다섯 줄, 아래 약관 글자 링크(주소가 있을 때만). */
@Composable
private fun RefundInfo(onTerms: (() -> Unit)?, onPrivacy: (() -> Unit)?) {
    val colors = MorningTheme.colors
    val shape = RoundedCornerShape(MorningDimens.radiusTile)
    val itemStyle = MorningTheme.typography.captionMedium.copy(lineHeight = 18.sp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.backgroundRaised, shape)
            .border(1.dp, colors.borderDefault, shape)
            .padding(horizontal = MorningDimens.space16, vertical = MorningDimens.space14),
        verticalArrangement = Arrangement.spacedBy(MorningDimens.space8),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MorningDimens.space6),
        ) {
            Icon(Lucide.Info, null, Modifier.size(InfoIcon), tint = colors.textTertiary)
            Text(
                text = stringResource(R.string.subscribe_refund_title),
                style = MorningTheme.typography.captionStrong.copy(lineHeight = 18.sp, letterSpacing = (-0.12).sp),
                color = colors.textSecondary,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(MorningDimens.space4)) {
            listOf(
                R.string.subscribe_refund_1,
                R.string.subscribe_refund_2,
                R.string.subscribe_refund_3,
                R.string.subscribe_refund_4,
                R.string.subscribe_refund_5,
            ).forEach { res ->
                Row(horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8)) {
                    Box(
                        Modifier
                            .padding(top = MorningDimens.space7)
                            .size(BulletDot)
                            .background(colors.textTertiary, CircleShape),
                    )
                    Text(
                        stringResource(res),
                        style = itemStyle,
                        color = colors.textTertiary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        if (onTerms != null || onPrivacy != null) {
            Row(
                modifier = Modifier.padding(top = MorningDimens.space4),
                horizontalArrangement = Arrangement.spacedBy(MorningDimens.space16),
            ) {
                val linkStyle = MorningTheme.typography.captionStrong.copy(
                    fontSize = 11.sp,
                    textDecoration = TextDecoration.Underline,
                )
                onTerms?.let {
                    Text(
                        stringResource(R.string.settings_terms),
                        style = linkStyle,
                        color = colors.textSecondary,
                        modifier = Modifier.morningClickable(haptic = null, role = Role.Button, onClick = it),
                    )
                }
                onPrivacy?.let {
                    Text(
                        stringResource(R.string.settings_privacy),
                        style = linkStyle,
                        color = colors.textSecondary,
                        modifier = Modifier.morningClickable(haptic = null, role = Role.Button, onClick = it),
                    )
                }
            }
        }
    }
}

/** 아래 고정 칸: 각도형 그라데이션 바탕, 체크와 안내 한 줄, 흰 버튼 '14일 무료 체험 시작하기'. */
@Composable
private fun CtaArea(onStart: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .dropShadow(RectangleShape, CtaShadow)
            .drawBehind {
                // 각도형 그라데이션은 3시 방향(피그마 'from 90deg')에서 시계 방향으로 돌아요.
                drawRect(Brush.sweepGradient(*CtaSweep, center = Offset(size.width / 2f, size.height / 2f)))
            }
            .navigationBarsPadding()
            .padding(
                start = MorningDimens.space16,
                end = MorningDimens.space16,
                top = MorningDimens.space14,
                bottom = MorningDimens.space20,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MorningDimens.space10),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MorningDimens.space4),
        ) {
            Icon(Lucide.Check, null, Modifier.size(CtaNoteIcon), tint = MorningFixedColors.White)
            Text(
                text = stringResource(R.string.subscribe_cta_note),
                style = MorningTheme.typography.bodySmallStrong,
                color = MorningFixedColors.White,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(CtaButtonHeight)
                .background(MorningFixedColors.White, RoundedCornerShape(MorningDimens.radiusButton))
                .morningClickable(role = Role.Button, onClick = onStart)
                .testTag(SUBSCRIBE_CTA_TAG),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.subscribe_cta),
                style = MorningTheme.typography.titleMedium,
                color = MorningFixedColors.PlusButton2,
            )
        }
    }
}

internal const val SUBSCRIBE_CTA_TAG = "subscribeCta"
