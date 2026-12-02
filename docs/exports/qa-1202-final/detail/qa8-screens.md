# [QA 8-7] 화면 장에 쓰인 부품 + T3-4 미션 포기 시트 찾기 (TSK-445, 12-02)

- **같음 24개, 다름 14개**, 앱에 없음 1개, 대상 아님 6개(그중 피그마 확인 필요 2개)
- 피그마 파일 `MazZLYfaQndMh9AxlRcz2v`, `화면` 페이지 `30:2`. 앱은 HEAD(d2430f24) 사본 기준이에요. 라이트만 봤어요.
- T3-4 결론: **피그마에 여는 곳 연결 없음.** 앱도 T3-4 시트를 여는 화면(실험실)에 들어가는 길이 없어요(ISS-117 그대로). 자세한 것은 맨 아래 2장.

## 0. 본 범위

### 본 구역 (이름이 '확정 /'으로 시작하는 구역 13개, 장 152개)
| 구역 | 노드 | 장 수 |
|---|---|---|
| 확정 / 1 온보딩 (O) | `559:7789` | 8 |
| 확정 / 2 알람 탭 홈 (H) | `399:7373` | 18 |
| 확정 / 2 홈 하늘 장면 (H0) | `399:7374` | 17 |
| 확정 / 3 알람 편집 (S) | `399:7375` | 20 |
| 확정 / 3 알람 편집: 미션 섬네일 도형 아이콘 | `1168:17778` | 1 |
| 확정 / 4 알람 울림 (D, M) | `399:7376` | 19 |
| 확정 / 4 미션 포기 따라 쓰기 (M) | `1165:17736` | 5 |
| 확정 / 5 알람이 울린 뒤 (W) | `399:7377` | 20 |
| 확정 / 6 잠들기 탭 (Z) | `399:7378` | 6 |
| 확정 / 7 설정 탭 (T, P) | `399:7379` | 23 |
| 확정 / 7 나중용 권한 시트 (PL) | `741:12712` | 4 |
| 확정 / 7 권한 경고 (S0-2, S0-3) | `1153:15050` | 2 |
| 확정 / 8 푸시 알림 (N, W) | `1313:11208` | 2 |
| 확정 / 9 홈 권한 안내 모음 | `1314:11208` | 5 |

### 뺀 것 (구역 이름으로 판단)
| 이름 | 노드 | 뺀 이유 |
|---|---|---|
| 결정 필요 (사용자 답 기다림) | `1310:11208` | 확정 전, 다크 확인 장 포함 |
| TSK-318 빠진 푸시 알림: 이대로 갈까요? | `1373:10800` | 확정 전 |
| 작업 중 / plus 라벨 원본 (사용자가 그림) | `1308:20130` | 작업 중 |
| 작업 중 / 앱 아이콘 최종 (번개모양 1) | `1310:11212` | 작업 중 |
| 알람화면수정안 | `1559:12621` | 구역 밖 낱장 '수정안' |
| [미션] M3 Quick Math 플레이_수정안 | `1559:12650` | 구역 밖 낱장 '수정안' |
| [미션] M1 Drop Words 플레이_수정안 | `1559:12757` | 구역 밖 낱장 '수정안' |
| [미션] M4 Shake Shake 플레이_수정안 | `1559:12931` | 구역 밖 낱장 '수정안' |

`보관 (이전안)` 페이지(`137:708`)는 다른 페이지라 처음부터 보지 않았어요. 다만 T3-4 찾기에서 옛 T3 장 위치를 확인하려고 노드 id만 열어 봤어요.

## 1. 부품 인스턴스 개수

맨 바깥 인스턴스만 셌어요(부품 안에 든 부품은 세지 않음). **모든 인스턴스의 원본이 `디자인 시스템` 페이지에 있어요.** 다른 페이지 원본, 다른 파일 원본, 원본이 지워진 인스턴스는 0개예요.

| 부품 | 개수 | 화면 ID별 |
|---|---|---|
| Setting Row | 215 | S0-1 10, S0 30, S1-1 10, S9-2 10, S6 10, S9 20, S4 20, S1-8A 10, S1-9A 10, S1-6A 10, S1-3A 10, S1-4A 10, S1-5A 10, S0-2 5, S0-3 5, T1-6 4, T1-4 4, T1-7 4, T1 12, T3-4 3, P5 4, P6 4 |
| Status Bar | 179 | 모든 화면 장(H 18장, H0 17, S 22, D 6, M 18, W 20, Z 6, T, P, PL 27, O 7, H2-10~12 3) |
| Alarm Card | 140 | H 54, H0 51, W1 18, PL2 8, H2-10~12 9 |
| Day Chip | 148 | S 계열 반복 카드 7개씩(S1-6A는 분야 칩 8개를 더해 15) |
| Mission Key | 124 | M1 80, M1-1 20, M3 12, M3-1 12 |
| Card Header | 78 | S 계열 76, T5 1, T3-4 1 |
| Mission Slot | 80 | S 계열 |
| Radio Row | 103 | S5 47, S5-2 47, Z2-1 6, T1-7 3 |
| Home Sky | 48 | H 18, H0 17, W1 6, PL2 4, H2-10~12 3 |
| Next Alarm Header | 48 | H, H0, W1, PL2, H2-10~12 |
| List Actions | 48 | H, H0, W1, PL2, H2-10~12 |
| Bottom Nav | 55 | H 15, H0 17, W1 6, Z1 2, T 8, PL2 4, H2-10~12 3 |
| Nav Row | 51 | T5 4, T1-5 6, T1-6 5, T1-4 5, T1-7 5, T1 16, P5 5, P6 5 |
| Accordion Card | 51 | T2 36, T2-2 15 |
| Button | 53 | H1 1, S 32, D0 8, W2 2, T 9, O4-1a 1 |
| Top Bar | 45 | S 22, T 23 |
| Nav Bar (시스템) | 48 | S 13, M 18, Z2-1 1, T 8, O 8 |
| Time Drumroll | 22 | S 20, O4-1 1, O4-1a 1 |
| Sheet Header | 22 | S 13, Z2-1 1, T 8 |
| Count Stepper | 21 | S 20, T1-6 1 |
| Tab Chip | 23 | S5 10, S5-2 10, T6 3 |
| Drop Word | 20 | M1 16, M1-1 4 |
| Ring Plain | 20 | D0 6, W2 6, W3 4, W4 4 |
| Action Bar Item | 14 | H3-1 5, H3-2 4, H3-3 5 |
| Mission Top Bar | 15 | M |
| icon/circle-alert-filled | 17 | 홈 권한 띠 모음 10, H2-10~12 3, PL2 4 |
| Hold Bar | 12 | W2 4, W3 4, W4 4 |
| Home Weather Front | 12 | H0 8, W1 4 |
| FAQ Question | 9 | T6 |
| Play Button | 8 | S0-2 4, S0-3 4 |
| Mission Answer | 8 | M2 4, M2-1 4 |
| Tab Item | 8 | Z1 |
| Mission Input | 7 | M1 4, M3 1, M1-1 1, M3-1 1 |
| Crazy Mode Banner | 7 | T1-6, T1-4, T1-7, T1 2, P5, P6 |
| Snackbar | 6 | H6 4, H7 2 |
| Wake Dialog | 6 | W1 |
| Button Alt | 7 | S1-8A~S1-5A 6, O4-1a 1 |
| Onboarding Background, Bottom CTA | 7씩 | O |
| Mission Card | 5 | O4-4 |
| CTA Sub Button | 5 | T2-2 3, T2 2 |
| Permission List Sheet | 5 | PL2 4, H2-11 1 |
| Mission List Row | 4 | S1-1 |
| Choice Chip | 4 | S6 |
| Ghost Pill Button | 4 | M5 |
| Icon Button | 4 | Z2 계열 |
| icon/delete 4, icon/pause 4, icon/timer 4 | | M5, Z2 계열 |
| Dialog | 4 | S0-1, S0-2, S0-3, T1-4 |
| Plus Label / Small | 3 | S1-8A, S1-9A, T1-8B |
| Menu Item | 2 | H3 |
| Motion Slot (T2-2 셋, T3-4, P5, P6, S1-3A, S1-4A, S1-5A) | 1씩 | 해당 장 |
| 움직임 부품(Motion Waves 4, Motion Fullscreen, Motion Battery Dialog, Motion Overlay Toggle, Motion Notification Dialog) | 1씩 | O2-2, O2-3, O2-4, O4-1a |
| 낱개 아이콘(icon/alarm-clock, volume, bell-ring, x, info, check) | 1씩 | H1, S6, S1-8A, M2-1, T1-9 |

### (a) 디자인 시스템에 없는 것: 화면에서 손으로 그린 부품 모양

인스턴스가 아니고 프레임으로 그린 것 중 부품처럼 보이는 것이에요. 피그마 쪽 정리 후보예요(앱 판정과는 별개).

| 그린 것 | 노드 (예) | 어디 | 비고 |
|---|---|---|---|
| Popup Menu (112, r12, 그림자 20/4 14%) | `138:230` | H3 | Menu Item은 부품, 틀은 손그림 |
| Action Bar (선택 모드) (알약, 여백 8, 사이 4, 그림자 20/4 8%) | `184:1480` | H3-1, H3-2, H3-3 | Action Bar Item만 부품 |
| Bottom Sheet 틀 (위 r20, `background/elevated`) | `522:581` 등 22곳 | S, Z2-1, T | Sheet Header만 부품 |
| card/반복, card/기상 미션, card/Crazy Mode, card/알람 사운드 | `1542:12345` 등 | S 계열 77곳 | 설정 카드 틀은 부품이 아님 |
| card/핵심 등 T1 카드, card/미션 포기 등 T3-4 카드, T6 질문 카드 9개 | `1363:17333`, `1414:48451`, `1455:51627` | T | |
| button (232x52, r14) | `1511:13623` | S1-8A, S1-9A | 예제 그림 안이라 대상 아님 |
| 보기 칩 (r12, 15 Bold) | `1290:29294` | S1-6A | 예제 그림 안 |
| 종료 타이머 칩 (알약) | `220:3375` | Z2 계열 4곳 | 아래 피그마 확인 필요 |
| tab bar, thumbnail | `538:11922`, `220:1534` | Z1 | Tab Item만 부품 |
| button/line (테두리 버튼, r12, 34) | `1455:51637` | T6 | |
| number (22 원) | `1414:48578` | T2-2 3장 | |
| plan/월 구독, plan/연 구독, badge/무료 체험, badge/준비 중, info/환불 및 이용 안내, bottom/cta | `1455:34033` 등 | T1-9 | |
| img/app-logo | `1514:12912` | T1-8B | |
| Play Button / 멈춤 (28 원) | `1459:33518` | O4-3 | **DS에 Play Button 부품이 있는데 따로 그림** |
| jukebox/포커스 카드, waveform | `1459:33464`, `1459:33470` | O4-3 | |
| animation slot | `1479:12549` | O2-2, O2-3, O2-4 | |
| Bottom Modal | `1479:12513` | O4-1a | 시스템 권한 창 흉내, 대상 아님 |
| Permission Banner (r20, 70) | `765:13476` 등 17곳 | PL2, H2 계열 | 부품 아님 |
| button/켜기, button/보기 (r10, 32) | `1455:34993`, `1537:20030` | 홈 권한 띠 | |
| Keyboard (시스템), key/* | `1165:17761` | M5 | 시스템 키보드 그림, 대상 아님 |
| notification/* 알림 창 | `1373:11034` 등 | 푸시 알림 모음, T1 | 시스템 알림 그림, 대상 아님 |

숨은 옛 그림: S0-2, S0-3 `card/기상 미션` 안 숨긴 `mission grid`에 옛 미션 이름(타이핑, 4지선다, 두더지 잡기, 인물 퀴즈) 칸이 남아 있어요(`1153:15088` 등). 보이지 않아 판정 대상은 아니고, 정리 후보예요.

### (b) 인스턴스에서 덮어쓴 값과 앱 대조

덮어쓴 값 중 원본과 실제로 값이 다른 것만 골랐어요. 같은 변수의 라이트, 다크 차이, 자동 배치로 생긴 폭과 높이 차이는 뺐어요.

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| D0 '미션 시작' 모서리 | 12 → 999 알약, 208x60 (`114:1317`, `217:2809`, `1218:21446`) | Pill 208x60, CircleShape (`core/designsystem/.../component/MorningButton.kt:38-39,95-101`, `feature/ring/.../RingScreens.kt:178`) | 같음 |
| D0 미루기 버튼 (낮) | 버튼 208x60 알약, 칠 `button/snooze-bg` #191B1E 10%, 글 Title/Medium 16 SemiBold `text/primary` (`1578:12707`) | 칠 없는 글자 버튼, `bodySmall` 13, `textBody` (`feature/ring/.../RingScreens.kt:246-262`) | 다름 |
| D0 미루기 버튼 (밤) | 칠 `button/snooze-bg-night` #F2F5FA 20%, 글 `text/on-sky` (`1578:12710`) | 위와 같은 글자 버튼 (`RingScreens.kt:246-262`) | 다름 |
| 알람 카드 꺼짐 정보 투명도 | 0.45 (`I138:218;112:109` 등 49곳) | `OFF_ALPHA = 0.45f` (`feature/home/.../HomeScreen.kt:112,506`) | 같음 |
| H1 빈 홈 아이콘 | 28, 선 `primary/text` #0A5DD0 (`138:114`) | `iconLg` 24, `primaryDefault` #0B6CF0 (`feature/home/.../HomeScreen.kt:806-810`) | 다름 |
| H1 빈 홈 아이콘 원 칠 | 64 원, #EEF5FF `primary/subtle` (`138:113`) | 64 원, `surfaceCard` 흰색 (`HomeScreen.kt:800-803`) | 다름 |
| H3 더보기 메뉴 그림자 | 20/4 #1A1F26 14% (`138:230`, 손그림) | Material `DropdownMenu` 기본 그림자 (`HomeScreen.kt:572-578`) | 다름 |
| H3 더보기 메뉴 폭, 모서리, 칠, 줄 | 112, r12, `surface/card`, 줄 48 Body/Medium `text/body` (`138:230`) | 112, `radiusTile` 12, `surfaceCard`, 48 (`HomeScreen.kt:576-577,596-613`) | 같음 |
| H3-1 선택 바 | 알약, 여백 8, 사이 4, 그림자 20/4 8% (`184:1480`) | `radiusFull`, `space8`, `space4`, `shadow/float` (`HomeScreen.kt:705-711`) | 같음 |
| S6 볼륨 아이콘 | 20, `text/body` (`1412:11584`) | 20, `textBody` (`feature/edit/.../DetailPages.kt:65,171-175`) | 같음 |
| S1-6A 퀴즈 분야 칩 좌우 여백 | Day Chip 인스턴스 좌우 0 → 12 (`1290:29306`~`1290:29313`) | `MorningChoiceChip` 좌우 여백 없음 (`core/designsystem/.../component/MorningChoiceChip.kt:47-53`, 사용 `feature/edit/.../MissionPickPage.kt:324-331`) | 다름 |
| S1-6A 퀴즈 분야 칩 높이, 모서리, 칠 | 36, r10, 안 고름 `background/raised` 50% + Body/Small `text/tertiary` (`1290:29306`) | 36, `radiusChip` 10, 같은 칠과 50% (`MorningChoiceChip.kt:24-25,42-58`) | 같음 |
| 제목 있는 설정 카드 안 여백 | 위 24, 좌우 24, **아래 16** (`1455:34610`, `1455:34622`, `1455:34709`, `141:1827`) | 위아래 모두 24 (`core/designsystem/.../component/MorningSettingsCard.kt:45-48`) | 다름 |
| T1 설정 메인 카드 | 위아래 4, 줄 60, 좌우 24 (`1455:34405`) | 위아래 4, 줄 44 + 위아래 8, 좌우 24 (`feature/settings/.../SettingsScreen.kt:213-230`) | 같음 |
| 시트 몸체 | 위 모서리 20, `background/elevated` (`522:581`, `1414:48937`) | `radiusCard`, `backgroundElevated` (`core/designsystem/.../component/MorningSheetSurface.kt:32`) | 같음 |
| M1, M3 입력칸 값 글자 | 28 → 24 Bold, `Mission/Label` (`I373:7661;373:7610` 등 7곳) | `headlineLarge` Bold 24 (`feature/mission/.../MissionParts.kt:96-97`) | 같음 |
| 입력칸 테두리, 오답 | 흰 1px, 오답 2px `status/error`와 값 글자 빨강 (`373:7661`, `499:14`) | 1dp `MissionColors.Text`, 오답 2dp `statusError` (`MissionParts.kt:105-106,132,140`) | 같음 |
| 입력칸, 답 줄 모서리 | 16 (`373:7661`, `373:7670`) | `radiusTile` 12 (`MissionParts.kt:56`) | 다름 |
| Mission Key 아이콘 색 | `fixed/white` (`I373:7656;373:7599;351:10638` 등 21곳) | `MissionColors.Text` (`feature/mission/.../QuickMathScreen.kt:211`) | 같음 |
| M2-1 오답 X 아이콘 | 흰색 (`494:8241`) | `Color.White` (`feature/mission/.../PopQuizContent.kt:164`) | 같음 |
| M2, M2-1 보기 칠 | 10% 흰 → `fixed/white` 100%로 덮어씀, 글자도 흰색이라 안 보임 (`373:7670`, `373:7672`, `373:7674`, `373:7676`, `494:8227`) | `MissionColors.Fill` (`PopQuizContent.kt:186-196`) | 대상 아님(피그마 확인 필요) |
| Z2 재생 버튼 아이콘 | 36, `text/inverse` (`220:3369`) | 36, `textInverse` (`feature/sleep/.../SleepPlayerScreen.kt:69,251`) | 같음 |
| Z2 종료 타이머 칩 여백 | 위 10, 오른 20, 아래 10, 왼 16, 사이 8, 아이콘 20 (`220:3375`) | 좌우 16, 위아래 10, 사이 6+2, 아이콘 20 (`SleepPlayerScreen.kt:269-282`) | 다름 |
| Z2 종료 타이머 칩 칠 | `fixed/white` 100%, 글자 #F2F5FA라 안 보임 (`220:3375`) | 흰 10% (`SleepPlayerScreen.kt:269`) | 대상 아님(피그마 확인 필요) |
| T1-5 바깥 링크 아이콘 | `text/tertiary` (`I1363:17489;137:651;1257:29041`) | `textTertiary` (`feature/settings/.../SettingsScreen.kt:345`) | 같음 |
| T1-9 아래 CTA 버튼 | 흰 칠 `surface/card`, 글 `fixed/plus-button-2` #3A2A7A Title/Medium (`1455:34089`) | `Color.White`, `PlusButton2` (`feature/settings/.../SubscribePage.kt:353,361`) | 같음 |
| T1-9 CTA 위 체크 아이콘 | 흰색 (`1455:34086`) | `Color.White` (`SubscribePage.kt:342`) | 같음 |
| T1-9 환불 안내 i 아이콘 색 | 16, `text/tertiary` (`1501:19655`) | 16, `textSecondary` (`SubscribePage.kt:257`) | 다름 |
| T1-9 월 구독 카드 테두리 | 각도 그라데이션 1.5 (`1455:34033`) | 단색 `PlusButton2` 1.5 (`SubscribePage.kt:149`) | 다름 |
| T1-9 무료 체험 배지 | #5E47C1, 알약, 좌우 14 위아래 6 (`1455:34036`) | `PlusBadge` #5E47C1, 좌우 14 위아래 6 (`SubscribePage.kt:199-200`) | 같음 |
| O4-4 미션 카드 안 여백 | 위 16 → 12, 좌우 16 (`1479:12532`~`1479:12536`) | 위아래 12, 좌우 16 (`feature/edit/.../FirstRunAlarm.kt:258`) | 같음 |
| O4-4 '미션 없이' 썸네일 | 그림 → `background/raised` (`I1479:12536;341:1056`) | `backgroundRaised` (`FirstRunAlarm.kt:222`) | 같음 |
| O4-3 재생 버튼 | 28 원 `primary/default`, 아이콘 14 (`1459:33518`, 손그림) | 28, `primaryDefault`, 14 (`feature/edit/.../FirstRunJukebox.kt:285,327-328`) | 같음 |
| 홈 권한 띠 | r20, 여백 20/16, 사이 12, `shadow/card` (`765:13476`) | `radiusCard`, `space20`/`space16`, `space12`, `MorningShadows.card` (`feature/settings/.../PermissionBanner.kt:76-86`) | 같음 |
| 홈 권한 띠 '켜기' 버튼 | `primary/default` 칠, r10, 좌우 14 위아래 6, Body/Medium Strong (`1455:34993`) | 같은 값 (`PermissionBanner.kt:37-38,109-113`) | 같음 (ISS-101은 HEAD에서 고쳐짐) |
| 권한 목록 아이콘 받침 색(알림, 전체 화면, 다른 앱 위, 위치, 배터리, 방해 금지) | #F2675A, #6D7CF2, #4C8DF0, #F2884B, #34C17A, #9B7BEA (`PL2` `I1418:14803;...`, `I1540:12679;...`) | `PermissionTint` 같은 값 (`feature/settings/.../PermissionPage.kt:80-91`) | 같음 |
| 권한 목록 '정확한 알람' 받침 색 | #3FA9F5 `art/icon/3FA9F5` (`I1540:12679;1418:14782;729:7057`) | `PermissionTint.Exact` #0B6CF0 (`PermissionPage.kt:86`) | 다름 (ISS-107) |
| T6 자주 묻는 질문 구성 | 위 Tab Chip 3개, 질문마다 카드 하나(r20, 위아래 6) 9장, FAQ Question 부품 (`1455:51623`) | 묶음 제목 3개 아래 큰 카드 3장에 접기 줄, 탭 없음, 주석이 옛 시안 `1209:30595`를 가리킴 (`feature/settings/.../InfoPages.kt:150-245`) | 다름 |
| T6 답 아래 버튼 | 테두리 버튼 `border/default` 1, r12, 높이 34, 여백 8/12, Body/Small Strong `text/primary`, 글 '알람 권한 체크하기 열기' (`1455:51637`) | 테두리 없는 글자 버튼 `bodySmallStrong` `primaryText`, 글 '권한 화면 열기' (`InfoPages.kt:236-244`, `res/values/strings.xml:195`) | 다름 |
| T2-2 단계 번호 줄 | 22 원 `primary/subtle`, 12 SemiBold `primary/text` + 단계 글(예: '허용하기'를 눌러 주세요.) (`1414:48578`, 3장 8곳) | 해당 줄과 글 없음 (`feature/settings/` 전체 검색) | 앱에 없음 |
| T3-4 시트 내용 | Sheet Header '미션 포기'를 끌까요? + X, Motion Slot, 설명 한 줄, '끄기' 버튼 (`1414:48937`) | `HideEscapeSheet` = `MotionSheetBody`(제목, 닫기, 움직임, 설명, 확인 버튼) (`feature/settings/.../LabPage.kt:321-329`) | 같음 (단, 여는 길이 없음. 2장) |
| S9, S4, S9-2 시트 뒤 상태 표시줄, Top Bar 칠 | 없음 → `background/base` (`1385:11660`, `1380:11285`) | 시트 뒤 화면 배경 | 대상 아님(시트 아래 배경 칠) |
| S1-8A, S1-9A 예제 버튼 그라데이션, bell-ring 선 굵기 | `1511:13441`, `I1536:19404;...` | 예제 움직임 그림 | 대상 아님(예제 그림) |
| M5 키보드 지우기 아이콘 색 | `fixed/keyboard-text` (`I1165:17818;...` 12곳) | 시스템 키보드 | 대상 아님(시스템 키보드 그림) |
| H0 밤 장면, W1 밤, Z1 하단 메뉴, D0 밤 glow 칠 | `surface/card` → `background/raised`, `sky/night-glow` 등 (`285:7181`, `I227:4677;...`) | 밤, 다크 칠 | 대상 아님(라이트만 봄) |

## 다른 항목

1. **D0 미루기가 버튼이 아니라 작은 글자예요**
   - 피그마 값: `Button/스누즈` 208x60 알약, 칠 `button/snooze-bg`(#191B1E 10%), 글 Title/Medium 16 SemiBold `text/primary`. 밤은 `button/snooze-bg-night`(#F2F5FA 20%), 글 `text/on-sky` (`1578:12707`, `1578:12710`)
   - 앱 값: 칠 없는 'n분 뒤 다시' 글자, `bodySmall` 13 `textBody` (`feature/ring/.../RingScreens.kt:246-262`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: medium
2. **T6 자주 묻는 질문 화면 구성이 확정 장과 달라요**
   - 피그마 값: 탭(Tab Chip) 3개, 질문마다 따로 카드, FAQ Question 부품, 답 아래 테두리 버튼 '알람 권한 체크하기 열기' (`1455:51623`, `1455:51637`)
   - 앱 값: 묶음 제목 3개와 큰 카드 3장에 접기 줄, 탭 없음, 답 아래 파란 글자 버튼 '권한 화면 열기'. 주석은 옛 시안 `1209:30595` (`feature/settings/.../InfoPages.kt:150-245`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: medium
3. **퀴즈 분야 칩에 좌우 여백이 없어요**
   - 피그마 값: 칩 좌우 12 (`1290:29306`~`1290:29313`)
   - 앱 값: `MorningChoiceChip`에 안쪽 좌우 여백이 없어 글자 폭에 딱 붙어요 (`MorningChoiceChip.kt:47-53`, `MissionPickPage.kt:324-331`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: medium
4. **미션 입력칸과 퀴즈 답 줄 모서리 16 → 앱 12**
   - 피그마 값: 16 (`373:7661`, `373:7670`)
   - 앱 값: `radiusTile` 12 (`MissionParts.kt:56`)
   - 같은 기존 이슈: ISS-103 관련(숫자 모서리 묶음)
   - 심각도 제안: low
5. **제목 있는 설정 카드 아래 여백 16 → 앱 24**
   - 피그마 값: 위 24, 좌우 24, 아래 16 (`1455:34610` 등 S 계열 카드, `141:1827`)
   - 앱 값: 위아래 24 (`MorningSettingsCard.kt:45-48`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: low
6. **H1 빈 홈 아이콘 크기, 색, 원 칠**
   - 피그마 값: 아이콘 28 `primary/text` #0A5DD0, 원 #EEF5FF (`138:114`, `138:113`)
   - 앱 값: 아이콘 24 `primaryDefault` #0B6CF0, 원 흰색 `surfaceCard` (`HomeScreen.kt:800-810`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: low
7. **H3 더보기 메뉴 그림자**
   - 피그마 값: 20/4 #1A1F26 14% (`138:230`)
   - 앱 값: Material `DropdownMenu` 기본 그림자 (`HomeScreen.kt:572-578`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: low
8. **Z2 종료 타이머 칩 오른쪽 여백**
   - 피그마 값: 오른 20, 왼 16 (`220:3375`)
   - 앱 값: 좌우 16 (`SleepPlayerScreen.kt:271`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: low
9. **T1-9 환불 안내 아이콘 색**
   - 피그마 값: `text/tertiary` (`1501:19655`)
   - 앱 값: `textSecondary` (`SubscribePage.kt:257`)
   - 같은 기존 이슈: 없음
   - 심각도 제안: low
10. **T1-9 월 구독 카드 테두리가 단색**
    - 피그마 값: 각도 그라데이션 1.5 (`1455:34033`)
    - 앱 값: `PlusButton2` 단색 1.5 (`SubscribePage.kt:149`). 같은 파일 62-66줄에 그라데이션 색 묶음은 있어요
    - 같은 기존 이슈: ISS-106과 같은 화면(글자 크기 건과는 별개)
    - 심각도 제안: low
11. **권한 목록 '정확한 알람' 받침 색**
    - 피그마 값: #3FA9F5 (`I1540:12679;1418:14782;729:7057`)
    - 앱 값: #0B6CF0 (`PermissionPage.kt:86`)
    - 같은 기존 이슈: ISS-107
    - 심각도 제안: low
12. **T2-2 단계 번호 줄이 앱에 없음** (판정 '앱에 없음')
    - 피그마 값: 번호 원 22와 단계 글 (`1414:48578`, T2-2 3장)
    - 앱 값: 없음
    - 같은 기존 이슈: 없음
    - 심각도 제안: medium

## 피그마 확인 필요
| 장 | 노드 | 증상 |
|---|---|---|
| M2 Pop Quiz 플레이, M2-1 오답 | `373:7670`, `373:7672`, `373:7674`, `373:7676`, `494:8227`~`494:8230` | 보기 칸 칠이 `fixed/white` 100%로 덮어써져 흰 칸에 흰 글자라 보기 글이 안 보여요(원본은 흰 10%) |
| Z2 수면 재생 4장 | `220:3375` 등 '종료 타이머 칩' | 칠이 `fixed/white` 100%라 #F2F5FA 글자가 안 보여요 |

## 2. T3-4 미션 포기 시트는 어디서 여나요

### 피그마: **여는 곳 연결 없음**
| 찾아본 곳 | 결과 |
|---|---|
| T3-4 장 | `[설정] T3-4 미션 포기 알림 숨기기 확인 시트 / Light` `1414:48439` (구역 `확정 / 7 설정 탭 (T, P)`). 다크 짝 `1702:29118`은 '결정 필요' 구역 |
| 프로토타입 연결(`reactions`) | 화면 페이지에 연결 143개. T3-4(`1414:48439`)로 가는 연결 0개, T3-4 안에서 나가는 연결 0개. 확정 구역의 연결은 S0 '빈 칸' → S1-1(38개), O 움직임 자동 넘김, H0 하늘 궤도뿐이에요 |
| 흐름 시작점 | 홈 낮밤 궤도, Z2 숨쉬는 빛, 홈 둥실, Flow 1(`522:396` S1-1), Flow 2(`1727:72050` 결정 필요 구역) 10개. T3-4 관련 없음 |
| 화살표(커넥터) | 화면 페이지에 0개 |
| 흐름 설명 글, 주석 | 'T3-4', '미션 포기 알림', '알림 숨기기'가 들어간 글 0개 |
| 구역 이름 | 이름에 '미션 포기'가 든 구역은 `확정 / 4 미션 포기 따라 쓰기 (M)`(M5)뿐이에요 |

**장 안에 보이는 실마리(연결은 아님)**: T3-4 시트 뒤 바탕은 'Crazy Mode' 제목의 옛 T3(실험실) 페이지예요. 카드 `card/미션 포기`(`1414:48451`)의 줄 `row/미션 포기 사용하기`(`1414:48452`, Setting Row State=On, 값 '미션을 못 할 때 뜨는 알림이에요')가 시트를 여는 스위치로 보여요. 하지만 이 바탕 페이지 T3 자체는 확정 화면에 없어요. 옛 T3 장들은 `보관 (이전안)` 페이지의 `[보관 11-28] 확실히 잠깨기 실험실 (T3, D, W, H)` 구역(`1070:13239`)으로 옮겨졌어요(`1084:13841` T3 미션 포기 사용 줄, 옛 T3-4 `1084:13939`).

**지금 확정 화면에서 같은 스위치가 있는 곳**: S0 알람 편집 `card/기상 미션` 맨 아래 `row/미션 포기 사용하기`(예: `1455:34697` 구독 전, `1455:34893` 구독 뒤, `1542:12432` S0-1 등 S 계열 16장). 결정 213(무료 기능이라 기상 미션 카드로 옮김)에 맞는 자리지만, 이 줄에서 T3-4로 가는 연결이나 주석은 없어요.

### 앱 (HEAD)
| 곳 | 하는 일 |
|---|---|
| `feature/settings/.../LabPage.kt:233-235` | T3 실험실 `EscapeCard` 토글을 끄면 `sheet = LabSheet.HideEscape`로 T3-4 시트를 열어요 |
| `feature/settings/.../LabPage.kt:261`, `321-329` | `HideEscapeSheet`(T3-4 모양) |
| `app/.../ui/MorningNavHost.kt:101`, `317-322` | `LabDestination`은 등록만 되고, `navigate(LabDestination)`을 부르는 곳이 앱 전체에 0곳이에요. 그래서 T3-4를 볼 길이 없어요 |
| `feature/edit/.../EditScreen.kt:624-633` | S0 '미션 포기 사용하기' 토글은 시트 없이 바로 켜고 꺼요(`EditViewModel.kt:351-352` `setEscapeUsed`). 끌 때 T3-4 확인을 띄우지 않아요 |

ISS-117 내용(읽기만 함): "실험실 페이지(LabDestination)를 여는 곳이 앱에 없어 T3-4 미션 포기 시트를 폰에서 볼 수 없음"(open, medium). [개발 41] 답: 결정 203, 207로 실험실 진입이 빠졌고, T3-4를 어디서 열지 기획, 디자인 결정이 먼저 필요하다고 적혀 있어요. 이번 확인으로도 **피그마에 여는 곳이 정해져 있지 않다**는 것이 맞아요. 자연스러운 후보는 S0 `row/미션 포기 사용하기`(`1455:34697`)를 끌 때예요(디자인 결정 필요).
