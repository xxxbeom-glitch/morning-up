package com.lumian.morningup.ui

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.feature.settings.OnboardingSplash
import com.lumian.morningup.feature.settings.splashMillis
import kotlinx.coroutines.delay

/**
 * 앱을 새로 켤 때 짧은 스플래시를 보일지(TSK-434, 사용자 결정 12-02).
 * 런처(아이콘, 최근 앱)로 새로 열린 화면만 보여요. 화면 회전이나 다시 그리기([restored]), 첫 실행 온보딩(O1이 따로 있음),
 * 알림에서 편집으로 바로 열기와 울림 화면에서 홈으로 오기(런처 intent가 아님)는 보이지 않아요.
 */
internal fun shouldShowColdStartSplash(
    restored: Boolean,
    showOnboarding: Boolean,
    action: String?,
    categories: Set<String>?,
    opensEditor: Boolean,
): Boolean = !restored &&
    !showOnboarding &&
    !opensEditor &&
    action == Intent.ACTION_MAIN &&
    categories?.contains(Intent.CATEGORY_LAUNCHER) == true

/**
 * 콜드 스타트 스플래시. 첫 실행 O1과 똑같이 바늘 십자, 45도 회전, 바깥으로 이동, 번개, 흔들림과 진동을 보여 주고
 * O1과 같은 시간([splashMillis], 1.8초) 뒤 짧게 사라져 홈이 보여요(TSK-504, 사용자 결정 12-09 "둘 다 넣어").
 * 움직임 줄이기를 켠 폰은 O1처럼 다 끝난 로고만 1.2초 보이고 울리지 않아요. 보이는 동안 뒤의 홈은 그대로 준비돼요.
 */
@Composable
internal fun ColdStartSplash(show: Boolean) {
    var visible by rememberSaveable { mutableStateOf(show) }
    val millis = splashMillis()
    LaunchedEffect(Unit) {
        if (visible) {
            delay(millis)
            visible = false
        }
    }
    AnimatedVisibility(
        visible = visible,
        enter = EnterTransition.None,
        exit = fadeOut(tween(MorningMotion.REDUCED_MOTION_MILLIS)),
    ) {
        OnboardingSplash()
    }
}
