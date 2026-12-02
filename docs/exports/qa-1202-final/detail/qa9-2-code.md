# [QA 9] 2차 재대조: 코드 (12-02, 앱 HEAD e408d395, 고친 커밋 765b69ac [개발 42], f27544bc [개발 43])

## 수
| 본 수 | 같음 | 다름 |
|---|---|---|
| 24 | 23 | 1 |

- 기준: 피그마 `MazZLYfaQndMh9AxlRcz2v`(읽기만), 탭 움직임은 확정 견본 `docs/exports/tsk-327-motion/index.html` #c4.
- 경로 줄임: `DS` = `core/designsystem/src/main/kotlin/com/lumian/morningup/core/designsystem/`, `ED` = `feature/edit/src/main/kotlin/com/lumian/morningup/feature/edit/`, `ST` = `feature/settings/src/main/kotlin/com/lumian/morningup/feature/settings/`
- 피그마 이징 이름과 곡선: EASE_OUT = cubic-bezier(0, 0, .58, 1), EASE_IN = (.42, 0, 1, 1), EASE_IN_AND_OUT = (.42, 0, .58, 1). 앱 `MorningMotion.EaseOut/EaseIn/EaseInOut`(`DS/motion/MorningMotion.kt:46-52`)과 `MissionExample.kt:130-132`가 이 값 그대로예요.

## 결과표
| 항목 | 피그마 값 | 앱 값(파일:줄) | 판정 | ISS/TSK |
|---|---|---|---|---|
| 1. 미션 칸 높이 | `size/mission-slot-h` 64, FIXED (S0 인스턴스 1702:21514 등) | `Modifier.weight(1f).height(sizeMissionSlotH)` 64 (`ED/EditMissionSlots.kt:86`, 토큰 `DS/theme/MorningTokens.kt:206`) | 같음 | ISS-096 |
| 1. 미션 칸 폭 | 인스턴스 가로 FILL(줄 280을 4칸, 사이 8) | weight(1f), 사이 space8 (`ED/EditMissionSlots.kt:80,86`) | 같음 | ISS-096 |
| 2. 아래 탭 말풍선 모서리 | `radius/chip` 10 (285:7033) | `RoundedCornerShape(radiusChip)` (`DS/component/MorningBottomNav.kt:156`) | 같음 | ISS-103 |
| 2. 권한 시트 배터리 안내 모서리 | `radius/chip` 10 (1418:14793) | `NoteCorner = radiusChip` (`ST/PermissionStepSheet.kt:76,346`) | 같음 | ISS-103 |
| 3. 퀴즈 분야 칩 모양 | Day Chip(Selected/Default 변형), 36 높이, 고름 primary/subtle + 1 primary/default + Body/Small Strong primary/text, 안 고름 background/raised + Body/Small text/tertiary + 칸 0.5 | `MorningDayChip` (`DS/component/MorningDayChip.kt:46-78`), `ED/MissionPickPage.kt:325` | 같음 | ISS-128 |
| 3. 퀴즈 분야 줄 배치 | `chips`(1290:29305) 세로 2줄, 줄 사이 8, 한 줄 4개 사이 8. 순서 전체, 경제 용어, 사회 용어, 국사 / 세계사, 과학 용어, 인물, 사회 이슈 | `chunked(4)`, 줄 사이, 칸 사이 space8, 순서 `null + QuizCategory.entries`(Economy…Issues) (`ED/MissionPickPage.kt:317-345`) | 같음 | ISS-128 |
| 3. 퀴즈 분야 칩 폭 | 칩 72 **FIXED**(줄 312 = 4×72 + 3×8) | `Modifier.weight(1f)`로 줄 폭을 나눔 (`ED/MissionPickPage.kt:340`). 360 폭에서만 72, 넓은 폰에서 더 넓어짐 | 다름 | ISS-128 |
| 4. 탭 알약 앞 끝 | 220ms cubic-bezier(.2, .8, .2, 1) | `tween(220, CubicBezierEasing(.2f, .8f, .2f, 1f))` (`DS/component/MorningTabChip.kt:110,147-148`, `DS/motion/MorningMotion.kt:58,61`) | 같음 | ISS-137, TSK-435 |
| 4. 탭 알약 뒤 끝 스프링 | 강도 400, 감쇠 30(질량 1) → 감쇠비 30/(2×√400) = 0.75. 견본 `--sp-gentle` linear() 40점이 k400 c30 계산값과 소수 셋째 자리까지 일치 | `spring(dampingRatio 0.75, stiffness 400)` = ControlGlide (`MorningTabChip.kt:151-152`, `MorningMotion.kt:37`) | 같음 | ISS-137, TSK-435 |
| 4. 탭 알약 뒤 끝 늦춤 | 60ms | `delay(60)` 뒤 출발 (`MorningTabChip.kt:111-113`) | 같음 | ISS-137 |
| 4. 탭 글자색 | 200ms cubic-bezier(.2, 0, 0, 1) | `tween(200, ControlEasing (.2, 0, 0, 1))` (`MorningTabChip.kt:170-174`) | 같음 | ISS-137 |
| 4. T6 자주 묻는 질문에 쓰임 | 탭 칩 줄 | `MorningTabChipRow` (`ST/InfoPages.kt:195`) | 같음 | TSK-435 |
| 4. S5-2 알람음에 쓰임 | 탭 칩 줄 | `MorningTabChipRow` (`ED/SoundPage.kt:157`) | 같음 | TSK-435 |
| 5. 홈 해/달 떠오름 | 2.4초 EASE_IN_AND_OUT | `RISE_MILLIS = 2_400`, `MorningMotion.EaseInOut` (.42, 0, .58, 1) 한 번 (`core/ui/.../HomeSkyScene.kt:117,166`) | 같음 | ISS-138 |
| 5. 홈 해/달 둥실 | 3.5초 EASE_IN_AND_OUT 반복 | `FLOAT_MILLIS = 3_500`, EaseInOut, 왕복 반복 (`HomeSkyScene.kt:118,221`) | 같음 | ISS-138 |
| 6. P6 화면 | 0→250 ease-out, 3700→4000 ease-in (1504:12501) | `LoopKey(0, EaseOut)…(3700, EaseIn)` (`ST/PowerGuardSheet.kt:179-185`) | 같음 | TSK-437 |
| 6. P6 페이지 | 1250→1650 0→-248 ease-in-out (1504:12502) | `LoopKey(1250, EaseInOut)→1650`, 이동 `-ScreenWidth(248) × page` (`PowerGuardSheet.kt:193-199,236`) | 같음 | TSK-437 |
| 6. P6 press | 950→1100 ease-out (1504:12510) | `LoopKey(950, EaseOut)→1100` (`PowerGuardSheet.kt:186-192`) | 같음 | TSK-437 |
| 6. P6 스위치 | 2450→2650 ease-out (1504:12551) | `LoopKey(2450, EaseOut)→2650` (`PowerGuardSheet.kt:200-206`) | 같음 | TSK-437 |
| 6. P6 tap 1 | 550: 이동 (20,36)→0 550→900 out, 투명 0→0.2 550→700 out, 0.2→0 1250→1500 out, 크기 1→0.8 950→1050 out, 0.8→1 1050→1300 out (1504:12521) | `tapState(start 550, press 950)`: +150, +700, +950, +350, press+100, +350 모두 EaseOut (`PowerGuardSheet.kt:207,254-279`) | 같음 | TSK-437 |
| 6. P6 tap 2 | 1950 기준 같은 틀(1504:12556): 2100, 2300, 2650, 2900, 크기 2350→2450→2700 | `tapState(start 1950, press 2350)` (`PowerGuardSheet.kt:208`) | 같음 | TSK-437 |
| 7. 단어 받기 처음 열 때 페이드 | 0~0.25초 EASE_OUT (1696:8246) | `Animatable` 0→1 `tween(250, FigmaEaseOut (0, 0, .58, 1))` 한 번 (`ED/MissionExample.kt:96-97,100`) | 같음 | ISS-123 |
| 7. 단어 받기 반복 때 | 깜빡임 없음(사용자 결정 12-02) | DropWords는 `firstShow.value`만 써서 바퀴 경계 페이드, 끝 0.3초 사라짐 둘 다 안 탐 (`MissionExample.kt:98-104`) | 같음 | ISS-123 |
| 8. TSK-437 나머지 16곳 | 1차 같음 | 두 커밋이 바꾼 슬롯 파일은 `MissionExample.kt`(DropWords 분기만, 다른 미션은 `now < 0.25`/끝 0.3초 분기 그대로)와 `PowerGuardSheet.kt`(P6 자체)뿐. `MotionSheets.kt`, `PermissionMotions.kt`, 공용 `FigmaEase*`, `MorningMotion.EaseInOut`은 안 바뀜 | 같음(안 깨짐) | TSK-437 |

## 다름

1. **퀴즈 분야 칩 폭이 넓은 폰에서 72보다 넓어져요**
   - 증상: 칩이 줄 폭을 4로 나눠 늘어나서 360 폭 폰에서만 72이고, S24+처럼 넓은 폰에서는 칩이 더 넓어져요.
   - 근거: 피그마 S1-6A `chips`(1290:29305) 안 Day Chip 8개 모두 `layoutSizingHorizontal = FIXED`, 72×36. 앱은 `Modifier.weight(1f)`(`ED/MissionPickPage.kt:340`)이고 `MorningDayChip`의 `size(36)`은 weight 폭에 눌려 늘어나요.
   - 고칠 방향: `weight(1f)` 대신 `width(72)`(또는 Day Chip 폭 그대로)로 두고 줄은 왼쪽부터 놓기. 심각도 낮음.

## 참고 (판정에 안 넣음)
- 탭 알약 모양: 견본 A안은 칠한 바탕 알약이지만, 앱 Tab Chip은 ISS-091 테두리선 버튼형이라 고른 칸의 `primary/default` 1.5 선이 알약처럼 옮겨 가요. 움직임 값(시간, 곡선, 스프링, 늦춤)은 견본과 같아요.
- 견본 CSS는 뒤 끝 스프링을 500ms에서 끊지만 앱 스프링은 끝까지 가라앉아요. 500ms 때 남은 차이가 0.001 이하라 눈으로 차이 없어요.
- 하단 탭은 Leader 결정(색만)대로 알약 없음, 개발 42는 말풍선 모서리만 바꿈.
