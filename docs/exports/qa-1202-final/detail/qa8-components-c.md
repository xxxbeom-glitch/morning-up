# [QA 8-6] 부품 C: 미션 플레이, 배경, 하늘 장면, 온보딩 틀 (TSK-445, 라이트)

- **같음 40, 다름 37**, 앱에 없음 6, 대상 아님 1 (모두 84줄 중 판정 84)
- 피그마: 파일 `MazZLYfaQndMh9AxlRcz2v`, `디자인 시스템` 페이지 `Background` `400:1038`, `Mission Play` `400:1039`, `Sky Scene` `400:1040`, `Onboarding Frame` `1483:49516`. 구역 안 부품 18개(알려진 16개 + `Bottom CTA` `1483:49522`, `Picker Band` `1483:49524`)와 변형 전부(Home Sky 19, Weather Front 8, Mission Key 6, Mission Answer 3, Mission Top Bar 2, Background Tile 2, Ring Plain 2)를 읽었어요. 화면 페이지 인스턴스는 판정이 갈릴 때만 참고로 봤어요.
- 앱: HEAD `d2430f24` 읽기 전용 사본. 아래 경로는 사본 기준이에요.
- 기준은 피그마 부품 원본이에요. 화면 인스턴스가 원본과 다르면 '피그마 확인 필요'에 따로 적었어요.

## 결과표

### 1. Background (`400:1038`)

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| Sky Background 색 단계 위치 | 위 0, 가운데 0.50, `background/base` 1.00 세 단계 (`119:1232`) | 홈: 0, 0.55, 0.90 바탕, 1.00 바탕 (`feature/home/.../HomeSky.kt:131-137`). 울림 `RingSky`는 0, 0.5, 1 (`feature/ring/.../RingScreens.kt:78`) | 다름 |
| Sky Background 빛 덩어리 `glow` | 타원 320x120(홈 장면 320x168, 울림 320x320), `sky/4` 등 장면 glow 색 80%, 레이어 흐림 60 (`119:1233`) | 그리지 않음 (`HomeSky.kt:130-150`, `RingScreens.kt:74-80`) | 앱에 없음 |
| Sky Background 별 `stars` | `sky/show-stars` 변수로 보이기, Light 값 false (`119:1234`) | 라이트 낮 장면에 별 없음 | 대상 아님(라이트에서 꺼짐) |
| bg-preview/하늘 썸네일 칠 | Sky Background 인스턴스(`sky/2` → `sky/5` → `background/base`, 빛 덩어리) (`121:270`) | '시간대 하늘' 두 색 `#8EC5EA` → `#F3D9C0` (`core/ui/.../AlarmBackgrounds.kt:48`, `feature/edit/.../BackgroundPage.kt:206`) | 다름 |
| bg-preview 모서리 | `radius/chip` 10 (`121:270`) | `radiusTile` 12 (`BackgroundPage.kt:76`) | 다름 |
| bg-preview 시각 글자 | '06:30' `Title/Medium` SemiBold 16/24, `text/primary` (`123:1939`) | '오전 6:30' `Body/Medium Strong` 14/20 (`BackgroundPage.kt:270`) | 다름 |
| Background Tile 썸네일 크기 | 88x128 (비율 0.69) (`121:299`) | 칸 폭 x 비율 96/168(0.57) (`BackgroundPage.kt:74`) | 다름 |
| Background Tile 이름 글자 | 썸네일 아래 8, Selected `Caption/Strong` `primary/text`, Default `Caption/Medium` `text/secondary` (`121:336`, `121:361`) | 이름은 화면 읽기에만 쓰고 글자 없음 (`BackgroundPage.kt:236-262`) | 앱에 없음 |
| Background Tile Selected 체크 모양 | 원 20(`size/checkbox`, `radius/full`) `primary/default`, 체크 14 `primary/on` (`121:333`) | `MorningSelectMark` 둥근 사각 20, 모서리 `radius/checkbox` 6 (`core/designsystem/.../MorningSelectMark.kt:24`) | 다름 |
| Background Tile Selected 체크 자리 | 썸네일 오른쪽 6, 위 6 (`121:333` x62 y6) | 안쪽 8 (`BackgroundPage.kt:77`) | 다름 |
| Background Tile Default 체크 | 숨김 (`121:358`) | 안 고르면 그리지 않음 (`BackgroundPage.kt:254`) | 같음 |
| Sky Sun 크기 | halo 240, inner glow 184, core 140 (`194:80`) | 240, 184, 140 (`HomeSky.kt:61-63`) | 같음 |
| Sky Sun 빛 번짐 | halo `celestial/sun-halo` 100% 칠 + 흐림 40, inner `celestial/sun-inner-glow` 100% + 흐림 18 (`196:944`, `199:80`) | 가운데→투명 방사형, halo 55%, inner 60% (`HomeSky.kt:79-80`, `216-228`) | 다름 |
| Sky Sun core 색 단계 | 방사형 `sun-core-1` 0, `-2` 0.70, `-3` 1.00 (`196:945`) | 0, 0.5, 1 고르게 (`HomeSky.kt:229-236`) | 다름 |
| Sky Moon 본체 크기 | 130 (`203:1080`) | 130 (`HomeSky.kt:64`) | 같음 |
| Sky Moon halo | 240, `celestial/moon-halo` 100% + 흐림 40 (`196:946`) | 200, 방사형 30% (`HomeSky.kt:65`, `81`, `257-262`) | 다름 |
| Sky Moon 본체 색 단계 | `moon-1` 0, `-2` 0.75, `-3` 1.00, 밝은 가운데가 왼쪽 위로 치우침 (`203:1080`) | 0, 0.5, 1, 가운데 그대로 (`HomeSky.kt:263-267`) | 다름 |
| Sky Moon 바다, 크레이터 | 바다 타원 4개 100% + 흐림 6, 크레이터 9개 안쪽 그림자(1, 1.5, 흐림 2, `#6B6185` 55%) + 흰 50% 테두리빛 (`203:1081`~`203:1093`) | 바다 원 4개 45%, 크레이터 원 5개 50%, 그림자 없음 (`HomeSky.kt:82-83`, `241-273`) | 다름 |

### 2. Mission Play (`400:1039`)

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| Top Bar 타임라인 바 | 높이 4, `radius/full`, 바탕 `mission/timer-track` 18%, 남은 시간 흰색 (`494:8192`) | 4, 끝까지 둥금, `TimerTrack` 18%, 흰색 (`feature/mission/.../MissionFrame.kt:138`, `238`) | 같음 |
| Top Bar 10초 남음 | 남은 시간 `status/error` (`1614:8220`) | `statusError` (`MissionFrame.kt:213`) | 같음 |
| Top Bar 바와 글 사이 | `space/20` (`373:7574`) | 20 (`MissionFrame.kt:139`) | 같음 |
| Top Bar 상태 글 | `Mission/Label` Bold 24/32, 자간 0, `fixed/white` (`373:7575`) | `Headline/Large` 고쳐 Bold 24/32, 자간 -2% 남음 (`MissionFrame.kt:166-170`) | 다름 |
| Mission Key 높이, 모서리 | 56(`size/mission-key-h`), `radius/tile` 12 (`373:7596`) | 56, `radiusTile` (`MissionParts.kt:49-50`, `QuickMathScreen.kt:61-62`) | 같음 |
| Key 글자 Default 칠 | `mission/key-bg` 흰 10% (`373:7596`) | `Fill` 10% | 같음 |
| Key 글자 Pressed 칠 | `mission/key-pressed-bg` 18% (`393:7925`) | `FillPressed` 18% (`MissionParts.kt:182`) | 같음 |
| Key 지우기 Default 칠 | `mission/key-delete-bg` 6% (`373:7598`) | `FillWeak` 6% | 같음 |
| Key 지우기 Pressed 칠 | `mission/key-delete-pressed-bg` 14% (`393:7927`) | 18%(모든 키 같은 `FillPressed`) (`MissionParts.kt:182`, `QuickMathScreen.kt:169`) | 다름 |
| Key 확인 Default 칠 | `fixed/white` 100% (`373:7603`) | 흰색 (`QuickMathScreen.kt:167`) | 같음 |
| Key 확인 Pressed 칠 | `mission/key-confirm-pressed-bg` 흰 80% (`393:7929`) | 눌러도 100% 그대로 (`QuickMathScreen.kt:169`) | 다름 |
| Key 글자 스타일 | `Mission/Key` SemiBold 24/32, 자간 0 (`373:7597`) | 빠른 계산 `Headline/Number` SemiBold 28/36 자간 -2% (`QuickMathScreen.kt:199`, `205`). 단어 받기 24(좁으면 22)/36 자간 -2% (`MissionParts.kt:87-91`, `DropWordsContent.kt:67-68`) | 다름 |
| Key 지우기, 확인 아이콘 크기 | 24 (`icon/lg`) (`373:7599`, `373:7604`) | 20 (`iconMd`) (`QuickMathScreen.kt:212`, `218`, `DropWordsContent.kt:256`) | 다름 |
| Key 확인 아이콘 색 | `mission/on-confirm` `#14202E` (`373:7604`) | `#0A0D15` (`core/designsystem/.../MissionColors.kt:77`) | 다름 |
| Key 지우기 아이콘 색 | `fixed/white` (`373:7599`) | `MissionColors.Text` 흰색 | 같음 |
| Mission Answer 크기 | 320x64 (`373:7607`) | 화면 폭 - 40 = 320, 높이 64 (`MissionParts.kt:55`) | 같음 |
| Mission Answer 모서리 | 16 (변수 없음) (`373:7607`) | `radiusTile` 12 (`MissionParts.kt:56`, `PopQuizContent.kt:202`) | 다름 |
| Mission Answer 칠 3상태 | Default 흰 10%, Pressed 18%, Wrong `status/error` (`373:7607`, `393:7931`, `494:8214`) | `Fill`, `FillPressed`, `statusError` (`PopQuizContent.kt:190-193`) | 같음 |
| Mission Answer 글자 | SemiBold 18, 줄 높이 자동, 자간 0, 흰색 (`373:7608`) | `Title/Large` SemiBold 20/28, 자간 -1% (`MissionParts.kt:84-85`) | 다름 |
| Mission Timer | 40 원, 바탕 흰 18% 원판 + 흰 고리(안쪽 85%), 가운데 Bold 14 (`373:7556`) | `MissionTimer`는 정의만 있고 어느 화면에서도 안 불러요 (`MissionFrame.kt:308`) | 앱에 없음 |
| Mission Input 크기 | 320x64 (`373:7609`) | 200x56 (`MissionParts.kt:103-104`) | 다름 |
| Mission Input 모서리 | `radius/16` 16 (`373:7609`) | `radiusTile` 12 (`MissionParts.kt:56`) | 다름 |
| Mission Input 테두리 | 없음 (`373:7609`) | 흰 1px, 오답 빨강 2px (`MissionParts.kt:105`, `132`) | 다름 |
| Mission Input 칠 | `mission/input-bg` 흰 10% (`373:7609`) | `Fill` 10% | 같음 |
| Mission Input 값 글자 | `Mission/Input Large` Bold 28/36, 자간 0 (`373:7610`) | `Headline/Large` Bold 24/32, 자간 -2% (`MissionParts.kt:98-99`) | 다름 |
| Mission Input 커서 | 2x28, `radius/full` (`373:7611`) | 2x24, 모서리 없음 (`MissionParts.kt:108`) | 다름 |
| Mission Input 값과 커서 사이 | `space/4` (`373:7609`) | 4 | 같음 |
| Drop Word 글자 | `Mission/Word` Bold 20/28, 자간 0 (`383:7648`) | `Title/Large` Bold로 고쳐 20/28, 자간 -1% 남음 (`MissionParts.kt:94-95`) | 다름 |
| Drop Word 높이 | 28 (`383:7649`) | 28 (`DropWordsContent.kt:149`) | 같음 |
| Mission Ring | 280 고리(바탕 15% 원판, 흰 호 안쪽 95.7%), 숫자 ExtraBold 120, 안내 SemiBold 15 흰 60% (`383:7650`) | 고리 없음. vibrate 아이콘 48 + Bold 120 숫자 + SemiBold 16 안내 (`ShakeShakeContent.kt:64-66`, `136`) | 앱에 없음 |

### 3. Sky Scene (`400:1040`)

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| Home Sky 크기 | 360x420 (`227:8849`) | 420 (`feature/home/.../HomeScreen.kt:109`) | 같음 |
| 하늘 그라데이션 위치(모든 장면) | 위 0, 아래색 0.50, `background/base` 1.00 (각 변형의 Sky Background) | 위 0, 아래색 0.55, 바탕 0.90~1 (`HomeSky.kt:77-78`, `131-137`) | 다름 |
| 새벽 색 | `sky/2` → `sky/5`, glow `sky/4` (Scene=새벽) | `sky2` → `sky4`(라이트 값 `#D3EAF9` 같음) (`HomeSky.kt:179`) | 같음 |
| 한낮 색 | `sky/noon-top` → `noon-bottom`, glow `noon-glow` (Scene=한낮) | `skyNoonTop` → `skyNoonBottom` (`HomeSky.kt:180`) | 같음 |
| 해질녘 색 | `sky/dusk-top` → `dusk-bottom`, glow `dusk-glow` (Scene=해질녘) | `skyDuskTop` → `skyDuskBottom` (`HomeSky.kt:181`) | 같음 |
| 밤 장면(라이트) | `sky/night-top` → `night-bottom`, 별 34개(1~4, 큰 별 빛 번짐 4~8), 달 (Scene=밤, 둥실 밤 위/아래, 밤 떠오름) | 라이트의 밤 시각(19~5시)은 새벽 하늘 + 달, 별 없음. 밤 장면은 다크 모드만 (`HomeSky.kt:45-50`, `143`) | 다름 |
| 다음 날 새벽 | 새벽 색 + Sun B (Scene=다음 날 새벽) | 새벽 색 + 해 | 같음 |
| 빛 덩어리(모든 장면) | 320x168, y210, 장면 glow 색 80%, 흐림 60 | 없음 | 앱에 없음 |
| 해, 달 아래 흐림 가리개 | `Sky Orbit` `fade mask` 0~0.55 불투명, 0.90 투명(해, 달, 별만 가림) | 가리개 없음. 같은 숫자를 하늘색 위치로 씀 (`HomeSky.kt:77-78`) | 다름 |
| 해, 달 자리 | 가운데 x 180, y -28 (Sun A `x60 y-148`, 240) | x 50%, y -28 (`HomeSky.kt:68`, `89`) | 같음 |
| 둥실 | 위 -6, 아래 +6 (둥실 낮/밤 위, 아래) | 6 (`HomeSky.kt:70`) | 같음 |
| 떠오름 시작 자리 | 214 아래 (낮 떠오름 celestial y214, 밤 떠오름 -232 = 밤 -446 + 214) | 220 (`HomeSky.kt:69`) | 다름 |
| 비, 눈 장면 해와 달 | 모두 투명도 0 (아침 비 1 등) | 비, 눈이면 해, 달, 별 안 그림 (`HomeSky.kt:140-141`) | 같음 |
| 아침 비 색 | `weather/rain-day-top` → `-bottom`, glow `rain-day-glow` | 같은 토큰 (`HomeSky.kt:322`) | 같음 |
| 아침 눈 색 | `weather/snow-day-top` → `-bottom`, glow `snow-day-glow` | 같은 토큰 (`HomeSky.kt:320`) | 같음 |
| 밤 비 색 | `weather/rain-night-top` → `-bottom`, 별 없음 | 같은 토큰 (`HomeSky.kt:321`) | 같음 |
| 밤 눈 색 | `weather/snow-night-top` → `-bottom`, 별 없음 | 같은 토큰 (`HomeSky.kt:319`) | 같음 |
| 뒤 빗줄기 | 굵기 2, 길이 10~20, 420 높이당 42개, 불투명 100% (rain 168개/1680) | 굵기 1.5, 길이 8.4~22.4, 70개, 투명도 27~55% (`HomeSky.kt:278`, `281`, `286-287`, `351`) | 다름 |
| 뒤 눈송이 | 지름 3~7, 420당 30개, 불투명, 빛 번짐 낮 2, 밤 4 (snow 60개/840) | 지름 3~7, 50개, 투명도 42~85%, 빛 번짐 없음 (`HomeSky.kt:279`, `282`, `339-341`) | 다름 |
| 입자 색 | 아침 비 `weather/rain-day-drop`, 그 밖 `weather/particle` | 같음 (`HomeSky.kt:332`) | 같음 |
| Weather Front 비 개수, 굵기, 길이 | 800당 14개, 굵기 2, 길이 18~29 (`227:8850` 아침/밤 비) | 14개, 2, 18~28 (`HomeSky.kt:406-410`, `414`) | 같음 |
| Weather Front 비 투명도 | 100% | 60% (`HomeSky.kt:413`) | 다름 |
| Weather Front 눈 개수 | 800당 12개 | 12개 (`HomeSky.kt:407`) | 같음 |
| Weather Front 눈 크기 | 아침 6~9, 밤 6~10 | 5~8 (`HomeSky.kt:411-412`) | 다름 |
| Weather Front 눈 빛 번짐, 투명도 | 100%, 그림자 빛 번짐 아침 3(40%), 밤 5(50%) | 60%, 빛 번짐 없음 (`HomeSky.kt:378-383`, `413`) | 다름 |
| Ring Plain 아침 색 | `sky/2` 0 → `sky/5` 0.5 → `background/base` 1 (`269:9011` Time=아침) | 같음 (`RingScreens.kt:78`) | 같음 |
| Ring Plain 아침 빛 덩어리 | 320x320, y400, `sky/4` 80%, 흐림 60 (Time=아침 glow) | 없음 (`RingScreens.kt:74-80`) | 앱에 없음 |
| Ring Plain 밤 | `sky/night-top` → `night-bottom` 두 단계, glow 0% (Time=밤) | 같음 (`RingScreens.kt:77`) | 같음 |
| W1 해제 완료 뒤 하늘 | Home Sky(해, 달, 날씨) + Home Weather Front 인스턴스 (화면 `269:9568`, `269:9938` 등) | `RingSky` 민 하늘, 날씨 없음 (`RingScreens.kt:279`) | 다름 |

### 4. Onboarding Frame (`1483:49516`)

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| Onboarding Background 그라데이션 | `primary/default` 24% 0 → 0% 0.60 (`1483:49517`) | 같음 (`core/designsystem/.../MorningOnboarding.kt:29-30`, `56-61`) | 같음 |
| Onboarding Background 바탕 | 부품은 칠 없음, O4-1 틀 `#F2F4F9` (`1479:12470`) | `background/base` (`MorningOnboarding.kt:52`) | 같음 |
| Bottom CTA 여백, 사이 | 위 16, 좌우 16, 아래 8, 사이 8 (`1483:49522`) | 같음 (`MorningOnboarding.kt:112-118`) | 같음 |
| Bottom CTA 주 버튼 | Large 56(`size/button-lg`), `radius/button` 12, `Title/Medium`, `primary/default` (`1483:49520`) | `MorningButton` Large, `sizeButtonLg`, `radiusButton`, `titleMedium` (`core/designsystem/.../MorningButton.kt:96-121`) | 같음 |
| Bottom CTA 보조 버튼 | 48(`size/button`), `Body/Large`, `text/secondary` (`1483:49521`) | 같음 (`MorningOnboarding.kt:136`, `143-144`) | 같음 |
| Picker Band 크기, 모서리 | 328x64, `radius/tile` (`1483:49523`) | 64(`WheelItemHeight`), `radiusTile` (`feature/edit/.../EditScreen.kt:457-461`) | 같음 |
| Picker Band 칠 | `surface/card` 100% (`1483:49523`, O4-1 화면도 100%) | `surfaceCard` 60% (`feature/edit/.../FirstRunAlarm.kt:257`) | 다름 |

## 다른 항목

1. **Mission Key 지우기, 확인 아이콘이 작아요(24 → 20)**
   - 피그마: `icon/delete`, `icon/check` 24 (`icon/lg`) (`373:7599`, `373:7604`)
   - 앱: `iconMd` 20 (`QuickMathScreen.kt:212`, `218`, `DropWordsContent.kt:256`)
   - 같은 기존 이슈: 없음 (ISS-111은 크기 토큰 안 쓴 것)
   - 심각도 제안: medium (모든 미션 키보드에 보여요)
2. **Mission Key 확인 아이콘 색이 달라요**
   - 피그마: `mission/on-confirm` `#14202E`
   - 앱: `#0A0D15` (`MissionColors.kt:77`, `MissionHostScreen.kt:206`도 같은 색)
   - 같은 기존 이슈: 없음
   - 심각도 제안: low
3. **Mission Key 지우기 눌림 칠이 진해요(14% → 18%)**
   - 피그마: `mission/key-delete-pressed-bg` 14% (`393:7927`)
   - 앱: 모든 키 `FillPressed` 18% (`MissionParts.kt:182`, `QuickMathScreen.kt:169`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: low
4. **Mission Key 확인 눌림 모습이 없어요**
   - 피그마: 흰 80% (`393:7929`)
   - 앱: 눌러도 흰 100% (`QuickMathScreen.kt:169`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: low
5. **Mission Key 글자 스타일이 `Mission/Key`가 아니에요**
   - 피그마: SemiBold 24/32, 자간 0 (`373:7597`, M3 화면 키도 24/32)
   - 앱: 빠른 계산 숫자 28/36 자간 -2% (`QuickMathScreen.kt:199`, `205`), 단어 받기 24 또는 22 / 36, 자간 -2% (`MissionParts.kt:87-91`, `DropWordsContent.kt:67-68`)
   - 같은 기존 이슈: ISS-105 (미션 글자 크기)
   - 심각도 제안: medium
6. **Top Bar 상태 글, Drop Word 자간이 남아 있어요**
   - 피그마: `Mission/Label` Bold 24/32 자간 0, `Mission/Word` Bold 20/28 자간 0
   - 앱: `Headline/Large` 자간 -2% (`MissionFrame.kt:166-170`), `Title/Large` 자간 -1% (`MissionParts.kt:94-95`)
   - 같은 기존 이슈: ISS-105와 같은 묶음(미션 글자 스타일)
   - 심각도 제안: low
7. **Mission Answer 모서리와 글자가 달라요**
   - 피그마: 모서리 16, 글자 SemiBold 18 (`373:7607`, `373:7608`, M2 화면도 18)
   - 앱: `radiusTile` 12 (`MissionParts.kt:56`), `Title/Large` 20/28 (`MissionParts.kt:84-85`)
   - 같은 기존 이슈: ISS-103(모서리를 12로 고쳤는데 피그마는 16), ISS-105(20으로 고쳤는데 피그마는 18). 두 이슈의 고침 방향을 다시 봐야 해요
   - 심각도 제안: medium
8. **Mission Input이 부품 원본과 달라요(크기, 모서리, 테두리, 글자, 커서)**
   - 피그마 원본: 320x64, `radius/16`, 테두리 없음, `Mission/Input Large` Bold 28/36, 커서 2x28 둥금 (`373:7609`)
   - 앱: 200x56, 12, 흰 1px, Bold 24/32, 커서 2x24 (`MissionParts.kt:103-108`, `56`, `98-99`)
   - 같은 기존 이슈: ISS-103(모서리), ISS-105(글자)
   - 심각도 제안: medium(모서리 12 → 16은 확실), 나머지는 아래 '피그마 확인 필요' 1번 참고
9. **Sky Background 빛 덩어리가 앱에 없어요 (홈, 울림 아침, 배경 미리보기)**
   - 피그마: 장면 glow 색 80%, 흐림 60. 홈 320x168 y210, Ring Plain 아침 320x320 y400 (`119:1233`)
   - 앱: `HomeSky`, `RingSky` 모두 그라데이션만 (`HomeSky.kt:130-138`, `RingScreens.kt:74-80`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: medium (홈 위쪽 하늘 전체 인상이 달라요)
10. **홈 하늘 그라데이션 위치가 달라요(0.5 → 0.55, 끝 1.0 → 0.9)**
    - 피그마: 아래색 0.50, `background/base` 1.00. 0.55~0.90은 해, 달만 가리는 `fade mask` 값이에요
    - 앱: 가리개 값을 하늘색 위치로 씀, 해와 달 가리개는 없음 (`HomeSky.kt:77-78`, `131-137`)
    - 같은 기존 이슈: 없음
    - 심각도 제안: low
11. **해 빛 번짐과 가운데 색 단계가 달라요**
    - 피그마: halo 100% 칠 + 흐림 40, inner glow 100% + 흐림 18, core 단계 0 / 0.70 / 1.00
    - 앱: 방사형 55%, 60%, core 0 / 0.5 / 1 (`HomeSky.kt:79-80`, `216-237`)
    - 같은 기존 이슈: 없음
    - 심각도 제안: low
12. **달 halo가 작고, 무늬가 달라요**
    - 피그마: halo 240 100% + 흐림 40, 본체 단계 0 / 0.75 / 1 왼쪽 위 치우침, 바다 4개 흐림 6, 크레이터 9개 안쪽 그림자
    - 앱: halo 200 30%, 본체 0 / 0.5 / 1 가운데, 바다 4개 45%, 크레이터 5개 50% (`HomeSky.kt:65`, `81-83`, `241-273`)
    - 같은 기존 이슈: 없음
    - 심각도 제안: medium (밤 시각 홈에 늘 보여요)
13. **라이트 모드 밤 시각에 밤 하늘이 아니라 새벽 하늘 + 달이에요**
    - 피그마: `Scene=밤`, `둥실 밤 위/아래`, `밤 떠오름` 모두 `sky/night-*` 색 + 별 34개 + 달. W1 '밤 맑음' 화면도 이 장면을 써요
    - 앱: 다크 모드에서만 밤 장면, 라이트는 새벽 색 + 달 (`HomeSky.kt:41-50`)
    - 같은 기존 이슈: 없음
    - 심각도 제안: medium
14. **해, 달 떠오름 시작 자리가 6 더 아래예요(214 → 220)**
    - 피그마: 낮 떠오름 celestial y 214
    - 앱: `RiseFrom` 220 (`HomeSky.kt:69`)
    - 같은 기존 이슈: 없음
    - 심각도 제안: low
15. **뒤쪽 비와 눈이 가늘고 흐리고 많아요**
    - 피그마: 비 굵기 2, 화면당 42개, 100%. 눈 화면당 30개, 100%, 빛 번짐 낮 2 / 밤 4
    - 앱: 비 1.5, 70개, 27~55%. 눈 50개, 42~85%, 빛 번짐 없음 (`HomeSky.kt:276-287`, `332-354`)
    - 같은 기존 이슈: 없음
    - 심각도 제안: low
16. **Weather Front 비와 눈이 흐리고, 눈이 작아요**
    - 피그마: 투명도 100%, 눈 아침 6~9 / 밤 6~10, 빛 번짐 3(40%) / 5(50%)
    - 앱: 60%, 눈 5~8, 빛 번짐 없음 (`HomeSky.kt:406-414`)
    - 같은 기존 이슈: 없음
    - 심각도 제안: low
17. **W1 해제 완료 뒤에 홈 하늘과 날씨가 없어요**
    - 피그마: W1 화면이 Home Sky + Home Weather Front 인스턴스를 써요(`269:9568` 아침 비, `269:9938` 밤 맑음 등)
    - 앱: `RingSky` 민 하늘(주석: 잠금 화면 위라 같은 하늘을 깔아요) (`RingScreens.kt:265-279`)
    - 같은 기존 이슈: 없음
    - 심각도 제안: medium
18. **배경 고르기 타일이 피그마와 달라요(크기 비율, 모서리, 이름 글자, 체크 모양과 자리, 미리보기 하늘과 시각 글자)**
    - 피그마: 88x128, 모서리 10, 아래 이름 글자(고름 `Caption/Strong` `primary/text`, 안 고름 `Caption/Medium` `text/secondary`), 체크 원 20 오른쪽 위 6, 하늘 미리보기는 Sky Background, 시각 '06:30' `Title/Medium` 16 (`121:362`, `121:270`)
    - 앱: 비율 96/168, 모서리 12, 이름 글자 없음, 둥근 사각 체크 안쪽 8, 두 색 `#8EC5EA` → `#F3D9C0`, '오전 6:30' 14 (`BackgroundPage.kt:74-77`, `236-272`, `AlarmBackgrounds.kt:48`)
    - 같은 기존 이슈: ISS-103(BackgroundPage 모서리가 묶여 있었음)
    - 심각도 제안: low
19. **온보딩 시간 드럼롤 띠가 흐려요(100% → 60%)**
    - 피그마: `Picker Band` `surface/card` 100% (`1483:49523`), O4-1 화면 띠도 100%
    - 앱: 60% (`FirstRunAlarm.kt:257`)
    - 같은 기존 이슈: 없음
    - 심각도 제안: low

## 앱에 없음 (따로)

- `Mission Timer` (`373:7556`): 코드(`MissionFrame.kt:308`)는 있지만 어디서도 안 불러요. 피그마 화면에도 인스턴스가 0개예요.
- `Mission Ring` (`383:7650`): 앱 M4는 고리 없이 아이콘 + 숫자예요(TSK-393 주석). 피그마 화면에도 인스턴스가 0개예요.
- 빛 덩어리 `glow`: 홈 하늘, 울림 아침 하늘 모두 없어요(다른 항목 9번).
- 배경 타일 이름 글자: 다른 항목 18번에 묶었어요.

## 피그마 확인 필요

1. **Mission Input 원본과 화면 인스턴스가 서로 달라요.** 원본 `373:7609`는 320x64, 테두리 없음, Bold 28인데, M1, M3 화면 인스턴스(`373:7661`, `373:7712` 등 9개)는 200x56, 흰 1px 테두리, Bold 24로 덮어썼어요. 앱은 인스턴스 쪽을 따라요. 모서리는 둘 다 16이라 앱 12는 확실히 달라요.
2. **M2 Pop Quiz 화면의 답 줄 칠이 흰 100%예요.** `373:7670` 등 답 줄 인스턴스 칠이 `fixed/white` 100%에 글자도 흰색이라 글이 안 보여요(원본은 흰 10%). 변수를 잘못 묶은 것 같아요.
3. **`Mission Ring` 숫자 스타일 `Mission/Count`, `Mission/Problem`이 ExtraBold예요.** 앱 글꼴은 Regular~Bold 4개뿐이라 ExtraBold를 쓸 수 없어요(ISS-104). 또 `Mission Ring` 안내 글은 15(스타일 없음)인데 `Mission/Hint`는 16/18이에요.
4. **`Mission Timer`, `Mission Ring`, `Picker Band`, `Background Tile`은 화면 페이지 인스턴스가 0개예요.** 남길 부품인지 확인이 필요해요. O4-1 띠는 `drumroll` 부품 안의 `picker band`예요.
5. **`Onboarding Background` 화면 인스턴스 일부(`1483:49675` O4-1 알람 시간 등)에 흰 100% 칠이 덮여 있어요.** 원본은 칠 없음, O4-1 틀 바탕은 `#F2F4F9`라 어느 쪽이 맞는지 확인이 필요해요. 앱은 `background/base`예요.
