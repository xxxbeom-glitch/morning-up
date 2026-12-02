package com.lumian.morningup.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.ChevronLeft
import com.composables.icons.lucide.Lucide
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

/** 피그마 Top Bar(`113:153`, 화면 장 97곳) 높이 56. 12-02 '피그마가 최종'으로 11-18의 64와 위 8을 되돌림(ISS-100). */
private val TopBarHeight = 56.dp

/** 아이콘 버튼(48) 안에서 아이콘(24)이 화면 왼쪽 16에 오도록 버튼을 4 들여요. */
private val BackButtonInset = MorningDimens.space4

/** 피그마 Top Bar(Type: Back, Title Only). 높이 56, 상태 표시줄 바로 아래, 제목은 가운데 `Title/Medium`. [backIcon]은 T1-9처럼 X로 바꿀 때 써요. */
@Composable
fun MorningTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    backContentDescription: String = "",
    backIcon: ImageVector = Lucide.ChevronLeft,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(TopBarHeight),
    ) {
        if (onBack != null) {
            MorningIconButton(
                icon = backIcon,
                contentDescription = backContentDescription,
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = BackButtonInset),
            )
        }
        Text(
            text = title,
            style = MorningTheme.typography.titleMedium,
            color = MorningTheme.colors.textPrimary,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = MorningDimens.space48)
                .semantics { heading() },
        )
    }
}
