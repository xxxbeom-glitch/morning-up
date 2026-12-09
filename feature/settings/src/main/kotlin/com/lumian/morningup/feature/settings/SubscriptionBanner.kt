package com.lumian.morningup.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningFixedColors
import com.lumian.morningup.core.designsystem.theme.MorningTheme

/** 피그마 Crazy Mode Banner(`1415:46799`) 328×80 기준 값. 폭은 화면에 맞춰 늘고, 얼룩은 폭 비율로 그려요. */
private const val BANNER_W = 328f
private const val BANNER_H = 80f
private val BannerHeight = 80.dp
private val PillWidth = 76.dp
private val PillHeight = 32.dp
private const val SUBTITLE_ALPHA = 0.75f

/** 얼룩: 가운데(x, y), 반지름(rx, ry), 색. 피그마 타원에 흐림 24를 준 모양을 방사 그라데이션으로 옮겨요. */
private data class Blob(val cx: Float, val cy: Float, val rx: Float, val ry: Float, val color: Color)

private val Blobs = listOf(
    Blob(269.4f, 37.0f, 152.3f, 71.3f, MorningFixedColors.PlusBlobViolet),
    Blob(23.4f, 100.1f, 140.6f, 65.8f, MorningFixedColors.PlusBlobPink),
    Blob(210.9f, 102.9f, 117.1f, 54.9f, MorningFixedColors.PlusBlobBlue),
)

/** 흐림(표준편차 24)이 타원 밖으로 번지는 만큼 반지름을 늘려요. */
private const val BLUR_SPREAD = 36f

/** 볼륨 빛: 위 흰 30%, 45~55% 투명, 아래 검정 22%. */
private val VolumeLight = Brush.verticalGradient(
    0f to MorningFixedColors.White.copy(alpha = 0.30f),
    0.45f to MorningFixedColors.White.copy(alpha = 0f),
    0.55f to Color.Black.copy(alpha = 0f),
    1f to Color.Black.copy(alpha = 0.22f),
)

/**
 * T1 설정 맨 위 구독 배너(결정 203, 224, 피그마 `1455:34404`). 깊은 밤 그라데이션에 셰이더 얼룩 3개와 볼륨 빛,
 * 왼쪽 두 줄 글, 오른쪽 흰 알약 '시작하기'. 배너 어디를 눌러도 T1-9 구독하기로 가요.
 */
@Composable
internal fun SubscriptionBanner(onStart: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(MorningDimens.radiusTile)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(BannerHeight)
            .clip(shape)
            .drawBehind { drawBannerArt() }
            .morningClickable(haptic = null, role = Role.Button, onClick = onStart)
            .testTag(SUBSCRIPTION_BANNER_TAG),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(BannerHeight)
                .padding(start = MorningDimens.space20, end = MorningDimens.space16),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MorningDimens.space12),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.subscribe_banner_title),
                    style = BannerTextStyle(),
                    color = MorningFixedColors.White,
                )
                Text(
                    text = stringResource(R.string.subscribe_banner_sub),
                    style = BannerTextStyle(),
                    color = MorningFixedColors.White.copy(alpha = SUBTITLE_ALPHA),
                )
            }
            Box(
                modifier = Modifier
                    .size(PillWidth, PillHeight)
                    .background(MorningFixedColors.White, RoundedCornerShape(percent = 50)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.subscribe_banner_start),
                    style = MorningTheme.typography.bodySmallStrong,
                    color = MorningFixedColors.PlusNight,
                )
            }
        }
    }
}

/** 배너 두 줄 글: Pretendard Bold 16, 줄 높이 22(피그마 글 스타일 없음). */
@Composable
private fun BannerTextStyle() = MorningTheme.typography.bodyLarge.copy(
    fontWeight = FontWeight.Bold,
    fontSize = 16.sp,
    lineHeight = 22.sp,
    letterSpacing = 0.sp,
)

private fun DrawScope.drawBannerArt() {
    val w = size.width
    val h = size.height
    // 배경: CSS 193.7도 직선 그라데이션, 14.6%에서 #120E2E, 85.4%에서 #3A2A7A.
    val sx = w / BANNER_W
    val sy = h / BANNER_H
    drawRect(
        Brush.linearGradient(
            0.146f to MorningFixedColors.PlusNight,
            0.854f to MorningFixedColors.PlusButton2,
            start = Offset(182.4f * sx, -35.6f * sy),
            end = Offset(145.6f * sx, 115.6f * sy),
        ),
    )
    Blobs.forEach { blob ->
        val rx = (blob.rx + BLUR_SPREAD) * sx
        val ry = (blob.ry + BLUR_SPREAD) * sy
        val center = Offset(blob.cx * sx, blob.cy * sy)
        // 원으로 그린 뒤 세로만 줄여 타원으로 만들어요.
        scale(scaleX = 1f, scaleY = ry / rx, pivot = center) {
            drawCircle(
                Brush.radialGradient(
                    0f to blob.color,
                    0.45f to blob.color.copy(alpha = 0.85f),
                    1f to blob.color.copy(alpha = 0f),
                    center = center,
                    radius = rx,
                ),
                radius = rx,
                center = center,
            )
        }
    }
    drawRect(VolumeLight)
}

internal const val SUBSCRIPTION_BANNER_TAG = "subscriptionBanner"

/**
 * 구독 화면 켜기 스위치(결정 271, 273). 1차 출시는 모두 무료라 꺼 둬요. 꺼져 있으면 설정 구독 카드가 숨고,
 * 구독하기(T1-9)로 가는 길도 막혀요. 코드는 2차 유료 때 다시 쓰려고 남겨요.
 */
object SubscriptionUi {
    @Volatile
    var enabled: Boolean = false
}
