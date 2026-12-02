package com.lumian.morningup.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.theme.MorningTheme

/** 움직임 줄이기를 켠 폰의 스플래시 시간(다 끝난 모습만 보여 줘요). */
private const val SPLASH_REDUCED_MILLIS = 1_200L

/** 앱을 새로 켤 때(콜드 스타트) 스플래시 시간. 움직임 줄이기 판과 같은 길이예요(TSK-434, 사용자 결정 12-02). */
const val COLD_START_SPLASH_MILLIS = SPLASH_REDUCED_MILLIS

/** 스플래시를 보여 주는 시간. 움직임이 1560ms에 끝나고 240ms 머문 뒤 넘어가요(결정함 D77). 움직임 줄이기면 짧게요. */
@Composable
fun splashMillis(): Long = if (MorningTheme.reduceMotion) {
    SPLASH_REDUCED_MILLIS
} else {
    SplashMotion.NEXT_MILLIS.toLong()
}

/**
 * O1 스플래시(결정 131, 결정함 D77, TSK-359). 어두운 남색 바탕에 바늘 넷과 번개가 움직여요([SplashMotionLogo]).
 * 라이트, 다크 모두 같은 색이에요. 끝나면 첫 알람 만들기(O4-1)로 가요(결정 191).
 * 손글씨 글자(결정 170)는 결정함 D67 보류라 넣지 않아요. [SplashHandwriting]은 그대로 남겨 둬요.
 * [still]이면 움직임 없이 다 끝난 로고만 보여요(앱을 새로 켤 때의 짧은 스플래시, TSK-434).
 */
@Composable
fun OnboardingSplash(modifier: Modifier = Modifier, still: Boolean = false) {
    val name = stringResource(R.string.onboarding_splash_desc)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SplashMotion.Background),
        contentAlignment = Alignment.Center,
    ) {
        SplashMotionLogo(
            Modifier
                .size(SplashSceneSize)
                .semantics { contentDescription = name },
            still = still,
        )
    }
}

/** 움직임 칸. 피그마 장면 480 × 0.375(ISS-108). 빛 번짐과 흔들림은 칸 밖으로 그려요. */
private val SplashSceneSize = 180.dp
