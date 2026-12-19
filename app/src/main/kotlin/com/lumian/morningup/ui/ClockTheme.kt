package com.lumian.morningup.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.DayPart
import java.time.ZonedDateTime
import kotlinx.coroutines.delay

/**
 * 앱 테마는 폰 다크 모드 설정이 아니라 지금 시각을 따라요(11-18 사용자 지시, 11-16 '아침은 라이트, 밤은 다크').
 * 아침(4시~18시 전)은 라이트, 밤(18시~4시 전)은 다크예요. 울림 화면과 같은 [DayPart] 기준이에요.
 * 앱을 켜 둔 채 경계 시각을 넘으면 30초 안에 바뀌어요.
 * 12-05부터는 [DayPart.FOLLOW_CLOCK]이 꺼져 있어 늘 라이트예요(TSK-463).
 */
@Composable
fun rememberNightByClock(now: () -> ZonedDateTime): Boolean {
    fun isNight() = DayPart.themeAt(now().toLocalTime()) == DayPart.Night
    var night by remember { mutableStateOf(isNight()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(CHECK_MILLIS)
            night = isNight()
        }
    }
    return night
}

/** 상태 표시줄, 내비게이션 줄 아이콘 색을 화면 테마에 맞춰요(다크면 흰 아이콘). */
@Composable
fun SystemBarIcons(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = view.context.findActivity()?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private const val CHECK_MILLIS = 30_000L

/**
 * 다크 모드에서도 라이트로 두는 화면(결정 276): 온보딩, 미션, 울림 미리보기, 라운지, 구독.
 * 안쪽만 라이트 색으로 그리고, 상태 표시줄 아이콘도 어둡게 했다가 화면을 떠나면 바깥 모드로 돌려놔요.
 */
@Composable
fun LightOnly(content: @Composable () -> Unit) {
    val outerDark = MorningTheme.colors.isDark
    val view = LocalView.current
    // 바깥 SystemBarIcons의 SideEffect가 DisposableEffect보다 늦게 돌아 덮어쓰니, 같은 SideEffect로 그 뒤에 다시 맞춰요(ISS-239).
    SideEffect { setBarIcons(view, dark = false) }
    DisposableEffect(outerDark) {
        setBarIcons(view, dark = false)
        onDispose { setBarIcons(view, dark = outerDark) }
    }
    MorningTheme(darkTheme = false, reduceMotion = MorningTheme.reduceMotion, content = content)
}

private fun setBarIcons(view: android.view.View, dark: Boolean) {
    if (view.isInEditMode) return
    val window = view.context.findActivity()?.window ?: return
    WindowCompat.getInsetsController(window, view).apply {
        isAppearanceLightStatusBars = !dark
        isAppearanceLightNavigationBars = !dark
    }
}
