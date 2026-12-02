# QA 9 2차 재대조: 간격 변수, 아이콘 세트 (ISS-110, ISS-112)

기준: 앱 HEAD e408d395 읽기 사본, 피그마 `MazZLYfaQndMh9AxlRcz2v` (12-02 읽기만)

| 구역 | 본 수 | 같음 | 다름 |
|---|---|---|---|
| 1. space 변수 (피그마 Dimension 23 + layout 별칭 2) | 25 | 25 | 0 |
| 2. 앱 화면 코드에 숫자로 남은 간격 | 26곳 | 0 | 26 (토큰 안 씀 17, 피그마에 없는 값 9) |
| 3. 아이콘 (Lucide 30종 + 직접 그린 채움 3 + drawable 아이콘 12) | 45 | 43 | 2 |
| 3-특수값 (M4 폰, M4 진동, O4-3 멈춤, Z2 재생/멈춤) | 4 | 4 | 0 |
| 합계 | 100 | 72 | 28 |

## 1. space 변수 (ISS-110)

피그마 `Dimension` 모음의 space/* 23개와 layout 별칭 2개를 `MorningTokens.kt`(195~223줄), `MorningDimens.kt`(12~50줄), `figma-tokens.json`(85~89줄)과 하나씩 맞췄어요. 이름과 값이 모두 같아요. 피그마에만 있거나 앱에만 있는 space 변수는 없어요.

| 항목 | 피그마 값(변수) | 앱 값(파일:줄) | 판정 |
|---|---|---|---|
| space/2, 4, 6, 8, 12, 16, 20, 24, 28, 32, 40, 48 | 같은 숫자 | MorningTokens.kt:195~207, MorningDimens.kt:12~27, json:85~88 | 같음 |
| space/4-9 | 4.9 (4.900000095) | MorningTokens.kt:208 4.9f, MorningDimens.kt:30 `space4Point9`, json:88 | 같음 |
| space/5, 7, 10, 14, 18, 25, 26, 36, 60, 120 | 같은 숫자 | MorningTokens.kt:209~218, MorningDimens.kt:31~40, json:88~89 | 같음 |
| layout/card-gap | space/12 별칭 (12) | MorningTokens.kt:222 12f | 같음 |
| layout/card-padding | space/24 별칭 (24) | MorningTokens.kt:223 24f | 같음 |

## 2. 앱 화면 코드에 숫자로 남은 간격 (ISS-110)

`feature/*/src/main`, `core/*/src/main`, `app/src/main`에서 padding, Spacer 높이/너비, spacedBy, PaddingValues에 들어간 n.dp(바로 쓴 숫자, 또는 같은 파일의 `val 이름 = n.dp` 상수)를 찾았어요. 0.dp는 뺐어요. spacedBy에 숫자로 남은 곳은 없어요.

| 항목 | 피그마 값(변수) | 앱 값(파일:줄) | 판정 |
|---|---|---|---|
| Z1 목록 좌우, 위 여백 | space/24 | feature/sleep/.../SleepScreen.kt:131 `PaddingValues(start = 24.dp, end = 24.dp, top = 24.dp` | 토큰 안 씀 (3곳) |
| Z1 목록 아래 여백 | 없음 | SleepScreen.kt:131 `bottom = 140.dp` | 피그마에 없는 값 |
| Z1 묶음 제목 위 | space/40 | SleepScreen.kt:232 `40.dp` | 토큰 안 씀 |
| Z1 묶음 제목 아래 | space/16 | SleepScreen.kt:232 `bottom = 16.dp` | 토큰 안 씀 |
| O4-1 카드 안쪽 여백 | space/16, space/12 | feature/edit/.../FirstRunAlarm.kt:258 `CardPadding = PaddingValues(16.dp, 12.dp)` (188, 220줄에서 씀) | 토큰 안 씀 (2곳) |
| 드럼롤 쌍점 줄 아래 | space/6 | feature/edit/.../EditScreen.kt:82 `ColonLift = 6.dp` (536줄). 주석은 "변수 없는 값"이지만 이제 space/6이 있음 | 토큰 안 씀 |
| 미션 예제 흐르는 칸 위 | space/6 | feature/edit/.../MissionExample.kt:407 `FlowTop = 6.dp` (427줄 Spacer) | 토큰 안 씀 |
| 미션 예제 흔드는 폰 장면 위 | space/32 | MissionExample.kt:496 `ShakeSceneTop = 32.dp` (536줄) | 토큰 안 씀 |
| W1 깼어요 카드 위 여백 | space/36 | feature/ring/.../RingScreens.kt:69 `WakeCardTop = 36.dp` (349줄 Spacer) | 토큰 안 씀 |
| 권한 안내 접는 카드 아래 | space/8 | feature/settings/.../PermissionGuide.kt:63 `CardBottomRest = 8.dp` (153줄 Spacer) | 토큰 안 씀 |
| 홈 메뉴 그림자 자리 | space/24 | feature/home/.../HomeScreen.kt:638 `MenuShadowRoom = 24.dp` (602줄). 그림자 잘림 막는 자리라 디자인 간격은 아님 | 토큰 안 씀 (참고) |
| 시트 머리 제목 내림 | space/2 | core/designsystem/.../MorningChoiceChip.kt:119 `SheetTitleNudge = 2.dp` (85줄) | 토큰 안 씀 |
| 온보딩 제목 위 | space/60 | core/designsystem/.../MorningOnboarding.kt:33 `MorningOnboardingTitleTop = 60.dp` (93줄, FirstRunPermissions.kt:260) | 토큰 안 씀 |
| 팝업 화면 좌우 여백 | space/24 | core/designsystem/.../MorningDimens.kt:57 `dialogScreenMargin = 24.dp` (MorningDialog.kt:144, RingScreens.kt:342). `dimen("space/24")`가 아니라 숫자 | 토큰 안 씀 |
| O4-1 드럼롤 위 | 없음 | FirstRunAlarm.kt:256 `TimeTopGap = 98.dp` (154줄) | 피그마에 없는 값 |
| 미션 예제 흔들기 횟수 위 | 없음 | MissionExample.kt:513 `ShakeCountTop = 184.dp` (573줄) | 피그마에 없는 값 |
| 권한 시트 토스트 아래 | 없음 | feature/settings/.../PermissionStepSheet.kt:80 `ToastAboveButton = 72.dp` (182줄) | 피그마에 없는 값 |
| 권한 시트 2단계 토스트 아래 | 없음 | PermissionStepSheet.kt:83 `ToastAboveDoneButton = 124.dp` (182줄) | 피그마에 없는 값 |
| 구독 요금 칸 배지 겹침 | 없음 | feature/settings/.../SubscribePage.kt:61 `BadgeOverlap = 16.5.dp` (190줄) | 피그마에 없는 값 |
| 구독 아래 고정 칸 자리 | 없음 | SubscribePage.kt:104 `CtaAreaHeight = 118.dp` (178줄 Spacer, + space24) | 피그마에 없는 값 |
| Z2 숨 고리 위 | 없음 | feature/sleep/.../SleepPlayerScreen.kt:83 `BreathTop = 168.dp` (148줄 Spacer) | 피그마에 없는 값 |
| 홈 알림 배너 있을 때 목록 아래 | 없음 | core/designsystem/.../MorningBottomNav.kt:136 `MorningBottomNavAlertRise = 34.dp` (HomeScreen.kt:241) | 피그마에 없는 값 |

참고: '피그마에 없는 값' 9곳은 대부분 화면 위치(장면 안 y 자리, 겹침, 고정 칸 높이)라 간격 변수로 묶을 대상인지는 디자인 판단이 필요해요.

## 3. 아이콘 세트 (ISS-112)

피그마 `디자인 시스템` 페이지의 icon/* 부품은 64개예요. 그중 `icon/power`가 두 개(`1344:7166`, `402:11217`)라 이름으로는 63종이에요.

앱이 쓰는 Lucide 30종은 AlarmClock, AlarmClockMinus, AlarmClockOff, BellRing, Check, ChevronDown, ChevronLeft, ChevronRight, CloudSun, Copy, Delete, EllipsisVertical, ExternalLink, ImagePlus, Info, Lock, MapPin, Minus, Moon, Pause, Play, Plus, Settings, Shield, Smartphone, Timer, Trash2, Vibrate, Volume2, X예요. 피그마 세트에서는 Trash2가 `icon/trash`(선 5개, trash-2 모양), Volume2가 `icon/volume`(선 3개), Delete가 `icon/delete`(설명: "Lucide delete (지우기 키)")예요. 직접 그린 채움 3개는 triangleAlertFilled, `fillOnly()`, sleep `filled()`예요. drawable 아이콘 12개는 ic_alarm_clock, ic_moon, ic_banner_alert_*, ic_permission_* 8개예요. 그림(splash_*, mission_thumb_*, plus_label_text, ic_power_sheet_app_icon)은 아이콘이 아니라서 뺐어요.

| 항목 | 피그마 값(노드/변수) | 앱 값(파일:줄) | 판정 |
|---|---|---|---|
| Lucide 28종 (Shield, Play 빼고) | 세트에 같은 이름 있음 | 각 import (feature/*, core/*) | 같음 |
| 전원 종료 방지 줄 아이콘 | 세트에는 `icon/shield-filled`(402:11209)만 있고 선 모양 icon/shield 없음. 그 부품의 인스턴스도 보관 페이지 `1511:14750` 하나뿐 | feature/settings/.../PermissionPage.kt:145 `RowIcon.Line(Lucide.Shield)` 선 모양 | 다름 (세트 밖) |
| O4-3 주크박스 재생 | `icon/play` 137:494는 채움(칠 1 + 선 2) | feature/edit/.../FirstRunJukebox.kt:296 `Lucide.Play` 선만 있음 (채움 아님). 피그마 O4-3에는 재생 상태 인스턴스가 없어요 | 다름 (모양) |
| O4-3 주크박스 멈춤 | `icon/pause-filled` 1789:46096, 인스턴스 1789:46100: 14, 칠만 있고 선 없음 | FirstRunJukebox.kt:331 14.dp, 334 `Lucide.Pause.fillOnly()` (LucideStyle.kt: 칠만, 선 없음) | 같음 |
| M4 흔들기 폰 그림 | `icon/smartphone` 인스턴스 1789:46043: 160, 선 8 | feature/mission/.../ShakeShakeContent.kt:75 160.dp, :78 선 1.2 (24 칸 기준이라 160에서 8) | 같음 |
| M4 진동 그림 | `icon/vibrate` 인스턴스 1787:36188: 48, 선 3 | ShakeShakeContent.kt:63 48.dp, :66 선 1.5 (48에서 3) | 같음 |
| Z2 재생/멈춤 | `icon/pause` 인스턴스 225:4274: 36, 칠 + 선 3 | SleepPlayerScreen.kt:71 36.dp, :263~264 `filled()` (칠 + Lucide 선 2라 36에서 3) | 같음 |
| 설정 경고 삼각형 | `icon/triangle-alert-filled` 350:1018 | SettingsScreen.kt:366 `triangleAlertFilled` | 같음 |
| 권한 줄 채움 아이콘 8개 | T2-A, H2-11: bell-filled, square-badge-filled, layers-filled, battery-filled, map-pin-filled, bell-off-filled, volume-filled, alarm-clock-filled | PermissionPage.kt:89~138 ic_permission_* drawable | 같음 (이름으로 맞춤, 패스 모양은 보지 않음) |
| 홈 권한 배너 경고 | `icon/circle-alert-filled` 1418:75234 | PermissionBanner.kt:89~90 ic_banner_alert_* | 같음 |
| 알림 작은 아이콘 | icon/alarm-clock, icon/moon | BatteryReminder.kt:108 ic_alarm_clock, SleepPlaybackService.kt:100 ic_moon | 같음 |

## 남은 다름

1. (ISS-112) PermissionPage.kt:145 전원 종료 방지 줄이 `Lucide.Shield` 선 모양이에요. 피그마 세트에는 선 모양 shield가 없어요(`icon/shield-filled`만 있음). 세트에 `icon/shield`를 더하거나, 앱을 shield-filled로 바꿔야 해요.
2. (ISS-112) FirstRunJukebox.kt:296 재생이 `Lucide.Play` 선 모양이에요. 세트의 `icon/play`는 채움이에요. 멈춤(pause-filled)과 짝을 맞추려면 `fillOnly()`나 `filled()`를 쓰는지 확인이 필요해요.
3. (ISS-110) 피그마 space 변수와 같은 값인데 토큰을 안 쓰는 곳 17곳: SleepScreen.kt:131(24 ×3), :232(40, 16), FirstRunAlarm.kt:258(16, 12), EditScreen.kt:82(6), MissionExample.kt:407(6), :496(32), RingScreens.kt:69(36), PermissionGuide.kt:63(8), HomeScreen.kt:638(24, 그림자 자리), MorningChoiceChip.kt:119(2), MorningOnboarding.kt:33(60), MorningDimens.kt:57(24).
4. (ISS-110) 피그마 변수에 없는 값 9곳: SleepScreen.kt:131(140), FirstRunAlarm.kt:256(98), MissionExample.kt:513(184), PermissionStepSheet.kt:80(72), :83(124), SubscribePage.kt:61(16.5), :104(118), SleepPlayerScreen.kt:83(168), MorningBottomNav.kt:136(34).

## 함께 본 피그마 쪽 문제 (앱 문제 아님)

- T2-A 권한 화면(388:7368)의 줄 아이콘 인스턴스 다섯 개가 지워진 부품을 가리켜요: battery-filled 380:14, map-pin-filled 380:38, bell-off-filled 380:33, volume-filled 380:29, moon-filled 380:21. 다섯 개 모두 부모가 없어요. 세트 안 부품(예: battery-filled 402:7385, map-pin-filled 1541:55322)으로 바꿔 끼워야 '세트 밖 0'이 맞아요.
- `icon/power` 부품이 두 개예요(1344:7166 `items` 안, 402:11217).
