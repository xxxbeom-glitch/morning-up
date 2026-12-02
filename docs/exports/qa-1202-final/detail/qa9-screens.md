# [QA 9] 화면 장에 쓰인 부품 다시 보기 결과

- 기준: [QA 8] `qa8-screens.md`의 '다름' 14개. 앱은 HEAD 07152c95 읽기 전용 사본이에요. 라이트만 봤어요.
- 경로 줄임: `core/.../component/` = `core/designsystem/src/main/kotlin/com/lumian/morningup/core/designsystem/component/`, `feature/x/.../` = `feature/x/src/main/kotlin/com/lumian/morningup/feature/x/`.

**다시 본 것 14개: 같음(고쳐짐) 14개, 다름(남음) 0개, 제외 0개**

## 결과표

| 항목 | 피그마 값 | 지금 앱 값 (파일:줄) | 판정 | ISS |
|---|---|---|---|---|
| D0 미루기 버튼 (낮) | 208x60 알약, `button/snooze-bg` #191B1E 10%, Title/Medium `text/primary` (1578:12707) | 208x60 `CircleShape`, `SnoozeBg` 0x1A191B1E, `titleMedium` `textPrimary` (`feature/ring/.../RingScreens.kt:286-311`) | 같음 | ISS-119 |
| D0 미루기 버튼 (밤) | `button/snooze-bg-night` #F2F5FA 20%, `text/on-sky` (1578:12710) | 밤에는 다크 테마로 그려 `SnoozeBgNight` 0x33F2F5FA, `textOnSky` (`RingScreens.kt:295,305`, `feature/ring/.../RingRoute.kt:106`) | 같음 | ISS-119 |
| H1 빈 홈 아이콘 | 28, `primary/text` (138:114) | `EmptyIconSize = 28.dp`, `primaryText` (`feature/home/.../HomeScreen.kt:851,874`) | 같음 | ISS-130 |
| H1 빈 홈 아이콘 원 | 64, `primary/subtle` (138:113) | 64, `primarySubtle` (`HomeScreen.kt:845,873`) | 같음 | ISS-130 |
| H3 더보기 메뉴 그림자 | 0/4, 흐림 20, #1A1F26 14% (138:230) | Material 그림자 0, 우리 그림자 0/4, 20, 14% (`HomeScreen.kt:596,603,627-633`) | 같음 | ISS-130 |
| S1-6A 퀴즈 분야 칩 좌우 | 12 (1290:29306) | `padding(horizontal = space12)` (`core/.../component/MorningChoiceChip.kt:61`) | 같음 | ISS-128 |
| 제목 있는 설정 카드 아래 | 16 | `bottom = space16` (`core/.../component/MorningSettingsCard.kt:59`) | 같음 | ISS-132 |
| 미션 입력칸, 답 줄 모서리 | 16 (373:7661, 373:7670) | `MissionRowRadius = radius16` (`feature/mission/.../MissionParts.kt:57,134`, `PopQuizContent.kt:202`) | 같음 | ISS-103 |
| Z2 종료 타이머 칩 여백 | 왼 16, 오른 20, 위아래 10, 사이 8 (220:3375) | 16/20/10/10, 사이 8 (`feature/sleep/.../SleepPlayerScreen.kt:295-297`) | 같음 | ISS-118 |
| T1-9 환불 안내 i 아이콘 색 | `text/tertiary` (1501:19655) | `textTertiary` (`feature/settings/.../SubscribePage.kt:303`) | 같음 | ISS-133 |
| T1-9 월 구독 카드 테두리 | 각도 그라데이션 1.5 (1455:34033) | `SweepGradient` 5색 (`SubscribePage.kt:79-95,195`) | 같음 | ISS-133 |
| 권한 목록 '정확한 알람' 받침 색 | #3FA9F5 | `PermissionTint.Exact = 0xFF3FA9F5` (`feature/settings/.../PermissionPage.kt:64,139`) | 같음 | ISS-107 |
| T6 자주 묻는 질문 구성 | Tab Chip 3개, 질문마다 카드, FAQ Question (1455:51623) | `MorningTabChip` 3개, 질문마다 `FaqCard`, 'Q.' + Title/Medium (`feature/settings/.../InfoPages.kt:194-233,245-280`) | 같음 | ISS-131 |
| T6 답 아래 버튼 | 테두리 `border/default` 1, r12, 높이 34, 여백 8/12, Body/Small Strong `text/primary`, '알람 권한 체크하기 열기' (1455:51637) | 같은 값 (`InfoPages.kt:299-308`, 글 `feature/settings/src/main/res/values/strings.xml:259`) | 같음 | ISS-131 |

## 남은 다름

없어요.

## 참고

- **T2-2 단계 번호 줄**(QA 8 판정 '앱에 없음'): 개발 42가 만들었어요. 번호 원 22 `primary/subtle`, `Caption/Strong`(12 SemiBold) `primary/text`, 글 사이 8 (`feature/settings/.../PermissionGuide.kt:70,199-214`, ISS-129). T2는 이제 Accordion Card 6개와 Compact 줄이에요(`PermissionPage.kt:333-400`).
- **T3-4 미션 포기 시트 여는 곳**: 이제 알람 편집 '미션 포기 사용하기'를 끌 때 열려요(`feature/edit/.../EditScreen.kt:659`, 시트 `EditScreen.kt:358`, 커밋 31b313cb, ISS-117 해결). 켤 때는 시트 없이 바로 켜요.
- '정확한 알람' 받침 색은 앱이 QA 8이 적은 #3FA9F5와 같아요. 다만 권한 받침 색 기준 자체가 장마다 달라(ISS-135 7번) 그쪽이 정해지면 다시 봐야 해요.
- 피그마 확인 필요였던 M2 보기 칸 흰 100%, Z2 타이머 칩 흰 100%는 ISS-136(4, 5번) 몫이라 보지 않았어요.

## ISS별 판정

| ISS | 판정 |
|---|---|
| ISS-103 | 모두 고쳐짐 (이 파일 몫 1개) |
| ISS-107 | 모두 고쳐짐 (받침 색 기준은 ISS-135 7번) |
| ISS-117 | 모두 고쳐짐 (T3-4 여는 곳) |
| ISS-118 | 모두 고쳐짐 |
| ISS-119 | 모두 고쳐짐 |
| ISS-128 | 모두 고쳐짐 |
| ISS-129 | 모두 고쳐짐 (T2-2 단계 번호) |
| ISS-130 | 모두 고쳐짐 |
| ISS-131 | 모두 고쳐짐 |
| ISS-132 | 모두 고쳐짐 |
| ISS-133 | 모두 고쳐짐 |
