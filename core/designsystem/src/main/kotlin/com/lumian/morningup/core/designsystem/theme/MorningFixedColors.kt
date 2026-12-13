package com.lumian.morningup.core.designsystem.theme

import androidx.compose.ui.graphics.Color

/** 모드와 상관없는 고정 색(design-system '예외'). 화면 코드에 원색을 직접 쓰지 않고 여기 것을 써요. */
object MorningFixedColors {
    /** 피그마 `fixed/white`. 고정 색 그림, 받침 위 흰 아이콘과 글(두 모드 같음, ISS-111). */
    val White = Color(0xFFFFFFFF)

    /** 시트, 다이얼로그 뒤 막: #14202E 55%(TSK-369, ISS-102). */
    val Scrim = Color(0x8C14202E)

    /** W1 해제 완료 뒤 딤: 아침 검정 45%. */
    val WakeDimMorning = Color(0x73000000)

    /** W1 해제 완료 뒤 딤: 밤 검정 60%. */
    val WakeDimNight = Color(0x99000000)

    /**
     * 미션 칸 삭제 배지(`remove-badge/fill`): #0B0F16 85%. 라이트, 다크 모두 같은 진한 원에 흰 X예요.
     * 전에는 `text/body`라 다크에서 연한 회색 원에 흰 X가 되어 안 보였어요(11-19 사용자 지적 6).
     */
    val RemoveBadgeFill = Color(0xD90B0F16)

    /** 미션 칸 삭제 배지 둘레(`remove-badge/ring`): 흰색 90%, 1.5. 진한 그림 위에서도 원 모양이 보이게 해요. */
    val RemoveBadgeRing = Color(0xE6FFFFFF)

    /**
     * 빨간 버튼(Danger) 글자(`danger/on`): 라이트, 다크 모두 흰색. 전에는 `text/inverse`라 다크에서 진한 #0B0F16 글자였어요
     * (11-19 사용자 지적 4). 라이트는 원래 흰색이라 그대로예요.
     */
    val DangerOn = Color(0xFFFFFFFF)

    /** 피그마 `status/error-fill`: 경고 칠 원(icon/circle-alert-filled). 라이트, 다크 같은 값 #D2353A(TSK-512). */
    val DangerFill = Color(0xFFD2353A)

    /** D0 미루기 알약 칠(`button/snooze-bg` #191B1E 10%, 피그마 `1578:12707`). */
    val SnoozeBg = Color(0x1A191B1E)

    /** 밤 D0 미루기 알약 칠(`button/snooze-bg-night` #F2F5FA 20%, 피그마 `1578:12710`). */
    val SnoozeBgNight = Color(0x33F2F5FA)

    /** Plus(구독) 기능 색(`fixed/plus-violet`, `plus-indigo`, `plus-red`). Crazy Mode 카드 테두리와 PLUS+ 라벨에 써요. */
    val PlusViolet = Color(0xFFD15EFF)
    val PlusIndigo = Color(0xFF584FD9)
    val PlusRed = Color(0xFFE33D3D)

    /** 구독 배너와 T1-9 구독하기 색(`art/plus/120e2e`, `fixed/plus-button-1~4`, `art/plus/5e47c1`, `art/plus/d3eaf9`). */
    val PlusNight = Color(0xFF120E2E)
    val PlusButton1 = Color(0xFF6B52DB)
    val PlusButton2 = Color(0xFF3A2A7A)
    val PlusButton3 = Color(0xFF0B6CF0)
    val PlusButton4 = Color(0xFF78C2F5)
    val PlusBadge = Color(0xFF5E47C1)
    val PlusHeroSky = Color(0xFFD3EAF9)

    /** 구독 배너 셰이더 얼룩 세 개(피그마 `1415:46787~46789`). */
    val PlusBlobViolet = Color(0xFF7A5CFF)
    val PlusBlobPink = Color(0xFFE07AC8)
    val PlusBlobBlue = Color(0xFF2B4FA8)
}
