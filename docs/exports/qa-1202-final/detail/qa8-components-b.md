# [QA 8-5] 부품 B (내비게이션, 카드, 시트, 알림) 결과

- 기준: 피그마 `MazZLYfaQndMh9AxlRcz2v` 디자인 시스템 `Navigation` 400:1035, `Card and Display` 400:1036, `Sheet and Feedback` 400:1037, 바텀시트 예제 1244:22297, 구역 밖 Card Header, FAQ Question, Permission List, Permission Skeleton. 라이트만 봤어요.
- 앱: HEAD(d2430f24) 읽기 전용 사본. 경로는 사본 기준이에요(`core/.../component/`는 `core/designsystem/src/main/kotlin/com/lumian/morningup/core/designsystem/component/`, `feature/x/...`는 `feature/x/src/main/kotlin/com/lumian/morningup/feature/x/`).
- 피그마가 최종이라 앱 값이 다르면 앱이 틀린 것으로 판정했어요.

**같음 23개, 다름 25개** (앱에 없음 8개, 대상 아님 3개, 모두 59줄)

이미 고쳐진 것: ISS-086(시트 제목, 손잡이 아래), ISS-090(미션 체크), ISS-092(스낵바), ISS-093(다이얼로그), ISS-098(선택 모드 사이, 쉬기 버튼 모서리), ISS-109(Plus 글자), ISS-102(막 55%), ISS-084(라운드 토큰).

## 결과표

### 내비게이션

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| Top Bar 높이 | 360×56 (113:153 Back, Title Only) | 높이 64 + 위 8 (`core/.../component/MorningTopBar.kt:21,24`) | 다름 |
| Top Bar 뒤로 버튼, 제목 | 버튼 48 @4,4, 아이콘 24 text/primary, 제목 Title/Medium 가운데 (113:153) | 들여쓰기 4, 48, 24, titleMedium (`MorningTopBar.kt`) | 같음 |
| Tab Item (밑줄 탭) | 위 14, 좌우 4, 글과 밑줄 사이 12, 밑줄 2(모서리 1,1,0,0). Selected Body/Medium Strong text/primary + primary/default, Default Body/Medium text/secondary (149:75) | 위 14, 좌우 4, 사이 12, 밑줄 2, 같은 글자와 색 (`feature/edit/.../SoundPage.kt:180-195,209-211`) | 같음 (Tab Chip 전환은 ISS-091 몫) |
| Bottom Nav 5변형 | 알약, 안쪽 8, 사이 8, surface/card + shadow/float, 아이콘 24, 고른 탭 primary/subtle + primary/default, 나머지 text/tertiary (285:7033) | 같은 값 (`core/.../component/MorningBottomNav.kt`) | 같음 |
| Bottom Nav 말풍선 모서리 | radius/chip 10 (285:7033 말풍선) | `RoundedCornerShape(BubbleHeight / 2)` = 12 (`MorningBottomNav.kt:156`) | 다름 |
| Bottom Nav 말풍선 위치, 여백, 꼬리 | y -34, 좌우 10, 위아래 4, 꼬리 10×6 (285:7033) | 같은 값 (`MorningBottomNav.kt:131-160`) | 같음 |
| Next Alarm Header Default | 위 72(layout/header-top), 아래 32, 사이 8, Headline/Large text/primary, Body/Small text/secondary (285:7046) | 같은 값 (`feature/home/.../HomeScreen.kt:285-315`) | 같음 |
| Next Alarm Header Banner | 위 20, **아래 25** (285:7046 Banner) | 아래 `space32` (`HomeScreen.kt:312`) | 다름 |
| Next Alarm Header Select | 높이 194, 제목만 (285:7046 Select) | SelectHeader 194, 가운데 (`HomeScreen.kt`) | 같음 |
| List Actions Default | 버튼 48 두 개, **사이 4** (285:7109) | Row에 사이 없음(0) (`HomeScreen.kt:558`) | 다름 |
| List Actions Select | 왼쪽 24, **오른쪽 8**, 사이 4. 전체 선택 사이 8 Body/Medium text/body, 취소 좌우 16 Body/Medium Strong text/primary (285:7109 Select) | 왼쪽 같음, 오른쪽 0(화면 여백 16만) (`HomeScreen.kt:646`) | 다름 |
| Action Bar Item | 56×48, 아이콘 20 text/primary, **사이 2**, Caption/Medium (189:1414) | 사이 없음, Arrangement.Center (`HomeScreen.kt` ActionItem) | 다름 |
| Menu Item, Popup Menu | 112×48, 좌우 16, 사이 12, **아이콘 20 text/body** + Body/Medium text/body. 메뉴 위아래 8, 모서리 12 (189:1424 실제 장 인스턴스) | 112×48, 글만 있고 아이콘 없음 (`HomeScreen.kt:604`) | 다름 |
| Sheet Header | 위 12, 좌우 24, 아래 16, 사이 16, 손잡이 36×4 control/track-off, 제목 Title/Large, 설명 Body/Small text/secondary 사이 4, 닫기 32 background/base + x 16 (137:696) | 손잡이 위 12, 아래 16, 좌우 24, titleLarge, 사이 4 (`core/.../component/MorningSheetSurface.kt`, `MorningChoiceChip.kt:65`) | 같음 |
| 시트 판 그림자 | 그림자 없음 (137:696 시트 장) | `morningShadow(MorningShadows.float, shape)` (`MorningSheetSurface.kt:36`) | 다름 |
| Sheet Page Header (예제용) | 1244:22313 | 공통 부품 없음(PowerGuardSheet PageHeader는 그림 흉내) | 앱에 없음 |
| Status Bar | 286:7367 | 시스템 | 대상 아님(시스템 표시줄) |
| Nav Bar | 354:1014 | 시스템 | 대상 아님(시스템 내비 바) |

### 카드와 표시

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| Alarm Card 공통 (7변형) | 안쪽 24, 사이 12, radius/card, surface/card, shadow/card, 시각 Headline/Number, 요일 사이 5 (112:126) | 같은 값 (`HomeScreen.kt`, DayGap 5 `:757`) | 같음 |
| Alarm Card 요일 칸 | 7개 모두 Day Label **Off** (text/tertiary Caption/Medium) (112:126) | 정한 요일만 captionStrong primary/text (`HomeScreen.kt:749-757`) | 다름 |
| Alarm Card 토글 | Toggle 인스턴스 **Icon=No** (112:126) | `knobIcons = true` (`HomeScreen.kt:518`) | 다름 |
| Alarm Card Select | 표시 20, 사이 12 (112:126 Select) | 같은 값 | 같음 |
| Alarm Card Rest Offer | 위 24, 좌우 24, **아래 20**, 사이 16, info 투명도 45. 버튼 280×36 radius/chip primary/subtle, Body/Small Strong primary/text, 글 **'내일 다시 켜기'** (112:126 Rest Offer) | 아래 24, 버튼 모양 같음, 글 '이번만 쉬기' (`HomeScreen.kt:546`) | 다름 |
| Alarm Card Resting | rest-note Caption/Strong status/error, 사이 4, 시각과 요일 투명도 45 (112:126 Resting) | 같은 값 (`HomeScreen.kt`) | 같음 |
| Day Label On | Caption/Strong primary/text (1418:62387) | captionStrong primaryText (`HomeScreen.kt:753`) | 같음 |
| Day Label Off | Caption/Medium text/tertiary (1418:62387) | 앱에서 쓰지 않음 | 앱에 없음 |
| Mission Tile | 152×108, 안쪽 16, radius/tile, Selected primary/subtle + 배지 20, Default background/raised, thumb 40 (139:489) | 쓰는 곳 없음 | 앱에 없음 |
| Mission Check | 24, radius/chip 10, On primary/default + 체크 16 primary/on, Off text/disabled 1.5 (341:1053) | 같은 값 (`core/.../component/MorningMissionCheck.kt`) | 같음 |
| Mission Card thumb와 글 사이 | **12** (341:1077) | 기본 `space16` (`feature/edit/.../MissionPickPage.kt:148`, FirstRunAlarm만 12) | 다름 |
| Mission Card thumb 모서리 | thumb 56 radius/chip 10 (341:1077) | `RoundedCornerShape(percent = 22)` 약 12.3 (`MissionPickPage.kt:360`) | 다름 |
| Mission Card 나머지 | 안쪽 16, radius/tile, background/elevated, 이름과 설명 사이 2, Disabled 투명도 45 (341:1077) | 같은 값 (`MissionPickPage.kt:140-200`) | 같음 |
| Mission Slot X 배지 | 20 @44,4, **칠 text/body, 테두리 없음**, x 12 text/inverse (524:11923) | `RemoveBadgeFill` #0B0F16 85% + 흰 테두리 1.5 (`feature/edit/.../EditMissionSlots.kt:62,131`) | 다름 |
| Mission Slot 칸, Empty | 64, radius/tile, Empty background/raised + plus 24 text/tertiary (524:11923) | 같은 값 (`EditMissionSlots.kt`) | 같음 |
| Mission List Row | 위아래 12, 사이 16, thumb 48 radius/chip, 글 사이 **2**, chevron 20 text/tertiary, 글과 chevron 사이 **16** (524:12116) | 글 사이 0, chevron 사이 0(weight), thumb 22% (`EditMissionSlots.kt:188`) | 다름 |
| Crazy Mode Banner | 328×80, radius/tile, 왼쪽 20 오른쪽 16, 사이 12, 16/22 Bold, 부제 투명도 75, 알약 76×32 (1415:46799) | 같은 값 (`feature/settings/.../SubscriptionBanner.kt`) | 같음 |
| Plus Label 칠 | **GRADIENT_RADIAL** #D15EFF 0, #584FD9 0.46, #E33D3D 1 (1305:22786) | `Brush.linearGradient` (`core/.../component/MorningPlusLabel.kt:21`) | 다름 |
| Plus Label 크기, 글자 | 위아래 2, 좌우 6, radius/checkbox, Badge/Plus 11/14 Regular (1305:22786) | 같은 값 (`MorningPlusLabel.kt`) | 같음 |
| Accessibility Guide Step 1~4 | 280×200 r16, 스켈레톤 그림 (407:821) | 움직임 흉내로 그림 (`feature/settings/.../PowerGuardSheet.kt:165-270`) | 대상 아님(움직임 QA 몫) |
| Accordion Card, Accordion Step | 위아래 20, 좌우 24, radius/card, Title/Medium, chevron 16, Open primary/default 1 테두리 (1418:75467, 1418:75415) | HEAD `PermissionPage.kt`는 옛 카드와 줄 모양 | 앱에 없음 |
| Card Header Title, Spaced, Plus | Title/Medium text/primary, Spaced 아래 8, Plus 사이 8 아래 28 (1686:20216) | titleMedium, 같은 색 (`core/.../component/MorningSettingsCard.kt`) | 같음 |
| 편집 카드 아래 여백 | 실제 장 편집 카드 위 24, 좌우 24, **아래 16**, 카드 사이 12 (1686:20216 쓰는 장) | 위아래 모두 24 (`MorningSettingsCard.kt:45-48`) | 다름 |
| Card Header Subtitle (T5 라이선스) | 제목 + 설명 Body/Small text/secondary 사이 4, 아래 8 (1686:20216 Subtitle) | 제목만 (`feature/settings/.../InfoPages.kt:86`) | 다름 |
| FAQ Question | "Q." + 제목 **Title/Medium 16** 사이 4, chevron 16 text/tertiary, 사이 12. 줄 위아래 14, 좌우 24 (1686:20459) | bodyMediumStrong 14, "Q." 없음, 위아래 12 (`InfoPages.kt:205`) | 다름 |

### 시트와 알림

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| Dialog | 312, 안쪽 24, radius/card, surface/card, 그림자 없음, Title/Medium, Body/Medium text/secondary 가운데, 사이 8, 버튼까지 24, 버튼 사이 8 (137:709) | 같은 값, 칠은 backgroundElevated(라이트 값 같은 흰색) (`core/.../component/MorningDialog.kt`) | 같음 |
| Snackbar | 328×52, 안쪽 16, 사이 12, radius/button, text/primary, shadow/float, Body/Medium text/inverse, 되돌리기 Body/Medium Strong sky/2 (137:693) | 같은 값 (`core/.../component/MorningMessage.kt`) | 같음 |
| Wake Dialog | r28, 사이 10, 위 36, 아래 28, background/elevated, shadow/float, Headline/Large, Body/Medium text/body, divider, 확인 56 Title/Medium primary/text (286:7376) | 같은 값 (`feature/ring/.../RingScreens.kt:61-67,278-324`) | 같음 |
| Radio Row | **높이 44, 좌우 24**, 사이 8, radius/tile, Selected Body/Medium Strong primary/text, Default Body/Medium text/primary (148:92) | 높이 `size/row` 36, 좌우 0, 사이 8, 글자와 색 같음 (`core/.../component/MorningRadioRow.kt:172,183,188-189`) | 다름 |
| Select Mark | 189:1410 | 같은 값 (`core/.../component/MorningSelectMark.kt`) | 같음 |
| Permission List Row 아이콘 자리 | 40 control/track-off, 아이콘 숨김 (729:7078) | 권한별 색 원 + 그림 (`feature/settings/.../PermissionStepSheet.kt:239-270`) | 다름 |
| Permission List Sheet CTA 사이 | **8** (1418:14802) | `spacedBy(space4)` (`PermissionStepSheet.kt:276`) | 다름 |
| battery note 모서리 | **radius/chip 10** (1418:14802) | `NoteCorner = radiusTile` 12 (`PermissionStepSheet.kt:76,345`) | 다름 |
| 권한 시트 그림자 | 그림자 없음 (1418:14802) | `morningShadow(MorningShadows.float)` (`core/.../component/MorningDialogSheet.kt:189`) | 다름 |
| Permission List Sheet 나머지 | 위 32, 위쪽만 radius/card, background/elevated, 제목 Title/Large 가운데, 목록 위 24 좌우 16 사이 8, CTA 위 16 좌우 16 아래 8, 1단계 버튼 Disabled background/raised (1418:14802) | 같은 값 (`PermissionStepSheet.kt:152-235`) | 같음 |
| Permission List Sheet Step=All | 필수 권한 / 선택 권한 묶음 라벨 Caption/Strong text/tertiary (1418:14802 All) | enum PermissionStep에 Required, Optional만 | 앱에 없음 |
| Permission List | 묶음 라벨 목록 (740:13630) | 없음 | 앱에 없음 |
| Permission Skeleton (62변형, 묶어 1건) | Type 4종 × Step, 대표 알림 Step 1: 328×360 r24, push 카드 r20 (564:861) | `FirstRunMotion*`의 다른 Motion 부품으로 그림 | 앱에 없음 |
| Info Box Warning, Note (예제용) | 위아래 12, 좌우 16, 사이 8, radius/chip, Warning accent/yellow 18%, Note background/raised, 아이콘 18, Body/Small text/body (1244:22301, 1244:22307) | 쓰는 곳 없음 | 앱에 없음 |
| Slider (예제용) | 레일 **8**, 손잡이 24 + primary/default 2 테두리, 그림자 2/6 16% (1244:22321) | `TrackHeight = 6.dp` (`feature/edit/.../DetailPages.kt:64`) | 다름 |
| Count Stepper | 144×40 r14, 안쪽 4, 사이 8, background/raised, 칸 32 radius/chip control/stepper-button, 아이콘 16, Control/Value, 끝 칸 투명도 30 (1542:22345) | 같은 값 (`core/.../component/MorningValueSwitchRow.kt:63-68,128,232`) | 같음 (비활성 색은 ISS-115 몫) |

## 다른 항목

| # | 제목(증상 한 줄) | 피그마 값 | 앱 값 | 같은 기존 이슈 | 심각도 제안 |
|---|---|---|---|---|---|
| 1 | 위 막대 높이가 64+8로 피그마보다 큼 | 56 (113:153) | 64 + 위 8 | ISS-100 | medium |
| 2 | 홈 알람 카드가 정한 요일만 보여 줌 | 요일 7개 모두 Day Label Off (112:126) | 정한 요일만 primary/text | ISS-100 | medium |
| 3 | 홈 알람 카드 토글 손잡이에 아이콘이 나옴 | Toggle Icon=No (112:126) | `knobIcons = true` | 없음(새로 찾음, QA7은 Icon=Yes로 봄) | low |
| 4 | '이번만 쉬기' 카드 아래 여백과 버튼 글이 다름 | 아래 20, 글 '내일 다시 켜기' | 아래 24, '이번만 쉬기' | 없음(새로) | medium |
| 5 | 시트 판에 그림자가 있음 | 그림자 없음 (137:696) | shadow/float | ISS-114 | low |
| 6 | 권한 시트에 그림자가 있음 | 그림자 없음 (1418:14802) | shadow/float | ISS-114 | low |
| 7 | 권한 시트 아래 두 버튼 사이가 좁음 | 8 | 4 | 없음(새로) | low |
| 8 | 권한 시트 배터리 안내 칸 모서리가 큼 | radius/chip 10 | radiusTile 12 | ISS-103 계열 | low |
| 9 | 권한 줄 아이콘 자리가 권한별 색 원으로 그려짐 | 40 control/track-off, 아이콘 숨김 | 권한별 색 + 그림 | ISS-107 | low |
| 10 | 자주 묻는 질문 줄 글자가 작고 "Q."가 없음 | Q. + Title/Medium 16, 위아래 14 | bodyMediumStrong 14, Q. 없음, 위아래 12 | 없음(새로) | medium |
| 11 | 라이선스 카드에 설명 줄이 없음 | Card Header Subtitle | 제목만 | 없음(새로) | low |
| 12 | 편집 카드 아래 여백이 큼 | 아래 16 | 24 | 없음(새로) | low |
| 13 | 다음 알람 머리 배너형 아래 여백이 다름 | 아래 25 | 32 | 없음(새로, 피그마 값 확인 필요) | low |
| 14 | 홈 목록 버튼 두 개 사이에 간격이 없음 | 사이 4 | 0 | 없음(새로) | low |
| 15 | 선택 모드 바 오른쪽 여백이 없음 | 오른쪽 8 | 0 | 없음(새로) | low |
| 16 | 아래 동작 바 아이콘과 글 사이가 붙음 | 사이 2 | 0 | 없음(새로) | low |
| 17 | 더보기 메뉴 줄에 아이콘이 없음 | 아이콘 20 text/body + 글 | 글만 | 없음(새로, 피그마 원본 확인 필요) | low |
| 18 | 아래 탭 말풍선 모서리가 큼 | radius/chip 10 | 12 (높이의 반) | ISS-103 계열 | low |
| 19 | 미션 카드 그림과 글 사이가 넓음 | 12 | 16 | 없음(새로) | low |
| 20 | 미션 그림 모서리가 비율값 | radius/chip 10 | 22% (약 12.3) | ISS-103, ISS-096 | low |
| 21 | 미션 칸 X 배지 칠과 테두리가 다름 | text/body 칠, 테두리 없음 | #0B0F16 85% + 흰 테두리 1.5 | ISS-096 | low |
| 22 | 미션 고르기 줄 글 사이와 chevron 사이가 없음 | 글 사이 2, chevron 사이 16 | 0, 0 | 없음(새로) | low |
| 23 | Plus 라벨 칠이 직선 그라데이션 | 방사 그라데이션 3색 | linearGradient | 없음(새로) | low |
| 24 | 라디오 줄 높이와 좌우 여백이 다름 | 높이 44, 좌우 24 | 36, 0 | 없음(QA7이 기록만, TSK-435 댓글) | medium |
| 25 | 볼륨 슬라이더 레일이 얇음 | 8 | 6 | 없음(QA7이 기록만) | low |

## 앱에 없음 (참고)

Sheet Page Header(1244:22313), Day Label Off(1418:62387), Mission Tile(139:489), Accordion Card와 Step(1418:75467, 1418:75415), 권한 시트 Step=All(1418:14802), Permission List(740:13630), Permission Skeleton(564:861), Info Box Warning과 Note(1244:22301, 1244:22307). Accordion과 권한 묶음 라벨은 T2 화면에서 쓰는 부품이라 화면 QA에서도 확인해야 해요.

## 피그마 확인 필요

| 노드 id | 증상 |
|---|---|
| 189:1424 | Menu Item 부품 원본 크기가 1696×1830으로 깨져 있어요. 인스턴스는 112×48이에요. 원본 아이콘이 보이는지도 확인이 필요해요 |
| 341:1077 Pressed | Mission Card Pressed 변형 칠이 text/primary 100%라 카드가 검정이고 이름이 안 보여요 |
| 285:7046 Banner | 아래 여백 25가 다른 값(8의 배수, 토큰)과 맞지 않아요 |
| 286:7376 | Wake Dialog 모서리 28과 사이 10에 변수가 없어요 |
| 1542:22345 | Count Stepper 막대 모서리 14에 변수가 없어요 |
| 407:821 | Accessibility Guide 모서리 16에 변수가 없어요 |
| 564:861 | Permission Skeleton 모서리 24(push 카드 20)에 변수가 없어요 |
| 1415:46799 | Crazy Mode Banner 글자(16/22 Bold)에 글자 스타일이 없어요 |
| 112:126 | 알람 카드 토글이 Icon=No예요. QA7 때는 Icon=Yes로 기록돼 있어 바뀐 것인지 확인이 필요해요 |
