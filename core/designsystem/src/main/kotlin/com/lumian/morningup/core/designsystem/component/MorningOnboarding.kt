package com.lumian.morningup.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

/** 피그마 `Onboarding Background`: primary/default 24% → 60% 지점 0%. */
private const val BG_TOP_ALPHA = 0.24f
private const val BG_END_STOP = 0.6f

/** 피그마 온보딩 장의 제목 자리: 상태 바(52) 아래 60(y 112). */
val MorningOnboardingTitleTop = 60.dp

/**
 * 온보딩 공통 틀(피그마 `확정 / 1 온보딩 (O)`, 기준 O4-3, 결정함 D75). 맨 뒤 `Onboarding Background` 그라데이션,
 * 상태 바 아래 [content], 아래 `Bottom CTA`(주 버튼 + 아래 보조 글 버튼). 위쪽 뒤로가기와 단계 표시는 없어요.
 */
@Composable
fun MorningOnboardingPage(
    primaryLabel: String,
    onPrimary: () -> Unit,
    subLabel: String,
    onSub: () -> Unit,
    modifier: Modifier = Modifier,
    primaryEnabled: Boolean = true,
    primaryTag: String = "onboardingPrimary",
    subTag: String = "onboardingSub",
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MorningTheme.colors
    Box(modifier.fillMaxSize().background(colors.backgroundBase)) {
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to colors.primaryDefault.copy(alpha = BG_TOP_ALPHA),
                        BG_END_STOP to colors.primaryDefault.copy(alpha = 0f),
                    ),
                ),
        )
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Column(Modifier.weight(1f).fillMaxWidth(), content = content)
            MorningBottomCta(
                primaryLabel = primaryLabel,
                onPrimary = onPrimary,
                subLabel = subLabel,
                onSub = onSub,
                primaryEnabled = primaryEnabled,
                primaryTag = primaryTag,
                subTag = subTag,
            )
        }
    }
}

/** 온보딩 장 제목: `Headline/Large` 가운데, 좌우 16. */
@Composable
fun MorningOnboardingTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MorningTheme.typography.headlineLarge,
        color = MorningTheme.colors.textPrimary,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = MorningDimens.space16, end = MorningDimens.space16, top = MorningOnboardingTitleTop),
    )
}

/** 피그마 `Bottom CTA`(1483:49522): 위 16, 좌우 16, 아래 8, 사이 8. 주 버튼 Large + `CTA Sub Button`. */
@Composable
fun MorningBottomCta(
    primaryLabel: String,
    onPrimary: () -> Unit,
    subLabel: String,
    onSub: () -> Unit,
    modifier: Modifier = Modifier,
    primaryEnabled: Boolean = true,
    primaryTag: String = "onboardingPrimary",
    subTag: String = "onboardingSub",
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = MorningDimens.space16,
                end = MorningDimens.space16,
                top = MorningDimens.space16,
                bottom = MorningDimens.space8,
            ),
        verticalArrangement = Arrangement.spacedBy(MorningDimens.space8),
    ) {
        MorningButton(
            text = primaryLabel,
            onClick = onPrimary,
            enabled = primaryEnabled,
            modifier = Modifier.testTag(primaryTag),
        )
        MorningCtaSubButton(text = subLabel, onClick = onSub, modifier = Modifier.testTag(subTag))
    }
}

/** 피그마 `CTA Sub Button`(1290:29019): 위 버튼과 같은 폭, 높이 48, `Body/Large`, `text/secondary`. */
@Composable
fun MorningCtaSubButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MorningDimens.sizeButton)
            .clip(RoundedCornerShape(MorningDimens.radiusButton))
            .morningClickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MorningTheme.typography.bodyLarge,
            color = MorningTheme.colors.textSecondary,
        )
    }
}
