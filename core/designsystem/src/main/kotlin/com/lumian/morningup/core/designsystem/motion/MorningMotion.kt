package com.lumian.morningup.core.designsystem.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/** 스프링 하나의 값. `dampingRatio`는 감쇠(1이면 튕김 없음), `stiffness`는 강도(클수록 빠름). */
data class SpringToken(val dampingRatio: Float, val stiffness: Float)

/**
 * 움직임 토큰(dev-plan '모션과 인터랙션'). Material 3 Expressive 스프링 체계를 따라요.
 * - spatial: 위치, 크기, 모양이 바뀌는 움직임. 살짝 튕길 수 있어요.
 * - effects: 색, 투명도처럼 튕기면 안 되는 움직임.
 */
object MorningMotion {
    val SpatialFast = SpringToken(dampingRatio = 0.6f, stiffness = 1400f)
    val SpatialDefault = SpringToken(dampingRatio = 0.8f, stiffness = 700f)
    val SpatialSlow = SpringToken(dampingRatio = 0.85f, stiffness = 300f)
    val EffectsFast = SpringToken(dampingRatio = 1f, stiffness = 1600f)
    val EffectsDefault = SpringToken(dampingRatio = 1f, stiffness = 700f)

    /** '애니메이션 줄이기'일 때 위치, 크기 움직임 대신 쓰는 짧은 페이드 길이. */
    const val REDUCED_MOTION_MILLIS = 150

    /** 누를 때 줄어드는 배율. */
    const val PRESS_SCALE = 0.96f

    // 누르는 컨트롤 움직임(결정 241, TSK-435). 값은 11-29 확정 견본 `docs/exports/tsk-327-motion/index.html`
    // (결정함 D61, D70) 그대로예요. 견본의 스프링은 질량 1 기준 강도와 감쇠라 감쇠비 = 감쇠 / (2 × √강도)로 옮겼어요.

    /** 놓을 때 튕기며 제자리(강도 300, 감쇠 18). 스위치 손잡이, 컨트롤 눌림이 돌아올 때. */
    val ControlBouncy = SpringToken(dampingRatio = 0.52f, stiffness = 300f)

    /** 튕김 적게 미끄러짐(강도 400, 감쇠 30). 라디오 고른 표시가 새 줄로 옮겨 갈 때. */
    val ControlGlide = SpringToken(dampingRatio = 0.75f, stiffness = 400f)

    /** 빠르게 튀어 커짐(강도 2000, 감쇠 50). 체크박스 칠. */
    val ControlSnap = SpringToken(dampingRatio = 0.56f, stiffness = 2000f)

    /** 견본의 cubic-bezier(.2, 0, 0, 1). */
    val ControlEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** 피그마 'Ease In And Out'(cubic-bezier(.42, 0, .58, 1)). Motion Slot 되풀이 움직임(TSK-437)에 써요. */
    val EaseInOut: Easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

    /** 피그마 'Ease Out'(cubic-bezier(0, 0, .58, 1)). 들어올 때. */
    val EaseOut: Easing = CubicBezierEasing(0f, 0f, 0.58f, 1f)

    /** 피그마 'Ease In'(cubic-bezier(.42, 0, 1, 1)). 나갈 때. */
    val EaseIn: Easing = CubicBezierEasing(0.42f, 0f, 1f, 1f)

    // 탭 칩 고른 칸 알약(결정 241 견본 A안 '늘었다 줄며 이동', ISS-137). 가는 쪽 끝이 먼저 뻗고 뒤쪽 끝이 늦게
    // 따라붙어요. 뒤쪽 끝 스프링은 견본 강도 400, 감쇠 30이라 [ControlGlide]와 같아요.

    /** 앞 끝 이징, 견본의 cubic-bezier(.2, .8, .2, 1). */
    val TabLeadEasing: Easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

    /** 앞 끝이 옮겨 가는 시간. */
    const val TAB_LEAD_MILLIS = 220

    /** 뒤 끝이 늦게 출발하는 시간. */
    const val TAB_TRAIL_DELAY_MILLIS = 60

    /** 글자색이 바뀌는 시간([ControlEasing]). */
    const val TAB_LABEL_MILLIS = 200

    /** 컨트롤이 눌리며 줄어드는 시간(라디오, 체크박스). */
    const val CONTROL_PRESS_MILLIS = 100

    /** 스위치: 누르면 손잡이가 24 → 31로 늘어나는 비율과 시간(ease-out), 바탕 칠 시간. */
    const val SWITCH_STRETCH = 31f / 24f
    const val SWITCH_PRESS_MILLIS = 120
    const val SWITCH_FILL_MILLIS = 170

    /**
     * 라디오: 눌림 배율, 옮겨 가는 동안 세로로 늘고 가로로 주는 배율과 시간. 견본(세로 1.4, 가로 0.86)보다 약하게
     * 세로 1.15, 가로 0.95로 해요(12-02 사용자 지적 '영역 밖으로 튀어나감', TSK-435).
     */
    const val RADIO_PRESS_SCALE = 0.82f
    const val RADIO_STRETCH_Y = 1.15f
    const val RADIO_STRETCH_X = 0.95f
    const val RADIO_STRETCH_MILLIS = 420

    /** 체크박스: 움찔 배율, 체크를 한 획으로 그리는 시간과 늦춤, 끌 때 시간. */
    const val CHECK_PRESS_SCALE = 0.84f
    const val CHECK_DRAW_MILLIS = 220
    const val CHECK_DRAW_DELAY_MILLIS = 90
    const val CHECK_OFF_MILLIS = 120

    /** 위치, 크기 움직임. '애니메이션 줄이기'면 튕김 없이 150ms로 바로 가요. */
    fun <T> spatial(token: SpringToken, reduceMotion: Boolean): FiniteAnimationSpec<T> =
        if (reduceMotion) tween(REDUCED_MOTION_MILLIS) else spring(token.dampingRatio, token.stiffness)

    /** 색, 투명도 움직임. '애니메이션 줄이기'여도 그대로 둬요(튕김이 없어서). */
    fun <T> effects(token: SpringToken): FiniteAnimationSpec<T> = spring(token.dampingRatio, token.stiffness)
}
