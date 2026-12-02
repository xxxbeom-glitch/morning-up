# [QA 9] 부품 C 다시 보기: 미션 플레이, 배경 타일, 하늘 장면, 온보딩 틀, 드럼롤 (TSK-445, 라이트)

- **다시 본 수 37: 같음(고쳐짐) 32, 다름(남음) 1, 제외 4**
- 기준: [QA 8-6] `qa8-components-c.md`의 '다름' 37줄. 피그마 값은 QA 8 값을 썼어요.
- 앱: HEAD `07152c95` 읽기 전용 사본(개발 42 커밋 `13909281` 반영). 하늘은 `core/ui/.../HomeSkyScene.kt`, `SoftOvals.kt`로 옮겨졌어요.
- 피그마는 한 번만 읽기로 열었어요: 뒤 빗줄기 굵기(아래 참고).
- 경로 줄임: `HSS` = `core/ui/src/main/kotlin/com/lumian/morningup/core/ui/HomeSkyScene.kt`, `MP` = `feature/mission/.../MissionParts.kt`, `QM` = `feature/mission/.../QuickMathScreen.kt`, `BP` = `feature/edit/.../BackgroundPage.kt`, `RS` = `feature/ring/.../RingScreens.kt`, `MC` = `core/designsystem/.../theme/MissionColors.kt`.

## 결과표

### 1. Background (`400:1038`)

| 항목 | 피그마 값 | 지금 앱 값 (파일:줄) | 판정 | ISS |
|---|---|---|---|---|
| Sky Background 색 단계 위치 | 0, 0.50, `background/base` 1.00 (`119:1232`) | 홈 0, 0.5, 1 (`HSS:81`, `177`). 울림 아침 `sky2 → sky5 → 바탕` 고른 3단계 0, 0.5, 1 (`RS:88`) | 같음 | - |
| bg-preview/하늘 썸네일 칠 | `sky/2` → `sky/5` → `background/base` + 빛 덩어리 (`121:270`) | 그라데이션은 3단계로 고쳐짐 (`BP:79`, `208-209`). 빛 덩어리는 여전히 없음 (`BP:214-221`) | 다름 | ISS-103 |
| bg-preview 모서리 | `radius/chip` 10 | `radiusChip` 10 (`BP:80`) | 같음 | ISS-103 |
| bg-preview 시각 글자 | '06:30' `Title/Medium` 16/24, `text/primary` (`123:1939`) | '06:30' `titleMedium`, 밝은 타일은 라이트 `textPrimary` (`BP:294-302`, `strings.xml:174`) | 같음 | - |
| Background Tile 썸네일 크기 | 88x128 (`121:299`) | 비율 88/128 (`BP:75`, `271`) | 같음 | - |
| Background Tile Selected 체크 모양 | 원 20, `primary/default`, 체크 14 `primary/on` (`121:333`) | `MorningSelectMark(shape = CircleShape)` 20, `primaryDefault`, 체크 14 `textInverse`(라이트 값 흰색, `primary/on`과 같음) (`BP:276-282`, `MorningSelectMark.kt:11`, `24-36`) | 같음 | - |
| Background Tile Selected 체크 자리 | 오른쪽 6, 위 6 | 안쪽 6 (`BP:81`, `280-281`) | 같음 | - |
| Sky Sun 빛 번짐 | halo 100% 흐림 40, inner 100% 흐림 18 | halo 240 흐림 40, inner 184 흐림 18, 투명도 100% (`HSS:97-99`, `295-296`) | 같음 | - |
| Sky Sun core 색 단계 | 0, 0.70, 1.00 | 0, 0.7, 1 (`HSS:100`, `298-302`) | 같음 | - |
| Sky Moon halo | 240, 100% + 흐림 40 | 240, 흐림 40, 100% (`HSS:102-103`, `342`) | 같음 | - |
| Sky Moon 본체 색 단계 | 0, 0.75, 1.00, 밝은 가운데 왼쪽 위 | 0, 0.75, 1, 가운데를 왼쪽 위로 옮김 (`HSS:104-108`, `347-353`) | 같음 | - |
| Sky Moon 바다, 크레이터 | 바다 4개 100% 흐림 6, 크레이터 9개 안쪽 그림자 + 흰 50% 테두리빛 | 바다 4개 흐림 6, 12도, 크레이터 9개, 안쪽 그림자 `#6B6185` 55%, 테두리빛 흰 50% (`HSS:311-338`, `358-393`) | 같음 | - |

### 2. Mission Play (`400:1039`)

| 항목 | 피그마 값 | 지금 앱 값 (파일:줄) | 판정 | ISS |
|---|---|---|---|---|
| Top Bar 상태 글 | `Mission/Label` Bold 24/32, 자간 0 | `missionLabel` (`MissionFrame.kt:165`, 토큰 `MorningTokens.kt:260`) | 같음 | ISS-105 |
| Key 지우기 Pressed 칠 | 14% | `KeyDeletePressed` 14% (`MC:77`, `QM:170`, `DropWordsContent.kt:245`) | 같음 | - |
| Key 확인 Pressed 칠 | 흰 80% | `KeyConfirmPressed` 80% (`MC:83`, `QM:171`) | 같음 | - |
| Key 글자 스타일 | `Mission/Key` SemiBold 24/32, 자간 0 | 빠른 계산 `missionKey` (`QM:202`, `208`), 단어 받기 `MissionText.key` 24 (`MP:97-99`, `DropWordsContent.kt:234`). 6열 키패드만 22 (참고 1) | 같음 | ISS-105 |
| Key 지우기, 확인 아이콘 크기 | 24 | `iconLg` (`QM:215`, `221`, `DropWordsContent.kt:255`) | 같음 | - |
| Key 확인 아이콘 색 | `#14202E` | `OnConfirm` `#14202E` (`MC:86`, `QM:220`, `MissionHostScreen.kt:206`) | 같음 | - |
| Mission Answer 모서리 | 16 | `radius16` (`MP:57`, `PopQuizContent.kt:202`) | 같음 | ISS-103 |
| Mission Answer 글자 | SemiBold 18, 줄 높이 자동, 자간 0 | `missionKey` 고쳐 18, 줄 높이 자동 (`MP:91-95`, `PopQuizContent.kt:214`) | 같음 | ISS-105 |
| Mission Input 크기 | 원본 320x64 (인스턴스 200x56) | 200x56 (`MP:111-112`) | 제외(ISS-135 Mission Input 원본 320x64) | ISS-135 |
| Mission Input 모서리 | 16 | `radius16` (`MP:57`, `134`) | 같음 | ISS-103 |
| Mission Input 테두리 | 원본 없음 (인스턴스 흰 1px) | 흰 1px, 오답 2px (`MP:113-114`, `140`) | 제외(ISS-135 Mission Input 원본과 인스턴스 충돌) | ISS-135 |
| Mission Input 값 글자 | 원본 `Mission/Input Large` 28/36 (인스턴스 `Mission/Label` 24) | `missionLabel` 24/32 자간 0 (`MP:105-107`) | 제외(ISS-135 Input Large 28) | ISS-135 |
| Mission Input 커서 | 2x28, `radius/full` | 2x28, `radiusFull` (`MP:115-116`, `157-161`) | 같음 | - |
| Drop Word 글자 | `Mission/Word` Bold 20/28, 자간 0 | `missionWord` (`MP:101-103`, `DropWordsContent.kt:163`, `177`) | 같음 | ISS-105 |

### 3. Sky Scene (`400:1040`)

| 항목 | 피그마 값 | 지금 앱 값 (파일:줄) | 판정 | ISS |
|---|---|---|---|---|
| 하늘 그라데이션 위치(모든 장면) | 0, 0.50, 1.00 | 0, 0.5, 1 (`HSS:81`, `177`) | 같음 | - |
| 밤 장면(라이트) | `sky/night-*` + 별 34 + 달 | 라이트 밤 시각은 새벽 하늘 + 달 (`HSS:60-65`) | 제외(ISS-124 Leader 결정: 새벽 하늘 + 달 유지) | ISS-124 |
| 해, 달 아래 흐림 가리개 | `fade mask` 0~0.55 불투명, 0.90 투명, 해, 달, 별만 | `drawOrbit`가 해, 달, 별만 0.55~0.9로 지움 (`HSS:92-93`, `190-212`) | 같음 | - |
| 떠오름 시작 자리 | 214 | 214 (`HSS:114`) | 같음 | - |
| 뒤 빗줄기 | 굵기 2(QA 8 값), 길이 10~20, 420당 42개, 100% | 굵기 1.5, 길이 10~20, 42개, 100% (`HSS:399`, `404-406`, `476-485`). 피그마 `Scene=아침 비 1` `rain` 168개 drop 폭을 다시 읽으니 1.5라 앱이 맞아요 (참고 2) | 같음 | - |
| 뒤 눈송이 | 지름 3~7, 420당 30개, 100%, 빛 번짐 낮 2 / 밤 4 | 3~7, 30개, 100%, 그림자 낮 흐림 2, 밤 흐림 4 (`HSS:400`, `409-413`, `464-474`) | 같음 | - |
| Weather Front 비 투명도 | 100% | 투명도 없이 그림 (`HSS:525-531`) | 같음 | - |
| Weather Front 눈 크기 | 아침 6~9, 밤 6~10 | 아침 6.4~9.4, 밤 6~10 (`HSS:551-553`) | 같음 | - |
| Weather Front 눈 빛 번짐, 투명도 | 100%, 아침 3(40%), 밤 5(50%) | 100%, 아침 `#4D6180` 40% 흐림 3, 밤 흰 50% 흐림 5 (`HSS:554-558`, `516-522`) | 같음 | - |
| W1 해제 완료 뒤 하늘 | Home Sky + Home Weather Front | `HomeSkyScene` 420 + `HomeWeatherFrontLayer` 위에 딤 (`RS:332-333`, `76`) | 같음 | - |

### 4. Onboarding Frame (`1483:49516`)

| 항목 | 피그마 값 | 지금 앱 값 (파일:줄) | 판정 | ISS |
|---|---|---|---|---|
| Picker Band 칠 (드럼롤 띠) | `surface/card` 100% | 투명도 인자 없앰, `surfaceCard` 100% (`FirstRunAlarm.kt:157-158`, `EditScreen.kt:480-487`) | 같음 | - |

## 남은 다름

1. **배경 고르기 '시간대 하늘' 미리보기에 빛 덩어리가 없어요**
   - 증상 한 줄: 타일 그라데이션은 피그마대로 3단계가 됐지만 아래쪽 흐린 `sky/4` 빛 덩어리가 빠져 있어요.
   - 피그마 값: bg-preview/하늘(`121:270`) = Sky Background 인스턴스(`sky/2` → `sky/5` → `background/base` + glow `sky/4` 80%, 흐림 60)
   - 앱 값: `BP:208-221` 그라데이션만 (홈 `HSS:178-185`, 울림 `RS:94-103`에는 빛 덩어리가 들어갔어요)
   - 관련 ISS: ISS-103 (QA 8이 붙인 번호)
   - 심각도 제안: low (88x128 작은 타일)

## ISS별 판정

| ISS | 판정 |
|---|---|
| ISS-103 (모서리: 배경 타일, 답 줄, 입력칸) | 남음 1개 (배경 미리보기 빛 덩어리, 모서리는 모두 고쳐짐) |
| ISS-105 (미션 글자 스타일) | 모두 고쳐짐 |
| ISS-124 (라이트 밤 장면) | 제외 |
| ISS-135 (Mission Input 원본과 인스턴스 충돌) | 제외 (3줄) |

## 참고

1. 단어 받기 6열 키패드는 글자 22예요(`DropWordsContent.kt:66`, mission-levels 키패드 표). 피그마에는 4x4, 5x4 장만 있어 비교할 6열 장이 없어서 다름으로 세지 않았어요.
2. QA 8은 뒤 빗줄기 굵기를 2로 적었지만, 피그마 `Home Sky` `227:8849`의 `Scene=아침 비 1` `rain` 칸(360x1680, drop 168개)을 읽기만으로 다시 보니 drop 폭이 1.5였어요. 앱 1.5가 맞아요.
3. '앱에 없음'이던 빛 덩어리(홈 하늘 320x168 y210, 울림 아침 320x320 y400)는 개발 42가 새로 넣었어요(`HSS:83-89`, `178-185`, `RS:94-117`).
4. `AlarmBackgrounds.kt:48`의 '시간대 하늘' 두 색 `#8EC5EA` → `#F3D9C0`은 아직 남아 있지만, 타일(`BP:208`)과 울림 화면(`RS:179` `RingSky`)은 이 값을 쓰지 않아요.
