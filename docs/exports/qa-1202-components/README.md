# 12-02 [QA 7] 디자인 시스템 구성별 QA (TSK-439, 라이트)

- 사용자 지시(12-02): "컴퍼넌트 별 디자인이 잘 반영됐는지에 대한 QA도 필요해", 이어서 "각 디자인 시스템의 구성별로 각자 판단해보는 QA".
- 8개 구성을 따로 판정했어요. 구성마다 **피그마 정의 → 코드 토큰 → 실제 쓰는 곳** 순서로 보고, 코드에 숫자로 박혀 토큰을 안 쓰는 곳도 찾았어요.
- 피그마: 파일 `MazZLYfaQndMh9AxlRcz2v`, `디자인 시스템` 페이지(`137:704`), 변수와 글자 스타일, `docs/design-system.md`. 앱: `core/designsystem`(theme, component, motion)과 `feature/`, `app/`의 `src/main`(시험 폴더 뺌). 12-02 11시 작업 사본 기준이고, 코드는 읽기만 했어요.
- 구성 1, 5는 `[QA 7-1]`, 2, 3, 4는 `[QA 7-2]`, 6, 7은 `[QA 7-3]` 일꾼이 코드 전체를 읽었어요. 8 부품 대조와 폰 확인은 `[QA 7]`이 했어요.
- 판정: 잘 반영됨 / 일부 / 안 됨. 부품 판정은 같음 / 다름 / 앱에 없음 / 피그마에 없음.

## 구성별 판정 요약

| 구성 | 판정 | 이유 | 이슈 |
|---|---|---|---|
| 1 색 변수(라이트) | **잘 반영됨** | 앱 색 토큰 79개가 피그마에 모두 있고 값 29개가 같아요. 하늘, 날씨, 해와 달에 박힌 색은 0곳이고, 일반 화면에 박힌 색도 몇 곳뿐이에요 | ISS-115 |
| 2 글자 스타일 | **일부** | 토큰 15개 중 14개가 같아요(Body/Large 다름). 토큰 3개는 없어요. `.copy()`나 새 `TextStyle`이 약 30곳이고, 그중 약 25곳이 피그마에 없는 값이에요. 없는 굵기 ExtraBold도 4곳에서 써요 | ISS-085, 104, 105, 106, 109 |
| 3 간격 | **일부** | 간격 토큰 9개와 layout 4개가 같고 358곳에서 써요. 숫자로 박은 간격이 약 105곳이고, 그중 피그마에 없는 값이 약 21곳이에요(10이 약 11곳). `space/28`과 크기 변수 일부는 토큰이 없어요 | ISS-110 |
| 4 라운드 | **안 됨** | 토큰 4개가 옛 값이에요(앱 24/16/16/12, 피그마 20/12/12/10). 토큰 밖 모서리가 약 22곳이라 토큰을 고쳐도 따라 바뀌지 않고, 28, 14처럼 피그마에 없는 값도 있어요 | ISS-084, 103 |
| 5 그림자와 막 | **일부** | 그림자 3개는 값이 같고 20곳 모두 `morningShadow`를 써요. 시트, 다이얼로그 뒤 막은 40%예요(피그마 55%). 시트, 스낵바 그림자 쓰임은 피그마 확인이 필요해요 | ISS-102, 093, 114 |
| 6 아이콘 | **일부** | Lucide 통일은 잘 됐어요(Material 0곳). 부품 크기도 대부분 맞아요. 크기 토큰을 직접 쓴 곳은 8곳뿐이고, 권한 줄 아이콘 2개는 모양과 크기가 달라요 | ISS-107, 111, 112 |
| 7 움직임 | **일부** | 스위치, 라디오, 체크는 견본 값과 같고, 애니메이션 줄이기도 거의 따라요. O1 스플래시는 확정 규칙과 달라요. 애니메이션 자리 17곳 중 9곳은 아직 없어요([개발 40] TSK-437 진행 중) | ISS-108, 113, 116 |
| 8 부품 | **일부** | 43개 중 같음 14, 다름 26, 앱에 없음 2, 피그마에 없음 1이에요. 다른 것은 대부분 라운드와 버튼 상태예요 | ISS-086~101 |

가장 큰 문제는 **라운드**예요. 토큰 4줄만 고쳐도 대부분 맞아요(ISS-084). 다만 숫자로 박힌 모서리 약 22곳(ISS-103)은 따로 고쳐야 해요. 토큰 비교 시험(`FigmaTokenParityTest`)의 기준 파일도 11-17 값이라 이 차이를 잡지 못해요.

## 1. 색 변수 (라이트) — 잘 반영됨

| 단계 | 내용 |
|---|---|
| 피그마 정의 | 쓰는 변수 29개(primary, background, surface, border, text, control, status, button, sky) |
| 코드 토큰 | `LightColorTokens` 79개, 값 29개 같아요. `status/error-fill`, `on-error`, `control/stepper-button`, `button/ghost-bg`, `primary/glow`는 앱 토큰 이름이 없어요. 대신 같은 값(`statusError`, `DangerOn`, `surfaceCard`, `MissionColors.Pill`, `primaryDefault` 24%)을 써요 |
| 실제 쓰는 곳 | 하늘, 날씨, 해와 달에 박힌 색은 0곳이에요. 장면 그림 고정색 약 80곳(미션, 잠들기, 스플래시, 구독 그림)은 허용으로 봤어요 |

| 박힌 곳 | 값 | 기준 | 판정 |
|---|---|---|---|
| `settings/PermissionPage.kt:86` | 정확한 알람 받침 #0B6CF0 | 문서는 #3FA9F5, 피그마 `781:18261` 확인 필요 | ISS-107에 묶음 |
| `ds/MorningValueSwitchRow.kt:241` | 비활성 ±아이콘 `textPrimary` 30% | `text/disabled` #B8C1CE | ISS-115 |
| `MissionExample.kt:163`, `PermissionPage.kt:440` | `Color.White` | `primaryOn` 등 | 라이트에서는 차이 없음, ISS-111에 묶음 |

## 2. 글자 스타일 — 일부

| 단계 | 내용 |
|---|---|
| 피그마 정의 | Pretendard 18개(Display, Headline, Title, Body, Caption, Control/Value, Badge/Plus) |
| 코드 토큰 | 15개예요. Body/Large가 15/22예요(피그마 16/24, ISS-085). Headline/Number Muted, Control/Value, Badge/Plus는 없어요 |
| 실제 쓰는 곳 | `typography.`를 196곳에서 써요. 바꾸거나 새로 만든 곳이 약 30곳이에요. 그중 피그마에 맞는 곳은 5곳이고, 다르거나 피그마에 없는 값이 약 25곳이에요(미션, 구독 화면에 몰려 있음) |

| 박힌 곳 | 값 | 기준 | 이슈 |
|---|---|---|---|
| MissionHostScreen, QuickMath, ShakeShake, MissionParts 문제 | `FontWeight.ExtraBold` | 글꼴은 Regular~Bold 4개뿐 | ISS-104 (medium) |
| MissionParts guide, answer, word, input, ShakeShake 안내, PopQuiz | 15, 18, 22 | 피그마 5차 16, 20, 24 | ISS-105 (medium) |
| SubscribePage, SubscriptionBanner, FirstRunJukebox | 26/36, 36/44, 17, 15/22, 16/22 Bold | 피그마 스타일 밖 | ISS-106 (medium) |
| MorningPlusLabel | SemiBold 11/14 | Badge/Plus Regular 11/14 | ISS-109 |

## 3. 간격 — 일부

| 단계 | 내용 |
|---|---|
| 피그마 정의 | space/4~48 9개, space/28(11-30), layout 4개, size 변수 |
| 코드 토큰 | space 9개, layout 4개가 같아요. `space/28`, size/row-tall 54, mission-key-h 56, permission-row-h 64 등은 없어요 |
| 실제 쓰는 곳 | 토큰은 358곳에서 써요. 숫자 간격은 약 105곳이에요. 그중 값은 맞지만 숫자로 쓴 곳이 약 65곳, 피그마에 없는 값이 약 21곳이에요 |

| 박힌 곳 | 값 | 기준 |
|---|---|---|
| MissionParts MissionGap, QuickMath KeyGap, RingScreens, MissionExample, SubscribePage, 잠들기 화면, BottomNav `space8 + 2` | 10 (약 11곳) | 피그마 5차에서 없앤 값, space/8 또는 12 |
| SoundPage TabTopPadding, SubscribePage, MissionExample | 14 | space/12 또는 16 |
| HomeScreen DayGap, SettingsScreen NavRowGap | 5 | space/4 |
| SleepScreen, SleepPlayerScreen | 숫자만 약 20곳 | 맞는 토큰 있음 |

이슈: ISS-110 (low).

## 4. 라운드 — 안 됨

| 단계 | 내용 |
|---|---|
| 피그마 정의 | radius/card 20, tile 12, button 12, chip 10, checkbox 6, full 999 (D56, 11-29) |
| 코드 토큰 | 24, 16, 16, 12, 6, 999예요. 앞의 4개가 옛 값이에요(ISS-084) |
| 실제 쓰는 곳 | 토큰은 46곳에서 써요. 토큰 밖 모서리가 약 22곳이고, 그중 값이 다른 곳이 약 14곳이에요 |

| 박힌 곳 | 값 | 기준 |
|---|---|---|
| RingScreens WakeCardRadius, MorningDialogSheet PictureCorner | 28 | 피그마에 없음, card 20 |
| MissionParts MissionKeyRadius, QuickMath KeyRadius, ValueSwitchRow BarRadius | 14 | tile 12 |
| MissionPickPage MissionThumbShape | 22% | tile 12 |
| BackgroundPage, MissionParts 줄, PermissionStepSheet, PowerGuardSheet | 16 | tile 12 |
| HomeScreen RestButtonRadius, PlusLabel 6 등 약 8곳 | 값은 맞음 | 토큰 안 거침 |
| FirstRunJukebox, SoundPage, SleepScreen | 1, 2 | full |
| MorningSheetTextButton | 모서리에 `space8` | 라운드 토큰 |

이슈: ISS-084 (medium), ISS-103 (medium).

## 5. 그림자와 막 — 일부

| 항목 | 피그마 | 코드 | 판정 |
|---|---|---|---|
| shadow/card, float, knob | 0 2 12 5%, 0 4 20 8%, 0 1 3 18% | 같음, 20곳 모두 `morningShadow` | 같음 |
| 시트, 다이얼로그 뒤 막 | #14202E 55% (TSK-369) | `MorningFixedColors.Scrim` 40% | **다름, ISS-102 (medium)** |
| 다이얼로그 그림자 | 없음 | shadow/float | ISS-093 |
| 시트판, 다이얼로그 시트, 스낵바 | 피그마 확인 필요 | shadow/float | ISS-114 |
| 구독 CTA, 주크박스 포커스 카드 | 위로 4, 16, 6% / 확인 필요 | 없음 / 파란 14% 32 12 | ISS-114 |

## 6. 아이콘 — 일부

| 단계 | 내용 |
|---|---|
| 피그마 정의 | Lucide 하나, icon/sm 16, md 20, lg 24. 부품별 크기(상단바 24, 설정 줄 chevron 20, 시트 X 16 등) |
| 코드 토큰 | `iconSm/Md/Lg`, `Lucide.*` 27종, `FilledIcon.kt`, 권한 drawable 8개 |
| 실제 쓰는 곳 | Material `Icons.`는 0곳이고 부품 크기도 대부분 맞아요. 크기 토큰을 직접 쓴 곳은 8곳뿐이고, 같은 값을 숫자로 다시 정한 곳이 16곳이에요 |

| 박힌 곳 | 내용 | 이슈 |
|---|---|---|
| PermissionPage '정확한 알람', '전원 종료 방지' | 선 모양 20 (피그마 채운 모양 16), 방해 금지 drawable 18.33 | ISS-107 (medium) |
| 여러 파일 `...Size = nn.dp`, `space24`를 아이콘 크기로 씀 | 토큰 밖 | ISS-111 |
| `Color.White` 6곳, drawable 8개 색 박힘 | tint 안 받음 | ISS-111 |
| Volume2, Smartphone, Vibrate, Lock, Shield 선 | 피그마 아이콘 부품에 없음 | ISS-112 (디자인 확인) |

## 7. 움직임 — 일부

| 단계 | 내용 |
|---|---|
| 정의 | `docs/design-system.md` TSK-362 애니메이션 자리 17곳, O1 스플래시 규칙(11-29), 견본 `docs/exports/tsk-327-motion`, TSK-435 컨트롤 값 |
| 코드 토큰 | `MorningMotion.kt`: Spatial, Effects, ControlBouncy/Glide/Snap, ControlEasing, 스위치, 라디오, 체크 값. `PressModifiers.kt` 0.96, `MorningHaptic.kt` 8종 |
| 실제 쓰는 곳 | 애니메이션 파일 약 37개 중 25개가 토큰을 써요. 컨트롤 값은 견본과 같고, 애니메이션 줄이기도 거의 다 따라요 |

| 박힌 곳 | 내용 | 이슈 |
|---|---|---|
| `SplashMotion.kt` | 배율 0.25(규칙 0.375), 번개가 면 그림으로 튀어 나타남(규칙은 선 17 그리기) | ISS-108 (medium, TSK-359 검토 중) |
| `MorningRadioRow.kt:148` | 늘어남 1.15가 박혀 있고, 토큰 1.4, 0.86은 안 쓰임 | TSK-435 댓글 |
| PowerGuardSheet, ShakeShake, MissionFrame | 줄이기 때 무한 반복 시계가 계속 돎 | ISS-113 |
| InfoPages 접기, SleepScreen 색, FirstRunJukebox | 기본 스프링을 씀. InfoPages는 줄이기도 안 따름 | ISS-113 |
| MissionPickPage 예제 칸 | 160, 216 (TSK-375는 184, 240) | ISS-116 |
| 애니메이션 자리 17곳 | 앱에 있음 8, 없음 9 | [개발 40] TSK-437 진행 중 |

## 8. 부품 — 일부

### 8-0. 부품 한눈에

| 묶음 | 부품 수 | 같음 | 다름 | 앱에 없음 | 피그마에 없음 |
|---|---|---|---|---|---|
| 기초 값(라운드, 글자, 색, 그림자) | 4 | 2 | 2 | 0 | 0 |
| 버튼 | 8 | 1 | 7 | 0 | 0 |
| 고르기 부품(칩, 토글, 라디오, 체크) | 8 | 2 | 5 | 1 | 0 |
| 설정 줄과 값 바꾸기 | 5 | 1 | 4 | 0 | 0 |
| 시트, 다이얼로그, 알림 | 6 | 1 | 4 | 0 | 1 |
| 내비게이션(상단바, 하단 메뉴, 탭) | 4 | 2 | 2 | 0 | 0 |
| 카드와 기타 | 8 | 5 | 2 | 1 | 0 |
| **합계** | **43** | **14** | **26** | **2** | **1** |

가장 큰 것은 **라운드 변수 4개가 앱에 안 들어간 것**이에요(11-29 D56에서 피그마는 줄였는데 앱 토큰은 옛 값). 카드, 버튼, 칩, 시트, 드럼롤 띠, 다이얼로그가 모두 2~4 더 둥글게 나와요. 토큰 비교 시험(`FigmaTokenParityTest`)의 기준 파일도 11-17 값이라 이 차이를 잡지 못해요.

### 8-1. 기초 값

| 부품 | 피그마 | 앱 | 차이 | 판정 |
|---|---|---|---|---|
| 라운드 변수 | `radius/card` 20, `tile` 12, `button` 12, `chip` 10 (D56, 11-29) | `MorningTokens.kt` card 24, tile 16, button 16, chip 12 | 4개 모두 옛 값. `checkbox` 6, `full` 999는 같음 | **다름 (ISS)** |
| 글자 스타일 | 18개. `Body/Large` Medium 16/24, `Control/Value` SemiBold 15/24 -1%, `Headline/Number Muted` Regular 28/36, `Badge/Plus` Regular 11/14 | 15개. `Body/Large` 15/22. 나머지 3개는 토큰 없이 부품 안에 숫자로 씀(`Control/Value`는 값 같음) | `Body/Large` 크기와 줄 높이 다름(CTA 글자 버튼, Dialog Sheet 설명에 씀) | **다름 (ISS)** |
| 색 변수 (Light) | 쓰는 변수 29개 | 값 모두 같음. `status/error-fill`, `status/on-error`, `control/stepper-button`, `button/ghost-bg`는 앱 토큰 이름이 없고 같은 값(`statusError`, `DangerOn`, `surfaceCard`, `MissionColors.Pill`)을 씀 | 이름만 다름, 값 같음 | 같음 |
| 그림자 | `shadow/card` 2/12 5%, `float` 4/20 8%, `knob` 1/3 18% | 같은 값 | 없음 | 같음 |

### 8-2. 버튼

| 부품 | 피그마 | 앱 (`MorningButton`) | 차이 | 판정 |
|---|---|---|---|---|
| Button 기본(Large 56, Medium 48, Circle 112) 크기, 글자 | 좌우 16, Large `Title/Medium`, Medium `Body/Medium Strong`, 칠 `primary/default`, 눌림 `primary/pressed`, 글 `primary/on` | 같음 | 모서리만 라운드 변수 차이(16 vs 12) | 같음 (라운드 제외) |
| Button 기본 비활성 | 칠 `background/raised`, 글 `text/disabled` | 파란 칠 그대로 투명도 0.45 | 흐린 파랑 vs 회색 칸 | **다름 (ISS)** |
| Button Alt Secondary | 칠 `background/raised`, 글 `text/primary`, 눌림 `border/default` | 글 `text/body`, 눌림 `control/track-off` | 글 색 한 단계, 눌림 칠 진함 | **다름 (ISS)** |
| Button Alt Danger | 칠 `status/error-fill`, 눌림은 위에 `text/primary` 겹침(어두워짐) | 눌림에도 같은 빨강 | 눌림 모습 없음 | **다름 (ISS)** |
| Button Alt Soft | 칠 `primary/subtle`, 글 `primary/text`, 눌림은 `primary/default` 겹침 | 눌림에도 같은 칠 | 눌림 모습 없음 | **다름 (ISS, 위와 묶음)** |
| Ghost Pill Button | 높이 40, 좌우 20, 칠 흰색 14%(눌림 24%), 글 `text/on-sky` 100% | 칠 같음, 글 흰색 88% | 글 투명도 | **다름 (ISS, 작은 것 묶음)** |
| CTA Sub Button(글자 버튼 '나중에 하기') | 높이 48, 위아래 12 좌우 16, `Body/Large` 16/24 `text/secondary` | `MorningSheetTextButton`: `Body/Medium Strong` 14 `text/tertiary`, 위아래 12 좌우 16 | 글 크기, 굵기, 색 | **다름 (ISS)** |
| Icon Button | 48 원, 아이콘 24, 기본 `text/primary`, Active 칠 `primary/subtle` + 아이콘 `primary/text` | Active 아이콘 `primary/default` | Active 아이콘 색 한 단계 | **다름 (ISS, 작은 것 묶음)** |

### 8-3. 고르기 부품

| 부품 | 피그마 | 앱 | 차이 | 판정 |
|---|---|---|---|---|
| Toggle (Default 48×28, Small 36×20) | 안쪽 3, 손잡이 22/14 원 + `shadow/knob`, 켬 세로선 1.5×8(작은 것 6), Icon=Yes 체크/X 14 | 같음(`MorningToggle`) | 없음 | 같음 |
| Toggle 비활성 | Setting Row Disabled 안 토글 투명도 0.50 | 0.45 | 0.05 | **다름 (ISS, 작은 것 묶음)** |
| Day Chip (요일) | 36×36, `radius/chip` 10, 고름 `primary/subtle` + 안쪽 1 `primary/default` 테두리 + `Body/Small Strong` `primary/text`, 안 고름 `background/raised` + `Body/Small` `text/tertiary` + 칸 투명도 0.5 | 작업 사본에서 같게 고쳐지는 중(TSK-436). 모서리는 토큰 12 | 모서리(라운드 변수) | 다름 → **TSK-436 댓글** |
| Choice Chip (다시 울림 등) | 높이 36, 좌우 12, `radius/chip` 10, 안 고름 칸 **투명도 1**(흐리지 않음) | 안 고름 칸 투명도 0.5, 모서리 12 | 안 고른 칩이 반쯤 흐림, 모서리 | 다름 → **TSK-436 댓글** |
| Tab Chip (알람음, 자주 묻는 질문 탭) | 11-29 새 부품. `surface/card` 칠, 고름 `primary/default` 1.5 테두리 + `Body/Small Strong` `primary/text`, 안 고름 `border/default` 1 테두리 + `text/tertiary` | 알람음 화면은 옛 밑줄 탭(`SoundPage.GroupTabs`) | 탭 모양 자체가 옛 것 | **앱에 없음 (ISS)** |
| Radio | 24 틀 안 지름 20. 고름 = `primary/default` 2 **테두리 원 + 파란 점 10**(칠 없음), 안 고름 = `control/track-off` 2 테두리 | 고름 = 파랑으로 **꽉 찬 원 + 흰 점 8**, 안 고름 = `text/disabled` 1.5 테두리 | 고른 모양, 테두리 두께와 색 | 다름 → **TSK-435 댓글** |
| Select Mark (체크박스) | 20, 모서리 6, On `primary/default` + 체크 14 `text/inverse`, Off `text/disabled` 1.5 테두리 | 같음 | 없음 | 같음 |
| Mission Check (미션 고르기 체크) | 24 **둥근 사각(모서리 `radius/chip` 10)**, On 체크 16 `primary/on`, Off `text/disabled` 1.5 테두리 | 원(`CircleShape`) | 모양 | **다름 (ISS)** |

### 8-4. 설정 줄과 값 바꾸기

| 부품 | 피그마 | 앱 | 차이 | 판정 |
|---|---|---|---|---|
| Setting Row (On, Off, Disabled, Chevron) | 값 있음 높이 54(위아래 8), 값 없음 44(위아래 12), 글과 토글 사이 16, 라벨 `Body/Medium` `text/body`, 값 `Caption/Medium` `text/secondary`(끔 `text/disabled`), 사이 4, chevron 20 `text/tertiary` | 최소 높이 36, 위아래 여백 없음, 글과 토글 사이 12. 색, 글자, 사이 4, chevron 같음 | 줄 높이(54/44 vs 40/36)와 사이 12. 카드의 줄 사이 16이 일부를 메워서 화면에서는 차이가 작을 수 있음 | **다름 (ISS, 화면 확인 필요)** |
| Radio Row | 높이 44, 좌우 24, 사이 8, 고름 `Body/Medium Strong` `primary/text`, 안 고름 `Body/Medium` `text/primary` | 높이 36(카드 안 기준, 주석에 이유), 좌우 0 | 높이, 좌우 여백 | 다름 (카드 안은 앱 의도. 시트 목록에서 확인 필요, 이슈 안 올림) |
| Count Stepper (횟수) | 한 덩어리 막대 144×40, 모서리 14, 안쪽 4, 사이 8, 칸 32 모서리 `radius/chip` 10 `control/stepper-button`, 아이콘 16, 값 `Control/Value` 15/24, 끝 칸 아이콘 투명도 0.3 | `MorningValueSwitchRow` Count: 막대 14/4, 칸 32 흰색, 아이콘 16, 값 15sp -0.15, 끝 0.3, 줄 높이 48 | 칸 모서리만 라운드 변수(12 vs 10) | 같음 (라운드 제외) |
| Value Switch Row Level (단계 `<` `>`) | 막대 없이 떨어진 **Box Button 32, 모서리 8, `background/raised` 칠**, 아이콘 20 chevron, 사이 8, 값 `Body/Medium Strong` 64 폭 | Count와 같은 막대 모양(흰 칸, 아이콘 16) | 모양, 아이콘 크기, 값 글자 | **다름 (ISS)** |
| Slider (예제용, 볼륨) | 레일 8 `control/track-off`, 채운 레일 `primary/default`, 손잡이 24 흰색 + `primary/default` 2 테두리, 끝 글 `Caption/Medium` | `VolumeSlider`: 트랙 6, 손잡이 24, 퍼센트 `Caption/Strong` `text/body` | 트랙 두께 6 vs 8. 피그마 부품이 '예제용'이라 S6 실제 장과 한 번 더 맞춰 볼 것 | 다름 (낮음, 이슈 안 올림) |

### 8-5. 시트, 다이얼로그, 알림

| 부품 | 피그마 | 앱 | 차이 | 판정 |
|---|---|---|---|---|
| Sheet Header (바텀시트 머리) | 위 12 손잡이 36×4, 손잡이와 제목 사이 16, 제목 **`Title/Large` 20/28**, 설명 `Body/Small` `text/secondary`, 사이 4. 실제 장 S4(`461:8297`)도 제목 `Title/Large`, y 32 | `MorningSheetSurface` 손잡이 위아래 12(제목까지 12), 편집, 설정, 실험실 시트 제목은 `MorningSheetHeader` = **`Title/Medium` 16/24** | 제목 크기 20 → 16, 손잡이 아래 16 → 12. 시트 모서리도 라운드 변수(24 vs 20) | **다름 (ISS)** |
| Sheet Page Header (시트 안 하위 단계) | 뒤로 chevron 20 + `Title/Large` + 닫기 | 앱 하위 페이지는 시트 안 따로 그림(공통 부품 없음) | 공통 부품 없음, 값은 화면별 | 다름 (낮음, 화면 QA 몫) |
| Dialog | 폭 312, 안쪽 24, 모서리 `radius/card`, 칠 `surface/card`, **그림자 없음**, 제목 `Title/Medium`, 본문 `Body/Medium` `text/secondary` 가운데, 사이 8, 버튼까지 24, 버튼 사이 8 | 최대 폭 328(화면 여백 16), `shadow/float` 있음, 나머지 같음 | 폭 16 넓음, 그림자 | **다름 (ISS)** |
| Dialog Sheet | 부품은 `[보관] 옛 Dialog Sheet`(`709:17634`)로 보관됨. 지금 시트형 안내는 화면 장마다 그림 | `MorningDialogSheet`(그림 120, 제목 `Title/Large`, 설명 `Body/Large`) | 비교할 현재 부품 없음 | 피그마에 없음 |
| Snackbar | 328×52, 안쪽 16, 모서리 12, 칠 `text/primary`, 글 **`Body/Medium` 14** `text/inverse`, 되돌리기 `Body/Medium Strong` **`sky/2` #5FB2E3**, 사이 12 | 최소 높이 48, 안쪽 위아래 8 좌우 16, 글 `Body/Small` 13, 되돌리기 `Body/Small Strong` `primary/icon-subtle` #669EF2 | 글 크기, 되돌리기 색, 높이 | **다름 (ISS)** |
| 푸시 알림 | 화면 장(W2 알림 등)만 있음, 부품 없음 | 안드로이드 시스템 알림(`NotificationCompat`) | 부품 대조 대상 아님. 모양은 기기가 정함 | 같음 (대상 아님) |

### 8-6. 내비게이션

| 부품 | 피그마 | 앱 | 차이 | 판정 |
|---|---|---|---|---|
| Top Bar | 높이 56, 제목 `Title/Medium` 가운데, 뒤로 48 버튼 아이콘 24 | 높이 64 + 위 8(11-18 사용자 요청으로 늘림) | 피그마 부품이 앱 결정을 안 따라감 | 다름 (피그마 쪽 고칠 것, ISS 묶음) |
| Bottom Nav | 알약 176×64(2탭 120), 안쪽 8, 사이 8, `surface/card` + `shadow/float`, 고른 탭 `primary/subtle` + 아이콘 `primary/default`, 나머지 `text/tertiary` | 같음 | 없음 | 같음 |
| Tab Item (밑줄 탭) | 위 14, 글과 밑줄 사이 12, 밑줄 32×2 | 알람음 화면에서 같은 값으로 씀 | 피그마는 이 탭을 Tab Chip으로 바꿈(위 3절) | 다름 (Tab Chip 이슈로 묶음) |
| Action Bar Item (선택 모드 아래 바) | 56×48, 아이콘 20, `Caption/Medium` `text/primary`, 사이 2 | 같음 | 없음 | 같음 |

### 8-7. 카드와 기타

| 부품 | 피그마 | 앱 | 차이 | 판정 |
|---|---|---|---|---|
| Alarm Card | 328×104, 안쪽 24, `surface/card` + `shadow/card`, 시각 `Headline/Number`, 요일 칸 사이 5, 토글 Default Icon=Yes. 선택 모드는 표시와 글 사이 **12**. '이번만 쉬기' 버튼 높이 36 **모서리 10** | 같은 값. 선택 모드 사이 **16**, '이번만 쉬기' 모서리 **12**(숫자로 박음) | 선택 모드 사이 4, 쉬기 버튼 모서리 2. 피그마 부품은 요일 7개를 다 보이고 앱은 정한 요일만(결정 75, 앱이 맞음) | **다름 (ISS)** |
| Day Label (카드 요일 글자) | On `Caption/Strong` `primary/text` | 같음 | 없음 | 같음 |
| Hold Bar (W2 10초 누르기) | 208×60 알약, Idle `primary/default`, Holding `primary/subtle` 위 진행 칠, `Title/Medium` | 같음 | 없음 | 같음 |
| Mission Slot (편집 기상 미션 칸) | 64, 모서리 `radius/tile` 12, X 배지 20 **`text/body` 칠, 테두리 없음**, X 12. Empty `background/raised` + plus 24 `text/tertiary` | 그림 모서리 22%(약 14), X 배지 검정 85% + 흰 1.5 테두리 | 배지 칠과 테두리, 그림 모서리 | **다름 (ISS)** |
| Mission List Row | 높이 72, 그림 48 모서리 10, 사이 16, 이름 `Body/Medium Strong`, 설명 `Body/Small` `text/secondary`, chevron 20 `text/tertiary` | 같음(그림 모서리 22% ≈ 10.6) | 없음 | 같음 |
| Crazy Mode Banner(구독 띠) | 328×80, 모서리 `radius/tile` | `SubscriptionBanner`가 이 부품 값으로 그림. 모서리만 라운드 변수 | 라운드 | 같음 (라운드 제외) |
| Accordion Card (T2, T6) | 안쪽 20/24, `radius/card`, `Title/Medium`, chevron 16 `text/tertiary` | 공통 부품 이름으로 찾지 못함(자주 묻는 질문은 `InfoPages.kt`에 화면별로 그림) | 부품으로 대조 못 함 | 앱에 없음 (화면 QA 몫, 이슈 안 올림) |
| 권한 띠(홈 H2, H0 띠) | 디자인 시스템 페이지에 부품 없음(화면 장 안에만) | `StatusBanner`, `PermissionBanner`: `radius/card`, 안쪽 20/16, 아이콘, `Body/Medium Strong` + `Caption/Medium` | 부품 기준 없음 | 같음 (라운드 제외, 화면 QA 12-01 통과) |

### 8-8. 피그마 쪽에서 맞출 것 (앱이 결정대로인 곳)

| 부품 | 피그마 지금 | 결정 |
|---|---|---|
| Top Bar | 높이 56 | 11-18 사용자 요청 64 + 위 8 |
| Alarm Card 부품 | 요일 7개 모두 표시 | 결정 75, 정한 요일만 |
| Sheet Header 부품 | 오른쪽 위 닫기 X 32 | 11-27 '시트 헤더는 제목만'(실제 장은 X를 숨김) |

## 9. 폰 확인 (S24+, 12-02 11:19~11:21)

Leader 방 허락을 받은 뒤 지금 깔린 빌드로 찍었어요. 앱 설치와 권한 변경은 하지 않았고('그래도 저장'), 시험 알람은 만든 뒤 지웠어요. 회전(0/0)과 볼륨(알람 1, 미디어 4)은 처음과 끝이 같아요.

| 부품 | 캡처 | 본 것 | 결과 |
|---|---|---|---|
| Setting Row | `phone-s0-setting-rows.png` | 카드 안 설정 줄 간격 약 53dp | ISS-094 그대로 |
| Sheet Header | `phone-s3-snooze-sheet.png` | 손잡이 위 약 12dp, 손잡이 4dp, 손잡이 아래에서 제목 글자까지 약 24dp, 제목 글자 높이 약 12dp(Title/Large 20보다 작음) | ISS-086이 맞아요 |
| Snackbar | `phone-home-snackbar-save.png`, `phone-home-snackbar-undo.png` | 남색 바탕, 좌우 16, 글만 있는 것과 '되돌리기'가 있는 것 | ISS-092 그대로 |

## 이슈

모두 `pm.py add-issue ... task=TSK-439`로 올렸어요. 칩(TSK-436)과 라디오(TSK-435)는 그 일에 댓글로 남겼어요.

### 부품 대조에서 올린 이슈

| 이슈 | 심각도 | 내용 |
|---|---|---|
| ISS-084 | medium | 라운드 변수 4개 옛 값(앱 24/16/16/12, 피그마 20/12/12/10). 비교 시험 기준 파일도 옛 값 |
| ISS-085 | low | `Body/Large` 15/22 → 16/24 |
| ISS-086 | low | 바텀시트 제목 `Title/Medium` → `Title/Large`, 손잡이 아래 12 → 16 |
| ISS-087 | low | 기본 버튼 비활성이 흐린 파랑 → 회색 칸 |
| ISS-088 | low | 보조 버튼 글 색, 눌림 칠 |
| ISS-089 | low | 위험, 연한 버튼 눌림 모습 없음 |
| ISS-090 | low | 미션 체크가 원 → 모서리 10 사각 |
| ISS-091 | low | 알람음 탭이 밑줄 탭 → Tab Chip |
| ISS-092 | low | 스낵바 글 크기, 되돌리기 색, 높이 |
| ISS-093 | low | 다이얼로그 폭 328 → 312, 그림자 |
| ISS-094 | low | 설정 줄 높이, 글과 토글 사이 |
| ISS-095 | low | 단계 바꾸기 줄 Box Button 모양 |
| ISS-096 | low | 미션 칸 X 배지, 그림 모서리 |
| ISS-097 | low | 글자 버튼 글자 스타일, 색 |
| ISS-098 | low | 알람 카드 선택 모드 사이, 쉬기 버튼 모서리 |
| ISS-099 | low | 작은 차이 3곳(토글 비활성, 아이콘 버튼 Active, Ghost Pill 글) |
| ISS-100 | low | 피그마 부품 3개가 앱 결정 안 따름(디자인 몫) |

댓글: TSK-436(Choice Chip 안 고른 칸 투명도, 칩 모서리), TSK-435(라디오 모양이 피그마와 다름).
| ISS-101 | medium | 홈 권한 경고 띠 '켜기'가 글자 버튼(Leader가 올림) |

### 구성별 QA에서 올린 이슈

| 이슈 | 심각도 | 구성 | 내용 |
|---|---|---|---|
| ISS-102 | medium | 5 | 시트, 다이얼로그 뒤 막 40% → 55% |
| ISS-103 | medium | 4 | 숫자로 박힌 모서리 약 22곳, 28과 14 |
| ISS-104 | medium | 2 | 미션 4곳 ExtraBold (글꼴 없음) |
| ISS-105 | medium | 2 | 미션 글자가 5차 크기 합치기를 안 따름 |
| ISS-106 | medium | 2 | 구독, 배너, 주크박스 글자가 스타일 밖 크기 |
| ISS-107 | medium | 6 | 권한 줄 아이콘 선 20 → 채운 16, 받침 색 |
| ISS-108 | medium | 7 | O1 스플래시 배율과 번개 그리기 |
| ISS-109 | low | 2 | 글자 토큰 3개 없음, Badge/Plus 굵기 |
| ISS-110 | low | 3 | 피그마에 없는 간격 10, 14, 5 등과 없는 토큰 |
| ISS-111 | low | 6 | 아이콘 크기 토큰 안 씀, 색 박힘 |
| ISS-112 | low | 6 | 피그마에 없는 Lucide 5종 |
| ISS-113 | low | 7 | 줄이기 때 반복 계속, 기본 스프링 4곳 |
| ISS-114 | low | 5 | 시트, 스낵바 그림자, 구독 CTA, 주크박스 그림자 |
| ISS-115 | low | 1 | 숫자 칸 비활성 아이콘 색 |
| ISS-116 | low | 7 | 미션 예제 칸 높이 |

## 바로 고칠 것 상위 5개

1. ISS-084 + ISS-103 라운드: 토큰 4개와 시험 기준 파일을 먼저 고치고, 그다음 숫자로 박힌 모서리 22곳을 고쳐요(화면 전체에 보임)
2. ISS-102 막 55%: 값 한 줄로 시트, 다이얼로그 3부품이 맞아요
3. ISS-086 바텀시트 제목 크기와 손잡이 아래 간격(폰에서도 확인했고, 시트 전부에 보임)
4. TSK-436 댓글: Choice Chip 안 고른 칸 투명도(사용자가 지적한 칩)
5. ISS-104 + ISS-105 미션 글자: 없는 굵기와 옛 크기(알람을 끄는 미션 화면마다 보임)
