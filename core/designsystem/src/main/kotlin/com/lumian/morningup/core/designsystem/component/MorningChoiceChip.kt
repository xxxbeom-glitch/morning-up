package com.lumian.morningup.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

private val ChoiceChipHeight = 36.dp

/**
 * 피그마 Choice Chip(S6 볼륨 시트, 다시 울림 시트). 높이 36, 모서리 `radius/chip` 10(피그마 `469:761`, 12였던 것을 맞춤), 테두리 없이 칠로만 고름을 보여요.
 * 고름: `primary/subtle` + `Body/Small Strong` `primary/text`. 안 고름: `background/raised` + `Body/Small` `text/tertiary`,
 * 투명도 1. 안 여백 좌우 `space/12`(ISS-128). 너비는 글에 맞추고, 쓰는 쪽이 넓힐 수 있어요
 * (줄 너비에 꽉 차게 나누면 `Modifier.weight(1f)`).
 */
@Composable
fun MorningChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MorningTheme.colors
    val fill by animateColorAsState(
        targetValue = if (selected) colors.primarySubtle else colors.backgroundRaised,
        animationSpec = MorningMotion.effects(MorningMotion.EffectsFast),
        label = "choiceChipFill",
    )
    Box(
        modifier = modifier
            .height(ChoiceChipHeight)
            .semantics { this.selected = selected }
            .morningClickable(haptic = MorningHaptic.Tick, role = Role.RadioButton, onClick = onClick)
            .background(fill, RoundedCornerShape(MorningDimens.radiusChip))
            .padding(horizontal = MorningDimens.space12),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = if (selected) MorningTheme.typography.bodySmallStrong else MorningTheme.typography.bodySmall,
            color = if (selected) colors.primaryText else colors.textTertiary,
        )
    }
}

/**
 * 시트 머리(피그마 Sheet Header `137:696`): 제목 `Title/Large` `text/primary`, 사이 4, 설명 `Body/Small` `text/secondary`.
 * 띄운 시트 안이면 오른쪽에 닫기 X(32 원, `background/icon-circle` 칠, x 16 `text/primary`, 제목과 사이 12)를 둬요.
 * 화면 장 52곳 모두 X가 있어 12-02 '피그마가 최종'으로 11-27 '제목만'을 되돌렸어요(ISS-100).
 */
@Composable
fun MorningSheetHeader(title: String, description: String? = null, modifier: Modifier = Modifier) {
    val onClose = LocalSheetDismiss.current
    Row(
        // ISS-201: 피그마 Sheet Header(76)는 손잡이 아래 바로 제목 줄(제목 y 34)이고, 닫기 원 아래 12까지가 머리예요.
        modifier = modifier.padding(bottom = MorningDimens.space12),
        horizontalArrangement = Arrangement.spacedBy(MorningDimens.space12),
    ) {
        Column(
            modifier = Modifier.weight(1f).padding(top = SheetTitleNudge),
        ) {
            // 피그마 Sheet Header(`137:696`) 제목 `Title/Large` 20/28(ISS-086).
            Text(text = title, style = MorningTheme.typography.titleLarge, color = MorningTheme.colors.textPrimary)
            if (description != null) {
                Spacer(Modifier.height(MorningDimens.space4))
                Text(
                    text = description,
                    style = MorningTheme.typography.bodySmall,
                    color = MorningTheme.colors.textSecondary,
                )
            }
        }
        if (onClose != null) {
            Box(
                modifier = Modifier
                    .size(SheetCloseSize)
                    .background(MorningTheme.colors.backgroundIconCircle, CircleShape)
                    .morningClickable(haptic = null, role = Role.Button, onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Lucide.X,
                    contentDescription = stringResource(android.R.string.cancel),
                    tint = MorningTheme.colors.textPrimary,
                    modifier = Modifier.size(MorningDimens.iconSm),
                )
            }
        }
    }
}

/** 피그마 Sheet Header 닫기 원 32. 제목(줄 28)은 원 가운데에 맞춰 2 내려요(제목 y 34, 원 y 32). */
private val SheetCloseSize = 32.dp
private val SheetTitleNudge = MorningDimens.space2
