package com.lumian.morningup.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.perform
import com.lumian.morningup.core.designsystem.theme.MissionColors
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

private val GhostPillHeight = 40.dp

/**
 * 피그마 Ghost Pill Button(`1605:20192`, 결정 255). 어두운 미션 쉐이더 위 보조 버튼이에요.
 * 높이 40, 모서리 `radius/full`, 폭은 글에 맞춤(좌우 `space/20`), 테두리와 아이콘 없음.
 * 칠 `text/on-sky` 흰색 14%(누르면 24%), 글 `Body/Medium Strong` 흰색 88%.
 */
@Composable
fun MorningGhostPillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val view = LocalView.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Box(
        modifier = modifier
            .height(GhostPillHeight)
            .background(if (pressed) MissionColors.PillPressed else MissionColors.Pill, CircleShape)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button) {
                view.perform(MorningHaptic.Press)
                onClick()
            }
            .padding(horizontal = MorningDimens.space20),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = MorningTheme.typography.bodyMediumStrong, color = MorningTheme.colors.textOnSky)
    }
}
