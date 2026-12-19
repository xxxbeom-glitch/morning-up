package com.lumian.morningup.ui

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentFilter
import android.graphics.drawable.ColorDrawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LifecycleStartEffect
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.DayPart
import java.time.ZonedDateTime
import kotlinx.coroutines.delay

/**
 * 지금이 앱 화면을 다크로 그릴 밤인지(결정 279). 4:00~17:59는 라이트, 18:00~3:59는 다크예요.
 * 폰의 다크 모드 설정은 보지 않아요.
 */
fun isNightAt(now: ZonedDateTime): Boolean = DayPart.of(now.toLocalTime()) == DayPart.Night

/**
 * 앱 테마가 따르는 밤 여부(결정 279). 켜 둔 채 경계 시각이 되면 바로 바뀌고,
 * 뒤에 있다가 돌아올 때와 폰 시각이나 시간대가 바뀔 때도 다시 봐요.
 */
@Composable
fun rememberNightByClock(now: () -> ZonedDateTime): Boolean {
    val context = LocalContext.current
    var night by remember { mutableStateOf(isNightAt(now())) }
    LaunchedEffect(Unit) {
        while (true) {
            // 경계는 늘 정각이라, 다음 분이 시작될 때마다 보면 늦지 않아요.
            delay(MINUTE_MILLIS - now().toInstant().toEpochMilli().mod(MINUTE_MILLIS))
            night = isNightAt(now())
        }
    }
    LifecycleStartEffect(Unit) {
        night = isNightAt(now())
        onStopOrDispose { }
    }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                night = isNightAt(now())
            }
        }
        val changes = IntentFilter(Intent.ACTION_TIME_CHANGED).apply { addAction(Intent.ACTION_TIMEZONE_CHANGED) }
        ContextCompat.registerReceiver(context, receiver, changes, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { context.unregisterReceiver(receiver) }
    }
    return night
}

/**
 * 앱 화면 테마. 색, 시스템 막대 아이콘, 창 바탕을 [night] 하나로 같이 맞춰요.
 * 창 바탕은 자원(values-night)이 폰 다크 모드를 따라가서 여기서 다시 칠해요.
 */
@Composable
fun AppTheme(night: Boolean, content: @Composable () -> Unit) {
    MorningTheme(darkTheme = night) {
        SystemBarIcons(dark = night)
        WindowBackground()
        content()
    }
}

@Composable
private fun WindowBackground() {
    val view = LocalView.current
    val color = MorningTheme.colors.backgroundBase.toArgb()
    if (view.isInEditMode) return
    LaunchedEffect(view, color) {
        view.context.findActivity()?.window?.setBackgroundDrawable(ColorDrawable(color))
    }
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

private const val MINUTE_MILLIS = 60_000L

/**
 * 밤(다크)에도 라이트로 두는 화면(결정 276, 279): 온보딩, 미션, 울림 미리보기, 라운지, 구독.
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
