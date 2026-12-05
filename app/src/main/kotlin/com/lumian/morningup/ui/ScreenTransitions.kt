package com.lumian.morningup.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.feature.edit.EditRoute
import com.lumian.morningup.feature.mission.play.MissionPreviewRoute

/*
 * 화면 전환 규칙(12-05 FB-29-2, 시안 1857:35077, 35105, 35194, 결정 문서 decide-1205 113번째 줄).
 * ① 탭 바꾸기(알람, 설정): 옆으로 폭의 1/5 밀리며 흐려졌다 나타남, 0.22초.
 * ② 한 단계 더 들어가기(설정의 '>' 항목 등): 오른쪽에서 들어오고 뒤로 가면 오른쪽으로 나감, 0.3초.
 * ③ 따로 하는 일(알람 만들기와 편집, 구독하기, 미션 미리 해보기): 아래에서 올라오고 닫으면 아래로, 열기 0.35초 닫기 0.25초.
 *    아래 화면은 그대로 있어요.
 * ④ 시트와 팝업은 그대로예요. 울림 화면은 다른 액티비티라 여기와 상관없어요.
 * '애니메이션 줄이기'면 모두 0.15초 흐려지기만 해요.
 */

private const val TAB_MILLIS = 220
private const val PAGE_MILLIS = 300
private const val MODAL_OPEN_MILLIS = 350
private const val MODAL_CLOSE_MILLIS = 250

/** 탭 바꿀 때 밀리는 거리(폭의 1/5). */
private const val TAB_SHIFT = 5

/** 한 단계 들어갈 때 아래 화면이 비켜나는 비율(폭의 1/4). */
private const val PARALLAX = 4

private fun reducedIn(): EnterTransition = fadeIn(tween(MorningMotion.REDUCED_MOTION_MILLIS))

private fun reducedOut(): ExitTransition = fadeOut(tween(MorningMotion.REDUCED_MOTION_MILLIS))

/** ③에 드는 화면인지. */
internal fun NavBackStackEntry.isModalTask(): Boolean {
    val d = destination
    return d.hasRoute(EditRoute::class) ||
        d.hasRoute(SubscribeRoute::class) ||
        d.hasRoute(MissionPreviewRoute::class) ||
        d.hasRoute(ZombiePreviewDestination::class) ||
        d.hasRoute(TrickPreviewDestination::class)
}

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.screenEnter(reduceMotion: Boolean): EnterTransition =
    when {
        reduceMotion -> reducedIn()
        targetState.isModalTask() ->
            slideInVertically(tween(MODAL_OPEN_MILLIS, easing = MorningMotion.ControlEasing)) { it }
        else -> slideInHorizontally(tween(PAGE_MILLIS, easing = MorningMotion.ControlEasing)) { it } +
            fadeIn(tween(PAGE_MILLIS))
    }

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.screenExit(reduceMotion: Boolean): ExitTransition =
    when {
        reduceMotion -> reducedOut()
        // 따로 하는 일이 올라오는 동안 아래 화면은 그대로 둬요.
        targetState.isModalTask() -> ExitTransition.KeepUntilTransitionsFinished
        else -> slideOutHorizontally(tween(PAGE_MILLIS, easing = MorningMotion.ControlEasing)) { -it / PARALLAX } +
            fadeOut(tween(PAGE_MILLIS))
    }

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.screenPopEnter(reduceMotion: Boolean): EnterTransition =
    when {
        reduceMotion -> reducedIn()
        initialState.isModalTask() -> EnterTransition.None
        else -> slideInHorizontally(tween(PAGE_MILLIS, easing = MorningMotion.ControlEasing)) { -it / PARALLAX } +
            fadeIn(tween(PAGE_MILLIS))
    }

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.screenPopExit(reduceMotion: Boolean): ExitTransition =
    when {
        reduceMotion -> reducedOut()
        initialState.isModalTask() ->
            slideOutVertically(tween(MODAL_CLOSE_MILLIS, easing = MorningMotion.EaseIn)) { it }
        else -> slideOutHorizontally(tween(PAGE_MILLIS, easing = MorningMotion.ControlEasing)) { it } +
            fadeOut(tween(PAGE_MILLIS))
    }

/** ① 탭 바꾸기. [forward]면 오른쪽 탭으로 가는 것이라 새 탭이 오른쪽에서 조금 밀려 들어와요. */
internal fun tabTransform(forward: Boolean, reduceMotion: Boolean): ContentTransform {
    if (reduceMotion) return reducedIn() togetherWith reducedOut()
    val sign = if (forward) 1 else -1
    val spec = tween<Float>(TAB_MILLIS, easing = MorningMotion.ControlEasing)
    val enter = slideInHorizontally(tween(TAB_MILLIS, easing = MorningMotion.ControlEasing)) { sign * it / TAB_SHIFT } +
        fadeIn(spec)
    val exit = slideOutHorizontally(tween(TAB_MILLIS, easing = MorningMotion.ControlEasing)) { -sign * it / TAB_SHIFT } +
        fadeOut(spec)
    return enter togetherWith exit
}
