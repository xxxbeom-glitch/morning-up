package com.lumian.morningup.core.designsystem.theme

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

val LocalMorningColors = staticCompositionLocalOf { lightMorningColors() }
val LocalMorningTypography = staticCompositionLocalOf { MorningTypography() }

/** 기기 '애니메이션 줄이기'(애니메이터 길이 배율 0)가 켜져 있으면 true. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/**
 * 앱 전체 테마. 다크 여부는 부르는 쪽이 꼭 정해요: 앱 화면은 시각을 따르고(결정 279) 폰 다크 모드는 보지 않아요.
 * 폰 설정이 새어 들어오지 않게 [darkTheme]에는 기본값을 두지 않아요.
 * 화면 코드는 `MorningTheme.colors`, `MorningTheme.typography`, `MorningDimens`만 써요.
 */
@Composable
fun MorningTheme(
    darkTheme: Boolean,
    reduceMotion: Boolean = rememberSystemReduceMotion(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) darkMorningColors() else lightMorningColors()
    val typography = remember { MorningTypography() }
    CompositionLocalProvider(
        LocalMorningColors provides colors,
        LocalMorningTypography provides typography,
        LocalReduceMotion provides reduceMotion,
    ) {
        CappedFontScale(content)
    }
}

object MorningTheme {
    val colors: MorningColors
        @Composable @ReadOnlyComposable
        get() = LocalMorningColors.current

    val typography: MorningTypography
        @Composable @ReadOnlyComposable
        get() = LocalMorningTypography.current

    val reduceMotion: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalReduceMotion.current
}

@Composable
private fun rememberSystemReduceMotion(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember(resolver) {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

/**
 * 다크 화면 안에서도 라이트로 그리는 칸(결정 276): 애니메이션 자리, 실제 캡처 'shot', 미션 예제 칸.
 * 피그마 다크 장은 이 칸에 Color 모음 Light 모드를 걸어 둬요(TSK-512).
 */
@Composable
fun MorningLightArea(content: @Composable () -> Unit) {
    MorningTheme(darkTheme = false, reduceMotion = MorningTheme.reduceMotion, content = content)
}
