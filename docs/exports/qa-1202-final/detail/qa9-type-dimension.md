# [QA 9] 글자, 간격, 라운드, 크기 재대조 (TSK-445, 12-02)

**다시 본 수 46개: 같음(고쳐짐) 43개, 다름(남음) 2개, 제외 1개**

- 기준: [QA 8-2] `docs/exports/qa-1202-final/detail/qa8-type-dimension.md`의 `다름` 46줄. 피그마 값은 그 파일에 적힌 값을 그대로 썼어요(피그마는 다시 열지 않았어요).
- 앱: HEAD `07152c95` 사본(`scratchpad/head`), 개발 42 커밋 `13909281`.
- 경로 줄임: `ds/` = `core/designsystem/src/main/kotlin/com/lumian/morningup/core/designsystem/`, `f/<모듈>/` = `feature/<모듈>/src/main/kotlin/com/lumian/morningup/feature/<모듈>/`
- 핵심: 개발 42가 `pretendard_extrabold.otf`를 넣고(`ds/theme/MorningTypography.kt:20`), 글자 토큰을 25개로 늘렸어요(`ds/theme/MorningTokens.kt:240-266`, Mission/* 7개 자간 0, Headline/Number Muted, Control/Value, Badge/Plus). 미션 화면과 미션 예제 글자는 모두 이 토큰을 써서 피그마와 같아졌어요.

## 결과표

### 1. 글자 스타일 (9개)

| 항목 | 피그마 값 | 지금 앱 값 (파일:줄) | 판정 | ISS |
|---|---|---|---|---|
| Badge/Plus | Cal Sans Regular 11/14 (`1305:22787`) | Cal Sans 글자를 outline 경로로 내보낸 벡터 31x14 (`ds/component/MorningPlusLabel.kt:78-86`, `res/drawable/plus_label_text.xml`) | 같음(벡터 글자) | ISS-109 |
| Mission/Word | Bold 20/28, 0 | Bold 20/28, 0 (`ds/theme/MorningTokens.kt:259`, `f/mission/MissionParts.kt:102-103`) | 같음 | - |
| Mission/Label | Bold 24/32, 0 | Bold 24/32, 0 (`MorningTokens.kt:260`) | 같음 | ISS-105 |
| Mission/Key | SemiBold 24/32, 0 | SemiBold 24/32, 0 (`MorningTokens.kt:261`) | 같음 | ISS-105 |
| Mission/Problem | ExtraBold 40/48, 0 | ExtraBold 40/48, 0 (`MorningTokens.kt:262`) | 같음 | ISS-104 |
| Mission/Count | ExtraBold 120/120, 0 | ExtraBold 120/120, 0 (`MorningTokens.kt:263`) | 같음 | ISS-104 |
| Mission/Hint | SemiBold 16/18, 0 | SemiBold 16/18, 0 (`MorningTokens.kt:264`) | 같음 | - |
| Example/Word | Bold 18/AUTO, 0 (`1696:8248`) | missionWord.copy(18, AUTO) → Bold 18/AUTO, 0 (`f/edit/MissionExample.kt:191-195`) | 같음 | - |
| Example/Answer | ExtraBold 22/AUTO (`1696:8251`) | missionProblem.copy(22, AUTO) → ExtraBold 22/AUTO, 0 (`f/edit/MissionExample.kt:173-177`) | 같음 | - |

### 3. Dimension 변수 (9개)

| 항목 | 피그마 값 | 지금 앱 값 (파일:줄) | 판정 | ISS |
|---|---|---|---|---|
| size/mission-slot-h | 64 | 칸 폭을 4로 나눈 정사각형 (`f/edit/EditMissionSlots.kt:86`). 360 폭에서는 (360-32-48-24)/4 = 64, 더 넓은 폰에서는 커짐 | 다름 | ISS-096 근처 |
| size/drumroll-ampm-w | 76 | 76 = 글 칸 60 + 오른쪽 16 (`ds/theme/MorningTokens.kt:234`, `f/edit/EditScreen.kt:76-77`) | 같음 | ISS-121 |
| size/drumroll-number-w | 60 | 60 (`MorningTokens.kt:235`, `f/edit/EditScreen.kt:78`) | 같음 | ISS-121 |
| size/drumroll-colon-w | 28 | 28 (`MorningTokens.kt:236`, `f/edit/EditScreen.kt:79`) | 같음 | ISS-121 |
| size/drumroll-w | 328 | 바탕 칸 폭 가득(화면 여백 16 안, 360 폭에서 328), 칸은 76+60+28+60 가운데 (`f/edit/EditScreen.kt:278,478-486`) | 같음 | - |
| size/example-h | 184 (수학, 단어) | 184, 퀴즈 160, 흔들기 240 (`f/edit/MissionPickPage.kt:377-379`) | 같음 | ISS-116 |
| size/example-answer-w | 160 | 160 (`f/edit/MissionExample.kt:150`) | 같음 | - |
| size/example-answer-h | 48 | 48 (`f/edit/MissionExample.kt:151`) | 같음 | - |
| size/caret-h | 22 (화면 인스턴스 28) | 28 (`f/mission/MissionParts.kt:116`) | 제외(ISS-135 caret 22/28 피그마끼리 충돌) | ISS-135 |

### 4. 화면 코드의 스타일 밖 글자 (20개)

| 항목 | 피그마 값 | 지금 앱 값 (파일:줄) | 판정 | ISS |
|---|---|---|---|---|
| 미션 위 상태 글 | Mission/Label Bold 24/32, 0 (`373:7575`) | missionLabel (`f/mission/MissionFrame.kt:165`) | 같음 | ISS-105 |
| 흔들기 안내 장면 글 | Mission/Label (`1583:38368`) | missionLabel (`f/mission/ShakeShakeContent.kt:185`) | 같음 | ISS-105 |
| 흔들기 남은 횟수 | Mission/Count ExtraBold 120/120, 0 | missionCount (`f/mission/ShakeShakeContent.kt:138`) | 같음 | ISS-104 |
| 흔들기 아래 안내 | Mission/Hint SemiBold 16/18, 0 | missionHint (`f/mission/ShakeShakeContent.kt:152`) | 같음 | - |
| 암산 문제 | Mission/Problem ExtraBold 40/48, 0 | missionProblem (`f/mission/QuickMathScreen.kt:114`) | 같음 | ISS-104 |
| 미션 키 글자 | Mission/Key SemiBold 24/32, 0 | missionKey (`f/mission/QuickMathScreen.kt:203,209`, `f/mission/MissionParts.kt:98-99`). 단어 6열만 22 (`f/mission/DropWordsContent.kt:64-65`, 결정 D79 피그마 장) | 같음 | ISS-105 |
| 흘러가는 단어 | Mission/Word Bold 20/28, 0 | missionWord (`f/mission/MissionParts.kt:102-103`, `DropWordsContent.kt:163,177`) | 같음 | - |
| 미션 입력칸 값 | Mission/Label Bold 24/32, 0 (`373:7661`) | missionLabel (`f/mission/MissionParts.kt:106-107`) | 같음 | - |
| 퀴즈 문제 | ExtraBold 24/135%, 0 (`341:7654`) | ExtraBold 24/32.4, 0 (`f/mission/MissionParts.kt:84-88`) | 같음 | ISS-104 |
| 퀴즈 분야 | SemiBold 15/130%, 0 (`341:7653`) | SemiBold 15/19.5, 0 (`f/mission/MissionParts.kt:73-77`) | 같음 | - |
| 퀴즈 답 줄 글 | SemiBold 18/AUTO, 0 (`393:7933`) | SemiBold 18/AUTO, 0 (`f/mission/MissionParts.kt:91-95`) | 같음 | ISS-105 |
| 퀴즈 오답 '틀렸어요' | Bold 28/AUTO, 0 (`494:8244`) | missionLabel.copy(28, AUTO) → Bold 28/AUTO, 0 (`f/mission/PopQuizContent.kt:141,168-171`) | 같음 | - |
| 퀴즈 오답 아래 글 | Medium 15/AUTO (`494:8245`) | bodyMedium.copy(15, AUTO) (`f/mission/PopQuizContent.kt:142,177`) | 같음 | - |
| 미션 예제 암산 문제 | ExtraBold 32/40 (`I1515:23310;1507:27`) | ExtraBold 32/40, 0. 긴 식(12자 넘음)만 24/32로 줄임 (`f/edit/MissionExample.kt:160-163`) | 같음 | - |
| 미션 예제 답 칸 글 | ExtraBold 24/AUTO (`1507:29`), Example/Answer 22 | 수학 ExtraBold 24/AUTO, 그 밖 22 (`f/edit/MissionExample.kt:166-177`) | 같음 | - |
| 미션 예제 퀴즈 문제 | ExtraBold 22/AUTO (`1290:29292`) | ExtraBold 22/AUTO (`f/edit/MissionExample.kt:180-181`) | 같음 | - |
| 미션 예제 퀴즈 보기 | Bold 15/AUTO (`1290:29295`) | Bold 15/AUTO, 0 (`f/edit/MissionExample.kt:184-188`) | 같음 | - |
| 미션 예제 흐르는 단어 | Example/Word Bold 18/AUTO, 0 | Bold 18/AUTO, 0 (`f/edit/MissionExample.kt:191-195`) | 같음 | - |
| 미션 예제 흔들기 '0 / 1' | ExtraBold 20/AUTO (`I1515:23319;1507:79`) | ExtraBold 20/AUTO (`f/edit/MissionExample.kt:198-202`) | 같음 | - |
| 드럼롤 오전/오후 | 가운데 Headline/Number 28/36, 위아래 Headline/Number Muted 28/36 | compactText면 headlineNumber / headlineNumberMuted (`ds/component/MorningWheelPicker.kt:166-167`, `f/edit/EditScreen.kt:495`) | 같음 | ISS-109 |

### 5. 숫자로 박은 모서리 (2개)

| 항목 | 피그마 값 | 지금 앱 값 (파일:줄) | 판정 | ISS |
|---|---|---|---|---|
| 미션 퀴즈 답 줄, 미션 입력칸 | 16 (radius/16) | radius16 = 16 (`ds/theme/MorningDimens.kt:49`, `f/mission/MissionParts.kt:57,134`) | 같음 | ISS-103 |
| 미션 예제 답 칸 | 160x48, 모서리 12 | 160x48, radiusTile 12 (`f/edit/MissionExample.kt:150-152`) | 같음 | ISS-103 |

### 6. 숫자로 박은 간격, 크기 (6개)

| 항목 | 피그마 값 | 지금 앱 값 (파일:줄) | 판정 | ISS |
|---|---|---|---|---|
| 암산 키패드 키 사이 | 8 (`351:10645`) | space8 (`f/mission/QuickMathScreen.kt:60`) | 같음 (확정 장 8과 같음, ISS-135의 8/10 충돌과는 별개) | ISS-110 |
| 단어 키패드 영역 높이 | 56x4 + 8x3 = 248 | 56x4 + 8x3 = 248 (`f/mission/DropWordsContent.kt:59`) | 같음 | ISS-110 |
| 미션 입력칸 커서 높이 | 28 (`373:7661`) | 28 (`f/mission/MissionParts.kt:116`) | 같음 | - |
| 미션 예제 퀴즈 보기 안쪽 여백 | 위아래 10, 좌우 16 | 10, 16 (`f/edit/MissionExample.kt:307-308`) | 같음 | - |
| 미션 예제 칸 높이 | 184 / 160 / 240 | 184 / 160 / 240 (`f/edit/MissionPickPage.kt:377-379`) | 같음 | ISS-116 |
| 변수에 없는 간격 25곳 | space 변수 2~48에 없음 | 4곳은 없어짐(암산 키 사이, 예제 10과 14, 알람음 14), 약 21곳 남음(아래 목록) | 다름 | ISS-110 |

참고: '앱에 없음'이던 Headline/Number Muted, Control/Value, Mission/Input Large, font/weight/extrabold는 이번에 토큰과 글꼴이 생겼어요(`MorningTokens.kt:246,257,265`, `MorningTypography.kt:20`).

---

## 남은 다름

1. **미션 칸(Mission Slot) 크기가 64 고정이 아님**
   - 증상 한 줄: 미션 칸이 카드 폭을 4로 나눈 정사각형이라 360 폭 폰에서만 64이고, 넓은 폰(S24+ 등)에서는 64보다 커져요.
   - 피그마 값: size/mission-slot-h 64
   - 앱 값: `Modifier.weight(1f).aspectRatio(1f)` (`f/edit/EditMissionSlots.kt:86`)
   - 관련 ISS: ISS-096 근처([QA 8] 표기)
   - 심각도 제안: low (피그마 Mission Slot이 '채우기'인지 '고정 64'인지 한 번 확인하면 끝나요)

2. **변수에 없는 간격 숫자가 약 21곳 남음**
   - 증상 한 줄: space 변수(2, 4, 6, 8, 12, 16, 20, 24, 28, 32, 40, 48)에 없는 10, 14, 5, 7, 18, 64, 84, 98, 108, 120, 140을 숫자로 써요.
   - 피그마 값: space 변수 2~48
   - 앱 값: `f/edit/FirstRunAlarm.kt:256`(98), `f/edit/FirstRunJukebox.kt:316`(84), `f/edit/MissionPickPage.kt:355`(64), `f/home/HomeScreen.kt:814`(5), `f/mission/MissionParts.kt:52`(10, 퀴즈 답 줄 사이로 피그마도 10), `f/mission/ShakeShakeContent.kt:72`(108), `f/ring/RingScreens.kt:70`(10), `f/settings/PermissionBanner.kt:37`(14), `f/settings/SettingsScreen.kt:60`(120), `:62`(5), `f/settings/SubscribePage.kt:246`(14), `:265`(18), `:277`(10), `:299`(14), `:321`(7), `:379`(14), `:383`(10), `f/sleep/SleepPlayerScreen.kt:295`(10), `f/sleep/SleepScreen.kt:125,135`(140), `:200`(10)
   - 관련 ISS: ISS-110
   - 심각도 제안: low (이 중 일부는 피그마 장에도 같은 숫자가 변수 없이 있을 수 있어요. 장마다 대조하지는 않았어요)

## ISS별 판정

| ISS | 판정 |
|---|---|
| ISS-103 (미션 모서리) | 모두 고쳐짐 |
| ISS-104 (ExtraBold) | 모두 고쳐짐 (글꼴 파일 넣음) |
| ISS-105 (미션 글자 자간, 크기) | 모두 고쳐짐 |
| ISS-109 (빠진 글자 토큰, Cal Sans) | 모두 고쳐짐 (Plus 라벨은 벡터 글자) |
| ISS-110 (변수에 없는 간격) | 남음 1개 (간격 약 21곳 묶음) |
| ISS-116 (예제 칸 높이) | 모두 고쳐짐 |
| ISS-121 (드럼롤 칸 폭) | 모두 고쳐짐 |
| ISS-096 근처 (미션 칸 64) | 남음 1개 |
| ISS-135 (caret 22/28) | 제외 |
