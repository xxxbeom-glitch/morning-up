package com.lumian.morningup.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningShadows
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.designsystem.theme.morningShadow

/**
 * 카드형 설정 묶음(알람 편집, 설정 메인). 피그마 S 계열 카드(`1542:12440`, `141:1827`): 흰 카드, 안 여백 위 24 좌우 24 아래 16,
 * 줄 사이 0. 머리(Card Header)는 제목 `Title/Medium`, [subtitle]이 있으면 아래 4 띄운 `Body/Small` `text/secondary`,
 * 머리 아래 8이에요. 줄 높이(Setting Row 54, 44)가 간격을 채워요(ISS-094, ISS-132).
 * [itemSpacing]을 주면 머리 아래 여백 없이 그 간격으로 띄워요(반복 카드 `1542:12345` 사이 12).
 * [shadow]가 false면 그림자 없이 그려요(알람음 카드 `1854:33309`, FB-09).
 */
@Composable
fun MorningSettingsCard(
    title: String?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    itemSpacing: Dp = 0.dp,
    shadow: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(MorningDimens.radiusCard)
    // 카드 안 라디오들의 고른 표시 하나(결정 241, TSK-435). 라디오가 없으면 아무것도 그리지 않아요.
    val radios = rememberRadioIndicatorState()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (shadow) Modifier.morningShadow(MorningShadows.card, shape) else Modifier)
            .background(MorningTheme.colors.surfaceCard, shape)
            .radioIndicator(
                state = radios,
                ring = MorningTheme.colors.primaryDefault,
                dot = MorningTheme.colors.primaryDefault,
                size = RadioSize,
                dotSize = RadioDot,
                stroke = RadioStroke,
            )
            // 제목 없는 카드는 위아래 16, 양옆 24예요(피그마 T1 카드, 줄 높이 44가 위아래 여백을 채워요).
            // 제목 있는 카드는 위 24, 좌우 24, 아래 16이에요(피그마 S 계열 카드 `141:1827`, ISS-132).
            .padding(
                start = MorningDimens.layoutCardPadding,
                end = MorningDimens.layoutCardPadding,
                top = if (title == null) MorningDimens.space16 else MorningDimens.layoutCardPadding,
                bottom = MorningDimens.space16,
            ),
        verticalArrangement = Arrangement.spacedBy(itemSpacing),
    ) {
        // 제목이 없는 카드(설정 T1, 결정 101)는 내용만 둬요.
        if (title != null) {
            Column(
                modifier = Modifier.padding(bottom = if (itemSpacing == 0.dp) MorningDimens.space8 else 0.dp),
                verticalArrangement = Arrangement.spacedBy(MorningDimens.space4),
            ) {
                Text(
                    text = title,
                    style = MorningTheme.typography.titleMedium,
                    color = MorningTheme.colors.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MorningTheme.typography.bodySmall,
                        color = MorningTheme.colors.textSecondary,
                    )
                }
            }
        }
        CompositionLocalProvider(
            LocalRadioIndicator provides radios,
            LocalRowBleed provides MorningDimens.layoutCardPadding,
        ) { content() }
    }
}
