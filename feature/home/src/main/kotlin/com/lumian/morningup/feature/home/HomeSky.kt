package com.lumian.morningup.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.lumian.morningup.core.ui.HomeSkyScene
import java.time.LocalTime

/**
 * 홈 위쪽 하늘(Home Sky 360x420). 그리는 일은 울린 뒤 W1과 같이 쓰려고 `:core:ui`의 [HomeSkyScene]에 있어요(ISS-125).
 * 라이트 화면은 한낮, 다크 화면은 밤 하늘(달, 별)이에요(결정 277). 앱 테마가 시각을 따라 4:00~17:59는 한낮, 18:00~3:59는 밤이에요(결정 279). 날씨는 뺐어요(결정 278).
 */
@Composable
fun HomeSky(time: LocalTime, height: Dp, modifier: Modifier = Modifier) {
    HomeSkyScene(time = time, height = height, modifier = modifier, nightInDark = true)
}
