package com.lumian.morningup.feature.ring

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.lumian.morningup.core.designsystem.component.MorningIconButton
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.DayPart
import java.time.LocalTime

/**
 * 좀비모드 시트 '미리보기'(TSK-463 10번, 12-05 사용자 '일단 자리만 만들어놔').
 * 캐치미 미리보기([TrickPreviewScreen])와 같은 배경과 닫기(오른쪽 위 X, 뒤로)만 있는 빈 틀이에요.
 * TSK-464 결정 뒤 내용 채우기: 좀비모드에서 무엇을 보여 줄지 정해지면 여기에 넣어요.
 */
@Composable
fun ZombiePreviewScreen(onClose: () -> Unit, modifier: Modifier = Modifier) {
    val dayPart = remember { DayPart.themeAt(LocalTime.now()) }
    BackHandler(onBack = onClose)
    MorningTheme(darkTheme = dayPart == DayPart.Night, reduceMotion = MorningTheme.reduceMotion) {
        Box(modifier.fillMaxSize()) {
            ChosenBackground(Alarm.BACKGROUND_PLAIN, dayPart, Modifier) { }
            // 캐치미 미리보기 위 줄과 같은 자리의 닫기(누르는 칸 48).
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .systemBarsPadding()
                    .padding(end = MorningDimens.space12, top = MorningDimens.space12),
                horizontalArrangement = Arrangement.End,
            ) {
                MorningIconButton(
                    icon = Lucide.X,
                    contentDescription = stringResource(R.string.ring_preview_close),
                    onClick = onClose,
                )
            }
        }
    }
}
