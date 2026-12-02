package com.lumian.morningup.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.lumian.morningup.core.model.WeatherKind
import com.lumian.morningup.core.ui.HomeSkyScene
import com.lumian.morningup.core.ui.HomeWeatherFrontLayer
import java.time.LocalTime

/**
 * 홈 위쪽 하늘(Home Sky 360x420). 그리는 일은 울린 뒤 W1과 같이 쓰려고 `:core:ui`의 [HomeSkyScene]에 있어요(ISS-125).
 */
@Composable
fun HomeSky(time: LocalTime, height: Dp, modifier: Modifier = Modifier, weather: WeatherKind? = null) {
    HomeSkyScene(time = time, height = height, modifier = modifier, weather = weather)
}

/** 카드 앞으로 떨어지는 굵은 비, 큰 눈송이(피그마 `Home Weather Front`). 하단 메뉴 바로 아래 층에 둬요. */
@Composable
fun HomeWeatherFront(time: LocalTime, weather: WeatherKind?, modifier: Modifier = Modifier) {
    HomeWeatherFrontLayer(time = time, weather = weather, modifier = modifier)
}
