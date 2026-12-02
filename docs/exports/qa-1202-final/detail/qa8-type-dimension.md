# [QA 8-2] 글자, 간격, 라운드, 크기 변수 (TSK-445, 12-02)

**같음 154개, 다름 46개** (앱에 없음 13개, 대상 아님 13개)
- 같음 중 '같음(숫자로 씀)'(값은 맞지만 토큰을 안 씀): 표 항목 46개 + 간격 숫자 76곳
- 기준: 피그마 `MazZLYfaQndMh9AxlRcz2v` 라이트, 앱은 HEAD `d2430f24` 사본(`scratchpad/head`). 피그마가 최종이에요.
- 경로 줄임: `ds/` = `core/designsystem/src/main/kotlin/com/lumian/morningup/core/designsystem/`, `f/<모듈>/` = `feature/<모듈>/src/main/kotlin/com/lumian/morningup/feature/<모듈>/`

## 한눈에 보기

| 구역 | 같음 | 다름 | 앱에 없음 | 대상 아님 |
|---|---|---|---|---|
| 1 글자 스타일 31개 | 16 | 9 | 3 | 3 |
| 2 Typography 변수 45개 | 40 | 0 | 2 | 3 |
| 3 Dimension 변수 86개 | 65 | 9 | 8 | 4 |
| 4 화면 코드의 스타일 밖 글자 | 20 | 20 | 0 | 1 |
| 5 숫자로 박은 모서리 | 11 | 2 | 0 | 2 |
| 6 숫자로 박은 간격, 크기 | 2 | 6 | 0 | 0 |
| 합계 | 154 | 46 | 13 | 13 |

핵심:
- 앱 글자 토큰은 15개뿐이에요(`MorningTokens.kt:233-249`). 그 15개는 값이 모두 같아요(ISS-085 Body/Large는 HEAD에서 16/24로 고쳐짐). 나머지 16개 스타일(Mission/*, Example/*, Control/Value, Badge/Plus, Headline/Number Muted 등)은 토큰이 없어서 화면마다 `.copy()`로 흉내 내고, 그 과정에서 **자간이 남거나(-1%, -2%) 굵기가 틀려요**.
- 피그마 Mission/Problem, Mission/Count, 예제 글자는 **ExtraBold(800)** 예요. 앱 `res/font`에는 Regular, Medium, SemiBold, Bold 4개뿐이라 ExtraBold를 그릴 수 없어요. ISS-104는 "앱에서 ExtraBold를 빼자"였지만, 피그마가 최종이므로 **글꼴 파일을 넣는 쪽**이 맞아요.
- 라운드 토큰 6개는 HEAD에서 피그마 값(20/12/12/10/6/999)과 같아요(ISS-084 해결). 앱 Dimension 토큰은 86개 중 35개만 있고, 나머지는 숫자로 쓰고 있어요.

---

## 1. 글자 스타일 31개

앱 토큰: `ds/theme/MorningTokens.kt` (자간은 % 단위. 피그마 px ÷ 글자 크기와 같음), 글꼴 `ds/theme/MorningTypography.kt:15-20`

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| Display/Large | Pretendard SemiBold 72/80, -1.44 (S:89cc1d4da7) | SemiBold 72/80, -2% (`ds/theme/MorningTokens.kt:234`) | 같음 |
| Display/Large 12h | SemiBold 64/80, -1.28 (S:a051c2a081) | SemiBold 64/80, -2% (`MorningTokens.kt:235`) | 같음 |
| Display/Medium | SemiBold 40/48, -0.8 (S:a2fea02320) | SemiBold 40/48, -2% (`MorningTokens.kt:236`) | 같음 |
| Display/Medium Muted | Regular 40/48, -0.8 (S:eebff98ef0) | Regular 40/48, -2% (`MorningTokens.kt:237`) | 같음 |
| Headline/Number | SemiBold 28/36, -0.56 (S:c3d425c776) | SemiBold 28/36, -2% (`MorningTokens.kt:238`) | 같음 |
| Headline/Large | Bold 24/32, -0.48 (S:1198fc3b9d) | Bold 24/32, -2% (`MorningTokens.kt:239`) | 같음 |
| Title/Large | SemiBold 20/28, -0.2 (S:d68c1d482d) | SemiBold 20/28, -1% (`MorningTokens.kt:240`) | 같음 |
| Title/Medium | SemiBold 16/24, -0.16 (S:a589dc1187) | SemiBold 16/24, -1% (`MorningTokens.kt:241`) | 같음 |
| Body/Large | Medium 16/24, 0 (S:38766df350) | Medium 16/24, 0 (`MorningTokens.kt:242`) | 같음 (ISS-085 해결) |
| Body/Medium | Medium 14/20, 0 (S:181e52a0dc) | `MorningTokens.kt:243` | 같음 |
| Body/Medium Strong | SemiBold 14/20, 0 (S:a3e4e51122) | `MorningTokens.kt:244` | 같음 |
| Body/Small | Medium 13/18, 0 (S:f9282b0a38) | `MorningTokens.kt:245` | 같음 |
| Body/Small Strong | SemiBold 13/18, 0 (S:61c1841608) | `MorningTokens.kt:246` | 같음 |
| Caption/Medium | Medium 12/16, 0 (S:7de7f28c40) | `MorningTokens.kt:247` | 같음 |
| Caption/Strong | SemiBold 12/16, 0 (S:25777831a6) | `MorningTokens.kt:248` | 같음 |
| Control/Value | SemiBold 15/24, -0.15 (S:72c51c434d, Count Stepper `1257:29061`) | titleMedium.copy(15sp, -0.15sp) → SemiBold 15/24 (`ds/component/MorningValueSwitchRow.kt:145-147,170-171`) | 같음(숫자로 씀) |
| Headline/Number Muted | Regular 28/36, -0.56 (S:663aa5bef1). 드럼롤 오전/오후 위아래 줄 (`1690:8226`) | 토큰 없음. 오전/오후 칸도 Display/Medium(Muted) 40을 씀 (`f/edit/EditScreen.kt:464-470` → `ds/component/MorningWheelPicker.kt:163`) | 앱에 없음 |
| Badge/Plus | **Cal Sans** Regular 11/14, 0 (S:5f270aa2c7, `1305:22787`) | Pretendard Normal 11/14 (`ds/component/MorningPlusLabel.kt:44-49`), Cal Sans 글꼴 파일 없음 | 다름 (ISS-109) |
| Mission/Word | Bold 20/28, **0** (S:8a095713c8, `383:7648`) | titleLarge.copy(Bold) → Bold 20/28, **-1%** (`f/mission/MissionParts.kt:95`) | 다름 |
| Mission/Label | Bold 24/32, **0** (S:bdb5c71464). 미션 위 상태 글 `373:7575`, 흔들기 안내 `1583:38368`, 입력칸 값(화면 인스턴스 전부) `373:7661` | headlineLarge 계열 Bold 24/32, **-2%** (`f/mission/MissionFrame.kt:166-170`, `f/mission/ShakeShakeContent.kt:208-211`, `f/mission/MissionParts.kt:100`) | 다름 (ISS-105) |
| Mission/Key | SemiBold 24/**32**, **0** (S:7e749811c4, `373:7597`) | headlineNumber.copy(24sp) → SemiBold 24/**36**, **-2%** (`f/mission/MissionParts.kt:88-91`) | 다름 (ISS-105) |
| Mission/Problem | **ExtraBold** 40/48, **0** (S:85063a76ab, `351:10574`) | displayMedium.copy(Bold) → **Bold** 40/48, **-2%** (`f/mission/QuickMathScreen.kt:116`) | 다름 (ISS-104) |
| Mission/Count | **ExtraBold** 120/120, **0** (S:2c122c4e21, `1583:38340`) | displayLarge.copy(120, 120, Bold) → **Bold**, **-2%** (`f/mission/ShakeShakeContent.kt:144-148`) | 다름 (ISS-104) |
| Mission/Hint | SemiBold 16/**18**, **0** (S:a976ddff47, `1583:38341`) | titleMedium.copy(16) → SemiBold 16/**24**, **-1%** (`f/mission/ShakeShakeContent.kt:162`) | 다름 |
| Mission/Input Large | Bold 28/36, 0 (S:3d80e0cb74, 부품 원본 `373:7610`) | (화면 인스턴스는 모두 Mission/Label로 덮어써서 앱도 24) | 대상 아님(부품 원본에만 있음, 피그마 확인 필요) |
| System/Keyboard Key | Regular 19/23 (S:3e780e5b24) | 시스템 키보드 | 대상 아님(시스템 키보드) |
| System/Keyboard Small | Regular 14/17 (S:5e74d8f414) | 시스템 키보드 | 대상 아님(시스템 키보드) |
| Example/Word | Bold 18/**AUTO**, **0** (S:a3b3407b66, `1696:8248`) | titleMedium.copy(18, Bold) → Bold 18/**24**, **-1%** (`f/edit/MissionExample.kt:269`) | 다름 |
| Example/Answer | **ExtraBold 22**/AUTO, 0 (S:b34e87594c, `1696:8251`) | bodyMediumStrong **SemiBold 14/20** (`f/edit/MissionExample.kt:162-164`) | 다름 |
| Example/Button | Bold 17/22 (S:2ab5a988cc, S1-8A 좀비모드 예제 `1511:13630`) | 좀비모드 설명 시트에 예제 칸이 없음 (`f/edit/CrazyModeCard.kt:146-163`) | 앱에 없음 |
| Example/Button Small | Bold 15/22 (S:5fd1b43685, S1-9A 캐치미 예제 `1511:14561`) | 캐치미 예제 칸 없음 | 앱에 없음 |

## 2. Typography 변수 (`VariableCollectionId:1640:20219`, 45개)

앱에는 변수 층이 없고 값이 글자 토큰(구역 1)에 녹아 있어요. 값이 앱 어딘가에 같은 뜻으로 있으면 같음으로 봤어요.

| 항목 | 피그마 값 | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| font/family/pretendard | Pretendard | `ds/theme/MorningTypography.kt:15-20` + `res/font/pretendard_*.ttf` 4개 | 같음 |
| font/family/cal-sans | Cal Sans | 글꼴 파일 없음 (`ds/component/MorningPlusLabel.kt:45`) | 앱에 없음 (ISS-109) |
| font/weight/regular, medium, semibold, bold (4) | 400, 500, 600, 700 | `MorningTypography.kt:16-19,22-27` | 같음 ×4 |
| font/weight/extrabold | 800 | 글꼴 파일 없음, `FontWeightToken`에도 없음 (`MorningTokens.kt:9`) | 앱에 없음 |
| font/size/24, 28, 16, 14, 13, 12, 40, 72, 64, 20 (10) | 같은 값 | `MorningTokens.kt:234-248` | 같음 ×10 |
| font/size/120 | 120 | `f/mission/ShakeShakeContent.kt:64` | 같음(숫자로 씀) |
| font/size/11 | 11 | `ds/component/MorningPlusLabel.kt:47`, `f/settings/SubscribePage.kt:294` | 같음(숫자로 씀) |
| font/size/15 | 15 | `ds/component/MorningValueSwitchRow.kt:170`, `f/edit/FirstRunJukebox.kt:316` | 같음(숫자로 씀) |
| font/size/17 | 17 | `f/edit/FirstRunJukebox.kt:315` | 같음(숫자로 씀) |
| font/size/19 | 19 | 시스템 키보드 | 대상 아님 |
| font/line-height/32, 36, 24, 20, 18, 16, 48, 80, 28 (9) | 같은 값 | `MorningTokens.kt:234-248` | 같음 ×9 |
| font/line-height/120 | 120 | `f/mission/ShakeShakeContent.kt:146` | 같음(숫자로 씀) |
| font/line-height/14 | 14 | `ds/component/MorningPlusLabel.kt:48` | 같음(숫자로 씀) |
| font/line-height/22 | 22 | `f/settings/SubscribePage.kt:164,173`, `f/settings/SubscriptionBanner.kt:120` | 같음(숫자로 씀) |
| font/line-height/23, 17 (2) | 23, 17 | 시스템 키보드 | 대상 아님 ×2 |
| font/letter-spacing/-0-48, -0-56, -0-16, 0, -0-8, -1-44, -1-28, -0-2 (8) | 각 스타일 크기의 -2%, -1%, 0 | `MorningTokens.kt:234-248` (% 단위로 같은 값) | 같음 ×8 |
| font/letter-spacing/-0-15 | -0.15 | `ds/component/MorningValueSwitchRow.kt:171` | 같음(숫자로 씀) |

## 3. Dimension 변수 (`VariableCollectionId:77:41`, 86개)

앱 토큰: `ds/theme/MorningTokens.kt:194-230` (35개), `ds/theme/MorningDimens.kt`

| 항목 | 피그마 값 | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| space/4, 8, 12, 16, 20, 24, 32, 40, 48 (9) | 같은 값 | `MorningTokens.kt:195-203` | 같음 ×9 |
| layout/screen-margin, card-gap, card-padding (3) | →space/16, 12, 24 | 16, 12, 24 (`MorningTokens.kt:204-206`) | 같음 ×3 |
| layout/header-top | 72 | `MorningTokens.kt:207` | 같음 |
| radius/card, tile, button, chip, checkbox, full (6) | →20, 12, 12, 10, 6 / 999 | 20, 12, 12, 10, 6, 999 (`MorningTokens.kt:208-213`) | 같음 ×6 (ISS-084 해결) |
| size/row 36, button 48, chip 36, icon-box 40, checkbox 20, switch-w 48, switch-h 28, switch-sm-w 36, switch-sm-h 20, button-lg 56, switch-inset 3, button-circle 112, row-plain 44 (13) | 같은 값 | `MorningTokens.kt:214-226` | 같음 ×13 |
| icon/sm 16, md 20, lg 24 (3) | 같은 값 | `MorningTokens.kt:227-229` | 같음 ×3 |
| size/switch-knob 22, switch-sm-knob 14 (2) | 22, 14 | 높이 - inset×2로 계산 (`ds/component/MorningToggle.kt:81`) | 같음(숫자로 씀) ×2 |
| size/switch-mark-w | →stroke/1-5 (1.5) | `ds/component/MorningToggle.kt:50` | 같음(숫자로 씀) |
| size/switch-mark-h 8, switch-sm-mark-h 6 (2) | 8, 6 | `ds/component/MorningToggle.kt:45-46` | 같음(숫자로 씀) ×2 |
| space/2, space/6 (2) | 2, 6 | 예: `f/settings/SubscribePage.kt:167-168` | 같음(숫자로 씀) ×2 |
| space/28 | 28 | `f/mission/DropWordsContent.kt:56,59` | 같음(숫자로 씀) |
| radius/8, radius/16 (2) | 8, 16 | `f/settings/MotionSheets.kt:390,414`, `f/settings/PowerGuardSheet.kt:63,255` | 같음(숫자로 씀) ×2 |
| radius/20, 12, 10, 6 (기본값 4) | 20, 12, 10, 6 | 별칭을 풀어 같은 값 (`MorningTokens.kt:208-212`) | 같음 ×4 |
| stroke/1, 1-5, 2 (3) | 1, 1.5, 2 | `f/mission/MissionParts.kt:105-106`, `ds/component/MorningToggle.kt:50` | 같음(숫자로 씀) ×3 |
| opacity/0, 40, 50, 60, 70, 80, 90 (7) | 0~90 | 토큰 없음. 앱은 0.05, 0.06, 0.10, 0.14, 0.15, 0.18, 0.22, 0.24, 0.30, 0.45, 0.85, 0.88처럼 피그마에 없는 투명도도 숫자로 씀 | 앱에 없음 ×7 |
| size/row-tall | 54 | `f/edit/CrazyModeCard.kt:48`, `f/settings/SettingsScreen.kt:58` | 같음(숫자로 씀) |
| size/mission-key-h | 56 | `f/mission/MissionParts.kt:49`, `f/mission/QuickMathScreen.kt:61` | 같음(숫자로 씀) |
| size/permission-row-h | 64 | `f/settings/PermissionPage.kt:71` | 같음(숫자로 씀) |
| size/mission-slot-h | 64 | 칸 폭을 나눈 정사각형 (`f/edit/EditMissionSlots.kt:87`), 64 고정 아님 | 다름 |
| effect/blur/12, 20, 3, offset/0, 2, 4, 1, spread/0 (8) | 같은 값 | `ds/theme/MorningTokens.kt:253-255` | 같음 ×8 |
| effect/blur/60, 100, 4 (3) | 60, 100, 4 | 그림자, 하늘 구성 몫 | 대상 아님 ×3 |
| size/drumroll-row | 64 | `ds/component/MorningWheelPicker.kt:49` | 같음(숫자로 씀) |
| size/drumroll-ampm-w | **76** (`1690:8226`) | **96** (`f/edit/EditScreen.kt:73`) | 다름 |
| size/drumroll-number-w | **60** (`1690:8233`) | **72** (`f/edit/EditScreen.kt:74`) | 다름 |
| size/drumroll-colon-w | **28** (`1690:8247`) | **24** (`f/edit/EditScreen.kt:75`) | 다름 |
| size/drumroll-w | **328** | 96+72+24+72 = **264** (`f/edit/EditScreen.kt:73-75`) | 다름 |
| size/example-w | 312 | 시트 폭 가득(고정값 없음) | 대상 아님 |
| size/example-h | **184** (수학, 단어 `I1515:23310` 부모 example box) | **160** (흔들기 216) (`f/edit/MissionPickPage.kt:378-379`) | 다름 (ISS-116) |
| size/example-field-h | 98 | 따로 없음(weight로 나눔, `f/edit/MissionExample.kt:271`) | 앱에 없음 |
| size/example-answer-w | **160** (예제 답 칸) | 폭 가득 (`f/edit/MissionExample.kt:154`) | 다름 |
| size/example-answer-h | **48** | **40** (`f/edit/MissionExample.kt:155`) | 다름 |
| size/caret-w | 2 | `f/mission/MissionParts.kt:107` | 같음(숫자로 씀) |
| size/caret-h | **22** (화면 인스턴스는 28, `373:7661`) | **24** (`f/mission/MissionParts.kt:108`) | 다름 (피그마 확인 필요) |

## 4. 화면 코드의 스타일 밖 글자 (`.copy()`, 새 `TextStyle`)

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| 미션 위 상태 글 | Mission/Label Bold 24/32, 0 (`373:7575`) | Bold 24/32, -2% (`f/mission/MissionFrame.kt:166-170`) | 다름 |
| 흔들기 안내 장면 글 | Mission/Label (`1583:38368`) | Bold 24/32, -2% (`f/mission/ShakeShakeContent.kt:208-211`) | 다름 |
| 흔들기 남은 횟수 | Mission/Count ExtraBold 120/120, 0 (`1583:38340`) | Bold 120/120, -2% (`f/mission/ShakeShakeContent.kt:144-148`) | 다름 |
| 흔들기 아래 안내 | Mission/Hint SemiBold 16/18, 0 (`1583:38341`) | SemiBold 16/24, -1% (`f/mission/ShakeShakeContent.kt:162`) | 다름 |
| 암산 문제 | Mission/Problem ExtraBold 40/48, 0 (`351:10574`) | Bold 40/48, -2% (`f/mission/QuickMathScreen.kt:116`) | 다름 |
| 미션 키 글자 | Mission/Key SemiBold 24/32, 0 (`373:7597`) | SemiBold 24/36, -2% (`f/mission/MissionParts.kt:88-91`), 6열은 22 (`f/mission/DropWordsContent.kt:68,237`) | 다름 |
| 흘러가는 단어 | Mission/Word Bold 20/28, 0 (`383:7648`) | -1% (`f/mission/MissionParts.kt:95`) | 다름 |
| 미션 입력칸 값 | Mission/Label Bold 24/32, 0 (`373:7661`) | headlineLarge, -2% (`f/mission/MissionParts.kt:100,143`) | 다름 |
| 퀴즈 문제 | **ExtraBold** 24/135%, 0 (`341:7654`, 스타일 없음) | Bold 24/32.4, -2% (`f/mission/MissionParts.kt:78-82`) | 다름 (ISS-104) |
| 퀴즈 분야 | SemiBold **15**/130%, 0 (`341:7653`) | titleMedium SemiBold 16/24, -1% (`f/mission/PopQuizContent.kt:113`) | 다름 |
| 퀴즈 답 줄 글 | SemiBold **18**/AUTO, 0 (`393:7933`, `373:7670`) | titleLarge SemiBold 20/28, -1% (`f/mission/PopQuizContent.kt:214`) | 다름 (ISS-105) |
| 퀴즈 오답 '틀렸어요' | Bold 28/AUTO, 0 (`494:8244`) | Bold 28/32, -2% (`f/mission/PopQuizContent.kt:171`) | 다름 |
| 퀴즈 오답 아래 글 | Medium **15**/AUTO (`494:8245`) | Medium 16/20 (`f/mission/PopQuizContent.kt:145,177`) | 다름 |
| 미션 원형 타이머 초 | Bold 14/AUTO (`373:7556`) | Bold 14/16 (`f/mission/MissionFrame.kt:306,365-368`) | 같음(숫자로 씀) |
| `MissionText.hint` | (쓰는 곳 없음) | `f/mission/MissionParts.kt:74` | 대상 아님(쓰지 않는 코드) |
| 미션 예제 암산 문제 | **ExtraBold 32/40** (`I1515:23310;1507:27`) | headlineLarge Bold 24/32, -2% (`f/edit/MissionExample.kt:136`) | 다름 |
| 미션 예제 답 칸 글 | ExtraBold 24/AUTO (`I1515:23310;1507:29`), Example/Answer ExtraBold 22 (`1696:8251`) | SemiBold 14/20 (`f/edit/MissionExample.kt:164`) | 다름 |
| 미션 예제 퀴즈 문제 | **ExtraBold 22**/AUTO (`1290:29292`) | titleMedium SemiBold 16/24 (`f/edit/MissionExample.kt:195`) | 다름 |
| 미션 예제 퀴즈 보기 | **Bold 15**/AUTO (`1290:29295`) | SemiBold 14/20 (`f/edit/MissionExample.kt:222`) | 다름 |
| 미션 예제 흐르는 단어 | Example/Word Bold 18/AUTO, 0 (`1696:8248`) | Bold 18/24, -1% (`f/edit/MissionExample.kt:269`) | 다름 |
| 미션 예제 흔들기 '0 / 1' | **ExtraBold 20**/AUTO (`I1515:23319;1507:79`) | titleMedium SemiBold 16/24 (`f/edit/MissionExample.kt:359`) | 다름 |
| 드럼롤 오전/오후 | 가운데 Headline/Number 28/36, 위아래 Headline/Number Muted 28/36 (`1690:8226`) | Display/Medium(Muted) 40/48 (`f/edit/EditScreen.kt:464-470`, `ds/component/MorningWheelPicker.kt:163`) | 다름 |
| 구독 큰 제목 | Bold 26/36, -2% (`1455:34023`, 스타일 없음) | `f/settings/SubscribePage.kt:110-115` | 같음(숫자로 씀) |
| 구독 월 구독 | SemiBold 15/22 (`1478:12415`) | `f/settings/SubscribePage.kt:161-165` | 같음(숫자로 씀) |
| 구독 '첫 달' | SemiBold 16/22, 0 (`1478:12417`) | `f/settings/SubscribePage.kt:173` | 같음(숫자로 씀) |
| 구독 가격 | Bold 36/44, -2% (`1478:12418`) | `f/settings/SubscribePage.kt:179-184` | 같음(숫자로 씀) |
| 구독 체험 배지 | Bold 13/18 (`1455:34037`) | `f/settings/SubscribePage.kt:204` | 같음(숫자로 씀) |
| 구독 환불 항목 | Medium 12/18 (`1455:34064`) | `f/settings/SubscribePage.kt:247` | 같음(숫자로 씀) |
| 구독 환불 제목 | SemiBold 12/18, -1% (`1455:34057`) | `f/settings/SubscribePage.kt:260` | 같음(숫자로 씀) |
| 구독 약관 링크 | SemiBold 11/16 (`1455:34999`) | `f/settings/SubscribePage.kt:293-296` | 같음(숫자로 씀) |
| 구독 배너 두 줄 | Bold 16/22, 0 (`I1415:47415;1415:46794`) | `f/settings/SubscriptionBanner.kt:117-122` | 같음(숫자로 씀) |
| 주크박스 가운데 줄 | SemiBold 17/24, -1% (`1459:33461`) | `f/edit/FirstRunJukebox.kt:315,317` | 같음(숫자로 씀) |
| 주크박스 위아래 줄 | SemiBold 15/24, -1% (`1459:33460`) | `f/edit/FirstRunJukebox.kt:316,318` | 같음(숫자로 씀) |
| 미션 포기 알림 그림 앱 이름 | Medium 9/12 (`I1515:23200;1523:19353`) | `f/settings/MotionSheets.kt:231` | 같음(숫자로 씀) |
| 미션 포기 알림 그림 제목 | SemiBold 11/15 (`I1515:23200;1523:19355`) | `f/settings/MotionSheets.kt:238` | 같음(숫자로 씀) |
| 미션 포기 알림 그림 본문 | Regular 9.5/13 (`I1515:23200;1523:19356`) | `f/settings/MotionSheets.kt:243` | 같음(숫자로 씀) |
| 미션 포기 알림 그림 시각 | SemiBold 11/AUTO (`I1515:23200;1521:21985`) | SemiBold 11/13 (`f/settings/MotionSheets.kt:258`) | 같음(숫자로 씀) |
| 권한 시트 그림 제목 | Bold 14/20 (`I1515:23129;1502:12423`) | `f/settings/MotionSheets.kt:400-404` | 같음(숫자로 씀) |
| 권한 시트 그림 버튼 2개 | SemiBold 13/16, Medium 13/16 (`1502:12428`, `1502:12429`) | `f/settings/MotionSheets.kt:418,424,477-481` | 같음(숫자로 씀) ×2 |
| 첫 실행 움직임 그림 글 | 원본 부품 Bold 36, Medium 10, Bold 40, Bold 11 (`632:6964`~`6970`) | `f/settings/FirstRunMotionTokens.kt:57-66` | 같음(숫자로 씀) (화면 인스턴스는 0.75배, 피그마 확인 필요) |

## 5. 숫자로 박은 모서리

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| 미션 퀴즈 답 줄, 미션 입력칸 | **16** (답 `373:7607` 숫자, 입력 `373:7609` radius/16) | **12** radiusTile (`f/mission/MissionParts.kt:56,126`, `f/mission/PopQuizContent.kt:202`) | 다름 (ISS-103 때 12로 잘못 맞춤) |
| 미션 예제 답 칸 | 160×48, 모서리 **12** (`I1515:23310;1507:29` 부모) | 폭 가득×40, 모서리 **10** (`f/edit/MissionExample.kt:154-157`) | 다름 (ISS-103) |
| 미션 예제 퀴즈 보기 | 12 (`1290:29295` 부모) | 12 (`f/edit/MissionExample.kt:215`) | 같음(숫자로 씀) |
| 울린 뒤 W1 카드 | 28 숫자 (`286:7376`) | 28 (`f/ring/RingScreens.kt:62`) | 같음(숫자로 씀) |
| 숫자 칸 바 | 14 숫자 (`1257:29057`) | 14 (`ds/component/MorningValueSwitchRow.kt:63`) | 같음(숫자로 씀) |
| 미션 그림 썸네일 | 56칸에 12.25 (`1173:17781`) = 22% | 22% (`f/edit/MissionPickPage.kt:360`) | 같음(퍼센트) |
| 알약 모양 4곳 | radius/full | `percent = 50` (`f/settings/SubscribePage.kt:199,230`, `f/settings/SubscriptionBanner.kt:102`, `f/sleep/SleepPlayerScreen.kt:269`) | 같음(퍼센트로 씀) |
| 아래 탭 말풍선 | radius/full | 높이/2 (`ds/component/MorningBottomNav.kt:156`) | 같음(계산) |
| 알람음 탭 밑줄 | 1/1/0/0 (`149:71`) | 1/1/0/0 (`f/edit/SoundPage.kt:194`) | 같음(숫자로 씀) |
| 미션 포기 알림 기기 그림 | 36, 29, 1.5, 2.5 (`1521:21982`, `635:6957`, `1521:21987`, `1521:21988`) | `f/settings/MotionSheets.kt:204,206,218,272,278` | 같음(숫자로 씀) |
| 권한, 전원 시트 그림 | radius/16, radius/8 (`1504:12575`, `1504:12587`) | 16, 8 (`f/settings/MotionSheets.kt:390,414`, `f/settings/PowerGuardSheet.kt:63,255`) | 같음(숫자로 씀) |
| 주크박스 파형 막대 | 폭 3, 모서리 2 (`1459:33471`) | radiusFull (`f/edit/FirstRunJukebox.kt:323`) | 같음 |
| 다이얼로그 시트 그림 칸 | 피그마 부품에서 못 찾음 | 28 (`ds/component/MorningDialogSheet.kt:51`) | 대상 아님(피그마 확인 필요) |
| 첫 실행 움직임 그림 | 원본 부품 값 | `f/settings/FirstRunMotion.kt:272-285,430,491,607,666` | 대상 아님(움직임 구성 몫) |

## 6. 숫자로 박은 간격, 크기

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| 암산 키패드 키 사이 | **8** (`351:10645`) | **10** (`f/mission/QuickMathScreen.kt:63`) | 다름 |
| 단어 키패드 영역 높이 | 키 56×4 + 사이 8×3 = **248** (`364:7163`) | 56×4 + 10×3 = **254** (`f/mission/DropWordsContent.kt:62`) | 다름 |
| 퀴즈 답 줄 사이 | 10 숫자 (`373:7670` 부모 answers) | 10 (`f/mission/MissionParts.kt:51`) | 같음(숫자로 씀) |
| 미션 입력칸 크기 | 200×56 (`373:7661`) | 200×56 (`f/mission/MissionParts.kt:103-104`) | 같음(숫자로 씀) |
| 미션 입력칸 커서 높이 | 28 (`373:7661`), 변수 size/caret-h 22 | 24 (`f/mission/MissionParts.kt:108`) | 다름 |
| 미션 예제 퀴즈 보기 안쪽 여백 | 위아래 10, 좌우 **16** (`1290:29295` 부모) | 좌우 **8** (`f/edit/MissionExample.kt:217`) | 다름 |
| 미션 예제 칸 높이 | 수학, 단어 **184**, 퀴즈 160, 흔들기 **240** | 160, 흔들기 216 (`f/edit/MissionPickPage.kt:378-379`) | 다름 (ISS-116) |
| 변수에 없는 간격 25곳 (10이 10곳, 14가 5곳, 5가 2곳, 7, 18, 64, 84, 98, 108, 120, 140) | space 변수 2~48에 없음 | 아래 목록 | 다름 (ISS-110) |

변수에 없는 간격 25곳: `f/edit/FirstRunAlarm.kt:256`(98), `f/edit/FirstRunJukebox.kt:310`(84), `f/edit/MissionExample.kt:159`(14), `:203,297,362`(10), `f/edit/MissionPickPage.kt:356`(64), `f/edit/SoundPage.kt:210`(14), `f/home/HomeScreen.kt:773`(5), `f/mission/MissionParts.kt:51`(10, 위에서 같음 처리), `f/mission/QuickMathScreen.kt:63`(10), `f/mission/ShakeShakeContent.kt:76`(108), `f/ring/RingScreens.kt:64`(10), `f/settings/PermissionBanner.kt:37`(14), `f/settings/SettingsScreen.kt:53`(120), `:55`(5), `f/settings/SubscribePage.kt:200`(14), `:219`(18), `:231`(10), `:253`(14), `:275`(7), `:336`(10), `f/sleep/SleepPlayerScreen.kt:271`(10), `f/sleep/SleepScreen.kt:123`(140), `:186`(10). 이 중 일부는 피그마 장에도 같은 숫자(변수 없이)가 있을 수 있어요. 장마다 하나씩 대조하지는 않았어요.

간격 숫자 '같음(숫자로 씀)': 움직임 그림 파일을 뺀 화면, 부품 코드에서 padding, spacedBy, Spacer, Gap에 space 변수 값(2~48)을 숫자로 쓴 곳이 **76곳**이에요(예: `f/mission/MissionFrame.kt:139` 20, `f/mission/ShakeShakeContent.kt:65` 8, `ds/theme/MorningDimens.kt:31` 24).

---

## 다른 항목

1. **미션 글자에 피그마에 없는 자간이 남음**(Mission/Word, Label, Key, Hint, 입력칸 값, 안내 장면)
   - 피그마 값: Mission/* 스타일 자간 0, Key 줄 높이 32, Hint 줄 높이 18
   - 앱 값: headlineLarge, titleLarge 등을 `.copy()`해서 -1%, -2%가 남고 Key는 줄 높이 36, Hint는 24 (`f/mission/MissionParts.kt:88-100`, `MissionFrame.kt:166`, `ShakeShakeContent.kt:162,208`)
   - 같은 기존 이슈: ISS-105
   - 심각도 제안: medium (미션 화면마다 보임). Mission/* 스타일 7개를 앱 글자 토큰으로 넣는 게 근본 해결이에요.
2. **ExtraBold(800) 글꼴이 앱에 없음**(암산 문제, 흔들기 횟수, 퀴즈 문제, 미션 예제 글자 6곳이 Bold나 SemiBold로 나옴)
   - 피그마 값: Mission/Problem, Mission/Count, Example/Answer, 퀴즈 문제(`341:7654`), 예제 문제, 숫자 ExtraBold. 변수 `font/weight/extrabold` 800
   - 앱 값: `res/font`에 4굵기만 있음 (`ds/theme/MorningTypography.kt:15-20`), 대신 Bold (`f/mission/QuickMathScreen.kt:116`, `ShakeShakeContent.kt:147`, `MissionParts.kt:78`)
   - 같은 기존 이슈: ISS-104 (방향이 반대예요. 피그마가 최종이라 Pretendard ExtraBold 파일을 넣어야 해요)
   - 심각도 제안: medium
3. **드럼롤 오전/오후 글자와 칸 폭이 다름**
   - 피그마 값: 오전/오후 Headline/Number 28 + Muted Regular 28, 칸 폭 76/60/28, 전체 328 (`1690:8226`~`8247`, size/drumroll-*)
   - 앱 값: Display/Medium 40, 칸 폭 96/72/24 (`f/edit/EditScreen.kt:73-75,464-470`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: medium (알람 편집 첫 화면)
4. **미션 퀴즈 답 줄, 입력칸 모서리가 12**
   - 피그마 값: 16 (답 `373:7607`, 입력 `373:7609` radius/16)
   - 앱 값: radiusTile 12 (`f/mission/MissionParts.kt:56`)
   - 같은 기존 이슈: ISS-103 (그때 12로 맞춘 것이 틀림)
   - 심각도 제안: low
5. **미션 퀴즈 글 크기가 다름**(분야 16→15, 답 20→18, 오답 아래 16→15, 오답 제목 자간)
   - 피그마 값: `341:7653` SemiBold 15, `393:7933` SemiBold 18, `494:8245` Medium 15, `494:8244` Bold 28 자간 0
   - 앱 값: `f/mission/PopQuizContent.kt:113,145,171,214`
   - 같은 기존 이슈: ISS-105
   - 심각도 제안: low
6. **미션 설정 시트 예제 글자와 칸이 피그마와 다름**(문제 ExtraBold 32 → Bold 24, 답 칸 160×48 r12 → 폭 가득×40 r10, 보기 Bold 15 → SemiBold 14, 보기 좌우 여백 16 → 8, '0 / 1' ExtraBold 20 → 16, 단어 자간)
   - 피그마 값: `I1515:23310;1507:27`, `1507:29`, `1290:29292`, `1290:29295`, `I1515:23319;1507:79`, `1696:8248`
   - 앱 값: `f/edit/MissionExample.kt:136,154-164,195,217,222,269,359`
   - 같은 기존 이슈: ISS-103(모서리), ISS-116(칸 높이)
   - 심각도 제안: low
7. **미션 예제 칸 높이**
   - 피그마 값: size/example-h 184 (수학, 단어), 퀴즈 160, 흔들기 240
   - 앱 값: 160, 흔들기 216 (`f/edit/MissionPickPage.kt:378-379`)
   - 같은 기존 이슈: ISS-116
   - 심각도 제안: low
8. **암산 키패드 사이 10, 단어 키패드 높이 254**
   - 피그마 값: 키 사이 8, 영역 248 (`351:10645`, `364:7163`)
   - 앱 값: `f/mission/QuickMathScreen.kt:63`, `f/mission/DropWordsContent.kt:62`
   - 같은 기존 이슈: ISS-110
   - 심각도 제안: low
9. **미션 입력칸 커서 높이 24**
   - 피그마 값: 화면 28 (`373:7661`), 변수 size/caret-h 22
   - 앱 값: 24 (`f/mission/MissionParts.kt:108`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: low
10. **Plus 라벨 글꼴 Cal Sans 없음**
    - 피그마 값: Badge/Plus Cal Sans Regular 11/14
    - 앱 값: Pretendard (`ds/component/MorningPlusLabel.kt:44-49`)
    - 같은 기존 이슈: ISS-109
    - 심각도 제안: low
11. **글자 토큰 16개, Dimension 토큰 51개가 앱에 없음**(Headline/Number Muted, Mission/*, Example/*, Control/Value, Badge/Plus / opacity, stroke, drumroll, example, caret, row-tall 등)
    - 피그마 값: 글자 스타일 31개, Dimension 86개
    - 앱 값: `ds/theme/MorningTokens.kt:194-249`에 35개, 15개뿐. 화면마다 숫자로 흉내 냄
    - 같은 기존 이슈: ISS-109, ISS-110
    - 심각도 제안: low
12. **미션 칸(Mission Slot) 크기가 64 고정이 아님**
    - 피그마 값: size/mission-slot-h 64
    - 앱 값: 칸 폭 나눔 정사각 (`f/edit/EditMissionSlots.kt:87`)
    - 같은 기존 이슈: ISS-096 근처
    - 심각도 제안: low
13. **변수에 없는 간격 25곳**(10, 14, 5, 7, 18 등)
    - 피그마 값: space 변수 2, 4, 6, 8, 12, 16, 20, 24, 28, 32, 40, 48
    - 앱 값: 위 6절 목록
    - 같은 기존 이슈: ISS-110
    - 심각도 제안: low

## 피그마 확인 필요

- **Typography 구역 `400:1030`**: Body/Large 표시가 "15 / 22"인데 실제 스타일은 16/24예요. 스타일도 15개만 보여요(31개 중 16개 빠짐).
- **Dimension 구역 `400:1031`**: radius 표시가 card 24, tile 16, button 16, chip 12인데 변수는 20, 12, 12, 10이에요. switch-sm도 40×24로 적혀 있는데 변수는 36×20이에요. 86개 중 35개만 보여요.
- **size/caret-h 22**와 화면 미션 입력칸 커서 28(`373:7661`)이 달라요.
- **Mission/Input Large**(28)는 부품 원본 `373:7610`에만 있고 화면 인스턴스는 모두 Mission/Label(24)로 덮어써요. 어느 쪽이 최종인지 확인이 필요해요.
- 퀴즈 답 줄 부품(`373:7607`, `393:7933`)은 모서리 16과 글자 SemiBold 18이 변수, 스타일에 안 묶인 숫자예요. 퀴즈 문제(`341:7654`), 예제 시트 글자(`1290:29292` 등), 구독 화면 글자(`1455:34023` 등)도 글자 스타일 없이 숫자로 있어요(화면 페이지 스타일 없는 글 약 700개).
- Example/Word, Example/Answer 스타일은 줄 높이 AUTO이고 변수가 하나도 묶여 있지 않아요.
- 키패드 키 사이가 확정 장은 8, `결정 필요` 쪽 수정안(`1559:12660`, `1559:12770`)은 10이에요.
- 첫 실행 움직임 칸(`I1517:20538`)은 원본 부품을 0.75배로 줄인 인스턴스라 글자가 27, 7.5, 30, 8.25로 보여요. 앱은 원본 값(36, 10, 40, 11)을 써요.
