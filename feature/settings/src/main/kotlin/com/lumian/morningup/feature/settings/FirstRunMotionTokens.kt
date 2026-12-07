package com.lumian.morningup.feature.settings

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.graphics.Color

/** 피그마 좌표 칸(dp). 부모 안 (x, y)에 w x h. */
internal data class FigmaRect(val x: Float, val y: Float, val w: Float, val h: Float)

/**
 * 첫 실행 권한 그림(O4-1a, O2-2, O2-3, O2-4)의 피그마 값. 모두 피그마 dp 그대로예요.
 * 출처: 피그마 `MazZLYfaQndMh9AxlRcz2v` 확정 `1 온보딩`(O4-1a `1479:12491`, O2-2 `1479:12540`, O2-3 `1479:12554`,
 * O2-4 `1479:12567`)과 부품 `Motion Waves 4`, `Motion Fullscreen`, `Motion Battery Dialog`, `Motion Overlay Toggle`,
 * `Motion Notification Dialog`. 옛 온보딩(dd77886 전)의 움직임 값을 그대로 되살렸어요.
 */
internal object FirstRunMotionTokens {
    // 그림 칸: 328x280. 움직임 부품은 328x360이고 칸보다 40 위에서 시작해요.
    const val SLOT_WIDTH = 328f
    const val SLOT_HEIGHT = 280f
    val Motion = FigmaRect(0f, -40f, 328f, 360f)

    // 피그마 이징. Ease out, Ease in and out, Gentle 스프링(질량 1, 강성 100, 감쇠 15).
    val EaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)
    val EaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
    const val GENTLE_STIFFNESS = 100f
    const val GENTLE_DAMPING_RATIO = 0.75f

    // ---- Motion Waves 4: 원 4개. 가운데 (164, 180). 숨은 원은 80% 크기, 진하기 0.
    const val WAVE_CENTER_X = 164f
    const val WAVE_CENTER_Y = 180f
    val WaveSizes = listOf(200f, 280f, 360f, 440f)
    val WaveAlphas = listOf(0.2f, 0.12f, 0.07f, 0.035f)
    const val WAVE_HIDDEN_SCALE = 0.8f
    const val WAVE_START_WAIT = 100L
    const val WAVE_GROW = 450
    const val WAVE_GAP = 10L
    const val WAVE_HOLD = 300L
    const val WAVE_FADE = 600

    // ---- Motion Fullscreen: O2-2에서는 75%(246x270)로 칸의 (41, 5)에 놓여요.
    val FullscreenPlace = FigmaRect(41f, 5f, 246f, 270f)
    const val FULLSCREEN_SCALE = 0.75f
    val Phone = FigmaRect(76f, 20f, 176f, 320f)
    const val PHONE_RADIUS = 32f
    val PhoneBezel = FigmaRect(3f, 3f, 170f, 314f)
    const val PHONE_BEZEL_RADIUS = 29f
    val PhoneScreen = FigmaRect(9f, 9f, 158f, 302f)
    const val PHONE_SCREEN_RADIUS = 23f
    val PhoneIsland = FigmaRect(63f, 16f, 50f, 15f)
    val PhonePower = FigmaRect(174f, 78f, 5f, 46f)
    val PhoneVolUp = FigmaRect(-3f, 92f, 5f, 30f)
    val PhoneVolDown = FigmaRect(-3f, 130f, 5f, 30f)
    const val PHONE_BUTTON_RADIUS = 2f

    // 화면 안(화면 기준 좌표).
    val PhoneLock = FigmaRect(72f, 48f, 14f, 14f)
    val PhoneClock = FigmaRect(0f, 68f, 158f, 43f)
    const val PHONE_CLOCK_SIZE = 36f
    const val ALARM_FROM_Y = 48f
    val AlarmDate = FigmaRect(0f, 80f, 158f, 12f)
    const val ALARM_DATE_SIZE = 10f
    val AlarmTime = FigmaRect(0f, 96f, 158f, 48f)
    const val ALARM_TIME_SIZE = 40f

    // D0 알약 버튼(208x60)을 폰 화면 비율(약 0.44)로 줄였어요(ISS-082).
    // ISS-222: 피그마 O2-2 `I1517:20538;632:6969` 글 가운데 (118.5+24)×4/3 = 190에 맞춰요.
    val AlarmButton = FigmaRect(33f, 177f, 92f, 26f)
    const val ALARM_BUTTON_TEXT_SIZE = 11f
    const val PHONE_SHAKE_PX = 3f
    const val PHONE_SHAKE_COUNT = 9
    const val FULL_LOCK_HOLD = 1_200L
    const val FULL_ALARM_WAIT = 350L
    const val FULL_ALARM_RISE = 150
    const val FULL_SHAKE_WAIT = 250L
    const val FULL_SHAKE_STEP = 40
    const val FULL_SHAKE_GAP = 10L
    const val FULL_SHAKE_PAUSE = 450L
    const val FULL_END_HOLD = 1_200L
    const val FULL_DISSOLVE = 400

    // 피그마에 원색으로 칠한 폰 부품(`art/device/*`, `art/system/*`).
    val PhoneBezelColor = Color(0xFFC6CBD4)
    val PhoneButtonColor = Color(0xFFB4BAC6)
    val PhoneScreenColor = Color(0xFF09090B)
    val PhoneIslandColor = Color(0xFF000000)

    /** 폰 속 알람 화면 바탕 `art/system/F2555A` → `art/system/B3242A`(위에서 아래, `I1517:20538;632:6966`, ISS-134). */
    val PhoneAlarmTop = Color(0xFFF2555A)
    val PhoneAlarmBottom = Color(0xFFB3242A)

    // ---- 등장(O2-3, O2-4, O4-1a 같음): 0.2초 쉬고 GENTLE 0.6초로 16 아래에서 떠오르며 나타나요.
    const val ENTER_WAIT = 200L
    const val ENTER_RISE = 600L
    const val ENTER_FROM = 16f

    // ---- Motion Battery Dialog(O2-3). 부품(328x360) 기준 좌표예요.
    // 반복: 0.6초 → '허용' 누름 EASE_OUT 0.15초 → 0.1초 → 닫힘(12 아래, 투명) GENTLE 0.5초 → 0.8초 → 다시 뜸 GENTLE 0.5초.
    const val DIALOG_X = 24f
    const val DIALOG_Y = 91f

    /** 닫힌 자리: 등장 거리(16)의 0.75배 = 12 아래. */
    const val DIALOG_CLOSED_RATIO = 0.75f
    const val DIALOG_WIDTH = 280f
    const val DIALOG_HEIGHT = 180f
    const val DIALOG_RADIUS = 20f

    // 창 안(창 기준 좌표).
    val DialogTitle = FigmaRect(20f, 24f, 240f, 24f)
    const val DIALOG_TITLE_SIZE = 16f

    /** ISS-215: 피그마 O2-3 대화상자 제목 줄 높이 24. */
    const val DIALOG_TITLE_LINE = 24f
    val DialogBody = FigmaRect(20f, 54f, 240f, 54f)
    const val DIALOG_BODY_SIZE = 13f
    const val DIALOG_BODY_LINE = 18f
    val DialogDeny = FigmaRect(0f, 133f, 139.5f, 47f)
    val DialogAllow = FigmaRect(140.5f, 133f, 139.5f, 47f)
    const val DIALOG_BUTTON_SIZE = 14f

    /** ISS-215: 피그마 O2-3 대화상자 버튼 줄 높이 20. */
    const val DIALOG_BUTTON_LINE = 20f
    val DialogDividerH = FigmaRect(0f, 132f, 280f, 1f)
    val DialogDividerV = FigmaRect(139.5f, 133f, 1f, 47f)
    const val DIALOG_TAP_CENTER_X = 210.3f
    const val DIALOG_TAP_CENTER_Y = 156.5f
    const val DIALOG_START_WAIT = 600L
    const val DIALOG_PRESS = 150
    const val DIALOG_PRESS_HOLD = 100L
    const val DIALOG_CLOSE = 500L
    const val DIALOG_CLOSED_HOLD = 800L
    const val DIALOG_REOPEN = 500L

    // 누름 원(같음): 36에서 44로 커지며 사라져요. 진하기 18%(text/primary).
    const val TAP_FROM = 36f
    const val TAP_TO = 44f
    const val TAP_ALPHA = 0.18f

    // ---- Motion Notification Dialog(O4-1a): 움직임 칸 328x180. 창 222.857x120.857(0.857배)이 칸의 (52.14, 43.71)에 놓여요
    // (바깥 인스턴스 281x134가 (23, 30), 그 안 창이 (29.14, 13.71)).
    const val NOTIF_SLOT_WIDTH = 328f
    const val NOTIF_SLOT_HEIGHT = 180f
    const val NOTIF_SCALE = 0.857f
    val NotifWindow = FigmaRect(52.14f, 43.71f, 222.857f, 120.857f)
    const val NOTIF_RADIUS = 17.14f

    // 창 안(창 기준 좌표).
    val NotifTitle = FigmaRect(0f, 18.86f, 222.857f, 41.142f)
    const val NOTIF_TITLE_SIZE = 13.714f
    const val NOTIF_TITLE_LINE = 20.571f
    val NotifDividerH = FigmaRect(0f, 78.86f, 222.857f, 0.857f)
    val NotifDividerV = FigmaRect(111.43f, 79.71f, 0.857f, 41.143f)
    val NotifDeny = FigmaRect(0f, 79.71f, 111.43f, 41.143f)
    val NotifAllow = FigmaRect(112.29f, 79.71f, 110.57f, 41.143f)
    const val NOTIF_BUTTON_SIZE = 12f

    /** ISS-215: 피그마 deny, allow label 높이 18. */
    const val NOTIF_BUTTON_LINE = 18f
    const val NOTIF_TAP_CENTER_X = 168f
    const val NOTIF_TAP_CENTER_Y = 100.29f
    const val NOTIF_SHADOW_Y = 5.14f
    const val NOTIF_SHADOW_BLUR = 20.57f
    const val NOTIF_SHADOW_ALPHA = 0.14f
    val NotifShadowColor = Color(0xFF14202E)

    // ---- Motion Overlay Toggle(O2-4): 앱 이름 카드 280x80 + 스위치. 부품(328x360) 기준 좌표예요.
    // 반복: 0.6초 → 누름 EASE_OUT 0.15초 → 0.1초 → 켜짐 GENTLE 0.5초 → 1.6초 → 처음 장면으로 DISSOLVE 0.4초.
    val ToggleCard = FigmaRect(24f, 140f, 280f, 80f)
    const val TOGGLE_CARD_RADIUS = 20f
    val ToggleIcon = FigmaRect(40f, 162f, 36f, 36f)
    val ToggleLabel = FigmaRect(88f, 161f, 150f, 20f)
    const val TOGGLE_LABEL_SIZE = 14f

    /** ISS-216: 피그마 '이르나' 글 높이 20(서브 글은 [TOGGLE_SUB_H] 18). */
    const val TOGGLE_LABEL_LINE = 20f
    const val TOGGLE_SUB_X = 88f
    const val TOGGLE_SUB_W = 150f
    const val TOGGLE_SUB_H = 18f
    const val TOGGLE_SUB_OFF_Y = 182f
    const val TOGGLE_SUB_ON_Y = 186f
    const val TOGGLE_SUB_SHIFT = 4f
    const val TOGGLE_SUB_SIZE = 13f
    val ToggleTrack = FigmaRect(248f, 168f, 40f, 24f)
    const val TOGGLE_TRACK_RADIUS = 12f
    const val TOGGLE_KNOB_Y = 171f
    const val TOGGLE_KNOB_OFF_X = 251f
    const val TOGGLE_KNOB_ON_X = 267f
    const val TOGGLE_KNOB_SIZE = 18f
    const val TOGGLE_TAP_CENTER_X = 268f
    const val TOGGLE_TAP_CENTER_Y = 180f
    const val TOGGLE_START_WAIT = 600L
    const val TOGGLE_PRESS = 150
    const val TOGGLE_PRESS_HOLD = 100L
    const val TOGGLE_SWITCH = 500L
    const val TOGGLE_END_HOLD = 1_600L
    const val TOGGLE_DISSOLVE = 400
}
