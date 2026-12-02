# [QA 9] 부품 B 다시 보기 (내비, 카드, 시트, 알림) 결과

- 기준: [QA 8] `qa8-components-b.md`의 '다름' 25개. 앱은 HEAD 07152c95 읽기 전용 사본이에요. 라이트만 봤어요.
- 경로 줄임: `core/.../component/` = `core/designsystem/src/main/kotlin/com/lumian/morningup/core/designsystem/component/`, `feature/x/.../` = `feature/x/src/main/kotlin/com/lumian/morningup/feature/x/`.
- 피그마는 두 군데만 읽기로 확인했어요(battery note 모서리, 화면 장 알람 카드 요일). 아무것도 고치지 않았어요.

**다시 본 것 25개: 같음(고쳐짐) 18개, 다름(남음) 2개, 제외 5개**

## 결과표

| 항목 | 피그마 값 | 지금 앱 값 (파일:줄) | 판정 | ISS |
|---|---|---|---|---|
| Top Bar 높이 | 56 (113:153) | `TopBarHeight = 56.dp` (`core/.../component/MorningTopBar.kt:21`) | 같음 | ISS-100 |
| Bottom Nav 말풍선 모서리 | radius/chip 10 (285:7033) | `RoundedCornerShape(BubbleHeight / 2)` = 12 (`core/.../component/MorningBottomNav.kt:131,156`), 개발 42가 손대지 않음 | 다름 | ISS-103 계열 |
| Next Alarm Header Banner 아래 | 25 (285:7046) | `BannerHeaderBottom = 25.dp` (`feature/home/.../HomeScreen.kt:315,543`) | 제외(ISS-135 9번, 값은 이미 25) | ISS-130 |
| List Actions Default 사이 | 4 (285:7109) | `spacedBy(space4, Alignment.End)` (`HomeScreen.kt:578`) | 같음 | ISS-130 |
| List Actions Select 오른쪽 | 8 (285:7109 Select) | `end = layoutScreenMargin + space8` (`HomeScreen.kt:692`) | 같음 | ISS-130 |
| Action Bar Item 아이콘과 글 사이 | 2 (189:1414) | `ActionItemGap = 2.dp` (`HomeScreen.kt:730,782`) | 같음 | ISS-130 |
| Menu Item 아이콘 | 아이콘 20 text/body + 글 (189:1424) | 글만 (`HomeScreen.kt:640-653`) | 제외(ISS-136 7번, 원본 189:1424 깨짐) | ISS-130 |
| 시트 판 그림자 | 없음 (137:696) | 그림자 없음 (`core/.../component/MorningSheetSurface.kt:31-37`) | 같음 | ISS-114 |
| Alarm Card 요일 칸 | 부품 원본은 7개 모두 Day Label Off (112:126) | 정한 요일만 captionStrong primary/text (`HomeScreen.kt:793-812`) | 제외(피그마끼리 다름: 화면 장 알람 카드 `138:218`은 정한 요일 '월'만 보여 앱과 같음) | ISS-100 |
| Alarm Card 토글 | Icon=No (112:126) | `knobIcons = false` (`HomeScreen.kt:528`) | 같음 | ISS-130 |
| Alarm Card Rest Offer 아래, 글 | 아래 20, '내일 다시 켜기' | 아래 `space20` (`HomeScreen.kt:484`), 글 '내일 다시 켜기' (`feature/home/src/main/res/values/strings.xml:26`) | 같음 | ISS-130 |
| Mission Card thumb와 글 사이 | 12 (341:1077) | `thumbGap = space12` (`feature/edit/.../MissionPickPage.kt:147,168`) | 같음 | ISS-132 |
| Mission Card thumb 모서리 | radius/chip 10 | `MissionThumbShape = RoundedCornerShape(radiusChip)` (`MissionPickPage.kt:359`) | 같음 | ISS-103, ISS-132 |
| Mission Slot X 배지 | text/body 칠, 테두리 없음, x text/inverse (524:11923) | `textBody` 원, 테두리 없음, x `textInverse` (`feature/edit/.../EditMissionSlots.kt:130,136`) | 같음 | ISS-096 |
| Mission List Row 글 사이, chevron 사이 | 2, 16 (524:12116) | `PickNameGap = 2.dp`, chevron 앞 `space16` (`EditMissionSlots.kt:63,210,217`) | 같음 | ISS-132 |
| Plus Label 칠 | 방사 그라데이션 #D15EFF 0, #584FD9 0.46, #E33D3D 1 (1305:22786) | `RadialGradient` 3색 0, 0.46, 1 (`core/.../component/MorningPlusLabel.kt:30-60,84`) | 같음 | ISS-133 |
| 편집 카드 아래 여백 | 16 | `bottom = space16` (`core/.../component/MorningSettingsCard.kt:59`) | 같음 | ISS-132 |
| Card Header Subtitle (T5) | 제목 + 설명 (1686:20216) | `subtitle = licenses_card_desc` (`feature/settings/.../InfoPages.kt:99`) | 같음 | ISS-131 |
| FAQ Question | "Q." + Title/Medium 16, 위아래 14 (1686:20459) | 'Q.' + `titleMedium`, 위아래 14 (`InfoPages.kt:160,264-279`) | 같음 | ISS-131 |
| Radio Row | 높이 44, 좌우 24 (148:92) | `sizeRowPlain` 44, 좌우 24 (`core/.../component/MorningRadioRow.kt:191,205,211`) | 같음 | ISS-127 |
| Permission List Row 아이콘 자리 | 40 control/track-off, 아이콘 숨김 (729:7078) | 권한별 색 원 (`feature/settings/.../PermissionStepSheet.kt:72`) | 제외(ISS-135 7번, 받침 색 장마다 다름) | ISS-107 |
| Permission List Sheet CTA 사이 | 8 (1418:14802) | `spacedBy(space8)` (`PermissionStepSheet.kt:277`) | 같음 | ISS-129 |
| battery note 모서리 | radius/chip 10 (원본 1418:14802 안 `1418:14793`, 피그마에서 다시 확인) | `NoteCorner = radiusTile` 12 (`PermissionStepSheet.kt:76,346`) | 다름 | ISS-103 계열 |
| 권한 시트 그림자 | 없음 (1418:14802) | 그림자 없음 (`core/.../component/MorningDialogSheet.kt:182-188`) | 같음 | ISS-114 |
| Slider 레일 | 8 (1244:22321) | 6 | 제외(ISS-135 12번) | 없음 |

## 남은 다름

1. **아래 탭 말풍선 모서리가 12로 피그마보다 둥글어요**
   - 피그마 값: radius/chip 10 (285:7033 말풍선)
   - 앱 값: `RoundedCornerShape(BubbleHeight / 2)` = 12 (`core/.../component/MorningBottomNav.kt:156`)
   - 관련 ISS: ISS-103 계열 (QA 8 다른 항목 18)
   - 심각도 제안: low
2. **권한 시트 배터리 안내 칸 모서리가 12예요**
   - 피그마 값: radius/chip 10 (원본 1418:14802 안 battery note `1418:14793`)
   - 앱 값: `NoteCorner = MorningDimens.radiusTile` 12 (`feature/settings/.../PermissionStepSheet.kt:76,346`). 코드 주석은 근거로 `765:13978`(radius/tile)을 들지만 이 노드는 피그마에 없어요
   - 관련 ISS: ISS-103 계열 (QA 8 다른 항목 8)
   - 심각도 제안: low

## 참고

- 알람 카드 요일: 부품 원본(112:126)은 7개 모두 보이지만, 화면 장의 알람 카드(예: `138:218`)는 정한 요일만 보여요. 앱은 화면 장과 같아요. 피그마끼리 다른 값이라 ISS-135에 더할 후보예요.
- Menu Item 아이콘은 원본이 깨져(ISS-136 7번) 개발 42가 글만 남겼어요. 원본이 고쳐지면 다시 봐야 해요.
- '앱에 없음'이던 Accordion Card와 Step은 개발 42가 새로 만들었어요(`feature/settings/.../PermissionGuide.kt:76-214`). 권한 시트 Step=All 묶음 라벨은 여전히 없어요(ISS-129: 쓰는 화면이 없어 뺌).

## ISS별 판정

| ISS | 판정 |
|---|---|
| ISS-096 | 모두 고쳐짐 |
| ISS-100 | 모두 고쳐짐 (요일은 제외) |
| ISS-103 | 남음 2개 (말풍선, battery note) |
| ISS-107 | 제외 (받침 색은 ISS-135 7번) |
| ISS-114 | 모두 고쳐짐 |
| ISS-127 | 모두 고쳐짐 |
| ISS-129 | 모두 고쳐짐 |
| ISS-130 | 모두 고쳐짐 (배너 25, 메뉴 아이콘은 제외) |
| ISS-131 | 모두 고쳐짐 |
| ISS-132 | 모두 고쳐짐 |
| ISS-133 | 모두 고쳐짐 |
| ISS-135 | 제외 |
| ISS-136 | 제외 |
