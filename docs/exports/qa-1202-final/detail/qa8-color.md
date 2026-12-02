# [QA 8-1] 색(라이트) 전수 대조

**변수 대조: 같음 174개, 다름 101개, 앱에 없음 5개, 대상 아님 30개** (피그마 `Color` 306개 + `Color (Legacy)` 4개 = 310개).
**쓰임 대조(변수 밖): 다름 2곳 추가**, 앱에만 있는 색 묶음 13곳, 피그마 확인 필요 3곳.

- 기준: 피그마 `MazZLYfaQndMh9AxlRcz2v`, `Color` 모음 `VariableCollectionId:127:2` Light 모드(`127:0`)를 별칭(`Color Primitives`의 `palette/...`)까지 풀어서 읽었어요(12-02). 모음 안 변수는 지금 306개예요(안내의 310개는 Legacy 4개를 더한 수와 같아요).
- 앱: HEAD d2430f24 사본. `MorningTokens.kt`의 `LightColorTokens` 79개는 피그마 같은 이름 79개와 **값이 모두 같아요**(알파 포함, 스크립트로 비교). 앱에만 있는 토큰 이름은 0개예요.
- 나머지 227개(mission, fixed, button, shadow, system, art 등)는 앱 토큰 이름이 없어서, 그 색을 쓰는 피그마 화면 노드를 찾은 뒤 그 화면 코드의 값과 대조했어요.
- art/* 묶은 방식: `art/shader/*` 48개는 Z1 타일 16개 x 3색, `art/sleep-thumb/*` 33개는 Z1 타일 바탕 2색(16개)과 아래 그림자 2개예요. 앱은 `core/model/.../SleepTracks.kt:23-53` 팔레트 하나로 Z1 타일과 Z2 재생 화면을 모두 그려서, 변수 하나씩 대조하되 판정 근거는 같은 줄을 적었어요.
- `대상 아님`은 피그마 안의 시스템 그림(키보드, 알림 창, 잠금 화면), 설명 캔버스 바탕, 메모 그림, 앱에 없는 미션(캐치미) 예제, 옛 모음이에요.
- 경로 줄임: `.../`는 `src/main/kotlin/com/lumian/morningup/<모듈>/`예요.

## 결과표 (변수마다)

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| `sky/0` | #0B3F66 | core/designsystem/.../theme/MorningTokens.kt:29 #0B3F66 | 같음 |
| `sky/1` | #0A78C2 | core/designsystem/.../theme/MorningTokens.kt:30 #0A78C2 | 같음 |
| `sky/2` | #5FB2E3 | core/designsystem/.../theme/MorningTokens.kt:31 #5FB2E3 | 같음 |
| `sky/3` | #C8D3EF | core/designsystem/.../theme/MorningTokens.kt:32 #C8D3EF | 같음 |
| `sky/4` | #D3EAF9 | core/designsystem/.../theme/MorningTokens.kt:33 #D3EAF9 | 같음 |
| `sky/5` | #D3EAF9 | core/designsystem/.../theme/MorningTokens.kt:34 #D3EAF9 | 같음 |
| `background/base` | #F2F4F9 | core/designsystem/.../theme/MorningTokens.kt:35 #F2F4F9 | 같음 |
| `background/elevated` | #FFFFFF | core/designsystem/.../theme/MorningTokens.kt:36 #FFFFFF | 같음 |
| `background/raised` | #E9EDF5 | core/designsystem/.../theme/MorningTokens.kt:37 #E9EDF5 | 같음 |
| `surface/card` | #FFFFFF | core/designsystem/.../theme/MorningTokens.kt:38 #FFFFFF | 같음 |
| `border/default` | #E3E7F0 | core/designsystem/.../theme/MorningTokens.kt:39 #E3E7F0 | 같음 |
| `border/divider` | #EEF1F6 | core/designsystem/.../theme/MorningTokens.kt:40 #EEF1F6 | 같음 |
| `text/primary` | #14202E | core/designsystem/.../theme/MorningTokens.kt:41 #14202E | 같음 |
| `text/body` | #2E3A4A | core/designsystem/.../theme/MorningTokens.kt:42 #2E3A4A | 같음 |
| `text/secondary` | #556274 | core/designsystem/.../theme/MorningTokens.kt:43 #556274 | 같음 |
| `text/tertiary` | #637083 | core/designsystem/.../theme/MorningTokens.kt:44 #637083 | 같음 |
| `text/disabled` | #B8C1CE | core/designsystem/.../theme/MorningTokens.kt:45 #B8C1CE | 같음 |
| `text/inverse` | #FFFFFF | core/designsystem/.../theme/MorningTokens.kt:46 #FFFFFF | 같음 |
| `text/on-sky` | #FFFFFF | core/designsystem/.../theme/MorningTokens.kt:47 #FFFFFF | 같음 |
| `text/on-sky-soft` | #E1EDF7 | core/designsystem/.../theme/MorningTokens.kt:48 #E1EDF7 | 같음 |
| `primary/default` | #0B6CF0 | core/designsystem/.../theme/MorningTokens.kt:49 #0B6CF0 | 같음 |
| `primary/pressed` | #0A5DD0 | core/designsystem/.../theme/MorningTokens.kt:50 #0A5DD0 | 같음 |
| `primary/subtle` | #EEF5FF | core/designsystem/.../theme/MorningTokens.kt:51 #EEF5FF | 같음 |
| `primary/text` | #0A5DD0 | core/designsystem/.../theme/MorningTokens.kt:52 #0A5DD0 | 같음 |
| `primary/on` | #FFFFFF | core/designsystem/.../theme/MorningTokens.kt:53 #FFFFFF | 같음 |
| `control/track-off` | #D5DBE5 | core/designsystem/.../theme/MorningTokens.kt:55 #D5DBE5 | 같음 |
| `control/knob` | #FFFFFF | core/designsystem/.../theme/MorningTokens.kt:56 #FFFFFF | 같음 |
| `accent/sun` | #F28A3C | core/designsystem/.../theme/MorningTokens.kt:57 #F28A3C | 같음 |
| `accent/sun-text` | #B35410 | core/designsystem/.../theme/MorningTokens.kt:58 #B35410 | 같음 |
| `status/success` | #00C281 | core/designsystem/.../theme/MorningTokens.kt:59 #00C281 | 같음 |
| `status/success-text` | #00875A | core/designsystem/.../theme/MorningTokens.kt:60 #00875A | 같음 |
| `status/warning` | #A35F00 | core/designsystem/.../theme/MorningTokens.kt:61 #A35F00 | 같음 |
| `status/error` | #D2353A | core/designsystem/.../theme/MorningTokens.kt:62 #D2353A | 같음 |
| `sky/sunrise-top` | #36598C | core/designsystem/.../theme/MorningTokens.kt:64 #36598C | 같음 |
| `sky/sunrise-mid` | #E9B996 | core/designsystem/.../theme/MorningTokens.kt:65 #E9B996 | 같음 |
| `sky/sunrise-bottom` | #FBE1C6 | core/designsystem/.../theme/MorningTokens.kt:66 #FBE1C6 | 같음 |
| `sky/sunrise-glow` | #FFC890 | core/designsystem/.../theme/MorningTokens.kt:67 #FFC890 | 같음 |
| `sky/noon-top` | #4FA6E3 | core/designsystem/.../theme/MorningTokens.kt:68 #4FA6E3 | 같음 |
| `sky/noon-bottom` | #CFE7F7 | core/designsystem/.../theme/MorningTokens.kt:69 #CFE7F7 | 같음 |
| `sky/noon-glow` | #FFF1C9 | core/designsystem/.../theme/MorningTokens.kt:70 #FFF1C9 | 같음 |
| `sky/dusk-top` | #6C7BC0 | core/designsystem/.../theme/MorningTokens.kt:71 #6C7BC0 | 같음 |
| `sky/dusk-bottom` | #F7B48A | core/designsystem/.../theme/MorningTokens.kt:72 #F7B48A | 같음 |
| `sky/dusk-glow` | #FF9F6B | core/designsystem/.../theme/MorningTokens.kt:73 #FF9F6B | 같음 |
| `sky/moonrise-top` | #16244A | core/designsystem/.../theme/MorningTokens.kt:74 #16244A | 같음 |
| `sky/moonrise-bottom` | #5A4E7E | core/designsystem/.../theme/MorningTokens.kt:75 #5A4E7E | 같음 |
| `sky/moonrise-glow` | #6A5A8E | core/designsystem/.../theme/MorningTokens.kt:76 #6A5A8E | 같음 |
| `sky/night-top` | #03050C | core/designsystem/.../theme/MorningTokens.kt:77 #03050C | 같음 |
| `sky/night-bottom` | #0C1730 | core/designsystem/.../theme/MorningTokens.kt:78 #0C1730 | 같음 |
| `sky/night-glow` | #16264A | core/designsystem/.../theme/MorningTokens.kt:79 #16264A | 같음 |
| `sky/star` | #FFFFFF | core/designsystem/.../theme/MorningTokens.kt:80 #FFFFFF | 같음 |
| `sky/star-blue` | #DCE6FF | core/designsystem/.../theme/MorningTokens.kt:81 #DCE6FF | 같음 |
| `weather/rain-day-top` | #7F93A8 | core/designsystem/.../theme/MorningTokens.kt:82 #7F93A8 | 같음 |
| `weather/rain-day-bottom` | #C9D3DE | core/designsystem/.../theme/MorningTokens.kt:83 #C9D3DE | 같음 |
| `weather/rain-day-glow` | #E3E8EE | core/designsystem/.../theme/MorningTokens.kt:84 #E3E8EE | 같음 |
| `weather/snow-day-top` | #A3AFBF | core/designsystem/.../theme/MorningTokens.kt:85 #A3AFBF | 같음 |
| `weather/snow-day-bottom` | #E3E8EF | core/designsystem/.../theme/MorningTokens.kt:86 #E3E8EF | 같음 |
| `weather/snow-day-glow` | #F4F6FA | core/designsystem/.../theme/MorningTokens.kt:87 #F4F6FA | 같음 |
| `weather/rain-night-top` | #0F121B | core/designsystem/.../theme/MorningTokens.kt:88 #0F121B | 같음 |
| `weather/rain-night-bottom` | #262E40 | core/designsystem/.../theme/MorningTokens.kt:89 #262E40 | 같음 |
| `weather/rain-night-glow` | #33405C | core/designsystem/.../theme/MorningTokens.kt:90 #33405C | 같음 |
| `weather/snow-night-top` | #07080F | core/designsystem/.../theme/MorningTokens.kt:91 #07080F | 같음 |
| `weather/snow-night-bottom` | #171B28 | core/designsystem/.../theme/MorningTokens.kt:92 #171B28 | 같음 |
| `weather/snow-night-glow` | #252A3B | core/designsystem/.../theme/MorningTokens.kt:93 #252A3B | 같음 |
| `weather/rain-day-drop` | #4F6378 | core/designsystem/.../theme/MorningTokens.kt:94 #4F6378 | 같음 |
| `weather/particle` | #FFFFFF | core/designsystem/.../theme/MorningTokens.kt:95 #FFFFFF | 같음 |
| `celestial/sun-core-1` | #FFE27A | core/designsystem/.../theme/MorningTokens.kt:96 #FFE27A | 같음 |
| `celestial/sun-core-2` | #FFBE3B | core/designsystem/.../theme/MorningTokens.kt:97 #FFBE3B | 같음 |
| `celestial/sun-core-3` | #FFA42E | core/designsystem/.../theme/MorningTokens.kt:98 #FFA42E | 같음 |
| `celestial/sun-inner-glow` | #FFC34D | core/designsystem/.../theme/MorningTokens.kt:99 #FFC34D | 같음 |
| `celestial/sun-halo` | #FF9F43 | core/designsystem/.../theme/MorningTokens.kt:100 #FF9F43 | 같음 |
| `celestial/moon-1` | #F7F4FB | core/designsystem/.../theme/MorningTokens.kt:101 #F7F4FB | 같음 |
| `celestial/moon-2` | #DCD5E8 | core/designsystem/.../theme/MorningTokens.kt:102 #DCD5E8 | 같음 |
| `celestial/moon-3` | #C4BBD6 | core/designsystem/.../theme/MorningTokens.kt:103 #C4BBD6 | 같음 |
| `celestial/moon-halo` | #D9D2E8 | core/designsystem/.../theme/MorningTokens.kt:104 #D9D2E8 | 같음 |
| `celestial/moon-halo-dim` | #C9BFD6 | core/designsystem/.../theme/MorningTokens.kt:105 #C9BFD6 | 같음 |
| `celestial/moon-mare` | #A99FC0 | core/designsystem/.../theme/MorningTokens.kt:106 #A99FC0 | 같음 |
| `celestial/moon-crater` | #B3A9C9 | core/designsystem/.../theme/MorningTokens.kt:107 #B3A9C9 | 같음 |
| `status/error-bg` | #FCEAEB | core/designsystem/.../theme/MorningTokens.kt:63 #FCEAEB | 같음 |
| `primary/icon-subtle` | #669EF2 | core/designsystem/.../theme/MorningTokens.kt:54 #669EF2 | 같음 |
| `background/scrim` | #14202E | 없음(뒤 막은 `background/dim` 55%를 `Scrim`으로 씀). 화면에서 이 변수를 쓰는 곳 0 | 앱에 없음 |
| `mission/ambient-teal` | #0F4F4C | core/designsystem/.../theme/MissionColors.kt:16 | 같음 |
| `mission/ambient-sea` | #173F5C | core/designsystem/.../theme/MissionColors.kt:16 | 같음 |
| `mission/ambient-moss` | #1C3A2A | core/designsystem/.../theme/MissionColors.kt:16 | 같음 |
| `mission/ambient-cobalt` | #173A80 | core/designsystem/.../theme/MissionColors.kt:24 | 같음 |
| `mission/ambient-water` | #1A4C6E | core/designsystem/.../theme/MissionColors.kt:24 | 같음 |
| `mission/ambient-navy` | #202C5C | core/designsystem/.../theme/MissionColors.kt:24 | 같음 |
| `mission/ambient-amber` | #5C3414 | core/designsystem/.../theme/MissionColors.kt:28 | 같음 |
| `mission/ambient-rust` | #6A3420 | core/designsystem/.../theme/MissionColors.kt:28 | 같음 |
| `mission/ambient-umber` | #3A2A14 | core/designsystem/.../theme/MissionColors.kt:28 | 같음 |
| `mission/bg-teal-1` | #071619 | core/designsystem/.../theme/MissionColors.kt:16 | 같음 |
| `mission/bg-teal-2` | #090E10 | core/designsystem/.../theme/MissionColors.kt:16 | 같음 |
| `mission/bg-cobalt-1` | #081022 | core/designsystem/.../theme/MissionColors.kt:24 | 같음 |
| `mission/bg-cobalt-2` | #0A0D15 | core/designsystem/.../theme/MissionColors.kt:24 | 같음 |
| `mission/bg-amber-1` | #170F07 | core/designsystem/.../theme/MissionColors.kt:28 | 같음 |
| `mission/bg-amber-2` | #0F0C0A | core/designsystem/.../theme/MissionColors.kt:28 | 같음 |
| `fixed/keyboard-bg` | #E9EBEF | - | 대상 아님(M5 시스템 키보드 그림, 앱은 OS 키보드) |
| `fixed/keyboard-key` | #D3D7DE | - | 대상 아님(M5 시스템 키보드 그림, 앱은 OS 키보드) |
| `fixed/keyboard-text` | #1F2228 | - | 대상 아님(M5 시스템 키보드 그림, 앱은 OS 키보드) |
| `fixed/keyboard-accent` | #0B57D0 | - | 대상 아님(M5 시스템 키보드 그림, 앱은 OS 키보드) |
| `fixed/illust-navy` | #040B21 | app/src/main/res/values/ic_launcher_app_background.xml:4 #040B21 | 같음 |
| `fixed/plus-violet` | #D15EFF | core/designsystem/.../theme/MorningFixedColors.kt:32 | 같음 |
| `fixed/plus-indigo` | #584FD9 | core/designsystem/.../theme/MorningFixedColors.kt:33 | 같음 |
| `fixed/plus-red` | #E33D3D | core/designsystem/.../theme/MorningFixedColors.kt:34 | 같음 |
| `fixed/white` | #FFFFFF | `Color.White` 여러 곳, core/designsystem/.../theme/MissionColors.kt:33 | 같음 |
| `mission/text-faint` | #FFFFFF 30% | core/designsystem/.../theme/MissionColors.kt:42 흰 30% | 같음 |
| `mission/on-confirm` | #14202E | core/designsystem/.../theme/MissionColors.kt:77 #0A0D15 (QuickMathScreen.kt:217, MissionHostScreen.kt:206) | 다름 |
| `shadow/ink-5` | #1A1F26 5% | core/designsystem/.../theme/MorningTokens.kt:253 shadow/card #1A1F26 5% | 같음 |
| `shadow/ink-8` | #1A1F26 8% | core/designsystem/.../theme/MorningTokens.kt:254 shadow/float #1A1F26 8% | 같음 |
| `shadow/ink-18` | #1A1F26 18% | core/designsystem/.../theme/MorningTokens.kt:255 shadow/knob #1A1F26 18% | 같음 |
| `shadow/illust-glow` | #B4B8FF 80% | feature/settings/.../SplashMotion.kt:90 rgba(180,184,255,204) | 같음 |
| `mission/key-bg` | #FFFFFF 10% | core/designsystem/.../theme/MissionColors.kt:65 `Fill` 흰 10% | 같음 |
| `mission/input-bg` | #FFFFFF 10% | core/designsystem/.../theme/MissionColors.kt:65 `Fill` 흰 10% | 같음 |
| `mission/key-delete-bg` | #FFFFFF 6% | core/designsystem/.../theme/MissionColors.kt:68 `FillWeak` 흰 6% | 같음 |
| `mission/key-pressed-bg` | #FFFFFF 18% | core/designsystem/.../theme/MissionColors.kt:74 `FillPressed` 흰 18% | 같음 |
| `mission/key-delete-pressed-bg` | #FFFFFF 14% | 지우기 키 눌림도 `FillPressed` 18% (feature/mission/.../QuickMathScreen.kt:169, MissionParts.kt:182) | 다름 |
| `mission/key-confirm-pressed-bg` | #FFFFFF 80% | 확인 키는 눌림 칠 없음(흰 100% 그대로, QuickMathScreen.kt:167-169) | 앱에 없음 |
| `mission/timer-track` | #FFFFFF 18% | core/designsystem/.../theme/MissionColors.kt:57 흰 18% | 같음 |
| `mission/text-guide` | #FFFFFF 60% | core/designsystem/.../theme/MissionColors.kt:39 흰 60% | 같음 |
| `button/ghost-bg` | #FFFFFF 14% | core/designsystem/.../theme/MissionColors.kt:48 `Pill` 흰 14% | 같음 |
| `button/ghost-pressed-bg` | #FFFFFF 24% | core/designsystem/.../theme/MissionColors.kt:51 `PillPressed` 흰 24% | 같음 |
| `button/snooze-bg` | #191B1E 10% | feature/ring/.../RingScreens.kt:246 `SnoozeButton` 칠 없음(글자만) | 앱에 없음 |
| `button/snooze-bg-night` | #FFFFFF 20% | feature/ring/.../RingScreens.kt:246 `SnoozeButton` 칠 없음(글자만) | 앱에 없음 |
| `background/dim` | #14202E 55% | core/designsystem/.../theme/MorningFixedColors.kt:8 `Scrim` #14202E 55% (MorningDialog, MorningDialogSheet, MorningModalSheet) | 같음 |
| `background/dim-soft` | #14202E 35% | - | 대상 아님(S1-9A 캐치미 예제 탭 표시뿐, 앱에 캐치미 미션 없음) |
| `mission/glow-teal` | #0F4F4C 55% | core/designsystem/.../theme/MissionColors.kt:16 색 + :31 `GlowAlphas` 0.55/0.38/0.35 | 같음 |
| `mission/glow-sea` | #173F5C 38% | core/designsystem/.../theme/MissionColors.kt:16 색 + :31 `GlowAlphas` 0.55/0.38/0.35 | 같음 |
| `mission/glow-moss` | #1C3A2A 35% | core/designsystem/.../theme/MissionColors.kt:16 색 + :31 `GlowAlphas` 0.55/0.38/0.35 | 같음 |
| `mission/glow-cobalt` | #173A80 55% | core/designsystem/.../theme/MissionColors.kt:24 색 + :31 `GlowAlphas` 0.55/0.38/0.35 | 같음 |
| `mission/glow-water` | #1A4C6E 38% | core/designsystem/.../theme/MissionColors.kt:24 색 + :31 `GlowAlphas` 0.55/0.38/0.35 | 같음 |
| `mission/glow-navy` | #202C5C 35% | core/designsystem/.../theme/MissionColors.kt:24 색 + :31 `GlowAlphas` 0.55/0.38/0.35 | 같음 |
| `mission/glow-amber` | #5C3414 55% | core/designsystem/.../theme/MissionColors.kt:28 색 + :31 `GlowAlphas` 0.55/0.38/0.35 | 같음 |
| `mission/glow-rust` | #6A3420 38% | core/designsystem/.../theme/MissionColors.kt:28 색 + :31 `GlowAlphas` 0.55/0.38/0.35 | 같음 |
| `mission/glow-umber` | #3A2A14 35% | core/designsystem/.../theme/MissionColors.kt:28 색 + :31 `GlowAlphas` 0.55/0.38/0.35 | 같음 |
| `control/stepper-button` | #FFFFFF | core/designsystem/.../component/MorningValueSwitchRow.kt:182 `surfaceCard` #FFFFFF | 같음 |
| `fixed/plus-button-1` | #6B52DB | core/designsystem/.../theme/MorningFixedColors.kt:38 | 같음 |
| `fixed/plus-button-2` | #3A2A7A | core/designsystem/.../theme/MorningFixedColors.kt:39 | 같음 |
| `fixed/plus-button-3` | #0B6CF0 | core/designsystem/.../theme/MorningFixedColors.kt:40 | 같음 |
| `fixed/plus-button-4` | #78C2F5 | core/designsystem/.../theme/MorningFixedColors.kt:41 | 같음 |
| `system/shade-bg` | #EEF1F5 | - | 대상 아님(시스템 알림 창 그림, OS가 그림) |
| `system/notification-bg` | #FFFFFF | - | 대상 아님(시스템 알림 창 그림, OS가 그림) |
| `system/notification-title` | #14202E | - | 대상 아님(시스템 알림 창 그림, OS가 그림) |
| `system/notification-text` | #4A5563 | - | 대상 아님(시스템 알림 창 그림, OS가 그림) |
| `system/notification-accent` | #0B6BEB | - | 대상 아님(시스템 알림 창 그림, OS가 그림) |
| `art/ambient/180A12` | #180A12 | core/designsystem/.../theme/MissionColors.kt:20 | 같음 |
| `art/ambient/100A0D` | #100A0D | core/designsystem/.../theme/MissionColors.kt:20 | 같음 |
| `art/ambient/5A1C38` | #5A1C38 | core/designsystem/.../theme/MissionColors.kt:20 | 같음 |
| `art/ambient/6A2A48` | #6A2A48 | core/designsystem/.../theme/MissionColors.kt:20 | 같음 |
| `art/ambient/3A1C2C` | #3A1C2C | core/designsystem/.../theme/MissionColors.kt:20 | 같음 |
| `fixed/black` | #000000 | feature/settings/.../FirstRunMotionTokens.kt:83 (폰 섬). W1 막 쓰임은 아래 따로 | 같음 |
| `art/sleep/0B0E1E` | #0B0E1E | feature/sleep/.../SleepScreen.kt:97 바탕 `backgroundBase` #F2F4F9 | 다름 |
| `art/sleep/0E0C13` | #0E0C13 | feature/sleep/.../SleepScreen.kt:97 바탕 `backgroundBase` #F2F4F9 | 다름 |
| `art/sleep/1E2E66` | #1E2E66 | feature/sleep/.../SleepScreen.kt:64 `LoungeGlows` #2B3F8C, #4A2F7A, #1F4C6E (45%) | 다름 |
| `art/sleep/4A2C6E` | #4A2C6E | feature/sleep/.../SleepScreen.kt:64 `LoungeGlows` #2B3F8C, #4A2F7A, #1F4C6E (45%) | 다름 |
| `art/sleep/3A2238` | #3A2238 | feature/sleep/.../SleepScreen.kt:64 `LoungeGlows` #2B3F8C, #4A2F7A, #1F4C6E (45%) | 다름 |
| `art/sleep-thumb/1B2A4A` | #1B2A4A | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/sleep-thumb/2E6F8E` | #2E6F8E | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/shader/7FB8E6` | #7FB8E6 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/B39DDB` | #B39DDB | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/3FA7A0` | #3FA7A0 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/sleep-thumb/0A0D1A-a0` | #0A0D1A 0% | feature/sleep/.../SleepScreen.kt:222 검정 0% → 60% | 다름 |
| `art/sleep-thumb/0A0D1A-a65` | #0A0D1A 65% | feature/sleep/.../SleepScreen.kt:222 검정 0% → 60% | 다름 |
| `art/sleep-thumb/0F3550` | #0F3550 | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/sleep-thumb/1F8A9A` | #1F8A9A | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/shader/7EE0D6` | #7EE0D6 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/3E5BC2` | #3E5BC2 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/C7F0FF` | #C7F0FF | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/sleep-thumb/1E3A2E` | #1E3A2E | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/sleep-thumb/5C8A5A` | #5C8A5A | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/shader/E8C27A` | #E8C27A | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/9FD39B` | #9FD39B | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/F2A68C` | #F2A68C | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/sleep-thumb/2A1420` | #2A1420 | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/sleep-thumb/B5452E` | #B5452E | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/shader/FFB35C` | #FFB35C | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/E0567A` | #E0567A | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/FFD9A0` | #FFD9A0 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/sleep-thumb/120E2E` | #120E2E | core/designsystem/.../theme/MorningFixedColors.kt:37 `PlusNight` | 같음 |
| `art/shader/7A5CFF` | #7A5CFF | core/designsystem/.../theme/MorningFixedColors.kt:46-48 배너 얼룩은 같음. Z1 타일(깊은 밤)은 core/model/.../SleepTracks.kt:32 #5B3FD1, #C05AA0, #2A2F7A | 다름 |
| `art/shader/E07AC8` | #E07AC8 | core/designsystem/.../theme/MorningFixedColors.kt:46-48 배너 얼룩은 같음. Z1 타일(깊은 밤)은 core/model/.../SleepTracks.kt:32 #5B3FD1, #C05AA0, #2A2F7A | 다름 |
| `art/shader/2B4FA8` | #2B4FA8 | core/designsystem/.../theme/MorningFixedColors.kt:46-48 배너 얼룩은 같음. Z1 타일(깊은 밤)은 core/model/.../SleepTracks.kt:32 #5B3FD1, #C05AA0, #2A2F7A | 다름 |
| `art/sleep-thumb/3A4A86` | #3A4A86 | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/sleep-thumb/9A8FD6` | #9A8FD6 | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/shader/FFC4E1` | #FFC4E1 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/A7D8FF` | #A7D8FF | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/F5E6FF` | #F5E6FF | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/sleep-thumb/1E4A4A` | #1E4A4A | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/sleep-thumb/6A7FC8` | #6A7FC8 | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/shader/B4F0D8` | #B4F0D8 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/D6B8FF` | #D6B8FF | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/8FD6FF` | #8FD6FF | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/sleep-thumb/0C1230` | #0C1230 | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/sleep-thumb/2A3570` | #2A3570 | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/shader/FFE08A` | #FFE08A | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/6E7BFF` | #6E7BFF | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/C8A4FF` | #C8A4FF | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/sleep-thumb/1A2236` | #1A2236 | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/sleep-thumb/4A5E8E` | #4A5E8E | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/shader/B8C7FF` | #B8C7FF | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/8E7CC3` | #8E7CC3 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/E2D4F0` | #E2D4F0 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/sleep-thumb/1C2A3E` | #1C2A3E | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/sleep-thumb/6C88A8` | #6C88A8 | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/shader/F4EBD0` | #F4EBD0 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/9CC3E6` | #9CC3E6 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/C9B6E4` | #C9B6E4 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/sleep-thumb/1E2440` | #1E2440 | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/sleep-thumb/7A6FB0` | #7A6FB0 | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/shader/F2C6D8` | #F2C6D8 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/8FB4E8` | #8FB4E8 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/5A4E9A` | #5A4E9A | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/sleep-thumb/16283A` | #16283A | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/sleep-thumb/4F7EA0` | #4F7EA0 | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/shader/BFE3F2` | #BFE3F2 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/9A8FD0` | #9A8FD0 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/2E5E7A` | #2E5E7A | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/sleep-thumb/1F2E36` | #1F2E36 | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/sleep-thumb/5E6E8A` | #5E6E8A | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/shader/E8A87C` | #E8A87C | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/7EC4B8` | #7EC4B8 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/C38FB0` | #C38FB0 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/sleep-thumb/4A2340` | #4A2340 | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/sleep-thumb/E07A5F` | #E07A5F | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/shader/FFD38A` | #FFD38A | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/F4A3B4` | #F4A3B4 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/9B6FD1` | #9B6FD1 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/sleep-thumb/2E1E1A` | #2E1E1A | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/sleep-thumb/9A6A4E` | #9A6A4E | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/shader/F2C48A` | #F2C48A | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/C77A6A` | #C77A6A | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/6E8A7A` | #6E8A7A | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/sleep-thumb/141A30` | #141A30 | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/sleep-thumb/4A3A6E` | #4A3A6E | feature/sleep/.../SleepScreen.kt:266 트랙 팔레트를 검정과 섞어 만듦(같은 색 없음) | 다름 |
| `art/shader/FF9E7A` | #FF9E7A | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/5A7AE0` | #5A7AE0 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/shader/E07AB0` | #E07AB0 | core/model/.../SleepTracks.kt:23-53 트랙 팔레트(전혀 다른 색) | 다름 |
| `art/sleep/0E0C13-a0` | #0E0C13 0% | feature/sleep/.../SleepScreen.kt:134 투명 → `backgroundBase` | 다름 |
| `art/sleep/0E0C13-a92` | #0E0C13 92% | feature/sleep/.../SleepScreen.kt:134 투명 → `backgroundBase` | 다름 |
| `art/sleep/2E6F8E` | #2E6F8E | feature/sleep/.../SleepPlayerScreen.kt:130 트랙 색을 검정과 섞음(빗소리면 #3E6E9A, #2C7A86에서 만듦) | 다름 |
| `art/sleep/1B2A4A` | #1B2A4A | feature/sleep/.../SleepPlayerScreen.kt:130 트랙 색을 검정과 섞음(빗소리면 #3E6E9A, #2C7A86에서 만듦) | 다름 |
| `art/sleep/090D18` | #090D18 | feature/sleep/.../SleepPlayerScreen.kt:178 `NightBase` | 같음 |
| `art/sleep/7FB8E6` | #7FB8E6 | feature/sleep/.../SleepPlayerScreen.kt:201-203 트랙 팔레트 40/45/22% | 다름 |
| `art/sleep/3FA7A0` | #3FA7A0 | feature/sleep/.../SleepPlayerScreen.kt:201-203 트랙 팔레트 40/45/22% | 다름 |
| `art/sleep/B39DDB` | #B39DDB | feature/sleep/.../SleepPlayerScreen.kt:201-203 트랙 팔레트 40/45/22% | 다름 |
| `art/sleep/A0CDF0` | #A0CDF0 | feature/sleep/.../SleepPlayerScreen.kt:121 첫 색과 흰색 반반 섞음 | 다름 |
| `art/plus/120E2E` | #120E2E | core/designsystem/.../theme/MorningFixedColors.kt:37 `PlusNight` | 같음 |
| `art/plus/FFFFFF-a30` | #FFFFFF 30% | feature/settings/.../SubscriptionBanner.kt:57-60 | 같음 |
| `art/plus/FFFFFF-a0` | #FFFFFF 0% | feature/settings/.../SubscriptionBanner.kt:57-60 | 같음 |
| `art/plus/000000-a0` | #000000 0% | feature/settings/.../SubscriptionBanner.kt:57-60 | 같음 |
| `art/plus/000000-a22` | #000000 22% | feature/settings/.../SubscriptionBanner.kt:57-60 | 같음 |
| `art/device/1C212B` | #1C212B | feature/settings/.../MotionSheets.kt:157 | 같음 |
| `art/device/3B4557` | #3B4557 | feature/settings/.../MotionSheets.kt:158 | 같음 |
| `art/device/0D0F14` | #0D0F14 | feature/settings/.../MotionSheets.kt:159 | 같음 |
| `art/device/F7F7FA` | #F7F7FA | feature/settings/.../MotionSheets.kt:160 | 같음 |
| `art/device/4D5466` | #4D5466 | feature/settings/.../MotionSheets.kt:162 | 같음 |
| `art/device/141A24` | #141A24 | feature/settings/.../MotionSheets.kt:161 | 같음 |
| `art/system/120E2E` | #120E2E | core/designsystem/.../theme/MorningFixedColors.kt:37 `PlusNight` | 같음 |
| `art/system/0A78C2` | #0A78C2 | - | 대상 아님(H2 권한 띠 모음 설명 캔버스 바탕) |
| `art/plus/D3EAF9` | #D3EAF9 | core/designsystem/.../theme/MorningFixedColors.kt:43 `PlusHeroSky` | 같음 |
| `art/plus/F2F4F9` | #F2F4F9 | feature/settings/.../SubscribePage.kt:91 `backgroundBase` | 같음 |
| `art/plus/5E47C1` | #5E47C1 | core/designsystem/.../theme/MorningFixedColors.kt:42 `PlusBadge` | 같음 |
| `art/onboarding/0D132C` | #0D132C | feature/settings/.../SplashMotion.kt:93, app/src/main/res/values/colors.xml:8 | 같음 |
| `art/onboarding/0B6CF0-a24` | #0B6CF0 24% | core/designsystem/.../component/MorningOnboarding.kt:29,58 `primaryDefault` 24% | 같음 |
| `art/onboarding/0B6CF0-a0` | #0B6CF0 0% | core/designsystem/.../component/MorningOnboarding.kt:59 `primaryDefault` 0% | 같음 |
| `control/waveform-off` | #C9D1DE | feature/edit/.../FirstRunJukebox.kt:326 `WaveOff` | 같음 |
| `art/device/B4BAC6` | #B4BAC6 | feature/settings/.../FirstRunMotionTokens.kt:81 | 같음 |
| `art/system/B4BAC6` | #B4BAC6 | feature/settings/.../FirstRunMotionTokens.kt:81 | 같음 |
| `art/device/C6CBD4` | #C6CBD4 | feature/settings/.../FirstRunMotionTokens.kt:80 | 같음 |
| `art/system/09090B` | #09090B | feature/settings/.../FirstRunMotionTokens.kt:82 | 같음 |
| `art/system/F2555A` | #F2555A | feature/settings/.../FirstRunMotion.kt:335 폰 속 알람 화면이 하늘 `sky2 → sky5 → backgroundBase` | 다름 |
| `art/system/B3242A` | #B3242A | feature/settings/.../FirstRunMotion.kt:335 폰 속 알람 화면이 하늘 `sky2 → sky5 → backgroundBase` | 다름 |
| `art/system/000000` | #000000 | feature/settings/.../FirstRunMotionTokens.kt:83 | 같음 |
| `art/icon/F2675A` | #F2675A | feature/settings/.../PermissionPage.kt:87 | 같음 |
| `art/icon/6D7CF2` | #6D7CF2 | feature/settings/.../PermissionPage.kt:88 | 같음 |
| `art/icon/4C8DF0` | #4C8DF0 | feature/settings/.../PermissionPage.kt:89 | 같음 |
| `art/icon/F2884B` | #F2884B | feature/settings/.../PermissionPage.kt:82 | 같음 |
| `art/icon/34C17A` | #34C17A | feature/settings/.../PermissionPage.kt:81 | 같음 |
| `art/system/00C281` | #00C281 | core/designsystem/.../theme/MorningTokens.kt:59 `status/success` | 같음 |
| `art/misc/00C281` | #00C281 | core/designsystem/.../theme/MorningTokens.kt:59 `status/success` | 같음 |
| `art/mission-thumb/F2F4F9` | #F2F4F9 | - | 대상 아님(섬네일 장 바탕, 이름표 글) |
| `art/mission-thumb/6BB1F1` | #6BB1F1 | feature/edit/src/main/res/drawable/mission_thumb_drop_words.xml:12-13 그라데이션 #8CCBFA → #4A97E8 | 다름 |
| `art/mission-thumb/0A0D15` | #0A0D15 | - | 대상 아님(섬네일 장 바탕, 이름표 글) |
| `art/mission-thumb/BCA1F1` | #BCA1F1 | feature/edit/src/main/res/drawable/mission_thumb_pop_quiz.xml:12-13 #D4BDF7 → #A486EC | 다름 |
| `art/mission-thumb/F5AB74` | #F5AB74 | feature/edit/src/main/res/drawable/mission_thumb_quick_math.xml:12-13 #FBC796 → #F08F52 | 다름 |
| `art/mission-thumb/67CDB6` | #67CDB6 | feature/edit/src/main/res/drawable/mission_thumb_shake_shake.xml:12 #8EE3CF 그라데이션 | 다름 |
| `art/mission-thumb/3FB89D` | #3FB89D | feature/edit/src/main/res/drawable/mission_thumb_shake_shake.xml:13 | 같음 |
| `art/system/05080F` | #05080F | - | 대상 아님(잠금 화면, 시스템 알림 그림) |
| `art/system/0F1A33` | #0F1A33 | - | 대상 아님(잠금 화면, 시스템 알림 그림) |
| `art/system/D5DBE3` | #D5DBE3 | - | 대상 아님(잠금 화면, 시스템 알림 그림) |
| `art/system/9CC4FF` | #9CC4FF | - | 대상 아님(잠금 화면, 시스템 알림 그림) |
| `art/note/FEF3C7` | #FEF3C7 | - | 대상 아님(피그마 메모, 표 그림) |
| `art/note/B45309` | #B45309 | - | 대상 아님(피그마 메모, 표 그림) |
| `art/note/92400E` | #92400E | - | 대상 아님(피그마 메모, 표 그림) |
| `art/system/5EB2E3` | #5EB2E3 | - | 대상 아님(H2 권한 띠 모음 설명 캔버스 바탕) |
| `art/home/0A78C2` | #0A78C2 | - | 대상 아님(H2 권한 띠 모음 설명 캔버스 바탕) |
| `art/home/5EB2E3` | #5EB2E3 | - | 대상 아님(H2 권한 띠 모음 설명 캔버스 바탕) |
| `art/icon/3FA9F5` | #3FA9F5 | 없음(전체 화면 알림은 #6D7CF2, PermissionPage.kt:88) | 앱에 없음 |
| `art/icon/9B7BEA` | #9B7BEA | feature/settings/.../PermissionPage.kt:84 | 같음 |
| `art/note/6B7380` | #6B7380 | - | 대상 아님(피그마 메모, 표 그림) |
| `art/note/E5E8ED` | #E5E8ED | - | 대상 아님(피그마 메모, 표 그림) |
| `art/note/1A1C21` | #1A1C21 | - | 대상 아님(피그마 메모, 표 그림) |
| `art/mask/000000` | #000000 | feature/home/.../HomeScreen.kt:275 검정 → 투명 마스크 | 같음 |
| `art/mask/000000-a0` | #000000 0% | feature/home/.../HomeScreen.kt:275 검정 → 투명 마스크 | 같음 |
| `primary/glow` | #0B6CF0 24% | core/designsystem/.../component/MorningOnboarding.kt:29,58 `primaryDefault` 24% | 같음 |
| `primary/glow-end` | #0B6CF0 0% | core/designsystem/.../component/MorningOnboarding.kt:59 `primaryDefault` 0% | 같음 |
| `status/error-fill` | #D2353A | core/designsystem/.../theme/MorningTokens.kt:62 `statusError` (MorningButton.kt Danger) | 같음 |
| `status/on-error` | #FFFFFF | core/designsystem/.../theme/MorningFixedColors.kt:29 `DangerOn` #FFFFFF | 같음 |
| `(Legacy) text/primary` | #191B1E | 없음(앱에서 이 값 안 씀) | 대상 아님(옛 모음, 화면에서 안 씀) |
| `(Legacy) text/tertiary` | #B0B6BC | 없음(앱에서 이 값 안 씀) | 대상 아님(옛 모음, 화면에서 안 씀) |
| `(Legacy) accent/yellow` | #FFC800 | 없음(앱에서 이 값 안 씀) | 대상 아님(옛 모음, 화면에서 안 씀) |
| `(Legacy) sky/show-stars` | false (불리언) | 없음(앱에서 이 값 안 씀) | 대상 아님(옛 모음, 화면에서 안 씀) |

## 쓰임 대조 (변수 값은 같지만 화면에서 다르게 씀)

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| W1 해제 완료 뒤 막 | `fixed/black` 칠 100%, 노드 불투명 100% (W1 6장 `269:9535`, `269:9584`, `269:9814`, `269:9953`, `269:10105`, `269:10347`) | `MorningFixedColors.kt:11,14` 아침 검정 45%, 밤 검정 60% (`feature/ring/.../RingScreens.kt:283`) | 다름, 피그마 확인 필요 |
| M2 Pop Quiz 빛 덩어리 3개 | `art/ambient/5A1C38`, `6A2A48`, `3A1C2C` 100% (`345:7162~7164`, 흐림만) | `MissionColors.kt:31` 다른 미션과 같이 55%, 38%, 35% (`feature/mission/.../MissionFrame.kt:291`) | 다름, 피그마 확인 필요(M1, M3, M4는 `mission/glow-*` 55/38/35%) |
| 시트, 다이얼로그 뒤 막 | `background/dim` #14202E 55% (`139:2662` 등 76곳) | `MorningFixedColors.kt:8` 55%, MorningDialog:103, MorningDialogSheet:166, MorningModalSheet:60 | 같음 (ISS-102는 HEAD에서 고쳐짐) |
| `background/dim-soft` 35% | S1-9A 캐치미 예제 탭 원 `1511:14562`, `1702:22096` 2곳뿐 | 앱 탭 원은 `textPrimary` 18% (`feature/settings/.../FirstRunMotionTokens.kt:124`), 20% (`PowerGuardSheet.kt:66`) | 대상 아님(피그마에 같은 자리 변수 없음, 아래 앱에만 있는 색에 적음) |
| 홈 스크롤 흐림 | `art/mask/000000` → `-a0` (`I304:7456;227:7253` 등) | `feature/home/.../HomeScreen.kt:275` | 같음 |
| 구독 배너 | 바탕 #120E2E → #3A2A7A, 얼룩 3색, 볼륨 빛, 부제 흰 75%, 알약 글 `art/plus/120E2E` (`1455:34404`) | `SubscriptionBanner.kt:46-60, 96, 108, 131-133` | 같음 |

## 화면 코드에 박힌 색 (feature/*, app/, core/ui)

`Color(0x..)`, `Color.White/Black`, `.copy(alpha=..)`를 모두 훑었어요(103곳). 피그마 변수와 값이 같은 것은 빼고, 다르거나 피그마에 없는 것만 적어요.

| 곳 | 앱 값 | 피그마 | 판정 |
|---|---|---|---|
| `feature/sleep/.../SleepScreen.kt:64, 97, 134, 159` | Z1 바탕 `backgroundBase` 라이트 + 빛 덩어리 #2B3F8C/#4A2F7A/#1F4C6E 45% | Z1 `220:1507` 어두운 바탕 #0B0E1E → #0E0C13, 빛 #1E2E66/#4A2C6E/#3A2238 100% 흐림 90~110 | 다름 (화면 전체가 라이트와 어두움으로 다름) |
| `feature/sleep/.../SleepScreen.kt:222, 266`, `core/model/.../SleepTracks.kt:23-53` | 타일 그림을 트랙 팔레트로 만듦, 아래 그림자 검정 60% | 타일마다 `art/sleep-thumb` 2색 + `art/shader` 3색, 아래 그림자 #0A0D1A 0→65% | 다름 |
| `feature/sleep/.../SleepPlayerScreen.kt:121, 130, 201-203` | Z2 바탕과 빛을 팔레트에서 섞어 만듦 | Z2 `220:3350` #2E6F8E → #1B2A4A → #090D18, 빛 #7FB8E6/#3FA7A0/#B39DDB, 숨 #A0CDF0 | 다름 (#090D18만 같음) |
| `feature/edit/src/main/res/drawable/mission_thumb_*.xml` 4개 | 그라데이션 바탕(#8CCBFA→#4A97E8 등), 흰 45/70/75/55%, #3FB89D 60% | S1 미션 섬네일 `1168:17779` 단색 #6BB1F1, #BCA1F1, #F5AB74, #67CDB6 | 다름 |
| `feature/settings/.../FirstRunMotion.kt:335` | O2-2 폰 속 알람 화면이 아침 하늘 | `I1517:20538;632:6966` 빨강 #F2555A → #B3242A | 다름 (코드 주석에 ISS-082로 바꿨다고 적혀 있지만 피그마가 최종) |
| `feature/mission/.../MissionHostScreen.kt:206`, `QuickMathScreen.kt:217` | 확인 아이콘 `OnConfirm` #0A0D15 | `mission/on-confirm` #14202E | 다름 |
| `feature/ring/.../RingScreens.kt:246-251` | 미루기 버튼 글자만, 칠 없음 | D0 `1578:12707` 208x60 알약 `button/snooze-bg` #191B1E 10%, 밤 `1578:12710` 흰 20% | 앱에 없음 |
| `feature/edit/.../BackgroundPage.kt:75,229`, `feature/ring/.../RingScreens.kt:133,147` | 사진 위 막 검정 25%, 35% | 변수 없음 | 피그마에 없음 |
| `feature/mission/.../PopQuizContent.kt:146,178` | 틀림 부제 흰 70% | 변수 없음 | 피그마에 없음 |
| `feature/sleep/.../SleepPlayerScreen.kt:269` | 칩 칠 흰 10% | 변수 없음 | 피그마에 없음 |
| `feature/settings/.../FirstRunMotionTokens.kt:31,124`, `PowerGuardSheet.kt:66` | 물결 20/12/7/3.5%, 탭 원 18%, 20% | 변수 없음(`dim-soft` 35%와 다름) | 피그마에 없음 |
| `core/designsystem/.../component/MorningButton.kt:52,81,86` | 눌림 덧칠 12% | 변수 없음 | 피그마에 없음 (ISS-089) |
| `core/designsystem/.../component/MorningDialogSheet.kt:54` | 다크 막 검정 60% | - | 대상 아님(다크) |
| `Color.White` (EditMissionSlots.kt:138, MissionExample.kt:177, PopQuizContent.kt:164, FirstRunMotion.kt:292/302/311, MotionSheets.kt:259/272/278, PermissionPage.kt:440, SubscribePage.kt:205/342/346/353, SubscriptionBanner.kt:91/102, MorningPlusLabel.kt:49) | #FFFFFF | `fixed/white`, `primary/on`, `text/on-sky` | 같음(라이트 값), 토큰 대신 박음 ISS-111 |

## 앱에만 있는 색 (피그마 변수 없음)

| 앱 | 값 | 비고 |
|---|---|---|
| `MissionColors.kt:36` `TextStatus` | 흰 70% | 쓰는 곳 0 |
| `MissionColors.kt:45` `TextPill` | 흰 88% | 쓰는 곳 0 |
| `MissionColors.kt:62` `RingTrack` | 흰 15% | 쓰는 곳 0 |
| `MissionColors.kt:71` `FillFaint` | 흰 5% | 쓰는 곳 0 |
| `MissionColors.kt:54` `TextHint` | 흰 50% | 입력칸 자리 글(`MissionParts.kt:139`) |
| `MissionColors.kt:80` `Success` | #00C281 10% | 정답 칠(PopQuiz, QuickMath) |
| `MorningFixedColors.kt:11,14` `WakeDimMorning/Night` | 검정 45%, 60% | 피그마는 `fixed/black` 100% (위 쓰임 대조) |
| `MorningFixedColors.kt:20,23` `RemoveBadgeFill/Ring` | #0B0F16 85%, 흰 90% | 피그마 `remove-badge/*` 변수 없음 (ISS-096) |
| `feature/settings/.../PermissionPage.kt:83,85,90` | #F5A524 삼성 수면, #EE6FA6 볼륨, #2BB3C0 전원 종료 방지 | `art/icon/*`에 없음 |
| `feature/settings/.../PermissionPage.kt:86` `Exact` | #0B6CF0 | 피그마 PL2에 정확한 알람 줄 없음 (ISS-107) |
| `core/ui/.../AlarmBackgrounds.kt:48-59` | 알람 배경 12종 24색(#8EC5EA 등) | 피그마 변수 없음 |
| `feature/settings/.../SplashHandwriting.kt:103` | #171A1F | 쓰는 곳 0(결정 D67 보류) |
| `app/src/main/res/values-night/colors.xml:4` | #0B0F16 | 다크 창 바탕, 대상 아님 |

## 다른 항목

1. **Z1 잠들기 바탕이 라이트예요(피그마는 어두운 밤)**
   - 피그마 값: Z1 `220:1507` `art/sleep/0B0E1E` → `0E0C13` 바탕, 빛 `1E2E66`, `4A2C6E`, `3A2238`, 아래 흐림 #0E0C13 0→92→100%
   - 앱 값: `SleepScreen.kt:97` `backgroundBase` #F2F4F9, `:64` 빛 #2B3F8C/#4A2F7A/#1F4C6E 45%, `:134` 아래 흐림 `backgroundBase`
   - 같은 기존 이슈: 없음
   - 심각도 제안: medium
2. **Z1 타일 16개 그림 색이 피그마와 전혀 달라요**
   - 피그마 값: 타일마다 바탕 `art/sleep-thumb/*` 2색 + 얼룩 `art/shader/*` 3색(예: 빗소리 #1B2A4A→#2E6F8E, #7FB8E6/#B39DDB/#3FA7A0), 아래 그림자 #0A0D1A 0→65%
   - 앱 값: `SleepTracks.kt:23-53` 팔레트(빗소리 #3E6E9A/#2C7A86/#9DB4E0)를 검정과 섞음, 아래 그림자 검정 60% (`SleepScreen.kt:222, 266`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: medium
3. **Z2 재생 화면 바탕과 빛 색이 달라요**
   - 피그마 값: `220:3350` #2E6F8E → #1B2A4A → #090D18, 빛 #7FB8E6, #3FA7A0, #B39DDB, 숨 #A0CDF0
   - 앱 값: `SleepPlayerScreen.kt:121, 130, 201-203` 팔레트 섞어 만듦(#090D18만 같음)
   - 같은 기존 이슈: 없음
   - 심각도 제안: medium
4. **S1 미션 섬네일 4개가 그라데이션이에요(피그마는 단색)**
   - 피그마 값: `1168:17780` #6BB1F1, `1168:17790` #BCA1F1, `1168:17800` #F5AB74, `1171:17778` #67CDB6
   - 앱 값: `mission_thumb_drop_words.xml:12-13` #8CCBFA→#4A97E8, `pop_quiz` #D4BDF7→#A486EC, `quick_math` #FBC796→#F08F52, `shake_shake` #8EE3CF 그라데이션, 흰 덧칠 45~75%
   - 같은 기존 이슈: ISS-111(drawable 색 박힘)과 겹침
   - 심각도 제안: low
5. **미루기 버튼에 알약 칠이 없어요**
   - 피그마 값: D0 `1578:12707` `button/snooze-bg` #191B1E 10%, 208x60 / 밤 `1578:12710` `button/snooze-bg-night` 흰 20%
   - 앱 값: `RingScreens.kt:246-251` 글자 버튼(`textBody`)만
   - 같은 기존 이슈: 없음
   - 심각도 제안: medium
6. **W1 해제 완료 뒤 막 진하기가 달라요**
   - 피그마 값: `269:9535` 등 6장 `fixed/black` 100%(하늘이 안 보임)
   - 앱 값: `MorningFixedColors.kt:11,14` 45%, 60%
   - 같은 기존 이슈: 없음
   - 심각도 제안: low (피그마 확인 필요)
7. **O2-2 폰 속 알람 화면 색이 달라요**
   - 피그마 값: `I1517:20538;632:6966` `art/system/F2555A` → `B3242A` 빨강
   - 앱 값: `FirstRunMotion.kt:335` 하늘 `sky2 → sky5 → backgroundBase`
   - 같은 기존 이슈: ISS-082로 바꾼 것(피그마가 최종이라 다름)
   - 심각도 제안: low
8. **미션 확인 키 아이콘 색이 달라요**
   - 피그마 값: `mission/on-confirm` #14202E
   - 앱 값: `MissionColors.kt:77` #0A0D15
   - 같은 기존 이슈: 없음
   - 심각도 제안: low
9. **미션 지우기 키 눌림 진하기가 달라요**
   - 피그마 값: `mission/key-delete-pressed-bg` 흰 14%
   - 앱 값: `FillPressed` 18% (`QuickMathScreen.kt:169`, `MissionParts.kt:182`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: low
10. **미션 확인 키 눌림 칠이 없어요**
   - 피그마 값: `mission/key-confirm-pressed-bg` 흰 80%
   - 앱 값: 눌러도 흰 100% 그대로 (`QuickMathScreen.kt:167-169`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: low
11. **M2 Pop Quiz 빛 덩어리 진하기가 달라요**
   - 피그마 값: `345:7162~7164` `art/ambient/*` 100%(투명도 없는 변수)
   - 앱 값: `MissionColors.kt:31` 55/38/35%
   - 같은 기존 이슈: 없음
   - 심각도 제안: low (피그마 확인 필요)

참고: 변수 판정 `다름` 101개 중 93개는 위 1~3번(잠들기 Z1, Z2) 한 덩어리예요. 앱이 팔레트로 그림을 만드는 방식이라 고칠 때는 `SleepTracks.kt` 팔레트와 그리기 함수를 피그마 변수로 바꾸는 한 일로 묶으면 돼요.

## 피그마 확인 필요

1. **M2 Pop Quiz 보기 4칸이 흰 칠에 흰 글자예요**(글이 안 보여요). `373:7670`, `373:7672`, `373:7674`, `373:7676` 인스턴스 칠 `fixed/white` 100%, 안 `답` 글도 `fixed/white`. 앱은 흰 10% 칠에 흰 글이에요.
2. **W1 해제 완료 막이 검정 100%**예요(`269:9535` 등 6장). 하늘이 전혀 안 보여서 투명도가 빠진 것 같아요. 앱은 45%, 60%.
3. **권한 줄 아이콘 받침 색이 장마다 달라요.** PL2-1 `I1418:14803;1418:14782;729:7057` 전체 화면 알림은 `art/icon/6D7CF2`인데 H2-11 `I1702:32030;1418:14782;729:7057`은 `art/icon/3FA9F5`예요. 다른 앱 위에 표시도 `4C8DF0`(4곳)과 `9B7BEA`(2곳), 알림도 `F2675A`(4곳)와 `34C17A`(4곳)로 나뉘어요. 앱은 PL2 쪽(`PermissionPage.kt:81-90`)과 같아요.
4. (참고) M2 빛 덩어리는 다른 미션과 달리 투명도 없는 `art/ambient/*` 100%를 써요. 의도인지 확인이 필요해요.
